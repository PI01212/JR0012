import request from '@/utils/request'
// 登录
export function userLogin(account, password) {
    return request({
        url: '/user/login',
        method: 'post',
        headers: {
            'Content-Type': 'application/json',
            isToken: false
          },
        data: { account, password }
    })
}

export function userRegister(username, account, password) {
    return request({
        url: '/user/register',
        method: 'post',
        headers: {
            'Content-Type': 'application/json'
        },
        data: { // 这里应该是 `data` 而不是 `params`
            username,
            account,
            password
        }
    })
}

// 获取用户简单列表（id, username, account）
export function getUserSimpleList() {
    return request({
        url: '/user/list-simple',
        method: 'get'
    })
}

