<script setup>
import { ref, onMounted } from 'vue'
import {
  listTemplates, createTemplate, updateTemplate, deleteTemplate,
  generateInstances, getInstances, updateInstanceCapacity, syncToRedis,
} from '@/api/schedule'
import { getStoreList } from '@/api/store'
import { ElMessage, ElMessageBox } from 'element-plus'

// ========== 状态 ==========
const activeTab = ref('template')
const loading = ref(false)
const storeOptions = ref([])

// 模板列表
const templates = ref([])
const templateFilter = ref({ storeId: null, serviceType: null })

// 模板弹窗
const templateDialog = ref(false)
const templateTitle = ref('新增模板')
const editingTemplateId = ref(null)
const templateForm = ref({
  storeId: null, serviceType: null, name: '',
  timeSlots: [{ start: '09:00', end: '11:00', maxCapacity: 5 }],
  validFrom: '', validTo: '',
})

// 生成排班弹窗
const generateDialog = ref(false)
const generateForm = ref({ storeId: null, serviceType: null, dateFrom: '', dateTo: '' })

// 实例查询
const instanceFilter = ref({ storeId: null, serviceType: null, startDate: '', endDate: '' })
const instances = ref([])

const serviceTypeMap = { 1: '美容', 2: '洗澡', 3: '寄养', 4: '医疗' }

// ========== 门店列表 ==========
const fetchStores = async () => {
  try {
    const res = await getStoreList({ page: 1, size: 100 })
    storeOptions.value = res.data?.records || []
  } catch {}
}

// ========== 模板 ==========
const fetchTemplates = async () => {
  loading.value = true
  try {
    const res = await listTemplates(templateFilter.value)
    templates.value = res.data || []
  } catch {} finally {
    loading.value = false
  }
}

const onAddTemplate = () => {
  templateTitle.value = '新增模板'
  editingTemplateId.value = null
  templateForm.value = {
    storeId: null, serviceType: null, name: '',
    timeSlots: [{ start: '09:00', end: '11:00', maxCapacity: 5 }],
    validFrom: '', validTo: '',
  }
  templateDialog.value = true
}

const onEditTemplate = (row) => {
  templateTitle.value = '编辑模板'
  editingTemplateId.value = row.id
  let timeSlots = []
  try {
    timeSlots = JSON.parse(row.timeSlotsJson)
  } catch {
    timeSlots = [{ start: '09:00', end: '11:00', maxCapacity: 5 }]
  }
  templateForm.value = {
    storeId: row.storeId, serviceType: row.serviceType, name: row.name,
    timeSlots: timeSlots.length ? timeSlots : [{ start: '09:00', end: '11:00', maxCapacity: 5 }],
    validFrom: row.validFrom || '', validTo: row.validTo || '',
  }
  templateDialog.value = true
}

const onDeleteTemplate = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除模板「${row.name}」吗？`, '删除确认', { type: 'warning' })
    await deleteTemplate(row.id)
    ElMessage.success('已删除')
    fetchTemplates()
  } catch {}
}

const addTimeSlot = () => {
  templateForm.value.timeSlots.push({ start: '09:00', end: '11:00', maxCapacity: 5 })
}

const removeTimeSlot = (index) => {
  templateForm.value.timeSlots.splice(index, 1)
}

const onSubmitTemplate = async () => {
  if (!templateForm.value.name.trim()) return ElMessage.warning('请输入模板名称')
  if (!templateForm.value.storeId) return ElMessage.warning('请选择门店')
  if (!templateForm.value.serviceType) return ElMessage.warning('请选择服务类型')
  if (!templateForm.value.timeSlots.length) return ElMessage.warning('请至少配置一个时段')
  try {
    const data = {
      ...templateForm.value,
      validFrom: templateForm.value.validFrom || null,
      validTo: templateForm.value.validTo || null,
    }
    if (editingTemplateId.value) {
      await updateTemplate(editingTemplateId.value, data)
      ElMessage.success('修改成功')
    } else {
      await createTemplate(data)
      ElMessage.success('创建成功')
    }
    templateDialog.value = false
    fetchTemplates()
  } catch {}
}

// ========== 生成排班 ==========
const onOpenGenerate = () => {
  generateForm.value = { storeId: null, serviceType: null, dateFrom: '', dateTo: '' }
  generateDialog.value = true
}

const onSubmitGenerate = async () => {
  if (!generateForm.value.storeId) return ElMessage.warning('请选择门店')
  if (!generateForm.value.serviceType) return ElMessage.warning('请选择服务类型')
  if (!generateForm.value.dateFrom || !generateForm.value.dateTo) return ElMessage.warning('请选择日期范围')
  try {
    await generateInstances(generateForm.value)
    ElMessage.success('排班生成成功')
    generateDialog.value = false
  } catch {}
}

// ========== 实例查询 ==========
const fetchInstances = async () => {
  if (!instanceFilter.value.storeId) return ElMessage.warning('请选择门店')
  if (!instanceFilter.value.startDate || !instanceFilter.value.endDate) return ElMessage.warning('请选择日期范围')
  loading.value = true
  try {
    const res = await getInstances(instanceFilter.value)
    instances.value = res.data || []
  } catch {} finally {
    loading.value = false
  }
}

const onCapacityEdit = async (row) => {
  try {
    const { value } = await ElMessageBox.prompt('新的最大容量', '调整容量', {
      inputValue: row.maxCapacity, inputType: 'number',
      inputValidator: (v) => v > 0 || '容量必须大于0',
    })
    await updateInstanceCapacity(row.id, Number(value))
    ElMessage.success('容量已更新')
    fetchInstances()
  } catch {}
}

const onSync = async () => {
  try {
    await ElMessageBox.confirm('将数据库中所有排班实例同步到Redis，确认？', '同步确认')
    await syncToRedis()
    ElMessage.success('同步完成')
  } catch {}
}

onMounted(() => {
  fetchStores()
  fetchTemplates()
})
</script>

<template>
  <div class="page">
    <el-page-header>
      <template #content>
        <span class="page-title">排班管理</span>
      </template>
    </el-page-header>

    <el-card style="margin-top: var(--spacing-base)">
      <el-tabs v-model="activeTab">
        <!-- ========== 模板管理 ========== -->
        <el-tab-pane label="排班模板" name="template">
          <el-form :inline="true" :model="templateFilter" @submit.prevent="fetchTemplates">
            <el-form-item label="门店">
              <el-select v-model="templateFilter.storeId" placeholder="全部" clearable style="width: 180px">
                <el-option v-for="s in storeOptions" :key="s.id" :label="s.name" :value="s.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="服务类型">
              <el-select v-model="templateFilter.serviceType" placeholder="全部" clearable style="width: 120px">
                <el-option v-for="(label, val) in serviceTypeMap" :key="val" :label="label" :value="Number(val)" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="fetchTemplates">查询</el-button>
              <el-button type="success" @click="onAddTemplate">新增模板</el-button>
            </el-form-item>
          </el-form>

          <el-skeleton v-if="loading" :rows="5" animated />
          <el-empty v-else-if="!templates.length" description="暂无排班模板">
            <el-button type="success" @click="onAddTemplate">新增模板</el-button>
          </el-empty>
          <el-table v-else :data="templates" border>
            <el-table-column prop="name" label="模板名称" min-width="160" />
            <el-table-column label="门店" width="120">
              <template #default="{ row }">
                {{ storeOptions.find(s => s.id === row.storeId)?.name || row.storeId }}
              </template>
            </el-table-column>
            <el-table-column label="服务类型" width="100">
              <template #default="{ row }">{{ serviceTypeMap[row.serviceType] || row.serviceType }}</template>
            </el-table-column>
            <el-table-column label="时段配置" min-width="240">
              <template #default="{ row }">
                <el-tag v-for="(slot, i) in JSON.parse(row.timeSlotsJson || '[]')" :key="i"
                  size="small" style="margin-right: 4px; margin-bottom: 2px">
                  {{ slot.start }}-{{ slot.end }}({{ slot.maxCapacity }}人)
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="validFrom" label="生效日期" width="110" />
            <el-table-column prop="validTo" label="失效日期" width="110" />
            <el-table-column label="操作" width="160" align="center" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="onEditTemplate(row)">编辑</el-button>
                <el-button type="danger" link @click="onDeleteTemplate(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <!-- ========== 实例管理 ========== -->
        <el-tab-pane label="排班实例" name="instance">
          <el-form :inline="true" :model="instanceFilter" @submit.prevent="fetchInstances">
            <el-form-item label="门店">
              <el-select v-model="instanceFilter.storeId" placeholder="请选择" style="width: 180px">
                <el-option v-for="s in storeOptions" :key="s.id" :label="s.name" :value="s.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="服务类型">
              <el-select v-model="instanceFilter.serviceType" placeholder="全部" clearable style="width: 120px">
                <el-option v-for="(label, val) in serviceTypeMap" :key="val" :label="label" :value="Number(val)" />
              </el-select>
            </el-form-item>
            <el-form-item label="日期范围">
              <el-date-picker v-model="instanceFilter.startDate" type="date" placeholder="开始" style="width: 140px" />
              <span style="margin: 0 6px">至</span>
              <el-date-picker v-model="instanceFilter.endDate" type="date" placeholder="结束" style="width: 140px" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="fetchInstances">查询</el-button>
              <el-button type="success" @click="onOpenGenerate">生成排班</el-button>
              <el-button @click="onSync">同步到Redis</el-button>
            </el-form-item>
          </el-form>

          <el-skeleton v-if="loading" :rows="5" animated />
          <el-empty v-else-if="!instances.length" description="暂无排班实例，请先生成">
            <el-button type="success" @click="onOpenGenerate">生成排班</el-button>
          </el-empty>
          <el-table v-else :data="instances" border>
            <el-table-column label="门店" width="120">
              <template #default="{ row }">
                {{ storeOptions.find(s => s.id === row.storeId)?.name || row.storeId }}
              </template>
            </el-table-column>
            <el-table-column label="服务" width="80">
              <template #default="{ row }">{{ serviceTypeMap[row.serviceType] || row.serviceType }}</template>
            </el-table-column>
            <el-table-column prop="date" label="日期" width="110" />
            <el-table-column label="时段" width="140">
              <template #default="{ row }">{{ row.timeStart }}-{{ row.timeEnd }}</template>
            </el-table-column>
            <el-table-column label="容量" width="140" align="center">
              <template #default="{ row }">
                <span :style="{ color: row.currentBookings >= row.maxCapacity ? 'var(--color-danger)' : '' }">
                  {{ row.currentBookings }} / {{ row.maxCapacity }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" align="center" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="onCapacityEdit(row)">调整容量</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- ========== 模板弹窗 ========== -->
    <el-dialog v-model="templateDialog" :title="templateTitle" width="620px" destroy-on-close>
      <el-form :model="templateForm" label-width="80px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="模板名称">
              <el-input v-model="templateForm.name" placeholder="如: 工作日美容排班" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="门店">
              <el-select v-model="templateForm.storeId" placeholder="请选择" style="width: 100%">
                <el-option v-for="s in storeOptions" :key="s.id" :label="s.name" :value="s.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="服务类型">
          <el-select v-model="templateForm.serviceType" placeholder="请选择">
            <el-option v-for="(label, val) in serviceTypeMap" :key="val" :label="label" :value="Number(val)" />
          </el-select>
        </el-form-item>
        <el-form-item label="生效日期">
          <el-date-picker v-model="templateForm.validFrom" type="date" placeholder="开始日期" />
          <span style="margin: 0 8px">至</span>
          <el-date-picker v-model="templateForm.validTo" type="date" placeholder="结束日期（可空）" />
        </el-form-item>

        <el-divider content-position="left">时段配置</el-divider>
        <div v-for="(slot, i) in templateForm.timeSlots" :key="i" class="slot-row">
          <el-time-picker v-model="slot.start" format="HH:mm" value-format="HH:mm" placeholder="开始" style="width: 130px" />
          <span class="slot-sep">—</span>
          <el-time-picker v-model="slot.end" format="HH:mm" value-format="HH:mm" placeholder="结束" style="width: 130px" />
          <el-input-number v-model="slot.maxCapacity" :min="1" :max="50" placeholder="容量" style="width: 110px" />
          <span style="margin-left: 4px; color: var(--text-secondary)">人/时段</span>
          <el-button type="danger" link @click="removeTimeSlot(i)" :disabled="templateForm.timeSlots.length <= 1">删除</el-button>
        </div>
        <el-button type="primary" plain @click="addTimeSlot" style="margin-top: var(--spacing-sm)">+ 添加时段</el-button>
      </el-form>
      <template #footer>
        <el-button @click="templateDialog = false">取消</el-button>
        <el-button type="primary" @click="onSubmitTemplate">确定</el-button>
      </template>
    </el-dialog>

    <!-- ========== 生成排班弹窗 ========== -->
    <el-dialog v-model="generateDialog" title="生成排班实例" width="460px" destroy-on-close>
      <el-form :model="generateForm" label-width="80px">
        <el-form-item label="门店">
          <el-select v-model="generateForm.storeId" placeholder="请选择" style="width: 100%">
            <el-option v-for="s in storeOptions" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="服务类型">
          <el-select v-model="generateForm.serviceType" placeholder="请选择" style="width: 100%">
            <el-option v-for="(label, val) in serviceTypeMap" :key="val" :label="label" :value="Number(val)" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围">
          <el-date-picker v-model="generateForm.dateFrom" type="date" placeholder="开始日期" />
          <span style="margin: 0 8px">至</span>
          <el-date-picker v-model="generateForm.dateTo" type="date" placeholder="结束日期" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="generateDialog = false">取消</el-button>
        <el-button type="primary" @click="onSubmitGenerate">生成</el-button>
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
.slot-row {
  display: flex;
  gap: var(--spacing-sm);
  align-items: center;
  margin-bottom: var(--spacing-sm);
}
.slot-sep {
  color: var(--text-secondary);
  margin: 0 2px;
}
</style>
