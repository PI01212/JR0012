package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.ReviewDTO;
import com.system.entity.ResponseResult;
import com.system.entity.Review;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.ReviewMapper;
import com.system.service.ReviewService;
import com.system.utils.AuthUtils;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/review")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;
    @Autowired
    private ReviewMapper reviewMapper;
    // 添加评价
    @PostMapping("/add")
    @RequireAuth
    public ResponseResult addReview(@RequestHeader("Authorization") String authHeader,
                                    @RequestBody ReviewDTO reviewDTO) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return reviewService.addReview(reviewDTO, userId);
        } catch (Exception e) {
            log.error("添加评价出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 更新评价
    @PutMapping("/update/{reviewId}")
    @RequireAuth
    public ResponseResult updateReview(@RequestHeader("Authorization") String authHeader,
                                       @PathVariable Long reviewId,
                                       @RequestBody ReviewDTO reviewDTO) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return reviewService.updateReview(reviewId, reviewDTO, userId);
        } catch (Exception e) {
            log.error("更新评价出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 删除评价
    @DeleteMapping("/delete/{reviewId}")
    @RequireAuth
    public ResponseResult deleteReview(@RequestHeader("Authorization") String authHeader,
                                       @PathVariable Long reviewId) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return reviewService.deleteReview(reviewId, userId);
        } catch (Exception e) {
            log.error("删除评价出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 获取商品评价列表
    @GetMapping("/product/{productId}")
    @RequireAuth
    public ResponseResult getProductReviews(@RequestHeader("Authorization") String authHeader,
                                            @PathVariable Long productId,
                                            @RequestParam(defaultValue = "1") Integer pageNum,
                                            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            return reviewService.getProductReviews(productId, pageNum, pageSize);
        } catch (Exception e) {
            log.error("获取商品评价列表出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    // 获取用户评价列表
    @GetMapping("/user")
    @RequireAuth
    public ResponseResult getUserReviews(@RequestHeader("Authorization") String authHeader,
                                         @RequestParam(defaultValue = "1") Integer pageNum,
                                         @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Long userId = AuthUtils.getCurrentUserId();
            return reviewService.getUserReviews(userId, pageNum, pageSize);
        } catch (Exception e) {
            log.error("获取用户评价列表出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    /**
     * 【管理员】获取所有评价列表
     * 路径：GET /review/admin/list
     * 功能：支持按用户、商品、评分、内容关键词筛选
     */
    @GetMapping("/admin/list")
    @RequireAuth // 建议在 Service 层校验 admin 角色
    public ResponseResult adminGetAllReviews(
            @RequestParam(required = false) Long userId,       // 筛选特定用户
            @RequestParam(required = false) Long productId,    // 筛选特定商品
            @RequestParam(required = false) Integer rating,    // 筛选特定星级 (1-5)
            @RequestParam(required = false) String keyword,    // 搜索评价内容
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            Long currentUserId = AuthUtils.getCurrentUserId();
            return reviewService.adminGetAllReviews(userId, productId, rating, keyword, pageNum, pageSize, currentUserId);
        } catch (Exception e) {
            log.error("管理员获取评价列表出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    /**
     * 【商家/管理员】回复评价
     * 路径：POST /review/reply/{reviewId}
     * 功能：商家对某条评价进行回复
     */
    @PostMapping("/reply/{reviewId}")
    @RequireAuth
    public ResponseResult replyReview(@RequestHeader("Authorization") String authHeader,
                                      @PathVariable Long reviewId,
                                      @RequestBody Map<String, String> body) {
        // 使用 Map 接收简单的 JSON {"replyContent": "..."}
        // 或者创建一个专门的 ReplyDTO
        try {
            Long currentUserId = AuthUtils.getCurrentUserId();
            String replyContent = body.get("replyContent");

            if (replyContent == null || replyContent.trim().isEmpty()) {
                return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "回复内容不能为空");
            }

            return reviewService.replyReview(reviewId, replyContent.trim(), currentUserId);
        } catch (Exception e) {
            log.error("回复评价出错", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
}