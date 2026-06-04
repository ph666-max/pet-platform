import request from './request'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

export async function getServiceList() {
  if (USE_MOCK) return []
  return request({ url: '/v1/services', method: 'get' })
}

export async function getServiceTimeSlots(params) {
  if (USE_MOCK) {
    return ['09:00-10:00', '10:00-11:00', '14:00-15:00', '15:00-16:00']
  }
  return request({ url: '/v1/bookings/slots', method: 'get', params })
}

export async function getStoreList() {
  if (USE_MOCK) return []
  return request({ url: '/v1/stores', method: 'get' })
}
