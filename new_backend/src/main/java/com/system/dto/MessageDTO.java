package com.system.dto;

import lombok.Data;


@Data
public class MessageDTO {
    private Long id;
    private String title;

    private String content;

    // 1: 公告, 2: 个人消息
    private Integer type;

    // 如果是个人消息，必须指定用户ID
    private Long targetUserId;

    // 是否置顶
    private Integer isTop = 0;
}