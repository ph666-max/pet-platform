<script setup>
import { ref, computed, onMounted } from 'vue'
import { getFosterList, getFosterDetail, getFosterLogs, addFosterLog, previewSettle, confirmSettle } from '@/api/foster'
import { smartUpload } from '@/api/file'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const store = useUserStore()
const page = ref(1)
const size = ref(20)
const total = ref(0)
const loading = ref(false)
const error = ref(false)
const list = ref([])
const filterStatus = ref(20)

const statusLabel = (s) => ({ 10: '待入住', 20: '寄养中', 30: '已退房', 40: '待支付', 50: '已完成', 99: '已取消' }[s] || '')
const statusTag = (s) => ({ 10: 'info', 20: 'success', 30: 'warning', 40: 'danger', 50: 'success', 99: 'info' }[s] || 'info')

const fetchData = async () => {
  loading.value = true
  error.value = false
  try {
    const params = { page: page.value, size: size.value, status: filterStatus.value || null }
    if (store.storeId) params.storeId = store.storeId
    const res = await getFosterList(params)
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
}

const onFilterChange = () => { page.value = 1; fetchData() }
const onPageChange = (p) => { page.value = p; fetchData() }

const fmtDate = (d) => d || '-'

// ===== 日志弹窗（时间轴 + 录入） =====
const logVisible = ref(false)
const logRow = ref(null)
const logDetail = ref(null)
const logList = ref([])
const logLoading = ref(false)

// 选中的日期（默认今天）
const selectedDate = ref('')

// 当天日志表单
const logForm = ref({ foodAmount: '正常', stoolStatus: '正常', spiritStatus: '活泼', note: '', photoUrls: [], videoUrl: '' })
const logSubmitting = ref(false)
const uploading = ref(false)

// 生成日期范围：入住日 ~ 今天（或预计退房日）
const dateRange = computed(() => {
  if (!logRow.value?.checkInDate) return []
  const start = new Date(logRow.value.checkInDate)
  const end = new Date(logRow.value.expectedCheckOutDate || new Date())
  const today = new Date()
  // 取 end 和 today 中较早的
  const actualEnd = end < today ? end : today
  const dates = []
  const d = new Date(start)
  while (d <= actualEnd) {
    dates.push(d.toISOString().slice(0, 10))
    d.setDate(d.getDate() + 1)
  }
  return dates
})

// 日期 → 已有日志的 map
const logMap = computed(() => {
  const m = {}
  for (const log of logList.value) {
    if (log.logDate) m[log.logDate] = log
  }
  return m
})

const openLog = async (row) => {
  logRow.value = row
  logVisible.value = true
  logLoading.value = true
  logDetail.value = null
  logList.value = []

  try {
    // 并行请求详情和日志列表
    const [, logsRes] = await Promise.all([
      getFosterDetail(row.id).then(res => { logDetail.value = res.data }).catch(() => {}),
      getFosterLogs(row.id).catch(() => ({ data: [] })),
    ])
    logList.value = logsRes.data || []
  } catch {
    // ignore
  } finally {
    logLoading.value = false
  }

  // 默认选中今天（如果今天在范围内）
  const today = new Date().toISOString().slice(0, 10)
  selectedDate.value = dateRange.value.includes(today) ? today : (dateRange.value[dateRange.value.length - 1] || '')
  loadFormForDate(selectedDate.value)
}

const loadFormForDate = (date) => {
  selectedDate.value = date
  const existing = logMap.value[date]
  if (existing) {
    logForm.value = {
      foodAmount: existing.foodAmount || '正常',
      stoolStatus: existing.stoolStatus || '正常',
      spiritStatus: existing.spiritStatus || '活泼',
      note: existing.note || '',
      photoUrls: existing.photoUrls ? [...existing.photoUrls] : [],
      videoUrl: existing.videoUrl || '',
    }
  } else {
    logForm.value = { foodAmount: '正常', stoolStatus: '正常', spiritStatus: '活泼', note: '', photoUrls: [], videoUrl: '' }
  }
}

// 照片上传（统一 smartUpload，自动降级）
const uploadPhoto = async (file) => {
  uploading.value = true
  try {
    const result = await smartUpload(file)
    if (logForm.value.photoUrls.length >= 6) {
      ElMessage.warning('最多上传 6 张')
      return
    }
    // 存 accessUrl（可直接用于 <img src>），不是 objectKey
    logForm.value.photoUrls.push(result.accessUrl)
  } catch (err) {
    ElMessage.error('上传失败: ' + (err?.response?.data?.msg || err?.message || '网络错误'))
  } finally {
    uploading.value = false
  }
}

const handlePhotoChange = (e) => {
  const files = Array.from(e.target.files || [])
  const remaining = 6 - logForm.value.photoUrls.length
  if (files.length > remaining) {
    ElMessage.warning(`最多上传 6 张，当前还可上传 ${remaining} 张`)
    return
  }
  for (const f of files) {
    if (f.size > 10 * 1024 * 1024) { ElMessage.warning(`${f.name} 超过 10MB`); continue }
    uploadPhoto(f)
  }
  e.target.value = ''
}

const removePhoto = (i) => { logForm.value.photoUrls.splice(i, 1) }

const onSubmitLog = async () => {
  logSubmitting.value = true
  try {
    await addFosterLog(logRow.value.id, { ...logForm.value })
    ElMessage.success('日志已保存')
    logVisible.value = false
    fetchData()
    // 刷新日志列表
    const logsRes = await getFosterLogs(logRow.value.id)
    logList.value = logsRes.data || []
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '保存失败')
  } finally {
    logSubmitting.value = false
  }
}

// 日期项的状态摘要
const daySummary = (date) => {
  const log = logMap.value[date]
  if (!log) return null
  return `${log.foodAmount || '-'}/${log.stoolStatus || '-'}/${log.spiritStatus || '-'}`
}

// ===== 退房结算 =====
const settleVisible = ref(false)
const settleRow = ref(null)
const settleData = ref(null)
const settleLoading = ref(false)
const settleConfirming = ref(false)

const openSettle = async (row) => {
  settleRow.value = row
  settleVisible.value = true
  settleLoading.value = true
  try {
    const res = await previewSettle(row.id)
    settleData.value = res.data
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '获取结算信息失败')
    settleVisible.value = false
  } finally {
    settleLoading.value = false
  }
}

const onConfirmSettle = async () => {
  try {
    await ElMessageBox.confirm(
      `确认发送账单 ¥${settleData.value?.totalFee || 0} 给宠物主人？发送后将创建待支付订单。`,
      '发送账单确认',
      { confirmButtonText: '确认发送账单', type: 'warning' },
    )
  } catch { return }

  settleConfirming.value = true
  try {
    await confirmSettle(settleRow.value.id)
    ElMessage.success('账单已发送，等待用户支付')
    settleVisible.value = false
    fetchData()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '发送账单失败')
  } finally {
    settleConfirming.value = false
  }
}

onMounted(fetchData)
</script>

<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="header-row">
          <span class="page-title">寄养管理</span>
          <el-tag v-if="store.storeName" type="primary" size="small" effect="plain">{{ store.storeName }}</el-tag>
          <el-button size="small" @click="fetchData" :loading="loading">刷新</el-button>
        </div>
      </template>

      <el-radio-group v-model="filterStatus" size="small" style="margin-bottom: var(--spacing-base)" @change="onFilterChange">
        <el-radio-button :value="20">寄养中</el-radio-button>
        <el-radio-button :value="30">已退房</el-radio-button>
        <el-radio-button :value="null">全部</el-radio-button>
      </el-radio-group>

      <el-skeleton v-if="loading" :rows="5" animated />

      <template v-else-if="error">
        <el-empty description="加载失败">
          <el-button type="primary" @click="fetchData">重试</el-button>
        </el-empty>
      </template>

      <template v-else-if="!list.length">
        <el-empty description="暂无寄养记录" />
      </template>

      <template v-else>
        <el-table :data="list" border>
          <el-table-column label="宠物" width="120">
            <template #default="{ row }">{{ row.petName || `#${row.petId}` }}</template>
          </el-table-column>
          <el-table-column label="入住日期" width="120" align="center">
            <template #default="{ row }">{{ fmtDate(row.checkInDate) }}</template>
          </el-table-column>
          <el-table-column label="预计退房" width="120" align="center">
            <template #default="{ row }">{{ fmtDate(row.expectedCheckOutDate) }}</template>
          </el-table-column>
          <el-table-column label="日租金" width="100" align="right">
            <template #default="{ row }">¥{{ row.dailyFee || 0 }}</template>
          </el-table-column>
          <el-table-column label="状态" width="90" align="center">
            <template #default="{ row }">
              <el-tag :type="statusTag(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" align="center" fixed="right">
            <template #default="{ row }">
              <el-button
                v-if="row.status === 20"
                type="primary" size="small"
                @click="openLog(row)"
              >日志</el-button>
              <el-button
                v-if="row.status === 20 || row.status === 30"
                type="warning" size="small"
                @click="openSettle(row)"
              >结算</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrap">
          <el-pagination
            v-model:current-page="page" :page-size="size" :total="total"
            layout="total, prev, pager, next" @current-change="onPageChange"
          />
        </div>
      </template>
    </el-card>

    <!-- 日志弹窗：时间轴 + 录入 -->
    <el-dialog v-model="logVisible" title="寄养日志" width="720px" destroy-on-close>
      <el-skeleton v-if="logLoading" :rows="6" animated />

      <template v-else-if="logRow">
        <!-- 寄养概览 -->
        <div class="log-overview">
          <div class="overview-item">
            <span class="overview-label">宠物</span>
            <span class="overview-value">{{ logRow.petName || `#${logRow.petId}` }}</span>
          </div>
          <div class="overview-item">
            <span class="overview-label">入住</span>
            <span class="overview-value">{{ logRow.checkInDate }}</span>
          </div>
          <div class="overview-item">
            <span class="overview-label">预计退房</span>
            <span class="overview-value">{{ logRow.expectedCheckOutDate }}</span>
          </div>
          <div class="overview-item">
            <span class="overview-label">已住天数</span>
            <span class="overview-value highlight">{{ dateRange.length }} 天</span>
          </div>
        </div>

        <!-- 日期时间轴 -->
        <div class="timeline-section">
          <div class="timeline-title">每日记录</div>
          <div class="timeline">
            <div
              v-for="date in dateRange" :key="date"
              class="timeline-item"
              :class="{ active: selectedDate === date, logged: !!logMap[date] }"
              @click="loadFormForDate(date)"
            >
              <div class="timeline-dot" />
              <div class="timeline-content">
                <div class="timeline-date">{{ date }}</div>
                <div class="timeline-summary">
                  <template v-if="logMap[date]">
                    <el-tag size="small" type="success">已录入</el-tag>
                    <span class="summary-text">{{ daySummary(date) }}</span>
                  </template>
                  <template v-else>
                    <el-tag size="small" type="info">未录入</el-tag>
                  </template>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 选中日期的录入/编辑表单 -->
        <el-divider />
        <div class="form-title">
          <span>{{ selectedDate }} 日志</span>
          <el-tag v-if="logMap[selectedDate]" size="small" type="warning">编辑模式</el-tag>
          <el-tag v-else size="small">新增模式</el-tag>
        </div>

        <el-form label-width="70px" size="small">
          <el-row :gutter="16">
            <el-col :span="8">
              <el-form-item label="饮食量">
                <el-select v-model="logForm.foodAmount">
                  <el-option label="正常" value="正常" />
                  <el-option label="偏少" value="偏少" />
                  <el-option label="偏多" value="偏多" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="排便">
                <el-select v-model="logForm.stoolStatus">
                  <el-option label="正常" value="正常" />
                  <el-option label="偏软" value="偏软" />
                  <el-option label="腹泻" value="腹泻" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="精神">
                <el-select v-model="logForm.spiritStatus">
                  <el-option label="活泼" value="活泼" />
                  <el-option label="一般" value="一般" />
                  <el-option label="萎靡" value="萎靡" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="备注">
            <el-input v-model="logForm.note" type="textarea" :rows="2" placeholder="选填" maxlength="200" show-word-limit />
          </el-form-item>

          <el-form-item label="照片">
            <div class="photo-grid">
              <div v-for="(url, i) in logForm.photoUrls" :key="url + i" class="photo-item">
                <img :src="url" class="photo-img" />
                <el-icon class="photo-rm" @click="removePhoto(i)"><Close /></el-icon>
              </div>
              <label v-if="logForm.photoUrls.length < 6" class="photo-add" :class="{ disabled: uploading }">
                <input type="file" accept="image/*" multiple hidden @change="handlePhotoChange" />
                <el-icon><Plus /></el-icon>
                <span>{{ uploading ? '上传中...' : '添加' }}</span>
              </label>
            </div>
            <div class="photo-count">{{ logForm.photoUrls.length }}/6</div>
          </el-form-item>
        </el-form>
      </template>

      <template #footer>
        <el-button @click="logVisible = false">关闭</el-button>
        <el-button type="primary" :loading="logSubmitting" @click="onSubmitLog">
          {{ logMap[selectedDate] ? '更新日志' : '提交日志' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 退房结算弹窗 -->
    <el-dialog v-model="settleVisible" title="结算预览" width="480px" destroy-on-close>
      <el-skeleton v-if="settleLoading" :rows="4" animated />
      <template v-else-if="settleData">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="日租金">¥{{ settleData.dailyFee }}</el-descriptions-item>
          <el-descriptions-item label="正常天数">{{ settleData.normalDays }} 天</el-descriptions-item>
          <el-descriptions-item label="正常费用">¥{{ settleData.normalFee }}</el-descriptions-item>
          <el-descriptions-item label="超时天数" v-if="settleData.overtimeDays > 0">
            {{ settleData.overtimeDays }} 天（1.5倍加价）
          </el-descriptions-item>
          <el-descriptions-item label="超时费用" v-if="settleData.overtimeDays > 0">
            ¥{{ settleData.overtimeFee }}
          </el-descriptions-item>
          <el-descriptions-item label="费用总额">
            <span style="font-size:var(--font-lg);font-weight:var(--weight-bold);color:var(--color-danger)">
              ¥{{ settleData.totalFee }}
            </span>
          </el-descriptions-item>
        </el-descriptions>
      </template>
      <template #footer>
        <el-button @click="settleVisible = false">取消</el-button>
        <el-button type="primary" :loading="settleConfirming" @click="onConfirmSettle">确认发送账单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page { padding: 0; }
.page-title { font-size: var(--font-md); font-weight: var(--weight-semibold); }
.header-row { display: flex; align-items: center; gap: var(--spacing-base); }
.pagination-wrap { margin-top: var(--spacing-base); display: flex; justify-content: flex-end; }

/* 寄养概览 */
.log-overview {
  display: flex; gap: var(--spacing-lg); padding: var(--spacing-base);
  background: var(--bg-page); border-radius: var(--border-radius-md);
  margin-bottom: var(--spacing-base);
}
.overview-item { display: flex; flex-direction: column; gap: 2px; }
.overview-label { font-size: var(--font-xs); color: var(--text-secondary); }
.overview-value { font-size: var(--font-base); font-weight: var(--weight-medium); }
.overview-value.highlight { color: var(--color-primary); font-size: var(--font-lg); font-weight: var(--weight-bold); }

/* 时间轴 */
.timeline-section { margin: var(--spacing-base) 0; }
.timeline-title { font-size: var(--font-base); font-weight: var(--weight-semibold); margin-bottom: var(--spacing-sm); }
.timeline {
  max-height: 240px; overflow-y: auto; border: 1px solid var(--border-color);
  border-radius: var(--border-radius-sm);
}
.timeline-item {
  display: flex; align-items: flex-start; gap: var(--spacing-sm);
  padding: var(--spacing-sm) var(--spacing-base); cursor: pointer;
  border-bottom: 1px solid var(--border-color); transition: background var(--transition-fast);
}
.timeline-item:last-child { border-bottom: none; }
.timeline-item:hover { background: var(--bg-stripe); }
.timeline-item.active { background: rgba(64,158,255,0.08); }
.timeline-dot {
  width: 10px; height: 10px; border-radius: 50%; margin-top: 6px; flex-shrink: 0;
  background: var(--text-placeholder); border: 2px solid var(--border-color);
}
.timeline-item.logged .timeline-dot { background: var(--color-success); border-color: var(--color-success); }
.timeline-item.active .timeline-dot { background: var(--color-primary); border-color: var(--color-primary); }
.timeline-content { flex: 1; }
.timeline-date { font-size: var(--font-sm); font-weight: var(--weight-medium); }
.timeline-summary { display: flex; align-items: center; gap: var(--spacing-xs); margin-top: 2px; }
.summary-text { font-size: var(--font-xs); color: var(--text-secondary); }

/* 表单区域 */
.form-title {
  display: flex; align-items: center; gap: var(--spacing-sm);
  font-size: var(--font-base); font-weight: var(--weight-semibold);
  margin-bottom: var(--spacing-base);
}

/* 照片网格 */
.photo-grid { display: flex; flex-wrap: wrap; gap: var(--spacing-sm); }
.photo-item {
  width: 80px; height: 80px; border: 1px solid var(--border-color);
  border-radius: var(--border-radius-sm); position: relative; overflow: hidden;
}
.photo-img { width: 100%; height: 100%; object-fit: cover; }
.photo-rm {
  position: absolute; top: 2px; right: 2px; cursor: pointer;
  color: var(--color-danger); background: rgba(255,255,255,0.8); border-radius: 50%;
}
.photo-add {
  width: 80px; height: 80px; border: 1px dashed var(--border-color);
  border-radius: var(--border-radius-sm); display: flex; flex-direction: column;
  align-items: center; justify-content: center; cursor: pointer;
  color: var(--text-secondary); font-size: var(--font-xs); gap: 2px;
}
.photo-add:hover { border-color: var(--color-primary); color: var(--color-primary); }
.photo-add.disabled { pointer-events: none; opacity: .5; }
.photo-count { font-size: var(--font-xs); color: var(--text-secondary); margin-top: 4px; }
</style>
