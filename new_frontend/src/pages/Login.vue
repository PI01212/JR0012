<script setup>
import { ref, reactive } from 'vue'
import { User, Lock, Message, Picture } from '@element-plus/icons-vue' // 引入 Picture 作为备用图标
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { userLogin, userRegister } from '@/api/user'
import { useAuthStore } from '@/utils/auth'

const isRegister = ref(false)
const router = useRouter()
const authStore = useAuthStore()
const loginFormRef = ref(null)

// 统一表单
const form = reactive({
  id: '',
  username: '',
  account: '', // 默认清空，让用户输入，或者保留 'admin' 用于测试
  password: '', // 默认清空
  confirmPassword: ''
})

// 表单验证规则 (保持原有逻辑，仅微调提示语以适配场景)
const rules = {
  username: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { pattern: /^\S{2,16}$/, message: '昵称长度为2-16位，不能包含空格', trigger: 'blur' }
  ],
  account: [
    { required: true, message: '请输入账号/手机号', trigger: 'blur' },
    { pattern: /^[\u4e00-\u9fa5a-zA-Z0-9]{2,16}$/, message: '账号长度为2-16位，可包含中文、字母、数字', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { pattern: /^\S{5,16}$/, message: '密码长度为5-16位，不能包含空格', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 处理注册
const handleRegister = async () => {
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const res = await userRegister(form.username, form.account, form.password)
        if (res.code === 200) {
          ElMessage.success('注册成功，欢迎加入生鲜商城大家庭！')
          isRegister.value = false
        }
      } catch (error) {
        console.error(error)
      }
    }
  })
}

// 处理登录
const handleLogin = async () => {
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const res = await userLogin(form.account, form.password)
        if (res.code === 200) {
          ElMessage.success('登录成功，欢迎回来！')
          
          const token = res.data.token
          const userInfo = res.data.userInfo 

          // 存储到 Pinia
          authStore.login(token, userInfo)

          // 👇 根据角色跳转不同首页
          if (userInfo.role === 'user') {
            await router.push('/product/display') // 领养者/用户主页面
          } else if (userInfo.role === 'admin') {
            await router.push('/homepage/default') // 管理员后台
          } else {
            ElMessage.warning('未知用户角色，请联系管理员')
            await router.push('/login')
          }
        }
      } catch (error) {
        console.error(error)
      }
    }
  })
}

// 处理找回密码
const handleForgotPassword = () => {
  ElMessage.info('请联系客服或通过注册邮箱重置密码')
}

// 处理第三方登录
const handleThirdPartyLogin = (type) => {
  ElMessage.info(`即将使用 ${type.toUpperCase()} 快捷登录`)
}
</script>

<template>
  <div class="fresh-login-container">
    <!-- 动态背景层 -->
    <div class="animated-bg">
      <div class="bg-gradient"></div>
      <!-- 漂浮的生鲜装饰 -->
      <div class="floating-icon icon-1">🥬</div>
      <div class="floating-icon icon-2">🍊</div>
      <div class="floating-icon icon-3">🥕</div>
      <div class="floating-icon icon-4">🍅</div>
      <div class="floating-icon icon-5">🥦</div>
      <div class="floating-icon icon-6">🍋</div>
    </div>

    <el-card class="login-card" shadow="never">
      <div class="header-section">
        <div class="logo-area">
          <span class="logo-emoji">🥬</span>
        </div>
        <h1 class="system-title">生鲜商城订单管理系统</h1>
        <h2 class="login-title">{{ isRegister ? '创建账户' : '欢迎回来' }}</h2>
        <p class="sub-title">{{ isRegister ? '开启高效管理之旅' : '登录管理您的订单与商品' }}</p>
      </div>

      <el-form 
        ref="loginFormRef" 
        :model="form" 
        :rules="rules" 
        class="login-form" 
        label-width="0"
        size="large"
      >
        <el-form-item prop="account">
          <el-input 
            v-model="form.account" 
            placeholder="账号 / 手机号" 
            :prefix-icon="User" 
            clearable 
            class="custom-input"
          />
        </el-form-item>

        <el-form-item prop="username" v-if="isRegister">
          <el-input
            v-model="form.username"
            placeholder="设置昵称"
            :prefix-icon="User"
            clearable
            class="custom-input"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            show-password
            clearable
            class="custom-input"
          />
        </el-form-item>

        <el-form-item v-if="isRegister" prop="confirmPassword">
          <el-input 
            v-model="form.confirmPassword" 
            type="password" 
            placeholder="确认密码" 
            :prefix-icon="Lock"
            show-password 
            clearable 
            class="custom-input"
          />
        </el-form-item>

        <el-form-item class="button-container">
          <el-button 
            type="primary" 
            @click="isRegister ? handleRegister() : handleLogin()" 
            class="submit-button"
            :loading="false"
          >
            {{ isRegister ? '立即注册' : '登 录' }}
          </el-button>
        </el-form-item>

        <div class="operation-links">
          <el-link type="primary" :underline="false" @click="isRegister = !isRegister">
            {{ isRegister ? '已有账号？去登录' : '没有账号？去注册' }}
          </el-link>
          <el-link v-if="!isRegister" type="info" :underline="false" @click="handleForgotPassword" style="font-size: 14px;">
            忘记密码？
          </el-link>
        </div>

        <template v-if="!isRegister">
          <div class="divider">
            <span class="divider-text">其他登录方式</span>
          </div>

          <div class="third-party-login">
            <el-tooltip content="邮箱登录" placement="top">
              <el-button @click="handleThirdPartyLogin('email')" class="third-party-button" circle>
                <el-icon><Message /></el-icon>
              </el-button>
            </el-tooltip>
            
            <el-tooltip content="微信登录" placement="top">
              <el-button @click="handleThirdPartyLogin('wechat')" class="third-party-button wechat-btn" circle>
                <!-- 这里使用文字模拟图标，实际项目中请替换为 img 标签引入 svg -->
                <span style="font-weight: bold; font-size: 18px;">微</span>
              </el-button>
            </el-tooltip>

            <el-tooltip content="手机快捷登录" placement="top">
              <el-button @click="handleThirdPartyLogin('phone')" class="third-party-button phone-btn" circle>
                 <span style="font-weight: bold; font-size: 18px;">手</span>
              </el-button>
            </el-tooltip>
          </div>
        </template>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
/* 容器布局 */
.fresh-login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  position: relative;
  overflow: hidden;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
}

/* 背景样式 - 生鲜主题绿色渐变 */
.animated-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 0;
  background: linear-gradient(135deg, #2b9c7a 0%, #1e6b5e 100%);
  overflow: hidden;
}

.bg-gradient {
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at 50% 50%, rgba(255, 255, 255, 0.15) 0%, transparent 60%);
}

/* 漂浮元素动画 (生鲜图标) */
.floating-icon {
  position: absolute;
  color: rgba(255, 255, 255, 0.2);
  font-size: 2.5rem;
  animation: floatUp 15s infinite linear;
  user-select: none;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.1));
}

.icon-1 { left: 10%; bottom: -50px; animation-duration: 12s; animation-delay: 0s; font-size: 3rem; }
.icon-2 { left: 30%; bottom: -50px; animation-duration: 18s; animation-delay: 2s; font-size: 3.5rem; }
.icon-3 { left: 70%; bottom: -50px; animation-duration: 14s; animation-delay: 4s; font-size: 2.8rem; }
.icon-4 { left: 85%; bottom: -50px; animation-duration: 20s; animation-delay: 1s; font-size: 3.2rem; }
.icon-5 { left: 50%; bottom: -50px; animation-duration: 16s; animation-delay: 6s; font-size: 2.5rem; }
.icon-6 { left: 20%; bottom: -50px; animation-duration: 22s; animation-delay: 3s; font-size: 3rem; }

@keyframes floatUp {
  0% {
    transform: translateY(0) rotate(0deg);
    opacity: 0;
  }
  10% {
    opacity: 0.6;
  }
  90% {
    opacity: 0.6;
  }
  100% {
    transform: translateY(-120vh) rotate(360deg);
    opacity: 0;
  }
}

/* 卡片样式 */
.login-card {
  width: 440px;
  padding: 45px 40px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  box-shadow: 0 20px 60px rgba(0, 100, 80, 0.2);
  z-index: 1;
  position: relative;
  animation: cardAppear 0.6s ease-out;
  border: 1px solid rgba(72, 180, 140, 0.1);
}

@keyframes cardAppear {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 头部区域 */
.header-section {
  text-align: center;
  margin-bottom: 35px;
}

.logo-area {
  margin-bottom: 15px;
  display: inline-block;
  background: linear-gradient(135deg, rgba(43, 156, 122, 0.1), rgba(30, 107, 94, 0.15));
  padding: 16px;
  border-radius: 50%;
  font-size: 48px;
  line-height: 1;
}

.system-title {
  font-size: 26px;
  background: linear-gradient(135deg, #0f3b3a, #1e6b5e, #2b9c7a);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  font-weight: 800;
  margin: 0 0 8px 0;
  letter-spacing: 0.5px;
}

.login-title {
  font-size: 20px;
  color: #2b9c7a;
  font-weight: 600;
  margin: 0;
}

.sub-title {
  font-size: 14px;
  color: #5a7f72;
  margin-top: 8px;
  font-weight: 400;
}

/* 表单样式 */
.login-form {
  margin-top: 10px;
}

.custom-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  height: 50px;
  box-shadow: 0 4px 12px rgba(0, 100, 80, 0.06);
  border: 1px solid rgba(72, 180, 140, 0.15);
  transition: all 0.3s;
  background-color: rgba(246, 250, 249, 0.5);
}

.custom-input :deep(.el-input__wrapper:hover),
.custom-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 4px 16px rgba(43, 156, 122, 0.2);
  border-color: #2b9c7a;
  background-color: #fff;
}

.custom-input :deep(.el-input__inner) {
  font-size: 15px;
  color: #2d3436;
}

/* 按钮样式 */
.button-container {
  margin-top: 35px;
  margin-bottom: 10px;
}

.submit-button {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(135deg, #2b9c7a 0%, #1e6b5e 100%);
  border: none;
  box-shadow: 0 8px 20px rgba(43, 156, 122, 0.3);
  transition: all 0.3s ease;
  letter-spacing: 1px;
}

.submit-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 25px rgba(43, 156, 122, 0.4);
  background: linear-gradient(135deg, #34b88e 0%, #2b9c7a 100%);
}

.submit-button:active {
  transform: translateY(0);
}

/* 链接操作区 */
.operation-links {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 15px 0 25px 0;
  padding: 0 5px;
}

.operation-links .el-link {
  font-size: 14px;
  font-weight: 500;
}

/* 分割线 */
.divider {
  position: relative;
  text-align: center;
  margin: 25px 0;
}

.divider::before,
.divider::after {
  content: '';
  position: absolute;
  top: 50%;
  width: 30%;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(72, 180, 140, 0.3), transparent);
}

.divider::before { left: 0; }
.divider::after { right: 0; }

.divider-text {
  background-color: rgba(255, 255, 255, 0.95);
  padding: 0 15px;
  color: #5a7f72;
  font-size: 13px;
  position: relative;
  z-index: 1;
}

/* 第三方登录 */
.third-party-login {
  display: flex;
  justify-content: center;
  gap: 25px;
  margin-top: 10px;
}

.third-party-button {
  width: 48px;
  height: 48px;
  border: 1px solid rgba(72, 180, 140, 0.15);
  background-color: rgba(246, 250, 249, 0.5);
  color: #5a7f72;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.third-party-button:hover {
  transform: translateY(-3px);
  background-color: rgba(43, 156, 122, 0.08);
  border-color: #2b9c7a;
  color: #2b9c7a;
  box-shadow: 0 5px 15px rgba(43, 156, 122, 0.2);
}

.wechat-btn:hover {
  background-color: rgba(7, 193, 96, 0.08);
  border-color: #07c160;
  color: #07c160;
  box-shadow: 0 5px 15px rgba(7, 193, 96, 0.2);
}

.phone-btn:hover {
  background-color: rgba(33, 150, 243, 0.08);
  border-color: #2196f3;
  color: #2196f3;
  box-shadow: 0 5px 15px rgba(33, 150, 243, 0.2);
}

/* 响应式调整 */
@media (max-width: 480px) {
  .login-card {
    width: 90%;
    padding: 30px 20px;
  }
  .system-title {
    font-size: 22px;
  }
  .floating-icon {
    font-size: 1.8rem;
  }
}
</style>