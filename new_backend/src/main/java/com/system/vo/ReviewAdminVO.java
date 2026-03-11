package com.system.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReviewAdminVO {
    private Long id;
    private Long orderId;
    private Long userId;
    private Long productId;
    private Integer rating;          // 1-5星
    private String content;          // 评价内容
    private String imageUrls;        // 图片JSON
    private String reply;
    // --- 关联信息 (管理员视图专用) ---
    private String userNickname;     // 用户昵称
    private String userAvatar;       // 用户头像
    private String productName;      // 商品名称
    private String productCover;     // 商品封面图

    private LocalDateTime createTime;
}