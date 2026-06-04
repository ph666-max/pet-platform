import request from '@/utils/request'

export function getEmployeeList() {
  return request({ url: '/v1/admin/employees', method: 'get' })
}

export function getEmployeeDetail(id) {
  return request({ url: `/v1/admin/employees/${id}`, method: 'get' })
}
