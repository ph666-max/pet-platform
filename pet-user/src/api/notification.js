import request from './request'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

export async function getNotifications(params = {}) {
  if (USE_MOCK) return { records: [], total: 0 }
  return request({ url: '/v1/notifications', method: 'get', params })
}

export async function getUnreadCount() {
  if (USE_MOCK) return 0
  return request({ url: '/v1/notifications/unread-count', method: 'get' })
}

export async function markRead(id) {
  if (USE_MOCK) return
  return request({ url: `/v1/notifications/${id}/read`, method: 'put' })
}

export async function markAllRead() {
  if (USE_MOCK) return
  return request({ url: '/v1/notifications/read-all', method: 'put' })
}

export async function deleteNotification(id) {
  if (USE_MOCK) return
  return request({ url: `/v1/notifications/${id}`, method: 'delete' })
}
