import request from '@/utils/request'
import { useAuthStore } from '@/utils/auth'

// 获取当前用户地址列表
export function getAddressList() {
    const authStore = useAuthStore()
    return request({
        url: '/address/list',
        method: 'get',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 获取地址详情
export function getAddressDetail(id) {
    const authStore = useAuthStore()
    return request({
        url: `/address/${id}`,
        method: 'get',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 新增地址
export function addAddress(address) {
    const authStore = useAuthStore()
    return request({
        url: '/address',
        method: 'post',
        data: {
            receiverName: address.receiverName,
            phone: address.phone,  // 使用 phone 而不是 receiverPhone
            province: address.province,
            city: address.city,
            district: address.district,
            detailAddress: address.detailAddress,
            isDefault: address.isDefault
        },
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 修改地址
export function updateAddress(address) {
    const authStore = useAuthStore()
    return request({
        url: '/address',
        method: 'put',
        data: address,
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 删除地址
export function deleteAddress(id) {
    const authStore = useAuthStore()
    return request({
        url: `/address/${id}`,
        method: 'delete',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}

// 设为默认地址
export function setDefaultAddress(id) {
    const authStore = useAuthStore()
    return request({
        url: `/address/default/${id}`,
        method: 'put',
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : ''
        }
    })
}
