package com.system.vo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 按时间统计的销量排行 VO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TimeSalesRankVO {
    private String dateStr;      // 日期 (例如: 2026-03-08)
    private Long productId;      // 商品ID
    private String productName;  // 商品名称
    private Long totalSales;     // 总销量
    private BigDecimal totalAmount; // 总销售额
}