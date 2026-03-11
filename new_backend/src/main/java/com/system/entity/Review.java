package com.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("review")
public class Review {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;
    private Long userId;
    private Long productId;
    private Integer rating;          // 星级评分 (1-5)
    private String content;          // 评价内容
    private String imageUrls;
    private String reply;
    // 评价图片URL (JSON字符串)
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}