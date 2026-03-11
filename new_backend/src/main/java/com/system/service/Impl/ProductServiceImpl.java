package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.ProductSearchDTO;
import com.system.entity.Product;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.ProductMapper;
import com.system.service.ProductService;
import com.system.vo.ProductExpiryVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import java.time.temporal.ChronoUnit;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Override
    public ResponseResult searchProducts(ProductSearchDTO searchDTO) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();

        // 1. 关键词搜索
        if (searchDTO.getKeyword() != null && !searchDTO.getKeyword().trim().isEmpty()) {
            String keyword = searchDTO.getKeyword().trim();
            wrapper.and(w -> w.like(Product::getName, keyword)
                    .or().like(Product::getDescription, keyword));
        }

        // 2. 分类筛选
        if (searchDTO.getCategoryId() != null) {
            wrapper.eq(Product::getCategoryId, searchDTO.getCategoryId());
        }

        // 3. 价格范围筛选
        if (searchDTO.getMinPrice() != null) {
            wrapper.ge(Product::getPrice, searchDTO.getMinPrice());
        }
        if (searchDTO.getMaxPrice() != null) {
            wrapper.le(Product::getPrice, searchDTO.getMaxPrice());
        }

        // 4. 状态筛选
        if (StringUtils.hasText(searchDTO.getStatus())) {
            wrapper.eq(Product::getStatus, searchDTO.getStatus());
        }

        // 5. 排序处理 (修复 NPE 的关键点)
        String sortBy = searchDTO.getSortBy();
        if (sortBy == null || sortBy.trim().isEmpty()) {
            // 默认按创建时间倒序
            wrapper.orderByDesc(Product::getCreateTime);
        } else {
            switch (sortBy.trim()) {
                case "price_asc":
                    wrapper.orderByAsc(Product::getPrice);
                    break;
                case "price_desc":
                    wrapper.orderByDesc(Product::getPrice);
                    break;
                case "sales":
                    wrapper.orderByDesc(Product::getSalesVolume);
                    break;
                case "rating":
                    // 注意：如果 averageRating 可能为 null，MySQL 排序行为取决于配置，通常 null 排在最后或最前
                    wrapper.orderByDesc(Product::getAverageRating);
                    break;
                default:
                    // 未知的排序方式， fallback 到默认
                    wrapper.orderByDesc(Product::getCreateTime);
            }
        }

        // 如果需要分页，这里应该接收 pageNum 和 pageSize 参数并使用 selectPage
        // 当前接口定义似乎只返回 List，如果需要分页请修改接口或在此处添加分页逻辑
        // 假设这里只是简单列表查询，如果需要分页，请使用下面的代码替换 selectList:

        Integer pageNum = searchDTO.getPageNum() != null ? searchDTO.getPageNum() : 1;
        Integer pageSize = searchDTO.getPageSize() != null ? searchDTO.getPageSize() : 10;
        Page<Product> page = new Page<>(pageNum, pageSize);
        Page<Product> resultPage = productMapper.selectPage(page, wrapper);
        return ResponseResult.okResult(resultPage);
    }

    @Override
    public ResponseResult getProductDetail(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product != null) {
            // 增加浏览量 (注意并发下可能不准确，生产环境建议用 Redis 计数)
            Integer currentViews = product.getViewCount();
            product.setViewCount(currentViews == null ? 1 : currentViews + 1);
            product.setUpdateTime(LocalDateTime.now());
            productMapper.updateById(product);

            return ResponseResult.okResult(product);
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "商品不存在");
    }

    @Override
    public ResponseResult getRecommendProducts(int count) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1) // 只推荐上架商品
                .gt(Product::getSalesVolume, 0) // 只推荐有销量的商品
                .orderByDesc(Product::getSalesVolume)
                .last("LIMIT " + count);

        List<Product> products = productMapper.selectList(wrapper);
        return ResponseResult.okResult(products);
    }


    @Override
    public ResponseResult addProduct(Product product) {
        // 基础校验
        if (!StringUtils.hasText(product.getName())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "商品名称不能为空");
        }
        if (product.getPrice() == null || product.getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "商品价格必须大于0");
        }
        if (!StringUtils.hasText(product.getStatus())) {
            product.setStatus("下架"); // 默认上架前设为下架，或由前端控制
        }

        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        // 初始化销量和浏览量为0
        if (product.getSalesVolume() == null) product.setSalesVolume(0);
        if (product.getViewCount() == null) product.setViewCount(0);

        boolean saveSuccess = this.save(product);
        if (saveSuccess) {
            return ResponseResult.okResult(product);
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "添加商品失败");
    }

    @Override
    public ResponseResult updateProduct(Product product) {
        if (product.getId() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "商品ID不能为空");
        }

        Product existProduct = this.getById(product.getId());
        if (existProduct == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "商品不存在");
        }

        // 校验价格
        if (product.getPrice() != null && product.getPrice().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "商品价格必须大于0");
        }

        // 只更新非空字段，或者根据业务需求全量更新
        // 这里使用 BeanUtils 或直接 set 属性，为了安全建议手动 set 关键业务字段
        if (StringUtils.hasText(product.getName())) existProduct.setName(product.getName());
        if (StringUtils.hasText(product.getDescription())) existProduct.setDescription(product.getDescription());
        if (product.getCategoryId() != null) existProduct.setCategoryId(product.getCategoryId());
        if (product.getPrice() != null) existProduct.setPrice(product.getPrice());
        if (product.getStock() != null) existProduct.setStock(product.getStock());
        if (StringUtils.hasText(product.getImageUrl())) existProduct.setImageUrl(product.getImageUrl());
        if (StringUtils.hasText(product.getSpecifications())) existProduct.setSpecifications(product.getSpecifications());
        // 注意：通常不允许直接通过updateProduct修改状态，应使用专门的上下架接口，但这里允许修改其他信息

        existProduct.setUpdateTime(LocalDateTime.now());

        boolean updateSuccess = this.updateById(existProduct);
        if (updateSuccess) {
            return ResponseResult.okResult(existProduct);
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "更新商品失败");
    }

    @Override
    public ResponseResult deleteProduct(Long productId) {
        if (productId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "商品ID不能为空");
        }

        Product product = this.getById(productId);
        if (product == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "商品不存在");
        }

        // 可选：如果商品有正在进行的订单，禁止删除
        // if (orderService.hasActiveOrders(productId)) { ... }

        boolean removeSuccess = this.removeById(productId);
        if (removeSuccess) {
            return ResponseResult.okResult("删除成功");
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "删除商品失败");
    }

    @Override
    public ResponseResult updateProductStatus(Long productId, String status) {
        if (productId == null || !StringUtils.hasText(status)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "参数错误");
        }

        // 校验状态值，通常只有 "上架" 和 "下架"
        if (!"上架".equals(status) && !"下架".equals(status)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "状态值只能是'上架'或'下架'");
        }

        Product product = this.getById(productId);
        if (product == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "商品不存在");
        }

        // 如果状态没变，直接返回
        if (status.equals(product.getStatus())) {
            return ResponseResult.okResult("状态未改变");
        }

        product.setStatus(status);
        product.setUpdateTime(LocalDateTime.now());

        // 如果是上架，可以做一些额外检查，比如库存是否大于0
        if ("上架".equals(status) && (product.getStock() == null || product.getStock() <= 0)) {
            // 这里可以选择阻止上架，或者只是警告。这里选择允许上架但记录日志或提示
            // return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "库存不足，无法上架");
        }

        boolean updateSuccess = this.updateById(product);
        if (updateSuccess) {
            return ResponseResult.okResult("操作成功，当前状态：" + status);
        }
        return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "更新状态失败");
    }
    /**
     * 获取保质期预警列表
     * @param daysThreshold 预警阈值（例如：查询未来 7 天内过期的商品）
     * @param includeExpired 是否包含已过期商品
     */
    @Override
    public ResponseResult getExpiryWarningList(Integer daysThreshold, Boolean includeExpired) {
        // 1. 处理默认值，并赋值给一个明确的 final 变量
        // 这样 compiler 就知道 thresholdToUse 永远不会再变了
        final int thresholdToUse = (daysThreshold != null) ? daysThreshold : 7;

        boolean shouldIncludeExpired = (includeExpired != null) && includeExpired;

        LocalDateTime now = LocalDateTime.now();
        // 使用新的 final 变量计算截止时间
        LocalDateTime futureLimit = now.plusDays(thresholdToUse);

        // ... (构建 wrapper 的代码保持不变，注意把 daysThreshold 换成 thresholdToUse) ...
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, "上架")
                .isNotNull(Product::getExpiryDate);

        if (shouldIncludeExpired) {
            wrapper.le(Product::getExpiryDate, futureLimit);
        } else {
            wrapper.gt(Product::getExpiryDate, now)
                    .le(Product::getExpiryDate, futureLimit);
        }

        wrapper.orderByAsc(Product::getExpiryDate);
        List<Product> products = productMapper.selectList(wrapper);

        // 2. 在 Stream 中使用 thresholdToUse
        List<ProductExpiryVO> voList = products.stream()
                .map(p -> convertToExpiryVO(p, now))
                .collect(Collectors.toList());

        // 👇 修改这里：使用 thresholdToUse 代替 daysThreshold
        long expiredCount = voList.stream().filter(v -> v.getDaysRemaining() < 0).count();
        long urgentCount = voList.stream().filter(v -> v.getDaysRemaining() >= 0 && v.getDaysRemaining() <= 1).count();
        // 这里之前报错，现在用 thresholdToUse 就没问题了
        long warningCount = voList.stream()
                .filter(v -> v.getDaysRemaining() > 1 && v.getDaysRemaining() <= thresholdToUse)
                .count();

        log.info("保质期预警查询：总数={}, 已过期={}, 今日到期={}, 近期预警={}",
                voList.size(), expiredCount, urgentCount, warningCount);

        return ResponseResult.okResult(voList);
    }

    /**
     * 转换工具方法
     */
    private ProductExpiryVO convertToExpiryVO(Product product, LocalDateTime now) {
        ProductExpiryVO vo = new ProductExpiryVO();
        BeanUtils.copyProperties(product, vo);

        if (product.getExpiryDate() == null) {
            vo.setExpiryStatus("未知");
            vo.setSuggestion("未设置保质期");
            vo.setDaysRemaining(null);
            return vo;
        }

        long days = ChronoUnit.DAYS.between(now, product.getExpiryDate());
        vo.setDaysRemaining(days);

        if (days < 0) {
            vo.setExpiryStatus("已过期");
            vo.setSuggestion("🛑 立即下架");
        } else if (days == 0) {
            vo.setExpiryStatus("今日到期");
            vo.setSuggestion("⚠️ 紧急处理");
        } else if (days <= 3) {
            vo.setExpiryStatus("即将过期");
            vo.setSuggestion("🏷️ 建议打折促销");
        } else if (days <= 7) {
            vo.setExpiryStatus("保质期预警");
            vo.setSuggestion("📢 关注库存周转");
        } else {
            vo.setExpiryStatus("新鲜");
            vo.setSuggestion("正常销售");
        }

        return vo;
    }@Override
    public ResponseResult checkProductExpiryById(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST);
        }
        ProductExpiryVO vo = convertToExpiryVO(product, LocalDateTime.now());
        return ResponseResult.okResult(vo);
    }

}