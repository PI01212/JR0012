package com.system.controller;

import com.system.dto.ProductSearchDTO;
import com.system.entity.ResponseResult;
import com.system.service.OrderService;
import com.system.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/merchant")
public class MerchantController {

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderService orderService;

    // 商家商品管理 - 获取商品列表
    @PostMapping("/products")
    public ResponseResult getMerchantProducts(@RequestHeader("Authorization") String authHeader,
                                              @RequestBody ProductSearchDTO searchDTO) {
        try {
            // 实际应用中应从token获取商家ID并过滤商品
            return productService.searchProducts(searchDTO);
        } catch (Exception e) {
            log.error("获取商家商品列表出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 商家订单管理 - 获取订单列表
    @PostMapping("/orders")
    public ResponseResult getMerchantOrders(@RequestHeader("Authorization") String authHeader,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(defaultValue = "1") Integer pageNum,
                                            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Long merchantId = 1L; // 实际应用中从JWT token解析商家ID
            // 实现商家订单查询逻辑
            return ResponseResult.okResult("商家订单列表");
        } catch (Exception e) {
            log.error("获取商家订单列表出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
}
