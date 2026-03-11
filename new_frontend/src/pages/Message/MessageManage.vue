<template>
  <div class="message-container">
    <!-- 顶部卡片式搜索框 -->
    <el-card shadow="hover" class="search-card">
      <el-form :inline="true" :model="formInline" class="demo-form-inline">
        <el-form-item label="消息类型" prop="type">
          <el-select v-model="formInline.filterForm.type" placeholder="请选择类型" clearable @clear="findByLike" style="width: 150px;">
            <el-option label="公告" :value="1"></el-option>
            <el-option label="个人消息" :value="2"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="关键词" prop="keyword">
          <el-input placeholder="请输入标题或内容关键词" v-model="formInline.filterForm.keyword" clearable
            @clear="findByLike" style="width: 250px;" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="findByLike" :loading="listLoading">查询</el-button>
          <el-button type="primary" icon="CirclePlus" @click="addMessage">发布消息</el-button>
          <el-button type="success" icon="CircleCheck" @click="markAllReadClick">一键已读</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 主内容区卡片 -->
    <el-card shadow="never" class="table-card">
      <!-- 表格区域 -->
      <el-table :data="list" style="width: 100%" border stripe highlight-current-row v-loading="listLoading">
        <el-table-column prop="id" label="ID" width="80" align="center"></el-table-column>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip>
          <template #default="scope">
            <div style="display: flex; align-items: center; gap: 5px;">
              <el-tag v-if="scope.row.isTop === 1" type="danger" size="small">置顶</el-tag>
              <el-tag v-if="!scope.row.isRead" type="warning" size="small">未读</el-tag>
              <span :style="{ fontWeight: scope.row.isRead ? 'normal' : 'bold' }">{{ scope.row.title }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.type === 1 ? 'success' : 'primary'">
              {{ scope.row.typeName || (scope.row.type === 1 ? '公告' : '个人消息') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="senderName" label="发送者" width="120" align="center"></el-table-column>
        <el-table-column prop="content" label="内容摘要" min-width="250" show-overflow-tooltip>
          <template #default="scope">
            <span>{{ scope.row.content?.substring(0, 50) || '' }}{{ scope.row.content?.length > 50 ? '...' : '' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.isRead ? 'success' : 'info'" size="small">
              {{ scope.row.isRead ? '已读' : '未读' }}
            </el-tag>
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
                v-if="!scope.row.isRead"
                type="success" 
                icon="CircleCheck" 
                @click="markReadClick(scope.row)" 
                plain
              >
                已读
              </el-button>
              <el-button 
                type="warning" 
                :icon="scope.row.isTop === 1 ? 'Bottom' : 'Top'"
                @click="toggleTopClick(scope.row)" 
                plain
              >
                {{ scope.row.isTop === 1 ? '取消置顶' : '置顶' }}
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

    <!-- 消息详情对话框 -->
    <el-dialog title="消息详情" v-model="detailDialog" width="70%" center>
      <el-descriptions :column="1" border v-if="detailForm">
        <el-descriptions-item label="消息 ID">{{ detailForm.id }}</el-descriptions-item>
        <el-descriptions-item label="标题">
          <div style="display: flex; align-items: center; gap: 8px;">
            <el-tag v-if="detailForm.isTop === 1" type="danger">置顶</el-tag>
            <el-tag v-if="!detailForm.isRead" type="warning">未读</el-tag>
            <span style="font-weight: bold; font-size: 16px;">{{ detailForm.title }}</span>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="类型">
          <el-tag :type="detailForm.type === 1 ? 'success' : 'primary'">
            {{ detailForm.typeName || (detailForm.type === 1 ? '公告' : '个人消息') }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发送者">{{ detailForm.senderName }}</el-descriptions-item>
        <el-descriptions-item label="发送时间">{{ detailForm.createTime }}</el-descriptions-item>
        <el-descriptions-item label="阅读状态">
          <el-tag :type="detailForm.isRead ? 'success' : 'info'">
            {{ detailForm.isRead ? '已读' : '未读' }}
          </el-tag>
          <span v-if="detailForm.isRead && detailForm.readTime" style="margin-left: 10px; color: #999;">
            阅读时间：{{ detailForm.readTime }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="消息内容">
          <div style="white-space: pre-wrap; line-height: 1.8; padding: 15px; background: #f5f7fa; border-radius: 4px;">
            {{ detailForm.content }}
          </div>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailDialog = false">关闭</el-button>
        <el-button v-if="!detailForm.isRead" type="primary" @click="markReadClick(detailForm)">标记为已读</el-button>
      </template>
    </el-dialog>

    <!-- 发布/编辑消息对话框 -->
    <el-dialog :title="editDialog ? '编辑消息' : '发布消息'" v-model="messageDialog" width="700px" center>
      <el-form :model="messageForm" :rules="messageRules" ref="messageFormRef" label-width="100px">
        <el-form-item label="消息类型" prop="type">
          <el-radio-group v-model="messageForm.type">
            <el-radio :label="1">公告</el-radio>
            <el-radio :label="2">个人消息</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="目标用户" prop="targetUserId" v-if="messageForm.type === 2">
          <el-select 
            v-model="messageForm.targetUserId" 
            placeholder="请选择目标用户" 
            filterable 
            style="width: 100%;"
          >
            <el-option 
              v-for="user in userList" 
              :key="user.id" 
              :label="user.username || user.name" 
              :value="user.id"
            >
              <span style="float: left">{{ user.username || user.name }}</span>
              <span style="float: right; color: #8492a6; font-size: 13px; margin-left: 10px;">
                {{ user.account || user.phone || '' }}
              </span>
            </el-option>
          </el-select>
          <div style="color: #999; font-size: 12px; margin-top: 5px;">
            发送个人消息时必填，公告无需填写
          </div>
        </el-form-item>
        <el-form-item label="消息标题" prop="title">
          <el-input v-model="messageForm.title" placeholder="请输入消息标题" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="消息内容" prop="content">
          <el-input 
            v-model="messageForm.content" 
            type="textarea" 
            :rows="8" 
            placeholder="请输入消息内容"
            maxlength="2000"
            show-word-limit
          ></el-input>
        </el-form-item>
        <el-form-item label="是否置顶">
          <el-switch v-model="messageForm.isTop" :active-value="1" :inactive-value="0" />
          <span style="margin-left: 10px; color: #999;">置顶消息将显示在列表顶部</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="messageDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmSaveMessage">确认发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { getMessageList, saveMessage, deleteMessage, toggleTop, markAsRead, markAllAsRead } from '@/api/message'
import { getUserSimpleList } from '@/api/user'
import { useAuthStore } from '@/utils/auth'
import { Search, CirclePlus, CircleCheck, Delete, View, Top, Bottom } from '@element-plus/icons-vue'

export default {
  components: {
    Search,
    CirclePlus,
    CircleCheck,
    Delete,
    View,
    Top,
    Bottom
  },
  data() {
    return {
      list: null,
      listLoading: true,
      total: 0,
      pageNum: 1,
      pageSize: 10,
      detailDialog: false,
      messageDialog: false,
      editDialog: false,
      userList: [], // 用户列表用于下拉选择
      formInline: {
        filterForm: {
          type: null,
          keyword: ''
        }
      },
      detailForm: {
        id: '',
        title: '',
        content: '',
        type: 0,
        typeName: '',
        senderId: '',
        senderName: '',
        isTop: 0,
        isRead: false,
        readTime: null,
        createTime: ''
      },
      messageForm: {
        id: null,
        title: '',
        content: '',
        type: 1,
        targetUserId: null,
        isTop: 0
      },
      messageRules: {
        type: [
          { required: true, message: '请选择消息类型', trigger: 'change' }
        ],
        title: [
          { required: true, message: '请输入消息标题', trigger: 'blur' },
          { min: 1, max: 100, message: '标题长度在 1 到 100 个字符', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '请输入消息内容', trigger: 'blur' },
          { min: 1, max: 2000, message: '内容长度在 1 到 2000 个字符', trigger: 'blur' }
        ],
        targetUserId: [
          { required: true, message: '请输入目标用户 ID', trigger: 'blur', validator: (rule, value, callback) => {
            if (this.messageForm.type === 2 && !value) {
              callback(new Error('个人消息必须指定目标用户'))
            } else {
              callback()
            }
          }}
        ]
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
    // 加载用户列表
    loadUserList() {
      getUserSimpleList().then(response => {
        console.log('用户列表响应:', response)
        const users = response.data || []
        this.userList = users
        console.log('用户列表:', this.userList)
      }).catch(error => {
        console.error('获取用户列表失败:', error)
      })
    },
    fetchData() {
      this.listLoading = true
      getMessageList({
        type: this.formInline.filterForm.type,
        keyword: this.formInline.filterForm.keyword,
        pageNum: this.pageNum,
        pageSize: this.pageSize
      }).then(response => {
        console.log('消息列表响应:', response)
        this.list = response.data?.records || response.data || []
        this.total = response.data?.total || 0
        console.log('处理后消息数据:', {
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
    addMessage() {
      this.editDialog = false
      this.messageForm = {
        id: null,
        title: '',
        content: '',
        type: 1,
        targetUserId: null,
        isTop: 0
      }
      this.messageDialog = true
    },
    viewDetail(row) {
      this.detailForm = { ...row }
      this.detailDialog = true
    },
    markReadClick(row) {
      markAsRead(row.id).then(response => {
        this.$message.success('标记成功')
        if (this.detailDialog) {
          this.detailForm.isRead = true
          this.detailForm.readTime = new Date().toLocaleString()
        }
        this.fetchData()
      }).catch(error => {
        this.$message.error('操作失败：' + (error.message || '未知错误'))
      })
    },
    markAllReadClick() {
      this.$confirm('确定要将所有消息标记为已读吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        markAllAsRead().then(response => {
          this.$message.success('操作成功')
          this.fetchData()
        }).catch(error => {
          this.$message.error('操作失败：' + (error.message || '未知错误'))
        })
      }).catch(() => {
        this.$message.info('已取消操作')
      })
    },
    toggleTopClick(row) {
      const newIsTop = row.isTop === 1 ? 0 : 1
      const action = newIsTop === 1 ? '置顶' : '取消置顶'
      this.$confirm(`确定要${action}该消息吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        toggleTop(row.id, newIsTop).then(response => {
          this.$message.success(`${action}成功`)
          this.fetchData()
        }).catch(error => {
          this.$message.error(`${action}失败：` + (error.message || '未知错误'))
        })
      }).catch(() => {
        this.$message.info('已取消操作')
      })
    },
    deleteClick(row) {
      this.$confirm(`确定要删除消息 "${row.title}" 吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteMessage(row.id)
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
    },
    confirmSaveMessage() {
      this.$refs.messageFormRef.validate((valid) => {
        if (valid) {
          saveMessage(this.messageForm).then(response => {
            this.$message.success(this.editDialog ? '更新成功' : '发布成功')
            this.messageDialog = false
            this.fetchData()
          }).catch(error => {
            this.$message.error('操作失败：' + (error.message || '未知错误'))
          })
        } else {
          this.$message.error('请填写完整信息')
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.message-container {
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
