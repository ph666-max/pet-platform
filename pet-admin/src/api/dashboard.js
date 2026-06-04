import request from '@/utils/request'

export function getDashboardData() {
  return request({ url: '/v1/admin/dashboard', method: 'get' })
}
