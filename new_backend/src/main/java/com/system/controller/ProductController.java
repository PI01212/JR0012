package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.ProductSearchDTO;
import com.system.entity.Product;
import com.system.entity.ResponseResult;
import com.system.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    // 搜索商品
    @PostMapping("/search")
    @RequireAuth
    public ResponseResult searchProducts(@RequestBody ProductSearchDTO searchDTO) {
        try {
            return productService.searchProducts(searchDTO);
        } catch (Exception e) {
            log.error("搜索商品出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 获取商品详情
    @GetMapping("/detail/{productId}")
    @RequireAuth
    public ResponseResult getProductDetail(@PathVariable Long productId) {
        try {
            return productService.getProductDetail(productId);
        } catch (Exception e) {
            log.error("获取商品详情出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 获取推荐商品
    @GetMapping("/recommend/{count}")
    @RequireAuth
    public ResponseResult getRecommendProducts(@PathVariable int count) {
        try {
            return productService.getRecommendProducts(count);
        } catch (Exception e) {
            log.error("获取推荐商品出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    /**
     * 添加商品
     * POST /product/add
     */
    @PostMapping("/add")
    @RequireAuth // 通常需要管理员或商家权限
    public ResponseResult addProduct(@RequestBody Product product) {
        try {
            // 在实际场景中，merchantId 应该从当前登录用户的 Token 中获取，而不是前端传参
            // product.setMerchantId(currentUser.getMerchantId());
            return productService.addProduct(product);
        } catch (Exception e) {
            log.error("添加商品出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 更新商品信息
     * PUT /product/update
     */
    @PutMapping("/update")
    @RequireAuth
    public ResponseResult updateProduct(@RequestBody Product product) {
        try {
            return productService.updateProduct(product);
        } catch (Exception e) {
            log.error("更新商品出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 删除商品
     * DELETE /product/delete/{productId}
     */
    @DeleteMapping("/delete/{productId}")
    @RequireAuth
    public ResponseResult deleteProduct(@PathVariable Long productId) {
        try {
            return productService.deleteProduct(productId);
        } catch (Exception e) {
            log.error("删除商品出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 上下架商品
     * PUT /product/status/{productId}?status=上架/下架
     */
    @PutMapping("/status/{productId}")
    @RequireAuth
    public ResponseResult updateProductStatus(@PathVariable Long productId, @RequestParam String status) {
        try {
            return productService.updateProductStatus(productId, status);
        } catch (Exception e) {
            log.error("更新商品状态出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    /**
     * 获取所有商品 (方便管理后台列表展示，可复用 search 接口，也可单独写一个不分页的或简单分页的)
     * 这里演示直接调用 search 接口的一种变体，或者单独列出
     */
    @GetMapping("/list")
    @RequireAuth
    public ResponseResult listProducts(@RequestParam(required = false) Long categoryId,
                                       @RequestParam(required = false) String status,
                                       @RequestParam(defaultValue = "1") Integer pageNum,
                                       @RequestParam(defaultValue = "10") Integer pageSize) {
        ProductSearchDTO dto = new ProductSearchDTO();
        dto.setCategoryId(categoryId);
        dto.setStatus(status);
        dto.setPageNum(pageNum);
        dto.setPageSize(pageSize);
        // 默认按时间倒序
        dto.setSortBy("create_time");

        return productService.searchProducts(dto);
    }
    /**
     * 获取生鲜保质期预警列表
     * GET /product/expiry-warning?days=7&includeExpired=true
     *
     * @param days 查询未来多少天内的预警 (默认 7)
     * @param includeExpired 是否包含已过期的商品 (默认 true)
     */
    @GetMapping("/expiry-warning")
    @RequireAuth
    public ResponseResult getExpiryWarning(
            @RequestParam(defaultValue = "7") Integer days,
            @RequestParam(defaultValue = "true") Boolean includeExpired) {
        return productService.getExpiryWarningList(days, includeExpired);
    }

    /**
     * 检查单个商品的保质期状态
     * GET /product/{id}/expiry-check
     */
    @GetMapping("/{id}/expiry-check")
    @RequireAuth
    public ResponseResult checkSingleProductExpiry(@PathVariable Long id) {
        // 这里可以复用上面的逻辑，或者单独查一个
        // 为简化代码，假设你有一个 getById 方法，然后在外面转 VO
        // 或者直接调用 service 的一个新方法
        return productService.checkProductExpiryById(id);
    }
}
