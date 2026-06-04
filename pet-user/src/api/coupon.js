import request from './request'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

const COUPON_TYPE_MAP = { 1: 'fixed', 2: 'percent', 3: 'newuser' }

function adaptCouponVO(vo) {
  return {
    id: vo.id,
    userCouponId: vo.userCouponId || null,
    code: '',
    name: vo.name,
    type: COUPON_TYPE_MAP[vo.type] || 'fixed',
    value: vo.type === 2 ? vo.amount : vo.amount,
    minAmount: vo.threshold ? Number(vo.threshold) : 0,
    validFrom: vo.startTime || '',
    validTo: vo.endTime || '',
    used: vo.status === 2,
    status: vo.status,
    total: vo.total,
    claimed: vo.claimed,
  }
}

export async function getAvailableCoupons(orderAmount) {
  if (USE_MOCK) {
    return [
      { id: 101, userCouponId: null, code: 'VIP100', name: 'VIP满减券', type: 'fixed', value: 100, minAmount: 500, validFrom: '2026-01-01', validTo: '2026-12-31', used: false, status: 1 },
      { id: 102, userCouponId: null, code: 'FOOD15', name: '主粮85折', type: 'percent', value: 85, minAmount: 200, validFrom: '2026-01-01', validTo: '2026-12-31', used: false, status: 1 },
    ]
  }
  const data = await request({
    url: '/v1/coupons',
    method: 'get',
    params: orderAmount ? { orderAmount } : {},
  })
  return (data || []).map(adaptCouponVO)
}

export async function getMyCoupons(status) {
  if (USE_MOCK) {
    return [
      { id: 1, userCouponId: 1001, code: 'NEW50', name: '新人专享券', type: 'fixed', value: 50, minAmount: 200, validFrom: '2026-01-01', validTo: '2026-12-31', used: false, status: 1 },
      { id: 2, userCouponId: 1002, code: 'PET10', name: '宠物用品9折券', type: 'percent', value: 90, minAmount: 100, validFrom: '2026-01-01', validTo: '2026-12-31', used: false, status: 1 },
    ]
  }
  const data = await request({
    url: '/v1/coupons/mine',
    method: 'get',
    params: status ? { status } : {},
  })
  return (data || []).map(adaptCouponVO)
}

export async function claimCoupon(id) {
  return request({ url: `/v1/coupons/${id}/claim`, method: 'post' })
}
