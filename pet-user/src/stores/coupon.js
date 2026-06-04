import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getMyCoupons } from '@/api/coupon'

export const useCouponStore = defineStore('coupon', () => {
  const coupons = ref([])
  const loading = ref(false)

  async function fetchCoupons(status) {
    loading.value = true
    try {
      const data = await getMyCoupons(status)
      if (Array.isArray(data)) {
        coupons.value = data
      }
    } catch {
    } finally {
      loading.value = false
    }
  }

  function setCoupons(list) { coupons.value = list }

  function markUsed(id) {
    const c = coupons.value.find(c => c.id === id || c.userCouponId === id)
    if (c) c.used = true
  }

  return { coupons, loading, fetchCoupons, setCoupons, markUsed }
})
