package com.system.dto;

import lombok.Data;

@Data
public class ComplaintDTO {
    private Long orderId;
    private String reason;
    private String evidenceUrls;     // 逗号分隔的证据图片URL
}
