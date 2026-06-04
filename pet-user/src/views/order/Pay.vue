<template>
  <div class="pay-page">
    <!-- 支付中 -->
    <template v-if="payState === 'paying'">
      <el-card class="pay-card">
        <template #header><h2>等待支付</h2></template>
        <div class="pay-info">
          <div class="pay-amount">¥{{ finalAmount?.toFixed(2) || '0.00' }}</div>
          <p class="pay-order">支付单号：{{ payNo.value }}</p>
          <p class="countdown">
            <el-icon><Clock /></el-icon>
            剩余支付时间：{{ countdownText }}
          </p>
          <p class="pay-hint">支付结果同步可能有1-2分钟延迟，请勿重复支付</p>
        </div>
        <el-button
          type="primary"
          size="large"
          :loading="true"
          style="width:100%"
        >
          支付处理中...
        </el-button>
      </el-card>
    </template>

    <!-- 成功 -->
    <template v-else-if="payState === 'success'">
      <el-card class="pay-card">
        <el-result
          icon="success"
          title="支付成功"
          sub-title="感谢您的购买，我们将尽快为您发货"
        >
          <template #extra>
            <el-button type="primary" @click="$router.push(`/orders/${orderId}`)">查看订单</el-button>
            <el-button @click="$router.push('/')">返回首页</el-button>
          </template>
        </el-result>
      </el-card>
    </template>

    <!-- 失败 -->
    <template v-else-if="payState === 'error'">
      <el-card class="pay-card">
        <el-result
          icon="error"
          title="支付失败"
          :sub-title="errorMsg"
        >
          <template #extra>
            <el-button type="primary" @click="retryPay">重新支付</el-button>
            <el-button @click="$router.push('/orders')">查看订单</el-button>
          </template>
        </el-result>
      </el-card>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { Clock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useCheckoutPayment } from '@/composables/checkout/useCheckoutPayment'
import { createPayment } from '@/api/payment'
import dayjs from 'dayjs'

const route = useRoute()
const { startPolling } = useCheckoutPayment()

const payNo = ref(route.query.payNo || '')
const orderId = route.query.orderId || ''
const finalAmount = ref(Number(route.query.amount) || 0)
const errorMsg = ref('')

const payState = ref('paying') // 'paying' | 'success' | 'error'
const countdownEnd = ref(dayjs().add(30, 'minute'))
const countdownText = ref('30:00')
let timer = null
let pollingActive = false

function updateCountdown() {
  const diff = countdownEnd.value.diff(dayjs(), 'second')
  if (diff <= 0) {
    countdownText.value = '00:00'
    if (payState.value === 'paying') {
      payState.value = 'error'
      errorMsg.value = '支付超时，订单已过期'
      ElMessage.warning('订单已过期，请重新下单')
    }
    clearInterval(timer)
    return
  }
  const m = Math.floor(diff / 60)
  const s = diff % 60
  countdownText.value = `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`
}

async function doPolling() {
  pollingActive = true
  const result = await startPolling(payNo.value, orderId)
  if (!pollingActive) return
  if (result.success) {
    payState.value = 'success'
    clearInterval(timer)
  } else if (result.timeout) {
    payState.value = 'error'
    errorMsg.value = '支付状态确认超时，请稍后在订单中查看'
    clearInterval(timer)
  }
}

function retryPay() {
  countdownEnd.value = dayjs().add(30, 'minute')
  payState.value = 'paying'
  errorMsg.value = ''
  doPolling()
}

onMounted(async () => {
  timer = setInterval(updateCountdown, 1000)

  // 如果没有 payNo（从订单列表跳转），先创建支付单
  if (!payNo.value && orderId) {
    try {
      const payResult = await createPayment(orderId, 1)
      payNo.value = payResult.payNo
      if (payResult.amount) finalAmount.value = Number(payResult.amount)
    } catch {
      payState.value = 'error'
      errorMsg.value = '创建支付单失败，请重试'
      clearInterval(timer)
      return
    }
  }

  doPolling()
})

onUnmounted(() => {
  pollingActive = false
  clearInterval(timer)
})
</script>

<style scoped>
.pay-page { max-width: 560px; margin: 48px auto; padding: 0 16px; }
.pay-card { text-align: center; padding: 24px 0; }
.pay-card h2 { margin: 0; font-size: 20px; }
.pay-info { margin: 24px 0; }
.pay-amount { font-size: 36px; font-weight: 700; color: var(--color-price); }
.pay-order { color: var(--text-secondary); margin: 8px 0; }
.countdown { color: var(--el-color-warning); display: flex; align-items: center; justify-content: center; gap: 4px; }
.pay-hint { color: var(--text-placeholder); font-size: 12px; margin-top: 8px; }
</style>
