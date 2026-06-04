import { computed } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useOrderStore } from '@/stores/order'
import { usePetStore } from '@/stores/pet'
import { useAddressStore } from '@/stores/address'
import { useCouponStore } from '@/stores/coupon'

export function useProfile() {
  const authStore = useAuthStore()
  const orderStore = useOrderStore()
  const petStore = usePetStore()
  const addressStore = useAddressStore()
  const couponStore = useCouponStore()

  // 数据卡片统计 — 从各 Store 读取，Store 未初始化时 fallback 到 0
  const stats = computed(() => ({
    petCount: petStore.pets?.length ?? 0,
    addressCount: addressStore.addresses?.length ?? 0,
    orderCount: orderStore.orders?.length ?? 0,
    couponCount: couponStore.coupons?.filter(c => !c.used).length ?? 0,
  }))

  // 订单快速入口角标
  const pendingOrders = computed(() =>
    orderStore.orders?.filter(o => o.status === 10 || o.status === 'pending_payment').length ?? 0,
  )
  const shippingOrders = computed(() =>
    orderStore.orders?.filter(o => o.status === 30 || o.status === 'in_transit_or_service').length ?? 0,
  )
  const reviewOrders = computed(() =>
    orderStore.orders?.filter(o => o.status === 40 || o.status === 'pending_review').length ?? 0,
  )

  return {
    stats,
    pendingOrders,
    shippingOrders,
    reviewOrders,
  }
}
