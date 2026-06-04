import request from '@/utils/request'

export function getProductList(params) {
  return request({ url: '/v1/products', method: 'get', params })
}

export function createProduct(data) {
  return request({ url: '/v1/products', method: 'post', data })
}

export function updateProduct(id, data) {
  return request({ url: `/v1/products/${id}`, method: 'put', data })
}

export function deleteProduct(id) {
  return request({ url: `/v1/products/${id}`, method: 'delete' })
}

export function shelveProduct(id, status) {
  return request({ url: `/v1/products/${id}/shelve`, method: 'post', data: { status } })
}

export function getCategoryTree() {
  return request({ url: '/v1/categories', method: 'get' })
}

export function createCategory(data) {
  return request({ url: '/v1/categories', method: 'post', data })
}

export function updateCategory(id, data) {
  return request({ url: `/v1/categories/${id}`, method: 'put', data })
}

export function deleteCategory(id) {
  return request({ url: `/v1/categories/${id}`, method: 'delete' })
}

export function getLivePetList(params) {
  return request({ url: '/v1/live-pets', method: 'get', params })
}

export function createLivePet(data) {
  return request({ url: '/v1/live-pets', method: 'post', data })
}

export function updateLivePet(id, data) {
  return request({ url: `/v1/live-pets/${id}`, method: 'put', data })
}

export function deleteLivePet(id) {
  return request({ url: `/v1/live-pets/${id}`, method: 'delete' })
}

export function shelveLivePet(id, status) {
  return request({ url: `/v1/live-pets/${id}/shelve`, method: 'post', data: { status } })
}
