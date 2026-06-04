import request from './request'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

const BOOKING_STATUS_MAP = {
  10: 10, 20: 20, 30: 30, 40: 40, 50: 50, 99: 99,
}

function adaptBookingVO(vo) {
  return {
    ...vo,
    status: BOOKING_STATUS_MAP[vo.status] ?? vo.status,
    bookingDate: vo.bookingDate || vo.appointmentDate,
    timeSlot: (vo.timeStart && vo.timeEnd) ? `${vo.timeStart}-${vo.timeEnd}` : (vo.timeSlot || vo.appointmentTime || ''),
  }
}

export async function createBooking(data) {
  if (USE_MOCK) {
    return { id: Date.now(), ...data, status: 10, createdAt: new Date().toISOString() }
  }
  return request({ url: '/v1/bookings', method: 'post', data })
}

export async function getTimeSlots(storeId, date) {
  if (USE_MOCK) {
    return ['09:00-10:00', '10:00-11:00', '11:00-12:00', '14:00-15:00', '15:00-16:00']
  }
  return request({
    url: '/v1/bookings/slots',
    method: 'get',
    params: { storeId, date },
  })
}

export async function getMyBookings(params = {}) {
  if (USE_MOCK) {
    return { records: [], total: 0, page: 1, size: 20 }
  }
  const data = await request({ url: '/v1/bookings', method: 'get', params })
  if (data && data.records) {
    return { ...data, records: data.records.map(adaptBookingVO) }
  }
  if (Array.isArray(data)) {
    return { records: data.map(adaptBookingVO), total: data.length, page: 1, size: 20 }
  }
  return { records: [], total: 0, page: 1, size: 20 }
}

export async function cancelBooking(id) {
  if (USE_MOCK) return { success: true }
  return request({ url: `/v1/bookings/${id}/cancel`, method: 'put' })
}
