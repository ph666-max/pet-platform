import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import Decimal from 'decimal.js'
import { ElMessage } from 'element-plus'
import eventBus from '@/utils/eventBus'
import { getCart, addToCart as apiAdd, updateCartQuantity as apiUpdateQty, removeCartItem as apiRemove, toggleCartCheck as apiToggleCheck, checkAllCart as apiCheckAll, clearCartAPI } from '@/api/cart'

export const useCartStore = defineStore('cart', () => {
  const items = ref([])
  const loading = ref(false)

  const checkedItems = computed(() => items.value.filter(it => it.checked))

  const totalItems = computed(() =>
    checkedItems.value.reduce((sum, it) => sum + it.quantity, 0),
  )

  const totalPrice = computed(() =>
    checkedItems.value
      .reduce((acc, it) => acc.plus(new Decimal(it.product.price).times(it.quantity)), new Decimal(0))
      .toNumber(),
  )

  const shippingFee = computed(() => (totalPrice.value >= 99 ? 0 : 10))

  const finalPrice = computed(() =>
    new Decimal(totalPrice.value).plus(shippingFee.value).toNumber(),
  )

  const allChecked = computed(() =>
    items.value.length > 0 && items.value.every(it => it.checked),
  )

  // 后端为唯一数据源，不在前端缓存
  async function fetchCart() {
    loading.value = true
    try {
      const data = await getCart()
      items.value = Array.isArray(data) ? data : []
    } catch {
      items.value = []
      ElMessage.error('购物车加载失败，请刷新重试')
    } finally {
      loading.value = false
    }
  }

  async function addItem(product, quantity = 1) {
    const exist = items.value.find(it => it.productId === product.id)
    const snapshot = exist ? { ...exist, quantity: exist.quantity } : null

    if (exist) {
      exist.quantity += quantity
      exist.checked = true
    } else {
      items.value.push({
        id: `temp-${Date.now()}`,
        productId: product.id,
        product: {
          id: product.id,
          name: product.name,
          image: product.mainImage || product.image || '',
          price: Number(product.price),
          specs: '',
        },
        quantity,
        subtotal: Number(product.price) * quantity,
        checked: true,
      })
    }

    try {
      await apiAdd(product.id, quantity)
      await fetchCart()
    } catch {
      if (snapshot) {
        Object.assign(exist, snapshot)
      } else {
        items.value = items.value.filter(it => it.productId !== product.id)
      }
      throw new Error('加入购物车失败')
    }
  }

  async function updateQuantity(productId, qty) {
    const item = items.value.find(it => it.productId === productId)
    if (!item) return

    if (qty <= 0) {
      return removeItem(productId, item.id)
    }

    const oldQty = item.quantity
    const oldSubtotal = item.subtotal
    item.quantity = Math.min(qty, 999)
    item.subtotal = new Decimal(item.product.price).times(item.quantity).toNumber()

    try {
      await apiUpdateQty(item.id, item.quantity)
    } catch {
      item.quantity = oldQty
      item.subtotal = oldSubtotal
    }
  }

  async function removeItem(productId, cartItemId) {
    const idx = items.value.findIndex(it => it.productId === productId)
    if (idx === -1) return

    const removed = items.value.splice(idx, 1)[0]

    try {
      await apiRemove(cartItemId || removed.id)
    } catch {
      // API 失败，恢复数据
      items.value.splice(idx, 0, removed)
    }
  }

  async function toggleCheck(productId) {
    const item = items.value.find(it => it.productId === productId)
    if (!item) return

    const oldChecked = item.checked
    item.checked = !item.checked

    try {
      await apiToggleCheck(item.id, item.checked ? 1 : 0)
    } catch {
      item.checked = oldChecked
    }
  }

  async function toggleAllCheck(checked) {
    const oldStates = items.value.map(it => ({ productId: it.productId, checked: it.checked }))
    items.value.forEach(it => { it.checked = checked })

    try {
      await apiCheckAll(checked)
    } catch {
      oldStates.forEach(({ productId, checked: oldChecked }) => {
        const item = items.value.find(it => it.productId === productId)
        if (item) item.checked = oldChecked
      })
    }
  }

  // 先调后端清空，再清本地
  async function clearCart() {
    try {
      await clearCartAPI()
    } catch {
      // API 失败也清本地，避免用户困惑
    }
    items.value = []
  }

  function getCheckedCartItemIds() {
    return checkedItems.value.map(it => it.id).filter(id => id != null)
  }

  eventBus.on('cart:add', ({ product, quantity }) => {
    addItem(product, quantity ?? 1)
  })

  // 退出登录时清空本地数据（后端数据保留，下次登录 fetchCart 拉取）
  if (typeof window !== 'undefined') {
    window.addEventListener('auth:logout', () => { items.value = [] })
  }

  return {
    items,
    loading,
    checkedItems,
    totalItems,
    totalPrice,
    shippingFee,
    finalPrice,
    allChecked,
    fetchCart,
    addItem,
    removeItem,
    updateQuantity,
    toggleCheck,
    toggleAllCheck,
    clearCart,
    getCheckedCartItemIds,
  }
})
