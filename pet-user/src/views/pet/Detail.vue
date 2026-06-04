<template>
  <div class="pet-detail-page">
    <el-breadcrumb class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/pets' }">活体宠物列表</el-breadcrumb-item>
      <el-breadcrumb-item>{{ pet?.name || '加载中...' }}</el-breadcrumb-item>
    </el-breadcrumb>

    <!-- loading -->
    <el-skeleton v-if="loading" :rows="8" animated />

    <!-- not-found -->
    <div v-else-if="!pet" class="state-box">
      <el-empty description="宠物不存在或已下架">
        <el-button @click="$router.push('/pets')">返回列表</el-button>
      </el-empty>
    </div>

    <!-- error -->
    <div v-else-if="error" class="state-box">
      <el-empty description="加载失败">
        <el-button type="primary" @click="fetchDetail">重试</el-button>
      </el-empty>
    </div>

    <!-- success -->
    <template v-else>
      <el-row :gutter="24">
        <!-- 媒体区 -->
        <el-col :span="12">
          <!-- 视频播放中 -->
          <div v-if="videoState === 'loading' || videoState === 'playing'" class="video-container">
            <video
              ref="videoRef"
              :src="pet.videoUrl"
              muted
              playsinline
              controls
              class="pet-video"
              @loadeddata="onLoaded"
              @ended="onEnded"
              @error="onError"
            />
          </div>

          <!-- 视频错误降级 -->
          <div v-else-if="videoState === 'error'" class="video-error">
            <el-image :src="pet.images[selectedImage]" fit="cover" lazy class="main-image" />
            <el-tag type="warning" class="video-error-tag">视频暂不可用</el-tag>
          </div>

          <!-- 图片轮播 -->
          <el-carousel v-else :interval="4000" height="400px" @change="onCarouselChange">
            <el-carousel-item v-for="(img, idx) in pet.images" :key="idx">
              <el-image :src="img" fit="cover" lazy class="carousel-img" />
            </el-carousel-item>
          </el-carousel>

          <!-- 缩略图 + 播放按钮 -->
          <div class="thumbnail-row">
            <button
              v-for="(img, idx) in pet.images"
              :key="idx"
              class="thumb-btn"
              :class="{ active: idx === selectedImage && videoState === 'idle' }"
              @click="selectImage(idx)"
            >
              <el-image :src="img" fit="cover" lazy class="thumb-img" />
            </button>
            <button
              v-if="videoState === 'idle'"
              class="thumb-btn video-btn"
              @click="play"
            >
              <el-icon :size="24"><VideoPlay /></el-icon>
            </button>
          </div>
        </el-col>

        <!-- 信息区 -->
        <el-col :span="12">
          <div class="tags-row">
            <el-tag>{{ pet.species === 'dog' ? '犬' : '猫' }}</el-tag>
            <el-tag type="info">{{ pet.breed }}</el-tag>
            <el-tag type="success">{{ pet.healthStatus }}</el-tag>
          </div>

          <h1 class="pet-name">{{ pet.name }}</h1>
          <p class="pet-meta">{{ pet.gender === 'male' ? '公' : '母' }} · {{ pet.age }}岁</p>

          <el-card shadow="never" class="price-card">
            <span class="price">¥{{ pet.price?.toLocaleString() }}</span>
          </el-card>

          <el-card shadow="never" class="id-card">
            <template #header><span>宠物身份证</span></template>
            <el-descriptions :column="1" border>
              <el-descriptions-item label="芯片号">{{ pet.chipId }}</el-descriptions-item>
              <el-descriptions-item label="血统证书">{{ pet.pedigree || '无' }}</el-descriptions-item>
              <el-descriptions-item label="疫苗接种">已完成 {{ pet.vaccineRecords?.length || 0 }} 次</el-descriptions-item>
            </el-descriptions>
          </el-card>

          <div class="action-row">
            <el-button type="primary" size="large" @click="showContact = true">
              <el-icon><Phone /></el-icon> 咨询购买
            </el-button>
            <el-button size="large" @click="favStore.togglePet(pet)">
              <el-icon><Star v-if="!favStore.isPetFav(pet?.id)" /><StarFilled v-else color="#E6A23C" /></el-icon>
            </el-button>
            <el-button size="large" @click="handleShare">
              <el-icon><Share /></el-icon>
            </el-button>
          </div>

          <div class="guarantees">
            <div v-for="g in guarantees" :key="g" class="guarantee-item">
              <el-icon color="#67C23A"><Check /></el-icon>
              <span>{{ g }}</span>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- Tabs -->
      <el-tabs class="detail-tabs">
        <el-tab-pane label="详细介绍">
          <p class="desc-text">{{ pet.description }}</p>
        </el-tab-pane>

        <el-tab-pane label="疫苗记录">
          <el-timeline v-if="pet.vaccineRecords?.length">
            <el-timeline-item
              v-for="record in pet.vaccineRecords"
              :key="record.id"
              :timestamp="record.date"
              placement="top"
            >
              <p class="vaccine-name">{{ record.name }}</p>
              <p class="vaccine-meta">接种医院：{{ record.hospital }}</p>
              <p v-if="record.nextDate" class="vaccine-next">下次接种：{{ record.nextDate }}</p>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无疫苗接种记录" />
        </el-tab-pane>

        <el-tab-pane label="血统证书">
          <template v-if="pet.pedigree">
            <el-result icon="success" title="血统证书" :sub-title="pet.pedigree">
              <template #extra>
                <p class="cert-note">该证书可在官方网站查询验证</p>
              </template>
            </el-result>
          </template>
          <el-empty v-else description="该宠物暂无血统证书" />
        </el-tab-pane>
      </el-tabs>
    </template>

    <!-- 咨询弹窗 -->
    <el-dialog v-model="showContact" title="联系我们" width="420px">
      <div class="contact-info">
        <div class="contact-item">
          <span class="label">客服热线</span>
          <span class="value">400-888-9999</span>
        </div>
        <div class="contact-item">
          <span class="label">门店地址</span>
          <span class="value">北京市朝阳区宠物街88号</span>
        </div>
        <p class="work-time">工作时间：周一至周日 9:00-21:00</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { VideoPlay, Phone, Star, StarFilled, Share, Check } from '@element-plus/icons-vue'
import { useFavoriteStore } from '@/stores/favorite'
import { getLivePetDetail } from '@/api/livepet'
import { useVideoPlayer } from '@/composables/useVideoPlayer'

const route = useRoute()
const favStore = useFavoriteStore()
const pet = ref(null)
const loading = ref(false)
const error = ref(false)
const selectedImage = ref(0)
const showContact = ref(false)

const { state: videoState, play, onLoaded, onEnded, onError } = useVideoPlayer()

const guarantees = [
  '健康保障30天',
  '疫苗接种完整',
  '血统证书可查',
  '芯片号全国联网',
]

async function fetchDetail() {
  loading.value = true
  error.value = false
  try {
    pet.value = await getLivePetDetail(route.params.id)
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
}

function selectImage(idx) {
  selectedImage.value = idx
}

function onCarouselChange(idx) {
  selectedImage.value = idx
}

async function handleShare() {
  try {
    await navigator.clipboard.writeText(window.location.href)
    ElMessage.success('链接已复制到剪贴板')
  } catch {
    const input = document.createElement('input')
    input.value = window.location.href
    document.body.appendChild(input)
    input.select()
    document.execCommand('copy')
    document.body.removeChild(input)
    ElMessage.success('链接已复制到剪贴板')
  }
}

watch(() => route.params.id, fetchDetail, { immediate: true })
</script>

<style scoped>
.pet-detail-page {
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: 24px 16px;
}
.breadcrumb { margin-bottom: 24px; }
.state-box { padding: 80px 0; }

.main-image, .carousel-img { width: 100%; height: 100%; }
.carousel-img :deep(img) { object-fit: cover; }

.video-container { aspect-ratio: 1; max-height: 400px; }
.pet-video { width: 100%; height: 100%; object-fit: contain; background: #000; }

.video-error { position: relative; }
.video-error-tag { position: absolute; top: 50%; left: 50%; transform: translate(-50%, -50%); }

.thumbnail-row { display: flex; gap: 8px; margin-top: 12px; }
.thumb-btn {
  width: 64px; height: 64px; border: 2px solid transparent; border-radius: 4px;
  overflow: hidden; cursor: pointer; padding: 0; background: none;
}
.thumb-btn.active { border-color: var(--el-color-primary); }
.thumb-img { width: 100%; height: 100%; }
.thumb-img :deep(img) { object-fit: cover; }
.video-btn {
  display: flex; align-items: center; justify-content: center;
  background: var(--bg-stripe); color: var(--text-secondary);
}

.tags-row { display: flex; gap: 8px; margin-bottom: 16px; }
.pet-name { font-size: 28px; font-weight: 700; margin: 0 0 8px; }
.pet-meta { color: var(--text-secondary); margin: 0 0 20px; }
.price-card { margin-bottom: 16px; }
.price { font-size: 32px; font-weight: 700; color: var(--color-price); }
.id-card { margin-bottom: 20px; }

.action-row { display: flex; gap: 12px; margin-bottom: 24px; }

.guarantees { display: grid; grid-template-columns: 1fr 1fr; gap: 8px; }
.guarantee-item { display: flex; align-items: center; gap: 6px; font-size: var(--el-font-size-small); color: var(--text-regular); }

.detail-tabs { margin-top: 40px; }
.desc-text { line-height: 1.8; color: var(--text-regular); }
.vaccine-name { font-weight: 600; margin: 0 0 4px; }
.vaccine-meta { margin: 0 0 4px; color: var(--text-secondary); font-size: var(--el-font-size-small); }
.vaccine-next { margin: 0; color: var(--el-color-primary); font-size: var(--el-font-size-small); }
.cert-note { color: var(--text-secondary); font-size: var(--el-font-size-small); }

.contact-info { padding: 8px 0; }
.contact-item { display: flex; justify-content: space-between; padding: 12px; background: var(--bg-stripe); border-radius: 8px; margin-bottom: 12px; }
.contact-item .label { color: var(--text-secondary); font-size: var(--el-font-size-small); }
.contact-item .value { font-weight: 600; }
.work-time { color: var(--text-secondary); font-size: var(--el-font-size-small); text-align: center; }
</style>
