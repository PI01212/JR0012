package com.system.dto;

import lombok.Data;

@Data
public class ReviewDTO {
    private Long orderId;
    private Long productId;
    private Long userId;
    private Integer rating;
    private String content;
    private String imageUrls;        // 逗号分隔的图片URL
}