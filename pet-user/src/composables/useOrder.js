import { ref, computed } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useOrderStore } from '@/stores/order'
import { useCartStore } from '@/stores/cart'
import { useRouter } from 'vue-router'
import { ORDER_STATUS_MAP, ORDER_TRANSITIONS, canTransition } from '@/utils/constants'

export function useOrder() {
  const orderStore = useOrderStore()
  const cartStore = useCartStore()
  const router = useRouter()

  const activeTab = ref('all')

  // 状态 Tab 列表
  const tabs = [
    { key: 'all', label: '全部' },
    { key: '10', label: '待支付' },
    { key: '20', label: '待发货/待到店' },
    { key: '30', label: '运输中/服务中' },
    { key: '40', label: '待评价' },
    { key: '50', label: '已完成' },
    { key: '99', label: '已取消' },
  ]

  // 过滤
  const filteredOrders = computed(() => {
    if (activeTab.value === 'all') return orderStore.orders
    return orderStore.orders.filter(o => String(o.status) === activeTab.value)
  })

  function getStatusLabel(status) {
    return ORDER_STATUS_MAP[status] || `状态${status}`
  }

  function getStatusType(status) {
    if (status === 10) return 'warning'
    if (status === 99) return 'info'
    if (status === 50) return 'success'
    if (status === 30) return ''
    return ''
  }

  /**
   * 根据订单类型+状态返回可用操作按钮
   * 必须通过 canTransition() 校验
   */
  function getActions(order) {
    const actions = []
    const type = order.type || 1
    const status = order.status

    // 去支付 — status=10（待支付）所有订单类型都可以支付
    if (status === 10) {
      actions.push({ key: 'pay', label: '去支付', type: 'primary' })
    }
    // 取消 — status=10 或 20 可转 99
    if (canTransition(type, status, 99)) {
      actions.push({ key: 'cancel', label: '取消订单', type: 'default' })
    }
    // 申请退款 — status=20/30 可转 98（已发货/服务中无法直接取消，走退款流程）
    if (canTransition(type, status, 98)) {
      actions.push({ key: 'refund', label: '申请退款', type: 'danger' })
    }
    // 去评价 — status=40 可转 50
    if (status === 40 && canTransition(type, status, 50)) {
      actions.push({ key: 'review', label: '去评价', type: 'primary' })
    }
    // 再次购买
    if (status === 50) {
      actions.push({ key: 'repurchase', label: '再次购买', type: 'default' })
    }
    // 查看进度 — 服务中/运输中
    if (status === 30) {
      actions.push({ key: 'view', label: '查看进度', type: 'default' })
    }

    return actions
  }

  async function handleCancel(orderId) {
    try {
      await ElMessageBox.confirm('确定要取消此订单吗？', '提示', { type: 'warning' })
      orderStore.cancelOrder(orderId)
      ElMessage.success('订单已取消')
    } catch { /* 取消 */ }
  }

  function handlePay(orderId) {
    router.push(`/pay?orderId=${orderId}`)
  }

  function handleRepurchase(order) {
    if (order.items) {
      order.items.forEach(it => {
        cartStore.addItem({
          id: it.productId || it.id,
          name: it.productName || it.name,
          price: it.price,
          mainImage: it.productImage || it.image || '',
        }, it.quantity || 1)
      })
    }
    router.push('/checkout')
  }

  function handleAction(order, actionKey) {
    switch (actionKey) {
      case 'pay': handlePay(order.id); break
      case 'cancel': handleCancel(order.id); break
      case 'repurchase': handleRepurchase(order); break
      case 'refund': router.push(`/orders/${order.id}/refund`); break
      case 'review': router.push(`/review?orderId=${order.id}`); break
      case 'view': router.push(`/orders/${order.id}`); break
    }
  }

  return {
    activeTab,
    tabs,
    filteredOrders,
    getStatusLabel,
    getStatusType,
    getActions,
    handleAction,
  }
}
