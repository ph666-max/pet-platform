<template>
  <el-card shadow="hover" :body-style="{ padding: 0 }" class="pet-card">
    <router-link :to="`/pets/${pet.id}`">
      <div class="card-image">
        <el-image
          :src="pet.images?.[0] || placeholderUrl"
          fit="cover"
          lazy
          class="pet-img"
        >
          <template #error>
            <div class="img-placeholder">
              <el-icon :size="40"><PictureFilled /></el-icon>
            </div>
          </template>
        </el-image>
        <div class="gradient-overlay" />
        <div class="image-meta">
          <el-tag size="small" class="species-tag">
            {{ pet.species === 'dog' ? '犬' : '猫' }}
          </el-tag>
          <el-tag size="small" type="success" class="health-tag">
            {{ pet.healthStatus }}
          </el-tag>
          <h3 class="pet-name">{{ pet.name }}</h3>
        </div>
      </div>
    </router-link>

    <div class="card-body">
      <p class="breed-line">{{ pet.breed }} · {{ pet.gender === 'male' ? '公' : '母' }} · {{ pet.age }}岁</p>

      <div class="price-row">
        <span class="price">¥{{ pet.price?.toLocaleString() }}</span>
      </div>

      <el-tag size="small" type="info" class="chip-tag">
        芯片号: {{ pet.chipId }}
      </el-tag>
    </div>

    <div class="card-footer">
      <router-link :to="`/pets/${pet.id}`">
        <el-button type="primary" class="view-btn">查看详情</el-button>
      </router-link>
    </div>
  </el-card>
</template>

<script setup>
import { PictureFilled } from '@element-plus/icons-vue'

defineProps({
  pet: {
    type: Object,
    required: true,
  },
})

const placeholderUrl = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMTAwJSIgaGVpZ2h0PSIxMDAlIiBmaWxsPSIjZjBmMGYwIi8+PHRleHQgeD0iNTAlIiB5PSI1MCUiIGZvbnQtc2l6ZT0iMTgiIGZpbGw9IiNjMGM0Y2MiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGR5PSIuM2VtIj7lm77niYfliqDovb08L3RleHQ+PC9zdmc+'
</script>

<style scoped>
.pet-card {
  overflow: hidden;
  transition: transform var(--transition-normal), box-shadow var(--transition-normal);
}
.pet-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.card-image {
  position: relative;
  aspect-ratio: 1;
  overflow: hidden;
}
.pet-img { width: 100%; height: 100%; }
.pet-img :deep(img) { object-fit: cover; }
.img-placeholder {
  width: 100%; height: 100%;
  display: flex; align-items: center; justify-content: center;
  color: var(--text-placeholder);
}

.gradient-overlay {
  position: absolute; bottom: 0; left: 0; right: 0; height: 50%;
  background: linear-gradient(to top, rgba(0,0,0,0.6), transparent);
}

.image-meta {
  position: absolute; bottom: 12px; left: 12px; right: 12px;
}
.species-tag { margin-right: 4px; }
.pet-name {
  color: #fff; font-size: 18px; font-weight: 600;
  margin: 6px 0 0; text-shadow: 0 1px 2px rgba(0,0,0,0.5);
}

.card-body { padding: 12px; }
.breed-line { margin: 0 0 8px; color: var(--text-secondary); font-size: var(--el-font-size-small); }

.price-row { margin-bottom: 8px; }
.price { font-size: 20px; font-weight: 700; color: var(--color-price); }

.chip-tag { margin-bottom: 8px; }

.card-footer { padding: 0 12px 12px; }
.view-btn { width: 100%; }
</style>
