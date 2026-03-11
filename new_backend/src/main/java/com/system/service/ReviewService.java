package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.dto.ReviewDTO;
import com.system.entity.ResponseResult;
import com.system.entity.Review;
public interface ReviewService extends IService<Review> {
    ResponseResult addReview(ReviewDTO reviewDTO, Long userId);
    ResponseResult updateReview(Long reviewId, ReviewDTO reviewDTO, Long userId);
    ResponseResult deleteReview(Long reviewId, Long userId);
    ResponseResult getProductReviews(Long productId, Integer pageNum, Integer pageSize);
    ResponseResult getUserReviews(Long userId, Integer pageNum, Integer pageSize);

    ResponseResult adminGetAllReviews(Long userId, Long productId, Integer rating, String keyword, Integer pageNum, Integer pageSize, Long currentUserId);

    ResponseResult replyReview(Long reviewId, String trim, Long currentUserId);
}