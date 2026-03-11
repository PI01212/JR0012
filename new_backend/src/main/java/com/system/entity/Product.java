package com.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;           // 商品名称
    private String description;    // 商品描述
    private Long categoryId;       // 商品分类ID
    private BigDecimal price;      // 价格
    private Integer stock;         // 库存
    private Integer salesVolume;   // 销量
    private Double averageRating;  // 平均评分
    private Integer viewCount;     // 浏览次数
    private LocalDateTime freshDate; // 新鲜度日期
    private LocalDateTime expiryDate; // 保质期
    private String imageUrl;       // 图片地址
    private String specifications; // 规格
    private String status;         // 状态 (上架/下架)
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}