import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createOrder } from '@/api/order'
import { createPayment, mockPay as mockPayApi, getPayStatus } from '@/api/payment'
import { useCartStore } from '@/stores/cart'
import { useOrderStore } from '@/stores/order'
import { useCouponStore } from '@/stores/coupon'

const TX_LOG_KEY = 'checkout_tx_log'

export function useCheckoutPayment({ isBuyNow = false } = {}) {
  const cartStore = useCartStore()
  const orderStore = useOrderStore()
  const couponStore = useCouponStore()

  const submitting = ref(false)
  const paying = ref(false)
  const currentPayNo = ref(null)

  async function submitOrder({
    addressId, userCouponId,
    note = '',
    productId, skuId, quantity,
  }) {
    if (submitting.value) return { success: false, message: '请勿重复提交' }
    submitting.value = true

    // 构建订单请求参数
    let orderParams
    if (isBuyNow && productId) {
      // 立即购买模式
      orderParams = {
        addressId,
        userCouponId: userCouponId || undefined,
        remark: note || undefined,
        productId,
        skuId: skuId || undefined,
        quantity: quantity || 1,
      }
    } else {
      // 购物车模式
      const cartItemIds = cartStore.getCheckedCartItemIds()
      if (!cartItemIds.length) {
        ElMessage.error('请选择要结算的商品')
        submitting.value = false
        return { success: false, message: '购物车为空' }
      }
      orderParams = {
        addressId,
        userCouponId: userCouponId || undefined,
        remark: note || undefined,
        cartItemIds,
      }
    }

    const txLog = {
      txId: `tx-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
      snapshot: { ...orderParams },
      steps: {
        createOrder: { status: 'pending' },
        useCoupon: { status: 'pending' },
        clearCart: { status: 'pending' },
        pay: { status: 'pending' },
      },
      createdAt: Date.now(),
    }

    try {
      orderStore.saveTransactionLog(txLog)

      const orderResult = await createOrder(orderParams)

      txLog.steps.createOrder = { status: 'done', data: orderResult }
      orderStore.saveTransactionLog(txLog)
      orderStore.addOrder(orderResult)
    } catch (e) {
      txLog.steps.createOrder = { status: 'failed' }
      if (e.code === 3005) {
        ElMessage.error('商品价格已变动，请重新结算')
      } else if (e.code === 3006) {
        ElMessage.error('购物车已变动，请重新结算')
        await cartStore.fetchCart()
      } else {
        ElMessage.error('订单创建失败，请重试')
      }
      submitting.value = false
      return { success: false, message: e.message || '订单创建失败' }
    }

    if (userCouponId) {
      try {
        couponStore.markUsed(userCouponId)
        txLog.steps.useCoupon = { status: 'done', data: { userCouponId } }
        orderStore.saveTransactionLog(txLog)
      } catch {
        txLog.steps.useCoupon = { status: 'failed' }
        ElMessage.error('优惠券使用失败')
        await rollback(txLog, 'useCoupon')
        submitting.value = false
        return { success: false, message: '优惠券使用失败' }
      }
    } else {
      txLog.steps.useCoupon = { status: 'done' }
    }

    // 购物车模式才清空购物车
    if (!isBuyNow) {
      try {
        cartStore.clearCart()
        txLog.steps.clearCart = { status: 'done' }
        orderStore.saveTransactionLog(txLog)
      } catch {
        txLog.steps.clearCart = { status: 'failed' }
        await rollback(txLog, 'clearCart')
        submitting.value = false
        return { success: false, message: '购物车清空失败' }
      }
    } else {
      txLog.steps.clearCart = { status: 'done' }
    }

    try {
      const orderId = txLog.steps.createOrder.data.id
      const payResult = await createPayment(orderId, 1)
      txLog.steps.pay = { status: 'done', data: payResult }
      orderStore.clearTransactionLog()

      submitting.value = false
      return { success: true, payNo: payResult.payNo, orderId }
    } catch {
      txLog.steps.pay = { status: 'failed' }
      ElMessage.error('支付单创建失败，订单已创建，请到订单列表中支付')
      await rollback(txLog, 'pay')
      submitting.value = false
      return { success: false, message: '支付单创建失败' }
    }
  }

  async function rollback(txLog, failedStep) {
    const done = txLog.steps

    if (done.createOrder.status === 'done' && failedStep !== 'createOrder') {
      try {
        const { cancelOrder } = await import('@/api/order')
        await cancelOrder(done.createOrder.data.id)
        orderStore.cancelOrder(done.createOrder.data.id)
      } catch {}
    }

    if (done.useCoupon.status === 'done' && failedStep !== 'useCoupon') {
      try {
        const cid = done.useCoupon.data?.userCouponId
        if (cid) {
          const c = couponStore.coupons.find(c => c.userCouponId === cid || c.id === cid)
          if (c) c.used = false
        }
      } catch {}
    }

    if (done.clearCart.status === 'done' && failedStep !== 'clearCart' && !isBuyNow) {
      await cartStore.fetchCart()
    }

    ElMessage.warning('系统已自动回滚，请重试')
  }

  async function startPolling(payNo, orderId, maxRetries = 60) {
    paying.value = true
    currentPayNo.value = payNo

    for (let i = 0; i < maxRetries; i++) {
      try {
        const result = await mockPayApi(payNo)
        if (result.status === 20) {
          paying.value = false
          // 查询实际订单状态（寄养订单支付后直接为50，零售/服务为30）
          try {
            const { getOrderDetail } = await import('@/api/order')
            const detail = await getOrderDetail(orderId)
            orderStore.updateOrderStatus(orderId, detail?.status || 50)
          } catch {
            orderStore.updateOrderStatus(orderId, 50)
          }
          return { success: true }
        }
      } catch {}

      try {
        const orderDetail = await import('@/api/order').then(m => m.getOrderDetail(orderId))
        if (orderDetail && orderDetail.status >= 20) {
          paying.value = false
          orderStore.updateOrderStatus(orderId, orderDetail.status)
          return { success: true }
        }
      } catch {}

      if (i < maxRetries - 1) {
        await new Promise(r => setTimeout(r, 3000))
      }
    }

    paying.value = false
    ElMessage.warning('支付结果同步可能有延迟，请勿重复支付，稍后在订单中查看')
    return { success: false, timeout: true }
  }

  function checkResidualLog() {
    const log = orderStore.loadTransactionLog()
    if (log) {
      ElMessage.warning('检测到未完成的订单，正在自动恢复...')
      cartStore.fetchCart()
      orderStore.clearTransactionLog()
      return true
    }
    return false
  }

  return {
    submitting,
    paying,
    currentPayNo,
    submitOrder,
    startPolling,
    checkResidualLog,
  }
}
