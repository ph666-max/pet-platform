<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'

const store = useUserStore()
const router = useRouter()

const roleName = computed(() => {
  const map = { admin: '管理员', employee: '员工', user: '普通用户' }
  return map[store.role] || store.role || '-'
})

const workStatusLabel = computed(() => {
  const map = { 1: '在岗', 2: '休息', 3: '请假' }
  return map[store.workStatus] || '-'
})

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定退出登录吗？', '退出确认')
    store.logout()
    router.push('/login')
  } catch {}
}
</script>

<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="header-row">
          <span class="page-title">个人中心</span>
          <el-tag v-if="store.storeName" type="primary" size="small" effect="plain">{{ store.storeName }}</el-tag>
        </div>
      </template>

      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户名">{{ store.username || '-' }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ store.nickname || '-' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ store.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag size="small">{{ roleName }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item v-if="store.storeName" label="所属门店">{{ store.storeName }}</el-descriptions-item>
        <el-descriptions-item label="员工编号">{{ store.employeeNo || store.employeeId || '-' }}</el-descriptions-item>
        <el-descriptions-item v-if="store.qualification" label="资质">{{ store.qualification }}</el-descriptions-item>
        <el-descriptions-item v-if="store.workStatus" label="工作状态">
          <el-tag :type="store.workStatus === 1 ? 'success' : store.workStatus === 3 ? 'danger' : 'info'" size="small">{{ workStatusLabel }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>

      <div style="margin-top: var(--spacing-xl); text-align: center">
        <el-button type="danger" @click="handleLogout">退出登录</el-button>
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.page { padding: 0; }
.page-title { font-size: var(--font-md); font-weight: var(--weight-semibold); }
.header-row { display: flex; align-items: center; gap: var(--spacing-sm); }
</style>
