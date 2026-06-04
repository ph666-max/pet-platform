import request from '@/utils/request'

export function getTodaySchedules() {
  return request({ url: '/v1/employee/schedules/today', method: 'get' })
}

export function requestLeave(data) {
  return request({ url: '/v1/employee/schedules/leave', method: 'post', data })
}
