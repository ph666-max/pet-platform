import { useAddressStore } from '@/stores/address'
import { ref, computed } from 'vue'

export function useCheckoutAddress() {
  const addressStore = useAddressStore()
  const selectedAddressId = ref(null)

  const selectedAddress = computed(() =>
    addressStore.addresses.find(a => a.id === selectedAddressId.value) || null,
  )

  const defaultAddress = computed(() =>
    addressStore.addresses.find(a => a.isDefault) || addressStore.addresses[0] || null,
  )

  function validate() {
    if (!selectedAddressId.value && !defaultAddress.value) {
      return { valid: false, message: '请先添加收货地址' }
    }
    return { valid: true }
  }

  function getAddressId() {
    return selectedAddressId.value || defaultAddress.value?.id || null
  }

  return {
    selectedAddressId,
    selectedAddress,
    defaultAddress,
    validate,
    getAddressId,
  }
}
