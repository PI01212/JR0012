package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.entity.CartItem;
import com.system.entity.ResponseResult;

public interface CartService extends IService<CartItem> {
    ResponseResult addToCart(Long userId, Long productId, Integer quantity);
    ResponseResult updateCartItem(Long cartItemId, Integer quantity);
    ResponseResult removeFromCart(Long cartItemId);
    ResponseResult clearCart(Long userId);
    ResponseResult getCartItems(Long userId);
    ResponseResult selectCartItem(Long cartItemId, Boolean selected);
    ResponseResult checkoutCart(Long userId, Long addressId, String note, String paymentMethod);
}

