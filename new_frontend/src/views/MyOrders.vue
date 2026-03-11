<template>
  <div class="orders-container">
    <el-card class="orders-card">
      <template #header>
        <div class="orders-header">
          <span class="orders-title">我的订单</span>
        </div>
      </template>

      <!-- 订单状态筛选 -->
      <div class="filter-section">
        <el-radio-group v-model="currentStatus" @change="handleStatusChange">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="待支付">待支付</el-radio-button>
          <el-radio-button label="待发货">待发货</el-radio-button>
          <el-radio-button label="已发货">已发货</el-radio-button>
          <el-radio-button label="待收货">待收货</el-radio-button>
          <el-radio-button label="已完成">已完成</el-radio-button>
          <el-radio-button label="已取消">已取消</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 订单列表 -->
      <div v-loading="loading" class="orders-content">
        <div v-if="orders.length === 0 && !loading" class="empty-orders">
          <el-empty description="暂无订单">
            <el-button type="primary" @click="goShopping">去购物</el-button>
          </el-empty>
        </div>

        <div v-else class="orders-list">
          <div 
            v-for="order in orders" 
            :key="order.id" 
            class="order-item"
          >
            <!-- 订单头部 -->
            <div class="order-header">
              <span class="order-time">
                下单时间：{{ formatDateTime(order.createTime) }}
              </span>
              <span class="order-status" :class="'status-' + getStatusClass(order.status)">
                {{ order.status }}
              </span>
              <span class="order-id">订单编号：{{ order.orderNumber }}</span>
            </div>

            <!-- 订单商品列表 -->
            <div class="order-products">
              <div 
                v-for="item in order.orderItems" 
                :key="item.id" 
                class="order-product"
              >
                <el-image
                  v-if="item.productImage"
                  :src="item.productImage"
                  class="product-image"
                  fit="cover"
                />
                <div v-else class="product-image-empty">
                  <el-icon :size="40"><Picture /></el-icon>
                </div>
                <div class="product-info">
                  <div class="product-name">{{ item.productName }}</div>
                </div>
                <div class="product-price">
                  <span>¥{{ item.price }}</span>
                  <span class="product-quantity">x{{ item.quantity }}</span>
                </div>
              </div>
            </div>

            <!-- 订单信息 -->
            <div class="order-info">
              <div class="order-address">
                <el-icon><Location /></el-icon>
                <span>收货地址：{{ formatAddress(order) }}</span>
              </div>
              <div v-if="order.note" class="order-remark">
                <el-icon><Notebook /></el-icon>
                <span>备注：{{ order.note }}</span>
              </div>
              <div class="order-total">
                <span>订单总额：</span>
                <span class="total-price">¥{{ order.totalAmount }}</span>
                <span v-if="order.status === '已取消'" class="cancel-reason">
                  （已取消：{{ order.cancelReason || '用户取消' }}）
                </span>
              </div>
            </div>

            <!-- 订单操作 -->
            <div class="order-actions">
              <template v-if="order.status === '待支付'">
                <el-button 
                  type="danger" 
                  size="small"
                  @click="handleCancelOrder(order)"
                >
                  取消订单
                </el-button>
                <el-button 
                  type="primary" 
                  size="small"
                  @click="handlePayOrder(order)"
                >
                  立即支付
                </el-button>
              </template>
              <template v-else-if="order.status === '待收货'">
                <el-button 
                  type="success" 
                  size="small"
                  @click="handleConfirmReceive(order)"
                >
                  确认收货
                </el-button>
              </template>
              <template v-else-if="order.status === '已完成'">
                <el-button 
                  type="primary" 
                  size="small"
                  @click="viewOrderDetail(order)"
                >
                  查看详情
                </el-button>
                <el-button 
                  type="success" 
                  size="small"
                  @click="handleReviewOrder(order, order.orderItems[0])"
                >
                  评价
                </el-button>
                <el-button 
                  type="warning" 
                  size="small"
                  @click="handleComplaintOrder(order)"
                >
                  投诉
                </el-button>
              </template>
              <template v-if="order.status !== '已取消' && order.status !== '已完成'">
                <el-button 
                  type="info" 
                  size="small"
                  @click="viewOrderDetail(order)"
                >
                  查看详情
                </el-button>
              </template>
            </div>
          </div>

          <!-- 分页 -->
          <div class="pagination-section">
            <el-pagination
              v-model:current-page="pageNum"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </div>
      </div>
    </el-card>

    <!-- 支付对话框 -->
    <el-dialog
      v-model="paymentVisible"
      title="订单支付"
      width="500px"
      :close-on-click-modal="false"
    >
      <div class="payment-content" v-if="currentOrder">
        <div class="payment-info">
          <h4>订单信息</h4>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="订单编号">
              {{ currentOrder.orderNumber }}
            </el-descriptions-item>
            <el-descriptions-item label="订单金额">
              <span class="payment-amount">¥{{ currentOrder.totalAmount }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="收货人">
              {{ currentOrder.receiverName }}
            </el-descriptions-item>
            <el-descriptions-item label="联系电话">
              {{ currentOrder.receiverPhone }}
            </el-descriptions-item>
            <el-descriptions-item label="收货地址">
              {{ formatAddress(currentOrder) }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="payment-method">
          <h4>选择支付方式</h4>
          <el-radio-group v-model="paymentForm.method" class="payment-methods">
            <el-radio label="ALIPAY" border class="payment-method-item">
              <el-icon><CreditCard /></el-icon>
              <span>支付宝</span>
            </el-radio>
            <el-radio label="WECHAT" border class="payment-method-item">
              <el-icon><ChatDotRound /></el-icon>
              <span>微信支付</span>
            </el-radio>
            <el-radio label="CARD" border class="payment-method-item">
              <el-icon><Wallet /></el-icon>
              <span>银行卡</span>
            </el-radio>
          </el-radio-group>
        </div>
      </div>
      <template #footer>
        <el-button @click="paymentVisible = false">取消支付</el-button>
        <el-button type="info" @click="viewOrderDetailInPayment">查看详情</el-button>
        <el-button type="primary" @click="confirmPayment" :loading="paying">
          确认支付
        </el-button>
      </template>
    </el-dialog>

    <!-- 订单详情对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="订单详情"
      width="700px"
      :close-on-click-modal="false"
    >
      <div class="detail-content" v-if="currentOrder">
        <el-descriptions title="订单基本信息" :column="2" border>
          <el-descriptions-item label="订单编号">
            {{ currentOrder.orderNumber }}
          </el-descriptions-item>
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusType(currentOrder.status)">
              {{ getStatusText(currentOrder.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="下单时间">
            {{ formatDateTime(currentOrder.createTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="支付方式">
            {{ getPaymentMethodText(currentOrder.paymentMethod) }}
          </el-descriptions-item>
          <el-descriptions-item label="订单总额">
            <span class="detail-total">¥{{ currentOrder.totalAmount }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="支付时间">
            {{ currentOrder.payTime ? formatDateTime(currentOrder.payTime) : '未支付' }}
          </el-descriptions-item>
          <el-descriptions-item label="发货时间">
            {{ currentOrder.deliveryTime ? formatDateTime(currentOrder.deliveryTime) : '未发货' }}
          </el-descriptions-item>
          <el-descriptions-item label="收货时间">
            {{ currentOrder.receiveTime ? formatDateTime(currentOrder.receiveTime) : '未收货' }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="detail-section">
          <h4>收货信息</h4>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="收货人">
              {{ currentOrder.receiverName }}
            </el-descriptions-item>
            <el-descriptions-item label="联系电话">
              {{ currentOrder.receiverPhone }}
            </el-descriptions-item>
            <el-descriptions-item label="收货地址">
              {{ formatAddress(currentOrder) }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-section">
          <h4>商品列表</h4>
          <el-table :data="currentOrder.orderItems" border>
            <el-table-column label="商品图片" width="100">
              <template #default="{ row }">
                <el-image
                  v-if="row.productImage"
                  :src="row.productImage"
                  class="detail-product-image"
                  fit="cover"
                />
                <div v-else class="detail-product-image-empty">
                  <el-icon :size="30"><Picture /></el-icon>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="productName" label="商品名称" />
            <el-table-column prop="price" label="单价" width="100">
              <template #default="{ row }">
                ¥{{ row.price }}
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="80" />
            <el-table-column label="小计" width="100">
              <template #default="{ row }">
                ¥{{ (row.price * row.quantity).toFixed(2) }}
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div v-if="currentOrder.remark" class="detail-section">
          <h4>订单备注</h4>
          <el-alert
            :title="currentOrder.remark"
            type="info"
            :closable="false"
            show-icon
          />
        </div>

        <div v-if="currentOrder.status === '已取消'" class="detail-section">
          <h4>取消信息</h4>
          <el-alert
            :title="'取消原因：' + (currentOrder.cancelReason || '用户取消')"
            type="warning"
            :closable="false"
            show-icon
          />
        </div>

        <!-- 我的评价区域 -->
        <div v-if="orderReviews && orderReviews.length > 0" class="detail-section">
          <h4>我的评价</h4>
          <div v-for="review in orderReviews" :key="review.id" class="review-item">
            <div class="review-header">
              <div class="review-product">
                <el-icon><Picture /></el-icon>
                <span>{{ review.productName }}</span>
              </div>
              <el-rate v-model="review.rating" disabled :colors="['#99A9BF', '#F7BA2A', '#FF9900']" />
            </div>
            <div class="review-content-text">
              {{ review.content }}
            </div>
            <div v-if="review.imageUrls" class="review-images">
              <el-image
                v-for="(imgUrl, index) in review.imageUrls.split(',')"
                :key="index"
                :src="imgUrl"
                class="review-image"
                fit="cover"
                :preview-src-list="review.imageUrls.split(',')"
              />
            </div>
            <div class="review-time">
              <el-icon><Clock /></el-icon>
              <span>{{ formatDateTime(review.createTime) }}</span>
            </div>
            
            <!-- 商家回复 -->
            <div v-if="review.reply" class="merchant-reply">
              <div class="reply-header">
                <el-icon><ChatDotRound /></el-icon>
                <span>商家回复</span>
              </div>
              <div class="reply-content">
                {{ review.reply }}
              </div>
              <div v-if="review.updateTime" class="reply-time">
                回复时间：{{ formatDateTime(review.updateTime) }}
              </div>
            </div>
          </div>
        </div>

        <!-- 我的投诉区域 -->
        <div v-if="orderComplaints && orderComplaints.length > 0" class="detail-section">
          <h4>我的投诉</h4>
          <div v-for="complaint in orderComplaints" :key="complaint.id" class="complaint-item">
            <div class="complaint-header">
              <div class="complaint-info">
                <span class="complaint-order">订单编号：{{ complaint.orderNumber }}</span>
                <el-tag :type="getComplaintStatusType(complaint.status)" size="large">
                  {{ complaint.status }}
                </el-tag>
              </div>
              <div class="complaint-time">
                <el-icon><Clock /></el-icon>
                <span>{{ formatDateTime(complaint.createTime) }}</span>
              </div>
            </div>
            <div class="complaint-content-display">
              <div class="complaint-label">投诉原因：</div>
              <div class="complaint-reason">{{ complaint.reason }}</div>
            </div>
            <div v-if="complaint.evidenceUrls" class="complaint-images">
              <div class="complaint-label">证据图片：</div>
              <div class="complaint-image-list">
                <el-image
                  v-for="(imgUrl, index) in parseEvidenceUrls(complaint.evidenceUrls)"
                  :key="index"
                  :src="imgUrl"
                  class="complaint-image"
                  fit="cover"
                  :preview-src-list="parseEvidenceUrls(complaint.evidenceUrls)"
                />
              </div>
            </div>
            
            <!-- 商家回复 -->
            <div v-if="complaint.reply" class="merchant-reply-complaint">
              <div class="reply-header">
                <el-icon><ChatDotRound /></el-icon>
                <span>商家回复</span>
              </div>
              <div class="reply-content">
                {{ complaint.reply }}
              </div>
              <div v-if="complaint.updateTime" class="reply-time">
                回复时间：{{ formatDateTime(complaint.updateTime) }}
              </div>
            </div>
          </div>
        </div>

        <!-- 确认收货操作区域 -->
        <div v-if="currentOrder.status === '待收货' || currentOrder.status === '已发货'" class="receive-section">
          <el-alert
            :title="currentOrder.status === '已发货' ? '确认收货提示' : '确认收货提示'"
            type="info"
            :closable="false"
            show-icon
            class="receive-alert"
          >
            <template #default>
              <p v-if="currentOrder.status === '已发货'">您的订单已发货，如果您已经收到商品并确认无误，请点击"确认收货"按钮。</p>
              <p v-else>如果您已经收到商品并确认无误，请点击"确认收货"按钮。</p>
              <p style="margin-top: 8px; font-size: 13px;">注意：确认收货后订单将无法修改，请谨慎操作。</p>
            </template>
          </el-alert>
          <div class="receive-actions">
            <el-button @click="detailVisible = false">取消</el-button>
            <el-button type="success" @click="handleConfirmReceiveInDetail" :loading="confirmingReceive">
              确认收货
            </el-button>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button 
          v-if="currentOrder && (currentOrder.status === '待收货' || currentOrder.status === '已发货')" 
          type="success" 
          @click="handleConfirmReceiveInDetail" 
          :loading="confirmingReceive"
        >
          确认收货
        </el-button>
      </template>
    </el-dialog>

    <!-- 评价对话框 -->
    <el-dialog
      v-model="reviewVisible"
      title="订单评价"
      width="600px"
      :close-on-click-modal="false"
    >
      <div class="review-content" v-if="currentReviewOrder">
        <el-form :model="reviewForm" label-width="80px">
          <el-form-item label="商品名称">
            <span>{{ currentReviewOrder.productName }}</span>
          </el-form-item>
          <el-form-item label="评分" required>
            <el-rate v-model="reviewForm.rating" :colors="['#99A9BF', '#F7BA2A', '#FF9900']" />
          </el-form-item>
          <el-form-item label="评价内容" required>
            <el-input
              v-model="reviewForm.content"
              type="textarea"
              :rows="4"
              placeholder="请输入您的评价内容"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
          <el-form-item label="晒图">
            <el-upload
              action="#"
              list-type="picture-card"
              :auto-upload="false"
              :on-change="handleImageChange"
              :on-remove="handleImageRemove"
              :file-list="imageList"
              :limit="5"
              multiple
            >
              <el-icon><Plus /></el-icon>
            </el-upload>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview" :loading="reviewing">
          提交评价
        </el-button>
      </template>
    </el-dialog>

    <!-- 投诉对话框 -->
    <el-dialog
      v-model="complaintVisible"
      title="订单投诉"
      width="600px"
      :close-on-click-modal="false"
    >
      <div class="complaint-content" v-if="currentComplaintOrder">
        <el-form :model="complaintForm" label-width="80px">
          <el-form-item label="订单编号">
            <span>{{ currentComplaintOrder.orderNumber }}</span>
          </el-form-item>
          <el-form-item label="投诉原因" required>
            <el-input
              v-model="complaintForm.reason"
              type="textarea"
              :rows="4"
              placeholder="请输入投诉原因，如商品质量问题、物流问题等"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
          <el-form-item label="证据图片">
            <el-upload
              action="#"
              list-type="picture-card"
              :auto-upload="false"
              :on-change="handleComplaintImageChange"
              :on-remove="handleComplaintImageRemove"
              :file-list="complaintImageList"
              :limit="5"
              multiple
            >
              <el-icon><Plus /></el-icon>
            </el-upload>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="complaintVisible = false">取消</el-button>
        <el-button type="primary" @click="submitComplaint" :loading="complainting">
          提交投诉
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { 
  getOrderList, 
  getOrderDetail, 
  cancelOrder, 
  confirmReceive,
  payOrder
} from '@/api/order'
import { addReview, getUserReviews } from '@/api/review'
import { addComplaint, getComplaintDetail, getComplaintList } from '@/api/complaint'
import { uploadFile } from '@/api/file'
import { Picture, Location, Notebook, CreditCard, ChatDotRound, Wallet, Plus, Clock } from '@element-plus/icons-vue'
import request from '@/utils/request'

export default {
  name: 'MyOrders',
  components: {
    Picture,
    Location,
    Notebook,
    CreditCard,
    ChatDotRound,
    Wallet,
    Plus
  },
  data() {
    return {
      loading: false,
      orders: [],
      currentStatus: '',
      pageNum: 1,
      pageSize: 10,
      total: 0,
      paymentVisible: false,
      detailVisible: false,
      reviewVisible: false,
      complaintVisible: false,
      currentOrder: null,
      currentReviewOrder: null,
      currentComplaintOrder: null,
      paying: false,
      reviewing: false,
      complainting: false,
      confirmingReceive: false,
      orderReviews: [],  // 订单评价列表
      orderComplaints: [],  // 订单投诉列表
      paymentForm: {
        method: 'alipay'
      },
      reviewForm: {
        orderId: null,
        productId: null,
        rating: 5,
        content: '',
        imageUrls: ''
      },
      complaintForm: {
        orderId: null,
        reason: '',
        evidenceUrls: ''
      },
      imageList: [],
      complaintImageList: [],
      uploadingImages: 0  // 正在上传的图片数量
    }
  },
  created() {
    this.loadOrders()
  },
  methods: {
    async loadOrders() {
      this.loading = true
      try {
        const response = await getOrderList({
          status: this.currentStatus,
          pageNum: this.pageNum,
          pageSize: this.pageSize
        })
        console.log('订单数据:', response)
        this.orders = response.data?.records || []
        this.total = response.data?.total || 0
      } catch (error) {
        console.error('加载订单失败:', error)
        this.$message.error('加载订单失败，请稍后重试')
      } finally {
        this.loading = false
      }
    },
    handleStatusChange() {
      this.pageNum = 1
      this.loadOrders()
    },
    handleSizeChange(size) {
      this.pageSize = size
      this.pageNum = 1
      this.loadOrders()
    },
    handleCurrentChange(page) {
      this.pageNum = page
      this.loadOrders()
    },
    handleCancelOrder(order) {
      this.$prompt('请输入取消原因', '取消订单', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPattern: /.+/,
        inputErrorMessage: '请输入取消原因'
      }).then(({ value }) => {
        cancelOrder(order.id)
          .then(() => {
            this.$message.success('订单已取消')
            this.loadOrders()
          })
          .catch(error => {
            console.error('取消订单失败:', error)
            this.$message.error('取消订单失败，请稍后重试')
          })
      }).catch(() => {})
    },
    handlePayOrder(order) {
      this.currentOrder = { ...order }
      this.paymentForm.method = order.paymentMethod || 'alipay'
      this.paymentVisible = true
    },
    async confirmPayment() {
      this.paying = true
      try {
        // 调用支付接口
        await payOrder(this.currentOrder.id, this.paymentForm.method)
        
        this.$message.success('支付成功，订单状态已更新为待发货')
        this.paymentVisible = false
        this.loadOrders()
      } catch (error) {
        console.error('支付失败:', error)
        this.$message.error('支付失败，请稍后重试')
      } finally {
        this.paying = false
      }
    },
    async viewOrderDetail(order) {
      try {
        const response = await getOrderDetail(order.id)
        this.currentOrder = response.data
        this.detailVisible = true
        
        // 加载该订单的评价
        await this.loadOrderReviews(order.id)
        
        // 加载该订单的投诉
        await this.loadOrderComplaints(order.id)
      } catch (error) {
        console.error('获取订单详情失败:', error)
        this.$message.error('获取订单详情失败')
      }
    },
    async viewOrderDetailInPayment() {
      // 在支付对话框中查看详情时，先获取最新的订单详情
      if (this.currentOrder && this.currentOrder.id) {
        try {
          const response = await getOrderDetail(this.currentOrder.id)
          this.currentOrder = response.data
          this.paymentVisible = false
          this.detailVisible = true
        } catch (error) {
          console.error('获取订单详情失败:', error)
          this.$message.error('获取订单详情失败')
        }
      }
    },
    async loadOrderReviews(orderId) {
      try {
        const response = await getUserReviews(1, 100)
        const allReviews = response.data?.records || response.data || []
        
        // 筛选出该订单的评价
        this.orderReviews = allReviews.filter(review => review.orderId === orderId)
        
        console.log('订单评价:', this.orderReviews)
      } catch (error) {
        console.error('加载评价失败:', error)
        this.orderReviews = []
      }
    },
    async loadOrderComplaints(orderId) {
      try {
        // 使用 getComplaintList 接口，传入 orderId 参数
        const response = await getComplaintList({ orderId: orderId })
        const allComplaints = response.data?.records || response.data || []
        
        // 筛选出该订单的投诉
        this.orderComplaints = allComplaints.filter(complaint => complaint.orderId === orderId)
        
        console.log('订单投诉:', this.orderComplaints)
      } catch (error) {
        console.error('加载投诉失败:', error)
        this.orderComplaints = []
      }
    },
    // 获取投诉状态类型
    getComplaintStatusType(status) {
      const statusMap = {
        '待处理': 'warning',
        '处理中': 'primary',
        '已处理': 'success',
        '已驳回': 'info'
      }
      return statusMap[status] || 'info'
    },
    // 解析证据图片 URL
    parseEvidenceUrls(evidenceUrls) {
      if (!evidenceUrls) return []
      
      try {
        // 尝试解析 JSON 数组
        if (typeof evidenceUrls === 'string') {
          if (evidenceUrls.startsWith('[')) {
            const urls = JSON.parse(evidenceUrls)
            return Array.isArray(urls) ? urls : [evidenceUrls]
          }
          // 逗号分隔的字符串
          return evidenceUrls.split(',').filter(url => url.trim())
        }
        return Array.isArray(evidenceUrls) ? evidenceUrls : [evidenceUrls]
      } catch (error) {
        console.error('解析图片 URL 失败:', error)
        return []
      }
    },
    handleReviewOrder(order, product) {
      // 验证订单状态
      if (order.status !== '已完成') {
        this.$message.warning('只有已完成的订单才能评价')
        return
      }
      
      // 打开评价对话框
      console.log('订单数据:', order)
      console.log('商品数据:', product)
      console.log('订单状态:', order.status)
      
      this.currentReviewOrder = {
        ...product,
        orderId: order.id,
        orderNumber: order.orderNumber
      }
      this.reviewForm = {
        orderId: order.id,
        productId: product.productId,
        rating: 5,
        content: '',
        imageUrls: ''
      }
      this.imageList = []
      this.reviewVisible = true
    },
    handleImageChange(file, fileList) {
      this.imageList = fileList
      // 自动上传选择的图片
      if (file.raw) {
        this.uploadImage(file.raw, file)
      }
    },
    handleImageRemove(file, fileList) {
      this.imageList = fileList
    },
    async uploadImage(rawFile, fileObj) {
      this.uploadingImages++
      try {
        const response = await uploadFile(rawFile)
        
        // 将上传成功的 URL 保存到 file 对象的 url 属性
        if (response.code === 200 && response.data) {
          fileObj.url = response.data
          console.log('图片上传成功:', response.data)
        } else {
          throw new Error('图片上传失败')
        }
      } catch (error) {
        console.error('图片上传失败:', error)
        this.$message.error('图片上传失败，请重试')
        // 上传失败时从列表中移除
        const index = this.imageList.indexOf(fileObj)
        if (index > -1) {
          this.imageList.splice(index, 1)
        }
      } finally {
        this.uploadingImages--
      }
    },
    async submitReview() {
      // 验证评价内容
      if (!this.reviewForm.content || this.reviewForm.content.trim() === '') {
        this.$message.warning('请输入评价内容')
        return
      }
      
      // 检查是否有图片正在上传
      if (this.uploadingImages > 0) {
        this.$message.warning('请等待图片上传完成后再提交')
        return
      }
      
      // 检查图片是否都已上传完成
      const uploadingImages = this.imageList.filter(file => !file.url)
      if (uploadingImages.length > 0) {
        this.$message.warning('有图片上传失败，请重新上传或删除')
        return
      }
      
      // 处理图片 URL（使用上传后返回的 URL）
      const imageUrls = this.imageList
        .filter(file => file.url)
        .map(file => file.url)
        .join(',')
      
      console.log('拼接后的图片 URL:', imageUrls)
      
      this.reviewing = true
      try {
        const reviewData = {
          orderId: this.reviewForm.orderId,
          productId: this.reviewForm.productId,
          rating: this.reviewForm.rating,
          content: this.reviewForm.content,
          imageUrls: imageUrls || null
        }
        
        console.log('提交评价数据:', reviewData)
        
        await addReview(reviewData)
        
        this.$message.success('评价提交成功')
        this.reviewVisible = false
        this.loadOrders()
      } catch (error) {
        console.error('提交评价失败:', error)
        const errorMsg = error.msg || error.message || '提交评价失败，请稍后重试'
        this.$message.error(errorMsg)
      } finally {
        this.reviewing = false
      }
    },
    handleComplaintOrder(order) {
      // 验证订单状态
      if (order.status !== '已完成') {
        this.$message.warning('只有已完成的订单才能投诉')
        return
      }
      
      // 打开投诉对话框
      this.currentComplaintOrder = {
        id: order.id,
        orderNumber: order.orderNumber
      }
      this.complaintForm = {
        orderId: order.id,
        reason: '',
        evidenceUrls: ''
      }
      this.complaintImageList = []
      this.complaintVisible = true
    },
    handleComplaintImageChange(file, fileList) {
      this.complaintImageList = fileList
      // 自动上传选择的图片
      if (file.raw) {
        this.uploadComplaintImage(file.raw, file)
      }
    },
    handleComplaintImageRemove(file, fileList) {
      this.complaintImageList = fileList
    },
    async uploadComplaintImage(rawFile, fileObj) {
      this.uploadingImages++
      try {
        const response = await uploadFile(rawFile)
        
        if (response.code === 200 && response.data) {
          fileObj.url = response.data
          console.log('图片上传成功:', response.data)
        } else {
          throw new Error('图片上传失败')
        }
      } catch (error) {
        console.error('图片上传失败:', error)
        this.$message.error('图片上传失败，请重试')
        const index = this.complaintImageList.indexOf(fileObj)
        if (index > -1) {
          this.complaintImageList.splice(index, 1)
        }
      } finally {
        this.uploadingImages--
      }
    },
    async submitComplaint() {
      // 验证投诉原因
      if (!this.complaintForm.reason || this.complaintForm.reason.trim() === '') {
        this.$message.warning('请输入投诉原因')
        return
      }
      
      // 检查是否有图片正在上传
      if (this.uploadingImages > 0) {
        this.$message.warning('请等待图片上传完成后再提交')
        return
      }
      
      // 检查图片是否都已上传完成
      const uploadingImages = this.complaintImageList.filter(file => !file.url)
      if (uploadingImages.length > 0) {
        this.$message.warning('有图片上传失败，请重新上传或删除')
        return
      }
      
      // 处理图片 URL
      const evidenceUrls = this.complaintImageList
        .filter(file => file.url)
        .map(file => file.url)
        .join(',')
      
      console.log('拼接后的证据 URL:', evidenceUrls)
      
      this.complainting = true
      try {
        const complaintData = {
          orderId: this.complaintForm.orderId,
          reason: this.complaintForm.reason,
          evidenceUrls: evidenceUrls || null
        }
        
        console.log('提交投诉数据:', complaintData)
        
        await addComplaint(complaintData)
        
        this.$message.success('投诉提交成功，我们会尽快处理')
        this.complaintVisible = false
        this.loadOrders()
      } catch (error) {
        console.error('提交投诉失败:', error)
        const errorMsg = error.msg || error.message || '提交投诉失败，请稍后重试'
        this.$message.error(errorMsg)
      } finally {
        this.complainting = false
      }
    },
    handleConfirmReceive(order) {
      this.$confirm('确认已收到商品吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        confirmReceive(order.id)
          .then(() => {
            this.$message.success('已确认收货')
            this.loadOrders()
          })
          .catch(error => {
            console.error('确认收货失败:', error)
            this.$message.error('确认收货失败，请稍后重试')
          })
      }).catch(() => {})
    },
    handleConfirmReceiveInDetail() {
      this.$confirm('确认已收到商品吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.confirmingReceive = true
        confirmReceive(this.currentOrder.id)
          .then(() => {
            this.$message.success('已确认收货，订单状态已更新为已完成')
            this.detailVisible = false
            this.loadOrders()
          })
          .catch(error => {
            console.error('确认收货失败:', error)
            this.$message.error('确认收货失败，请稍后重试')
          })
          .finally(() => {
            this.confirmingReceive = false
          })
      }).catch(() => {})
    },
    goShopping() {
      this.$router.push('/products')
    },
    formatDateTime(dateTime) {
      if (!dateTime) return ''
      const date = new Date(dateTime)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    },
    formatAddress(order) {
      // 拼接完整的收货地址
      const parts = [
        order.receiverProvince,
        order.receiverCity,
        order.receiverDistrict,
        order.receiverDetailAddress
      ].filter(part => part && part.trim() !== '')
      
      const address = parts.join('')
      const receiver = order.receiverName ? ` [${order.receiverName}]` : ''
      const phone = order.receiverPhone ? ` ${order.receiverPhone}` : ''
      
      return `${address}${receiver}${phone}`
    },
    getStatusClass(status) {
      const classMap = {
        '待支付': 'pending_payment',
        '待发货': 'pending_delivery',
        '已发货': 'shipped',
        '待收货': 'delivered',
        '已完成': 'completed',
        '已取消': 'cancelled'
      }
      return classMap[status] || status
    },
    getStatusText(status) {
      // 直接返回状态文本（已经是中文）
      return status || '未知状态'
    },
    getStatusType(status) {
      const typeMap = {
        '待支付': 'warning',
        '待发货': 'primary',
        '已发货': 'success',
        '待收货': 'success',
        '已完成': 'success',
        '已取消': 'info',
        '已支付': 'success'
      }
      return typeMap[status] || 'info'
    },
    getPaymentMethodText(method) {
      if (!method) return '未选择'
      const methodMap = {
        'ALIPAY': '支付宝',
        'WECHAT': '微信支付',
        'CARD': '银行卡',
        'alipay': '支付宝',
        'wechat': '微信支付',
        'card': '银行卡'
      }
      return methodMap[method] || method
    }
  }
}
</script>

<style lang="scss" scoped>
.orders-container {
  padding: 20px;
  min-height: calc(100vh - 140px);
  background: #f5f7fa;
}

.orders-card {
  max-width: 1200px;
  margin: 0 auto;
  
  :deep(.el-card__header) {
    padding: 15px 20px;
    background: #fafafa;
    border-bottom: 1px solid #e8e8e8;
  }
}

.orders-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.orders-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.filter-section {
  padding: 15px 0;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 20px;
}

.orders-content {
  .empty-orders {
    padding: 100px 0;
    text-align: center;
  }
}

.order-item {
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  margin-bottom: 20px;
  background: #fff;
  overflow: hidden;
  transition: all 0.3s ease;
  
  &:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  }
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: #f5f7fa;
  border-bottom: 1px solid #e8e8e8;
  font-size: 13px;
  color: #606266;
  
  .order-time {
    flex: 1;
  }
  
  .order-status {
    padding: 4px 12px;
    border-radius: 4px;
    font-weight: 600;
    font-size: 12px;
    
    &.status-待支付 {
      background: #fdf6ec;
      color: #e6a23c;
    }
    
    &.status-待发货 {
      background: #ecf5ff;
      color: #409eff;
    }
    
    &.status-已发货 {
      background: #f0f9eb;
      color: #67c23a;
    }
    
    &.status-待收货 {
      background: #f0f9eb;
      color: #67c23a;
    }
    
    &.status-已完成 {
      background: #f0f9eb;
      color: #67c23a;
    }
    
    &.status-已取消 {
      background: #f4f4f5;
      color: #909399;
    }
  }
  
  .order-id {
    margin-left: 20px;
    font-family: monospace;
  }
}

.order-products {
  padding: 20px;
}

.order-product {
  display: flex;
  align-items: center;
  padding: 15px 0;
  border-bottom: 1px solid #ebeef5;
  
  &:last-child {
    border-bottom: none;
  }
}

.product-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  margin-right: 15px;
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
  margin-right: 15px;
  color: #909399;
}

.product-info {
  flex: 1;
}

.product-name {
  font-size: 14px;
  color: #303133;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  line-height: 1.6;
}

.product-spec {
  font-size: 12px;
  color: #909399;
}

.product-price {
  text-align: right;
  font-size: 14px;
  color: #f56c6c;
  font-weight: 600;
  
  .product-quantity {
    display: block;
    margin-top: 4px;
    font-size: 12px;
    color: #606266;
    font-weight: normal;
  }
}

.order-info {
  padding: 15px 20px;
  background: #fafafa;
  border-top: 1px solid #e8e8e8;
  border-bottom: 1px solid #e8e8e8;
  font-size: 13px;
  color: #606266;
  
  .order-address,
  .order-remark {
    display: flex;
    align-items: center;
    gap: 6px;
    margin-bottom: 8px;
  }
  
  .order-total {
    text-align: right;
    margin-top: 10px;
    font-size: 14px;
    
    .total-price {
      font-size: 20px;
      color: #f56c6c;
      font-weight: bold;
    }
    
    .cancel-reason {
      display: block;
      margin-top: 4px;
      font-size: 12px;
      color: #909399;
    }
  }
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 15px 20px;
}

.pagination-section {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}

.payment-content {
  padding: 10px 0;
}

.payment-info,
.payment-method {
  margin-bottom: 20px;
  
  h4 {
    margin: 0 0 15px 0;
    font-size: 14px;
    color: #303133;
  }
}

.payment-amount {
  font-size: 20px;
  color: #f56c6c;
  font-weight: bold;
}

.payment-methods {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.payment-method-item {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 15px;
}

.detail-content {
  padding: 10px 0;
}

.detail-section {
  margin-top: 20px;
  
  h4 {
    margin: 0 0 15px 0;
    font-size: 14px;
    color: #303133;
  }
}

.detail-total {
  font-size: 18px;
  color: #f56c6c;
  font-weight: bold;
}

.detail-product-image {
  width: 60px;
  height: 60px;
  border-radius: 4px;
  object-fit: cover;
}

.detail-product-image-empty {
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  border-radius: 4px;
  color: #909399;
}

.review-content {
  padding: 10px 0;
}

.review-content .el-form-item {
  margin-bottom: 20px;
}

.complaint-content {
  padding: 10px 0;
}

.complaint-content .el-form-item {
  margin-bottom: 20px;
}

// 订单详情中的评价展示样式
.review-item {
  margin-bottom: 20px;
  padding: 15px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  background: #fff;
  
  .review-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 10px;
    
    .review-product {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 14px;
      font-weight: 600;
      color: #303133;
    }
  }
  
  .review-content-text {
    font-size: 14px;
    color: #606266;
    line-height: 1.6;
    margin-bottom: 10px;
  }
  
  .review-images {
    display: flex;
    gap: 10px;
    margin-bottom: 10px;
    flex-wrap: wrap;
    
    .review-image {
      width: 80px;
      height: 80px;
      border-radius: 4px;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        transform: scale(1.05);
      }
    }
  }
  
  .review-time {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    color: #909399;
  }
  
  .merchant-reply {
    margin-top: 15px;
    padding: 12px;
    background: #f8f9fa;
    border-radius: 6px;
    border-left: 3px solid #409EFF;
    
    .reply-header {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 13px;
      font-weight: 600;
      color: #409EFF;
      margin-bottom: 8px;
    }
    
    .reply-content {
      font-size: 14px;
      color: #606266;
      line-height: 1.6;
      margin-bottom: 6px;
    }
    
    .reply-time {
      font-size: 12px;
      color: #909399;
    }
  }
}

// 订单详情中的投诉展示样式
.complaint-item {
  margin-bottom: 20px;
  padding: 15px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  background: #fff;
  
  .complaint-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    padding-bottom: 10px;
    border-bottom: 1px solid #f0f2f5;
    
    .complaint-info {
      display: flex;
      align-items: center;
      gap: 15px;
      
      .complaint-order {
        font-size: 14px;
        color: #606266;
        font-weight: 500;
      }
    }
    
    .complaint-time {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 12px;
      color: #909399;
    }
  }
  
  .complaint-content-display {
    margin-bottom: 15px;
    
    .complaint-label {
      font-size: 13px;
      font-weight: 600;
      color: #909399;
      margin-bottom: 8px;
    }
    
    .complaint-reason {
      font-size: 14px;
      color: #303133;
      line-height: 1.6;
      padding: 10px;
      background: #f8f9fa;
      border-radius: 6px;
    }
  }
  
  .complaint-images {
    margin-bottom: 15px;
    
    .complaint-label {
      font-size: 13px;
      font-weight: 600;
      color: #909399;
      margin-bottom: 8px;
    }
    
    .complaint-image-list {
      display: flex;
      gap: 10px;
      flex-wrap: wrap;
      
      .complaint-image {
        width: 80px;
        height: 80px;
        border-radius: 4px;
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover {
          transform: scale(1.05);
        }
      }
    }
  }
  
  .merchant-reply-complaint {
    margin-top: 15px;
    padding: 12px;
    background: #f8f9fa;
    border-radius: 6px;
    border-left: 3px solid #E6A23C;
    
    .reply-header {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 13px;
      font-weight: 600;
      color: #E6A23C;
      margin-bottom: 8px;
    }
    
    .reply-content {
      font-size: 14px;
      color: #606266;
      line-height: 1.6;
      margin-bottom: 6px;
    }
    
    .reply-time {
      font-size: 12px;
      color: #909399;
    }
  }
}

.receive-section {
  margin-top: 20px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  
  .receive-alert {
    margin-bottom: 15px;
    
    p {
      margin: 0;
      line-height: 1.6;
    }
  }
  
  .receive-actions {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
  }
}
</style>
