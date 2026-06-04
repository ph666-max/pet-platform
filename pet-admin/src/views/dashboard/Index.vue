<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { getDashboardData } from '@/api/dashboard'

const CHART_COLORS = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399']

const loading = ref(false)
const error = ref(false)
const data = ref(null)
const livePetChart = ref(null)
const serviceChart = ref(null)
let timer = null

const fetchData = async () => {
  if (!data.value) loading.value = true
  error.value = false
  try {
    const res = await getDashboardData()
    data.value = res.data
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
}

const initCharts = () => {
  // ECharts 占位 — 实际 ECharts 引入后在 mounted 中初始化
}

onMounted(() => {
  fetchData()
  timer = setInterval(fetchData, 30000) // 30s 刷新
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<template>
  <div class="page">
    <el-skeleton v-if="loading && !data" :rows="8" animated />

    <template v-else-if="error">
      <el-empty description="加载失败">
        <el-button type="primary" @click="fetchData">重试</el-button>
      </el-empty>
    </template>

    <template v-else-if="data">
      <!-- 数据卡片 -->
      <el-row :gutter="16">
        <el-col :span="6">
          <el-card shadow="hover">
            <template #header>今日销售额</template>
            <div class="stat-value">¥{{ data.todaySales || '0.00' }}</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <template #header>今日订单</template>
            <div class="stat-value">{{ data.todayOrders || 0 }}</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <template #header>今日预约</template>
            <div class="stat-value">{{ data.todayBookings || 0 }}</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <template #header>寄养中</template>
            <div class="stat-value">{{ data.fosteringCount || 0 }}</div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 图表区域 -->
      <el-row :gutter="16" style="margin-top: var(--spacing-base)">
        <el-col :span="12">
          <el-card>
            <template #header>活体销量排行</template>
            <div v-if="data.livePetSalesRank?.length" class="rank-list">
              <div v-for="(item, i) in data.livePetSalesRank" :key="i" class="rank-row">
                <span class="rank-idx" :style="{ color: CHART_COLORS[i % 5] }">{{ i + 1 }}</span>
                <span class="rank-name">{{ item.name }}</span>
                <span class="rank-val">{{ item.count }} 只 / ¥{{ item.amount || 0 }}</span>
              </div>
            </div>
            <div v-else class="chart-empty">暂无数据</div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card>
            <template #header>热门服务 Top5</template>
            <div v-if="data.topServices?.length" class="rank-list">
              <div v-for="(item, i) in data.topServices" :key="i" class="rank-row">
                <span class="rank-idx" :style="{ color: CHART_COLORS[i % 5] }">{{ i + 1 }}</span>
                <span class="rank-name">{{ item.name }}</span>
                <span class="rank-val">{{ item.count }} 次 / ¥{{ item.amount || 0 }}</span>
              </div>
            </div>
            <div v-else class="chart-empty">暂无数据</div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 近期订单 -->
      <el-card style="margin-top: var(--spacing-base)">
        <template #header>近期订单</template>
        <el-table v-if="data.recentOrders?.length" :data="data.recentOrders" border size="small">
          <el-table-column prop="orderNo" label="订单号" min-width="180" />
          <el-table-column prop="amount" label="金额" width="100" align="right">
            <template #default="{ row }">¥{{ row.amount }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag size="small">{{ [null,'','待支付','待发货','运输中','待评价','已完成','','','','已取消'][row.status] || row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="时间" width="170" align="center" />
        </el-table>
        <div v-else class="chart-empty">暂无数据</div>
      </el-card>
    </template>
  </div>
</template>

<style scoped>
.page { padding: 0; }
.stat-value { font-size: var(--font-xxl); font-weight: var(--weight-bold); color: var(--color-primary); }
.rank-list { padding: var(--spacing-xs) 0; }
.rank-row { display: flex; align-items: center; gap: var(--spacing-sm); padding: var(--spacing-sm) 0; border-bottom: 1px solid var(--border-color); }
.rank-row:last-child { border-bottom: none; }
.rank-idx { font-size: var(--font-lg); font-weight: var(--weight-bold); width: 28px; }
.rank-name { flex: 1; font-size: var(--font-base); color: var(--text-primary); }
.rank-val { font-size: var(--font-sm); color: var(--text-secondary); }
.chart-empty { display: flex; align-items: center; justify-content: center; height: 200px; color: var(--text-placeholder); font-size: var(--font-sm); }
</style>
