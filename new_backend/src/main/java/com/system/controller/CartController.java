package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.CartService;
import com.system.utils.AuthUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/cart")

public class CartController {

    @Autowired
    private CartService cartService;

    // 添加商品到购物车
    @PostMapping("/add")
    @RequireAuth
    public ResponseResult addToCart(@RequestHeader("Authorization") String authHeader,
                                    @RequestParam Long productId,
                                    @RequestParam Integer quantity) {
        try {
            // 从token中提取用户ID，这里简化处理
            Long userId = AuthUtils.getCurrentUserId();
            return cartService.addToCart(userId, productId, quantity);
        } catch (Exception e) {
            log.error("添加商品到购物车出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 更新购物车商品数量
    @PutMapping("/update/{cartItemId}")
    @RequireAuth
    public ResponseResult updateCartItem(@RequestHeader("Authorization") String authHeader,
                                         @PathVariable Long cartItemId,
                                         @RequestParam Integer quantity) {
        try {
            return cartService.updateCartItem(cartItemId, quantity);
        } catch (Exception e) {
            log.error("更新购物车商品数量出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 从购物车删除商品
    @DeleteMapping("/remove/{cartItemId}")
    @RequireAuth
    public ResponseResult removeFromCart(@RequestHeader("Authorization") String authHeader,
                                         @PathVariable Long cartItemId) {
        try {
            return cartService.removeFromCart(cartItemId);
        } catch (Exception e) {
            log.error("从购物车删除商品出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 清空购物车
    @DeleteMapping("/clear")
    @RequireAuth
    public ResponseResult clearCart(@RequestHeader("Authorization") String authHeader) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return cartService.clearCart(userId);
        } catch (Exception e) {
            log.error("清空购物车出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    /**
     * 获取购物车商品列表
     * 自动从当前登录上下文获取用户ID
     */
    @GetMapping("/items")
    @RequireAuth
    public ResponseResult getCartItems() {
        // 从 ThreadLocal 获取当前用户 ID
        Long userId = AuthUtils.getCurrentUserId();

        // 防御性编程：理论上如果有 @RequireAuth 和拦截器，这里不会为 null
        if (userId == null) {
            log.warn("检测到未登录用户尝试访问受保护接口 /cart/items");
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN, "用户未登录");
        }

        log.info("用户 ID: {} 正在获取购物车列表", userId);
        return cartService.getCartItems(userId);
    }

    // 选择/取消选择购物车商品
    @PutMapping("/select/{cartItemId}")
    @RequireAuth
    public ResponseResult selectCartItem(@RequestHeader("Authorization") String authHeader,
                                         @PathVariable Long cartItemId,
                                         @RequestParam Boolean selected) {
        try {
            return cartService.selectCartItem(cartItemId, selected);
        } catch (Exception e) {
            log.error("选择购物车商品出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 结算购物车
    @PostMapping("/checkout")
    @RequireAuth
    public ResponseResult checkoutCart(@RequestHeader("Authorization") String authHeader,
                                       @RequestParam Long addressId,
                                       @RequestParam(required = false) String note,
                                       @RequestParam String paymentMethod) {
        try {
            Long userId = 1L; // 实际应用中从JWT token解析用户ID
            // 注意：这里缺少购物车项ID列表，实际应用中需要传递
            return cartService.checkoutCart(userId, addressId, note, paymentMethod);
        } catch (Exception e) {
            log.error("结算购物车出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
}
