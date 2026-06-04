import request from '@/utils/request'

export function getTodayBookings() {
  return request({ url: '/v1/bookings/today', method: 'get' })
}

export function getBookingList(params) {
  return request({ url: '/v1/bookings/list', method: 'get', params })
}

export function checkinBooking(id) {
  return request({ url: `/v1/bookings/${id}/checkin`, method: 'post' })
}

export function completeBooking(id, data) {
  return request({ url: `/v1/bookings/${id}/complete`, method: 'post', data })
}
