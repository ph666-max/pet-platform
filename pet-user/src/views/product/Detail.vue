<template>
  <div class="detail-page">
    <!-- loading -->
    <template v-if="loading">
      <div class="skeleton-area">
        <el-skeleton :rows="8" animated />
      </div>
    </template>

    <!-- error -->
    <div v-else-if="error" class="state-box">
      <el-empty description="加载失败">
        <el-button type="primary" @click="fetch">重试</el-button>
      </el-empty>
    </div>

    <!-- not-found -->
    <div v-else-if="!product" class="state-box">
      <el-empty description="商品不存在或已下架">
        <el-button @click="$router.push('/products')">返回商品列表</el-button>
      </el-empty>
    </div>

    <!-- success -->
    <template v-else>
      <!-- 面包屑 -->
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/products' }">商品中心</el-breadcrumb-item>
        <el-breadcrumb-item>{{ PRODUCT_CATEGORY_MAP[product.category] || product.category }}</el-breadcrumb-item>
        <el-breadcrumb-item>{{ product.name }}</el-breadcrumb-item>
      </el-breadcrumb>

      <el-row :gutter="40" class="main-row">
        <!-- 左侧 — 媒体区 -->
        <el-col :span="12">
          <el-carousel :initial-index="selectedImage" @change="selectImage" indicator-position="none" class="carousel">
            <el-carousel-item v-for="(img, i) in product.images" :key="i">
              <el-image :src="img" fit="cover" lazy class="carousel-img" :preview-src-list="product.images" :initial-index="i" />
            </el-carousel-item>
          </el-carousel>
          <div class="thumbnails" v-if="product.images?.length > 1">
            <div
              v-for="(img, i) in product.images"
              :key="i"
              class="thumb"
              :class="{ active: i === selectedImage }"
              @click="selectImage(i)"
            >
              <el-image :src="img" fit="cover" lazy style="width:60px;height:60px" />
            </div>
          </div>
        </el-col>

        <!-- 右侧 — 信息区 -->
        <el-col :span="12">
          <div class="tags">
            <el-tag>{{ PRODUCT_CATEGORY_MAP[product.category] || product.category }}</el-tag>
            <el-tag type="info">{{ product.brand }}</el-tag>
          </div>

          <h1 class="product-name">{{ product.name }}</h1>

          <div class="rating-row">
            <el-rate :model-value="product.rating" disabled show-score :score-template="String(product.rating)" size="small" />
            <span class="review-count">{{ product.reviewCount }} 条评价</span>
            <span class="sales">已售 {{ product.sales }}</span>
          </div>

          <!-- 价格区 -->
          <el-card shadow="never" class="price-card">
            <span class="price-current">¥{{ product.price?.toFixed(2) }}</span>
            <span v-if="product.originalPrice" class="price-original">¥{{ product.originalPrice?.toFixed(2) }}</span>
            <el-tag v-if="discountPercent > 0" type="danger" size="small">{{ discountPercent }}% OFF</el-tag>
          </el-card>

          <!-- 数量 -->
          <div class="qty-row">
            <span class="qty-label">数量</span>
            <el-input-number
              v-model="quantity"
              :min="1"
              :max="product.stock"
              :disabled="product.stock <= 0"
            />
            <span class="stock-info">库存 {{ product.stock }} 件</span>
          </div>

          <!-- 操作按钮 -->
          <div class="actions">
            <el-button type="primary" size="large" :disabled="product.stock <= 0" @click="addToCart">
              <el-icon><ShoppingCart /></el-icon> 加入购物车
            </el-button>
            <el-button size="large" @click="buyNow">
              <el-icon><Wallet /></el-icon> 立即购买
            </el-button>
            <el-button size="large" circle @click="favStore.toggleProduct(product)">
              <el-icon><Star v-if="!favStore.isProductFav(product?.id)" /><StarFilled v-else color="#E6A23C" /></el-icon>
            </el-button>
            <el-button size="large" circle @click="handleShare">
              <el-icon><Share /></el-icon>
            </el-button>
          </div>

          <!-- 服务保障 -->
          <div class="guarantees">
            <div class="g-item"><el-icon color="#67C23A"><SuccessFilled /></el-icon> 精准配送</div>
            <div class="g-item"><el-icon color="#67C23A"><SuccessFilled /></el-icon> 正品保障</div>
            <div class="g-item"><el-icon color="#67C23A"><SuccessFilled /></el-icon> 7天退换</div>
          </div>
        </el-col>
      </el-row>

      <!-- Tabs -->
      <el-tabs class="detail-tabs">
        <el-tab-pane label="商品详情">
          <el-card shadow="never">
            <p class="desc-text">{{ product.description }}</p>
          </el-card>
        </el-tab-pane>
        <el-tab-pane :label="`用户评价 (${reviews.length})`">
          <template v-if="reviews.length === 0">
            <el-empty description="暂无评价" />
          </template>
          <template v-else>
            <div v-for="r in reviews" :key="r.id" class="review-item">
              <div class="review-header">
                <el-avatar :size="36" :src="r.userAvatar" />
                <span class="review-name">{{ r.userName }}</span>
                <span class="review-date">{{ formatDate(r.createdAt) }}</span>
              </div>
              <el-rate :model-value="r.rating" disabled size="small" />
              <p class="review-text">{{ r.content }}</p>
              <div v-if="r.images?.length" class="review-images">
                <el-image
                  v-for="(img, i) in r.images"
                  :key="i"
                  :src="img"
                  fit="cover"
                  lazy
                  style="width:80px;height:80px;border-radius:4px"
                  :preview-src-list="r.images"
                />
              </div>
            </div>
          </template>
        </el-tab-pane>
      </el-tabs>
    </template>
  </div>
</template>

<script setup>
import { ElMessage } from 'element-plus'
import { ShoppingCart, Wallet, Star, StarFilled, Share, SuccessFilled } from '@element-plus/icons-vue'
import { useFavoriteStore } from '@/stores/favorite'
import { useProductDetail } from '@/composables/useProductDetail'
import { PRODUCT_CATEGORY_MAP } from '@/utils/constants'
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()
const favStore = useFavoriteStore()

const {
  product, reviews, loading, error,
  quantity, selectedImage, discountPercent,
  selectImage, addToCart, fetch,
} = useProductDetail()

function buyNow() {
  if (!product.value || product.value.stock <= 0) return
  router.push({
    path: '/checkout',
    query: {
      buyNow: '1',
      productId: product.value.id,
      quantity: quantity.value,
    },
  })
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

function formatDate(iso) {
  if (!iso) return ''
  return new Date(iso).toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.detail-page { max-width: var(--content-max-width); margin: 0 auto; padding: 16px 16px 40px; }
.skeleton-area { margin-top: 16px; }
.state-box { padding: 80px 0; text-align: center; }

.main-row { margin-top: 16px; }

/* Carousel */
.carousel { height: 420px; border-radius: 8px; overflow: hidden; background: var(--bg-stripe); }
.carousel-img { width: 100%; height: 100%; }
.thumbnails { display: flex; gap: 8px; margin-top: 12px; }
.thumb { border: 2px solid transparent; border-radius: 4px; cursor: pointer; overflow: hidden; }
.thumb.active { border-color: var(--el-color-primary); }

/* Info */
.tags { display: flex; gap: 8px; margin-bottom: 12px; }
.product-name { font-size: 22px; font-weight: 700; margin: 0 0 12px; }
.rating-row { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.review-count, .sales { color: var(--text-secondary); font-size: var(--el-font-size-small); }

.price-card { margin-bottom: 16px; padding: 16px 20px; background: #FFF7F0; }
.price-current { font-size: 28px; font-weight: 700; color: var(--color-price); }
.price-original { font-size: var(--el-font-size-base); color: var(--text-placeholder); text-decoration: line-through; margin-left: 12px; }

.qty-row { display: flex; align-items: center; gap: 12px; margin-bottom: 20px; }
.qty-label { font-weight: 500; }
.stock-info { font-size: var(--el-font-size-small); color: var(--text-secondary); }

.actions { display: flex; gap: 10px; margin-bottom: 20px; }

.guarantees { display: flex; gap: 24px; }
.g-item { display: flex; align-items: center; gap: 4px; font-size: var(--el-font-size-small); color: var(--text-secondary); }

/* Tabs */
.detail-tabs { margin-top: 40px; }
.desc-text { line-height: 1.8; }

/* Reviews */
.review-item { padding: 16px 0; border-bottom: 1px solid var(--border-color); }
.review-item:last-child { border-bottom: none; }
.review-header { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; }
.review-name { font-weight: 500; }
.review-date { color: var(--text-placeholder); font-size: var(--el-font-size-small); margin-left: auto; }
.review-text { margin: 8px 0; color: var(--text-regular); }
.review-images { display: flex; gap: 8px; margin-top: 8px; }
</style>
