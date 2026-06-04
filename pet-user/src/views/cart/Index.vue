<template>
  <div class="cart-page">
    <div class="cart-header">
      <h1>购物车</h1>
      <span class="item-count">共 {{ cartStore.totalItems }} 件商品</span>
      <el-button v-if="cartStore.items.length > 0" link type="danger" @click="handleClear">
        清空购物车
      </el-button>
    </div>

    <div v-if="cartStore.items.length === 0" class="state-box">
      <el-empty description="购物车是空的">
        <el-button type="primary" @click="$router.push('/products')">去逛逛</el-button>
      </el-empty>
    </div>

    <template v-else>
      <el-table :data="cartStore.items" style="width:100%" class="cart-table">
        <el-table-column width="50" align="center">
          <template #header>
            <el-checkbox :model-value="cartStore.allChecked" @change="(v) => cartStore.toggleAllCheck(v)" />
          </template>
          <template #default="{ row }">
            <el-checkbox :model-value="row.checked" @change="() => cartStore.toggleCheck(row.productId)" />
          </template>
        </el-table-column>

        <el-table-column label="商品" min-width="300">
          <template #default="{ row }">
            <div class="product-cell" @click="$router.push(`/products/${row.productId}`)">
              <el-image
                :src="row.product.image || row.product.images?.[0]"
                fit="cover"
                lazy
                style="width:80px;height:80px;border-radius:4px;flex-shrink:0"
              />
              <div class="product-info">
                <p class="p-name">{{ row.product.name }}</p>
                <p v-if="row.product.specs" class="p-specs">{{ row.product.specs }}</p>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="单价" width="120" align="center">
          <template #default="{ row }">
            <span class="price">¥{{ row.product.price?.toFixed(2) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="数量" width="150" align="center">
          <template #default="{ row }">
            <el-input-number
              :model-value="row.quantity"
              :min="1"
              :max="999"
              size="small"
              @change="(v) => cartStore.updateQuantity(row.productId, v)"
            />
          </template>
        </el-table-column>

        <el-table-column label="小计" width="120" align="center">
          <template #default="{ row }">
            <span class="subtotal">¥{{ row.subtotal?.toFixed(2) || (row.product.price * row.quantity).toFixed(2) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="80" align="center">
          <template #default="{ row }">
            <el-button link type="danger" @click="handleRemove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="checkout-bar">
        <div class="checkout-summary">
          <div class="line">
            <span>已选 {{ cartStore.checkedItems.length }} 件，商品总价</span>
            <span v-if="cartStore.totalPrice > 0">¥{{ cartStore.totalPrice.toFixed(2) }}</span>
          </div>
          <div class="line">
            <span>运费</span>
            <span v-if="cartStore.shippingFee === 0" class="free-shipping">免运费</span>
            <span v-else>¥{{ cartStore.shippingFee.toFixed(2) }}</span>
          </div>
          <div v-if="cartStore.totalPrice < 99 && cartStore.totalPrice > 0" class="shipping-hint">
            还差 ¥{{ (99 - cartStore.totalPrice).toFixed(2) }} 即可免运费
          </div>
          <div class="line total-line">
            <span>应付总额</span>
            <span class="final-price">¥{{ cartStore.finalPrice.toFixed(2) }}</span>
          </div>
        </div>
        <el-button type="primary" size="large" :disabled="cartStore.checkedItems.length === 0" @click="handleCheckout">
          去结算
        </el-button>
      </div>
    </template>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { ElMessageBox } from 'element-plus'
import { useCartStore } from '@/stores/cart'
import { useCart } from '@/composables/useCart'

const cartStore = useCartStore()
const { handleCheckout, handleClear } = useCart()

onMounted(() => {
  cartStore.fetchCart()
})

async function handleRemove(row) {
  try {
    await ElMessageBox.confirm('确定要移除此商品吗？', '提示', { type: 'warning' })
    await cartStore.removeItem(row.productId, row.id)
  } catch {}
}
</script>

<style scoped>
.cart-page { max-width: var(--content-max-width); margin: 0 auto; padding: 24px 16px 40px; }
.cart-header { display: flex; align-items: baseline; gap: 16px; margin-bottom: 24px; }
.cart-header h1 { font-size: 24px; font-weight: 700; margin: 0; }
.item-count { color: var(--text-secondary); font-size: var(--el-font-size-base); }
.cart-header .el-button { margin-left: auto; }
.state-box { padding: 80px 0; }
.cart-table { margin-bottom: 24px; }
.product-cell { display: flex; gap: 12px; align-items: center; cursor: pointer; }
.product-info { min-width: 0; }
.p-name { margin: 0 0 4px; font-weight: 500; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.p-specs { margin: 0; color: var(--text-placeholder); font-size: var(--el-font-size-small); }
.price { color: var(--text-primary); }
.subtotal { font-weight: 600; color: var(--color-price); }
.checkout-bar {
  display: flex; align-items: center; justify-content: space-between;
  padding: 20px 24px; background: #fff; border-radius: 8px;
  box-shadow: var(--shadow-sm); position: sticky; bottom: 16px;
}
.checkout-summary { flex: 1; margin-right: 32px; }
.line { display: flex; justify-content: space-between; margin-bottom: 8px; max-width: 320px; }
.total-line { margin-top: 12px; padding-top: 12px; border-top: 1px solid var(--border-color); }
.final-price { font-size: 22px; font-weight: 700; color: var(--color-price); }
.free-shipping { color: #67C23A; }
.shipping-hint { color: var(--text-placeholder); font-size: var(--el-font-size-small); margin-bottom: 8px; }
</style>
