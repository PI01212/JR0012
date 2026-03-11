<template>
  <div class="cart-container">
    <el-card class="cart-card">
      <template #header>
        <div class="cart-header">
          <span class="cart-title">我的购物车</span>
          <el-button 
            v-if="cartItems.length > 0" 
            type="danger" 
            size="small"
            @click="handleClearCart"
          >
            <el-icon><Delete /></el-icon>
            清空购物车
          </el-button>
        </div>
      </template>

      <!-- 购物车商品列表 -->
      <div v-loading="loading" class="cart-content">
        <div v-if="cartItems.length === 0 && !loading" class="empty-cart">
          <el-empty description="购物车空空如也">
            <el-button type="primary" @click="goShopping">去购物</el-button>
          </el-empty>
        </div>

        <div v-else class="cart-items">
          <!-- 表头 -->
          <div class="cart-table-header">
            <div class="cart-col cart-col-check">选择</div>
            <div class="cart-col cart-col-product">商品信息</div>
            <div class="cart-col cart-col-price">单价</div>
            <div class="cart-col cart-col-quantity">数量</div>
            <div class="cart-col cart-col-total">小计</div>
            <div class="cart-col cart-col-action">操作</div>
          </div>

          <!-- 商品列表 -->
          <div 
            v-for="item in cartItems" 
            :key="item.id" 
            class="cart-item"
            :class="{ 'selected': item.selected }"
          >
            <div class="cart-col cart-col-check">
              <el-checkbox 
                v-model="item.selected" 
                @change="handleSelectItem(item)"
              />
            </div>
            <div class="cart-col cart-col-product">
              <div class="product-info">
                <el-image
                  v-if="item.productImage"
                  :src="item.productImage"
                  class="product-image"
                  fit="cover"
                />
                <div v-else class="product-image-empty">
                  <el-icon :size="40"><Picture /></el-icon>
                </div>
                <div class="product-name">{{ item.productName }}</div>
              </div>
            </div>
            <div class="cart-col cart-col-price">
              <span class="price">¥{{ item.price }}</span>
            </div>
            <div class="cart-col cart-col-quantity">
              <el-input-number
                v-model="item.quantity"
                :min="1"
                :max="99"
                size="small"
                @change="handleQuantityChange(item)"
              />
            </div>
            <div class="cart-col cart-col-total">
              <span class="total-price">¥{{ (item.price * item.quantity).toFixed(2) }}</span>
            </div>
            <div class="cart-col cart-col-action">
              <el-button 
                type="danger" 
                size="small" 
                text
                @click="handleRemoveItem(item)"
              >
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </div>

          <!-- 结算栏 -->
          <div class="cart-footer">
            <div class="cart-footer-left">
              <el-checkbox 
                v-model="selectAll" 
                @change="handleSelectAll"
              >
                全选
              </el-checkbox>
              <span class="selected-count">
                已选择 <strong>{{ selectedCount }}</strong> 件商品
              </span>
            </div>
            <div class="cart-footer-right">
              <div class="total-amount">
                合计：<span class="total-price">¥{{ totalPrice.toFixed(2) }}</span>
              </div>
              <el-button 
                type="primary" 
                size="large"
                :disabled="selectedCount === 0"
                @click="handleCheckout"
              >
                结算 ({{ selectedCount }})
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 结算对话框 -->
    <el-dialog
      v-model="checkoutVisible"
      title="确认订单"
      width="700px"
      :close-on-click-modal="false"
    >
      <div class="checkout-content">
        <!-- 收货地址选择 -->
        <div class="address-section">
          <div class="section-title">
            <span>收货地址</span>
            <el-button type="primary" size="small" @click="showAddressForm = !showAddressForm">
              {{ showAddressForm ? '选择已有地址' : '手动填写地址' }}
            </el-button>
          </div>
          
          <!-- 选择已有地址 -->
          <el-radio-group v-model="selectedAddressId" class="address-list" v-if="!showAddressForm">
            <div v-for="addr in addressList" :key="addr.id" class="address-item-wrapper">
              <el-radio :label="addr.id" class="address-radio">
                <div class="address-content">
                  <div class="address-info">
                    <span class="receiver-name">{{ addr.receiverName }}</span>
                    <span class="receiver-phone">{{ addr.phone }}</span>
                  </div>
                  <div class="address-detail">{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detailAddress }}</div>
                  <el-tag v-if="addr.isDefault" size="small" type="success" class="default-tag">默认地址</el-tag>
                </div>
              </el-radio>
            </div>
          </el-radio-group>
          
          <!-- 手动填写地址表单 -->
          <el-form v-else :model="manualAddressForm" label-width="100px" class="manual-address-form">
            <el-form-item label="收货人姓名" required>
              <el-input v-model="manualAddressForm.receiverName" placeholder="请输入收货人姓名" />
            </el-form-item>
            <el-form-item label="手机号码" required>
              <el-input v-model="manualAddressForm.phone" placeholder="请输入收货人手机号码" maxlength="11" />
            </el-form-item>
            <el-form-item label="所在地区" required>
              <el-row :gutter="10">
                <el-col :span="8">
                  <el-input v-model="manualAddressForm.province" placeholder="省份" />
                </el-col>
                <el-col :span="8">
                  <el-input v-model="manualAddressForm.city" placeholder="城市" />
                </el-col>
                <el-col :span="8">
                  <el-input v-model="manualAddressForm.district" placeholder="区/县" />
                </el-col>
              </el-row>
            </el-form-item>
            <el-form-item label="详细地址" required>
              <el-input 
                v-model="manualAddressForm.detailAddress" 
                type="textarea" 
                :rows="2"
                placeholder="请输入详细地址，如街道、门牌号等" 
              />
            </el-form-item>
          </el-form>
          
          <div v-if="!showAddressForm && addressList.length === 0" class="empty-address">
            <el-empty description="暂无收货地址，请手动填写" :image-size="80" />
          </div>
        </div>

        <!-- 支付方式 -->
        <div class="payment-section">
          <div class="section-title">支付方式</div>
          <el-radio-group v-model="checkoutForm.paymentMethod">
            <el-radio label="支付宝">支付宝</el-radio>
            <el-radio label="微信">微信支付</el-radio>
            <el-radio label="银行卡">银行卡</el-radio>
          </el-radio-group>
        </div>

        <!-- 订单备注 -->
        <div class="remark-section">
          <div class="section-title">订单备注</div>
          <el-input
            v-model="checkoutForm.note"
            type="textarea"
            :rows="2"
            placeholder="选填：请输入订单备注信息（如：送货时间、特殊要求等）"
          />
        </div>

        <!-- 订单商品预览 -->
        <div class="order-preview">
          <h4>订单商品</h4>
          <div class="preview-items">
            <div 
              v-for="item in selectedItems" 
              :key="item.id" 
              class="preview-item"
            >
              <span class="preview-name">{{ item.productName }}</span>
              <span class="preview-quantity">x{{ item.quantity }}</span>
            </div>
          </div>
          <div class="preview-total">
            <strong>订单总额：¥{{ totalPrice.toFixed(2) }}</strong>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="checkoutVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmCheckout" :loading="checkoutLoading">确认订单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { 
  getCartItems, 
  addToCart, 
  updateCartItem, 
  removeFromCart, 
  clearCart, 
  selectCartItem
} from '@/api/cart'
import { createOrder } from '@/api/order'
import { getAddressList } from '@/api/address'
import { Delete, Picture } from '@element-plus/icons-vue'

export default {
  name: 'MyCart',
  components: {
    Delete,
    Picture
  },
  data() {
    return {
      loading: false,
      cartItems: [],
      selectAll: false,
      checkoutVisible: false,
      checkoutLoading: false,
      checkoutForm: {
        addressId: null,
        paymentMethod: '支付宝',
        note: ''
      },
      selectedAddressId: null,
      showAddressForm: false,
      addressList: [],
      manualAddressForm: {
        receiverName: '',
        phone: '',
        province: '',
        city: '',
        district: '',
        detailAddress: ''
      }
    }
  },
  computed: {
    selectedCount() {
      return this.cartItems.filter(item => item.selected).length
    },
    selectedItems() {
      return this.cartItems.filter(item => item.selected)
    },
    totalPrice() {
      return this.selectedItems.reduce((total, item) => {
        return total + (item.price * item.quantity)
      }, 0)
    }
  },
  created() {
    this.loadCartItems()
  },
  methods: {
    async loadCartItems() {
      this.loading = true
      try {
        const response = await getCartItems()
        console.log('购物车数据:', response)
        this.cartItems = response.data || []
        
        // 更新全选状态
        this.updateSelectAll()
      } catch (error) {
        console.error('加载购物车失败:', error)
        this.$message.error('加载购物车失败，请稍后重试')
      } finally {
        this.loading = false
      }
    },
    updateSelectAll() {
      this.selectAll = this.cartItems.length > 0 && 
                       this.cartItems.every(item => item.selected)
    },
    handleSelectItem(item) {
      selectCartItem(item.id, item.selected)
        .then(() => {
          console.log('选择状态更新成功')
        })
        .catch(error => {
          console.error('更新选择状态失败:', error)
          item.selected = !item.selected
          this.$message.error('更新选择状态失败')
        })
    },
    handleSelectAll(checked) {
      this.cartItems.forEach(item => {
        item.selected = checked
        selectCartItem(item.id, checked).catch(error => {
          console.error('批量更新选择状态失败:', error)
        })
      })
    },
    handleQuantityChange(item) {
      updateCartItem(item.id, item.quantity)
        .then(() => {
          this.$message.success('数量更新成功')
        })
        .catch(error => {
          console.error('更新数量失败:', error)
          this.$message.error('更新数量失败')
          this.loadCartItems()
        })
    },
    handleRemoveItem(item) {
      this.$confirm('确定要删除该商品吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        removeFromCart(item.id)
          .then(() => {
            this.$message.success('删除成功')
            this.loadCartItems()
          })
          .catch(error => {
            console.error('删除失败:', error)
            this.$message.error('删除失败，请稍后重试')
          })
      }).catch(() => {})
    },
    handleClearCart() {
      this.$confirm('确定要清空购物车吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        clearCart()
          .then(() => {
            this.$message.success('购物车已清空')
            this.loadCartItems()
          })
          .catch(error => {
            console.error('清空购物车失败:', error)
            this.$message.error('清空购物车失败，请稍后重试')
          })
      }).catch(() => {})
    },
    handleCheckout() {
      if (this.selectedCount === 0) {
        this.$message.warning('请选择要结算的商品')
        return
      }
      this.checkoutVisible = true
      this.loadAddressList()
    },
    async loadAddressList() {
      try {
        const response = await getAddressList()
        this.addressList = response.data || []
        if (this.addressList.length > 0) {
          const defaultAddress = this.addressList.find(addr => addr.isDefault)
          this.selectedAddressId = defaultAddress ? defaultAddress.id : this.addressList[0].id
        } else {
          this.showAddressForm = true
        }
      } catch (error) {
        console.error('加载地址列表失败:', error)
        this.showAddressForm = true
      }
    },
    async confirmCheckout() {
      if (this.showAddressForm) {
        if (!this.manualAddressForm.receiverName || !this.manualAddressForm.phone || 
            !this.manualAddressForm.province || !this.manualAddressForm.city || 
            !this.manualAddressForm.district || !this.manualAddressForm.detailAddress) {
          this.$message.warning('请填写完整的收货地址信息')
          return
        }
        
        if (!/^1[3-9]\d{9}$/.test(this.manualAddressForm.phone)) {
          this.$message.warning('请输入正确的手机号码')
          return
        }
      } else {
        if (!this.selectedAddressId) {
          this.$message.warning('请选择收货地址')
          return
        }
      }

      const selectedCartItemIds = this.selectedItems.map(item => item.id)
      
      let orderData = {
        cartItemIds: selectedCartItemIds,
        note: this.checkoutForm.note,
        paymentMethod: this.checkoutForm.paymentMethod
      }
      
      if (this.showAddressForm) {
        orderData = {
          ...orderData,
          receiverName: this.manualAddressForm.receiverName,
          receiverPhone: this.manualAddressForm.phone,
          receiverProvince: this.manualAddressForm.province,
          receiverCity: this.manualAddressForm.city,
          receiverDistrict: this.manualAddressForm.district,
          receiverDetailAddress: this.manualAddressForm.detailAddress
        }
      } else {
        const selectedAddress = this.addressList.find(addr => addr.id === this.selectedAddressId)
        if (!selectedAddress) {
          this.$message.warning('收货地址不存在')
          return
        }
        orderData = {
          ...orderData,
          receiverName: selectedAddress.receiverName,
          receiverPhone: selectedAddress.phone,
          receiverProvince: selectedAddress.province,
          receiverCity: selectedAddress.city,
          receiverDistrict: selectedAddress.district,
          receiverDetailAddress: selectedAddress.detailAddress
        }
      }
      
      this.checkoutLoading = true
      try {
        const response = await createOrder(orderData)
        this.$message.success('订单提交成功，订单编号：' + (response.data?.orderNumber || '请稍后查看'))
        this.checkoutVisible = false
        this.loadCartItems()
        this.$router.push('/orders')
      } catch (error) {
        console.error('创建订单失败:', error)
        this.$message.error(error.response?.data?.message || '创建订单失败，请稍后重试')
      } finally {
        this.checkoutLoading = false
      }
    },
    goShopping() {
      this.$router.push('/products')
    }
  }
}
</script>

<style lang="scss" scoped>
.cart-container {
  padding: 20px;
  min-height: calc(100vh - 140px);
  background: #f5f7fa;
}

.cart-card {
  max-width: 1200px;
  margin: 0 auto;
  
  :deep(.el-card__header) {
    padding: 15px 20px;
    background: #fafafa;
    border-bottom: 1px solid #e8e8e8;
  }
}

.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.cart-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.cart-content {
  .empty-cart {
    padding: 100px 0;
    text-align: center;
  }
}

.cart-table-header {
  display: flex;
  align-items: center;
  padding: 12px 0;
  background: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 10px;
  font-weight: 600;
  color: #606266;
  font-size: 14px;
}

.cart-item {
  display: flex;
  align-items: center;
  padding: 20px 0;
  border-bottom: 1px solid #ebeef5;
  transition: all 0.3s ease;
  
  &:last-child {
    border-bottom: none;
  }
  
  &.selected {
    background: #fdf6ec;
    padding-left: 10px;
    padding-right: 10px;
    border-radius: 4px;
  }
}

.cart-col {
  text-align: center;
  
  &.cart-col-check {
    flex: 0 0 80px;
  }
  
  &.cart-col-product {
    flex: 1;
    text-align: left;
  }
  
  &.cart-col-price {
    flex: 0 0 120px;
  }
  
  &.cart-col-quantity {
    flex: 0 0 150px;
  }
  
  &.cart-col-total {
    flex: 0 0 120px;
  }
  
  &.cart-col-action {
    flex: 0 0 100px;
  }
}

.product-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.product-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  object-fit: cover;
}

.product-image-empty {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  border-radius: 4px;
  color: #909399;
}

.product-name {
  flex: 1;
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.6;
}

.price {
  font-size: 16px;
  color: #f56c6c;
  font-weight: 600;
}

.total-price {
  font-size: 18px;
  color: #f56c6c;
  font-weight: bold;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 0;
  margin-top: 20px;
  border-top: 2px solid #ebeef5;
}

.cart-footer-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.selected-count {
  font-size: 14px;
  color: #606266;
  
  strong {
    color: #f56c6c;
    font-size: 16px;
  }
}

.cart-footer-right {
  display: flex;
  align-items: center;
  gap: 30px;
}

.total-amount {
  font-size: 16px;
  color: #606266;
  
  .total-price {
    font-size: 24px;
  }
}

.checkout-content {
  padding: 10px 0;
}

.order-preview {
  margin-top: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 4px;
  
  h4 {
    margin: 0 0 15px 0;
    font-size: 14px;
    color: #303133;
  }
  
  .preview-items {
    max-height: 150px;
    overflow-y: auto;
  }
  
  .preview-item {
    display: flex;
    justify-content: space-between;
    padding: 8px 0;
    font-size: 13px;
    color: #606266;
    border-bottom: 1px dashed #dcdfe6;
    
    &:last-child {
      border-bottom: none;
    }
  }
  
  .preview-total {
    margin-top: 15px;
    padding-top: 15px;
    border-top: 2px solid #e4e7ed;
    text-align: right;
    font-size: 16px;
    color: #303133;
  }
}

.address-section {
  margin-bottom: 20px;
  
  .section-title {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }
  
  .address-list {
    width: 100%;
    
    .address-item-wrapper {
      margin-bottom: 10px;
    }
    
    .address-radio {
      width: 100%;
      height: auto;
      padding: 12px 15px;
      border: 1px solid #dcdfe6;
      border-radius: 8px;
      margin: 0;
      transition: all 0.3s;
      
      &:hover {
        border-color: #409EFF;
      }
      
      &.is-checked {
        border-color: #409EFF;
        background: #ecf5ff;
      }
      
      .address-content {
        margin-left: 8px;
        
        .address-info {
          margin-bottom: 6px;
          
          .receiver-name {
            font-size: 15px;
            font-weight: 600;
            color: #303133;
            margin-right: 15px;
          }
          
          .receiver-phone {
            font-size: 14px;
            color: #606266;
          }
        }
        
        .address-detail {
          font-size: 14px;
          color: #909399;
          margin-bottom: 6px;
          line-height: 1.6;
        }
        
        .default-tag {
          margin-left: 8px;
        }
      }
    }
  }
  
  .empty-address {
    padding: 30px 0;
    text-align: center;
  }
  
  .manual-address-form {
    background: #f8f9fa;
    padding: 20px;
    border-radius: 8px;
  }
}

.payment-section,
.remark-section {
  margin-bottom: 20px;
  
  .section-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 12px;
  }
}

.payment-section {
  .el-radio-group {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }
}
</style>
