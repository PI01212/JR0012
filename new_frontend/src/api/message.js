import request from '@/utils/request'
import { useAuthStore } from '@/utils/auth'

/**
 * 【通用】获取消息列表
 * 管理员：看到所有记录，可筛选 type
 * 用户：看到公告 + 发给自己的消息
 */
export function getMessageList(params) {
    const authStore = useAuthStore()
    
    // 将消息类型转换为后端期望的 Integer 类型
    let typeValue = null
    if (params.type && params.type !== 'all') {
        const typeMap = {
            'NOTIFICATION': 1,  // 系统通知
            'ORDER': 2,         // 订单消息
            'EXPIRY_WARNING': 3 // 保质期预警
        }
        typeValue = typeMap[params.type] || null
    }
    
    return request({
        url: '/message/list',
        method: 'get',
        params: {
            type: typeValue,
            keyword: params.keyword || null,
            pageNum: params.pageNum || 1,
            pageSize: params.pageSize || 10
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

/**
 * 【用户】标记单条消息为已读
 */
export function markAsRead(id) {
    const authStore = useAuthStore()
    return request({
        url: `/message/read/${id}`,
        method: 'post',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

/**
 * 【用户】一键已读所有
 */
export function markAllAsRead() {
    const authStore = useAuthStore()
    return request({
        url: '/message/read/all',
        method: 'post',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

/**
 * 【管理员】保存消息（新增或编辑）
 */
export function saveMessage(messageData) {
    const authStore = useAuthStore()
    return request({
        url: '/message/save',
        method: 'post',
        data: {
            id: messageData.id,
            title: messageData.title,
            content: messageData.content,
            type: messageData.type,
            targetUserId: messageData.targetUserId,
            isTop: messageData.isTop || 0
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : '',
            'Content-Type': 'application/json'
        }
    })
}

/**
 * 【管理员】删除消息
 */
export function deleteMessage(id) {
    const authStore = useAuthStore()
    return request({
        url: `/message/delete/${id}`,
        method: 'delete',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

/**
 * 【管理员】置顶/取消置顶消息
 */
export function toggleTop(id, isTop) {
    const authStore = useAuthStore()
    return request({
        url: `/message/top/${id}`,
        method: 'put',
        params: {
            isTop: isTop
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}
