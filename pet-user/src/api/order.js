import request from './request'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

function parseAddressSnapshot(raw) {
  if (!raw) return { name: '', phone: '', full: '' }
  if (typeof raw === 'object') {
    return {
      name: raw.name || raw.consignee || '',
      phone: raw.phone || raw.mobile || '',
      full: [raw.province, raw.city, raw.district, raw.detail].filter(Boolean).join(' '),
    }
  }
  try {
    const addr = JSON.parse(raw)
    return {
      name: addr.name || addr.consignee || '',
      phone: addr.phone || addr.mobile || '',
      full: [addr.province, addr.city, addr.district, addr.detail].filter(Boolean).join(' '),
    }
  } catch {
    return { name: '', phone: '', full: String(raw) }
  }
}

function adaptOrderVO(vo) {
  const address = parseAddressSnapshot(vo.addressSnapshot)
  return {
    ...vo,
    addressSnapshot: vo.addressSnapshot,
    address,
    totalAmount: Number(vo.totalAmount || 0),
    payAmount: Number(vo.payAmount || 0),
    freightAmount: Number(vo.freightAmount || 0),
    discountAmount: Number(vo.discountAmount || 0),
    items: (vo.items || []).map(it => ({
      ...it,
      productImage: it.productImage || it.picUrl || '',
      price: Number(it.price || 0),
      subtotal: Number(it.subtotal || 0),
    })),
  }
}

export async function createOrder(data) {
  if (USE_MOCK) {
    return {
      id: Date.now(),
      orderNo: `ORD${Date.now()}`,
      status: 10,
      payAmount: 0,
      createdAt: new Date().toISOString(),
    }
  }
  return request({ url: '/v1/orders', method: 'post', data })
}

export async function cancelOrder(id) {
  if (USE_MOCK) return { success: true }
  return request({ url: `/v1/orders/${id}/cancel`, method: 'put' })
}

export async function getOrderList(params = {}) {
  if (USE_MOCK) {
    return { records: [], total: 0, page: 1, size: 20 }
  }
  const data = await request({ url: '/v1/orders', method: 'get', params })
  if (data && data.records) {
    return { ...data, records: data.records.map(adaptOrderVO) }
  }
  if (Array.isArray(data)) {
    return { records: data.map(adaptOrderVO), total: data.length, page: 1, size: 20 }
  }
  return { records: [], total: 0, page: 1, size: 20 }
}

export async function getOrderDetail(id) {
  if (USE_MOCK) return null
  const data = await request({ url: `/v1/orders/${id}`, method: 'get' })
  return data ? adaptOrderVO(data) : null
}

export { parseAddressSnapshot, adaptOrderVO }
