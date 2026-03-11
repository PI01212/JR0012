package com.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import com.system.entity.Order;
import com.system.vo.CategorySalesVO;
import com.system.vo.DateTrendVO;
import com.system.vo.TimeSalesRankVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface StatisticsMapper extends BaseMapper<Order> {

    // 1. 统计订单总量
    @Select("SELECT COUNT(*) FROM `order` WHERE status != 'CANCELLED'")
    Long countTotalOrders();

    // 2. 统计成交总金额 (假设已完成和已支付的算成交)
    // 状态需根据你的业务定义调整，如 'COMPLETED', 'PAID', 'SHIPPED'
    @Select("SELECT IFNULL(SUM(total_amount), 0) FROM `order` WHERE status IN ('COMPLETED', 'PAID', 'SHIPPED', 'RECEIVED')")
    BigDecimal sumTotalGMV();

    // 3. 统计已完成订单数 (用于计算完成率)
    @Select("SELECT COUNT(*) FROM `order` WHERE status = 'COMPLETED'")
    Long countCompletedOrders();

    // 4. 统计投诉总数
    @Select("SELECT COUNT(*) FROM complaint")
    Long countTotalComplaints();

    // 5. 统计评价总数及好评数 (rating >= 4)
    @Select("SELECT COUNT(*) FROM review")
    Long countTotalReviews();

    @Select("SELECT COUNT(*) FROM review WHERE rating >= 4")
    Long countPositiveReviews();

    // 6. 按品类统计销量排行 (需要关联 order_item 和 product 表)
    /**
     * 按时间统计生鲜商品销量排行
     * 逻辑：查询最近 7 天，每天销量最高的前 N 个商品
     * 注意：需要关联 order_item 和 product 表
     */
    @Select("""
        SELECT 
            DATE(o.create_time) AS dateStr,
            p.id AS productId,
            p.name AS productName,
            SUM(oi.quantity) AS totalSales,
            SUM(oi.quantity * oi.price) AS totalAmount
        FROM `order` o
        JOIN order_item oi ON o.id = oi.order_id
        JOIN product p ON oi.product_id = p.id
        WHERE o.status != 'CANCELLED' 
          AND o.create_time >= DATE_SUB(NOW(), INTERVAL 7 DAY)
          -- 如果需要限定“生鲜”分类，假设 category_id = 1 是生鲜，请取消下面注释并修改 ID
          -- AND p.category_id = 1 
        GROUP BY DATE(o.create_time), p.id, p.name
        ORDER BY dateStr ASC, totalSales DESC
    """)
    List<TimeSalesRankVO> getTimeSalesRank();

    // 7. 按时间统计 (近7天)
    @Select("""
        SELECT 
            DATE(create_time) as date,
            COUNT(*) as orderCount,
            SUM(total_amount) as amount
        FROM `order`
        WHERE create_time >= DATE_SUB(NOW(), INTERVAL 7 DAY)
        AND status != 'CANCELLED'
        GROUP BY DATE(create_time)
        ORDER BY date ASC
    """)
    List<DateTrendVO> getDailyTrend();
}