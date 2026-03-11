import { createRouter, createWebHistory } from 'vue-router'

// 登录 & 主页
import Login from '@/pages/Login.vue'
import HomePage from '@/pages/HomePage.vue'
import { useAuthStore } from '@/utils/auth'
import defaultPage from '@/pages/default.vue'
import Layout from '@/layouts/Layout.vue'
import ProductDisplay from '@/views/ProductDisplay.vue'
const routes = [
  { path: '/', redirect: '/login' },  // 默认跳转到登录页
  { path: '/login', name: 'Login', component: Login },
  // ======================
  // 👤 客户端端路由（/customer/*）
  // ======================
  {
    path: '/views',
    component: Layout,
    meta: { requiresAuth: true },
    children: [
      { path: '/product/display', name: 'ProductDisplay', component: ProductDisplay },
      {
        path: '/cart',
        name: 'MyCart',
        component: () => import('@/views/MyCart.vue')
      },
      {
        path: '/orders',
        name: 'MyOrders',
        component: () => import('@/views/MyOrders.vue')
      },{
        path :'/userprofile',
        name :'UserProfile',
        component : () => import('@/views/UserProfile.vue')
      }
    ]
  },
  {
    path: '/homepage',
    name: 'HomePage',
    component: HomePage,
    meta: { requiresAuth: true },  // 需要登录
    children: [
      { path: '/homepage/default', name: 'defaultPage', component: defaultPage },
      //商品管理
      { path: '/product/manage', name: 'ProductManage', component: () => import('@/pages/Product/ProductManage.vue') },
      //订单管理
      { path: '/order/manage', name: 'OrderManage', component: () => import('@/pages/Order/OrderManage.vue') },
      //客诉管理
      { path: '/complaint/manage', name: 'ComplaintManage', component: () => import('@/pages/Complaint/ComplaintManage.vue') },
      //评价管理
      { path: '/review/manage', name: 'ReviewManage', component: () => import('@/pages/Review/ReviewManage.vue') },
      //消息管理
      { path: '/message/manage', name: 'MessageManage', component: () => import('@/pages/Message/MessageManage.vue') },
      //用户
      { path: '/user/manage', name: 'UsersManage', component: () => import('@/pages/Users/UsersManage.vue') },
      //数据统计
      { path: '/statistics/dashboard', name: 'Dashboard', component: () => import('@/pages/Statistics/Dashboard.vue') },
      { path: '/settings/profile', name: 'SettingsProfile', component: () => import('@/pages/Settings/Profile.vue') },
      { path: '/settings/password', name: 'SettingsPassword', component: () => import('@/pages/Settings/ChangePassword.vue') },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})


// **添加全局前置守卫**

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  console.log('🔍 当前路由:', to.path)
  console.log('🛡️ 用户 Token:', authStore.userToken)

  if (to.meta.requiresAuth && !authStore.userToken) {
    console.log('🚨 未登录，跳转至 /login')
    next('/login')
  } else {
    next()
  }
})
export default router
