package com.system.dto;

import lombok.Data;

@Data
public class ProductSearchDTO {
    private String keyword;          // 搜索关键词
    private Long categoryId;         // 商品分类ID
    private String sortBy;           // 排序方式 (price_asc, price_desc, sales, rating)
    private Integer minPrice;        // 最小价格
    private Integer maxPrice;        // 最大价格
    private String status;           // 商品状态
    private Integer pageNum = 1;     // 页码
    private Integer pageSize = 10;   // 每页大小
}
