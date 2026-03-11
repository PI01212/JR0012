<template>
  <div class="complaint-container">
    <!-- 顶部卡片式搜索框 -->
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="formInline" class="demo-form-inline">
        <el-form-item label="订单编号" prop="orderId">
          <el-select 
            v-model="formInline.filterForm.orderId" 
            placeholder="请选择订单编号" 
            filterable 
            clearable 
            @clear="findByLike"
            style="width: 200px;"
          >
            <el-option 
              v-for="order in orderList" 
              :key="order.id" 
              :label="order.orderNumber" 
              :value="order.id"
            >
              <span style="float: left">{{ order.orderNumber }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px; margin-left: 10px;">
                ¥{{ order.totalAmount }}
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="投诉状态" prop="status">
          <el-select v-model="formInline.filterForm.status" placeholder="请选择状态" clearable @clear="findByLike" style="width: 120px;">
            <el-option label="待处理" value="待处理"></el-option>
            <el-option label="处理中" value="处理中"></el-option>
            <el-option label="已回复" value="已回复"></el-option>
            <el-option label="已完成" value="已完成"></el-option>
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
        <el-table-column label="订单编号" width="180" show-overflow-tooltip>
          <template #default="scope">
            <span>{{ scope.row.orderNumber || this.orderMap[scope.row.orderId] || `订单${scope.row.orderId}` }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="用户 ID" width="100" align="center"></el-table-column>
        <el-table-column prop="userName" label="用户姓名" width="120" show-overflow-tooltip></el-table-column>
        <el-table-column prop="reason" label="投诉原因" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column label="证据图片" width="100" align="center">
          <template #default="scope">
            <el-image 
              v-if="scope.row.evidenceUrls && scope.row.evidenceUrls.length > 0"
              :src="scope.row.evidenceUrls[0]" 
              :preview-src-list="scope.row.evidenceUrls"
              style="width: 60px; height: 60px; cursor: pointer;"
              fit="cover"
            />
            <span v-else>无证据</span>
          </template>
        </el-table-column>
        <el-table-column label="投诉状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reply" label="商家回复" min-width="150" show-overflow-tooltip>
          <template #default="scope">
            <span v-if="scope.row.reply">{{ scope.row.reply }}</span>
            <span v-else style="color: #999;">暂无回复</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" width="300" fixed="right" align="center">
          <template #default="scope">
            <el-button-group>
              <el-button type="primary" icon="View" @click="viewDetail(scope.row)" plain>
                详情
              </el-button>
              <el-button 
                v-if="!scope.row.reply"
                type="warning" 
                icon="ChatDotRound" 
                @click="replyClick(scope.row)" 
                plain
              >
                回复
              </el-button>
              <el-button 
                v-if="canUpdateStatus(scope.row.status)"
                type="success" 
                icon="CircleCheck" 
                @click="updateStatusClick(scope.row)" 
                plain
              >
                修改状态
              </el-button>
              <el-button type="danger" icon="Delete" @click="deleteClick(scope.row)" plain>
                删除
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

    <!-- 投诉详情对话框 -->
    <el-dialog title="投诉详情" v-model="detailDialog" width="70%" center>
      <el-descriptions :column="2" border v-if="detailForm">
        <el-descriptions-item label="投诉 ID">{{ detailForm.id }}</el-descriptions-item>
        <el-descriptions-item label="订单编号">{{ detailForm.orderNumber }}</el-descriptions-item>
        <el-descriptions-item label="用户 ID">{{ detailForm.userId }}</el-descriptions-item>
        <el-descriptions-item label="用户姓名">{{ detailForm.userName }}</el-descriptions-item>
        <el-descriptions-item label="投诉状态">
          <el-tag :type="getStatusType(detailForm.status)">
            {{ detailForm.status }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ detailForm.createTime }}</el-descriptions-item>
        <el-descriptions-item label="投诉原因" :span="2">{{ detailForm.reason }}</el-descriptions-item>
        <el-descriptions-item label="证据图片" :span="2">
          <div v-if="detailForm.evidenceUrls && detailForm.evidenceUrls.length > 0" style="display: flex; gap: 10px; flex-wrap: wrap;">
            <el-image 
              v-for="(url, index) in detailForm.evidenceUrls" 
              :key="index"
              :src="url" 
              :preview-src-list="detailForm.evidenceUrls"
              style="width: 100px; height: 100px; cursor: pointer;"
              fit="cover"
            />
          </div>
          <span v-else style="color: #999;">无证据图片</span>
        </el-descriptions-item>
        <el-descriptions-item label="商家回复" :span="2">
          <span v-if="detailForm.reply">{{ detailForm.reply }}</span>
          <span v-else style="color: #999;">暂无回复</span>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialog = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 回复投诉对话框 -->
    <el-dialog title="回复投诉" v-model="replyDialog" width="600px" center>
      <el-form :model="replyForm" ref="replyFormRef" label-width="100px">
        <el-form-item label="订单编号">
          <span>{{ replyForm.orderNumber }}</span>
        </el-form-item>
        <el-form-item label="投诉原因">
          <div style="max-height: 150px; overflow-y: auto; background: #f5f7fa; padding: 10px; border-radius: 4px;">
            {{ replyForm.reason }}
          </div>
        </el-form-item>
        <el-form-item label="回复内容" prop="reply">
          <el-input 
            v-model="replyForm.reply" 
            type="textarea" 
            :rows="5" 
            placeholder="请输入回复内容"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmReply">确认回复</el-button>
      </template>
    </el-dialog>

    <!-- 修改投诉状态对话框 -->
    <el-dialog title="修改投诉状态" v-model="updateStatusDialog" width="400px" center>
      <el-form :model="updateStatusForm" ref="updateStatusFormRef" label-width="100px">
        <el-form-item label="当前状态">
          <el-tag :type="getStatusType(updateStatusForm.oldStatus)">
            {{ updateStatusForm.oldStatus }}
          </el-tag>
        </el-form-item>
        <el-form-item label="新状态" prop="newStatus">
          <el-select v-model="updateStatusForm.newStatus" placeholder="请选择新状态" style="width: 100%;">
            <el-option label="待处理" value="待处理"></el-option>
            <el-option label="处理中" value="处理中"></el-option>
            <el-option label="已回复" value="已回复"></el-option>
            <el-option label="已完成" value="已完成"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="updateStatusDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmUpdateStatus">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { getComplaintList, getComplaintDetail, replyComplaint, updateComplaintStatus, deleteComplaint } from '@/api/complaint'
import { getUserSimpleList } from '@/api/user'
import { getSimpleOrderList } from '@/api/order'
import { useAuthStore } from '@/utils/auth'
import { Search, ChatDotRound, CircleCheck, Delete, View } from '@element-plus/icons-vue'

export default {
  components: {
    Search,
    ChatDotRound,
    CircleCheck,
    Delete,
    View
  },
  data() {
    return {
      list: null,
      listLoading: true,
      total: 0,
      pageNum: 1,
      pageSize: 10,
      detailDialog: false,
      replyDialog: false,
      updateStatusDialog: false,
      userMap: {},
      orderMap: {}, // 订单 ID 到订单编号的映射
      orderList: [], // 订单列表用于下拉选择
      formInline: {
        filterForm: {
          orderId: '',
          status: ''
        }
      },
      detailForm: {
        id: '',
        orderId: '',
        orderNumber: '',
        userId: '',
        userName: '',
        reason: '',
        evidenceUrls: [],
        status: '',
        reply: '',
        createTime: ''
      },
      replyForm: {
        id: '',
        orderId: '',
        orderNumber: '',
        reason: '',
        reply: ''
      },
      updateStatusForm: {
        id: '',
        oldStatus: '',
        newStatus: ''
      },
      headers: {
        'Authorization': ''
      }
    }
  },
  created() {
    this.loadUserList()
    this.loadOrderList()
    this.fetchData()
    const authStore = useAuthStore()
    this.headers.Authorization = authStore.userToken
  },
  methods: {
    // 加载订单列表
    loadOrderList() {
      getSimpleOrderList().then(response => {
        console.log('订单列表响应:', response)
        const orders = response.data || []
        this.orderList = orders
        // 建立订单 ID 到订单编号的映射
        orders.forEach(order => {
          this.orderMap[order.id] = order.orderNumber || order.orderNo
        })
        console.log('订单列表:', this.orderList)
        console.log('订单映射:', this.orderMap)
      }).catch(error => {
        console.error('获取订单列表失败:', error)
      })
    },
    getStatusType(status) {
      const statusMap = {
        '待处理': 'warning',
        '处理中': 'primary',
        '已回复': 'success',
        '已完成': 'success'
      }
      return statusMap[status] || 'info'
    },
    canUpdateStatus(status) {
      // 只有"已完成"状态的投诉不可修改状态
      return status !== '已完成'
    },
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
    fetchData() {
      this.listLoading = true
      getComplaintList({
        orderId: this.formInline.filterForm.orderId,
        status: this.formInline.filterForm.status,
        pageNum: this.pageNum,
        pageSize: this.pageSize
      }).then(response => {
        console.log('投诉列表响应:', response)
        const complaints = response.data?.records || response.data || []
        this.list = complaints.map(item => ({
          ...item,
          userName: this.userMap[item.userId] || `用户${item.userId}`,
          orderNumber: this.orderMap[item.orderId] || `订单${item.orderId}`,
          evidenceUrls: this.parseEvidenceUrls(item.evidenceUrls)
        }))
        this.total = response.data?.total || complaints.length
        console.log('处理后投诉数据:', {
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
    parseEvidenceUrls(evidenceUrls) {
      if (!evidenceUrls) return []
      if (Array.isArray(evidenceUrls)) return evidenceUrls
      try {
        return JSON.parse(evidenceUrls) || []
      } catch (e) {
        return []
      }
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
      this.detailForm = {
        id: row.id,
        orderId: row.orderId,
        orderNumber: row.orderNumber,
        userId: row.userId,
        userName: row.userName,
        reason: row.reason,
        evidenceUrls: row.evidenceUrls,
        status: row.status,
        reply: row.reply,
        createTime: row.createTime
      }
      this.detailDialog = true
    },
    replyClick(row) {
      this.replyForm = {
        id: row.id,
        orderId: row.orderId,
        orderNumber: row.orderNumber,
        reason: row.reason,
        reply: ''
      }
      this.replyDialog = true
    },
    confirmReply() {
      if (!this.replyForm.reply || !this.replyForm.reply.trim()) {
        this.$message.error('请输入回复内容')
        return
      }
      replyComplaint(this.replyForm.id, this.replyForm.reply.trim()).then(response => {
        this.$message.success('回复成功')
        this.replyDialog = false
        this.fetchData()
      }).catch(error => {
        this.$message.error('回复失败：' + (error.message || '未知错误'))
      })
    },
    updateStatusClick(row) {
      this.updateStatusForm = {
        id: row.id,
        oldStatus: row.status,
        newStatus: ''
      }
      this.updateStatusDialog = true
    },
    confirmUpdateStatus() {
      if (!this.updateStatusForm.newStatus) {
        this.$message.error('请选择新状态')
        return
      }
      updateComplaintStatus(this.updateStatusForm.id, this.updateStatusForm.newStatus).then(response => {
        this.$message.success('状态修改成功')
        this.updateStatusDialog = false
        this.fetchData()
      }).catch(error => {
        this.$message.error('状态修改失败：' + (error.message || '未知错误'))
      })
    },
    deleteClick(row) {
      this.$confirm(`确定要删除投诉记录 "${row.id}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteComplaint(row.id)
          .then(response => {
            this.$message.success('删除成功')
            this.fetchData()
          })
          .catch(error => {
            this.$message.error('删除失败：' + (error.message || '未知错误'))
          })
      }).catch(() => {
        this.$message.info('已取消操作')
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.complaint-container {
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
</style>
