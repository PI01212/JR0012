package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.OrderCreateDTO;
import com.system.entity.Order;
import com.system.entity.ResponseResult;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Service;

@Service
public interface OrderService extends IService<Order> {
    ResponseResult createOrder(OrderCreateDTO orderCreateDTO, Long userId);
    ResponseResult getUserOrders(Long userId, String status, Integer pageNum, Integer pageSize);
    ResponseResult getOrderDetail(Long orderId);
    ResponseResult cancelOrder(Long orderId, Long userId);
    ResponseResult confirmReceive(Long orderId, Long userId);
    ResponseResult updateOrderStatus(Long orderId, String newStatus);

    ResponseResult adminUpdateOrderStatus(Long orderId, String newStatus, Long currentUserId);

    ResponseResult getAllOrders(Long userId, String status, Integer pageNum, Integer pageSize);

    ResponseResult adminGetAllOrders(Long userId,String orderNumber, String status, Integer pageNum, Integer pageSize, Long currentUserId);

    ResponseResult adminShipOrder(Long orderId, String logisticsCompany, String trackingNo, Long operatorId);

    ResponseResult UpdateOrderStatus(Long orderId, String newStatus, Long operatorId);
}
