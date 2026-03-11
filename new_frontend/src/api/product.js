import request from '@/utils/request'
import { useAuthStore } from '@/utils/auth'

export function getProductList(params) {
    const authStore = useAuthStore()
    // 将前端参数转换为后端 ProductSearchDTO 格式
    const searchDTO = {
        keyword: params.filterForm?.name || '',
        categoryId: params.filterForm?.categoryId || null,
        minPrice: params.filterForm?.minPrice || null,
        maxPrice: params.filterForm?.maxPrice || null,
        status: params.filterForm?.status || null,
        pageNum: params.pageNum,
        pageSize: params.pageSize,
        sortBy: 'create_time'
    }
    console.log('最终请求参数:', searchDTO)
    return request({
        url: '/product/search',
        method: 'post',
        data: searchDTO,
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

export function getProductDetail(productId) {
    return request({
        url: `/product/detail/${productId}`,
        method: 'get'
    })
}

export function getRecommendProducts(count) {
    return request({
        url: `/product/recommend/${count}`,
        method: 'get'
    })
}

export function addProduct(product) {
    return request({
        url: '/product/add',
        method: 'post',
        data: product
    })
}

export function updateProduct(product) {
    const authStore = useAuthStore()
    return request({
        url: '/product/update',
        method: 'put',
        data: product,
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

export function deleteProduct(id) {
    const authStore = useAuthStore()
    return request({
        url: `/product/delete/${id}`,
        method: 'delete',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

export function updateProductStatus(productId, status) {
    const authStore = useAuthStore()
    return request({
        url: `/product/status/${productId}?status=${status}`,
        method: 'put',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 获取生鲜保质期预警列表
export function getExpiryWarning(params = {}) {
    const authStore = useAuthStore()
    return request({
        url: '/product/expiry-warning',
        method: 'get',
        params: {
            days: params.days || 7,
            includeExpired: params.includeExpired !== false
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 检查单个商品的保质期状态
export function checkProductExpiry(productId) {
    const authStore = useAuthStore()
    return request({
        url: `/product/${productId}/expiry-check`,
        method: 'get',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 获取商品列表（用于下拉选择）
export function getProductListForSelect(params) {
    const authStore = useAuthStore()
    return request({
        url: '/product/list',
        method: 'get',
        params: {
            categoryId: params.categoryId || null,
            status: params.status || null,
            pageNum: params.pageNum || 1,
            pageSize: params.pageSize || 100  // 获取较大数据量用于选择
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}
