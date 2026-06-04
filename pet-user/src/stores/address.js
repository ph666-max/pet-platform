import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getAddresses, createAddress, updateAddress, deleteAddress, setDefaultAddress } from '@/api/address'

export const useAddressStore = defineStore('address', () => {
  const addresses = ref([])
  const loading = ref(false)

  async function fetchAddresses() {
    loading.value = true
    try {
      const data = await getAddresses()
      addresses.value = Array.isArray(data) ? data : []
    } catch {
    } finally {
      loading.value = false
    }
  }

  async function addAddress(addr) {
    try {
      const result = await createAddress(addr)
      if (addr.isDefault) addresses.value.forEach(a => a.isDefault = false)
      addresses.value.push(result || addr)
    } catch {
      if (addr.isDefault) addresses.value.forEach(a => a.isDefault = false)
      addresses.value.push({ ...addr, id: Date.now() })
    }
  }

  async function editAddress(id, data) {
    try {
      await updateAddress(id, data)
      const a = addresses.value.find(a => a.id === id)
      if (a) Object.assign(a, data)
    } catch {
      const a = addresses.value.find(a => a.id === id)
      if (a) Object.assign(a, data)
    }
  }

  async function removeAddress(id) {
    try {
      await deleteAddress(id)
    } catch {
    }
    addresses.value = addresses.value.filter(a => a.id !== id)
  }

  async function setDefault(id) {
    try {
      await setDefaultAddress(id)
    } catch {
    }
    addresses.value.forEach(a => a.isDefault = a.id === id)
  }

  return { addresses, loading, fetchAddresses, addAddress, editAddress, removeAddress, setDefault }
})
