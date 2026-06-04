<script setup>
import { ref, onMounted } from 'vue'
import { getRoleList, createRole, updateRole } from '@/api/system'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const error = ref(false)
const list = ref([])

const fetchData = async () => {
  loading.value = true
  error.value = false
  try {
    const res = await getRoleList()
    list.value = res.data?.records || res.data || []
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
}

// ===== 新增/编辑角色 =====
const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const editingId = ref(null)
const form = ref({ name: '', permissions: [] })

const ALL_PERMISSIONS = [
  { label: '大屏-查看', value: 'dashboard:view' },
  { label: '商品-查看', value: 'product:view' },
  { label: '商品-创建', value: 'product:create' },
  { label: '商品-编辑', value: 'product:edit' },
  { label: '商品-删除', value: 'product:delete' },
  { label: '商品-上下架', value: 'product:shelve' },
  { label: '订单-查看', value: 'order:view' },
  { label: '订单-发货', value: 'order:ship' },
  { label: '订单-退款', value: 'order:refund' },
  { label: '员工-查看', value: 'employee:view' },
  { label: '员工-创建', value: 'employee:create' },
  { label: '员工-编辑', value: 'employee:edit' },
  { label: '门店-查看', value: 'store:view' },
  { label: '门店-编辑', value: 'store:edit' },
  { label: '排班-查看', value: 'schedule:view' },
  { label: '排班-编辑', value: 'schedule:edit' },
  { label: '财务-查看', value: 'finance:view' },
  { label: '财务-导出', value: 'finance:export' },
  { label: '系统-管理员', value: 'system:admin' },
  { label: '系统-角色', value: 'system:role' },
  { label: '系统-日志', value: 'system:log' },
]

const onAdd = () => {
  dialogTitle.value = '新增角色'
  editingId.value = null
  form.value = { name: '', permissions: [] }
  dialogVisible.value = true
}

const onEdit = (row) => {
  dialogTitle.value = '编辑角色'
  editingId.value = row.id
  form.value = { name: row.name, permissions: Array.isArray(row.permissions) ? [...row.permissions] : [] }
  dialogVisible.value = true
}

const onSubmit = async () => {
  if (!form.value.name.trim()) return ElMessage.warning('请输入角色名')
  if (!form.value.permissions.length) return ElMessage.warning('请至少选择一个权限')
  try {
    if (editingId.value) {
      await updateRole(editingId.value, form.value)
      ElMessage.success('修改成功')
    } else {
      await createRole(form.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '操作失败')
  }
}

const fmtPerms = (perms) => {
  if (!Array.isArray(perms)) return '-'
  return perms.map(p => ALL_PERMISSIONS.find(a => a.value === p)?.label || p).join('、')
}

onMounted(fetchData)
</script>

<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="header-row">
          <span class="page-title">系统管理 — 角色权限</span>
          <el-button v-permission="'system:role'" type="success" size="small" @click="onAdd">新增角色</el-button>
        </div>
      </template>

      <el-skeleton v-if="loading" :rows="4" animated />

      <template v-else-if="error">
        <el-empty description="加载失败">
          <el-button type="primary" @click="fetchData">重试</el-button>
        </el-empty>
      </template>

      <template v-else-if="!list.length">
        <el-empty description="暂无角色">
          <el-button v-permission="'system:role'" type="success" @click="onAdd">新增角色</el-button>
        </el-empty>
      </template>

      <template v-else>
        <el-table :data="list" border>
          <el-table-column prop="name" label="角色名" width="140" />
          <el-table-column label="权限编码" min-width="300">
            <template #default="{ row }">{{ fmtPerms(row.permissions) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                {{ row.status === 1 ? '正常' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" align="center" v-if="false">
            <!-- 编辑角色暂时隐藏，等 API 完善 -->
            <template #default="{ row }">
              <el-button type="primary" link @click="onEdit(row)">编辑</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" destroy-on-close>
      <el-form :model="form" label-width="80px">
        <el-form-item label="角色名">
          <el-input v-model="form.name" placeholder="如：店长" />
        </el-form-item>
        <el-form-item label="权限">
          <el-checkbox-group v-model="form.permissions">
            <div v-for="p in ALL_PERMISSIONS" :key="p.value" style="display:inline-block;width:180px;margin-bottom:8px">
              <el-checkbox :value="p.value" :label="p.value">{{ p.label }}</el-checkbox>
            </div>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page { padding: 0; }
.page-title { font-size: var(--font-md); font-weight: var(--weight-semibold); }
.header-row { display: flex; align-items: center; justify-content: space-between; }
</style>
