import request from '@/utils/request'
import { useAuthStore } from '@/utils/auth'

// 获取购物车商品列表
export function getCartItems() {
    const authStore = useAuthStore()
    return request({
        url: '/cart/items',
        method: 'get',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 添加商品到购物车
export function addToCart(productId, quantity) {
    const authStore = useAuthStore()
    return request({
        url: '/cart/add',
        method: 'post',
        params: {
            productId,
            quantity
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 更新购物车商品数量
export function updateCartItem(cartItemId, quantity) {
    const authStore = useAuthStore()
    return request({
        url: `/cart/update/${cartItemId}`,
        method: 'put',
        params: {
            quantity
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 从购物车删除商品
export function removeFromCart(cartItemId) {
    const authStore = useAuthStore()
    return request({
        url: `/cart/remove/${cartItemId}`,
        method: 'delete',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 清空购物车
export function clearCart() {
    const authStore = useAuthStore()
    return request({
        url: '/cart/clear',
        method: 'delete',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 选择/取消选择购物车商品
export function selectCartItem(cartItemId, selected) {
    const authStore = useAuthStore()
    return request({
        url: `/cart/select/${cartItemId}`,
        method: 'put',
        params: {
            selected
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 结算购物车
export function checkoutCart(addressId, note, paymentMethod) {
    const authStore = useAuthStore()
    return request({
        url: '/cart/checkout',
        method: 'post',
        params: {
            addressId,
            note,
            paymentMethod
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}
