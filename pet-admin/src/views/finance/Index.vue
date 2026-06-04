<script setup>
import { ref } from 'vue'
import { getFinanceReport, exportFinanceReport } from '@/api/finance'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const error = ref(false)
const list = ref([])
const dateRange = ref([])
const exporting = ref(false)

const fetchData = async () => {
  if (!dateRange.value?.length) return ElMessage.warning('请选择时间范围')
  loading.value = true; error.value = false
  try {
    const res = await getFinanceReport({ startDate: dateRange.value[0], endDate: dateRange.value[1] })
    list.value = res.data?.records || res.data || []
  } catch { error.value = true } finally { loading.value = false }
}

const onExport = async () => {
  if (!dateRange.value?.length) return ElMessage.warning('请选择时间范围')
  exporting.value = true
  try {
    const res = await exportFinanceReport({ startDate: dateRange.value[0], endDate: dateRange.value[1] })
    const url = window.URL.createObjectURL(new Blob([res.data], { type: 'application/vnd.ms-excel' }))
    const a = document.createElement('a')
    a.href = url
    a.download = `营收报表_${dateRange.value[0]}_${dateRange.value[1]}.xlsx`
    a.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch { ElMessage.error('导出失败') } finally { exporting.value = false }
}
</script>

<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="header-row">
          <span class="page-title">财务报表</span>
        </div>
      </template>

      <el-form :inline="true" @submit.prevent="fetchData">
        <el-form-item label="时间范围">
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至"
            start-placeholder="开始" end-placeholder="结束" value-format="YYYY-MM-DD" style="width: 260px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">查询</el-button>
          <el-button :loading="exporting" @click="onExport">导出 Excel</el-button>
        </el-form-item>
      </el-form>

      <el-skeleton v-if="loading" :rows="6" animated />
      <template v-else-if="error">
        <el-empty description="加载失败"><el-button type="primary" @click="fetchData">重试</el-button></el-empty>
      </template>
      <template v-else-if="!list.length">
        <el-empty description="请选择时间范围并点击查询" />
      </template>
      <template v-else>
        <el-table :data="list" border>
          <el-table-column prop="category" label="分类" min-width="160" />
          <el-table-column prop="orders" label="订单数" width="120" align="center" />
          <el-table-column label="金额" width="150" align="right">
            <template #default="{ row }">
              <span style="color:var(--color-danger);font-weight:var(--weight-semibold)">¥{{ row.amount || 0 }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="ratio" label="占比" width="100" align="center" />
        </el-table>
      </template>
    </el-card>
  </div>
</template>

<style scoped>
.page { padding: 0; }
.page-title { font-size: var(--font-md); font-weight: var(--weight-semibold); }
.header-row { display: flex; align-items: center; justify-content: space-between; }
</style>
