<template>
  <div class="dashboard-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">运营数据仪表盘</h1>
      <el-button type="primary" icon="Refresh" @click="refreshData" :loading="loading">刷新数据</el-button>
    </div>

    <!-- 核心指标卡片 -->
    <el-row :gutter="20" class="stats-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="card-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
            <el-icon><ShoppingCart /></el-icon>
          </div>
          <div class="card-content">
            <div class="card-label">订单总量</div>
            <div class="card-value">{{ dashboardStats.totalOrderCount || 0 }}</div>
            <div class="card-subtitle">笔</div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="card-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
            <el-icon><Money /></el-icon>
          </div>
          <div class="card-content">
            <div class="card-label">成交金额</div>
            <div class="card-value">¥{{ formatNumber(dashboardStats.totalGMV) }}</div>
            <div class="card-subtitle">元</div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="card-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
            <el-icon><CircleCheck /></el-icon>
          </div>
          <div class="card-content">
            <div class="card-label">订单完成率</div>
            <div class="card-value">{{ (dashboardStats.orderCompletionRate || 0).toFixed(2) }}%</div>
            <div class="card-subtitle">已完成订单占比</div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="card-icon" style="background: linear-gradient(135deg, #fa709a 0%, #fee140 100%)">
            <el-icon><Star /></el-icon>
          </div>
          <div class="card-content">
            <div class="card-label">好评率</div>
            <div class="card-value">{{ (dashboardStats.positiveReviewRate || 0).toFixed(2) }}%</div>
            <div class="card-subtitle">用户满意度</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 服务指标 -->
    <el-row :gutter="20" class="stats-cards">
      <el-col :span="12">
        <el-card shadow="hover" class="stat-card">
          <template #header>
            <div class="card-header">
              <span class="card-header-title">
                <el-icon><Message /></el-icon>
                投诉率
              </span>
              <el-tag :type="(dashboardStats.complaintRate || 0) < 5 ? 'success' : 'danger'">
                {{ (dashboardStats.complaintRate || 0).toFixed(2) }}%
              </el-tag>
            </div>
          </template>
          <div class="progress-container">
            <el-progress 
              :percentage="(dashboardStats.complaintRate || 0)" 
              :color="customProgressColor"
              :format="formatComplaintRate"
            />
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card shadow="hover" class="stat-card">
          <template #header>
            <div class="card-header">
              <span class="card-header-title">
                <el-icon><TrendCharts /></el-icon>
                订单完成趋势
              </span>
              <el-tag type="success">近 7 天</el-tag>
            </div>
          </template>
          <div class="chart-container-small">
            <div id="trendChart" class="mini-chart"></div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-section">
      <!-- 销量排行 -->
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="card-header-title">
                <el-icon><Rank /></el-icon>
                每日销量排行（Top 3）
              </span>
              <el-tag type="warning">近 7 天</el-tag>
            </div>
          </template>
          <div class="rank-list">
            <div v-for="(item, index) in rankedSalesData" :key="index" class="rank-item">
              <div class="rank-number" :class="'rank-' + ((index % 3) + 1)">{{ index + 1 }}</div>
              <div class="rank-info">
                <div class="rank-product-name">{{ item.productName }}</div>
                <div class="rank-date">{{ item.dateStr }}</div>
              </div>
              <div class="rank-sales">
                <div class="sales-value">{{ item.totalSales }}件</div>
                <div class="sales-amount">¥{{ formatNumber(item.totalAmount) }}</div>
              </div>
            </div>
            <el-empty v-if="rankedSalesData.length === 0" description="暂无销量数据" />
          </div>
        </el-card>
      </el-col>

      <!-- 订单趋势图 -->
      <el-col :span="12">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="card-header-title">
                <el-icon><DataLine /></el-icon>
                近 7 天订单趋势
              </span>
            </div>
          </template>
          <div id="orderTrendChart" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 金额趋势图 -->
    <el-row :gutter="20" class="charts-section">
      <el-col :span="24">
        <el-card shadow="hover" class="chart-card">
          <template #header>
            <div class="card-header">
              <span class="card-header-title">
                <el-icon><DataBoard /></el-icon>
                近 7 天成交金额趋势
              </span>
            </div>
          </template>
          <div id="amountTrendChart" class="chart-large"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ShoppingCart, Money, CircleCheck, Star, Message, TrendCharts, Rank, DataLine, DataBoard, Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getDashboardStats } from '@/api/statistics'
import { ElMessage } from 'element-plus'

// 数据加载状态
const loading = ref(false)

// 仪表盘数据
const dashboardStats = ref({
  totalOrderCount: 0,
  totalGMV: 0,
  orderCompletionRate: 0,
  complaintRate: 0,
  positiveReviewRate: 0,
  timeSalesRank: [],
  dailyTrend: []
})

// 计算排行数据
const rankedSalesData = computed(() => {
  return dashboardStats.value.timeSalesRank || []
})

// 格式化数字
const formatNumber = (num) => {
  if (!num) return '0.00'
  return Number(num).toFixed(2).replace(/\d(?=(\d{3})+\.)/g, '$&,')
}

// 格式化投诉率
const formatComplaintRate = (percentage) => {
  return percentage < 5 ? '优秀' : percentage < 10 ? '良好' : '需改进'
}

// 自定义进度条颜色
const customProgressColor = (percentage) => {
  if (percentage < 5) {
    return '#67C23A'
  } else if (percentage < 10) {
    return '#E6A23C'
  } else {
    return '#F56C6C'
  }
}

// 获取数据
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getDashboardStats()
    if (res.code === 200) {
      dashboardStats.value = res.data || {}
      console.log('Dashboard 数据:', res.data)
      
      // 数据加载完成后初始化图表
      setTimeout(() => {
        initTrendChart()
        initOrderTrendChart()
        initAmountTrendChart()
      }, 100)
    } else {
      ElMessage.error(res.msg || '获取数据失败')
    }
  } catch (error) {
    console.error('获取数据失败:', error)
    ElMessage.error('获取数据失败：' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

// 刷新数据
const refreshData = () => {
  fetchData()
  ElMessage.success('数据已更新')
}

// 图表实例
let trendChart = null
let orderTrendChart = null
let amountTrendChart = null

// 初始化迷你趋势图
const initTrendChart = () => {
  const chartDom = document.getElementById('trendChart')
  if (!chartDom) return
  
  trendChart = echarts.init(chartDom)
  
  const trendData = dashboardStats.value.dailyTrend || []
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: trendData.map(item => item.date?.split('-')[2] || ''),
      boundaryGap: false
    },
    yAxis: {
      type: 'value',
      show: false
    },
    series: [{
      name: '订单数',
      type: 'line',
      smooth: true,
      data: trendData.map(item => item.orderCount || 0),
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
        ])
      },
      itemStyle: {
        color: '#409EFF'
      },
      lineStyle: {
        width: 3
      }
    }]
  }
  
  trendChart.setOption(option)
}

// 初始化订单趋势图
const initOrderTrendChart = () => {
  const chartDom = document.getElementById('orderTrendChart')
  if (!chartDom) return
  
  orderTrendChart = echarts.init(chartDom)
  
  const trendData = dashboardStats.value.dailyTrend || []
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['订单数'],
      top: 0
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: trendData.map(item => item.date || '')
    },
    yAxis: {
      type: 'value',
      name: '订单数'
    },
    series: [{
      name: '订单数',
      type: 'line',
      smooth: true,
      data: trendData.map(item => item.orderCount || 0),
      areaStyle: {
        opacity: 0.3
      },
      itemStyle: {
        color: '#409EFF'
      }
    }]
  }
  
  orderTrendChart.setOption(option)
}

// 初始化金额趋势图
const initAmountTrendChart = () => {
  const chartDom = document.getElementById('amountTrendChart')
  if (!chartDom) return
  
  amountTrendChart = echarts.init(chartDom)
  
  const trendData = dashboardStats.value.dailyTrend || []
  
  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: function(params) {
        const param = params[0]
        return `${param.name}<br/>成交金额：¥${param.value.toLocaleString()}`
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: trendData.map(item => item.date || '')
    },
    yAxis: {
      type: 'value',
      name: '金额 (元)',
      axisLabel: {
        formatter: function(value) {
          return '¥' + value.toLocaleString()
        }
      }
    },
    series: [{
      name: '成交金额',
      type: 'line',
      smooth: true,
      data: trendData.map(item => Number(item.amount || 0)),
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(245, 87, 108, 0.5)' },
          { offset: 1, color: 'rgba(245, 87, 108, 0.05)' }
        ])
      },
      itemStyle: {
        color: '#F56C6C'
      },
      lineStyle: {
        width: 3
      }
    }]
  }
  
  amountTrendChart.setOption(option)
}

// 页面加载时获取数据
onMounted(() => {
  fetchData()
  
  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    trendChart?.resize()
    orderTrendChart?.resize()
    amountTrendChart?.resize()
  })
})
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 84px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  color: #303133;
  margin: 0;
  font-weight: 600;
}

.stats-cards {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 12px;
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  }
  
  .card-icon {
    width: 80px;
    height: 80px;
    border-radius: 16px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 20px;
    flex-shrink: 0;
    
    .el-icon {
      font-size: 36px;
      color: white;
    }
  }
  
  .card-content {
    flex: 1;
    
    .card-label {
      font-size: 14px;
      color: #909399;
      margin-bottom: 8px;
    }
    
    .card-value {
      font-size: 28px;
      font-weight: bold;
      color: #303133;
      margin-bottom: 4px;
    }
    
    .card-subtitle {
      font-size: 12px;
      color: #C0C4CC;
    }
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .card-header-title {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 16px;
      font-weight: 500;
      color: #303133;
    }
  }
  
  .progress-container {
    padding: 10px 0;
  }
}

.charts-section {
  margin-bottom: 20px;
  
  .chart-card {
    border-radius: 12px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .card-header-title {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 16px;
        font-weight: 500;
        color: #303133;
      }
    }
    
    .chart {
      height: 300px;
      width: 100%;
    }
    
    .chart-large {
      height: 350px;
      width: 100%;
    }
    
    .chart-container-small {
      height: 150px;
      padding: 10px 0;
    }
    
    .mini-chart {
      height: 120px;
      width: 100%;
    }
  }
}

.rank-list {
  max-height: 400px;
  overflow-y: auto;
  
  .rank-item {
    display: flex;
    align-items: center;
    padding: 12px 16px;
    margin-bottom: 8px;
    background: #f5f7fa;
    border-radius: 8px;
    transition: all 0.3s;
    
    &:hover {
      background: #ecf5ff;
      transform: translateX(5px);
    }
    
    .rank-number {
      width: 32px;
      height: 32px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 16px;
      font-weight: bold;
      color: white;
      margin-right: 12px;
      flex-shrink: 0;
      
      &.rank-1 {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      }
      
      &.rank-2 {
        background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      }
      
      &.rank-3 {
        background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
      }
      
      &.rank-4,
      &.rank-5,
      &.rank-6 {
        background: #909399;
      }
    }
    
    .rank-info {
      flex: 1;
      min-width: 0;
      
      .rank-product-name {
        font-size: 14px;
        color: #303133;
        font-weight: 500;
        margin-bottom: 4px;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
      
      .rank-date {
        font-size: 12px;
        color: #909399;
      }
    }
    
    .rank-sales {
      text-align: right;
      flex-shrink: 0;
      
      .sales-value {
        font-size: 16px;
        font-weight: bold;
        color: #409EFF;
        margin-bottom: 4px;
      }
      
      .sales-amount {
        font-size: 12px;
        color: #67C23A;
      }
    }
  }
}
</style>
