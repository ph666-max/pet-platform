<template>
  <div class="order-detail-page">
    <template v-if="loading">
      <el-skeleton :rows="6" animated />
    </template>

    <div v-else-if="!order" class="state-box">
      <el-empty description="订单不存在">
        <el-button @click="$router.push('/orders')">返回订单列表</el-button>
      </el-empty>
    </div>

    <template v-else>
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/orders' }">我的订单</el-breadcrumb-item>
        <el-breadcrumb-item>{{ order.orderNo || `订单#${order.id}` }}</el-breadcrumb-item>
      </el-breadcrumb>

      <el-card class="section">
        <template #header><h3>订单状态</h3></template>
        <el-steps :active="stepIndex" align-center>
          <el-step v-for="s in steps" :key="s.title" :title="s.title" :description="s.desc" />
        </el-steps>
      </el-card>

      <el-card class="section" v-if="order.type !== 3">
        <template #header><h3>收货信息</h3></template>
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="收货人">{{ order.address?.name || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ order.address?.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="收货地址">{{ order.address?.full || '-' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card class="section">
        <template #header><h3>{{ order.type === 3 ? '寄养费用' : '商品/服务信息' }}</h3></template>
        <template v-if="order.type === 3 && (!order.items || order.items.length === 0)">
          <div class="item-row">
            <div class="item-info">
              <p class="item-name">{{ order.remark || '寄养费用' }}</p>
            </div>
            <span class="item-price">¥{{ (order.payAmount || order.totalAmount || 0).toFixed(2) }}</span>
          </div>
        </template>
        <template v-else>
          <div v-for="(it, i) in (order.items || [])" :key="i" class="item-row">
            <el-image :src="it.productImage || it.image || it.product?.image" fit="cover" lazy style="width:64px;height:64px;border-radius:4px" />
            <div class="item-info">
              <p class="item-name">{{ it.productName || it.name || it.product?.name }}</p>
              <p class="item-qty">×{{ it.quantity }}</p>
            </div>
            <span class="item-price">¥{{ (it.price || 0).toFixed(2) }}</span>
          </div>
        </template>
      </el-card>

      <el-card class="section">
        <template #header><h3>金额明细</h3></template>
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="商品总价">¥{{ (order.totalAmount || 0).toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="运费">¥{{ (order.freightAmount || order.shippingFee || 0).toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item v-if="order.discountAmount" label="优惠券抵扣">-¥{{ (order.discountAmount || 0).toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="实付金额">
            <span class="final-amount">¥{{ (order.payAmount || order.finalAmount || order.totalAmount || 0).toFixed(2) }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <div class="actions-bar" v-if="actions.length > 0">
        <el-button
          v-for="act in actions"
          :key="act.key"
          :type="act.type"
          @click="handleAction(order, act.key)"
        >{{ act.label }}</el-button>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useOrderStore } from '@/stores/order'
import { useOrder } from '@/composables/useOrder'
import { getOrderDetail } from '@/api/order'

const route = useRoute()
const orderStore = useOrderStore()
const { getActions, handleAction } = useOrder()
const orderId = route.params.id
const loading = ref(true)
const apiOrder = ref(null)

const order = computed(() =>
  orderStore.orders.find(o => String(o.id) === String(orderId)) || apiOrder.value || null,
)

const actions = computed(() => order.value ? getActions(order.value) : [])

const retailSteps = [
  { title: '下单', desc: '' }, { title: '支付', desc: '' }, { title: '发货', desc: '' },
  { title: '运输', desc: '' }, { title: '签收', desc: '' }, { title: '评价', desc: '' },
]
const serviceSteps = [
  { title: '下单', desc: '' }, { title: '支付', desc: '' }, { title: '到店', desc: '' },
  { title: '核销', desc: '' }, { title: '服务中', desc: '' }, { title: '完工', desc: '' }, { title: '评价', desc: '' },
]
const fosterSteps = [
  { title: '账单生成', desc: '' }, { title: '待支付', desc: '' }, { title: '支付完成', desc: '' },
]

const steps = computed(() => {
  if (order.value?.type === 3) return fosterSteps
  if (order.value?.type === 2) return serviceSteps
  return retailSteps
})

const stepIndex = computed(() => {
  const s = order.value?.status
  if (!order.value) return 0
  if (order.value.type === 3) {
    if (s === 10) return 1  // 待支付
    if (s === 50) return 2  // 已完成
    if (s === 99) return 0  // 已取消
    return 0
  }
  if (s === 10) return 0  // 待支付 → 下单
  if (s === 20) return 1  // 待发货/待到店 → 支付
  if (s === 30) return 3  // 运输中/服务中 → 运输/核销
  if (s === 40) return 4  // 待评价 → 签收/完工
  if (s === 50) return 5  // 已完成 → 评价
  if (s === 99) return 0  // 已取消
  return 0
})

onMounted(async () => {
  if (!orderStore.orders.find(o => String(o.id) === String(orderId))) {
    try {
      const data = await getOrderDetail(orderId)
      if (data) apiOrder.value = data
    } catch {}
  }
  loading.value = false
})
</script>

<style scoped>
.order-detail-page { max-width: var(--content-max-width); margin: 0 auto; padding: 24px 16px 40px; }
.state-box { padding: 80px 0; }
.section { margin-bottom: 16px; }
.section h3 { margin: 0; font-size: 16px; }
.item-row { display: flex; align-items: center; gap: 12px; padding: 12px 0; border-bottom: 1px solid var(--border-color); }
.item-row:last-child { border-bottom: none; }
.item-info { flex: 1; }
.item-name { margin: 0 0 4px; font-weight: 500; }
.item-qty { margin: 0; color: var(--text-placeholder); font-size: var(--el-font-size-small); }
.item-price { font-weight: 600; white-space: nowrap; }
.final-amount { font-size: 18px; font-weight: 700; color: var(--color-price); }
.actions-bar { display: flex; gap: 12px; margin-top: 16px; }
</style>
