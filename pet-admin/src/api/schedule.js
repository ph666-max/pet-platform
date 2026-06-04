import request from '@/utils/request'

// ========== 排班模板 ==========
export function createTemplate(data) {
  return request({ url: '/v1/admin/schedules/templates', method: 'post', data })
}

export function updateTemplate(id, data) {
  return request({ url: `/v1/admin/schedules/templates/${id}`, method: 'put', data })
}

export function deleteTemplate(id) {
  return request({ url: `/v1/admin/schedules/templates/${id}`, method: 'delete' })
}

export function getTemplate(id) {
  return request({ url: `/v1/admin/schedules/templates/${id}`, method: 'get' })
}

export function listTemplates(params) {
  return request({ url: '/v1/admin/schedules/templates', method: 'get', params })
}

// ========== 排班实例 ==========
export function generateInstances(data) {
  return request({ url: '/v1/admin/schedules/generate', method: 'post', data })
}

export function getInstances(params) {
  return request({ url: '/v1/admin/schedules/instances', method: 'get', params })
}

export function updateInstanceCapacity(id, maxCapacity) {
  return request({ url: `/v1/admin/schedules/instances/${id}`, method: 'put', data: { maxCapacity } })
}

export function syncToRedis() {
  return request({ url: '/v1/admin/schedules/sync', method: 'post' })
}
