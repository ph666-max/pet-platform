<template>
  <div class="home-page">
    <!-- Hero -->
    <section class="hero">
      <div class="hero-content">
        <h1 class="hero-title">萌宠乐园</h1>
        <p class="hero-desc">
          为您和您的爱宠提供优质商品、贴心服务和温馨体验。
          从精选好物到专业护理，我们用心守护每一份爱。
        </p>
        <div class="hero-actions">
          <el-button type="primary" size="large" @click="$router.push('/products')">
            <el-icon><ShoppingCart /></el-icon> 开始选购
          </el-button>
          <el-button size="large" @click="$router.push('/services')">
            <el-icon><Scissor /></el-icon> 预约服务
          </el-button>
        </div>
      </div>
    </section>

    <!-- 功能入口 -->
    <section class="section">
      <h2 class="section-title">我们的服务</h2>
      <p class="section-desc">为您提供全方位的宠物服务，让爱宠享受最好的照顾</p>
      <el-row :gutter="20">
        <el-col v-for="feat in features" :key="feat.href" :span="6">
          <el-card shadow="hover" class="feature-card" @click="$router.push(feat.href)">
            <div class="feature-icon" :style="{ background: feat.color }">
              <el-icon :size="24"><component :is="feat.icon" /></el-icon>
            </div>
            <h3>{{ feat.title }}</h3>
            <p>{{ feat.desc }}</p>
          </el-card>
        </el-col>
      </el-row>
    </section>

  </div>
</template>

<script setup>
import { ShoppingCart, Scissor, Box, Guide, Notebook } from '@element-plus/icons-vue'

const features = [
  { icon: Box, title: '精选商品', desc: '主粮、玩具、医疗用品，一站式购齐', href: '/products', color: '#409EFF' },
  { icon: Guide, title: '活体宠物', desc: '一宠一码，血统可溯，健康有保障', href: '/pets', color: '#E6A23C' },
  { icon: Scissor, title: '服务预约', desc: '美容洗澡寄养疫苗，在线轻松预约', href: '/services', color: '#67C23A' },
  { icon: Notebook, title: '订单管理', desc: '实时追踪，一键退款，评价互动', href: '/orders', color: '#8B5CF6' },
]
</script>

<style scoped>
.home-page {
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: 0 16px 40px;
}

/* Hero */
.hero {
  background: linear-gradient(135deg, var(--el-color-primary) 0%, #66B1FF 100%);
  border-radius: 12px;
  padding: 64px 48px;
  margin: 24px 0 40px;
  color: #fff;
}
.hero-content { max-width: 600px; }
.hero-title { font-size: 42px; font-weight: 700; margin: 0 0 16px; }
.hero-desc { font-size: 18px; line-height: 1.6; opacity: 0.9; margin: 0 0 24px; }
.hero-actions { display: flex; gap: 16px; }

/* Sections */
.section { margin-bottom: 48px; }
.section-title { font-size: 24px; font-weight: 700; margin: 0 0 8px; text-align: center; }
.section-desc { color: var(--text-secondary); text-align: center; margin: 0 0 32px; }

/* Feature Cards */
.feature-card { text-align: center; padding: 24px; cursor: pointer; transition: transform var(--transition-normal); }
.feature-card:hover { transform: translateY(-2px); }
.feature-icon { width: 48px; height: 48px; border-radius: 12px; display: flex; align-items: center; justify-content: center; margin: 0 auto 16px; color: #fff; }
.feature-card h3 { font-size: 18px; margin: 0 0 8px; }
.feature-card p { font-size: var(--el-font-size-small); color: var(--text-secondary); margin: 0; }
</style>
