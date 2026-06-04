<template>
  <div class="refund-page">
    <h1 class="page-title">申请退款</h1>

    <div v-if="!order" class="state-box">
      <el-empty description="订单不存在">
        <el-button @click="$router.push('/orders')">返回订单列表</el-button>
      </el-empty>
    </div>

    <template v-else>
      <el-card class="section">
        <template #header><h3>退款订单</h3></template>
        <div class="order-summary">
          <p><strong>订单号：</strong>{{ order.orderNo || `#${order.id}` }}</p>
          <p><strong>下单时间：</strong>{{ formatTime(order.createdAt) }}</p>
          <p><strong>当前状态：</strong><el-tag size="small">{{ statusLabel(order.status) }}</el-tag></p>
          <div v-for="(it, i) in (order.items || [])" :key="i" class="item-row">
            <el-image :src="it.productImage || it.image || it.product?.image" fit="cover" lazy style="width:40px;height:40px;border-radius:4px" />
            <span>{{ it.productName || it.name || it.product?.name }} ×{{ it.quantity }}</span>
          </div>
        </div>
      </el-card>

      <el-card class="section">
        <template #header><h3>退款信息</h3></template>
        <el-form :model="form" label-width="90px">
          <el-form-item label="退款原因" required>
            <el-select v-model="form.reason" placeholder="请选择退款原因" style="width:100%">
              <el-option label="不想要了" value="不想要了" />
              <el-option label="商品问题" value="商品问题" />
              <el-option label="服务不满意" value="服务不满意" />
              <el-option label="发货太慢" value="发货太慢" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-form-item>
          <el-form-item label="退款金额">
            <el-input :model-value="'¥' + refundAmount.toFixed(2)" disabled />
            <div class="form-tip">当前仅支持全额退款</div>
          </el-form-item>
          <el-form-item label="退款说明">
            <el-input v-model="form.desc" type="textarea" :rows="3" maxlength="200" show-word-limit placeholder="请简要说明退款原因..." />
          </el-form-item>
          <el-form-item>
            <el-button type="danger" :loading="submitting" :disabled="!form.reason" @click="handleSubmit">
              提交退款申请
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useOrderStore } from '@/stores/order'
import { getOrderDetail } from '@/api/order'
import { ORDER_STATUS_MAP } from '@/utils/constants'
import request from '@/api/request'

const route = useRoute()
const router = useRouter()
const orderStore = useOrderStore()
const orderId = route.params.id
const submitting = ref(false)
const form = ref({ reason: '', desc: '' })

const order = ref(orderStore.orders.find(o => o.id === orderId) || null)

onMounted(async () => {
  if (!order.value) {
    try {
      const data = await getOrderDetail(orderId)
      if (data) order.value = data
    } catch {}
  }
})

const refundAmount = computed(() => order.value?.payAmount || order.value?.totalAmount || 0)

function statusLabel(s) { return ORDER_STATUS_MAP[s] || '未知' }
function formatTime(iso) { return iso ? new Date(iso).toLocaleString('zh-CN') : '' }

async function handleSubmit() {
  if (!form.value.reason) {
    ElMessage.warning('请选择退款原因')
    return
  }
  submitting.value = true
  try {
    await request({
      url: '/v1/refunds',
      method: 'post',
      data: {
        orderId,
        amount: refundAmount.value,
        reason: form.value.reason + (form.value.desc ? `：${form.value.desc}` : ''),
      },
    })
    orderStore.updateOrderStatus(orderId, 98)
    ElMessage.success('退款申请已提交，请等待审核')
    router.push('/orders')
  } catch {
    ElMessage.error('提交失败，请重试')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.refund-page { max-width: 680px; margin: 0 auto; padding: 24px 16px 40px; }
.page-title { font-size: 22px; font-weight: 700; margin: 0 0 24px; }
.state-box { padding: 80px 0; }
.section { margin-bottom: 16px; }
.section h3 { margin: 0; font-size: 16px; }
.order-summary p { margin: 0 0 8px; }
.item-row { display: flex; align-items: center; gap: 8px; padding: 4px 0; }
.form-tip { font-size: 12px; color: #909399; margin-top: 4px; }
</style>
