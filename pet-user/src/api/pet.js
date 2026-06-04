import request from './request'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

function adaptPetVO(vo) {
  let vaccineList = []
  if (vo.vaccineHistory) {
    if (typeof vo.vaccineHistory === 'string') {
      try { vaccineList = JSON.parse(vo.vaccineHistory) } catch { vaccineList = [] }
    } else if (Array.isArray(vo.vaccineHistory)) {
      vaccineList = vo.vaccineHistory
    }
  }
  return {
    ...vo,
    gender: vo.gender,
    age: vo.birthday ? Math.floor((Date.now() - new Date(vo.birthday).getTime()) / (365.25 * 24 * 3600 * 1000)) : 0,
    allergies: vo.allergyHistory ? vo.allergyHistory.split(/[,，]/).filter(Boolean) : [],
    vaccineHistory: vaccineList,
  }
}

export async function getMyPets() {
  if (USE_MOCK) return []
  const data = await request({ url: '/v1/pets', method: 'get' })
  if (Array.isArray(data)) return data.map(adaptPetVO)
  return []
}

export function createPet(data) {
  return request({ url: '/v1/pets', method: 'post', data })
}

export function updatePet(id, data) {
  return request({ url: `/v1/pets/${id}`, method: 'put', data })
}

export function deletePet(id) {
  return request({ url: `/v1/pets/${id}`, method: 'delete' })
}
