import request from '@/utils/request'
import { useAuthStore } from '@/utils/auth'

// 单文件上传
export function uploadFile(file) {
    const authStore = useAuthStore()
    const formData = new FormData()
    formData.append('file', file)
    
    return request({
        url: '/common/file/upload',
        method: 'post',
        data: formData,
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : '',
            'Content-Type': 'multipart/form-data'
        }
    })
}

// 多文件上传
export function uploadFiles(files) {
    const authStore = useAuthStore()
    const formData = new FormData()
    files.forEach(file => {
        formData.append('files', file)
    })
    
    return request({
        url: '/common/file/uploadBatch',
        method: 'post',
        data: formData,
        headers: {
            'Authorization': authStore.userToken ? `Bearer ${authStore.userToken}` : '',
            'Content-Type': 'multipart/form-data'
        }
    })
}
