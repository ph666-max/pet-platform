<template>
  <el-card shadow="hover" :body-style="{ padding: 0 }" class="product-card">
    <router-link :to="`/products/${product.id}`" class="card-link">
      <div class="card-image">
        <el-image
          :src="product.images?.[0] || placeholderUrl"
          fit="cover"
          lazy
          class="product-img"
        >
          <template #error>
            <div class="img-placeholder">
              <el-icon :size="40"><PictureFilled /></el-icon>
            </div>
          </template>
        </el-image>
        <el-tag
          v-if="product.originalPrice"
          type="danger"
          size="small"
          class="discount-tag"
        >
          省¥{{ discount }}
        </el-tag>
      </div>

      <div class="card-body">
        <div class="tags-row">
          <el-tag size="small" type="info">{{ categoryLabel }}</el-tag>
          <el-tag size="small">{{ product.brand }}</el-tag>
        </div>

        <h3 class="product-name">{{ product.name }}</h3>

        <div class="rating-row">
          <el-rate
            :model-value="product.rating"
            disabled
            size="small"
            show-score
            :score-template="`${product.rating}`"
          />
          <span class="review-count">{{ product.reviewCount }}条评价</span>
        </div>

        <div class="price-row">
          <span class="price">¥{{ product.price?.toFixed(2) }}</span>
          <span v-if="product.originalPrice" class="original-price">
            ¥{{ product.originalPrice?.toFixed(2) }}
          </span>
        </div>
      </div>
    </router-link>

    <div class="card-footer">
      <el-button
        type="primary"
        circle
        size="small"
        :icon="ShoppingCartFull"
        @click.stop="handleAddCart"
      />
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import { ShoppingCartFull, PictureFilled } from '@element-plus/icons-vue'
import { PRODUCT_CATEGORY_MAP } from '@/utils/constants'
import eventBus from '@/utils/eventBus'

const props = defineProps({
  product: {
    type: Object,
    required: true,
  },
})

const placeholderUrl = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMjAwIiBoZWlnaHQ9IjIwMCIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMTAwJSIgaGVpZ2h0PSIxMDAlIiBmaWxsPSIjZjBmMGYwIi8+PHRleHQgeD0iNTAlIiB5PSI1MCUiIGZvbnQtc2l6ZT0iMTgiIGZpbGw9IiNjMGM0Y2MiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGR5PSIuM2VtIj7lm77niYfliqDovb08L3RleHQ+PC9zdmc+'

const categoryLabel = computed(() => PRODUCT_CATEGORY_MAP[props.product.category] || props.product.category)
const discount = computed(() => {
  if (!props.product.originalPrice) return 0
  return (props.product.originalPrice - props.product.price).toFixed(2)
})

function handleAddCart() {
  eventBus.emit('cart:add', { product: props.product, quantity: 1 })
}
</script>

<style scoped>
.product-card {
  position: relative;
  overflow: hidden;
  transition: transform var(--transition-normal), box-shadow var(--transition-normal);
}
.product-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.card-link {
  text-decoration: none;
  color: inherit;
}

.card-image {
  position: relative;
  aspect-ratio: 1;
  overflow: hidden;
  background: var(--bg-stripe);
}

.product-img {
  width: 100%;
  height: 100%;
}
.product-img :deep(img) {
  object-fit: cover;
}

.img-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-placeholder);
}

.discount-tag {
  position: absolute;
  top: 8px;
  left: 8px;
}

.card-body {
  padding: var(--spacing-md);
}

.tags-row {
  display: flex;
  gap: 4px;
  margin-bottom: 8px;
}

.product-name {
  font-size: var(--el-font-size-base);
  font-weight: var(--el-font-weight-primary);
  margin: 0 0 8px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
  height: 2.8em;
}

.rating-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.review-count {
  font-size: var(--el-font-size-extra-small);
  color: var(--text-secondary);
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.price {
  font-size: var(--el-font-size-large);
  font-weight: 700;
  color: var(--color-price);
}

.original-price {
  font-size: var(--el-font-size-extra-small);
  color: var(--text-placeholder);
  text-decoration: line-through;
}

.card-footer {
  position: absolute;
  bottom: 12px;
  right: 12px;
  z-index: 2;
}
</style>
