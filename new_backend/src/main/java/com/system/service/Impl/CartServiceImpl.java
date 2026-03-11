package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.entity.*;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.CartItemMapper;
import com.system.mapper.OrderItemMapper;
import com.system.mapper.OrderMapper;
import com.system.mapper.ProductMapper;
import com.system.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl extends ServiceImpl<CartItemMapper, CartItem> implements CartService {

    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;
    @Autowired
    private OrderMapper orderMapper;

    @Override
    public ResponseResult addToCart(Long userId, Long productId, Integer quantity) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "商品不存在");
        }
        if (product.getStock() < quantity) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "库存不足");
        }

        // 检查购物车是否已有该商品
        LambdaQueryWrapper<CartItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CartItem::getUserId, userId)
                .eq(CartItem::getProductId, productId);

        CartItem existingItem = getOne(queryWrapper);
        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            updateById(existingItem);
        } else {
            CartItem newItem = new CartItem();
            newItem.setUserId(userId);
            newItem.setProductId(productId);
            newItem.setQuantity(quantity);
            newItem.setPrice(product.getPrice());
            newItem.setSelected(true); // 默认选中
            save(newItem);
        }

        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult updateCartItem(Long cartItemId, Integer quantity) {
        CartItem item = getById(cartItemId);
        if (item == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "购物车项不存在");
        }

        if (quantity <= 0) {
            removeById(cartItemId);
            return ResponseResult.okResult();
        }

        Product product = productMapper.selectById(item.getProductId());
        if (product.getStock() < quantity) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "库存不足");
        }

        item.setQuantity(quantity);
        updateById(item);
        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult removeFromCart(Long cartItemId) {
        removeById(cartItemId);
        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult clearCart(Long userId) {
        LambdaQueryWrapper<CartItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CartItem::getUserId, userId);
        remove(queryWrapper);
        return ResponseResult.okResult();
    }

    @Override
    public ResponseResult getCartItems(Long userId) {
        LambdaQueryWrapper<CartItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CartItem::getUserId, userId);

        List<CartItem> cartItems = list(queryWrapper);
        if (cartItems.isEmpty()) {
            return ResponseResult.okResult(new ArrayList<>());
        }

        // 获取商品信息
        List<Long> productIds = cartItems.stream()
                .map(CartItem::getProductId)
                .collect(Collectors.toList());
        Map<Long, Product> productMap = productMapper.selectBatchIds(productIds)
                .stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        // 组装返回数据
        List<Object> result = new ArrayList<>();
        for (CartItem item : cartItems) {
            Product product = productMap.get(item.getProductId());
            if (product != null) {
                // 检查库存是否充足
                if (product.getStock() < item.getQuantity()) {
                    item.setQuantity(product.getStock()); // 调整为最大可用库存
                    updateById(item);
                }

                Object cartItemWithProduct = Map.of(
                        "id", item.getId(),
                        "productId", item.getProductId(),
                        "productName", product.getName(),
                        "productImage", product.getImageUrl(),
                        "price", item.getPrice(),
                        "quantity", item.getQuantity(),
                        "selected", item.getSelected(),
                        "subtotal", item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())),
                        "stock", product.getStock()
                );
                result.add(cartItemWithProduct);
            }
        }

        return ResponseResult.okResult(result);
    }

    @Override
    public ResponseResult selectCartItem(Long cartItemId, Boolean selected) {
        CartItem item = getById(cartItemId);
        if (item == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "购物车项不存在");
        }

        item.setSelected(selected);
        updateById(item);
        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult checkoutCart(Long userId, Long addressId, String note, String paymentMethod) {
        // 获取选中的购物车项
        LambdaQueryWrapper<CartItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CartItem::getUserId, userId)
                .eq(CartItem::getSelected, true);

        List<CartItem> selectedItems = list(queryWrapper);
        if (selectedItems.isEmpty()) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "没有选中的商品");
        }

        // 验证库存并计算总价
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem item : selectedItems) {
            Product product = productMapper.selectById(item.getProductId());
            if (product == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "商品不存在");
            }
            if (product.getStock() < item.getQuantity()) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID,
                        "商品 " + product.getName() + " 库存不足");
            }
            totalAmount = totalAmount.add(
                    item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
            );
        }

        // 创建订单
        Order order = new Order();
        order.setOrderNumber("ORD" + System.currentTimeMillis());
        order.setUserId(userId);
        order.setTotalAmount(totalAmount);
        order.setNote(note);
        order.setPaymentMethod(paymentMethod);
        order.setStatus("待支付");
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        // 保存订单
        orderMapper.insert(order);

        // 创建订单项
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem item : selectedItems) {
            Product product = productMapper.selectById(item.getProductId());

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(item.getProductId());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(item.getPrice());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getImageUrl());

            orderItems.add(orderItem);
        }

        // 批量保存订单项 - 使用OrderItemMapper的批量插入
        if (!orderItems.isEmpty()) {
            orderItemMapper.insertBatchSomeColumn(orderItems);
        }

        // 更新商品库存
        for (CartItem item : selectedItems) {
            Product product = productMapper.selectById(item.getProductId());
            if (product != null) {
                product.setStock(product.getStock() - item.getQuantity());
                product.setUpdateTime(LocalDateTime.now());
                productMapper.updateById(product);
            }
        }

        // 清除购物车中的选中项
        List<Long> itemIds = selectedItems.stream().map(CartItem::getId).collect(Collectors.toList());
        removeBatchByIds(itemIds);

        return ResponseResult.okResult(Map.of("orderId", order.getId(), "totalAmount", totalAmount));
    }
}