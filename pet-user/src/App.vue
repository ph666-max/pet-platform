<template>
  <div id="pet-app">
    <!-- 顶部导航 -->
    <el-header class="app-header">
      <div class="header-inner">
        <router-link to="/" class="logo">
          <el-icon :size="24"><HomeFilled /></el-icon>
          <span class="logo-text">萌宠乐园</span>
        </router-link>

        <nav class="nav-links">
          <router-link to="/products" class="nav-item">
            <el-icon><Box /></el-icon> 商品中心
          </router-link>
          <router-link to="/pets" class="nav-item">
            <el-icon><Guide /></el-icon> 活体宠物
          </router-link>
          <router-link to="/services" class="nav-item">
            <el-icon><Scissor /></el-icon> 服务预约
          </router-link>
          <router-link to="/cart" class="nav-item cart-link">
            <el-badge :value="cartStore.totalItems" :hidden="cartStore.totalItems === 0">
              <el-icon><ShoppingCart /></el-icon> 购物车
            </el-badge>
          </router-link>
        </nav>

        <div class="header-right">
          <template v-if="authStore.isLoggedIn">
            <router-link to="/orders" class="nav-item">
              <el-icon><List /></el-icon> 我的订单
            </router-link>
            <el-dropdown>
              <span class="user-info">
                <el-avatar :size="32" :src="authStore.user?.avatar || undefined" icon="UserFilled" />
                <span class="user-name">{{ authStore.displayName }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="$router.push('/profile')">个人中心</el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/profile/pets')">我的宠物</el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/orders')">我的订单</el-dropdown-item>
                  <el-dropdown-item @click="$router.push('/profile/coupons')">我的优惠券</el-dropdown-item>
                  <el-dropdown-item divided @click="authStore.logout()">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button link @click="uiStore.openLogin()">登录</el-button>
            <el-button type="primary" size="small" @click="uiStore.openRegister()">注册</el-button>
          </template>
        </div>
      </div>
    </el-header>

    <!-- 内容区 -->
    <el-main class="app-main">
      <template v-if="hasError">
        <div class="error-boundary">
          <el-empty description="页面加载失败，请刷新后重试">
            <el-button type="primary" @click="reload">刷新页面</el-button>
          </el-empty>
        </div>
      </template>
      <router-view v-else v-slot="{ Component }">
        <template v-if="Component">
          <suspense>
            <component :is="Component" />
            <template #fallback>
              <div class="page-loading">
                <el-skeleton :rows="8" animated />
              </div>
            </template>
          </suspense>
        </template>
      </router-view>
    </el-main>

    <!-- 全局弹窗 -->
    <LoginDialog />
    <RegisterDialog />

    <!-- 页脚 -->
    <el-footer class="app-footer">
      <p>&copy; 2026 萌宠乐园. 保留所有权利.</p>
    </el-footer>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'
import {
  HomeFilled, Box, Guide, Scissor, ShoppingCart, List,
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { useUIStore } from '@/stores/ui'
import { useCartStore } from '@/stores/cart'
import { useWebSocket } from '@/composables/useWebSocket'
import LoginDialog from '@/components/auth/LoginDialog.vue'
import RegisterDialog from '@/components/auth/RegisterDialog.vue'

const authStore = useAuthStore()
const uiStore = useUIStore()
const cartStore = useCartStore()
const { connect, disconnect } = useWebSocket()
const hasError = ref(false)

// 启动时尝试恢复登录态
authStore.restoreSession()

// 登录后自动连接 WebSocket，退出时断开
watch(() => authStore.isLoggedIn, (loggedIn) => {
  if (loggedIn) {
    connect(authStore.user?.userId, authStore.token)
  } else {
    disconnect()
  }
}, { immediate: true })

function reload() {
  window.location.reload()
}
</script>

<style>
#pet-app {
  min-height: 100vh;
  background: var(--bg-page);
  color: var(--text-primary);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto,
    'Helvetica Neue', Arial, 'Noto Sans SC', sans-serif;
  display: flex;
  flex-direction: column;
}

/* Header */
.app-header {
  background: #fff;
  border-bottom: 1px solid var(--border-color);
  position: sticky;
  top: 0;
  z-index: 100;
  height: var(--navbar-height);
  padding: 0;
}
.header-inner {
  max-width: var(--content-max-width);
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 16px;
  gap: 32px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  color: var(--el-color-primary);
  font-size: 20px;
  font-weight: 700;
}
.nav-links {
  display: flex;
  gap: 24px;
  flex: 1;
}
.nav-item {
  display: flex;
  align-items: center;
  gap: 4px;
  text-decoration: none;
  color: var(--text-regular);
  font-size: var(--el-font-size-base);
  transition: color var(--transition-fast);
}
.nav-item:hover,
.nav-item.router-link-active {
  color: var(--el-color-primary);
}
.cart-link { position: relative; }
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}
.user-name {
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: var(--el-font-size-base);
  color: var(--text-primary);
}

/* Main */
.app-main {
  flex: 1;
  padding: 0;
}
.page-loading {
  max-width: var(--content-max-width);
  margin: 24px auto;
  padding: 0 16px;
}
.error-boundary {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
}

/* Footer */
.app-footer {
  text-align: center;
  color: var(--text-placeholder);
  font-size: var(--el-font-size-small);
  padding: 24px 0;
  border-top: 1px solid var(--border-color);
  background: #fff;
}
</style>
