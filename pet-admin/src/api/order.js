import request from '@/utils/request'

export function getOrderList(params) {
  return request({ url: '/v1/admin/orders', method: 'get', params })
}

export function getOrderDetail(id) {
  return request({ url: `/v1/admin/orders/${id}`, method: 'get' })
}

export function shipOrder(id) {
  return request({ url: `/v1/orders/${id}/ship`, method: 'post' })
}
