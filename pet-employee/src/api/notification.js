import request from '@/utils/request'

export function getNotificationList(params) {
  return request({ url: '/v1/notifications', method: 'get', params })
}

export function getUnreadCount() {
  return request({ url: '/v1/notifications/unread-count', method: 'get' })
}

export function markAsRead(id) {
  return request({ url: `/v1/notifications/${id}/read`, method: 'put' })
}

export function markAllAsRead() {
  return request({ url: '/v1/notifications/read-all', method: 'put' })
}

export function deleteNotification(id) {
  return request({ url: `/v1/notifications/${id}`, method: 'delete' })
}
