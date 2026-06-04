import request from '@/utils/request'

export function getStoreList(params) {
  return request({ url: '/v1/stores', method: 'get', params })
}

export function getStoreById(id) {
  return request({ url: `/v1/stores/${id}`, method: 'get' })
}

export function createStore(data) {
  return request({ url: '/v1/stores', method: 'post', data })
}

export function updateStore(id, data) {
  return request({ url: `/v1/stores/${id}`, method: 'put', data })
}

export function enableStore(id) {
  return request({ url: `/v1/stores/${id}/enable`, method: 'put' })
}

export function disableStore(id) {
  return request({ url: `/v1/stores/${id}/disable`, method: 'put' })
}
