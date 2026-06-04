import request from '@/utils/request'

export function login(data) {
  return request({ url: '/v1/auth/login', method: 'post', data })
}

export function getUserInfo() {
  return request({ url: '/v1/users/me', method: 'get' })
}
