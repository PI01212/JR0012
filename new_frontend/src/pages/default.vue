<template>
  <div class="overview-page">
    <!-- 动态背景层：三个柔和光球缓慢移动 -->
    <div class="dynamic-bg">
      <div class="bg-ball ball1"></div>
      <div class="bg-ball ball2"></div>
      <div class="bg-ball ball3"></div>
    </div>

    <!-- 主要内容区域 (位于背景之上) -->
    <div class="content-wrapper">
      <!-- 页头：主题标题与简短介绍 -->
      <header class="page-header">
        <h1 class="main-title">
          <span class="fresh-icon">🥬</span> 
          生鲜商城 · 订单管理系统
          <span class="fresh-icon">🍊</span>
        </h1>
        <p class="subtitle">
          全链路数字化管理，从商品到数据，助力生鲜电商高效运营与决策
        </p>
        <div class="header-decoration"></div>
      </header>

      <!-- 核心功能网格 (8大模块) -->
      <div class="features-grid">
        <div
          v-for="feature in features"
          :key="feature.title"
          class="feature-card"
          :style="{
            borderBottomColor: feature.color,
            boxShadow: `0 10px 25px -5px ${hexToRgba(feature.color, 0.15)}`
          }"
        >
          <!-- 左侧图标区域 (圆形背景 + 图标) -->
          <div
            class="icon-wrapper"
            :style="{
              backgroundColor: hexToRgba(feature.color, 0.12),
              color: feature.color
            }"
          >
            <component :is="feature.icon" class="feature-icon" />
          </div>

          <!-- 右侧文字内容 -->
          <div class="feature-content">
            <h3 class="feature-title" :style="{ color: feature.color }">
              {{ feature.title }}
            </h3>
            <p class="feature-desc">{{ feature.desc }}</p>
          </div>
        </div>
      </div>

      <!-- 底部装饰 (可选，不影响动态背景) -->
      <footer class="page-footer">
        <p>⚡ 实时数据同步 · 生鲜专属 · 智能预警 ⚡</p>
      </footer>
    </div>
  </div>
</template>

<script setup>
import { ref, markRaw } from 'vue'
// 导入 Element Plus 图标 (需安装 @element-plus/icons-vue)
import {
  Goods,
  List,
  User,
  Warning,
  ChatDotRound,
  Setting,
  Message,
  TrendCharts
} from '@element-plus/icons-vue'

// 功能特性数据 (直接使用你提供的数组)
const features = ref([
  {
    icon: markRaw(Goods),
    title: '商品管理',
    desc: '生鲜商品分类管理，支持多规格、库存预警与保质期追踪，实现商品全生命周期管理',
    color: '#6366F1'
  },
  {
    icon: markRaw(List),
    title: '订单管理',
    desc: '全渠道订单处理，支持订单追踪、配送管理与售后处理，提升订单履约效率',
    color: '#06B6D4'
  },
  {
    icon: markRaw(User),
    title: '用户管理',
    desc: '用户信息管理、会员等级体系与消费行为分析，构建精细化用户运营',
    color: '#8B5CF6'
  },
  {
    icon: markRaw(Warning),
    title: '客诉管理',
    desc: '客户投诉处理流程，快速响应与问题解决追踪，提升客户满意度',
    color: '#F59E0B'
  },
  {
    icon: markRaw(ChatDotRound),
    title: '好评管理',
    desc: '优质评价筛选与展示，评价数据分析，助力商品口碑建设与营销推广',
    color: '#10B981'
  },
  {
    icon: markRaw(Setting),
    title: '系统管理',
    desc: '系统参数配置、权限管理与操作日志，保障系统安全稳定运行',
    color: '#64748B'
  },
  {
    icon: markRaw(Message),
    title: '系统消息管理',
    desc: '系统通知、订单提醒与营销消息推送，实现多渠道消息触达',
    color: '#EC4899'
  },
  {
    icon: markRaw(TrendCharts),
    title: '数据统计',
    desc: '多维度数据报表与可视化分析，为经营决策提供数据支撑',
    color: '#F43F5E'
  }
])

/**
 * 辅助函数：将十六进制颜色转换为 rgba 字符串 (用于动态背景色)
 * @param {string} hex - 例如 "#6366F1"
 * @param {number} alpha - 透明度 0~1
 * @returns {string} - 例如 "rgba(99, 102, 241, 0.15)"
 */
const hexToRgba = (hex, alpha) => {
  // 移除 # 号
  const cleanHex = hex.replace('#', '')
  // 解析 r, g, b
  const r = parseInt(cleanHex.substring(0, 2), 16)
  const g = parseInt(cleanHex.substring(2, 4), 16)
  const b = parseInt(cleanHex.substring(4, 6), 16)
  return `rgba(${r}, ${g}, ${b}, ${alpha})`
}
</script>

<style scoped>
/* 整体页面容器 */
.overview-page {
  position: relative;
  min-height: 100vh;
  width: 100%;
  background: linear-gradient(145deg, #f6faf9 0%, #edf3f2 100%);
  /* 适配生鲜主题的浅色基底 */
  font-family: system-ui, -apple-system, 'Segoe UI', Roboto, 'Helvetica Neue', sans-serif;
  overflow-x: hidden;
}

/* ========= 动态背景层 ========= */
.dynamic-bg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  pointer-events: none; /* 让点击穿透到内容 */
  overflow: hidden;
}

.bg-ball {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.35;
  animation: moveAround 20s infinite alternate ease-in-out;
}

.ball1 {
  width: 40vw;
  height: 40vw;
  background: radial-gradient(circle at 30% 30%, #a7f3d0, #34d399);
  top: -10%;
  left: -10%;
  animation-duration: 18s;
}

.ball2 {
  width: 45vw;
  height: 45vw;
  background: radial-gradient(circle at 70% 20%, #bae6fd, #38bdf8);
  bottom: -15%;
  right: -5%;
  animation-duration: 22s;
  animation-delay: -3s;
}

.ball3 {
  width: 35vw;
  height: 35vw;
  background: radial-gradient(circle at 40% 70%, #fed7aa, #fb923c);
  top: 40%;
  left: 30%;
  animation-duration: 25s;
  animation-delay: -7s;
  opacity: 0.25;
}

@keyframes moveAround {
  0% {
    transform: translate(0, 0) scale(1);
  }
  33% {
    transform: translate(5%, 5%) scale(1.1);
  }
  66% {
    transform: translate(-5%, -3%) scale(0.95);
  }
  100% {
    transform: translate(3%, -5%) scale(1.05);
  }
}

/* ========= 内容层 ========= */
.content-wrapper {
  position: relative;
  z-index: 10;
  max-width: 1280px;
  margin: 0 auto;
  padding: 2.5rem 2rem 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 3rem;
}

/* 页头样式 */
.page-header {
  text-align: center;
  position: relative;
}

.main-title {
  font-size: clamp(2rem, 6vw, 3.2rem);
  font-weight: 700;
  letter-spacing: -0.02em;
  background: linear-gradient(135deg, #0f3b3a, #1e6b5e, #2b9c7a);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  margin-bottom: 0.75rem;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.fresh-icon {
  font-size: 2.5rem;
  line-height: 1;
  filter: drop-shadow(0 4px 6px rgba(0,100,80,0.2));
}

.subtitle {
  font-size: 1.2rem;
  color: #2c5f4b;
  max-width: 700px;
  margin: 0 auto 1.5rem;
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(4px);
  padding: 0.75rem 1.8rem;
  border-radius: 60px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.02);
  border: 1px solid rgba(72, 180, 140, 0.2);
}

.header-decoration {
  width: 120px;
  height: 4px;
  background: linear-gradient(90deg, transparent, #2e9c7c, #7bc9a5, #2e9c7c, transparent);
  margin: 0.5rem auto 0;
  border-radius: 2px;
}

/* 功能网格布局 */
.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.8rem;
  align-items: stretch;
}

/* 单个卡片 */
.feature-card {
  background: rgba(255, 255, 255, 0.75);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.8);
  border-bottom-width: 4px;  /* 底部用主题色强调 (动态绑定) */
  border-radius: 28px;
  padding: 1.6rem 1.5rem;
  display: flex;
  gap: 1.2rem;
  transition: all 0.25s ease;
  box-shadow: 0 15px 30px -12px rgba(0, 0, 0, 0.1);
}

.feature-card:hover {
  transform: translateY(-6px);
  background: rgba(255, 255, 255, 0.9);
  border-color: rgba(255, 255, 255, 0.95);
  box-shadow: 0 25px 35px -14px rgba(20, 100, 80, 0.25) !important;
}

/* 左侧图标容器 */
.icon-wrapper {
  flex-shrink: 0;
  width: 56px;
  height: 56px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30px; /* 控制图标大小 */
  transition: background-color 0.2s, transform 0.2s;
  box-shadow: 0 8px 16px -8px rgba(0, 0, 0, 0.1);
}

.feature-card:hover .icon-wrapper {
  transform: scale(1.02);
}

.feature-icon {
  width: 1em;
  height: 1em;
}

/* 右侧内容 */
.feature-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 0.4rem;
}

.feature-title {
  font-size: 1.4rem;
  font-weight: 600;
  line-height: 1.3;
  margin: 0;
  letter-spacing: -0.01em;
  /* 颜色由行内 style 绑定 */
}

.feature-desc {
  font-size: 0.95rem;
  line-height: 1.6;
  color: #2c4b42;
  margin: 0;
  opacity: 0.85;
}

/* 页脚 */
.page-footer {
  text-align: center;
  margin-top: 2rem;
  color: #3e6b5b;
  font-size: 0.95rem;
  font-weight: 400;
  letter-spacing: 0.5px;
  background: rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(4px);
  padding: 0.8rem 1.5rem;
  border-radius: 60px;
  width: fit-content;
  margin-left: auto;
  margin-right: auto;
  border: 1px solid rgba(70, 150, 120, 0.2);
}

/* 移动端微调 */
@media (max-width: 640px) {
  .content-wrapper {
    padding: 1.8rem 1rem;
  }
  .feature-card {
    padding: 1.2rem;
    gap: 1rem;
  }
  .icon-wrapper {
    width: 48px;
    height: 48px;
    font-size: 26px;
  }
  .feature-title {
    font-size: 1.25rem;
  }
  .subtitle {
    font-size: 1rem;
  }
}
</style>