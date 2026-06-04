<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getTodayBookings, checkinBooking, completeBooking } from '@/api/booking'
import { smartUpload } from '@/api/file'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const error = ref(false)
const list = ref([])
const today = new Date().toLocaleDateString('zh-CN')

const serviceLabel = (t) => ({
  1: '美容', 2: '洗澡', 3: '寄养', 4: '医疗',
  grooming: '美容', bath: '洗澡', boarding: '寄养', vaccine: '疫苗',
}[t] || '服务')
const statusLabel = (s) => ({
  0: '待确认', 1: '已确认', 2: '服务中', 3: '已完成', 4: '已取消',
}[s] ?? `未知(${s})`)

const statusTag = (s) => ({
  0: 'warning', 1: '', 2: 'success', 3: 'success', 4: 'info',
}[s] || 'info')

const fetchData = async () => {
  loading.value = true
  error.value = false
  try {
    const res = await getTodayBookings()
    list.value = res.data || []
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
    await ElMessageBox.confirm(
      `确认核销「${row.storeName} - ${serviceLabel(row.serviceType)}」预约吗？`,
      '核销确认',
      { confirmButtonText: '确认核销', type: 'warning' },
    )
  } catch { return }

  checkinLoading.value[row.id] = true
  try {
    await checkinBooking(row.id)
    ElMessage.success('核销成功')
    row.status = 2
    row.checkinTime = new Date().toISOString()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '核销失败')
  } finally {
    checkinLoading.value[row.id] = false
  }
}

// ===== 完工 =====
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
  const remaining = 6 - completeForm.value.photos.length
  if (files.length > remaining) {
    ElMessage.warning(`最多上传 6 张，当前还可上传 ${remaining} 张`)
    return
  }
  for (const f of files) {
    if (f.size > 10 * 1024 * 1024) {
      ElMessage.warning(`${f.name} 超过 10MB 限制`)
      continue
    }
    uploadPhoto(f)
  }
  e.target.value = ''
}

const removePhoto = (i) => {
  completeForm.value.photos.splice(i, 1)
}

const onSubmitComplete = async () => {
  if (completeForm.value.photos.length === 0) {
    return ElMessage.warning('请至少上传 1 张完工照')
  }
  completeLoading.value = true
  try {
    await completeBooking(completeRow.value.id, {
      completionPhotos: completeForm.value.photos.map(p => p.objectKey),
      completionNote: completeForm.value.note,
    })
    ElMessage.success('完工确认成功')
    completeVisible.value = false
    completeRow.value.status = 3
    completeRow.value.completeTime = new Date().toISOString()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '操作失败')
  } finally {
    completeLoading.value = false
  }
}

const fmtTime = (d) => d ? d.replace('T', ' ').substring(0, 19) : ''

let refreshTimer = null

onMounted(() => {
  fetchData()
  refreshTimer = setInterval(fetchData, 30000)
})

onUnmounted(() => {
  if (refreshTimer) clearInterval(refreshTimer)
})
</script>

<template>
  <div class="page">
    <!-- 门店信息横幅 -->
    <div class="store-banner">
      <div class="store-banner-left">
        <div class="store-icon-box">
          <el-icon class="store-icon"><Location /></el-icon>
        </div>
        <div class="store-info">
          <span class="store-name">{{ userStore.storeName || '未绑定门店' }}</span>
          <span class="store-sub">门店 ID: {{ userStore.storeId ?? '-' }} · {{ userStore.nickname || userStore.username || '员工' }}</span>
        </div>
      </div>
      <div class="store-banner-right">
        <div class="store-stat">
          <span class="stat-num">{{ list.length }}</span>
          <span class="stat-label">今日任务</span>
        </div>
        <div class="store-stat">
          <span class="stat-num">{{ list.filter(r => r.status === 1).length }}</span>
          <span class="stat-label">待核销</span>
        </div>
        <div class="store-stat">
          <span class="stat-num">{{ list.filter(r => r.status === 2).length }}</span>
          <span class="stat-label">进行中</span>
        </div>
      </div>
    </div>

    <el-card>
      <template #header>
        <div class="header-row">
          <span class="page-title">任务看板</span>
          <span class="date-badge">{{ today }}</span>
          <el-button size="small" @click="fetchData" :loading="loading">刷新</el-button>
        </div>
      </template>

      <el-skeleton v-if="loading" :rows="5" animated />

      <template v-else-if="error">
        <el-empty description="加载失败">
          <el-button type="primary" @click="fetchData">重试</el-button>
        </el-empty>
      </template>

      <template v-else-if="!list.length">
        <el-empty description="今日暂无预约任务" />
      </template>

      <template v-else>
        <el-table :data="list" border>
          <el-table-column label="时段" width="130">
            <template #default="{ row }">
              {{ row.timeStart }}~{{ row.timeEnd }}
            </template>
          </el-table-column>
          <el-table-column label="服务类型" width="90" align="center">
            <template #default="{ row }">
              {{ serviceLabel(row.serviceType) }}
            </template>
          </el-table-column>
          <el-table-column label="宠物" width="100" align="center">
            <template #default="{ row }">
              {{ row.petName || row.petId }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="statusTag(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="核销时间" width="170" align="center">
            <template #default="{ row }">{{ fmtTime(row.checkinTime) || '-' }}</template>
          </el-table-column>
          <el-table-column label="完工时间" width="170" align="center">
            <template #default="{ row }">{{ fmtTime(row.completeTime) || '-' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="180" align="center" fixed="right">
            <template #default="{ row }">
              <el-button
                v-if="row.status === 0"
                type="primary" size="small"
                :loading="checkinLoading[row.id]"
                @click="onCheckin(row)"
              >
                核销
              </el-button>
              <el-button
                v-if="row.status === 2"
                type="success" size="small"
                @click="openComplete(row)"
              >
                完工
              </el-button>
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
          <el-descriptions-item label="时间" :span="2">
            {{ completeRow.timeStart }}~{{ completeRow.timeEnd }}
          </el-descriptions-item>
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
          <el-input
            v-model="completeForm.note"
            type="textarea"
            :rows="2"
            placeholder="完工备注（选填）"
            maxlength="200"
            show-word-limit
          />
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
.date-badge { font-size: var(--font-sm); color: var(--text-secondary); flex: 1; }

/* 门店横幅 */
.store-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--spacing-lg) var(--spacing-xl);
  margin-bottom: var(--spacing-base);
  background: linear-gradient(135deg, #1d3557 0%, #457b9d 50%, #a8dadc 100%);
  border-radius: var(--border-radius-lg);
  color: #fff;
  box-shadow: var(--shadow-md);
  position: relative;
  overflow: hidden;
}
.store-banner::before {
  content: '';
  position: absolute;
  top: -30%;
  right: -5%;
  width: 200px;
  height: 200px;
  background: rgba(255,255,255,0.06);
  border-radius: 50%;
}
.store-banner::after {
  content: '';
  position: absolute;
  bottom: -40%;
  right: 10%;
  width: 140px;
  height: 140px;
  background: rgba(255,255,255,0.04);
  border-radius: 50%;
}
.store-banner-left { display: flex; align-items: center; gap: var(--spacing-md); z-index: 1; }
.store-icon-box {
  width: 48px; height: 48px;
  background: rgba(255,255,255,0.15);
  border-radius: var(--border-radius-md);
  display: flex; align-items: center; justify-content: center;
  backdrop-filter: blur(4px);
}
.store-icon { font-size: 24px; }
.store-info { display: flex; flex-direction: column; }
.store-name { font-size: var(--font-xl); font-weight: var(--weight-bold); letter-spacing: 1px; }
.store-sub { font-size: var(--font-xs); opacity: .75; margin-top: 4px; }
.store-banner-right {
  display: flex; align-items: center; gap: var(--spacing-xl);
  z-index: 1;
}
.store-stat {
  display: flex; flex-direction: column; align-items: center;
  padding: var(--spacing-sm) var(--spacing-base);
  background: rgba(255,255,255,0.12);
  border-radius: var(--border-radius-md);
  min-width: 72px;
  backdrop-filter: blur(4px);
}
.stat-num { font-size: var(--font-xxl); font-weight: var(--weight-bold); line-height: 1.2; }
.stat-label { font-size: var(--font-xs); opacity: .8; margin-top: 2px; }

/* 上传 */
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
