<template>
  <div class="foster-detail-page">
    <!-- loading -->
    <el-skeleton v-if="loading" :rows="6" animated />

    <!-- not-found -->
    <div v-else-if="!record" class="state-box">
      <el-empty description="寄养记录不存在">
        <el-button @click="$router.push('/foster')">返回列表</el-button>
      </el-empty>
    </div>

    <template v-else>
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/foster' }">我的寄养</el-breadcrumb-item>
        <el-breadcrumb-item>{{ record.petName }}的寄养</el-breadcrumb-item>
      </el-breadcrumb>

      <!-- 基本信息 -->
      <el-card class="section">
        <template #header><h3>寄养信息</h3></template>
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="宠物">{{ record.petName }}（{{ record.petBreed }}）</el-descriptions-item>
          <el-descriptions-item label="门店">{{ record.storeName }}</el-descriptions-item>
          <el-descriptions-item label="入住日期">{{ record.checkInDate }}</el-descriptions-item>
          <el-descriptions-item label="预计退房">{{ record.expectedCheckOutDate }}</el-descriptions-item>
          <el-descriptions-item v-if="record.actualCheckOutDate" label="实际退房">{{ formatDate(record.actualCheckOutDate) }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusTag(record.status)" size="small">{{ statusLabel(record.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="日租">¥{{ record.dailyFee }}/天</el-descriptions-item>
          <el-descriptions-item label="押金">¥{{ record.deposit }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- Tabs -->
      <el-tabs class="section">
        <el-tab-pane label="每日日志">
          <div v-if="logs.length === 0" style="padding:40px 0;text-align:center">
            <el-empty description="暂无日志" :image-size="60" />
          </div>
          <el-timeline v-else>
            <el-timeline-item v-for="l in logs" :key="l.id" :timestamp="l.date" placement="top">
              <el-card shadow="hover">
                <div class="log-tags">
                  <el-tag :type="foodTag(l.foodAmount)" size="small">饮食：{{ l.foodAmount }}</el-tag>
                  <el-tag :type="stoolTag(l.stoolStatus)" size="small">排便：{{ l.stoolStatus }}</el-tag>
                  <el-tag :type="spiritTag(l.spiritStatus)" size="small">精神：{{ l.spiritStatus }}</el-tag>
                </div>
                <div v-if="l.images?.length" class="log-images">
                  <el-image v-for="(img,i) in l.images" :key="i" :src="img" fit="cover" lazy style="width:80px;height:80px;border-radius:4px" />
                </div>
                <p v-if="l.videoUrl" class="log-video">
                  <el-button link type="primary" size="small" @click="videoUrl = l.videoUrl; showVideo = true"><el-icon><VideoPlay /></el-icon> 查看视频</el-button>
                </p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-tab-pane>
      </el-tabs>

      <!-- 结算状态提示 -->
      <div v-if="record.status === 40" class="settle-bar">
        <el-alert title="账单已生成，请前往订单列表完成支付" type="warning" show-icon :closable="false" />
        <el-button type="primary" size="large" @click="$router.push('/orders')" style="margin-top:12px">
          去支付
        </el-button>
      </div>
      <div v-else-if="record.status === 50" class="settle-bar">
        <el-alert title="寄养已完成" type="success" show-icon :closable="false" />
      </div>

      <!-- 视频弹窗 -->
      <el-dialog v-model="showVideo" title="视频" width="640px">
        <video v-if="videoUrl" :src="videoUrl" controls muted playsinline style="width:100%;max-height:400px" />
      </el-dialog>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { VideoPlay } from '@element-plus/icons-vue'
import { useFosterStore } from '@/stores/foster'
import { getFosterDetail } from '@/api/foster'
import dayjs from 'dayjs'

const route = useRoute()
const fosterStore = useFosterStore()
const id = route.params.id
const loading = ref(true)
const showVideo = ref(false)
const videoUrl = ref('')

const record = ref(null)
const logs = ref([])

function statusLabel(s) { const m = { 10: '待入住', 20: '寄养中', 30: '已退房', 40: '待结算', 50: '已完成', 99: '已取消' }; return m[s] || '未知' }
function statusTag(s) { const m = { 10: 'warning', 20: '', 30: 'success', 40: 'warning', 50: 'success', 99: 'info' }; return m[s] || '' }
function foodTag(v) { const m = { '正常': '', '偏少': 'warning', '偏多': 'danger' }; return m[v] || '' }
function stoolTag(v) { const m = { '正常': '', '偏软': 'warning', '腹泻': 'danger' }; return m[v] || '' }
function spiritTag(v) { const m = { '活泼': 'success', '一般': 'warning', '萎靡': 'danger' }; return m[v] || '' }
function formatDate(iso) { return iso ? dayjs(iso).format('YYYY-MM-DD HH:mm') : '' }

onMounted(async () => {
  loading.value = true
  try {
    const detail = await getFosterDetail(id)
    if (detail) {
      record.value = detail
      logs.value = detail.logs || []
    }
  } catch {
    // fallback: 从 store 中查找
  }
  if (!record.value) {
    const storeRecord = fosterStore.records.find(r => r.id === id)
    if (storeRecord) {
      record.value = storeRecord
      logs.value = []
    }
  }
  loading.value = false
})
</script>

<style scoped>
.foster-detail-page { max-width: var(--content-max-width); margin: 0 auto; padding: 24px 16px 40px; }
.state-box { padding: 80px 0; }
.section { margin-bottom: 16px; }
.section h3 { margin: 0; font-size: 16px; }
.log-tags { display: flex; gap: 8px; margin-bottom: 8px; }
.log-images { display: flex; gap: 8px; margin-top: 8px; }
.log-video { margin: 8px 0 0; }
.final-fee { font-size: 22px; font-weight: 700; color: var(--color-price); }
.settle-bar { margin-top: 16px; text-align: center; }
</style>
