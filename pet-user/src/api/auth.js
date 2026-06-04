import request from './request'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

export async function register(data) {
  return request({
    url: '/v1/auth/register',
    method: 'post',
    data: {
      username: data.username,
      password: data.password,
      nickname: data.nickname || undefined,
    },
  })
}

export async function login(data) {
  return request({
    url: '/v1/auth/login',
    method: 'post',
    data: { username: data.username, password: data.password },
  })
}

export async function getCurrentUser() {
  if (USE_MOCK) return null
  return request({ url: '/v1/users/me', method: 'get' })
}

export async function updateProfile(data) {
  if (USE_MOCK) return null
  return request({ url: '/v1/users/me', method: 'put', data })
}
