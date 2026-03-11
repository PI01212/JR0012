package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.MessageDTO;
import com.system.entity.*;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.*;
import com.system.service.SystemMessageService;
import com.system.vo.MessageVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class SystemMessageServiceImpl extends ServiceImpl<SystemMessageMapper, SystemMessage> implements SystemMessageService {

    @Autowired
    private SystemMessageMapper messageMapper;
    @Autowired
    private MessageReadRecordMapper readRecordMapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult saveOrUpdateMessage(MessageDTO dto, Long currentUserId) {
        log.info("开始保存消息，DTO: {}", dto);

        // 1. 基础校验
        if (dto.getType() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "消息类型不能为空");
        }
        if (dto.getType() == 2 && dto.getTargetUserId() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "发送个人消息必须指定接收用户");
        }

        SystemMessage message = new SystemMessage();
        message.setTitle(dto.getTitle());
        message.setContent(dto.getContent());
        message.setType(dto.getType());
        message.setIsTop(dto.getIsTop() != null ? dto.getIsTop() : 0);
        message.setSenderId(currentUserId);
        message.setStatus(1);

        int result;

        // 2. 判断是更新还是新增
        if (dto.getId() != null && dto.getId() > 0) {
            // --- 更新逻辑 ---
            log.info("执行更新操作，ID: {}", dto.getId());

            // 先检查是否存在
            SystemMessage oldMessage = messageMapper.selectById(dto.getId());
            if (oldMessage == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "消息不存在，无法更新");
            }

            // 使用 UpdateWrapper 确保即使字段为 null 也能更新到数据库（清空内容）
            LambdaUpdateWrapper<SystemMessage> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(SystemMessage::getId, dto.getId());

            wrapper.set(SystemMessage::getTitle, dto.getTitle())
                    .set(SystemMessage::getContent, dto.getContent())
                    .set(SystemMessage::getType, dto.getType())
                    // 如果是公告，强制置空 targetUserId；否则保留传入值
                    .set(SystemMessage::getTargetUserId, dto.getType() == 1 ? null : dto.getTargetUserId())
                    .set(SystemMessage::getIsTop, message.getIsTop())
                    .set(SystemMessage::getUpdateTime, LocalDateTime.now());

            // update(T entity, Wrapper wrapper) 返回 int (受影响行数)
            result = messageMapper.update(null, wrapper);

        } else {
            // --- 新增逻辑 ---
            log.info("执行新增操作");
            if (dto.getType() == 1) {
                message.setTargetUserId(null);
            } else {
                message.setTargetUserId(dto.getTargetUserId());
            }
            message.setCreateTime(LocalDateTime.now());
            message.setUpdateTime(LocalDateTime.now());

            // 【关键修复】：insert 返回 int，判断 > 0
            int insertRows = messageMapper.insert(message);
            result = insertRows > 0 ? 1 : 0;

            log.info("新增完成，受影响行数：{}, 生成ID: {}", insertRows, message.getId());
        }

        if (result > 0) {
            return ResponseResult.okResult("操作成功");
        } else {
            log.warn("数据库操作未生效，受影响行数为 0");
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "操作失败，数据未变更");
        }
    }

    /**
     * 删除消息
     */
    @Override
    public ResponseResult deleteMessage(Long messageId) {
        // 级联删除阅读记录
        LambdaQueryWrapper<MessageReadRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(MessageReadRecord::getMessageId, messageId);
        readRecordMapper.delete(recordWrapper);

        int result = messageMapper.deleteById(messageId);
        return result > 0 ? ResponseResult.okResult("删除成功") : ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
    }

    /**
     * 置顶/取消置顶
     */
    @Override
    public ResponseResult toggleTop(Long messageId, Integer isTop) {
        SystemMessage message = messageMapper.selectById(messageId);
        if (message == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }
        message.setIsTop(isTop);
        message.setUpdateTime(LocalDateTime.now());
        int result = messageMapper.updateById(message);
        return result > 0 ? ResponseResult.okResult("设置成功") : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public ResponseResult getMessageList(Long currentUserId, Integer type, String keyword,
                                         Integer pageNum, Integer pageSize, boolean isAdmin) {
        // 1. 构建分页与查询条件
        Page<SystemMessage> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SystemMessage> wrapper = new LambdaQueryWrapper<>();

        if (!isAdmin) {
            // 普通用户：看所有公告 (type=1) + 发给自己的个人消息 (type=2 & target=currentUserId)
            wrapper.and(w ->
                    w.eq(SystemMessage::getType, 1)
                            .or(w2 -> w2.eq(SystemMessage::getType, 2)
                                    .eq(SystemMessage::getTargetUserId, currentUserId))
            );
        } else {
            // 管理员：可以看到所有，支持按类型筛选
            if (type != null) {
                wrapper.eq(SystemMessage::getType, type);
            }
        }

        // 关键词搜索
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(SystemMessage::getTitle, keyword.trim())
                    .or(w2 -> w2.like(SystemMessage::getContent, keyword.trim())));
        }

        // 排序：置顶优先 -> 时间倒序
        wrapper.orderByDesc(SystemMessage::getIsTop).orderByDesc(SystemMessage::getCreateTime);

        // 执行查询
        Page<SystemMessage> messagePage = messageMapper.selectPage(page, wrapper);
        List<SystemMessage> records = messagePage.getRecords();

        // 如果无数据，直接返回
        if (records == null || records.isEmpty()) {
            return ResponseResult.okResult(messagePage);
        }

        // 2. 预加载关联数据 (避免 N+1 问题)

        // --- 处理阅读记录 Map ---
        // 【修复点】直接计算最终结果赋值给 final 变量，避免 "new HashMap" 后再赋值的操作
        List<Long> messageIds = records.stream()
                .map(SystemMessage::getId)
                .distinct()
                .collect(Collectors.toList());

        final Map<Long, MessageReadRecord> readMap;
        // 无论是否管理员，都尝试加载当前用户的阅读状态（管理员看列表时通常也想知道自己读没读过，或者统一逻辑）
        LambdaQueryWrapper<MessageReadRecord> readWrapper = new LambdaQueryWrapper<>();
        readWrapper.in(MessageReadRecord::getMessageId, messageIds)
                .eq(MessageReadRecord::getUserId, currentUserId);
        List<MessageReadRecord> readRecords = readRecordMapper.selectList(readWrapper);

        // 使用 toMap 并处理 key 冲突 (虽然 messageId+userId 理论上唯一，但加上 mergeFunction 更安全)
        readMap = readRecords.stream()
                .collect(Collectors.toMap(
                        MessageReadRecord::getMessageId,
                        r -> r,
                        (k1, k2) -> k1 // 如果有重复，保留第一个
                ));

        // --- 处理发送者名称 Map ---
        List<Long> senderIds = records.stream()
                .map(SystemMessage::getSenderId)
                .distinct()
                .collect(Collectors.toList());

        final Map<Long, String> senderNameMap;
        if (!senderIds.isEmpty()) {
            List<User> senders = userMapper.selectList(
                    new LambdaQueryWrapper<User>().in(User::getId, senderIds)
            );
            senderNameMap = senders.stream()
                    .collect(Collectors.toMap(
                            User::getId,
                            u -> u.getUsername() != null ? u.getUsername() : u.getAccount(), // 优先昵称，没有则用账号
                            (k1, k2) -> k1
                    ));
        } else {
            senderNameMap = new java.util.HashMap<>();
        }

        // 3. 组装 VO 列表
        // 【修复点】此时 readMap 和 senderNameMap 都是 effectively final，可以在 Lambda 中安全使用
        List<MessageVO> voList = records.stream().map(msg -> {
            MessageVO vo = new MessageVO();
            BeanUtils.copyProperties(msg, vo);

            // 设置类型名称
            vo.setTypeName(msg.getType() == 1 ? "店铺公告" : "个人消息");

            // 设置发送者名称
            vo.setSenderName(senderNameMap.getOrDefault(msg.getSenderId(), "系统管理员"));

            // 设置已读状态
            MessageReadRecord record = readMap.get(msg.getId());
            if (record != null) {
                vo.setIsRead(true);
                vo.setReadTime(record.getReadTime());
            } else {
                vo.setIsRead(false);
            }

            return vo;
        }).collect(Collectors.toList());

        // 4. 转换 Page 泛型
        Page<MessageVO> voPage = new Page<>();
        // 拷贝分页属性 (current, size, total, pages 等)
        BeanUtils.copyProperties(messagePage, voPage, "records");
        voPage.setRecords(voList);

        return ResponseResult.okResult(voPage);
    }
    /**
     * 标记消息为已读
     */
    @Override
    @Transactional
    public ResponseResult markAsRead(Long messageId, Long currentUserId) {
        // 检查消息是否存在且属于该用户
        SystemMessage msg = messageMapper.selectById(messageId);
        if (msg == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }
        if (msg.getType() == 2 && !msg.getTargetUserId().equals(currentUserId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH);
        }

        // 检查是否已读
        LambdaQueryWrapper<MessageReadRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MessageReadRecord::getMessageId, messageId)
                .eq(MessageReadRecord::getUserId, currentUserId);

        if (readRecordMapper.selectCount(wrapper) > 0) {
            return ResponseResult.okResult("已读"); // 无需重复操作
        }

        // 插入阅读记录
        MessageReadRecord record = new MessageReadRecord();
        record.setMessageId(messageId);
        record.setUserId(currentUserId);
        record.setReadTime(LocalDateTime.now());
        readRecordMapper.insert(record);

        return ResponseResult.okResult("标记成功");
    }

    // 批量标记已读 (常用于用户点击"一键已读")
    @Override
    @Transactional
    public ResponseResult markAllAsRead(Long currentUserId) {
        // 找出该用户所有未读的消息ID
        // 逻辑：查出所有对该用户可见的消息 ID 集合，减去已读记录中的 ID
        // 由于 MP 不支持复杂的差集查询，这里简化为：
        // 1. 获取所有可见消息ID (略繁琐，生产环境建议用 SQL 直接 insert into ... select ... where not exists)

        // 简化版实现：直接尝试插入，利用唯一索引 ignore (需配置 MySQL ignore) 或在 Java 层判断
        // 这里采用更稳妥的方式：先查未读的

        LambdaQueryWrapper<SystemMessage> msgWrapper = new LambdaQueryWrapper<>();
        msgWrapper.and(w ->
                w.eq(SystemMessage::getType, 1)
                        .or(w2 -> w2.eq(SystemMessage::getType, 2).eq(SystemMessage::getTargetUserId, currentUserId))
        );
        // 注意：如果消息量极大，不要全量查 ID。通常只处理最近 N 条或未读列表里的。
        // 此处为了演示逻辑，假设只处理分页内的或者限制数量。
        // 更好的 SQL 方式是在 Mapper XML 中写：
        // INSERT INTO message_read_record (message_id, user_id, read_time)
        // SELECT id, #{userId}, NOW() FROM system_message
        // WHERE (type=1 OR (type=2 AND target_user_id=#{userId}))
        // AND id NOT IN (SELECT message_id FROM message_read_record WHERE user_id=#{userId})

        // 由于 MyBatisPlus 封装限制，建议直接在 Mapper 接口定义自定义方法执行上述 SQL
        // 此处伪代码表示调用自定义 Mapper 方法
        int count = messageMapper.batchMarkAsRead(currentUserId);

        return ResponseResult.okResult("已标记 " + count + " 条消息为已读");
    }
}