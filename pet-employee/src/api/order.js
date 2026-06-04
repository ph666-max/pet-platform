import request from '@/utils/request'

export function getOrderList(params) {
  return request({ url: '/v1/orders', method: 'get', params })
}

export function getOrderDetail(id) {
  return request({ url: `/v1/orders/${id}`, method: 'get' })
}
