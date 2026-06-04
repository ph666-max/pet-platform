<script setup>
import { ref, computed } from 'vue'
import { useTable } from '@/composables/useTable'
import { getOrderList, getOrderDetail, shipOrder } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const { loading, error, list, total, page, size, searchForm, fetchData, onSearch, onReset, onPageChange } =
  useTable(getOrderList, { orderNo: '', status: '', type: '' })

const dateRange = ref([])

// 类型 & 状态映射
const typeLabel = (t) => ({ 1: '零售', 2: '预约', 3: '寄养' }[t] || '')
const typeTag = (t) => ({ 1: '', 2: 'success', 3: 'warning' }[t] || 'info')

const statusLabel = (s) => ({
  10: '待支付', 20: '待发货', 30: '运输中', 40: '待评价', 50: '已完成', 99: '已取消',
}[s] || '')

const statusTag = (s) => ({
  10: 'warning', 20: '', 30: 'success', 40: '', 50: 'success', 99: 'info',
}[s] || 'info')

const onSearchWithDate = () => {
  if (dateRange.value?.length === 2) {
    searchForm.value.startDate = dateRange.value[0]
    searchForm.value.endDate = dateRange.value[1]
  } else {
    searchForm.value.startDate = ''
    searchForm.value.endDate = ''
  }
  onSearch()
}

const onResetAll = () => {
  dateRange.value = []
  onReset()
}

// ===== 详情弹窗 =====
const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

const openDetail = async (row) => {
  detailVisible.value = true
  detailLoading.value = true
  try {
    const res = await getOrderDetail(row.id)
    detail.value = res.data
  } catch {
    detail.value = row // 降级用列表数据
  } finally {
    detailLoading.value = false
  }
}

// 解析地址快照
const addressText = computed(() => {
  if (!detail.value?.addressSnapshot) return ''
  try {
    const a = typeof detail.value.addressSnapshot === 'string'
      ? JSON.parse(detail.value.addressSnapshot)
      : detail.value.addressSnapshot
    return [a.province, a.city, a.district, a.detail].filter(Boolean).join(' ')
  } catch {
    return detail.value.addressSnapshot
  }
})

// ===== 发货 =====
const shipLoading = ref(false)

const onShip = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确认对订单「${row.orderNo}」执行发货操作吗？`,
      '发货确认',
      { confirmButtonText: '确认发货', type: 'warning' },
    )
  } catch { return }

  shipLoading.value = true
  try {
    await shipOrder(row.id)
    ElMessage.success('发货成功')
    fetchData()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '发货失败')
  } finally {
    shipLoading.value = false
  }
}

// 格式化
const fmtDate = (d) => d ? d.substring(0, 10) : ''
const fmtDateTime = (d) => d ? d.replace('T', ' ').substring(0, 19) : ''
</script>

<template>
  <div class="page">
    <!-- 搜索栏 -->
    <el-card>
      <el-form :inline="true" :model="searchForm" @submit.prevent="onSearchWithDate">
        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderNo" placeholder="输入订单号" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="待支付" :value="10" />
            <el-option label="待发货" :value="20" />
            <el-option label="运输中" :value="30" />
            <el-option label="待评价" :value="40" />
            <el-option label="已完成" :value="50" />
            <el-option label="已取消" :value="99" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.type" placeholder="全部" clearable style="width: 120px">
            <el-option label="零售" :value="1" />
            <el-option label="服务" :value="2" />
            <el-option label="寄养" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始"
            end-placeholder="结束"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSearchWithDate">搜索</el-button>
          <el-button @click="onResetAll">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card style="margin-top: var(--spacing-base)">
      <el-skeleton v-if="loading && !list.length" :rows="6" animated />

      <template v-else-if="error">
        <el-empty description="加载失败">
          <el-button type="primary" @click="fetchData">重试</el-button>
        </el-empty>
      </template>

      <template v-else-if="!list.length">
        <el-empty description="暂无订单" />
      </template>

      <template v-else>
        <el-table :data="list" border>
          <el-table-column prop="orderNo" label="订单号" min-width="180" />
          <el-table-column label="类型" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="typeTag(row.type)" size="small">{{ typeLabel(row.type) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="statusTag(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="金额" width="110" align="right">
            <template #default="{ row }">
              <span style="color:var(--color-danger);font-weight:var(--weight-semibold)">
                ¥{{ row.payAmount || row.totalAmount }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="配送日期" width="120" align="center">
            <template #default="{ row }">{{ fmtDate(row.deliveryDate) || '-' }}</template>
          </el-table-column>
          <el-table-column label="创建时间" width="170" align="center">
            <template #default="{ row }">{{ fmtDateTime(row.createTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="160" align="center" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="openDetail(row)">详情</el-button>
              <el-button
                v-if="row.status === 20 && row.type === 1"
                v-permission="'order:ship'"
                type="success" link
                :loading="shipLoading"
                @click="onShip(row)"
              >
                发货
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrap">
          <el-pagination
            v-model:current-page="page"
            :page-size="size"
            :total="total"
            layout="total, prev, pager, next"
            @current-change="onPageChange"
          />
        </div>
      </template>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="780px" destroy-on-close>
      <el-skeleton v-if="detailLoading" :rows="8" animated />
      <template v-else-if="detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ detail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="类型">
            <el-tag :type="typeTag(detail.type)" size="small">{{ typeLabel(detail.type) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusTag(detail.status)" size="small">{{ statusLabel(detail.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="实付金额">
            <span style="color:var(--color-danger);font-weight:var(--weight-semibold)">¥{{ detail.payAmount || detail.totalAmount }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="运费">¥{{ detail.freightAmount || 0 }}</el-descriptions-item>
          <el-descriptions-item label="优惠">¥{{ detail.discountAmount || 0 }}</el-descriptions-item>
          <el-descriptions-item label="配送日期">{{ fmtDate(detail.deliveryDate) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="配送时段">{{ detail.deliveryTimeSlot || '-' }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ fmtDateTime(detail.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="支付时间">{{ fmtDateTime(detail.payTime) || '-' }}</el-descriptions-item>
          <el-descriptions-item v-if="addressText" label="收货地址" :span="2">
            {{ addressText }}
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.remark" label="备注" :span="2">
            {{ detail.remark }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 订单明细 -->
        <div v-if="detail.items?.length" style="margin-top: var(--spacing-base)">
          <h4 style="margin-bottom: var(--spacing-sm); color: var(--text-primary)">商品明细</h4>
          <el-table :data="detail.items" border size="small">
            <el-table-column label="商品图" width="70">
              <template #default="{ row: item }">
                <el-image v-if="item.productImage" :src="item.productImage" fit="cover"
                  style="width:48px;height:48px;border-radius:4px" />
                <span v-else style="color:var(--text-placeholder)">-</span>
              </template>
            </el-table-column>
            <el-table-column prop="productName" label="商品名" min-width="160" />
            <el-table-column prop="price" label="单价" width="100" align="right">
              <template #default="{ row: item }">¥{{ item.price }}</template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="80" align="center" />
            <el-table-column prop="subtotal" label="小计" width="100" align="right">
              <template #default="{ row: item }">¥{{ item.subtotal }}</template>
            </el-table-column>
          </el-table>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page {
  padding: 0;
}
.pagination-wrap {
  margin-top: var(--spacing-base);
  display: flex;
  justify-content: flex-end;
}
</style>
