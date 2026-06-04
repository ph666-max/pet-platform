import request from './request'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

export async function createPayment(orderId, payType = 1) {
  if (USE_MOCK) {
    return { payNo: `PAY${Date.now()}`, orderId, amount: 0, payType, status: 10 }
  }
  return request({
    url: '/v1/pay/create',
    method: 'post',
    params: { orderId, payType },
  })
}

export async function mockPay(payNo) {
  if (USE_MOCK) {
    return { payNo, status: 20, payTime: new Date().toISOString() }
  }
  return request({ url: `/v1/pay/${payNo}/mock-pay`, method: 'post' })
}

export async function getPayStatus(payNo) {
  return request({ url: `/v1/pay/${payNo}`, method: 'get' })
}
