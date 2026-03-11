package com.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.system.entity.OrderItem;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
    /**
     * 批量插入订单项
     */
    @Insert("<script>" +
            "INSERT INTO order_item (order_id, product_id, quantity, price, product_name, product_image, create_time, update_time) " +
            "VALUES " +
            "<foreach collection='list' item='item' separator=','>" +
            "(#{item.orderId}, #{item.productId}, #{item.quantity}, #{item.price}, #{item.productName}, #{item.productImage}, #{item.createTime}, #{item.updateTime})" +
            "</foreach>" +
            "</script>")
    int insertBatchSomeColumn(@Param("list") List<OrderItem> orderItems);
}