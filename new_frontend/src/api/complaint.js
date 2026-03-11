import request from '@/utils/request'
import { useAuthStore } from '@/utils/auth'

// 提交投诉
export function addComplaint(complaintData) {
    const authStore = useAuthStore()
    return request({
        url: '/complaint/add',
        method: 'post',
        data: {
            orderId: complaintData.orderId,
            reason: complaintData.reason,
            evidenceUrls: complaintData.evidenceUrls
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : '',
            'Content-Type': 'application/json'
        }
    })
}

// 管理员获取投诉列表
export function getComplaintList(params) {
    const authStore = useAuthStore()
    return request({
        url: '/complaint/list',
        method: 'get',
        params: {
            pageNum: params.pageNum || 1,
            pageSize: params.pageSize || 10,
            status: params.status || null,
            orderId: params.orderId || null
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 获取投诉详情
export function getComplaintDetail(complaintId) {
    const authStore = useAuthStore()
    return request({
        url: `/complaint/${complaintId}`,
        method: 'get',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 回复投诉
export function replyComplaint(id, reply) {
    const authStore = useAuthStore()
    return request({
        url: '/complaint/reply',
        method: 'put',
        params: {
            id: id,
            reply: reply
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 更新投诉状态
export function updateComplaintStatus(id, status) {
    const authStore = useAuthStore()
    return request({
        url: '/complaint/status',
        method: 'put',
        params: {
            id: id,
            status: status
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 删除投诉
export function deleteComplaint(id) {
    const authStore = useAuthStore()
    return request({
        url: `/complaint/${id}`,
        method: 'delete',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 获取用户投诉列表
export function getUserComplaints(params = {}) {
    const authStore = useAuthStore()
    return request({
        url: '/complaint/user/list',
        method: 'get',
        params: {
            pageNum: params.pageNum || 1,
            pageSize: params.pageSize || 10,
            orderId: params.orderId || null
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}
