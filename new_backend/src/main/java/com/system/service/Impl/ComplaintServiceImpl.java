// src/main/java/com/system/service/Impl/ComplaintServiceImpl.java
package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.system.dto.ComplaintDTO;
import com.system.entity.Complaint;
import com.system.entity.Order; // 假设需要关联订单
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.ComplaintMapper;
import com.system.mapper.OrderMapper;
import com.system.service.ComplaintService;
import com.system.vo.ComplaintVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ComplaintServiceImpl implements ComplaintService {

    @Autowired
    private ComplaintMapper complaintMapper;

    @Autowired
    private OrderMapper orderMapper; // 用于校验订单是否存在

    @Override
    @Transactional
    public ResponseResult submitComplaint(ComplaintDTO dto, Long currentUserId) {
        // 1. 校验订单是否存在且属于当前用户
        Order order = orderMapper.selectById(dto.getOrderId());
        if (order == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "订单不存在");
        }
        if (!order.getUserId().equals(currentUserId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "只能投诉自己的订单");
        }

        // 2. 检查是否已经投诉过该订单 (可选业务规则)
        LambdaQueryWrapper<Complaint> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(Complaint::getOrderId, dto.getOrderId())
                .eq(Complaint::getUserId, currentUserId);
        if (complaintMapper.selectCount(checkWrapper) > 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "该订单已提交过投诉，请勿重复提交");
        }

        // 3. 构建实体
        Complaint complaint = new Complaint();
        BeanUtils.copyProperties(dto, complaint);
        complaint.setUserId(currentUserId);
        complaint.setStatus("待处理"); // 默认状态
        complaint.setReply(null);
        complaint.setCreateTime(LocalDateTime.now());
        complaint.setUpdateTime(LocalDateTime.now());

        // 4. 保存
        int result = complaintMapper.insert(complaint);
        if (result > 0) {
            log.info("用户 {} 提交了投诉，订单ID: {}", currentUserId, dto.getOrderId());
            return ResponseResult.okResult(complaint.getId());
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    @Transactional
    public ResponseResult replyComplaint(Long id, String reply, Long operatorId) {
        Complaint complaint = complaintMapper.selectById(id);
        if (complaint == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "投诉记录不存在");
        }

        complaint.setReply(reply);
        // 如果回复了，状态通常变为 "已回复" 或保持 "处理中"，视业务而定
        if ("待处理".equals(complaint.getStatus())) {
            complaint.setStatus("已回复");
        }
        complaint.setUpdateTime(LocalDateTime.now());

        complaintMapper.updateById(complaint);
        return ResponseResult.okResult("回复成功");
    }

    @Override
    @Transactional
    public ResponseResult updateStatus(Long id, String status) {
        Complaint complaint = complaintMapper.selectById(id);
        if (complaint == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "投诉记录不存在");
        }

        complaint.setStatus(status);
        complaint.setUpdateTime(LocalDateTime.now());
        complaintMapper.updateById(complaint);
        return ResponseResult.okResult("状态更新成功");
    }

    @Override
    public ResponseResult deleteComplaint(Long id) {
        // 建议：实际项目中通常做逻辑删除，或者只允许管理员删除
        // 这里演示物理删除
        int result = complaintMapper.deleteById(id);
        if (result > 0) {
            return ResponseResult.okResult("删除成功");
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "删除失败，记录不存在");
    }

    @Override
    public ResponseResult getComplaintById(Long id) {
        Complaint complaint = complaintMapper.selectById(id);
        if (complaint == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "未找到投诉信息");
        }

        // 转换为 VO (可以在这里补充订单号、用户名等信息)
        ComplaintVO vo = new ComplaintVO();
        BeanUtils.copyProperties(complaint, vo);

        // 示例：补充订单号
        Order order = orderMapper.selectById(complaint.getOrderId());
        if (order != null) {
            // vo.setOrderNo(order.getOrderNo()); // 假设 Order 有订单号字段
        }

        return ResponseResult.okResult(vo);
    }

    @Override
    public ResponseResult getComplaintPage(Integer pageNum, Integer pageSize, String status, Long orderId) {
        Page<Complaint> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Complaint> wrapper = new LambdaQueryWrapper<>();

        // 动态条件查询
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Complaint::getStatus, status);
        }
        if (orderId != null) {
            wrapper.eq(Complaint::getOrderId, orderId);
        }

        // 默认按创建时间倒序
        wrapper.orderByDesc(Complaint::getCreateTime);

        Page<Complaint> resultPage = complaintMapper.selectPage(page, wrapper);

        // 转换 List<Complaint> 到 List<ComplaintVO>
        List<ComplaintVO> voList = resultPage.getRecords().stream().map(c -> {
            ComplaintVO vo = new ComplaintVO();
            BeanUtils.copyProperties(c, vo);
            return vo;
        }).collect(Collectors.toList());

        // 构建分页结果返回 (假设 ResponseResult 能包装分页数据，或者你需要自定义分页返回结构)
        // 这里简单返回 list，实际项目中建议返回包含 total, list, pages 的对象
        return ResponseResult.okResult(voList);
    }
}