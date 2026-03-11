package com.system.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStatsVO {
    // 1. 核心指标
    private Long totalOrderCount;      // 订单总量
    private BigDecimal totalGMV;       // 成交总金额 (Gross Merchandise Volume)
    private Double orderCompletionRate;// 订单完成率 (%)

    // 2. 服务指标
    private Double complaintRate;      // 投诉率 (投诉数/总订单数)
    private Double positiveReviewRate; // 好评率 (4-5星评价数 / 总评价数)

    // 3. 图表数据 - 销量排行 (品类)
    private List<CategorySalesVO> categorySalesRank;
    private List<TimeSalesRankVO> timeSalesRank;
    // 4. 图表数据 - 时间趋势 (近7天订单量/金额)
    private List<DateTrendVO> dailyTrend;
}
