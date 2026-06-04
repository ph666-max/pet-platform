<script setup>
import { ref, onMounted } from 'vue'
import { getCouponList, createCoupon } from '@/api/coupon'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const error = ref(false)
const list = ref([])

const typeLabel = (t) => ({ 1: '满减券', 2: '折扣券', 3: '新人券' }[t] || '')
const typeTag = (t) => ({ 1: '', 2: 'success', 3: 'warning' }[t] || 'info')

const valueLabel = (row) => row.type === 2 ? `${row.amount}折` : `¥${row.amount}`

const fetchData = async () => {
  loading.value = true; error.value = false
  try { const res = await getCouponList(); list.value = res.data || [] } catch { error.value = true } finally { loading.value = false }
}

const dialogVisible = ref(false)
const form = ref({ name: '', type: 1, threshold: 0, amount: 0, startTime: '', endTime: '', total: 100 })

const onAdd = () => {
  form.value = { name: '', type: 1, threshold: 0, amount: 0, startTime: '', endTime: '', total: 100 }
  dialogVisible.value = true
}

const onSubmit = async () => {
  if (!form.value.name.trim()) return ElMessage.warning('请输入优惠券名称')
  try {
    await createCoupon(form.value)
    ElMessage.success('创建成功')
    dialogVisible.value = false; fetchData()
  } catch (err) { ElMessage.error(err?.response?.data?.msg || '创建失败') }
}

const fmtDate = (d) => d ? d.replace('T', ' ').substring(0, 16) : ''

onMounted(fetchData)
</script>

<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="header-row">
          <span class="page-title">优惠券管理</span>
          <el-button type="success" size="small" @click="onAdd">创建优惠券</el-button>
        </div>
      </template>

      <el-skeleton v-if="loading" :rows="5" animated />
      <template v-else-if="error"><el-empty description="加载失败"><el-button type="primary" @click="fetchData">重试</el-button></el-empty></template>
      <template v-else-if="!list.length"><el-empty description="暂无优惠券"><el-button type="success" @click="onAdd">创建</el-button></el-empty></template>
      <template v-else>
        <el-table :data="list" border>
          <el-table-column prop="name" label="名称" min-width="150" />
          <el-table-column label="类型" width="100" align="center">
            <template #default="{ row }"><el-tag :type="typeTag(row.type)" size="small">{{ typeLabel(row.type) }}</el-tag></template>
          </el-table-column>
          <el-table-column label="优惠" width="100" align="center">
            <template #default="{ row }">{{ valueLabel(row) }}</template>
          </el-table-column>
          <el-table-column label="门槛" width="120" align="right">
            <template #default="{ row }">满¥{{ row.threshold || 0 }}</template>
          </el-table-column>
          <el-table-column label="使用率" width="120" align="center">
            <template #default="{ row }">{{ row.used || 0 }} / {{ row.claimed || 0 }} / {{ row.total }}</template>
          </el-table-column>
          <el-table-column label="有效期" min-width="220">
            <template #default="{ row }">{{ fmtDate(row.startTime) }} ~ {{ fmtDate(row.endTime) }}</template>
          </el-table-column>
        </el-table>
      </template>
    </el-card>

    <el-dialog v-model="dialogVisible" title="创建优惠券" width="520px" destroy-on-close>
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name" placeholder="如：满100减20" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type" style="width:100%">
            <el-option label="满减券" :value="1" />
            <el-option label="折扣券" :value="2" />
            <el-option label="新人券" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="门槛金额"><el-input-number v-model="form.threshold" :min="0" :precision="2" style="width:100%" /></el-form-item>
        <el-form-item :label="form.type === 2 ? '折扣(85=8.5折)' : '优惠金额'">
          <el-input-number v-model="form.amount" :min="0" :precision="2" style="width:100%" />
        </el-form-item>
        <el-form-item label="发放总量"><el-input-number v-model="form.total" :min="1" style="width:100%" /></el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="开始时间"><el-date-picker v-model="form.startTime" type="datetime" placeholder="选择" style="width:100%" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间"><el-date-picker v-model="form.endTime" type="datetime" placeholder="选择" style="width:100%" /></el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onSubmit">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page { padding: 0; }
.page-title { font-size: var(--font-md); font-weight: var(--weight-semibold); }
.header-row { display: flex; align-items: center; justify-content: space-between; }
</style>
