<!-- src/layouts/Layout.vue -->
<template>
  <el-container class="layout-container">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-left">
        <div class="logo">
          <el-icon :size="28"><Shop /></el-icon>
          <span>生鲜商城订单管理系统</span>
        </div>
      </div>

      <!-- 导航菜单 -->
      <el-menu 
        mode="horizontal" 
        :default-active="$route.path" 
        router 
        background-color="transparent" 
        text-color="#fff"
        active-text-color="#ffd04b" 
        class="nav-menu"
      >
        <el-menu-item index="/product/display">
          <el-icon><Goods /></el-icon>
          <span>生鲜市场</span>
        </el-menu-item>
        <el-menu-item index="/cart">
          <el-icon><ShoppingCartFull /></el-icon>
          <span>我的购物车</span>
        </el-menu-item>
        <el-menu-item index="/orders">
          <el-icon><List /></el-icon>
          <span>我的订单</span>
        </el-menu-item>
        <el-menu-item index="/userprofile">
          <el-icon><User /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
      </el-menu>
      
      <!-- 右侧用户信息 -->
      <div class="header-right">
        <div class="notification">
          <el-badge :value="5" class="badge">
            <el-icon><Bell /></el-icon>
          </el-badge>
        </div>
        
        <div class="user-info">
          <el-avatar :size="36" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png"></el-avatar>
          <span class="username">用户</span>
          <el-dropdown trigger="click" @command="handleCommand">
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  <span>个人中心</span>
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-header>

    <!-- 主内容区 -->
    <el-main class="main-content">
      <router-view />
    </el-main>

    <!-- 底部 -->
    <el-footer class="footer">
      <div class="footer-content">
        <p>© 2026 生鲜商城订单管理系统 - 毕业设计作品</p>
        <p>技术支持：Vue.js + Element Plus</p>
      </div>
    </el-footer>
  </el-container>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/utils/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  House,
  Goods,
  ShoppingCartFull,
  List,
  User,
  Bell,
  ArrowDown,
  Setting,
  SwitchButton,
  Shop
} from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/userprofile')
      break
    case 'settings':
      router.push('/settings')
      break
    case 'logout':
      handleLogout()
      break
  }
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    // 清除登录状态
    authStore.logout()
    
    ElMessage.success('退出登录成功')
    
    // 跳转到登录页
    router.push('/login')
  }).catch(() => {
    // 取消退出
  })
}
</script>

<style scoped>
.layout-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  display: flex;
  align-items: center;
  padding: 0 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  position: relative;
  z-index: 1000;
}

.header-left {
  display: flex;
  align-items: center;
}

.logo {
  display: flex;
  align-items: center;
  color: white;
  font-size: 20px;
  font-weight: bold;
  margin-right: 40px;
}

.logo i {
  font-size: 28px;
  margin-right: 10px;
}

.nav-menu {
  flex: 1;
  border: none;
  background: transparent;
}

.nav-menu .el-menu-item {
  border: none;
  font-size: 15px;
  padding: 0 20px;
}

.nav-menu .el-menu-item:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.nav-menu .el-menu-item i {
  margin-right: 5px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.notification {
  position: relative;
  cursor: pointer;
}

.notification .badge {
  color: white;
  font-size: 20px;
}

.notification .el-badge__content {
  border: none;
  background-color: #f56c6c;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  color: white;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: rgba(255, 255, 255, 0.1);
}

.username {
  font-size: 14px;
}

.main-content {
  flex: 1;
  padding: 20px;
  background-color: #f5f7fa;
}

.footer {
  background-color: #303133;
  color: #909399;
  padding: 15px 0;
  text-align: center;
  font-size: 14px;
}

.footer-content p {
  margin: 5px 0;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .nav-menu .el-menu-item {
    padding: 0 15px;
    font-size: 14px;
  }
  
  .logo {
    font-size: 18px;
    margin-right: 20px;
  }
}

@media (max-width: 992px) {
  .nav-menu {
    display: none;
  }
  
  .logo span {
    font-size: 16px;
  }
}

@media (max-width: 768px) {
  .header {
    padding: 0 15px;
  }
  
  .logo i {
    font-size: 24px;
  }
  
  .logo span {
    font-size: 14px;
  }
  
  .username {
    display: none;
  }
  
  .main-content {
    padding: 10px;
  }
}
</style>
