<template>
  <div class="favorites-page">
    <div class="page-header">
      <el-button link @click="$router.push('/profile')"><el-icon><ArrowLeft /></el-icon> 返回</el-button>
      <h1>我的收藏</h1>
    </div>

    <div class="state-box">
      <el-empty description="收藏功能即将上线，敬请期待">
        <el-button type="primary" @click="$router.push('/products')">去逛逛</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ArrowLeft } from '@element-plus/icons-vue'
</script>

<style scoped>
.favorites-page { max-width: var(--content-max-width); margin: 0 auto; padding: 24px 16px; }
.page-header { display: flex; align-items: center; gap: 16px; margin-bottom: 16px; }
.page-header h1 { font-size: 22px; font-weight: 700; margin: 0; }
.state-box { padding: 80px 0; }
</style>
