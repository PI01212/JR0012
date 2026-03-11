package com.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ComplaintVO {
    private Long id;
    private Long orderId;
    private Long userId;
    private String reason;
    private String evidenceUrls;
    private String status;
    private String reply;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}