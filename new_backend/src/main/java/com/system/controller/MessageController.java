package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.MessageDTO;
import com.system.entity.ResponseResult;
import com.system.service.SystemMessageService;
import com.system.utils.AuthUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/message")
public class MessageController {

    @Autowired
    private SystemMessageService messageService;

    /**
     * 【管理员/商家】发布或编辑公告/消息
     */
    @PostMapping("/save")
    @RequireAuth
    public ResponseResult saveMessage(@RequestBody MessageDTO dto) {
        try {
            Long currentUserId = AuthUtils.getCurrentUserId();
            // 这里应该增加角色校验，只有 ADMIN 或 MERCHANT 才能调用
            return messageService.saveOrUpdateMessage(dto, currentUserId);
        } catch (Exception e) {
            log.error("保存消息失败", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 【管理员/商家】删除消息
     */
    @DeleteMapping("/delete/{id}")
    @RequireAuth
    public ResponseResult deleteMessage(@PathVariable Long id) {
        return messageService.deleteMessage(id);
    }

    /**
     * 【管理员/商家】置顶/取消置顶
     * @param isTop 1:置顶, 0:取消
     */
    @PutMapping("/top/{id}")
    @RequireAuth
    public ResponseResult toggleTop(@PathVariable Long id, @RequestParam Integer isTop) {
        return messageService.toggleTop(id, isTop);
    }

    /**
     * 【通用】获取消息列表
     * 管理员：看到所有记录，可筛选 type
     * 用户：看到公告 + 发给自己的消息
     */
    @GetMapping("/list")
    @RequireAuth
    public ResponseResult getList(
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Long currentUserId = AuthUtils.getCurrentUserId();
            // 简单判断角色，实际应从 Token 或 Service 层获取
            boolean isAdmin = checkIfAdmin(currentUserId);
            return messageService.getMessageList(currentUserId, type, keyword, pageNum, pageSize, isAdmin);
        } catch (Exception e) {
            log.error("获取消息列表失败", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 【用户】标记单条消息为已读
     */
    @PostMapping("/read/{id}")
    @RequireAuth
    public ResponseResult markRead(@PathVariable Long id) {
        try {
            Long currentUserId = AuthUtils.getCurrentUserId();
            return messageService.markAsRead(id, currentUserId);
        } catch (Exception e) {
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 【用户】一键已读所有
     */
    @PostMapping("/read/all")
    @RequireAuth
    public ResponseResult markAllRead() {
        try {
            Long currentUserId = AuthUtils.getCurrentUserId();
            return messageService.markAllAsRead(currentUserId);
        } catch (Exception e) {
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 辅助方法：实际项目中请从 UserService 或 Token 解析中获取
    private boolean checkIfAdmin(Long userId) {
        // 伪代码
        return false;
    }
}