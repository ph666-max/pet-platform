import request from '@/utils/request'

export function getFinanceReport(params) {
  return request({ url: '/v1/admin/finance/overview', method: 'get', params })
}

export function exportFinanceReport(params) {
  return request({ url: '/v1/admin/reports/orders', method: 'get', params, responseType: 'blob' })
}
