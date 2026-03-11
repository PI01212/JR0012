package com.system.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MessageVO {
    private Long id;
    private String title;
    private String content;
    private Integer type;
    private String typeName; // "店铺公告" 或 "个人消息"

    private Long senderId;
    private String senderName; // 发送者名称

    private Integer isTop;
    private Integer status;
    private LocalDateTime createTime;

    // --- 针对当前查看用户的状态 ---
    private Boolean isRead;      // 当前用户是否已读
    private LocalDateTime readTime; // 阅读时间
}