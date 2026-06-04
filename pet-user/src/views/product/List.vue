<template>
  <div class="product-page">
    <div class="page-header">
      <h1>商品中心</h1>
      <p class="subtitle">精选优质宠物用品，为爱宠提供最好的呵护</p>
    </div>

    <el-row :gutter="20">
      <el-col :span="5">
        <ProductFilter
          :model-value="filterModel"
          :categories="categories"
          :brands="brands"
          :price-ranges="priceRanges"
          @update:categories="onCategoriesChange"
          @update:brands="onBrandsChange"
          @update:price-range="onPriceRangeChange"
          @clear="clearFilters"
        />
      </el-col>

      <el-col :span="19">
        <div class="toolbar">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索商品..."
            clearable
            class="search-input"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <el-radio-group
            :model-value="sortOption"
            size="small"
            @change="handleSortChange"
          >
            <el-radio-button
              v-for="opt in sortOptions"
              :key="opt.value"
              :value="opt.value"
            >
              {{ opt.label }}
            </el-radio-button>
          </el-radio-group>

          <span class="result-count">共 {{ total }} 件商品</span>
        </div>

        <!-- 激活的筛选标签 -->
        <div v-if="hasActiveFilters" class="active-filters">
          <el-tag
            v-for="cat in selectedCategories"
            :key="cat"
            closable
            @close="removeCategory(cat)"
          >
            {{ categories.find(c => c.value === cat)?.label }}
          </el-tag>
          <el-tag
            v-for="brand in selectedBrands"
            :key="brand"
            closable
            @close="removeBrand(brand)"
          >
            {{ brand }}
          </el-tag>
          <el-tag
            v-if="selectedPriceRange !== 'all'"
            closable
            @close="resetPriceRange"
          >
            {{ activePriceRange.label }}
          </el-tag>
        </div>

        <!-- loading -->
        <el-skeleton v-if="loading && products.length === 0" :rows="6" animated />

        <!-- error -->
        <div v-else-if="error" class="state-box">
          <el-empty description="加载失败">
            <el-button type="primary" @click="fetchProducts">重试</el-button>
          </el-empty>
        </div>

        <!-- empty -->
        <div v-else-if="products.length === 0" class="state-box">
          <el-empty :description="hasActiveFilters ? '没有找到符合条件的商品' : '暂无商品'">
            <el-button v-if="hasActiveFilters" @click="clearFilters">清除筛选</el-button>
          </el-empty>
        </div>

        <!-- success -->
        <template v-else>
          <el-row :gutter="16">
            <el-col v-for="product in products" :key="product.id" :span="8">
              <ProductCard :product="product" />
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
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Search } from '@element-plus/icons-vue'
import ProductFilter from '@/components/product/ProductFilter.vue'
import ProductCard from '@/components/product/ProductCard.vue'
import { useProduct } from '@/composables/useProduct'

const {
  searchKeyword,
  selectedCategories,
  selectedBrands,
  selectedPriceRange,
  sortOption,
  products,
  total,
  loading,
  error,
  currentPage,
  pageSize,
  hasActiveFilters,
  activePriceRange,
  priceRanges,
  brands,
  categories,
  sortOptions,
  fetchProducts,
  clearFilters,
  handlePageChange,
  handleSortChange,
} = useProduct()

const filterModel = computed(() => ({
  categories: selectedCategories.value,
  brands: selectedBrands.value,
  priceRange: selectedPriceRange.value,
}))

function onCategoriesChange(vals) { selectedCategories.value = vals; currentPage.value = 1; fetchProducts() }
function onBrandsChange(vals) { selectedBrands.value = vals; currentPage.value = 1; fetchProducts() }
function onPriceRangeChange(range) { selectedPriceRange.value = range; currentPage.value = 1; fetchProducts() }
function removeCategory(cat) { selectedCategories.value = selectedCategories.value.filter(c => c !== cat); fetchProducts() }
function removeBrand(brand) { selectedBrands.value = selectedBrands.value.filter(b => b !== brand); fetchProducts() }
function resetPriceRange() { selectedPriceRange.value = 'all'; fetchProducts() }

fetchProducts()
</script>

<style scoped>
.product-page {
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: 24px 16px;
}

.page-header { margin-bottom: 24px; }
.page-header h1 { font-size: 24px; font-weight: 700; margin: 0 0 8px; color: var(--text-primary); }
.subtitle { margin: 0; color: var(--text-secondary); font-size: var(--el-font-size-base); }

.toolbar {
  display: flex; align-items: center; gap: 16px; margin-bottom: 16px;
}
.search-input { width: 280px; }
.result-count { font-size: var(--el-font-size-small); color: var(--text-secondary); white-space: nowrap; }

.active-filters { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 16px; }

.state-box { padding: 80px 0; }

.el-col { margin-bottom: 16px; }

.pagination-wrap { display: flex; justify-content: center; padding: 16px 0; }
</style>
