import { defineStore } from 'pinia'
import { ref } from 'vue'
import Decimal from 'decimal.js'
import { getOrderList, cancelOrder as apiCancelOrder } from '@/api/order'

export const useOrderStore = defineStore('order', () => {
  const orders = ref([])
  const appointments = ref([])
  const loading = ref(false)

  async function fetchOrders(params = {}) {
    loading.value = true
    try {
      const data = await getOrderList(params)
      orders.value = data?.records || data || []
    } catch {
    } finally {
      loading.value = false
    }
  }

  const transactionLog = ref(null)

  function addOrder(order) {
    orders.value.unshift(order)
  }

  function updateOrderStatus(id, status) {
    const o = orders.value.find(o => o.id === id)
    if (o) o.status = status
  }

  async function cancelOrder(id) {
    await apiCancelOrder(id)
    updateOrderStatus(id, 99)
  }

  function saveTransactionLog(txLog) {
    transactionLog.value = txLog
    localStorage.setItem('checkout_tx_log', JSON.stringify(txLog))
  }

  function loadTransactionLog() {
    const raw = localStorage.getItem('checkout_tx_log')
    if (!raw) return null
    try { return JSON.parse(raw) } catch { return null }
  }

  function clearTransactionLog() {
    transactionLog.value = null
    localStorage.removeItem('checkout_tx_log')
  }

  function calcFinalAmount(totalPrice, shippingFee, discountAmount = 0) {
    return new Decimal(totalPrice)
      .plus(shippingFee)
      .minus(discountAmount)
      .toNumber()
  }

  // 退出登录时清空订单缓存
  if (typeof window !== 'undefined') {
    window.addEventListener('auth:logout', () => {
      orders.value = []
      transactionLog.value = null
      localStorage.removeItem('checkout_tx_log')
    })
  }

  return {
    orders,
    appointments,
    loading,
    fetchOrders,
    transactionLog,
    addOrder,
    updateOrderStatus,
    cancelOrder,
    saveTransactionLog,
    loadTransactionLog,
    clearTransactionLog,
    calcFinalAmount,
  }
})
