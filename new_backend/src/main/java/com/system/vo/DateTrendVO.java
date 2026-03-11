package com.system.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DateTrendVO {
    private String date;         // 日期 (yyyy-MM-dd)
    private Long orderCount;     // 订单数
    private BigDecimal amount;   // 金额
}