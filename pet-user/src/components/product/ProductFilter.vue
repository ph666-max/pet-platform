<template>
  <div class="product-filter">
    <el-card shadow="never">
      <template #header>
        <span class="filter-title">商品分类</span>
      </template>
      <el-checkbox-group
        :model-value="modelValue.categories"
        class="filter-group"
        @update:model-value="$emit('update:categories', $event)"
      >
        <el-checkbox
          v-for="cat in categories"
          :key="cat.value"
          :label="cat.value"
        >
          {{ cat.label }}
        </el-checkbox>
      </el-checkbox-group>
      <el-empty v-if="categories.length === 0" description="暂无分类" :image-size="40" />
    </el-card>

    <el-card shadow="never">
      <template #header>
        <span class="filter-title">品牌</span>
      </template>
      <el-checkbox-group
        :model-value="modelValue.brands"
        class="filter-group"
        @update:model-value="$emit('update:brands', $event)"
      >
        <el-checkbox
          v-for="brand in brands"
          :key="brand"
          :label="brand"
        >
          {{ brand }}
        </el-checkbox>
      </el-checkbox-group>
      <el-empty v-if="brands.length === 0" description="暂无品牌" :image-size="40" />
    </el-card>

    <el-card shadow="never">
      <template #header>
        <span class="filter-title">价格区间</span>
      </template>
      <el-radio-group
        :model-value="modelValue.priceRange"
        class="filter-group price-group"
        @update:model-value="$emit('update:priceRange', $event)"
      >
        <el-radio
          v-for="range in priceRanges"
          :key="range.value"
          :value="range.value"
        >
          {{ range.label }}
        </el-radio>
      </el-radio-group>
    </el-card>

    <el-button
      v-if="hasActiveFilters"
      class="clear-btn"
      @click="$emit('clear')"
    >
      清除筛选
    </el-button>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  modelValue: {
    type: Object,
    required: true,
  },
  categories: {
    type: Array,
    default: () => [],
  },
  brands: {
    type: Array,
    default: () => [],
  },
  priceRanges: {
    type: Array,
    default: () => [],
  },
})

defineEmits(['update:categories', 'update:brands', 'update:priceRange', 'clear'])

const hasActiveFilters = computed(() =>
  props.modelValue.categories?.length > 0
  || props.modelValue.brands?.length > 0
  || props.modelValue.priceRange?.min > 0,
)
</script>

<style scoped>
.product-filter {
  display: flex;
  flex-direction: column;
  gap: var(--card-gap);
}

.filter-title {
  font-weight: var(--el-font-weight-primary);
}

.filter-group {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
}

.price-group {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 10px;
}

.price-group :deep(.el-radio) {
  margin-right: 0;
  height: auto;
  white-space: nowrap;
}

.clear-btn {
  width: 100%;
}
</style>
