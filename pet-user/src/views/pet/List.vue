<template>
  <div class="pet-page">
    <div class="page-header">
      <h1>活体宠物</h1>
      <p class="subtitle">一宠一码，血统可溯，每只宠物都有独立身份证明</p>
    </div>

    <el-alert
      title="一宠一码，健康有保障"
      type="info"
      show-icon
      :closable="false"
      class="info-banner"
    >
      <template #default>
        <p>每只宠物都配备独立芯片号、血统证书、完整疫苗接种记录及全方位品相视频。我们承诺所有宠物均来自正规繁育基地，健康保障，让您放心选购。</p>
      </template>
    </el-alert>

    <!-- loading -->
    <el-skeleton v-if="loading && pets.length === 0" :rows="4" animated />

    <!-- error -->
    <div v-else-if="error" class="state-box">
      <el-empty description="加载失败">
        <el-button type="primary" @click="fetchPets">重试</el-button>
      </el-empty>
    </div>

    <!-- empty -->
    <div v-else-if="pets.length === 0" class="state-box">
      <el-empty description="暂无活体宠物在售" />
    </div>

    <!-- success -->
    <template v-else>
      <el-row :gutter="16">
        <el-col v-for="pet in pets" :key="pet.id" :span="6">
          <PetCard :pet="pet" />
        </el-col>
      </el-row>

      <div class="pagination-wrap">
        <el-pagination
          :current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="handlePageChange"
        />
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { getLivePetList } from '@/api/livepet'
import PetCard from '@/components/pet/PetCard.vue'

const pets = ref([])
const total = ref(0)
const loading = ref(false)
const error = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)

async function fetchPets() {
  loading.value = true
  error.value = false
  try {
    const data = await getLivePetList({ page: currentPage.value, size: pageSize.value })
    pets.value = data.records || []
    total.value = data.total || 0
  } catch {
    error.value = true
  } finally {
    loading.value = false
  }
}

function handlePageChange(page) {
  currentPage.value = page
  fetchPets()
}

fetchPets()
</script>

<style scoped>
.pet-page {
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: 24px 16px;
}
.page-header { margin-bottom: 24px; }
.page-header h1 { font-size: 24px; font-weight: 700; margin: 0 0 8px; color: var(--text-primary); }
.subtitle { margin: 0; color: var(--text-secondary); }
.info-banner { margin-bottom: 24px; }
.info-banner p { margin: 0; font-size: var(--el-font-size-small); }
.state-box { padding: 80px 0; }
.el-col { margin-bottom: 16px; }
.pagination-wrap { display: flex; justify-content: center; padding: 16px 0; }
</style>
