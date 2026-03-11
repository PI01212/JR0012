import request from '@/utils/request'
import { useAuthStore } from '@/utils/auth'

// 创建订单
export function createOrder(orderData) {
    const authStore = useAuthStore()
    return request({
        url: '/order/create',
        method: 'post',
        data: {
            cartItemIds: orderData.cartItemIds,      // 购物车项 ID 列表
            note: orderData.note,                     // 订单备注
            paymentMethod: orderData.paymentMethod,   // 支付方式
            receiverName: orderData.receiverName,         // 收件人姓名
            receiverPhone: orderData.receiverPhone,       // 收件人电话
            receiverProvince: orderData.receiverProvince, // 省份
            receiverCity: orderData.receiverCity,         // 城市
            receiverDistrict: orderData.receiverDistrict, // 区/县
            receiverDetailAddress: orderData.receiverDetailAddress // 详细地址
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : '',
            'Content-Type': 'application/json'
        }
    })
}

// 获取用户订单列表
export function getOrderList(params) {
    const authStore = useAuthStore()
    return request({
        url: '/order/list',
        method: 'post',
        params: {
            status: params.status || null,
            pageNum: params.pageNum || 1,
            pageSize: params.pageSize || 10
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 获取订单详情
export function getOrderDetail(orderId) {
    const authStore = useAuthStore()
    return request({
        url: `/order/detail/${orderId}`,
        method: 'get',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 取消订单
export function cancelOrder(orderId) {
    const authStore = useAuthStore()
    return request({
        url: `/order/cancel/${orderId}`,
        method: 'put',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 确认收货
export function confirmReceive(orderId) {
    const authStore = useAuthStore()
    return request({
        url: `/order/confirmReceive/${orderId}`,
        method: 'put',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 支付订单（调用用户支付接口，将状态更新为"待发货"）
export function payOrder(orderId, paymentMethod) {
    const authStore = useAuthStore()
    return request({
        url: `/order/status/${orderId}`,
        method: 'put',
        params: {
            newStatus: '待发货'
        },
        data: {
            paymentMethod
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : '',
            'Content-Type': 'application/json'
        }
    })
}

// 修改订单状态（后台管理专用）
export function updateOrderStatus(orderId, newStatus) {
    const authStore = useAuthStore()
    return request({
        url: `/order/updateStatus/${orderId}`,
        method: 'put',
        params: {
            newStatus: newStatus
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : '',
            'Content-Type': 'application/json'
        }
    })
}

// 获取简单订单列表（用于下拉选择等）
export function getSimpleOrderList() {
    return request({
        url: '/order/list-simpleorder',
        method: 'get'
    })
}

// 管理员获取所有订单列表（可筛选用户、状态、订单号）
export function getAllOrders(params) {
    const authStore = useAuthStore()
    return request({
        url: '/order/admin/list',
        method: 'get',
        params: {
            userId: params.userId || null,
            status: params.status || null,
            orderNumber: params.orderNumber || null,
            pageNum: params.pageNum || 1,
            pageSize: params.pageSize || 10
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 管理员修改订单状态
export function adminUpdateOrderStatus(orderId, newStatus) {
    const authStore = useAuthStore()
    return request({
        url: `/order/admin/status/${orderId}`,
        method: 'put',
        params: {
            newStatus: newStatus
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 管理员订单发货
export function adminShipOrder(orderId, logisticsCompany, trackingNo) {
    const authStore = useAuthStore()
    return request({
        url: `/order/admin/ship/${orderId}`,
        method: 'put',
        params: {
            logisticsCompany: logisticsCompany,
            trackingNo: trackingNo
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}
