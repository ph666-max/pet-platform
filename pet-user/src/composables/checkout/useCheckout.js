import { computed } from 'vue'
import { useCheckoutCart } from './useCheckoutCart'
import { useCheckoutAddress } from './useCheckoutAddress'
import { useCheckoutCoupon } from './useCheckoutCoupon'
import { useCheckoutPayment } from './useCheckoutPayment'

export function useCheckout({ isBuyNow = false, buyNowProduct, buyNowQty, displayTotalPrice, displayShippingFee } = {}) {
  const cartChecker = useCheckoutCart()
  const address = useCheckoutAddress()
  const coupon = useCheckoutCoupon()
  const payment = useCheckoutPayment({ isBuyNow })

  const discountAmount = computed(() =>
    coupon.calcDiscount(displayTotalPrice?.value ?? 0),
  )

  const finalAmount = computed(() =>
    (displayTotalPrice?.value ?? 0) + (displayShippingFee?.value ?? 0) - discountAmount.value,
  )

  const canSubmit = computed(() => {
    // 立即购买模式跳过购物车校验
    if (!isBuyNow && !cartChecker.validate().valid) return false
    // 立即购买模式需要商品已加载
    if (isBuyNow && !buyNowProduct?.value) return false
    if (!address.validate().valid) return false
    if (!coupon.validate(displayTotalPrice?.value ?? 0).valid) return false
    if (payment.submitting.value) return false
    return true
  })

  return {
    cartChecker,
    address,
    coupon,
    payment,
    discountAmount,
    finalAmount,
    canSubmit,
  }
}
