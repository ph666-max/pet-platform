<template>
  <div class="coupons-page">
    <div class="page-header">
      <el-button link @click="$router.push('/profile')"><el-icon><ArrowLeft /></el-icon> 返回</el-button>
      <h1>我的优惠券</h1>
      <el-button type="primary" size="small" @click="openClaimCenter">领券中心</el-button>
    </div>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="可用" name="valid" />
      <el-tab-pane label="已使用" name="used" />
      <el-tab-pane label="已过期" name="expired" />
    </el-tabs>

    <div v-if="filteredList.length === 0" class="state-box">
      <el-empty description="暂无优惠券" />
    </div>

    <div v-else class="coupon-list">
      <el-card v-for="c in filteredList" :key="c.id" shadow="hover" class="coupon-card" :class="{ used: c.used || isExpired(c) }">
        <div class="coupon-left">
          <div class="coupon-value">
            <template v-if="c.type === 'fixed'">
              <span class="sign">¥</span><span class="num">{{ c.value }}</span>
            </template>
            <template v-else>
              <span class="num">{{ c.value }}</span><span class="sign">折</span>
            </template>
          </div>
          <p class="coupon-condition">满 ¥{{ c.minAmount }} 可用</p>
        </div>
        <div class="coupon-right">
          <h3>{{ c.name }}</h3>
          <p class="coupon-date">{{ c.validFrom }} ~ {{ c.validTo }}</p>
          <el-tag v-if="c.used" type="info" size="small">已使用</el-tag>
          <el-tag v-else-if="isExpired(c)" type="info" size="small">已过期</el-tag>
          <el-tag v-else type="success" size="small">可使用</el-tag>
        </div>
      </el-card>
    </div>

    <!-- 领券中心弹窗 -->
    <el-dialog v-model="showClaim" title="领券中心" width="520px">
      <div v-if="availableList.length === 0" style="text-align:center;padding:40px 0">
        <el-empty description="暂无可领取的优惠券" :image-size="80" />
      </div>
      <div v-else class="coupon-list">
        <el-card v-for="c in availableList" :key="c.id" shadow="hover" class="coupon-card">
          <div class="coupon-left">
            <template v-if="c.type === 'fixed'">
              <span class="sign">¥</span><span class="num">{{ c.value }}</span>
            </template>
            <template v-else>
              <span class="num">{{ c.value }}</span><span class="sign">折</span>
            </template>
            <p class="coupon-condition">满 ¥{{ c.minAmount }} 可用</p>
          </div>
          <div class="coupon-right">
            <h3>{{ c.name }}</h3>
            <p class="coupon-date">{{ c.validFrom }} ~ {{ c.validTo }}</p>
            <el-button
              type="primary"
              size="small"
              :loading="claimingId === c.id"
              @click="handleClaim(c)"
            >立即领取</el-button>
          </div>
        </el-card>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ArrowLeft } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useCouponStore } from '@/stores/coupon'
import { getAvailableCoupons, claimCoupon } from '@/api/coupon'

const couponStore = useCouponStore()
const activeTab = ref('valid')

const now = new Date().toISOString().slice(0, 10)

function isExpired(c) {
  if (!c.validTo) return false
  const end = new Date(c.validTo)
  return end < new Date()
}

const filteredList = computed(() => {
  const all = couponStore.coupons
  if (activeTab.value === 'valid') return all.filter(c => !c.used && !isExpired(c))
  if (activeTab.value === 'used') return all.filter(c => c.used)
  return all.filter(c => isExpired(c) && !c.used)
})

// 领券中心
const showClaim = ref(false)
const availableList = ref([])
const claimingId = ref(null)

async function openClaimCenter() {
  showClaim.value = true
  availableList.value = await getAvailableCoupons()
}

async function handleClaim(coupon) {
  claimingId.value = coupon.id
  try {
    const result = await claimCoupon(coupon.id)
    couponStore.coupons.push(result)
    availableList.value = availableList.value.filter(c => c.id !== coupon.id)
    ElMessage.success('领取成功')
  } catch {
    ElMessage.error('领取失败')
  } finally {
    claimingId.value = null
  }
}
</script>

<style scoped>
.coupons-page { max-width: var(--content-max-width); margin: 0 auto; padding: 24px 16px; }
.page-header { display: flex; align-items: center; gap: 16px; margin-bottom: 16px; }
.page-header h1 { font-size: 22px; font-weight: 700; margin: 0; }
.state-box { padding: 80px 0; }

.coupon-list { display: flex; flex-direction: column; gap: 12px; margin-top: 16px; }
.coupon-card { display: flex; overflow: hidden; }
.coupon-card.used :is(.coupon-left, h3, p) { opacity: 0.5; }
.coupon-left {
  width: 120px; flex-shrink: 0;
  background: var(--el-color-primary);
  color: #fff; display: flex; flex-direction: column;
  align-items: center; justify-content: center; padding: 20px 12px;
}
.coupon-card.used .coupon-left { background: var(--text-placeholder); }
.coupon-value { text-align: center; }
.sign { font-size: 16px; }
.num { font-size: 32px; font-weight: 700; }
.coupon-condition { margin: 4px 0 0; font-size: 12px; opacity: 0.9; }

.coupon-right { flex: 1; padding: 20px; display: flex; flex-direction: column; justify-content: center; }
.coupon-right h3 { margin: 0 0 8px; font-size: 16px; }
.coupon-date { margin: 0 0 8px; color: var(--text-secondary); font-size: var(--el-font-size-small); }
</style>
