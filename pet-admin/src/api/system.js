import request from '@/utils/request'

export function getRoleList() {
  return request({ url: '/v1/admin/roles', method: 'get' })
}

export function createRole(data) {
  return request({ url: '/v1/admin/roles', method: 'post', data })
}

export function updateRole(id, data) {
  return request({ url: `/v1/roles/${id}`, method: 'put', data })
}
