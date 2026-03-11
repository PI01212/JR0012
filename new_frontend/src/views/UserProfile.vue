<template>
  <div class="profile-container">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span class="card-title">个人中心</span>
        </div>
      </template>

      <el-tabs v-model="activeTab" class="profile-tabs">
        <!-- 个人信息 -->
        <el-tab-pane label="个人信息" name="profile">
          <div class="profile-content">
            <el-form :model="userForm" label-width="100px" class="user-form">
              <el-form-item label="头像">
                <el-upload
                  class="avatar-uploader"
                  :show-file-list="false"
                  :http-request="handleAvatarUpload"
                  :before-upload="beforeAvatarUpload"
                >
                  <img v-if="userForm.avatar" :src="userForm.avatar" class="avatar" />
                  <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
                </el-upload>
              </el-form-item>
              <el-form-item label="用户名">
                <el-input v-model="userForm.account" disabled />
              </el-form-item>
              <el-form-item label="昵称" required>
                <el-input v-model="userForm.username" placeholder="请输入昵称" />
              </el-form-item>
              <el-form-item label="邮箱" required>
                <el-input v-model="userForm.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item label="性别">
                <el-radio-group v-model="userForm.gender">
                  <el-radio label="male">男</el-radio>
                  <el-radio label="female">女</el-radio>
                  <el-radio label="other">保密</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="updateProfile" :loading="updating">
                  保存修改
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>

        <!-- 修改密码 -->
        <el-tab-pane label="修改密码" name="password">
          <div class="password-content">
            <el-form
              ref="passwordFormRef"
              :model="passwordForm"
              :rules="passwordRules"
              label-width="100px"
              class="password-form"
            >
              <el-form-item label="原密码" prop="oldPassword">
                <el-input
                  v-model="passwordForm.oldPassword"
                  type="password"
                  placeholder="请输入原密码"
                  show-password
                />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input
                  v-model="passwordForm.newPassword"
                  type="password"
                  placeholder="请输入新密码"
                  show-password
                />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input
                  v-model="passwordForm.confirmPassword"
                  type="password"
                  placeholder="请确认新密码"
                  show-password
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="updatePassword" :loading="changingPassword">
                  修改密码
                </el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>

        <!-- 系统消息 -->
        <el-tab-pane name="messages">
          <template #label>
            <span>
              系统消息
              <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="message-badge" />
            </span>
          </template>
          <div class="messages-content">
            <div class="messages-header">
              <span class="messages-title">全部消息</span>
              <el-button type="primary" size="small" @click="handleMarkAllAsRead" :loading="markingAllRead">
                一键已读
              </el-button>
            </div>

            <div v-loading="messagesLoading" class="messages-list">
              <div v-if="messages.length === 0 && !messagesLoading" class="empty-messages">
                <el-empty description="暂无消息" />
              </div>
              <div v-else>
                <div
                  v-for="message in messages"
                  :key="message.id"
                  class="message-item"
                  :class="{ 'is-read': message.isRead, 'is-top': message.isTop === 1 }"
                  @click="handleMessageClick(message)"
                >
                  <div class="message-header">
                    <div class="message-title-row">
                      <el-tag v-if="message.isTop === 1" type="danger" size="small" class="top-tag">置顶</el-tag>
                      <span class="message-title-text">{{ message.title }}</span>
                    </div>
                    <span class="message-time">{{ formatMessageTime(message.createTime) }}</span>
                  </div>
                  <div class="message-content">{{ message.content }}</div>
                  <div class="message-footer">
                    <span class="sender-name">发送人：{{ message.senderName }}</span>
                    <span v-if="message.isRead" class="read-status">已读</span>
                    <span v-else class="unread-status">未读</span>
                  </div>
                </div>

                <!-- 分页 -->
                <div class="pagination-section">
                  <el-pagination
                    v-model:current-page="messagePageNum"
                    v-model:page-size="messagePageSize"
                    :page-sizes="[10, 20, 50, 100]"
                    :total="messageTotal"
                    layout="total, sizes, prev, pager, next, jumper"
                    @size-change="handleMessageSizeChange"
                    @current-change="handleMessageCurrentChange"
                  />
                </div>
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 保质期预警 -->
        <el-tab-pane label="保质期预警" name="expiry">
          <div class="expiry-content">
            <el-button type="primary" @click="loadExpiryWarning" :loading="messagesLoading">
              加载保质期预警列表
            </el-button>
            
            <div v-loading="messagesLoading" class="expiry-list" style="margin-top: 20px;">
              <div v-if="expiryWarningList.length === 0 && !messagesLoading" class="empty-expiry">
                <el-empty description="暂无保质期预警数据" />
              </div>
              <div v-else>
                <el-table :data="expiryWarningList" border>
                  <el-table-column prop="productName" label="商品名称" />
                  <el-table-column prop="specifications" label="规格" />
                  <el-table-column prop="productionDate" label="生产日期">
                    <template #default="{ row }">
                      {{ formatDate(row.productionDate) }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="shelfLife" label="保质期 (天)" />
                  <el-table-column label="剩余天数">
                    <template #default="{ row }">
                      <el-tag :type="getDaysLeftType(row.daysLeft)" size="small">
                        {{ row.daysLeft }} 天
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="状态">
                    <template #default="{ row }">
                      <el-tag :type="row.isExpired ? 'danger' : 'warning'" size="small">
                        {{ row.isExpired ? '已过期' : '临期' }}
                      </el-tag>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import { getUserInfo, changePassword, userUpdateInfo } from '@/api/user1'
import { getExpiryWarning } from '@/api/product'
import { uploadFile } from '@/api/file'
import { getMessageList, markAsRead, markAllAsRead } from '@/api/message'
import { Plus } from '@element-plus/icons-vue'
import { useAuthStore } from '@/utils/auth'

export default {
  name: 'UserProfile',
  components: {
    Plus
  },
  data() {
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.passwordForm.newPassword) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    
    return {
      activeTab: 'profile',
      userForm: {
        id: null,
        username: '',
        account: '',
        phone: '',
        email: '',
        gender: 'other',
        avatar: ''
      },
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      passwordRules: {
        oldPassword: [
          { required: true, message: '请输入原密码', trigger: 'blur' },
          { min: 5, max: 16, message: '密码长度为 5-16 位', trigger: 'blur' },
          { 
            pattern: /^\S{5,16}$/, 
            message: '密码不能包含空格', 
            trigger: 'blur' 
          }
        ],
        newPassword: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 5, max: 16, message: '密码长度为 5-16 位', trigger: 'blur' },
          { 
            pattern: /^\S{5,16}$/, 
            message: '密码不能包含空格', 
            trigger: 'blur' 
          }
        ],
        confirmPassword: [
          { required: true, validator: validateConfirmPassword, trigger: 'blur' }
        ]
      },
      updating: false,
      changingPassword: false,
      messagesLoading: false,
      markingAllRead: false,
      expiryWarningList: [],
      loading: false,
      // 系统消息相关
      messages: [],
      unreadCount: 0,
      messagePageNum: 1,
      messagePageSize: 10,
      messageTotal: 0
    }
  },
  created() {
    this.loadUserInfo()
  },
  watch: {
    // 监听标签页切换，当切换到消息标签页时加载消息
    activeTab: {
      handler(newVal) {
        if (newVal === 'messages') {
          this.loadMessages()
        } else if (newVal === 'expiry') {
          this.loadExpiryWarning()
        }
      }
    },
    // 监听消息列表变化，计算未读数量
    messages: {
      handler() {
        this.calculateUnreadCount()
      },
      deep: true
    }
  },
  methods: {
    // 计算未读消息数量（从当前页消息列表中统计）
    calculateUnreadCount() {
      this.unreadCount = this.messages.filter(msg => !msg.isRead).length
    },
    async loadUserInfo() {
      try {
        this.loading = true
        // 调用 /user/info 接口获取用户信息
        const response = await getUserInfo()
        
        if (response.code === 200 && response.data) {
          const userInfo = response.data
          this.userForm = {
            id: userInfo.id,
            username: userInfo.username || '',
            account: userInfo.account || '',
            phone: userInfo.phone || '',
            email: userInfo.email || '',
            gender: userInfo.gender || 'other',
            avatar: userInfo.avatar || ''
          }
          
          // 同时更新 authStore 中的用户信息
          const authStore = useAuthStore()
          authStore.updateUserInfo(userInfo)
        } else {
          this.$message.error(response.msg || '获取用户信息失败')
        }
      } catch (error) {
        console.error('获取用户信息失败:', error)
        this.$message.error('获取用户信息失败，请重新登录')
      } finally {
        this.loading = false
      }
    },
    async updateProfile() {
      if (!this.userForm.account) {
        this.$message.warning('请输入账号')
        return
      }
      if (!this.userForm.phone) {
        this.$message.warning('请输入手机号')
        return
      }
      if (!this.userForm.email) {
        this.$message.warning('请输入邮箱')
        return
      }
      
      const phoneRegex = /^1[3-9]\d{9}$/
      if (!phoneRegex.test(this.userForm.phone)) {
        this.$message.warning('请输入正确的手机号')
        return
      }
      
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
      if (!emailRegex.test(this.userForm.email)) {
        this.$message.warning('请输入正确的邮箱格式')
        return
      }
      
      this.updating = true
      try {
        const userInfo = {
          id: this.userForm.id,
          account: this.userForm.account,
          phone: this.userForm.phone,
          email: this.userForm.email,
          gender: this.userForm.gender,
          avatar: this.userForm.avatar
        }
        
        const response = await userUpdateInfo(userInfo)
        
        if (response.code === 200) {
          this.$message.success('修改成功')
          
          const authStore = useAuthStore()
          const updatedUserInfo = {
            ...authStore.userInfo,
            account: this.userForm.account,
            phone: this.userForm.phone,
            email: this.userForm.email,
            gender: this.userForm.gender,
            avatar: this.userForm.avatar
          }
          authStore.updateUserInfo(updatedUserInfo)
        } else {
          this.$message.error(response.msg || '修改失败')
        }
      } catch (error) {
        console.error('修改用户信息失败:', error)
        this.$message.error('修改失败，请稍后重试')
      } finally {
        this.updating = false
      }
    },
    async updatePassword() {
      try {
        await this.$refs.passwordFormRef.validate()
        
        this.changingPassword = true
        const authStore = useAuthStore()
        
        // 验证用户信息是否存在
        if (!authStore.userInfo) {
          throw new Error('用户信息未登录')
        }
        
        // 使用 JSON 序列化确保是纯对象，而不是 Vue 的 Proxy 对象
        const passwordData = JSON.parse(JSON.stringify({
          id: authStore.userInfo.id,
          oldPassword: this.passwordForm.oldPassword,
          newPassword: this.passwordForm.newPassword
        }))
        
        console.log('=== 修改密码 - 调试信息 ===')
        console.log('authStore.userInfo:', authStore.userInfo)
        console.log('用户 ID 类型:', typeof passwordData.id)
        console.log('用户 ID 值:', passwordData.id)
        console.log('完整请求数据:', passwordData)
        console.log('是否为纯对象:', passwordData.constructor === Object)
        console.log('========================')
        
        const response = await changePassword(passwordData)
        
        if (response.code === 200) {
          this.$message.success('密码修改成功，请重新登录')
          this.passwordForm = {
            oldPassword: '',
            newPassword: '',
            confirmPassword: ''
          }
          
          setTimeout(() => {
            authStore.logout()
            this.$router.push('/login')
          }, 1500)
        } else {
          this.$message.error(response.msg || '密码修改失败')
        }
      } catch (error) {
        if (error.message) {
          this.$message.error(error.message)
        } else {
          console.error('修改密码失败:', error)
          this.$message.error('修改密码失败，请稍后重试')
        }
      } finally {
        this.changingPassword = false
      }
    },
    beforeAvatarUpload(file) {
      const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
      const isLt2M = file.size / 1024 / 1024 < 2
      
      if (!isImage) {
        this.$message.error('只能上传 JPG/PNG 格式的头像!')
      }
      if (!isLt2M) {
        this.$message.error('头像大小不能超过 2MB!')
      }
      
      return isImage && isLt2M
    },
    async handleAvatarUpload(options) {
      const { file } = options
      try {
        const response = await uploadFile(file)
        
        if (response.code === 200 && response.data) {
          this.userForm.avatar = response.data
          this.$message.success('头像上传成功')
          
          const authStore = useAuthStore()
          if (authStore.userInfo) {
            const updatedUserInfo = {
              ...authStore.userInfo,
              avatar: response.data
            }
            authStore.updateUserInfo(updatedUserInfo)
          }
        } else {
          this.$message.error(response.msg || '头像上传失败')
        }
      } catch (error) {
        console.error('头像上传失败:', error)
        this.$message.error('头像上传失败，请稍后重试')
      }
    },
    async loadMessages() {
      this.messagesLoading = true
      try {
        const params = {
          pageNum: this.messagePageNum,
          pageSize: this.messagePageSize
        }
        
        const response = await getMessageList(params)
        
        if (response.code === 200 && response.data) {
          this.messages = response.data.records || []
          this.messageTotal = response.data.total || 0
          // 加载消息后自动计算未读数量
          this.calculateUnreadCount()
        }
      } catch (error) {
        console.error('加载消息失败:', error)
        this.$message.error('加载消息失败')
      } finally {
        this.messagesLoading = false
      }
    },
    async handleMessageClick(message) {
      if (!message.isRead) {
        await markAsRead(message.id)
        // 标记为已读后重新加载消息列表
        this.loadMessages()
      }
    },
    async handleMarkAllAsRead() {
      this.markingAllRead = true
      try {
        const response = await markAllAsRead()
        if (response.code === 200) {
          this.$message.success('一键已读成功')
          // 一键已读后重新加载消息列表
          this.loadMessages()
        } else {
          this.$message.error(response.msg || '一键已读失败')
        }
      } catch (error) {
        console.error('一键已读失败:', error)
        this.$message.error('一键已读失败')
      } finally {
        this.markingAllRead = false
      }
    },
    handleMessageSizeChange(size) {
      this.messagePageSize = size
      this.messagePageNum = 1
      this.loadMessages()
    },
    handleMessageCurrentChange(page) {
      this.messagePageNum = page
      this.loadMessages()
    },
    formatMessageTime(time) {
      if (!time) return ''
      const date = new Date(time)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    async loadExpiryWarning() {
      this.messagesLoading = true
      try {
        const response = await getExpiryWarning({
          days: 7,
          includeExpired: true
        })
        
        if (response.code === 200 && response.data) {
          this.expiryWarningList = response.data.records || response.data || []
        }
      } catch (error) {
        console.error('加载保质期预警失败:', error)
        this.$message.error('加载保质期预警失败')
      } finally {
        this.messagesLoading = false
      }
    },
    formatDate(date) {
      if (!date) return ''
      const d = new Date(date)
      return d.toLocaleDateString('zh-CN')
    },
    getDaysLeftType(days) {
      if (days <= 0) return 'danger'
      if (days <= 3) return 'danger'
      if (days <= 7) return 'warning'
      return 'success'
    }
  }
}
</script>

<style lang="scss" scoped>
.profile-container {
  padding: 20px;
  min-height: calc(100vh - 140px);
  background: #f5f7fa;
}

.profile-card {
  max-width: 1200px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.profile-tabs {
  padding: 20px 0;
}

.profile-content,
.password-content,
.expiry-content {
  padding: 20px;
}

.expiry-list {
  min-height: 400px;
}

.empty-expiry {
  padding: 100px 0;
  text-align: center;
}

.user-form,
.password-form {
  max-width: 600px;
  margin: 0 auto;
}

.avatar-uploader {
  :deep(.el-upload) {
    border: 1px dashed #d9d9d9;
    border-radius: 6px;
    cursor: pointer;
    position: relative;
    overflow: hidden;
    transition: all 0.3s;
    
    &:hover {
      border-color: #409eff;
    }
  }
  
  .avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
    width: 150px;
    height: 150px;
    text-align: center;
    line-height: 150px;
  }
  
  .avatar {
    width: 150px;
    height: 150px;
    display: block;
    object-fit: cover;
  }
}

.messages-content {
  padding: 20px;
}

.messages-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  
  .messages-title {
    font-size: 16px;
    font-weight: 600;
    color: #303133;
  }
}

.message-badge {
  margin-left: 8px;
}

.messages-list {
  min-height: 400px;
  
  .empty-messages {
    padding: 100px 0;
    text-align: center;
  }
  
  .message-item {
      padding: 16px;
      margin-bottom: 12px;
      border: 1px solid #e4e7ed;
      border-radius: 8px;
      background: #fff;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
        transform: translateY(-2px);
      }
      
      &.is-read {
        opacity: 0.6;
        background: #f5f7fa;
      }
      
      &.is-top {
        border-color: #f56c6c;
        border-width: 2px;
      }
      
      .message-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 8px;
        
        .message-title-row {
          display: flex;
          align-items: center;
          flex: 1;
          
          .top-tag {
            margin-right: 8px;
          }
          
          .message-title-text {
            font-size: 15px;
            font-weight: 600;
            color: #303133;
            flex: 1;
          }
        }
        
        .message-time {
          font-size: 12px;
          color: #909399;
          margin-left: 12px;
          white-space: nowrap;
        }
      }
      
      .message-content {
        font-size: 14px;
        color: #606266;
        line-height: 1.6;
        margin-bottom: 8px;
      }
      
      .message-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;
        font-size: 12px;
        
        .sender-name {
          color: #909399;
        }
        
        .read-status {
          color: #67c23a;
        }
        
        .unread-status {
          color: #409eff;
          font-weight: 500;
        }
      }
    }
  }

.pagination-section {
  margin-top: 20px;
  text-align: center;
}
</style>
