<template>
  <div class="service-page">
    <div class="page-header">
      <h1>服务预约</h1>
      <p class="subtitle">专业团队，贴心服务，让爱宠享受最好的照顾</p>
    </div>

    <el-row :gutter="16" class="type-grid">
      <el-col v-for="t in serviceTypes" :key="t.type" :span="4">
        <el-card shadow="hover" class="type-card" :class="{ active: activeType === t.type }" @click="activeType = t.type">
          <div class="type-icon"><el-icon :size="28"><component :is="t.icon" /></el-icon></div>
          <h3>{{ t.label }}</h3>
        </el-card>
      </el-col>
    </el-row>

    <!-- loading -->
    <el-skeleton v-if="loading" :rows="3" animated />

    <!-- error -->
    <div v-else-if="error" class="state-box">
      <el-empty description="加载失败"><el-button type="primary" @click="fetchServices">重试</el-button></el-empty>
    </div>

    <!-- empty -->
    <div v-else-if="filteredServices.length === 0" class="state-box">
      <el-empty description="暂无服务" />
    </div>

    <!-- success -->
    <template v-else>
      <ServiceCard v-for="s in filteredServices" :key="s.id" :service="s" />
    </template>

    <!-- 为什么选择我们 -->
    <el-card class="why-us" shadow="never">
      <h2 class="why-title">为什么选择我们</h2>
      <el-row :gutter="24">
        <el-col v-for="w in whyUs" :key="w.title" :span="8" class="why-item">
          <el-icon :size="32" color="#409EFF"><component :is="w.icon" /></el-icon>
          <h4>{{ w.title }}</h4>
          <p>{{ w.desc }}</p>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Scissor, Clock, HomeFilled, Guide } from '@element-plus/icons-vue'
import ServiceCard from '@/components/service/ServiceCard.vue'

const services = ref([])
const loading = ref(false)
const error = ref(false)
const activeType = ref('')

const serviceTypes = [
  { type: '', label: '全部', icon: HomeFilled },
  { type: 'grooming', label: '宠物美容', icon: Scissor },
  { type: 'bath', label: '宠物洗澡', icon: Clock },
  { type: 'boarding', label: '宠物寄养', icon: HomeFilled },
  { type: 'vaccine', label: '疫苗接种', icon: Guide },
]

const filteredServices = computed(() =>
  activeType.value ? services.value.filter(s => s.type === activeType.value) : services.value,
)

const whyUs = [
  { icon: Scissor, title: '专业团队', desc: '持证美容师，经验丰富，技术精湛' },
  { icon: Clock, title: '安全卫生', desc: '进口设备，严格消毒，安全放心' },
  { icon: HomeFilled, title: '舒适环境', desc: '宽敞明亮，温馨舒适，让宠物放松' },
]

async function fetchServices() {
  loading.value = true; error.value = false
  try {
    const { getServiceList } = await import('@/api/service')
    const data = await getServiceList()
    if (Array.isArray(data)) services.value = data
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
}
fetchServices()
</script>

<style scoped>
.service-page { max-width: var(--content-max-width); margin: 0 auto; padding: 24px 16px; }
.page-header { margin-bottom: 24px; }
.page-header h1 { font-size: 24px; font-weight: 700; margin: 0 0 8px; }
.subtitle { color: var(--text-secondary); margin: 0; }

.type-grid { margin-bottom: 32px; }
.type-card { text-align: center; padding: 20px; cursor: pointer; transition: all var(--transition-fast); }
.type-card:hover, .type-card.active { border-color: var(--el-color-primary); background: #ecf5ff; }
.type-icon { margin-bottom: 8px; color: var(--el-color-primary); }
.type-card h3 { margin: 0; font-size: 16px; }

.state-box { padding: 60px 0; }

.why-us { margin-top: 48px; padding: 40px; background: #ecf5ff; border: 1px solid #d9ecff; }
.why-title { text-align: center; margin: 0 0 32px; }
.why-item { text-align: center; }
.why-item h4 { margin: 12px 0 8px; }
.why-item p { color: var(--text-secondary); font-size: var(--el-font-size-small); margin: 0; }
</style>
