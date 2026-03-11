import request from '@/utils/request'
import { useAuthStore } from '@/utils/auth'

// 添加评价
export function addReview(reviewData) {
    const authStore = useAuthStore()
    return request({
        url: '/review/add',
        method: 'post',
        data: {
            orderId: reviewData.orderId,
            productId: reviewData.productId,
            rating: reviewData.rating,
            content: reviewData.content,
            imageUrls: reviewData.imageUrls
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : '',
            'Content-Type': 'application/json'
        }
    })
}

// 更新评价
export function updateReview(reviewId, reviewData) {
    const authStore = useAuthStore()
    return request({
        url: `/review/update/${reviewId}`,
        method: 'put',
        data: {
            orderId: reviewData.orderId,
            productId: reviewData.productId,
            rating: reviewData.rating,
            content: reviewData.content,
            imageUrls: reviewData.imageUrls
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : '',
            'Content-Type': 'application/json'
        }
    })
}

// 删除评价
export function deleteReview(reviewId) {
    const authStore = useAuthStore()
    return request({
        url: `/review/delete/${reviewId}`,
        method: 'delete',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 获取商品评价列表
export function getProductReviews(productId, pageNum = 1, pageSize = 10) {
    const authStore = useAuthStore()
    return request({
        url: `/review/product/${productId}`,
        method: 'get',
        params: {
            pageNum,
            pageSize
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 获取用户评价列表
export function getUserReviews(pageNum = 1, pageSize = 10) {
    const authStore = useAuthStore()
    return request({
        url: '/review/user',
        method: 'get',
        params: {
            pageNum,
            pageSize
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 管理员获取评价列表
export function getReviewList(params) {
    const authStore = useAuthStore()
    return request({
        url: '/review/admin/list',
        method: 'get',
        params: {
            userId: params.userId || null,
            productId: params.productId || null,
            rating: params.rating || null,
            keyword: params.keyword || null,
            pageNum: params.pageNum || 1,
            pageSize: params.pageSize || 10
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 管理员回复评价
export function replyReview(reviewId, replyContent) {
    const authStore = useAuthStore()
    return request({
        url: `/review/reply/${reviewId}`,
        method: 'post',
        data: {
            replyContent: replyContent
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : '',
            'Content-Type': 'application/json'
        }
    })
}

// 管理员删除评价
export function adminDeleteReview(reviewId) {
    const authStore = useAuthStore()
    return request({
        url: `/review/admin/delete/${reviewId}`,
        method: 'delete',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}
