import { useCartStore } from '@/stores/cart'

export function useCheckoutCart() {
  const cartStore = useCartStore()

  function validate() {
    if (cartStore.items.length === 0) {
      return { valid: false, message: '购物车是空的' }
    }
    if (cartStore.checkedItems.length === 0) {
      return { valid: false, message: '请至少选择一件商品' }
    }
    const outOfStock = cartStore.checkedItems.find(it => it.product.stock != null && it.quantity > it.product.stock)
    if (outOfStock) {
      return { valid: false, message: `"${outOfStock.product.name}"库存不足` }
    }
    return { valid: true }
  }

  function getSnapshot() {
    return cartStore.items.map(it => ({
      id: it.id,
      productId: it.productId,
      product: { ...it.product },
      quantity: it.quantity,
    }))
  }

  return { validate, getSnapshot }
}
