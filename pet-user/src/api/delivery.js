import request from './request'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

export async function getTimeSlots(date, storeId) {
  if (USE_MOCK) {
    return ['09:00-10:00', '10:00-11:00', '11:00-12:00', '14:00-15:00', '15:00-16:00', '16:00-17:00']
  }
  return request({
    url: '/v1/delivery/time-slots',
    method: 'get',
    params: { date, storeId },
  })
}
