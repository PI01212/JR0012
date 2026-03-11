import request from '@/utils/request'

export function getUserInfo() {
    return request({
        url: '/user/info',
        method: 'get'
    })
}

export function getUserList(params) {
    // 在调用API前验证参数
console.log('最终请求参数:', JSON.parse(JSON.stringify({
  pageNum: params.pageNum,
  pageSize: params.pageSize,
  filterForm: params.filterForm
})))
    return request({
        url: '/user/getUserList',
        method: 'post',
        data: params
    })
}

export function  getUserNameAndId(){
    return request({
        url: '/user/getUserNameAndId',
        method: 'get'
    })
}
export function changePassword(passwordData) {
    return request({
        url: '/user/changePassword',
        method: 'post',
        headers: {
            'Content-Type': 'application/json',
            isToken: true
        },
        data: {
            id: passwordData.id,
            oldPassword: passwordData.oldPassword,
            newPassword: passwordData.newPassword
        }
    })
}


export function userUpdateInfo(userInfo) {

    return request({
        url: '/user/updateInfo',
        method: 'post',
        headers: {
            'Content-Type': 'application/json',
            isToken: true
        },
        data: userInfo
    })
}

export function addUser(user) {
    return request({
        url: '/user/addUser',
        method: 'post',
        data: user
    })
}

export function deleteUser(id) {
    return request({
        url: `/user/deleteUser?id=${id}`,
        method: 'delete'
    })
}


export function updateUser(user) {
    return request({
        url: `/user/updateUser`,
        method: 'patch',
        data: user
    })
}
export function updateUserWithAccount(user) {
    return request({
        url: `/user/updateUserWithAccount`,
        method: 'patch',
        headers: {
            'Content-Type': 'application/json',
            isToken: true
        },
        data: user
    })
}