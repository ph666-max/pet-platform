import { useCartStore } from '@/stores/cart'
import { useAuthStore } from '@/stores/auth'
import { useUIStore } from '@/stores/ui'
import { useRouter } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'

export function useCart() {
  const cartStore = useCartStore()
  const authStore = useAuthStore()
  const uiStore = useUIStore()
  const router = useRouter()

  function handleCheckout() {
    if (!authStore.isLoggedIn) {
      uiStore.openLogin()
      return
    }
    if (cartStore.items.length === 0) {
      ElMessage.warning('购物车是空的')
      return
    }
    router.push('/checkout')
  }

  async function handleClear() {
    try {
      await ElMessageBox.confirm('确定要清空购物车吗？', '提示', { type: 'warning' })
      await cartStore.clearCart()
      ElMessage.success('购物车已清空')
    } catch { /* 取消 */ }
  }

  return {
    handleCheckout,
    handleClear,
  }
}
