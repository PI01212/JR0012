package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.MessageDTO;
import com.system.entity.ResponseResult;
import com.system.entity.SystemMessage;

public interface SystemMessageService extends IService<SystemMessage> {
    ResponseResult saveOrUpdateMessage(MessageDTO dto, Long currentUserId);

    ResponseResult deleteMessage(Long id);

    ResponseResult toggleTop(Long id, Integer isTop);

    ResponseResult getMessageList(Long currentUserId, Integer type, String keyword, Integer pageNum, Integer pageSize, boolean isAdmin);

    ResponseResult markAsRead(Long id, Long currentUserId);

    ResponseResult markAllAsRead(Long currentUserId);
}
