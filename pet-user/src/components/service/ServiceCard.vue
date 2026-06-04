<template>
  <el-card shadow="hover" class="service-card">
    <div class="service-inner">
      <div class="service-img">
        <el-image
          :src="coverImage"
          fit="cover"
          lazy
          style="width:100%;height:100%"
        >
          <template #error>
            <div class="img-fallback">
              <el-icon :size="32"><PictureFilled /></el-icon>
            </div>
          </template>
        </el-image>
      </div>

      <div class="service-body">
        <div class="service-tags">
          <el-tag size="small" :type="typeTagType">{{ typeLabel }}</el-tag>
        </div>

        <h3 class="service-name">{{ service.name }}</h3>
        <p class="service-desc">{{ service.description }}</p>

        <div class="service-meta">
          <span class="meta-item">
            <el-icon><Clock /></el-icon>
            {{ durationText }}
          </span>
          <el-rate :model-value="4.9" disabled size="small" show-score :score-template="'4.9'" />
        </div>

        <div class="service-bottom">
          <span class="price">
            ¥{{ service.price }}
            <span class="price-unit">{{ service.type === 'boarding' ? '/天' : '/次' }}</span>
          </span>
          <el-button type="primary" size="large" @click="handleBook">
            立即预约
          </el-button>
        </div>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { PictureFilled, Clock } from '@element-plus/icons-vue'
import { SERVICE_TYPE_MAP } from '@/utils/constants'
import { useAuthStore } from '@/stores/auth'
import { useUIStore } from '@/stores/ui'
import { getMyPets } from '@/api/pet'

const props = defineProps({
  service: { type: Object, required: true },
})

const router = useRouter()
const authStore = useAuthStore()
const uiStore = useUIStore()

async function handleBook() {
  // 未登录 → 弹登录框
  if (!authStore.isLoggedIn) {
    uiStore.openLogin()
    return
  }

  // 寄养类直接跳寄养页
  if (props.service.type === 'boarding') {
    router.push('/foster')
    return
  }

  // 查数据库：用户有没有宠物
  try {
    const pets = await getMyPets()
    if (!Array.isArray(pets) || pets.length === 0) {
      // 没有宠物 → 提醒先添加
      ElMessageBox.confirm(
        '预约服务需要先添加宠物信息，请先添加您的宠物。',
        '暂无宠物',
        {
          confirmButtonText: '去添加宠物',
          cancelButtonText: '取消',
          type: 'warning',
        },
      ).then(() => {
        router.push('/profile/pets')
      }).catch(() => {})
      return
    }
  } catch {
    // 接口异常也放行，让预约页自己处理
  }

  // 有宠物 → 跳预约页
  router.push(`/services/book?service=${props.service.id}`)
}

const placeholder = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjEwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMTAwJSIgaGVpZ2h0PSIxMDAlIiBmaWxsPSIjZjBmMGYwIi8+PHRleHQgeD0iNTAlIiB5PSI1MCUiIGZvbnQtc2l6ZT0iMTgiIGZpbGw9IiNjMGM0Y2MiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGR5PSIuM2VtIj7lm77niYfliqDovb08L3RleHQ+PC9zdmc+'

// images 可能是 JSON 字符串或数组，统一解析为数组
const imageList = computed(() => {
  const raw = props.service.images
  if (!raw) return []
  if (Array.isArray(raw)) return raw
  try { return JSON.parse(raw) } catch { return [] }
})

const coverImage = computed(() => imageList.value[0] || placeholder)

const typeLabel = computed(() => SERVICE_TYPE_MAP[props.service.type] || props.service.type)

const typeTagType = computed(() => {
  const map = { grooming: '', bath: 'success', boarding: 'warning', vaccine: 'danger' }
  return map[props.service.type] || ''
})

const durationText = computed(() => {
  const d = props.service.duration
  return d >= 1440 ? `${d / 1440}天` : `${d}分钟`
})
</script>

<style scoped>
.service-card {
  margin-bottom: 16px;
  transition: transform var(--transition-normal), box-shadow var(--transition-normal);
}
.service-card:hover {
  transform: scale(1.02);
  box-shadow: var(--shadow-lg);
}
.service-inner { display: flex; }

.service-img {
  width: 220px; height: 160px; flex-shrink: 0;
  overflow: hidden; border-radius: 4px 0 0 4px;
}
.img-fallback {
  width: 100%; height: 100%;
  display: flex; align-items: center; justify-content: center;
  color: var(--text-placeholder); background: var(--bg-stripe);
}

.service-body {
  flex: 1; padding: 16px 20px;
  display: flex; flex-direction: column;
}
.service-tags { margin-bottom: 8px; }
.service-name { font-size: 18px; font-weight: 600; margin: 0 0 8px; }
.service-desc {
  margin: 0 0 12px; color: var(--text-secondary);
  font-size: var(--el-font-size-small);
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical;
  overflow: hidden;
}
.service-meta {
  display: flex; align-items: center; gap: 24px;
  margin-bottom: 12px;
}
.meta-item { display: flex; align-items: center; gap: 4px; color: var(--text-secondary); font-size: var(--el-font-size-small); }
.service-bottom {
  display: flex; align-items: center; justify-content: space-between;
  margin-top: auto;
}
.price { font-size: 22px; font-weight: 700; color: var(--color-price); }
.price-unit { font-size: var(--el-font-size-small); font-weight: 400; color: var(--text-secondary); }
</style>
