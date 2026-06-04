<script setup>
import { ref, computed, onMounted } from 'vue'
import { getStoreList, createStore, updateStore, enableStore, disableStore } from '@/api/store'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const error = ref(false)
const allList = ref([])
const searchName = ref('')

const list = computed(() => {
  if (!searchName.value.trim()) return allList.value
  const q = searchName.value.trim().toLowerCase()
  return allList.value.filter(s => s.name?.toLowerCase().includes(q))
})

const fetchData = async () => {
  loading.value = true
  error.value = false
  try {
    const res = await getStoreList()
    allList.value = res.data || []
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
}

// ===== 新增/编辑弹窗 =====
const dialogVisible = ref(false)
const dialogTitle = ref('新增门店')
const editingId = ref(null)
const defaultForm = () => ({ name: '', address: '', phone: '', businessHours: '', longitude: null, latitude: null, logo: '', description: '', announcement: '' })
const form = ref(defaultForm())

const onAdd = () => {
  dialogTitle.value = '新增门店'
  editingId.value = null
  form.value = defaultForm()
  dialogVisible.value = true
}

const onEdit = (row) => {
  dialogTitle.value = '编辑门店'
  editingId.value = row.id
  form.value = {
    name: row.name,
    address: row.address || '',
    phone: row.phone || '',
    businessHours: row.businessHours || '',
    longitude: row.longitude,
    latitude: row.latitude,
    logo: row.logo || '',
    description: row.description || '',
    announcement: row.announcement || '',
  }
  dialogVisible.value = true
}

const onSubmit = async () => {
  if (!form.value.name.trim()) return ElMessage.warning('请输入门店名称')
  try {
    if (editingId.value) {
      await updateStore(editingId.value, form.value)
      ElMessage.success('修改成功')
    } else {
      await createStore(form.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '操作失败')
  }
}

const onToggle = async (row) => {
  const action = row.status === 1 ? '停用' : '启用'
  try {
    await ElMessageBox.confirm(`确定${action}「${row.name}」吗？`, `${action}确认`)
  } catch { return }
  try {
    if (row.status === 1) {
      await disableStore(row.id)
    } else {
      await enableStore(row.id)
    }
    ElMessage.success(`已${action}`)
    fetchData()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || `${action}失败`)
  }
}

const fmtDate = (d) => d ? d.replace('T', ' ').substring(0, 19) : ''

onMounted(fetchData)
</script>

<template>
  <div class="page">
    <el-card>
      <template #header>
        <span class="page-title">门店管理</span>
      </template>

      <el-form :inline="true" @submit.prevent>
        <el-form-item label="门店名称">
          <el-input v-model="searchName" placeholder="搜索门店" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button v-permission="'store:edit'" type="success" @click="onAdd">新增门店</el-button>
        </el-form-item>
      </el-form>

      <el-skeleton v-if="loading" :rows="5" animated />

      <template v-else-if="error">
        <el-empty description="加载失败">
          <el-button type="primary" @click="fetchData">重试</el-button>
        </el-empty>
      </template>

      <template v-else-if="!list.length">
        <el-empty description="暂无门店">
          <el-button v-permission="'store:edit'" type="success" @click="onAdd">新增门店</el-button>
        </el-empty>
      </template>

      <template v-else>
        <el-table :data="list" border>
          <el-table-column label="Logo" width="70" align="center">
            <template #default="{ row }">
              <el-image v-if="row.logo" :src="row.logo" style="width:36px;height:36px;border-radius:4px" fit="cover" />
              <span v-else style="color:var(--text-placeholder);font-size:12px">-</span>
            </template>
          </el-table-column>
          <el-table-column prop="name" label="门店名称" min-width="140" />
          <el-table-column prop="address" label="地址" min-width="180">
            <template #default="{ row }">{{ row.address || '-' }}</template>
          </el-table-column>
          <el-table-column prop="phone" label="电话" width="130" />
          <el-table-column prop="businessHours" label="营业时间" width="140">
            <template #default="{ row }">{{ row.businessHours || '-' }}</template>
          </el-table-column>
          <el-table-column label="公告" min-width="160">
            <template #default="{ row }">
              <el-text v-if="row.announcement" truncated>{{ row.announcement }}</el-text>
              <span v-else style="color:var(--text-placeholder)">-</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                {{ row.status === 1 ? '启用' : '停用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="170" align="center">
            <template #default="{ row }">{{ fmtDate(row.createTime) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="200" align="center" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="onEdit(row)">编辑</el-button>
              <el-button
                v-permission="'store:edit'"
                :type="row.status === 1 ? 'warning' : 'success'"
                link
                @click="onToggle(row)"
              >
                {{ row.status === 1 ? '停用' : '启用' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close>
      <el-form :model="form" label-width="80px">
        <el-form-item label="门店名称">
          <el-input v-model="form.name" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="营业时间">
          <el-input v-model="form.businessHours" placeholder="如 09:00-21:00" />
        </el-form-item>
        <el-form-item label="Logo">
          <el-input v-model="form.logo" placeholder="图片URL（可通过文件上传获取）" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="门店简介" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="公告">
          <el-input v-model="form.announcement" placeholder="门店公告（选填）" maxlength="500" show-word-limit />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="经度">
              <el-input-number v-model="form.longitude" :precision="6" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="纬度">
              <el-input-number v-model="form.latitude" :precision="6" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>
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
</style>
