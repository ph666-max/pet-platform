import request from '@/utils/request'

export function getCouponList() {
  return request({ url: '/v1/admin/coupons', method: 'get' })
}

export function createCoupon(data) {
  return request({ url: '/v1/admin/coupons', method: 'post', data })
}
