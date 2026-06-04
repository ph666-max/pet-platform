<template>
  <div class="order-list-page">
    <h1 class="page-title">我的订单</h1>

    <div v-if="orderStore.orders.length === 0" class="state-box">
      <el-empty description="暂无订单">
        <el-button type="primary" @click="$router.push('/products')">去逛逛</el-button>
      </el-empty>
    </div>

    <template v-else>
      <el-tabs v-model="activeTab">
        <el-tab-pane v-for="t in tabs" :key="t.key" :label="t.label" :name="t.key" />
      </el-tabs>

      <el-table :data="filteredOrders" style="width:100%" class="order-table">
        <el-table-column label="订单信息" min-width="280">
          <template #default="{ row }">
            <div class="order-info" @click="$router.push(`/orders/${row.id}`)">
              <p class="order-no">{{ row.orderNo || `订单#${row.id}` }}</p>
              <p class="order-time">{{ formatTime(row.createTime || row.createdAt) }}</p>
              <div class="order-items-preview">
                <template v-if="row.items">
                  <el-image
                    v-for="(it, i) in row.items.slice(0, 3)"
                    :key="i"
                    :src="it.productImage || it.image || it.product?.image"
                    fit="cover"
                    lazy
                    style="width:40px;height:40px;border-radius:4px;margin-right:4px"
                  />
                </template>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="金额" width="120" align="center">
          <template #default="{ row }">
            <span class="order-amount">¥{{ (row.payAmount || row.finalAmount || row.totalAmount || 0).toFixed(2) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="140" align="center">
          <template #default="{ row }">
            <div class="actions-col">
              <el-button
                v-for="act in getActions(row)"
                :key="act.key"
                :type="act.type"
                size="small"
                link
                @click="handleAction(row, act.key)"
              >{{ act.label }}</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </template>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useOrder } from '@/composables/useOrder'
import { useOrderStore } from '@/stores/order'

const orderStore = useOrderStore()
const { activeTab, tabs, filteredOrders, getStatusLabel, getStatusType, getActions, handleAction } = useOrder()

onMounted(() => {
  orderStore.fetchOrders()
})

function formatTime(iso) {
  if (!iso) return ''
  return new Date(iso).toLocaleString('zh-CN')
}
</script>

<style scoped>
.order-list-page { max-width: var(--content-max-width); margin: 0 auto; padding: 24px 16px 40px; }
.page-title { font-size: 24px; font-weight: 700; margin: 0 0 16px; }
.state-box { padding: 80px 0; }
.order-table { margin-top: 16px; }
.order-info { cursor: pointer; }
.order-no { margin: 0 0 4px; font-weight: 500; }
.order-time { margin: 0 0 8px; color: var(--text-placeholder); font-size: var(--el-font-size-small); }
.order-amount { font-weight: 700; color: var(--color-price); }
.actions-col { display: flex; flex-direction: column; gap: 4px; align-items: center; }
</style>
