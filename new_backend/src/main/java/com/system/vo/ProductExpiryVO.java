package com.system.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductExpiryVO {
    private Long id;
    private String name;
    private String imageUrl;
    private Integer stock;
    private BigDecimal price;
    private LocalDateTime expiryDate;

    // 计算字段
    private Long daysRemaining;
    private String expiryStatus;
    private String suggestion;
}