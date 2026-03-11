package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.ProductSearchDTO;
import com.system.entity.Product;
import com.system.entity.ResponseResult;

public interface ProductService extends IService<Product> {
    ResponseResult searchProducts(ProductSearchDTO searchDTO);
    ResponseResult getProductDetail(Long productId);
    ResponseResult getRecommendProducts(int count);

    // 新增：添加商品
    ResponseResult addProduct(Product product);

    // 新增：更新商品基本信息
    ResponseResult updateProduct(Product product);

    // 新增：删除商品 (逻辑删除或物理删除，这里演示物理删除)
    ResponseResult deleteProduct(Long productId);

    // 新增：上下架商品
    ResponseResult updateProductStatus(Long productId, String status);

    ResponseResult getExpiryWarningList(Integer days, Boolean includeExpired);

    ResponseResult checkProductExpiryById(Long id);
}