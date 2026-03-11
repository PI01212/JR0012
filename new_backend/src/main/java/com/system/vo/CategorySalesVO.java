package com.system.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 品类销量排行项
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategorySalesVO {
    private String categoryName; // 分类名称 (需要关联分类表，这里暂用 categoryId 或名称)
    private Long categoryId;
    private Long salesVolume;    // 销量
    private BigDecimal salesAmount; // 销售额
}