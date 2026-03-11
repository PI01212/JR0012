package com.system.service.Impl;


import com.system.vo.CategorySalesVO;
import com.system.vo.DashboardStatsVO;
import com.system.vo.DateTrendVO;
import com.system.vo.TimeSalesRankVO;
import com.system.mapper.StatisticsMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class StatisticsService {

    @Autowired
    private StatisticsMapper statisticsMapper;

    public DashboardStatsVO getDashboardStats() {
        DashboardStatsVO vo = new DashboardStatsVO();

        // ==========================
        // 1. 核心订单指标 (总量、GMV、完成率)
        // ==========================
        Long totalOrders = statisticsMapper.countTotalOrders();
        BigDecimal totalGMV = statisticsMapper.sumTotalGMV();
        Long completedOrders = statisticsMapper.countCompletedOrders();

        // 设置基础数值，防止 null
        vo.setTotalOrderCount(totalOrders != null ? totalOrders : 0L);
        vo.setTotalGMV(totalGMV != null ? totalGMV : BigDecimal.ZERO);

        // 计算订单完成率
        double completionRate = 0.0;
        if (totalOrders != null && totalOrders > 0) {
            completionRate = new BigDecimal(completedOrders != null ? completedOrders : 0)
                    .divide(new BigDecimal(totalOrders), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(100))
                    .doubleValue();
        }
        vo.setOrderCompletionRate(completionRate);

        // ==========================
        // 2. 服务指标 (投诉率、好评率)
        // ==========================
        Long totalComplaints = statisticsMapper.countTotalComplaints();
        Long totalReviews = statisticsMapper.countTotalReviews();
        Long positiveReviews = statisticsMapper.countPositiveReviews();

        // 计算投诉率 (投诉数 / 总订单数)
        double complaintRate = 0.0;
        if (totalOrders != null && totalOrders > 0) {
            complaintRate = new BigDecimal(totalComplaints != null ? totalComplaints : 0)
                    .divide(new BigDecimal(totalOrders), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(100))
                    .doubleValue();
        }
        vo.setComplaintRate(complaintRate);

        // 计算好评率 (好评数 / 总评价数)
        double positiveReviewRate = 0.0;
        if (totalReviews != null && totalReviews > 0) {
            positiveReviewRate = new BigDecimal(positiveReviews != null ? positiveReviews : 0)
                    .divide(new BigDecimal(totalReviews), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal(100))
                    .doubleValue();
        }
        vo.setPositiveReviewRate(positiveReviewRate);

        // ==========================
        // 3. 订单完成趋势 (近7天折线图数据)
        // ==========================
        List<DateTrendVO> dailyTrend = statisticsMapper.getDailyTrend();
        // 如果数据库没数据，返回空列表而不是 null，防止前端报错
        vo.setDailyTrend(dailyTrend != null ? dailyTrend : Collections.emptyList());

        // ==========================
        // 4. 按时间统计生鲜销量排行 (柱状图/列表数据)
        // ==========================
        List<TimeSalesRankVO> rawRankList = statisticsMapper.getTimeSalesRank();

        if (rawRankList != null && !rawRankList.isEmpty()) {
            // 业务逻辑优化：限制每天只显示销量前 3 的商品，避免数据过多
            List<TimeSalesRankVO> filteredRankList = rawRankList.stream()
                    .collect(Collectors.groupingBy(TimeSalesRankVO::getDateStr)) // 1. 按日期分组
                    .entrySet().stream()
                    .flatMap(entry -> entry.getValue().stream()
                            .sorted((a, b) -> b.getTotalSales().compareTo(a.getTotalSales())) // 2. 组内按销量倒序
                            .limit(3) // 3. 取前3名
                    )
                    .sorted((a, b) -> a.getDateStr().compareTo(b.getDateStr())) // 4. 最终按日期正序排列
                    .collect(Collectors.toList());

            vo.setTimeSalesRank(filteredRankList);
        } else {
            vo.setTimeSalesRank(Collections.emptyList());
        }

        log.info("统计数据生成成功: 订单={}, GMV={}, 完成率={}%, 投诉率={}%, 好评率={}% ",
                vo.getTotalOrderCount(), vo.getTotalGMV(),
                String.format("%.2f", vo.getOrderCompletionRate()),
                String.format("%.2f", vo.getComplaintRate()),
                String.format("%.2f", vo.getPositiveReviewRate()));

        return vo;
    }
}