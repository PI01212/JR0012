<script setup>
import { ref, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useAuthStore } from '@/utils/auth'
import { Edit, Check, Close, User, UserFilled, Message, Camera, Location } from '@element-plus/icons-vue'
import { getUserInfo, userUpdateInfo } from '@/api/user1'
import { uploadFile } from '@/api/file'

const authStore = useAuthStore()
const isEditing = ref(false)
const loading = ref(false)

// 初始化用户表单数据
const userForm = ref({
  id: '',
  username: '',
  account: '',
  email: '',
  address: '',
  avatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
})

// 从 API 加载用户信息
const loadUserInfo = async () => {
  try {
    loading.value = true
    const response = await getUserInfo()
    
    if (response.code === 200 && response.data) {
      const userInfo = response.data
      userForm.value = {
        id: userInfo.id,
        username: userInfo.username || '未设置',
        account: userInfo.account || '未设置',
        email: userInfo.email || '',
        address: userInfo.address || '',
        avatar: userInfo.avatar || userForm.value.avatar
      }
      
      // 同时更新 authStore 中的用户信息
      authStore.updateUserInfo(userInfo)
    } else {
      ElMessage.error(response.msg || '获取用户信息失败')
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    ElMessage.error('获取用户信息失败，请重新登录')
  } finally {
    loading.value = false
  }
}

// 组件挂载时加载用户信息
onMounted(() => {
  loadUserInfo()
})

const rules = {
  email: [
    { pattern: /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/, message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const formRef = ref(null)

const handleEdit = () => {
  isEditing.value = true
}

const handleCancel = () => {
  isEditing.value = false
  loadUserInfo() // 取消时重新加载原始数据
  formRef.value?.clearValidate()
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    
    ElMessageBox.confirm('确定要更新个人信息吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }).then(async () => {
      const updatedUserInfo = {
        ...userForm.value
      }
      
      const response = await userUpdateInfo(updatedUserInfo)
      
      if (response.code === 200) {
        // 更新 authStore 中的用户信息
        authStore.updateUserInfo(updatedUserInfo)
        ElMessage.success('更新成功')
        isEditing.value = false
      } else {
        ElMessage.error(response.msg || '更新失败')
      }
    }).catch(() => {
      ElMessage.info('已取消更新')
    })
  } catch (error) {
    if (error.message) {
      ElMessage.error(error.message)
    } else {
      ElMessage.error('验证失败，请检查输入')
    }
  }
}
</script>

<template>
  <div class="profile-container">
    <div class="profile-card">
      <div class="profile-header">
        <div class="header-content">
          <h1 class="profile-title">个人资料</h1>
          <p class="profile-subtitle">管理您的个人信息和账户设置</p>
        </div>
        <div class="header-actions">
          <el-button v-if="!isEditing" type="primary" @click="handleEdit" :icon="Edit" size="large" class="edit-btn"
            round>
            编辑资料
          </el-button>
          <div v-else class="action-buttons">
            <el-button type="success" @click="handleSubmit" :icon="Check" size="large" round>
              保存
            </el-button>
            <el-button type="info" @click="handleCancel" :icon="Close" size="large" round>
              取消
            </el-button>
          </div>
        </div>
      </div>

      <div class="profile-body">
        <div class="avatar-section">
            <div class="avatar-container">
              <el-avatar :size="160" :src="userForm.avatar" class="user-avatar" />
              <div v-if="isEditing" class="avatar-uploader">
                <el-upload
                  class="avatar-upload"
                  :show-file-list="false"
                  :http-request="handleAvatarSuccess"
                  :before-upload="beforeAvatarUpload"
                >
                  <el-button type="primary" :icon="Camera" circle />
                  <span class="upload-text">更换头像</span>
                </el-upload>
              </div>
            </div>
            <h2 class="user-name">{{ userForm.username }}</h2>
            <p class="user-account">{{ userForm.account }}</p>
          </div>

        <el-form ref="formRef" :model="userForm" :rules="rules" label-width="100px" label-position="top"
          class="profile-form" :disabled="!isEditing">
          <div class="form-section">
            <h3 class="section-title">基本信息</h3>

            <el-form-item label="ID">
              <el-input v-model="userForm.id" :prefix-icon="User" size="large" disabled />
            </el-form-item>
            <el-form-item label="用户名">
              <el-input v-model="userForm.username" :prefix-icon="User" size="large" />
            </el-form-item>

            <el-form-item label="账号">
              <el-input v-model="userForm.account" :prefix-icon="UserFilled" size="large" disabled />
            </el-form-item>
          </div>

          <div class="form-section">
            <h3 class="section-title">联系信息</h3>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="userForm.email" placeholder="请输入邮箱" :prefix-icon="Message" size="large" />
            </el-form-item>

            <el-form-item label="地址" prop="address">
              <el-input v-model="userForm.address" placeholder="请输入地址" :prefix-icon="Location" size="large" />
            </el-form-item>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>
<style scoped>
.profile-container {
  min-height: 100vh;
  padding: 24px;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  display: flex;
  justify-content: center;
  align-items: flex-start;
}

.profile-card {
  width: 100%;
  max-width: 900px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.profile-header {
  padding: 24px 32px;
  background: linear-gradient(135deg, #6b73ff 0%, #000dff 100%);
  color: white;
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
}

.header-content {
  flex: 1;
  min-width: 200px;
}

.profile-title {
  margin: 0;
  font-size: 28px;
  font-weight: 600;
}

.profile-subtitle {
  margin: 8px 0 0;
  opacity: 0.9;
  font-size: 14px;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.profile-body {
  padding: 32px;
  display: grid;
  grid-template-columns: 240px 1fr;
  gap: 32px;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.avatar-container {
  position: relative;
  margin-bottom: 8px;
}

.user-avatar {
  border: 4px solid white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.avatar-uploader {
  margin-top: 16px;
  text-align: center;
}

.avatar-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.upload-text {
  font-size: 14px;
  color: var(--el-color-primary);
}

.user-name {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  text-align: center;
}

.profile-form {
  flex: 1;
}

.form-section {
  margin-bottom: 32px;
}

.section-title {
  margin: 0 0 16px;
  font-size: 18px;
  font-weight: 500;
  color: var(--el-text-color-primary);
  padding-bottom: 8px;
  border-bottom: 1px solid var(--el-border-color-light);
}

.edit-btn, .action-buttons {
  transition: all 0.3s ease;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .profile-body {
    grid-template-columns: 1fr;
    padding: 24px;
  }
  
  .profile-header {
    padding: 20px;
  }
  
  .avatar-section {
    margin-bottom: 24px;
  }
  
  .header-actions {
    width: 100%;
    justify-content: flex-end;
  }
}

@media (max-width: 480px) {
  .profile-container {
    padding: 16px;
  }
  
  .profile-card {
    border-radius: 12px;
  }
  
  .profile-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .header-actions {
    width: 100%;
    justify-content: space-between;
  }
  
  .action-buttons {
    width: 100%;
  }
  
  .action-buttons .el-button {
    flex: 1;
  }
}

/* 表单元素样式优化 */
:deep(.el-form-item__label) {
  font-weight: 500;
  color: var(--el-text-color-regular);
  padding-bottom: 4px;
}

:deep(.el-input__wrapper) {
  border-radius: 8px;
  transition: all 0.3s ease;
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--el-color-primary) inset;
}
</style>