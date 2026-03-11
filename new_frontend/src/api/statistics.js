import request  from '@/utils/request'

// 获取 Dashboard 统计数据（订单、GMV、完成率、投诉率、好评率、销量排行、趋势图）
export const getDashboardStats = () => {
  return request({
    url: '/stats/dashboard',
    method: 'get'
  })
}