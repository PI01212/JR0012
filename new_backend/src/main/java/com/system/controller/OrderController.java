package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.OrderCreateDTO;
import com.system.entity.Order;
import com.system.entity.ResponseResult;
import com.system.entity.User;
import com.system.service.OrderService;
import com.system.utils.AuthUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // 创建订单
    @PostMapping("/create")
    @RequireAuth
    public ResponseResult createOrder(@RequestHeader("Authorization") String authHeader,
                                      @RequestBody OrderCreateDTO orderCreateDTO) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return orderService.createOrder(orderCreateDTO, userId);
        } catch (Exception e) {
            log.error("创建订单出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 获取用户订单列表
    @PostMapping("/list")
    @RequireAuth
    public ResponseResult getUserOrders(@RequestHeader("Authorization") String authHeader,
                                        @RequestParam(required = false) String status,
                                        @RequestParam(defaultValue = "1") Integer pageNum,
                                        @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return orderService.getUserOrders(userId, status, pageNum, pageSize);
        } catch (Exception e) {
            log.error("获取用户订单列表出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 获取订单详情
    @GetMapping("/detail/{orderId}")
    @RequireAuth
    public ResponseResult getOrderDetail(@RequestHeader("Authorization") String authHeader,
                                         @PathVariable Long orderId) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return orderService.getOrderDetail(orderId);
        } catch (Exception e) {
            log.error("获取订单详情出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 取消订单
    @PutMapping("/cancel/{orderId}")
    @RequireAuth
    public ResponseResult cancelOrder(@RequestHeader("Authorization") String authHeader,
                                      @PathVariable Long orderId) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return orderService.cancelOrder(orderId, userId);
        } catch (Exception e) {
            log.error("取消订单出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 确认收货
    @PutMapping("/confirmReceive/{orderId}")
    @RequireAuth
    public ResponseResult confirmReceive(@RequestHeader("Authorization") String authHeader,
                                         @PathVariable Long orderId) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return orderService.confirmReceive(orderId, userId);
        } catch (Exception e) {
            log.error("确认收货出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    /**
     * 修改订单状态
     * 注意：此接口通常用于后台管理系统。
     * 如果是普通用户调用，建议严格限制允许修改的状态（如仅允许“确认收货”）。
     * 这里假设调用者有权限（后续可叠加 @RequireAdmin 等注解）。
     */
    @PutMapping("/updateStatus/{orderId}")
    @RequireAuth
    public ResponseResult updateOrderStatus(@RequestHeader("Authorization") String authHeader,
                                            @PathVariable Long orderId,
                                            @RequestParam String newStatus) {
        try {
            // 获取当前操作人ID（用于记录日志或权限校验）
            Long currentUserId = AuthUtils.getCurrentUserId();

            // 调用 Service 层逻辑
            return orderService.adminUpdateOrderStatus(orderId, newStatus, currentUserId);
        } catch (IllegalArgumentException e) {
            // 捕获业务逻辑错误（如非法状态流转）
            log.warn("非法的状态修改请求: orderId={}, newStatus={}, error={}", orderId, newStatus, e.getMessage());
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.PARAM_INVALID, e.getMessage());
        } catch (Exception e) {
            log.error("修改订单状态出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR, "系统繁忙，修改失败");
        }
    }
    @GetMapping("/list-simpleorder")
    public ResponseResult getSimpleUserList() {
        List<Order> orders = orderService.list();
        // 可以只返回必要字段，如 id, name, number
        return ResponseResult.okResult(orders);
    }
    //用户支付接口
    @PutMapping("/status/{orderId}")
    @RequireAuth
    public ResponseResult UpdateOrderStatus(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long orderId,
            @RequestParam String newStatus) {

        // 基础参数校验
        if (newStatus == null || newStatus.trim().isEmpty()) {
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.PARAM_INVALID, "状态不能为空");
        }

        try {
            Long operatorId = AuthUtils.getCurrentUserId();
            // 调用 Service
            return orderService.UpdateOrderStatus(orderId, newStatus, operatorId);
        } catch (IllegalArgumentException e) {
            // 捕获业务逻辑错误（如：状态不合法、当前状态不允许转换）
            log.warn("非法的状态修改请求: orderId={}, newStatus={}, error={}", orderId, newStatus, e.getMessage());
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.PARAM_INVALID, e.getMessage());
        } catch (Exception e) {
            log.error("支付出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }

    }
    /**
     * 【管理员/后台】获取所有订单列表（可筛选用户、状态）
     * 路径：GET /order/admin/all
     * 参数：userId(可选，查特定用户), status(可选), pageNum, pageSize
     */
    @GetMapping("/admin/all")
    @RequireAuth // 如果有 @RequireAdmin 注解，请替换或叠加在此处
    public ResponseResult getAllOrders(
            @RequestParam(required = false) Long userId, // 允许管理员查特定用户
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            // 管理员可以看到所有数据，所以 userId 传 null 表示查全部
            // 如果前端传了 userId，则查该用户的
            return orderService.getAllOrders(userId, status, pageNum, pageSize);
        } catch (Exception e) {
            log.error("管理员获取所有订单列表出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    @GetMapping("/admin/list")
    @RequireAuth
    public ResponseResult adminGetAllOrders(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String orderNumber, // 建议把 orderNumber 放在 status 前面，对应 Service 参数顺序
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Long currentUserId = AuthUtils.getCurrentUserId();
            // 确保参数传递顺序与 Service 定义一致
            return orderService.adminGetAllOrders(userId, orderNumber, status, pageNum, pageSize, currentUserId);
        } catch (Exception e) {
            log.error("管理员获取订单列表出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    /**
     * 【管理员】修改订单状态
     * 路径：PUT /order/admin/status/{orderId}
     * 功能：直接将订单修改为指定状态（如：SHIPPED, COMPLETED, CANCELLED）
     * 注意：具体允许的状态流转限制应在 Service 层控制
     */
    @PutMapping("/admin/status/{orderId}")
    @RequireAuth // TODO: 强烈建议替换为 @RequireAdmin
    public ResponseResult adminUpdateOrderStatus(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable Long orderId,
            @RequestParam String newStatus) {

        // 基础参数校验
        if (newStatus == null || newStatus.trim().isEmpty()) {
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.PARAM_INVALID, "状态不能为空");
        }

        try {
            Long operatorId = AuthUtils.getCurrentUserId();
            // 调用 Service
            return orderService.adminUpdateOrderStatus(orderId, newStatus, operatorId);
        } catch (IllegalArgumentException e) {
            // 捕获业务逻辑错误（如：状态不合法、当前状态不允许转换）
            log.warn("非法的状态修改请求: orderId={}, newStatus={}, error={}", orderId, newStatus, e.getMessage());
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.PARAM_INVALID, e.getMessage());
        } catch (Exception e) {
            log.error("管理员修改订单状态出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }

    }

}
