import request from './request'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

export async function getProductReviews(productId) {
  if (USE_MOCK) return []
  return request({ url: `/v1/reviews/product/${productId}`, method: 'get' })
}

export async function createReview(data) {
  if (USE_MOCK) {
    return { id: Date.now(), ...data, createdAt: new Date().toISOString() }
  }
  return request({ url: '/v1/reviews', method: 'post', data })
}
