import request from './request'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

function adaptLivePetVO(vo) {
  let images = []
  if (vo.videoUrl) images = [vo.videoUrl]
  if (vo.bloodlineCert) images = [vo.bloodlineCert, ...images]
  return {
    ...vo,
    images,
    price: vo.price || 0,
    gender: vo.gender === 1 ? 'male' : vo.gender === 2 ? 'female' : 'unknown',
    age: vo.birthday ? Math.floor((Date.now() - new Date(vo.birthday).getTime()) / (365.25 * 24 * 3600 * 1000)) : 0,
    chipId: vo.chipNo || '',
  }
}

export async function getLivePetList(params = {}) {
  if (USE_MOCK) {
    return { records: [], total: 0, page: 1, size: 20 }
  }
  const data = await request({ url: '/v1/live-pets', method: 'get', params })
  if (data && data.records) {
    return { ...data, records: data.records.map(adaptLivePetVO) }
  }
  if (Array.isArray(data)) {
    return { records: data.map(adaptLivePetVO), total: data.length, page: 1, size: 20 }
  }
  return { records: [], total: 0, page: 1, size: 20 }
}

export async function getLivePetDetail(id) {
  if (USE_MOCK) return null
  const data = await request({ url: `/v1/live-pets/${id}`, method: 'get' })
  return data ? adaptLivePetVO(data) : null
}
