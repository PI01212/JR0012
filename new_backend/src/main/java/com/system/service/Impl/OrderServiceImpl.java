package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.OrderCreateDTO;
import com.system.entity.*;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.*;
import com.system.service.OrderService;
import com.system.utils.AuthUtils;
import dev.langchain4j.agent.tool.P;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private CartItemMapper cartItemMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult createOrder(OrderCreateDTO dto, Long userId) {
        // 1. 参数校验
        if (CollectionUtils.isEmpty(dto.getCartItemIds())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "购物车项不能为空");
        }

        // 2. 查询购物车项 (确保属于当前用户)
        LambdaQueryWrapper<CartItem> cartWrapper = new LambdaQueryWrapper<>();
        cartWrapper.in(CartItem::getId, dto.getCartItemIds())
                .eq(CartItem::getUserId, userId);
        List<CartItem> cartItems = cartItemMapper.selectList(cartWrapper);

        if (cartItems.size() != dto.getCartItemIds().size()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "部分购物车项不存在或已被移除");
        }

        // 3. 查询商品详情
        List<Long> productIds = cartItems.stream()
                .map(CartItem::getProductId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<Product> productWrapper = new LambdaQueryWrapper<>();
        productWrapper.in(Product::getId, productIds);
        List<Product> products = productMapper.selectList(productWrapper);

        if (products.isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "商品不存在");
        }

        // 转为 Map: productId -> Product
        Map<Long, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        // 4. 数据组装 (OrderItems)
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            Product product = productMap.get(cartItem.getProductId());
            if (product == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "商品ID:" + cartItem.getProductId() + "信息缺失");
            }

            // 计算总价
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);

            // 构建 OrderItem
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(product.getPrice());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(null);

            orderItems.add(orderItem);
        }

        // 5. 构建 Order 主表对象
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNumber("ORD" + System.currentTimeMillis() + (int)(Math.random() * 1000));
        order.setStatus("待支付");
        order.setTotalAmount(totalAmount);
        order.setNote(dto.getNote());
        order.setPaymentMethod(dto.getPaymentMethod());
        order.setReceiverName(dto.getReceiverName());
        order.setReceiverPhone(dto.getReceiverPhone());
        order.setReceiverProvince(dto.getReceiverProvince());
        order.setReceiverCity(dto.getReceiverCity());
        order.setReceiverDistrict(dto.getReceiverDistrict());
        order.setReceiverDetailAddress(dto.getReceiverDetailAddress());
        order.setPayTime(LocalDateTime.now());
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        // 6. 插入订单主表
        int orderResult = orderMapper.insert(order);
        if (orderResult <= 0) {
            throw new RuntimeException("创建订单主表失败");
        }

        // 7. 插入订单项
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }

        // 将订单项设置回订单对象，以便返回给前端
        order.setOrderItems(orderItems);

        return ResponseResult.okResult(order);
    }

    @Override
    public ResponseResult getUserOrders(Long userId, String status, Integer pageNum, Integer pageSize) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);

        if (status != null && !status.isEmpty()) {
            wrapper.eq(Order::getStatus, status);
        }

        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> ordersPage = orderMapper.selectPage(page, wrapper);
        List<Order> orders = ordersPage.getRecords();

        if (!orders.isEmpty()) {
            // 一次性查出所有相关订单项
            List<Long> orderIds = orders.stream().map(Order::getId).collect(Collectors.toList());
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.in(OrderItem::getOrderId, orderIds);
            List<OrderItem> allItems = orderItemMapper.selectList(itemWrapper);

            // 内存分组: orderId -> List<OrderItem>
            Map<Long, List<OrderItem>> itemsMap = allItems.stream()
                    .collect(Collectors.groupingBy(OrderItem::getOrderId));

            // 组装
            for (Order order : orders) {
                order.setOrderItems(itemsMap.getOrDefault(order.getId(), new ArrayList<>()));
            }
        }

        return ResponseResult.okResult(ordersPage);
    }

    @Override
    public ResponseResult getOrderDetail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "订单不存在");
        }

        Long currentUserId = AuthUtils.getCurrentUserId();
        if (currentUserId == null || !order.getUserId().equals(currentUserId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.FORBIDDEN, "无权查看该订单");
        }

        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderId, orderId);
        List<OrderItem> orderItems = orderItemMapper.selectList(itemWrapper);
        order.setOrderItems(orderItems);

        return ResponseResult.okResult(order);
    }

    @Override
    public ResponseResult cancelOrder(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "订单不存在或无权限");
        }
        if (!"待支付".equals(order.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "只有待支付订单可取消");
        }

        order.setStatus("已取消");
        order.setUpdateTime(LocalDateTime.now());

        return this.updateById(order) ? ResponseResult.okResult() : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "取消失败");
    }

    @Override
    public ResponseResult confirmReceive(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "订单不存在或无权限");
        }
        if (!"待收货".equals(order.getStatus())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "只有待收货订单可确认");
        }

        order.setStatus("已完成");
        order.setReceiveTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        return this.updateById(order) ? ResponseResult.okResult() : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "确认收货失败");
    }

    @Override
    public ResponseResult updateOrderStatus(Long orderId, String newStatus) {
        // 占位方法
        return ResponseResult.okResult();
    }
    // 在 com.system.service.Impl.OrderServiceImpl 类中添加：

    @Override
    @Transactional
    public ResponseResult adminUpdateOrderStatus(Long orderId, String newStatus, Long operatorId) {
        // 1. 【权限校验】确保操作者是管理员
        User currentUser = userMapper.selectById(operatorId);
        if (currentUser == null || !"admin".equals(currentUser.getRole())) {
            throw new IllegalArgumentException("权限不足：只有管理员可以修改订单状态");
        }

        // 2. 查询原订单
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }

        String currentStatus = order.getStatus();

        // 3. 【业务规则校验】防止非法状态流转
        // 示例规则（根据你的实际业务调整）：

        // 规则 A: 已取消的订单不能再修改
        if ("已取消".equals(currentStatus)) {
            throw new IllegalArgumentException("订单已取消，无法修改状态");
        }

        // 规则 B: 已完成的订单通常只能维持完成或售后，不能随意改回待支付等
        if ("已完成".equals(currentStatus) && !"REFUNDED".equals(newStatus)) {
            throw new IllegalArgumentException("订单已完成，无法修改为：" + newStatus);
        }
        Order updateEntity = new Order();
        updateEntity.setId(orderId);
        updateEntity.setStatus(newStatus);
        if ("已发货".equals(currentStatus)) {
            updateEntity.setDeliveryTime(LocalDateTime.now());
        }
        if ("已完成".equals(newStatus)) {
            updateEntity.setReceiveTime(LocalDateTime.now());
        }


        int rows = orderMapper.updateById(updateEntity);

        if (rows == 0) {
            throw new RuntimeException("状态更新失败，可能数据已被修改");
        }

        log.info("管理员 [ID={}] 强制修改订单 [ID={}] 状态：{} -> {}",
                operatorId, orderId, currentStatus, newStatus);

        return ResponseResult.okResult("状态修改成功");
    }
    /**
     * 【管理员】获取所有订单列表
     * @param filterUserId 如果非 null，则只查该用户的订单；如果为 null，查所有
     */
    @Override
    public ResponseResult getAllOrders(Long filterUserId, String status, Integer pageNum, Integer pageSize) {
        // 不强制限制 userId，由参数决定
        return queryOrderPage(filterUserId, status, pageNum, pageSize);
    }

    /**
     * 通用查询逻辑：分页 + 条件筛选 + 关联订单项
     */
    private ResponseResult queryOrderPage(Long filterUserId, String status, Integer pageNum, Integer pageSize) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        // 1. 条件构建
        if (filterUserId != null) {
            wrapper.eq(Order::getUserId, filterUserId);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Order::getStatus, status);
        }

        // 2. 排序：按创建时间倒序
        wrapper.orderByDesc(Order::getCreateTime);

        // 3. 执行分页查询
        Page<Order> ordersPage = orderMapper.selectPage(page, wrapper);
        List<Order> orders = ordersPage.getRecords();

        // 4. 如果有关联数据，批量查询订单项并组装
        if (!CollectionUtils.isEmpty(orders)) {
            fillOrderItems(orders);
        }

        return ResponseResult.okResult(ordersPage);
    }

    /**
     * 辅助方法：批量填充订单项 (解决 N+1 问题)
     */
    private void fillOrderItems(List<Order> orders) {
        List<Long> orderIds = orders.stream()
                .map(Order::getId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.in(OrderItem::getOrderId, orderIds);

        List<OrderItem> allItems = orderItemMapper.selectList(itemWrapper);

        if (!CollectionUtils.isEmpty(allItems)) {
            // 内存分组：orderId -> List<OrderItem>
            Map<Long, List<OrderItem>> itemsMap = allItems.stream()
                    .collect(Collectors.groupingBy(OrderItem::getOrderId));

            // 组装到 Order 对象中
            for (Order order : orders) {
                List<OrderItem> items = itemsMap.get(order.getId());
                order.setOrderItems(items != null ? items : new ArrayList<>());
            }
        } else {
            // 如果没有订单项，也初始化空列表，避免前端空指针
            for (Order order : orders) {
                order.setOrderItems(new ArrayList<>());
            }
        }
    }
    @Override
    public ResponseResult adminGetAllOrders(Long userId, String orderNumber, String status, Integer pageNum, Integer pageSize, Long currentUserId) {
        // 1. 【权限校验】
        User currentUser = userMapper.selectById(currentUserId);
        if (currentUser == null || !"admin".equals(currentUser.getRole())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }

        // 2. 查询订单主表 (分页)
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();

        // 用户ID筛选
        if (userId != null) {
            wrapper.eq(Order::getUserId, userId);
        }

        // 状态筛选
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Order::getStatus, status);
        }

        // 🛠️ 订单号筛选 (已修复)
        // 逻辑：当 orderNumber 不为 null 且 不为空字符串 时，执行查询
        if (orderNumber != null && !orderNumber.trim().isEmpty()) {
            // 方案 A: 精确匹配 (必须完全一致)
            // wrapper.eq(Order::getOrderNumber, orderNumber);

            // 方案 B: 模糊匹配 (推荐，用户输入部分单号也能查到)
            wrapper.like(Order::getOrderNumber, orderNumber.trim());
        }

        // 按创建时间倒序
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> orderPage = orderMapper.selectPage(page, wrapper);

        // 3. 【核心步骤】处理订单项关联
        List<Order> orders = orderPage.getRecords();

        if (orders != null && !orders.isEmpty()) {
            // 3.1 提取所有订单 ID
            List<Long> orderIds = orders.stream()
                    .map(Order::getId)
                    .collect(Collectors.toList());

            // 3.2 批量查询订单项
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.in(OrderItem::getOrderId, orderIds);
            List<OrderItem> allItems = orderItemMapper.selectList(itemWrapper);

            // 3.3 内存组装
            if (allItems != null && !allItems.isEmpty()) {
                Map<Long, List<OrderItem>> itemsMap = allItems.stream()
                        .collect(Collectors.groupingBy(OrderItem::getOrderId));

                for (Order order : orders) {
                    List<OrderItem> items = itemsMap.get(order.getId());
                    order.setOrderItems(items != null ? items : new ArrayList<>());
                }
            } else {
                for (Order order : orders) {
                    order.setOrderItems(new ArrayList<>());
                }
            }
        }

        return ResponseResult.okResult(orderPage);
    }
    @Override
    @Transactional
    public ResponseResult adminShipOrder(Long orderId, String logisticsCompany, String trackingNo, Long operatorId) {
        // 1. 查询订单
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }

        // 2. 状态校验：只有“已支付/待发货”的订单才能发货
        // 假设状态枚举：PENDING_PAY, PAID, SHIPPED, COMPLETED, CANCELLED
        if (!"PAID".equals(order.getStatus())) {
            throw new IllegalArgumentException("当前订单状态为 [" + order.getStatus() + "]，无法执行发货操作（仅待发货订单可操作）");
        }

        // 3. 更新订单信息
        Order updateEntity = new Order();
        updateEntity.setId(orderId);
        updateEntity.setStatus("SHIPPED"); // 设置为已发货

        // 可选：记录操作人
        // updateEntity.setOperatorId(operatorId);

        int rows = orderMapper.updateById(updateEntity);

        if (rows == 0) {
            throw new RuntimeException("发货更新失败");
        }

        log.info("管理员 [ID={}] 已发货订单 [ID={}], 物流：{} {}", operatorId, orderId, logisticsCompany, trackingNo);
        return ResponseResult.okResult("发货成功");
    }

    @Override
    public ResponseResult UpdateOrderStatus(Long orderId, String newStatus, Long operatorId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        // 2. 构建更新对象
        Order updateEntity = new Order();
        updateEntity.setId(orderId);
        updateEntity.setStatus(newStatus);
        int rows = orderMapper.updateById(updateEntity);
        if ("待收货".equals(newStatus)){
            updateEntity.setPayTime(LocalDateTime.now());
        }
        if ("已完成".equals(newStatus)){
            updateEntity.setReceiveTime(LocalDateTime.now());
        }
        if ("已完成".equals(newStatus)) {
            updateEntity.setReceiveTime(LocalDateTime.now());
        }

        if (rows == 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_FOUND,"订单状态更新失败，可能数据已被删除");
        }

        return ResponseResult.okResult("状态修改成功");
    }
}