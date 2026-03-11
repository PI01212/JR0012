package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.ComplaintDTO;
import com.system.entity.Complaint;
import com.system.entity.ResponseResult;


public interface ComplaintService {

    /**
     * 用户提交投诉 (新增)
     */
    ResponseResult submitComplaint(ComplaintDTO dto, Long currentUserId);

    /**
     * 商家/管理员回复投诉 (修改)
     */
    ResponseResult replyComplaint(Long id, String reply, Long operatorId);

    /**
     * 更新投诉状态 (修改)
     */
    ResponseResult updateStatus(Long id, String status);

    /**
     * 删除投诉 (逻辑删除或物理删除，视需求而定)
     */
    ResponseResult deleteComplaint(Long id);

    /**
     * 获取投诉详情
     */
    ResponseResult getComplaintById(Long id);

    /**
     * 分页查询投诉列表 (支持按状态、订单号过滤)
     */
    ResponseResult getComplaintPage(Integer pageNum, Integer pageSize, String status, Long orderId);
}