package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.ReviewDTO;
import com.system.entity.*;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.*;
import com.system.service.ReviewService;
import com.system.vo.ReviewAdminVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;
    @Autowired
    private UserMapper userMapper;
    @Override
    public ResponseResult addReview(ReviewDTO reviewDTO, Long userId) {
        // 1. 查询订单
        Order order = orderMapper.selectById(reviewDTO.getOrderId());

        if (order == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "订单不存在");
        }

        // 【关键修改】获取状态并去除首尾空格
        String dbStatus = order.getStatus();
        // 防止空指针，如果状态为null也视为不匹配
        if (dbStatus == null) {
            log.error("订单状态为NULL: orderId={}", order.getId());
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "订单状态异常");
        }
// 【新增】详细类型调试
        log.info("=== [类型调试] ===");
        log.info("订单 userId 值: {}, 类型: {}", order.getUserId(), order.getUserId() != null ? order.getUserId().getClass().getSimpleName() : "NULL");
        log.info("参数 userId 值: {}, 类型: {}", userId, userId != null ? userId.getClass().getSimpleName() : "NULL");

// 校验逻辑
        boolean userMatch = order.getUserId().equals(userId);
        log.info("直接 equals 结果: {}", userMatch);

        String cleanStatus = dbStatus.trim();

        // 【调试日志】打印状态的长度和内容，方便肉眼识别隐形字符
        log.info(">>> [评价校验] OrderId: {}, DB_Status_Raw: [{}], Length: {}, Clean_Status: [{}]",
                order.getId(), dbStatus, dbStatus.length(), cleanStatus);

        // 2. 校验用户归属 和 状态 (使用 trim 后的状态比较)
        if (!order.getUserId().equals(userId) || !"已完成".equals(cleanStatus)) {
            log.warn(">>> [评价拦截] 校验失败。UserId匹配:{} , 状态匹配:{} (期望:已完成)",
                    order.getUserId().equals(userId), !"已完成".equals(cleanStatus));
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "订单不存在或尚未完成，无法评价");
        }

        // 3. 检查订单中是否包含该商品
        LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
        itemWrapper.eq(OrderItem::getOrderId, reviewDTO.getOrderId())
                .eq(OrderItem::getProductId, reviewDTO.getProductId());
        if (orderItemMapper.selectCount(itemWrapper) == 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "订单中不包含该商品");
        }

        // 4. 检查是否已评价过该商品
        LambdaQueryWrapper<Review> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(Review::getOrderId, reviewDTO.getOrderId())
                .eq(Review::getProductId, reviewDTO.getProductId())
                .eq(Review::getUserId, userId);
        if (reviewMapper.selectCount(checkWrapper) > 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "已评价过该商品");
        }

        // 5. 保存评价
        Review review = new Review();
        BeanUtils.copyProperties(reviewDTO, review);
        review.setUserId(userId);
        review.setCreateTime(LocalDateTime.now());
        review.setUpdateTime(LocalDateTime.now());

        int result = reviewMapper.insert(review);
        if (result > 0) {
            // 更新商品评分
            updateProductRating(review.getProductId());
            return ResponseResult.okResult(review);
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public ResponseResult updateReview(Long reviewId, ReviewDTO reviewDTO, Long userId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null || !review.getUserId().equals(userId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "评价不存在或不属于当前用户");
        }

        BeanUtils.copyProperties(reviewDTO, review);
        review.setUpdateTime(LocalDateTime.now());

        int result = reviewMapper.updateById(review);
        if (result > 0) {
            // 更新商品评分
            updateProductRating(review.getProductId());
            return ResponseResult.okResult(review);
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public ResponseResult deleteReview(Long reviewId, Long userId) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null || !review.getUserId().equals(userId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "评价不存在或不属于当前用户");
        }

        int result = reviewMapper.deleteById(reviewId);
        if (result > 0) {
            // 更新商品评分
            updateProductRating(review.getProductId());
            return ResponseResult.okResult();
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }

    @Override
    public ResponseResult getProductReviews(Long productId, Integer pageNum, Integer pageSize) {
        Page<Review> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getProductId, productId)
                .orderByDesc(Review::getCreateTime);

        Page<Review> reviewsPage = reviewMapper.selectPage(page, wrapper);
        return ResponseResult.okResult(reviewsPage);
    }

    @Override
    public ResponseResult getUserReviews(Long userId, Integer pageNum, Integer pageSize) {
        Page<Review> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getUserId, userId)
                .orderByDesc(Review::getCreateTime);

        Page<Review> reviewsPage = reviewMapper.selectPage(page, wrapper);
        return ResponseResult.okResult(reviewsPage);
    }

    private void updateProductRating(Long productId) {
        // 计算平均评分
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getProductId, productId);

        List<Review> reviews = reviewMapper.selectList(wrapper);
        if (reviews.isEmpty()) {
            return;
        }

        double averageRating = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);

        Product product = productMapper.selectById(productId);
        if (product != null) {
            product.setAverageRating(averageRating);
            product.setUpdateTime(LocalDateTime.now());
            productMapper.updateById(product);
        }
    }
    @Override
    public ResponseResult adminGetAllReviews(Long userId, Long productId, Integer rating, String keyword,
                                             Integer pageNum, Integer pageSize, Long currentUserId) {
        // 1. 【权限校验】
        User currentUser = userMapper.selectById(currentUserId);
        if (currentUser == null || !"admin".equals(currentUser.getRole())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }

        // 2. 分页查询评价主表
        Page<Review> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();

        if (userId != null) wrapper.eq(Review::getUserId, userId);
        if (productId != null) wrapper.eq(Review::getProductId, productId);
        if (rating != null) wrapper.eq(Review::getRating, rating);
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(Review::getContent, keyword.trim());
        }
        wrapper.orderByDesc(Review::getCreateTime);

        Page<Review> reviewPage = reviewMapper.selectPage(page, wrapper);
        List<Review> records = reviewPage.getRecords();

        if (records == null || records.isEmpty()) {
            return ResponseResult.okResult(reviewPage);
        }

        // 1. 提取 ID 列表
        List<Long> userIds = records.stream()
                .map(Review::getUserId)
                .distinct()
                .collect(Collectors.toList());

        List<Long> productIds = records.stream()
                .map(Review::getProductId)
                .distinct()
                .collect(Collectors.toList());

        // 2. 【关键】构建 User Map
        // 确保这个变量在构建后没有被重新赋值 (re-assigned)
        final Map<Long, User> userMap; // 显式声明为 final 可以帮助编译器检查，虽非必须但能提示意图
        if (!userIds.isEmpty()) {
            List<User> users = userMapper.selectList(
                    new LambdaQueryWrapper<User>().in(User::getId, userIds)
            );
            userMap = users.stream()
                    .collect(Collectors.toMap(User::getId, u -> u, (k1, k2) -> k1));
        } else {
            userMap = new HashMap<>(); // 空 Map，引用固定
        }

        // 3. 【关键】构建 Product Map
        final Map<Long, Product> productMap;
        if (!productIds.isEmpty()) {
            List<Product> products = productMapper.selectList(
                    new LambdaQueryWrapper<Product>().in(Product::getId, productIds)
            );
            productMap = products.stream()
                    .collect(Collectors.toMap(Product::getId, p -> p, (k1, k2) -> k1));
        } else {
            productMap = new HashMap<>();
        }

        // 4. 转换 VO
        // 此时 userMap 和 productMap 已经是 "effectively final" (有效 final)
        List<ReviewAdminVO> voList = records.stream().map(review -> {
            ReviewAdminVO vo = new ReviewAdminVO();
            BeanUtils.copyProperties(review, vo);


            // 安全获取，不会报错
            User user = userMap.get(review.getUserId());
            if (user != null) {
                // 【请再次确认】这里的方法名必须和你 User 实体类一致！
                // 常见错误：实体类是 getNickName() 却写成 getNickname()
                vo.setUserNickname(user.getAccount());
                vo.setUserAvatar(user.getAvatar());
            } else {
                vo.setUserNickname("未知用户");
            }

            Product product = productMap.get(review.getProductId());
            if (product != null) {
                vo.setProductName(product.getName());
                vo.setProductCover(product.getImageUrl());
            } else {
                vo.setProductName("未知商品");
            }

            return vo;
        }).collect(Collectors.toList());
        // 5. 构建返回的分页对象
        Page<ReviewAdminVO> voPage = new Page<>();
        voPage.setCurrent(reviewPage.getCurrent());
        voPage.setSize(reviewPage.getSize());
        voPage.setTotal(reviewPage.getTotal());
        voPage.setPages(reviewPage.getPages());
        voPage.setRecords(voList);

        return ResponseResult.okResult(voPage);
    }
    /**
     * 【商家/管理员】回复评价
     * @param reviewId 评价ID
     * @param replyContent 回复内容
     * @param currentUserId 当前操作者ID (商家或管理员)
     */
    @Override
    public ResponseResult replyReview(Long reviewId, String replyContent, Long currentUserId) {
        // 1. 查询评价是否存在
        Review review = reviewMapper.selectById(reviewId);
        if (review == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "评价不存在");
        }

        // 2. (可选) 权限校验
        // 如果是普通商家系统，这里需要校验 currentUserId 是否是该商品所属店铺的商家
        // 如果是管理员，校验 admin 角色
        // 此处简化为：只要登录即可回复，实际业务请根据需求添加校验逻辑
        /*
        User currentUser = userMapper.selectById(currentUserId);
        if (!"admin".equals(currentUser.getRole()) && !isShopOwner(currentUser.getId(), review.getProductId())) {
             return ResponseResult.errorResult(AppHttpCodeEnum.NO_PERMISSION);
        }
        */

        // 3. 更新回复信息
        review.setReply(replyContent);

        // 注意：不需要更新 updateTime 为回复时间，或者也可以更新，看业务需求
        // review.setUpdateTime(LocalDateTime.now());

        int result = reviewMapper.updateById(review);

        if (result > 0) {
            return ResponseResult.okResult("回复成功");
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
    }
}


