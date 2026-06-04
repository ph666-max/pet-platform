<script setup>
import { ref, onMounted } from 'vue'
import { getLivePetList, createLivePet, updateLivePet, deleteLivePet, shelveLivePet } from '@/api/product'
import { getStoreList } from '@/api/store'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const searchForm = ref({ name: '', storeId: null, species: '' })

const storeOptions = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('新增活体')
const form = ref({
  storeId: null, name: '', species: '', breed: '', gender: 0,
  birthday: '', chipNo: '', bloodlineCert: '', healthStatus: '',
  vaccineHistory: [], videoUrl: '',
})
const editingId = ref(null)

const genderOptions = [
  { label: '未知', value: 0 },
  { label: '公', value: 1 },
  { label: '母', value: 2 },
]

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getLivePetList({ page: page.value, size: size.value, ...searchForm.value })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {} finally {
    loading.value = false
  }
}

const onSearch = () => { page.value = 1; fetchData() }
const onPageChange = (p) => { page.value = p; fetchData() }

const onAdd = () => {
  dialogTitle.value = '新增活体'
  editingId.value = null
  form.value = { storeId: null, name: '', species: '', breed: '', gender: 0, birthday: '', chipNo: '', bloodlineCert: '', healthStatus: '', vaccineHistory: [], videoUrl: '' }
  dialogVisible.value = true
}

const onEdit = (row) => {
  dialogTitle.value = '编辑活体'
  editingId.value = row.id
  form.value = {
    storeId: row.storeId, name: row.name, species: row.species, breed: row.breed || '',
    gender: row.gender ?? 0, birthday: row.birthday || '', chipNo: row.chipNo || '',
    bloodlineCert: row.bloodlineCert || '', healthStatus: row.healthStatus || '',
    vaccineHistory: row.vaccineHistory ? JSON.parse(row.vaccineHistory) : [],
    videoUrl: row.videoUrl || '',
  }
  dialogVisible.value = true
}

const onDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除活体「${row.name}」吗？`, '删除确认', { type: 'warning' })
    await deleteLivePet(row.id)
    ElMessage.success('已删除')
    fetchData()
  } catch {}
}

const onShelve = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const text = newStatus === 1 ? '上架' : '下架'
  try {
    await ElMessageBox.confirm(`确定${text}「${row.name}」吗？`, `${text}确认`)
    await shelveLivePet(row.id, newStatus)
    ElMessage.success(`已${text}`)
    fetchData()
  } catch {}
}

const addVaccine = () => form.value.vaccineHistory.push({ name: '', date: '', hospital: '' })
const removeVaccine = (i) => form.value.vaccineHistory.splice(i, 1)

const onSubmit = async () => {
  if (!form.value.name.trim()) return ElMessage.warning('请输入名称')
  if (!form.value.species.trim()) return ElMessage.warning('请输入物种')
  if (!form.value.storeId) return ElMessage.warning('请选择门店')
  try {
    if (editingId.value) {
      await updateLivePet(editingId.value, form.value)
      ElMessage.success('修改成功')
    } else {
      await createLivePet(form.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch {}
}

const fetchStores = async () => {
  try {
    const res = await getStoreList({ page: 1, size: 100 })
    storeOptions.value = res.data?.records || res.data || []
  } catch {}
}

onMounted(() => {
  fetchStores()
  fetchData()
})
</script>

<template>
  <div class="page">
    <el-page-header>
      <template #content>
        <span class="page-title">活体管理</span>
      </template>
    </el-page-header>

    <el-card style="margin-top: var(--spacing-base)">
      <el-form :inline="true" :model="searchForm" @submit.prevent="onSearch">
        <el-form-item label="名称">
          <el-input v-model="searchForm.name" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="物种">
          <el-input v-model="searchForm.species" placeholder="如：猫、狗" clearable />
        </el-form-item>
        <el-form-item label="门店">
          <el-select v-model="searchForm.storeId" placeholder="请选择" clearable>
            <el-option v-for="s in storeOptions" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSearch">搜索</el-button>
          <el-button type="success" @click="onAdd">新增活体</el-button>
        </el-form-item>
      </el-form>

      <el-skeleton v-if="loading" :rows="5" animated />
      <el-empty v-else-if="!list.length" description="暂无活体">
        <el-button type="success" @click="onAdd">新增活体</el-button>
      </el-empty>
      <template v-else>
        <el-table :data="list" border>
          <el-table-column prop="name" label="名称" width="120" />
          <el-table-column prop="species" label="物种" width="80" />
          <el-table-column prop="breed" label="品种" width="100" />
          <el-table-column prop="chipNo" label="芯片号" width="130" />
          <el-table-column label="性别" width="70" align="center">
            <template #default="{ row }">{{ ({ 1: '公', 2: '母' })[row.gender] || '未知' }}</template>
          </el-table-column>
          <el-table-column prop="healthStatus" label="健康状态" min-width="120" />
          <el-table-column label="状态" width="80" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '上架' : '下架' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" align="center" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="onEdit(row)">编辑</el-button>
              <el-button :type="row.status === 1 ? 'warning' : 'success'" link @click="onShelve(row)">
                {{ row.status === 1 ? '下架' : '上架' }}
              </el-button>
              <el-button type="danger" link @click="onDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination">
          <el-pagination v-model:current-page="page" :page-size="size" :total="total"
            layout="total, prev, pager, next" @current-change="onPageChange" />
        </div>
      </template>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="680px" destroy-on-close>
      <el-form :model="form" label-width="80px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="名称">
              <el-input v-model="form.name" placeholder="宠物名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="门店">
              <el-select v-model="form.storeId" placeholder="请选择">
                <el-option v-for="s in storeOptions" :key="s.id" :label="s.name" :value="s.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="物种">
              <el-input v-model="form.species" placeholder="猫/狗" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="品种">
              <el-input v-model="form.breed" placeholder="英短/金毛" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="性别">
              <el-select v-model="form.gender">
                <el-option v-for="g in genderOptions" :key="g.value" :label="g.label" :value="g.value" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="芯片号">
              <el-input v-model="form.chipNo" placeholder="一宠一码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生日">
              <el-date-picker v-model="form.birthday" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="血统证书">
          <el-input v-model="form.bloodlineCert" placeholder="证书图片URL" />
        </el-form-item>
        <el-form-item label="健康状态">
          <el-input v-model="form.healthStatus" placeholder="健康状态描述" />
        </el-form-item>
        <el-form-item label="品相视频">
          <el-input v-model="form.videoUrl" placeholder="视频URL" />
        </el-form-item>

        <el-divider content-position="left">疫苗记录</el-divider>
        <div v-for="(v, i) in form.vaccineHistory" :key="i" class="vaccine-row">
          <el-input v-model="v.name" placeholder="疫苗名称" style="flex: 1" />
          <el-input v-model="v.date" placeholder="接种日期" style="width: 130px" />
          <el-input v-model="v.hospital" placeholder="接种医院" style="flex: 1" />
          <el-button type="danger" link @click="removeVaccine(i)">删除</el-button>
        </div>
        <el-button type="primary" plain @click="addVaccine" style="margin-top: var(--spacing-sm)">+ 添加疫苗</el-button>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page {
  padding: var(--spacing-base);
}
.page-title {
  font-size: var(--font-md);
  font-weight: var(--weight-semibold);
}
.pagination {
  margin-top: var(--spacing-base);
  display: flex;
  justify-content: flex-end;
}
.vaccine-row {
  display: flex;
  gap: var(--spacing-sm);
  align-items: center;
  margin-bottom: var(--spacing-sm);
}
</style>
