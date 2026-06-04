import request from '@/utils/request'

export function getFosterList(params) {
  return request({ url: '/v1/admin/foster', method: 'get', params })
}

export function getFosterDetail(id) {
  return request({ url: `/v1/admin/foster/${id}`, method: 'get' })
}

export function getFosterLogs(id) {
  return request({ url: `/v1/admin/foster/${id}/logs`, method: 'get' })
}

export function addFosterLog(id, data) {
  return request({ url: `/v1/admin/foster/${id}/logs`, method: 'post', data })
}

export function previewSettle(id) {
  return request({ url: `/v1/admin/foster/${id}/settle-preview`, method: 'get' })
}

export function confirmSettle(id) {
  return request({ url: `/v1/admin/foster/${id}/settle-confirm`, method: 'post' })
}
