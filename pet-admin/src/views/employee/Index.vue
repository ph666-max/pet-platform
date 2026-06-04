<script setup>
import { ref, onMounted } from 'vue'
import { getEmployeeList } from '@/api/employee'
import { getStoreList } from '@/api/store'

const loading = ref(false)
const error = ref(false)
const list = ref([])
const storeMap = ref({})

const workLabel = (s) => ({ 1: '在岗', 2: '休息', 3: '请假' }[s] || '')
const workTag = (s) => ({ 1: 'success', 2: 'warning', 3: 'info' }[s] || 'info')

const detailVisible = ref(false)
const detail = ref(null)

const fetchData = async () => {
  loading.value = true
  error.value = false
  try {
    const [empRes, storeRes] = await Promise.all([
      getEmployeeList(),
      getStoreList(),
    ])
    list.value = empRes.data?.records || []
    const stores = storeRes.data?.records || storeRes.data || []
    storeMap.value = {}
    for (const s of stores) {
      storeMap.value[s.id] = s.name
    }
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
}

const openDetail = (row) => {
  detail.value = row
  detailVisible.value = true
}

const fmtDate = (d) => d ? d.replace('T', ' ').substring(0, 19) : ''

onMounted(fetchData)
</script>

<template>
  <div class="page">
    <el-card>
      <template #header>
        <span class="page-title">员工管理</span>
      </template>

      <el-skeleton v-if="loading" :rows="6" animated />

      <template v-else-if="error">
        <el-empty description="加载失败">
          <el-button type="primary" @click="fetchData">重试</el-button>
        </el-empty>
      </template>

      <template v-else-if="!list.length">
        <el-empty description="暂无员工" />
      </template>

      <template v-else>
        <el-table :data="list" border>
          <el-table-column prop="name" label="姓名" width="120" />
          <el-table-column prop="phone" label="手机号" width="130" />
          <el-table-column label="所属门店" width="140">
            <template #default="{ row }">
              {{ storeMap[row.storeId] || `#${row.storeId}` }}
            </template>
          </el-table-column>
          <el-table-column prop="qualification" label="资质" min-width="160">
            <template #default="{ row }">{{ row.qualification || '-' }}</template>
          </el-table-column>
          <el-table-column label="工作状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="workTag(row.workStatus)" size="small">{{ workLabel(row.workStatus) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="170" align="center">
            <template #default="{ row }">{{ fmtDate(row.createTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="100" align="center">
            <template #default="{ row }">
              <el-button type="primary" link @click="openDetail(row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </el-card>

    <el-dialog v-model="detailVisible" title="员工详情" width="520px" destroy-on-close>
      <template v-if="detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="姓名">{{ detail.name }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ detail.phone }}</el-descriptions-item>
          <el-descriptions-item label="所属门店">
            {{ storeMap[detail.storeId] || `#${detail.storeId}` }}
          </el-descriptions-item>
          <el-descriptions-item label="资质">{{ detail.qualification || '-' }}</el-descriptions-item>
          <el-descriptions-item label="工作状态">
            <el-tag :type="workTag(detail.workStatus)" size="small">{{ workLabel(detail.workStatus) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ fmtDate(detail.createTime) }}</el-descriptions-item>
        </el-descriptions>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page { padding: 0; }
.page-title { font-size: var(--font-md); font-weight: var(--weight-semibold); }
</style>
