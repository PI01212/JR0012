// src/main/java/com/system/controller/ComplaintController.java
package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.ComplaintDTO;
import com.system.entity.ResponseResult;
import com.system.service.ComplaintService;
import com.system.utils.AuthUtils;

import com.system.enums.AppHttpCodeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/complaint")
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    /**
     * 用户提交投诉
     * POST /complaint/add
     */
    @PostMapping("/add")
    @RequireAuth
    public ResponseResult addComplaint(@RequestBody ComplaintDTO dto) {
        Long userId = AuthUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }
        return complaintService.submitComplaint(dto, userId);
    }

    /**
     * 商家/管理员回复投诉
     * PUT /complaint/reply
     */
    @PutMapping("/reply")
    @RequireAuth
    public ResponseResult replyComplaint(@RequestParam Long id, @RequestParam String reply) {
        Long operatorId = AuthUtils.getCurrentUserId();
        // 这里可以加权限校验，比如只有 admin 或商家才能回复
        if (operatorId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }
        return complaintService.replyComplaint(id, reply, operatorId);
    }

    /**
     * 更新投诉状态 (通常由管理员操作)
     * PUT /complaint/status
     */
    @PutMapping("/status")
    @RequireAuth
    public ResponseResult updateStatus(@RequestParam Long id, @RequestParam String status) {
        return complaintService.updateStatus(id, status);
    }

    /**
     * 删除投诉
     * DELETE /complaint/{id}
     */
    @DeleteMapping("/{id}")
    @RequireAuth
    public ResponseResult deleteComplaint(@PathVariable Long id) {
        return complaintService.deleteComplaint(id);
    }

    /**
     * 获取投诉详情
     * GET /complaint/{id}
     */
    @GetMapping("/{id}")@RequireAuth

    public ResponseResult getComplaintById(@PathVariable Long id) {
        return complaintService.getComplaintById(id);
    }

    /**
     * 分页查询投诉列表
     * GET /complaint/list?pageNum=1&pageSize=10&status=待处理
     */
    @GetMapping("/list")
    @RequireAuth
    public ResponseResult getComplaintList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long orderId) {
        return complaintService.getComplaintPage(pageNum, pageSize, status, orderId);
    }
}