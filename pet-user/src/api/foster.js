import request from './request'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

const FOSTER_STATUS_MAP = { 10: 10, 20: 20, 30: 30, 99: 99 }

function adaptFosterVO(vo) {
  return {
    ...vo,
    status: FOSTER_STATUS_MAP[vo.status] ?? vo.status,
    checkinDate: vo.checkInDate || vo.checkinDate,
    expectedCheckoutDate: vo.expectedCheckOutDate || vo.expectedCheckoutDate,
    actualCheckoutDate: vo.actualCheckOutDate || vo.actualCheckoutDate,
  }
}

export async function getMyFoster() {
  if (USE_MOCK) return []
  const data = await request({ url: '/v1/foster', method: 'get' })
  if (Array.isArray(data)) return data.map(adaptFosterVO)
  return []
}

export async function checkinFoster(data) {
  if (USE_MOCK) {
    return { id: Date.now(), ...data, status: 10, createdAt: new Date().toISOString() }
  }
  return request({ url: '/v1/foster/checkin', method: 'post', data })
}

export async function getFosterDetail(id) {
  if (USE_MOCK) return null
  const data = await request({ url: `/v1/foster/${id}`, method: 'get' })
  return data ? adaptFosterVO(data) : null
}

export async function cancelFoster(id) {
  if (USE_MOCK) return { success: true }
  return request({ url: `/v1/foster/${id}/cancel`, method: 'put' })
}

export async function settleFoster(id) {
  if (USE_MOCK) return { success: true }
  return request({ url: `/v1/foster/${id}/settle`, method: 'post' })
}
