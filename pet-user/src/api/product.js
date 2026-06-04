import request from './request'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

function adaptProductVO(p) {
  let images = p.images || []
  if (typeof images === 'string') {
    try { images = JSON.parse(images) } catch { images = [] }
  }
  if (!images.length && p.mainImage) images = [p.mainImage]
  return {
    ...p,
    images,
    mainImage: p.mainImage || (images.length ? images[0] : ''),
    price: Number(p.price || 0),
    originalPrice: Number(p.marketPrice || p.originalPrice || p.originPrice || 0),
    stock: p.stock || 0,
    sales: p.sales || p.saleCount || 0,
    rating: p.rating ?? p.avgRating ?? 0,
    reviewCount: p.reviewCount ?? p.commentCount ?? 0,
  }
}

export async function getProductList(params = {}) {
  if (USE_MOCK) {
    return { records: [], total: 0, page: 1, size: 20 }
  }
  const data = await request({ url: '/v1/products', method: 'get', params })
  if (data && data.records) {
    return { ...data, records: data.records.map(adaptProductVO) }
  }
  if (Array.isArray(data)) {
    return { records: data.map(adaptProductVO), total: data.length, page: 1, size: 20 }
  }
  return { records: [], total: 0, page: 1, size: 20 }
}

export async function getProductDetail(id) {
  if (USE_MOCK) return null
  const data = await request({ url: `/v1/products/${id}`, method: 'get' })
  return data ? adaptProductVO(data) : null
}

export async function getCategoryList() {
  if (USE_MOCK) return []
  return request({ url: '/v1/categories', method: 'get' })
}
