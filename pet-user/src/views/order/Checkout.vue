<template>
  <div class="checkout-page">
    <h1 class="page-title">确认订单</h1>

    <!-- 空状态：购物车模式且无商品（加载完成后才显示） -->
    <div v-if="!isBuyNow && !cartStore.loading && cartStore.items.length === 0" class="state-box">
      <el-empty description="购物车是空的">
        <el-button type="primary" @click="$router.push('/products')">去逛逛</el-button>
      </el-empty>
    </div>

    <!-- 购物车加载中 -->
    <div v-else-if="!isBuyNow && cartStore.loading" class="state-box">
      <el-skeleton :rows="5" animated />
    </div>

    <!-- 空状态：立即购买模式加载失败 -->
    <div v-else-if="isBuyNow && !buyNowProduct && !buyNowLoading" class="state-box">
      <el-empty description="商品不存在或已下架">
        <el-button type="primary" @click="$router.push('/products')">去逛逛</el-button>
      </el-empty>
    </div>

    <!-- 加载中 -->
    <div v-else-if="isBuyNow && buyNowLoading" class="state-box">
      <el-skeleton :rows="5" animated />
    </div>

    <template v-else>
      <el-row :gutter="24">
        <el-col :span="16">
          <!-- 收货地址 -->
          <el-card class="section">
            <template #header><h3>收货地址</h3></template>
            <template v-if="addressStore.addresses.length === 0">
              <el-empty description="请先添加收货地址" :image-size="60">
                <el-button size="small" @click="$router.push('/profile/addresses')">添加地址</el-button>
              </el-empty>
            </template>
            <el-radio-group v-else v-model="address.selectedAddressId" class="address-list">
              <el-card
                v-for="addr in addressStore.addresses"
                :key="addr.id"
                shadow="never"
                class="addr-card"
                :class="{ active: (address.selectedAddressId || address.defaultAddress?.id) === addr.id }"
              >
                <el-radio :value="addr.id" style="display:none" />
                <div class="addr-content" @click="address.selectedAddressId = addr.id">
                  <div class="addr-top">
                    <strong>{{ addr.name }}</strong>
                    <span class="addr-phone">{{ addr.phone }}</span>
                    <el-tag v-if="addr.isDefault" size="small" type="primary">默认</el-tag>
                  </div>
                  <p class="addr-detail">{{ addr.province }} {{ addr.city }} {{ addr.district }} {{ addr.detail }}</p>
                </div>
              </el-card>
            </el-radio-group>
          </el-card>

          <!-- 订单明细 -->
          <el-card class="section">
            <template #header>
              <div class="items-header">
                <h3>商品明细</h3>
                <el-checkbox
                  v-if="!isBuyNow"
                  :model-value="cartStore.allChecked"
                  @change="cartStore.toggleAllCheck"
                >全选</el-checkbox>
              </div>
            </template>
            <!-- 立即购买模式：单商品 -->
            <template v-if="isBuyNow && buyNowProduct">
              <div class="order-item">
                <el-image :src="buyNowProduct.mainImage || buyNowProduct.images?.[0]" fit="cover" lazy style="width:64px;height:64px;border-radius:4px" />
                <div class="item-info">
                  <p class="item-name">{{ buyNowProduct.name }}</p>
                  <p v-if="buyNowProduct.brand" class="item-brand">{{ buyNowProduct.brand }}</p>
                </div>
                <span class="item-price">¥{{ buyNowProduct.price?.toFixed(2) }} × {{ buyNowQty }}</span>
              </div>
            </template>
            <!-- 购物车模式 -->
            <template v-else>
              <div v-for="it in cartStore.items" :key="it.id" class="order-item">
                <el-checkbox
                  :model-value="it.checked"
                  @change="cartStore.toggleCheck(it.productId)"
                />
                <el-image :src="it.product.image || it.product.images?.[0]" fit="cover" lazy style="width:64px;height:64px;border-radius:4px" />
                <div class="item-info">
                  <p class="item-name">{{ it.product.name }}</p>
                  <p v-if="it.product.specs" class="item-brand">{{ it.product.specs }}</p>
                </div>
                <el-input-number
                  :model-value="it.quantity"
                  :min="1"
                  :max="999"
                  size="small"
                  @change="(val) => cartStore.updateQuantity(it.productId, val)"
                />
                <span class="item-price">¥{{ (it.product.price * it.quantity).toFixed(2) }}</span>
              </div>
              <div v-if="cartStore.items.length === 0" class="empty-cart-hint">
                <el-empty description="购物车是空的" :image-size="60" />
              </div>
              <div v-else-if="cartStore.checkedItems.length === 0" class="empty-cart-hint">
                <el-text type="info">请至少选择一件商品</el-text>
              </div>
            </template>
          </el-card>

          <!-- 发货说明 -->
          <el-card class="section">
            <template #header><h3>发货说明</h3></template>
            <div class="shipping-info">
              <el-icon color="#67C23A"><SuccessFilled /></el-icon>
              <span>付款后 <strong>48 小时内</strong> 发货，预计 <strong>3-5 个工作日</strong> 送达</span>
            </div>
          </el-card>
        </el-col>

        <!-- 右侧汇总 -->
        <el-col :span="8">
          <el-card class="summary-card" shadow="never">
            <template #header><h3>订单汇总</h3></template>
            <div class="summary-line">
              <span>商品总价</span>
              <span>¥{{ displayTotalPrice.toFixed(2) }}</span>
            </div>
            <div class="summary-line">
              <span>运费</span>
              <span v-if="displayShippingFee === 0" class="green">免运费</span>
              <span v-else>¥{{ displayShippingFee.toFixed(2) }}</span>
            </div>
            <div v-if="discountAmount > 0" class="summary-line green">优惠券抵扣 -¥{{ discountAmount.toFixed(2) }}</div>
            <el-divider />
            <div class="summary-line total">
              <span>应付总额</span>
              <span class="final-price">¥{{ finalAmount.toFixed(2) }}</span>
            </div>
            <el-button
              type="primary"
              size="large"
              style="width:100%;margin-top:16px"
              :loading="payment.submitting.value"
              :disabled="!canSubmit"
              @click="handleSubmit"
            >
              <el-icon><Wallet /></el-icon> 提交订单
            </el-button>
          </el-card>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Wallet, SuccessFilled } from '@element-plus/icons-vue'
import { useCartStore } from '@/stores/cart'
import { useAddressStore } from '@/stores/address'
import { useCheckout } from '@/composables/checkout/useCheckout'
import { getProductDetail } from '@/api/product'
import Decimal from 'decimal.js'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const addressStore = useAddressStore()

// 立即购买模式检测
const isBuyNow = computed(() => route.query.buyNow === '1')
const buyNowProductId = computed(() => route.query.productId)
const buyNowQty = computed(() => Number(route.query.quantity) || 1)

const buyNowProduct = ref(null)
const buyNowLoading = ref(false)

// 计算显示用的价格
const displayTotalPrice = computed(() => {
  if (isBuyNow.value && buyNowProduct.value) {
    return new Decimal(buyNowProduct.value.price).times(buyNowQty.value).toNumber()
  }
  return cartStore.totalPrice
})

const displayShippingFee = computed(() => {
  return displayTotalPrice.value >= 99 ? 0 : 10
})

const { address, coupon, payment, discountAmount, finalAmount, canSubmit } = useCheckout({
  isBuyNow: isBuyNow.value,
  buyNowProduct,
  buyNowQty,
  displayTotalPrice,
  displayShippingFee,
})

async function handleSubmit() {
  const result = await payment.submitOrder({
    addressId: address.getAddressId(),
    userCouponId: coupon.selectedUserCouponId.value,
    note: '',
    // 立即购买模式额外参数
    productId: isBuyNow.value ? buyNowProductId.value : undefined,
    skuId: isBuyNow.value ? (buyNowProduct.value?.skuId || route.query.skuId) : undefined,
    quantity: isBuyNow.value ? buyNowQty.value : undefined,
  })
  if (result.success) {
    router.push(`/pay?payNo=${result.payNo}&orderId=${result.orderId}`)
  }
}

onMounted(async () => {
  addressStore.fetchAddresses()
  if (!isBuyNow.value) {
    cartStore.fetchCart()
  }
  if (isBuyNow.value && buyNowProductId.value) {
    buyNowLoading.value = true
    try {
      buyNowProduct.value = await getProductDetail(buyNowProductId.value)
    } catch {
      buyNowProduct.value = null
    } finally {
      buyNowLoading.value = false
    }
  }
})
</script>

<style scoped>
.checkout-page { max-width: var(--content-max-width); margin: 0 auto; padding: 24px 16px 40px; }
.page-title { font-size: 24px; font-weight: 700; margin: 0 0 24px; }
.state-box { padding: 80px 0; }

.section { margin-bottom: 16px; }
.section h3 { margin: 0; font-size: 16px; }

/* Address */
.address-list { width: 100%; display: flex; flex-direction: column; gap: 8px; }
.addr-card { cursor: pointer; border: 2px solid transparent; transition: border-color var(--transition-fast); }
.addr-card.active { border-color: var(--el-color-primary); background: #ecf5ff; }
.addr-top { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.addr-phone { color: var(--text-secondary); font-size: var(--el-font-size-small); }
.addr-detail { margin: 0; color: var(--text-secondary); font-size: var(--el-font-size-small); }

/* Items */
.order-item { display: flex; align-items: center; gap: 12px; padding: 12px 0; border-bottom: 1px solid var(--border-color); }
.order-item:last-child { border-bottom: none; }
.item-info { flex: 1; min-width: 0; }
.item-name { margin: 0 0 4px; font-weight: 500; }
.item-brand { margin: 0; color: var(--text-placeholder); font-size: var(--el-font-size-small); }
.item-price { font-weight: 600; white-space: nowrap; min-width: 80px; text-align: right; }
.items-header { display: flex; justify-content: space-between; align-items: center; }
.items-header h3 { margin: 0; }
.empty-cart-hint { padding: 16px 0; text-align: center; }

/* Summary */
.summary-card { position: sticky; top: 76px; }
.summary-line { display: flex; justify-content: space-between; margin-bottom: 8px; }
.summary-line.total { font-size: 16px; font-weight: 600; }
.final-price { color: var(--color-price); font-size: 24px; font-weight: 700; }
.green { color: var(--el-color-success); }

/* Shipping info */
.shipping-info { display: flex; align-items: center; gap: 8px; color: var(--text-regular); }
</style>
