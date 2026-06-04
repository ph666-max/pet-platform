import { useCouponStore } from '@/stores/coupon'
import { ref, computed } from 'vue'
import Decimal from 'decimal.js'

export function useCheckoutCoupon() {
  const couponStore = useCouponStore()
  const selectedCouponId = ref(null)

  const availableCoupons = computed(() =>
    couponStore.coupons.filter(c => !c.used),
  )

  const selectedCoupon = computed(() =>
    availableCoupons.value.find(c => c.id === selectedCouponId.value) || null,
  )

  const selectedUserCouponId = computed(() =>
    selectedCoupon.value?.userCouponId || null,
  )

  function calcDiscount(totalPrice) {
    if (!selectedCoupon.value) return 0
    const tp = new Decimal(totalPrice)
    if (tp.lt(selectedCoupon.value.minAmount)) return 0

    if (selectedCoupon.value.type === 'fixed') {
      return new Decimal(selectedCoupon.value.value).toNumber()
    }
    if (selectedCoupon.value.type === 'percent') {
      return tp.times(new Decimal(1).minus(new Decimal(selectedCoupon.value.value).div(100))).toNumber()
    }
    return 0
  }

  function validate(totalPrice) {
    if (!selectedCoupon.value) return { valid: true }
    if (new Decimal(totalPrice).lt(selectedCoupon.value.minAmount)) {
      return { valid: false, message: `未满 ¥${selectedCoupon.value.minAmount}，无法使用该优惠券` }
    }
    return { valid: true }
  }

  return {
    selectedCouponId,
    selectedUserCouponId,
    availableCoupons,
    selectedCoupon,
    calcDiscount,
    validate,
  }
}
