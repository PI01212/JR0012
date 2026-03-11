<script setup>
import { ref, computed } from 'vue'
import { HomeFilled, Goods, Box, SoldOut, DataAnalysis, User as UserIcon, Setting, SwitchButton, Key, InfoFilled, ArrowDown, TrendCharts } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/utils/auth'

const authStore = useAuthStore()
//头像和昵称数据绑定
const router = useRouter()
const avatarUrl = computed(() => authStore.userInfo.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png')
const username = computed(() => authStore.userInfo.username || '用户昵称')
// 添加面包屑导航数据
const breadcrumb = ref(['系统概览'])

// 菜单配置修改，添加路由路径
const menuItems = [
  {
    index: '1',
    icon: HomeFilled,
    title: '系统概览',
    path: '/homepage/default'
  },
  {
    index: '2',
    icon: Goods,
    title: '商品管理',
    children: [
      { index: '2-1', title: '商品列表', path: '/product/manage' },
    ]
  },{
    index: '3',
    icon: Box,
    title: '订单管理',
    children: [
      { index: '3-1', title: '订单列表', path: '/order/manage' },
    ]
  },{
    index: '4',
    icon: SoldOut,
    title: '客诉管理',
    children: [
      { index: '4-1', title: '客诉列表', path: '/complaint/manage' },
    ]
  },{
    index: '5',
    icon: DataAnalysis,
    title: '评价管理',
    children: [
      { index: '5-1', title: '评价列表', path: '/review/manage' },
    ]
  },{
    index: '6',
    icon: InfoFilled,
    title: '消息管理',
    children: [
      { index: '6-1', title: '消息列表', path: '/message/manage' },
    ]
  },
  {
    index: '7',
    icon: UserIcon,
    title: '用户管理',
    children: [
      { index: '7-1', title: '用户列表', path: '/user/manage' },
    ]
  },
  {
    index: '8',
    icon: TrendCharts,
    title: '数据统计',
    children: [
      { index: '8-1', title: '运营仪表盘', path: '/statistics/dashboard' },
    ]
  },
  {
    index: '9',
    icon: Setting,
    title: '系统管理',
    children: [
      { index: '9-1', title: '修改个人信息', path: '/settings/profile' },
      { index: '9-2', title: '修改密码', path: '/settings/password' },
    ]
  }
]


const handleOpen = (key, keyPath) => {
  console.log('打开', key, keyPath)
}

const handleClose = (key, keyPath) => {
  console.log('关闭', key, keyPath)
}

import { ElMessageBox, ElMessage } from 'element-plus'

//处理退出函数
const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    // 清除 Pinia 认证存储
    authStore.logout()
    router.push('/login')
  }).catch(() => {
    ElMessage.info('取消退出登录')
  })
}

// 处理菜单点击修改为路由跳转
const handleMenuSelect = (index) => {
  // 处理退出登录
  if (index === '6-4') {
    handleLogout()
    return
  }

  // 更新面包屑和路由跳转
  const paths = index.split('-')
  const mainMenu = menuItems.find(item => item.index === paths[0])

  if (paths.length === 1) {
    breadcrumb.value = [mainMenu.title]
    if (mainMenu.path) {
      router.push(mainMenu.path)
    }
  } else {
    const subMenu = mainMenu.children.find(item => item.index === index)
    breadcrumb.value = [mainMenu.title, subMenu.title]
    if (subMenu.path) {
      router.push(subMenu.path)
    }
  }
}

// 处理头像下拉菜单点击
const handleDropdownClick = (path) => {
  if (path === '/settings/profile') {
    breadcrumb.value = ['系统管理', '修改个人信息']
  } else if (path === '/settings/password') {
    breadcrumb.value = ['系统管理', '修改密码']
  }
  router.push(path)
}
</script>

<template>
  <div class="homepage-container">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-left">
        <el-link class="logo" type="primary" :underline="false">
          <span class="logo-icon">🥬</span>
          生鲜商城订单管理系统
          <span class="logo-icon">🍊</span>
        </el-link>
      </div>

      <div class="header-right">
        <el-dropdown trigger="click" placement="bottom-end">
          <div class="user-info">
            <span class="nickname">{{ username }}</span>
            <el-avatar :size="36" :src="avatarUrl" class="avatar" />
            <el-icon class="arrow-icon">
              <ArrowDown />
            </el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu class="user-dropdown">
              <el-dropdown-item @click="handleDropdownClick('/settings/profile')">
                <el-icon>
                  <UserIcon />
                </el-icon>
                修改个人信息
              </el-dropdown-item>
              <el-dropdown-item @click="handleDropdownClick('/settings/password')">
                <el-icon>
                  <Key />
                </el-icon>
                修改密码
              </el-dropdown-item>
              <el-dropdown-item divided @click="handleLogout">
                <el-icon>
                  <SwitchButton />
                </el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <!-- 主体内容区 -->
    <el-container class="main-container">
      <!-- 左侧菜单 -->
      <el-aside width="220px" class="aside">
        <el-menu default-active="1" class="el-menu-vertical-demo" :collapse="false" 
          background-color="rgba(255, 255, 255, 0.95)"
          text-color="#2c4b42" 
          active-text-color="#2b9c7a" 
          @select="handleMenuSelect" 
          @open="handleOpen"
          @close="handleClose" 
          unique-opened>
          <template v-for="item in menuItems" :key="item.index">
            <!-- 没有子菜单的菜单项 -->
            <el-menu-item v-if="!item.children" :index="item.index">
              <el-icon>
                <component :is="item.icon" />
              </el-icon>
              <span>{{ item.title }}</span>
            </el-menu-item>

            <!-- 有子菜单的菜单项 -->
            <el-sub-menu v-else :index="item.index">
              <template #title>
                <el-icon>
                  <component :is="item.icon" />
                </el-icon>
                <span>{{ item.title }}</span>
              </template>

              <!-- 分组显示子菜单 -->
              <template v-for="(group, groupIndex) in item.children" :key="groupIndex">
                <el-menu-item-group v-if="group.groupTitle" :title="group.groupTitle">
                  <el-menu-item :index="group.index">
                    {{ group.title }}
                  </el-menu-item>
                </el-menu-item-group>

                <el-menu-item v-else :index="group.index">
                  {{ group.title }}
                </el-menu-item>
              </template>
            </el-sub-menu>
          </template>
        </el-menu>
      </el-aside>

      <!-- 右侧主体内容 -->
      <el-main class="main">
        <!-- 面包屑导航 -->
        <el-breadcrumb separator="/" class="breadcrumb">
          <el-breadcrumb-item v-for="item in breadcrumb" :key="item">{{ item }}</el-breadcrumb-item>
        </el-breadcrumb>
        <router-view></router-view>
      </el-main>

    </el-container>

  </div>
</template>

<style scoped>
/* 主体页面布局 */
.homepage-container {
  height: 100vh;
  background: linear-gradient(145deg, #f6faf9 0%, #edf3f2 100%);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 顶部导航栏 */
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  height: 60px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  box-shadow: 0 2px 12px rgba(0, 100, 80, 0.08);
  position: relative;
  z-index: 10;
  flex-shrink: 0;
  border-bottom: 1px solid rgba(72, 180, 140, 0.1);
}

.logo {
  font-size: 24px;
  font-weight: bold;
  background: linear-gradient(135deg, #0f3b3a, #1e6b5e, #2b9c7a);
  -webkit-background-clip: text;
  color: transparent;
  letter-spacing: 1px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.logo-icon {
  font-size: 28px;
  filter: drop-shadow(0 2px 4px rgba(0, 100, 80, 0.2));
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 6px 16px;
  border-radius: 12px;
  transition: all 0.3s ease;
  background: rgba(43, 156, 122, 0.05);
  border: 1px solid rgba(72, 180, 140, 0.1);
}

.user-info:hover {
  background: rgba(43, 156, 122, 0.12);
  border-color: rgba(72, 180, 140, 0.2);
  box-shadow: 0 4px 12px rgba(0, 100, 80, 0.08);
}

.nickname {
  margin: 0 14px;
  font-size: 15px;
  color: #2c4b42;
  font-weight: 500;
}

.arrow-icon {
  color: #2b9c7a;
  transition: transform 0.3s ease;
}

.user-info:hover .arrow-icon {
  transform: rotate(180deg);
}

/* 主体内容区域 */
.main-container {
  flex: 1;
  display: flex;
  height: calc(100vh - 60px);
  overflow: hidden;
  /* 防止内容区域滚动 */
}

/* 侧边栏 */
.aside {
  width: 220px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
  box-shadow: 2px 0 12px rgba(0, 100, 80, 0.06);
  flex-shrink: 0;
  overflow-y: auto;
  border-right: 1px solid rgba(72, 180, 140, 0.1);
}

/* 主内容区 */
.main {
  flex: 1;
  padding: 0;
  background: linear-gradient(145deg, #f6faf9 0%, #edf3f2 100%);
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

/* 面包屑导航 */
.breadcrumb {
  margin: 0;
  padding: 16px 32px;
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(4px);
  box-shadow: 0 1px 4px rgba(0, 100, 80, 0.04);
  flex-shrink: 0;
  border-bottom: 1px solid rgba(72, 180, 140, 0.08);
}

/* 主要内容区域 */
.main-content {
  flex: 1;
  padding: 24px 32px;
  position: relative;
}

/* Element Plus 组件样式重写 */
:deep(.el-menu) {
  border-right: none;
  background: transparent;
}

:deep(.el-menu-item) {
  height: 50px;
  line-height: 50px;
  margin: 4px 8px;
  border-radius: 8px;
  transition: all 0.3s ease;

  &.is-active {
    background: linear-gradient(135deg, rgba(43, 156, 122, 0.15), rgba(30, 107, 94, 0.1)) !important;
    color: #2b9c7a !important;
    font-weight: 600;
  }

  &:hover {
    background: rgba(43, 156, 122, 0.08) !important;
    color: #2b9c7a !important;
  }
}

:deep(.el-sub-menu__title) {
  margin: 4px 8px;
  border-radius: 8px;
  transition: all 0.3s ease;
  
  &:hover {
    background: rgba(43, 156, 122, 0.08) !important;
    color: #2b9c7a !important;
  }
}

:deep(.el-sub-menu .el-menu-item) {
  margin: 2px 8px 2px 20px;
  height: 44px;
  line-height: 44px;
  font-size: 14px;
}

:deep(.el-menu-item-group__title) {
  padding: 8px 20px;
  color: #5a7f72;
  font-size: 12px;
  font-weight: 500;
}

/* 下拉菜单样式 */
:deep(.el-dropdown-menu) {
  padding: 6px 0;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 100, 80, 0.12);
  border: 1px solid rgba(72, 180, 140, 0.08);
}

:deep(.el-dropdown-menu__item) {
  line-height: 38px;
  padding: 0 24px;
  font-size: 14px;
  transition: all 0.2s ease;

  &:hover {
    background-color: rgba(43, 156, 122, 0.08);
    color: #2b9c7a;
  }
}

/* 响应式布局调整 */
@media screen and (max-width: 1200px) {
  .aside {
    width: 160px;
  }
}

@media screen and (max-width: 768px) {
  .header {
    padding: 0 16px;
  }

  .aside {
    width: 64px;
  }

  .main {
    padding: 0;
  }
}
</style>