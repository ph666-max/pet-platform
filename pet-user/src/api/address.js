import request from './request'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

function adaptAddressVO(vo) {
  return {
    ...vo,
    isDefault: vo.isDefault === 1 || vo.isDefault === true,
  }
}

function adaptAddressDTO(data) {
  return {
    ...data,
    isDefault: data.isDefault ? 1 : 0,
  }
}

export async function getAddresses() {
  if (USE_MOCK) return []
  const data = await request({ url: '/v1/addresses', method: 'get' })
  if (Array.isArray(data)) return data.map(adaptAddressVO)
  return data
}

export async function createAddress(data) {
  const result = await request({ url: '/v1/addresses', method: 'post', data: adaptAddressDTO(data) })
  return result ? adaptAddressVO(result) : result
}

export function updateAddress(id, data) {
  return request({ url: `/v1/addresses/${id}`, method: 'put', data: adaptAddressDTO(data) })
}

export function deleteAddress(id) {
  return request({ url: `/v1/addresses/${id}`, method: 'delete' })
}

export function setDefaultAddress(id) {
  return request({ url: `/v1/addresses/${id}/default`, method: 'put' })
}
