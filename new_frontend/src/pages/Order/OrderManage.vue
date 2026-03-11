<template>
  <div class="order-container">
    <!-- 顶部卡片式搜索框 -->
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="formInline" class="demo-form-inline">
        <el-form-item label="订单编号" prop="orderNumber">
          <el-input placeholder="请输入订单编号" v-model="formInline.filterForm.orderNumber" clearable
            @clear="findByLike"></el-input>
        </el-form-item>
        <el-form-item label="订单状态" prop="status">
          <el-select v-model="formInline.filterForm.status" placeholder="请选择状态" clearable @clear="findByLike" style="width: 120px;">
            <el-option label="待付款" value="待付款"></el-option>
            <el-option label="已支付" value="已支付"></el-option>
            <el-option label="待发货" value="待发货"></el-option>
            <el-option label="已发货" value="已发货"></el-option>
            <el-option label="待收货" value="待收货"></el-option>
            <el-option label="已完成" value="已完成"></el-option>
            <el-option label="已取消" value="已取消"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="findByLike" :loading="listLoading">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 主内容区卡片 -->
    <el-card shadow="never" class="table-card">
      <!-- 表格区域 -->
      <el-table :data="list" style="width: 100%" border stripe highlight-current-row v-loading="listLoading">
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="orderNo" label="订单编号" width="180" show-overflow-tooltip></el-table-column>
        <el-table-column prop="userName" label="用户姓名" width="120" show-overflow-tooltip></el-table-column>
        <el-table-column label="订单金额" width="100" align="center">
          <template #default="scope">
            <span>¥{{ scope.row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="支付方式" width="120" align="center" show-overflow-tooltip>
          <template #default="scope">
            <span>{{ scope.row.paymentMethod === 'ALIPAY' ? '支付宝' : scope.row.paymentMethod === 'WECHAT' ? '微信' : scope.row.paymentMethod }}</span>
          </template>
        </el-table-column>
        <el-table-column label="订单状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="receiverName" label="收货人" width="100" show-overflow-tooltip></el-table-column>
        <el-table-column prop="receiverPhone" label="联系电话" width="130" show-overflow-tooltip></el-table-column>
        <el-table-column prop="receiverAddress" label="收货地址" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" width="260" fixed="right" align="center">
          <template #default="scope">
            <el-button-group>
              <el-button type="primary" icon="View" @click="viewDetail(scope.row)" plain>
                详情
              </el-button>
              <el-button 
                v-if="canUpdateStatus(scope.row.status)"
                type="warning" 
                icon="Edit" 
                @click="updateStatusClick(scope.row)" 
                plain
              >
                修改状态
              </el-button>
              <el-button 
                v-if="scope.row.status === '待发货' || scope.row.status === '已支付'"
                type="success" 
                icon="Box" 
                @click="shipOrderClick(scope.row)" 
                plain
              >
                发货
              </el-button>
              <el-button 
                v-if="scope.row.status === '待收货'"
                type="primary" 
                icon="CircleCheck" 
                @click="confirmReceive(scope.row)" 
                plain
              >
                确认收货
              </el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页优化 -->
      <div class="pagination-container">
        <el-pagination 
          background 
          @size-change="handleSizeChange" 
          @current-change="handleCurrentChange"
          :current-page="pageNum" 
          :page-sizes="[10, 20, 50, 100]" 
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper" 
          :total="total"
        />
      </div>
    </el-card>

    <!-- 订单详情对话框 -->
    <el-dialog title="订单详情" v-model="detailDialog" width="70%" center>
      <el-descriptions :column="2" border v-if="detailForm">
        <el-descriptions-item label="订单编号">{{ detailForm.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="用户姓名">{{ detailForm.userName }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(detailForm.status)">
            {{ detailForm.status }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="订单金额">¥{{ detailForm.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="支付方式">{{ detailForm.paymentMethod === 'ALIPAY' ? '支付宝' : detailForm.paymentMethod === 'WECHAT' ? '微信' : detailForm.paymentMethod }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailForm.createTime }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ detailForm.receiverName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detailForm.receiverPhone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ detailForm.receiverAddress }}</el-descriptions-item>
        <el-descriptions-item label="订单备注" :span="2">{{ detailForm.note || '无' }}</el-descriptions-item>
      </el-descriptions>
      <el-divider>商品列表</el-divider>
      <el-table :data="detailForm.orderItems" border stripe>
        <el-table-column prop="productName" label="商品名称"></el-table-column>
        <el-table-column prop="productImage" label="商品图片" width="100" align="center">
          <template #default="scope">
            <el-image 
              v-if="scope.row.productImage"
              :src="scope.row.productImage" 
              style="width: 60px; height: 60px; cursor: pointer;"
              fit="cover"
            />
            <span v-else>无图片</span>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="单价" width="100" align="center">
          <template #default="scope">
            <span>¥{{ scope.row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="80" align="center"></el-table-column>
        <el-table-column label="小计" width="100" align="center">
          <template #default="scope">
            <span>¥{{ (scope.row.price * scope.row.quantity).toFixed(2) }}</span>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="detailDialog = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 修改订单状态对话框 -->
    <el-dialog title="修改订单状态" v-model="updateStatusDialog" width="50%" center>
      <el-form :model="updateStatusForm" ref="updateStatusFormRef" label-width="120px">
        <el-form-item label="当前状态">
          <el-tag :type="getStatusType(updateStatusForm.oldStatus)">
            {{ updateStatusForm.oldStatus }}
          </el-tag>
        </el-form-item>
        <el-form-item label="新状态" prop="newStatus">
          <el-select v-model="updateStatusForm.newStatus" placeholder="请选择新状态" style="width: 100%;">
            <el-option label="待付款" value="待付款"></el-option>
            <el-option label="已支付" value="已支付"></el-option>
            <el-option label="待发货" value="待发货"></el-option>
            <el-option label="已发货" value="已发货"></el-option>
            <el-option label="待收货" value="待收货"></el-option>
            <el-option label="已完成" value="已完成"></el-option>
            <el-option label="已取消" value="已取消"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="updateStatusDialog = false">取消</el-button>
        <el-button type="primary" @click="updateOrderStatus">确认修改</el-button>
      </template>
    </el-dialog>

    <!-- 订单发货对话框 -->
    <el-dialog title="订单发货" v-model="shipDialog" width="400px" center>
      <div style="text-align: center; padding: 20px;">
        <p style="font-size: 16px; margin-bottom: 10px;">确定要发货订单 <strong>{{ shipForm.orderNo }}</strong> 吗？</p>
        <p style="color: #666; font-size: 14px;">发货后订单状态将变为"已发货"</p>
      </div>
      <template #footer>
        <el-button @click="shipDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmShip">确认发货</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { getAllOrders, getOrderDetail, adminUpdateOrderStatus, confirmReceive as apiConfirmReceive, adminShipOrder } from '@/api/order'
import { getUserSimpleList } from '@/api/user'
import { useAuthStore } from '@/utils/auth'
import { VideoPause, VideoPlay, InfoFilled, View, Edit, Check, CircleCheck, Box } from '@element-plus/icons-vue'

export default {
  components: {
    VideoPause,
    VideoPlay,
    InfoFilled,
    View,
    Edit,
    Check,
    CircleCheck,
    Box
  },
  data() {
    return {
      list: null,
      listLoading: true,
      total: 0,
      pageNum: 1,
      pageSize: 10,
      detailDialog: false,
      updateStatusDialog: false,
      shipDialog: false, // 发货对话框
      userMap: {}, // 存储用户 ID 到用户名的映射
      formInline: {
        filterForm: {
          orderNumber: '',
          status: ''
        }
      },
      detailForm: {
        id: '',
        orderNo: '',
        userId: '',
        userName: '',
        totalAmount: 0,
        paymentMethod: '',
        status: '',
        receiverName: '',
        receiverPhone: '',
        receiverAddress: '',
        note: '',
        createTime: '',
        orderItems: []
      },
      updateStatusForm: {
        orderId: '',
        oldStatus: '',
        newStatus: ''
      },
      shipForm: {
        orderId: '',
        orderNo: ''
      },
      headers: {
        'Authorization': ''
      }
    }
  },
  created() {
    this.loadUserList()
    this.fetchData()
    const authStore = useAuthStore()
    this.headers.Authorization = authStore.userToken
  },
  methods: {
    // 加载用户列表，建立 ID 到用户名的映射
    loadUserList() {
      getUserSimpleList().then(response => {
        console.log('用户列表响应:', response)
        const users = response.data || []
        users.forEach(user => {
          this.userMap[user.id] = user.username || user.name || `用户${user.id}`
        })
        console.log('用户映射:', this.userMap)
      }).catch(error => {
        console.error('获取用户列表失败:', error)
      })
    },
    // 映射后端状态到前端状态
    mapStatus(status) {
      const statusMap = {
        'PENDING_PAYMENT': '待付款',
        'PAID': '已支付',
        '待发货': '待发货',
        'SHIPPED': '待收货',
        'DELIVERED': '待收货',
        'COMPLETED': '已完成',
        '已完成': '已完成',
        'CANCELLED': '已取消',
        '已取消': '已取消'
      }
      return statusMap[status] || status
    },
    getStatusType(status) {
      const statusMap = {
        '待付款': 'warning',
        '待发货': 'primary',
        '待收货': 'success',
        '已完成': 'success',
        '已取消': 'info'
      }
      return statusMap[status] || 'info'
    },
    canUpdateStatus(status) {
      // 管理员可以修改所有状态的订单（无限制）
      return true
    },
    isAllowedTransition(fromStatus, toStatus) {
      // 管理员修改状态无限制，允许修改为任何状态
      return true
    },
    fetchData() {
      this.listLoading = true
      getAllOrders({
        orderNumber: this.formInline.filterForm.orderNumber,
        status: this.formInline.filterForm.status,
        pageNum: this.pageNum,
        pageSize: this.pageSize
      }).then(response => {
        console.log('订单列表响应:', response)
        // 后端返回的数据可能是 records 或直接是 data
        const orders = response.data?.records || response.data || []
        this.list = orders.map(order => {
          // 根据后端返回的字段映射到前端字段
          const mappedOrder = {
            id: order.id,
            orderNo: order.orderNumber || order.orderNo,
            userId: order.userId,
            userName: this.userMap[order.userId] || `用户${order.userId}`,
            totalAmount: order.totalAmount,
            paymentMethod: order.paymentMethod,
            status: this.mapStatus(order.status),
            receiverName: order.receiverName,
            receiverPhone: order.receiverPhone,
            receiverAddress: this.buildReceiverAddress(order),
            createTime: order.createTime,
            note: order.note,
            orderItems: order.orderItems || []
          }
          return mappedOrder
        })
        this.total = response.data?.total || orders.length
        console.log('处理后订单数据:', {
          list: this.list,
          total: this.total
        })
      }).catch(error => {
        this.$message.error('数据加载失败：' + (error.message || '未知错误'))
        console.error('错误详情:', error)
      }).finally(() => {
        this.listLoading = false
      })
    },
    buildReceiverAddress(order) {
      const parts = [
        order.receiverProvince,
        order.receiverCity,
        order.receiverDistrict,
        order.receiverDetailAddress
      ].filter(Boolean)
      return parts.join(' ')
    },
    handleSizeChange(pageSize) {
      this.pageSize = pageSize
      this.fetchData()
    },
    handleCurrentChange(pageNum) {
      this.pageNum = pageNum
      this.fetchData()
    },
    findByLike() {
      this.pageNum = 1
      this.fetchData()
    },
    viewDetail(row) {
      // 直接从列表数据中复制完整信息
      this.detailForm = {
        id: row.id,
        orderNo: row.orderNo,
        userId: row.userId,
        userName: row.userName,
        totalAmount: row.totalAmount,
        paymentMethod: row.paymentMethod,
        status: row.status,
        receiverName: row.receiverName,
        receiverPhone: row.receiverPhone,
        receiverAddress: row.receiverAddress,
        note: row.note,
        createTime: row.createTime,
        orderItems: row.orderItems || []
      }
      this.detailDialog = true
    },
    updateStatusClick(row) {
      this.updateStatusForm = {
        orderId: row.id,
        oldStatus: row.status,
        newStatus: ''
      }
      this.updateStatusDialog = true
    },
    updateOrderStatus() {
      if (!this.updateStatusForm.newStatus) {
        this.$message.error('请选择新状态')
        return
      }
      adminUpdateOrderStatus(this.updateStatusForm.orderId, this.updateStatusForm.newStatus).then(response => {
        this.$message.success('状态修改成功')
        this.updateStatusDialog = false
        this.fetchData()
      }).catch(error => {
        this.$message.error('状态修改失败：' + (error.message || '未知错误'))
      })
    },
    shipOrderClick(row) {
      this.shipForm = {
        orderId: row.id,
        orderNo: row.orderNo
      }
      this.shipDialog = true
    },
    confirmShip() {
      // 调用管理员修改订单状态接口，将状态修改为"已发货"
      adminUpdateOrderStatus(this.shipForm.orderId, '已发货').then(response => {
        this.$message.success('发货成功')
        this.shipDialog = false
        this.fetchData()
      }).catch(error => {
        this.$message.error('发货失败：' + (error.message || '未知错误'))
      })
    },
    confirmReceive(row) {
      this.$confirm(`确认收货订单 "${row.orderNo}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        apiConfirmReceive(row.id).then(response => {
          this.$message.success('确认收货成功')
          this.fetchData()
        }).catch(error => {
          this.$message.error('确认收货失败：' + (error.message || '未知错误'))
        })
      }).catch(() => {
        this.$message.info('已取消操作')
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.order-container {
  padding: 20px;
  
  .search-card {
    margin-bottom: 20px;
    
    ::v-deep .el-card__body {
      padding: 20px;
    }
    
    .el-form-item {
      margin-bottom: 0;
    }
  }
  
  .table-card {
    ::v-deep .el-card__body {
      padding: 0;
      color: black;
    }
    
    .el-table {
      font-size: 14px;
      
      th {
        background-color: #f5f7fa;
      }
    }
    
    .pagination-container {
      padding: 16px;
      text-align: right;
    }
  }
}

.el-button-group {
  .el-button {
    margin: 0 3px;
    
    &:first-child {
      margin-left: 0;
    }
    
    &:last-child {
      margin-right: 0;
    }
  }
}

.delete-confirm-dialog {
  .el-message-box__headerbtn {
    display: none;
  }
  
  .el-message-box__btns {
    text-align: center;
    
    .el-button {
      min-width: 100px;
      padding: 10px 20px;
      
      &--danger {
        background-color: #f56c6c;
        border-color: #f56c6c;
        color: white;
        
        &:hover {
          background-color: #f78989;
          border-color: #f78989;
        }
      }
    }
  }
}
</style>
