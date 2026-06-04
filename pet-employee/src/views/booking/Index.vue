<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getBookingList, checkinBooking, completeBooking } from '@/api/booking'
import { smartUpload } from '@/api/file'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const error = ref(false)
const allList = ref([])
const filterStatus = ref(null)
const filterDate = ref('')

const serviceLabel = (t) => ({
  1: '美容', 2: '洗澡', 3: '寄养', 4: '医疗',
  grooming: '美容', bath: '洗澡', boarding: '寄养', vaccine: '疫苗',
}[t] || '服务')
const statusLabel = (s) => ({ 0: '待确认', 1: '已确认', 2: '服务中', 3: '已完成', 4: '已取消' }[s] ?? `未知(${s})`)
const statusTag = (s) => ({ 0: 'warning', 1: '', 2: 'success', 3: 'success', 4: 'info' }[s] || 'info')

const list = computed(() => {
  return allList.value
})

const fetchData = async () => {
  loading.value = true
  error.value = false
  try {
    const params = {}
    if (filterDate.value) params.date = filterDate.value
    if (filterStatus.value != null) params.status = filterStatus.value
    const res = await getBookingList(params)
    allList.value = res.data || []
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
}

// ===== 核销 =====
const checkinLoading = ref({})

const onCheckin = async (row) => {
  try {
    await ElMessageBox.confirm(`确认核销该预约吗？`, '核销确认', { confirmButtonText: '确认核销', type: 'warning' })
  } catch { return }

  checkinLoading.value[row.id] = true
  try {
    await checkinBooking(row.id)
    ElMessage.success('核销成功')
    row.status = 2
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '核销失败')
  } finally {
    checkinLoading.value[row.id] = false
  }
}

// ===== 完工上传 =====
const completeVisible = ref(false)
const completeRow = ref(null)
const completeForm = ref({ photos: [], note: '' })
const completeLoading = ref(false)
const uploading = ref(false)

const openComplete = (row) => {
  completeRow.value = row
  completeForm.value = { photos: [], note: '' }
  completeVisible.value = true
}

const uploadPhoto = async (file) => {
  uploading.value = true
  try {
    const result = await smartUpload(file)
    completeForm.value.photos.push(result)
  } catch (err) {
    ElMessage.error('上传失败: ' + (err?.response?.data?.msg || err?.message || '网络错误'))
  } finally {
    uploading.value = false
  }
}

const handleFileChange = (e) => {
  const files = Array.from(e.target.files || [])
  if (files.length + completeForm.value.photos.length > 6) {
    ElMessage.warning('最多上传 6 张')
    return
  }
  for (const f of files) {
    if (f.size > 10 * 1024 * 1024) { ElMessage.warning(`${f.name} 超过 10MB`); continue }
    uploadPhoto(f)
  }
  e.target.value = ''
}

const removePhoto = (i) => { completeForm.value.photos.splice(i, 1) }

const onSubmitComplete = async () => {
  if (completeForm.value.photos.length === 0) return ElMessage.warning('请至少上传 1 张完工照')
  completeLoading.value = true
  try {
    await completeBooking(completeRow.value.id, {
      completionPhotos: completeForm.value.photos.map(p => p.objectKey),
      completionNote: completeForm.value.note,
    })
    ElMessage.success('完工确认成功')
    completeVisible.value = false
    completeRow.value.status = 3
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '操作失败')
  } finally {
    completeLoading.value = false
  }
}

const fmtTime = (d) => d ? d.replace('T', ' ').substring(0, 19) : ''

onMounted(fetchData)
</script>

<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="header-row">
          <span class="page-title">预约管理</span>
          <el-tag v-if="userStore.storeName" type="primary" size="small" effect="plain">{{ userStore.storeName }}</el-tag>
          <el-button size="small" @click="fetchData" :loading="loading">刷新</el-button>
        </div>
      </template>

      <!-- 筛选条件 -->
      <div style="display: flex; align-items: center; gap: var(--spacing-base); margin-bottom: var(--spacing-base); flex-wrap: wrap;">
        <el-date-picker v-model="filterDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" size="small" clearable @change="fetchData" />
        <el-radio-group v-model="filterStatus" size="small" @change="fetchData">
          <el-radio-button :value="null">全部</el-radio-button>
          <el-radio-button :value="0">待确认</el-radio-button>
          <el-radio-button :value="1">已确认</el-radio-button>
          <el-radio-button :value="2">服务中</el-radio-button>
          <el-radio-button :value="3">已完成</el-radio-button>
        </el-radio-group>
      </div>

      <el-skeleton v-if="loading" :rows="5" animated />

      <template v-else-if="error">
        <el-empty description="加载失败">
          <el-button type="primary" @click="fetchData">重试</el-button>
        </el-empty>
      </template>

      <template v-else-if="!list.length">
        <el-empty description="暂无预约" />
      </template>

      <template v-else>
        <el-table :data="list" border>
          <el-table-column label="时段" width="130">
            <template #default="{ row }">{{ row.timeStart }}~{{ row.timeEnd }}</template>
          </el-table-column>
          <el-table-column label="服务" width="80" align="center">
            <template #default="{ row }">{{ serviceLabel(row.serviceType) }}</template>
          </el-table-column>
          <el-table-column label="宠物" min-width="80">
            <template #default="{ row }">{{ row.petName || '-' }}</template>
          </el-table-column>
          <el-table-column label="门店" min-width="140">
            <template #default="{ row }">{{ row.storeName || '-' }}</template>
          </el-table-column>
          <el-table-column label="状态" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="statusTag(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="核销时间" width="170" align="center">
            <template #default="{ row }">{{ fmtTime(row.checkinTime) || '-' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="160" align="center" fixed="right">
            <template #default="{ row }">
              <el-button
                v-if="row.status === 0" type="primary" size="small"
                :loading="checkinLoading[row.id]" @click="onCheckin(row)"
              >核销</el-button>
              <el-button
                v-if="row.status === 2" type="success" size="small"
                @click="openComplete(row)"
              >完工</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </el-card>

    <!-- 完工弹窗 -->
    <el-dialog v-model="completeVisible" title="完工确认" width="560px" destroy-on-close>
      <template v-if="completeRow">
        <el-descriptions :column="2" border style="margin-bottom: var(--spacing-base)">
          <el-descriptions-item label="门店">{{ completeRow.storeName }}</el-descriptions-item>
          <el-descriptions-item label="服务">{{ serviceLabel(completeRow.serviceType) }}</el-descriptions-item>
          <el-descriptions-item label="时段" :span="2">{{ completeRow.timeStart }}~{{ completeRow.timeEnd }}</el-descriptions-item>
        </el-descriptions>

        <div class="upload-section">
          <label class="upload-label">完工照 ({{ completeForm.photos.length }}/6)</label>
          <div class="photo-grid">
            <div v-for="(photo, i) in completeForm.photos" :key="photo.objectKey" class="photo-item">
              <img :src="photo.accessUrl" class="photo-img" />
              <el-icon class="photo-rm" @click="removePhoto(i)"><Close /></el-icon>
            </div>
            <label v-if="completeForm.photos.length < 6" class="photo-add" :class="{ uploading }">
              <input type="file" accept="image/*" multiple hidden @change="handleFileChange" />
              <el-icon><Plus /></el-icon>
              <span>{{ uploading ? '上传中...' : '添加' }}</span>
            </label>
          </div>
        </div>

        <el-form-item label="备注" style="margin-top: var(--spacing-base)">
          <el-input v-model="completeForm.note" type="textarea" :rows="2" placeholder="完工备注（选填）" maxlength="200" show-word-limit />
        </el-form-item>
      </template>

      <template #footer>
        <el-button @click="completeVisible = false">取消</el-button>
        <el-button type="primary" :loading="completeLoading" @click="onSubmitComplete">确认完工</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page { padding: 0; }
.page-title { font-size: var(--font-md); font-weight: var(--weight-semibold); }
.header-row { display: flex; align-items: center; gap: var(--spacing-base); }

.upload-label { display: block; font-size: var(--font-base); color: var(--text-primary); margin-bottom: var(--spacing-sm); }
.photo-grid { display: flex; flex-wrap: wrap; gap: var(--spacing-sm); }
.photo-item {
  width: 100px; height: 100px; border: 1px solid var(--border-color);
  border-radius: var(--border-radius-sm); display: flex; flex-direction: column;
  align-items: center; justify-content: center; position: relative;
  font-size: var(--font-xs); color: var(--text-secondary);
}
.photo-name { padding: 4px; word-break: break-all; text-align: center; }
.photo-img { width: 100%; height: 100%; object-fit: cover; border-radius: var(--border-radius-sm); }
.photo-rm { position: absolute; top: 2px; right: 2px; cursor: pointer; color: var(--color-danger); }
.photo-add {
  width: 100px; height: 100px; border: 1px dashed var(--border-color);
  border-radius: var(--border-radius-sm); display: flex; flex-direction: column;
  align-items: center; justify-content: center; cursor: pointer;
  color: var(--text-secondary); font-size: var(--font-xs); gap: 4px;
}
.photo-add:hover { border-color: var(--color-primary); color: var(--color-primary); }
.photo-add.uploading { pointer-events: none; opacity: .5; }
</style>
