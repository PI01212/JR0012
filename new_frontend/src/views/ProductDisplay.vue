<template>
  <div class="product-display-container">
    <!-- 搜索区域 -->
    <div class="search-section">
      <el-input
        v-model="searchKeyword"
        placeholder="请输入生鲜商品名称搜索"
        clearable
        prefix-icon="Search"
        style="width: 400px"
        @clear="handleSearch"
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </div>

    <!-- 商品列表 -->
    <div class="product-list" v-loading="loading">
      <div v-if="products.length === 0 && !loading" class="empty-state">
        <el-empty description="暂无生鲜商品" />
      </div>
      
      <el-row :gutter="20">
        <el-col 
          v-for="product in products" 
          :key="product.id" 
          :xs="24" 
          :sm="12" 
          :md="8" 
          :lg="6"
          class="product-col"
        >
          <el-card 
            class="product-card" 
            shadow="hover"
            @click="viewDetail(product)"
          >
            <div class="product-image-wrapper">
              <el-image
                v-if="product.imageUrl"
                :src="product.imageUrl"
                :alt="product.name"
                class="product-image"
                fit="cover"
              />
              <div v-else class="product-image-empty">
                <el-icon :size="60"><Picture /></el-icon>
              </div>
              <div class="product-status" v-if="product.status === '上架'">
                <el-tag size="small" type="success">在售</el-tag>
              </div>
            </div>
            
            <div class="product-info">
              <h3 class="product-name">{{ product.name }}</h3>
              <p class="product-desc">{{ product.description || '暂无描述' }}</p>
              
              <div class="product-meta">
                <div class="product-price">
                  <span class="price-symbol">¥</span>
                  <span class="price-value">{{ product.price }}</span>
                </div>
                <div class="product-sales">
                  <el-icon><ShoppingCart /></el-icon>
                  <span>销量 {{ product.salesVolume || 0 }}</span>
                </div>
              </div>
              
              <div class="product-specs">
                <el-tag size="small" effect="plain">{{ product.specifications || '标准装' }}</el-tag>
              </div>
              
              <div class="product-actions">
                <el-button 
                  type="primary" 
                  size="small" 
                  :disabled="product.status !== '上架' || product.stock <= 0"
                  @click.stop="handleAddToCart(product)"
                >
                  <el-icon><ShoppingCart /></el-icon>
                  加入购物车
                </el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="商品详情"
      width="800px"
      :close-on-click-modal="false"
    >
      <div class="detail-content" v-if="currentProduct">
        <el-row :gutter="30">
          <el-col :span="12">
            <div class="detail-image-wrapper">
              <el-image
                v-if="currentProduct.imageUrl"
                :src="currentProduct.imageUrl"
                :alt="currentProduct.name"
                class="detail-image"
                fit="cover"
                :preview-src-list="[currentProduct.imageUrl]"
              />
              <div v-else class="detail-image-empty">
                <el-icon :size="100"><Picture /></el-icon>
                <p>暂无图片</p>
              </div>
            </div>
          </el-col>
          
          <el-col :span="12">
            <div class="detail-info">
              <h2 class="detail-title">{{ currentProduct.name }}</h2>
              
              <el-descriptions :column="1" border>
                <el-descriptions-item label="商品价格">
                  <span class="detail-price">¥{{ currentProduct.price }}</span>
                </el-descriptions-item>
                <el-descriptions-item label="商品规格">
                  {{ currentProduct.specifications || '标准装' }}
                </el-descriptions-item>
                <el-descriptions-item label="库存数量">
                  <el-tag :type="currentProduct.stock > 0 ? 'success' : 'danger'">
                    {{ currentProduct.stock || 0 }} 件
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="商品销量">
                  {{ currentProduct.salesVolume || 0 }} 件
                </el-descriptions-item>
                <el-descriptions-item label="商品状态">
                  <el-tag :type="currentProduct.status === '上架' ? 'success' : 'info'">
                    {{ currentProduct.status }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="商品描述">
                  <p class="detail-description">{{ currentProduct.description || '暂无描述' }}</p>
                </el-descriptions-item>
              </el-descriptions>
              
              <div class="detail-actions">
                <el-button type="primary" size="large" :disabled="currentProduct.status !== '上架' || currentProduct.stock <= 0" @click="handleAddToCart(currentProduct)">
                  <el-icon><ShoppingCart /></el-icon>
                  加入购物车
                </el-button>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getProductList, getProductDetail } from '@/api/product'
import { addToCart } from '@/api/cart'
import { Picture, ShoppingCart } from '@element-plus/icons-vue'

export default {
  components: {
    Picture,
    ShoppingCart
  },
  data() {
    return {
      searchKeyword: '',
      products: [],
      loading: false,
      detailVisible: false,
      currentProduct: null,
      pageNum: 1,
      pageSize: 12
    }
  },
  created() {
    this.loadProducts()
  },
  methods: {
    async loadProducts() {
      this.loading = true
      try {
        const response = await getProductList({
          pageNum: this.pageNum,
          pageSize: this.pageSize,
          filterForm: {
            name: this.searchKeyword,
            minPrice: null,
            maxPrice: null
          }
        })
        
        console.log('生鲜展示页面数据:', response)
        this.products = response.data?.records || []
      } catch (error) {
        console.error('加载商品失败:', error)
        this.$message.error('加载商品失败，请稍后重试')
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.pageNum = 1
      this.loadProducts()
    },
    async viewDetail(product) {
      try {
        this.currentProduct = { ...product }
        this.detailVisible = true
      } catch (error) {
        console.error('获取商品详情失败:', error)
        this.$message.error('获取商品详情失败')
      }
    },
    async handleAddToCart(product) {
      try {
        await addToCart(product.id, 1)
        this.$message.success('已成功添加到购物车')
      } catch (error) {
        console.error('添加到购物车失败:', error)
        this.$message.error(error.response?.data?.message || '添加到购物车失败，请稍后重试')
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.product-display-container {
  padding: 20px;
  min-height: calc(100vh - 140px);
  background: #f5f7fa;
}

.search-section {
  margin-bottom: 30px;
  display: flex;
  justify-content: center;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.product-list {
  .empty-state {
    text-align: center;
    padding: 100px 0;
  }
}

.product-col {
  margin-bottom: 20px;
}

.product-card {
  cursor: pointer;
  transition: all 0.3s ease;
  height: 100%;
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  }
  
  :deep(.el-card__body) {
    padding: 0;
  }
}

.product-image-wrapper {
  position: relative;
  width: 100%;
  height: 220px;
  overflow: hidden;
  background: #f8f9fa;
  
  .product-image {
    width: 100%;
    height: 100%;
  }
  
  .product-image-empty {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f0f2f5;
    color: #909399;
  }
  
  .product-status {
    position: absolute;
    top: 10px;
    right: 10px;
  }
}

.product-info {
  padding: 16px;
}

.product-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  height: 44px;
}

.product-desc {
  font-size: 13px;
  color: #909399;
  margin: 0 0 12px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  height: 18px;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.product-price {
  .price-symbol {
    font-size: 14px;
    color: #f56c6c;
    font-weight: bold;
  }
  
  .price-value {
    font-size: 24px;
    color: #f56c6c;
    font-weight: bold;
  }
}

.product-sales {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}

.product-specs {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.product-actions {
  display: flex;
  justify-content: center;
  padding-top: 8px;
  border-top: 1px solid #ebeef5;
}

.detail-content {
  padding: 20px 0;
}

.detail-image-wrapper {
  width: 100%;
  height: 400px;
  background: #f8f9fa;
  border-radius: 8px;
  overflow: hidden;
  
  .detail-image {
    width: 100%;
    height: 100%;
  }
  
  .detail-image-empty {
    width: 100%;
    height: 100%;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    background: #f0f2f5;
    color: #909399;
    
    p {
      margin-top: 16px;
      font-size: 14px;
    }
  }
}

.detail-info {
  padding-left: 20px;
}

.detail-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 20px 0;
}

.detail-price {
  font-size: 28px;
  color: #f56c6c;
  font-weight: bold;
}

.detail-description {
  margin: 0;
  line-height: 1.8;
  color: #606266;
  white-space: pre-wrap;
}

.detail-actions {
  margin-top: 30px;
  text-align: center;
}
</style>
