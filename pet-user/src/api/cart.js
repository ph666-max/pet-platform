import request from './request'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

function adaptCartItemVO(vo) {
  return {
    id: vo.id,
    productId: vo.productId,
    skuId: vo.skuId || null,
    product: {
      id: vo.productId,
      name: vo.productName,
      image: vo.productImage,
      price: Number(vo.price),
      specs: vo.skuSpecs || '',
    },
    quantity: vo.quantity,
    subtotal: Number(vo.subtotal || 0),
    checked: vo.checked === 1,
  }
}

export async function getCart() {
  if (USE_MOCK) {
    return { items: [], totalAmount: 0 }
  }
  const data = await request({ url: '/v1/cart', method: 'get' })
  return (data || []).map(adaptCartItemVO)
}

export async function addToCart(productId, quantity = 1, skuId) {
  if (USE_MOCK) return { success: true }
  return request({
    url: '/v1/cart',
    method: 'post',
    data: { productId, quantity, skuId: skuId || null },
  })
}

export async function updateCartItem(id, body) {
  if (USE_MOCK) return { success: true }
  return request({
    url: `/v1/cart/${id}`,
    method: 'put',
    data: body,
  })
}

export async function updateCartQuantity(id, quantity) {
  return updateCartItem(id, { quantity })
}

export async function toggleCartCheck(id, checked) {
  return updateCartItem(id, { checked: checked ? 1 : 0 })
}

export async function checkAllCart(checked = true) {
  if (USE_MOCK) return { success: true }
  return request({
    url: '/v1/cart/check-all',
    method: 'put',
    data: { checked: checked ? 1 : 0 },
  })
}

export async function removeCartItem(id) {
  if (USE_MOCK) return { success: true }
  return request({ url: `/v1/cart/${id}`, method: 'delete' })
}

export async function clearCartAPI() {
  if (USE_MOCK) return { success: true }
  return request({ url: '/v1/cart/all', method: 'delete' })
}

export async function getCheckout() {
  if (USE_MOCK) {
    return { items: [], totalAmount: 0, freightAmount: 0, payAmount: 0 }
  }
  return request({ url: '/v1/cart/checkout', method: 'get' })
}
