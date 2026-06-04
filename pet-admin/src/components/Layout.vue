<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const store = useUserStore()
const isCollapse = ref(false)

const displayName = computed(() => store.nickname || store.username || '管理员')

const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
}

const handleLogout = () => {
  store.logout()
  router.push('/login')
}
</script>

<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <div class="logo">
        <span v-if="!isCollapse">管理后台</span>
        <span v-else>管</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        router
        class="sidebar-menu"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataBoard /></el-icon>
          <span>运营大屏</span>
        </el-menu-item>
        <el-menu-item v-if="store.hasPermission('product:view')" index="/product">
          <el-icon><Goods /></el-icon>
          <span>商品管理</span>
        </el-menu-item>
        <el-menu-item v-if="store.hasPermission('product:view')" index="/category">
          <el-icon><Menu /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item v-if="store.hasPermission('product:view')" index="/live-pet">
          <el-icon><Promotion /></el-icon>
          <span>活体管理</span>
        </el-menu-item>
        <el-menu-item v-if="store.hasPermission('order:view')" index="/order">
          <el-icon><List /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
        <el-menu-item v-if="store.hasPermission('employee:view')" index="/employee">
          <el-icon><User /></el-icon>
          <span>员工管理</span>
        </el-menu-item>
        <el-menu-item v-if="store.hasPermission('store:view')" index="/store">
          <el-icon><OfficeBuilding /></el-icon>
          <span>门店管理</span>
        </el-menu-item>
        <el-menu-item v-if="store.hasPermission('schedule:view')" index="/schedule">
          <el-icon><Calendar /></el-icon>
          <span>排班管理</span>
        </el-menu-item>
        <el-menu-item v-if="store.hasPermission('product:view')" index="/coupon">
          <el-icon><Ticket /></el-icon>
          <span>优惠券管理</span>
        </el-menu-item>
        <el-menu-item v-if="store.hasPermission('finance:view')" index="/finance">
          <el-icon><Money /></el-icon>
          <span>财务报表</span>
        </el-menu-item>
        <el-menu-item v-if="store.hasPermission('system:admin')" index="/system">
          <el-icon><Setting /></el-icon>
          <span>系统管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleSidebar">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="user-info">
              <el-avatar :size="32" icon="UserFilled" />
              <span class="username">{{ displayName }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="router.push('/system')">系统设置</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="layout-main">
        <el-breadcrumb separator="/" class="breadcrumb" v-if="$route.matched.length > 1">
          <el-breadcrumb-item v-for="item in $route.matched" :key="item.path" :to="item.path">
            {{ item.meta?.title || item.name }}
          </el-breadcrumb-item>
        </el-breadcrumb>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout-container {
  height: 100vh;
}

.layout-aside {
  background-color: var(--bg-card);
  border-right: 1px solid var(--border-color);
  transition: width var(--transition-normal);
}

.logo {
  height: var(--header-height);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--font-lg);
  font-weight: var(--weight-bold);
  color: var(--color-primary);
  border-bottom: 1px solid var(--border-color);
}

.sidebar-menu {
  border-right: none;
}

.layout-header {
  background-color: var(--bg-card);
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--spacing-base);
}

.header-left {
  display: flex;
  align-items: center;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: var(--text-regular);
}

.collapse-btn:hover {
  color: var(--color-primary);
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  cursor: pointer;
}

.username {
  font-size: var(--font-base);
  color: var(--text-regular);
}

.layout-main {
  background-color: var(--bg-page);
  padding: var(--spacing-base);
}
.breadcrumb {
  margin-bottom: var(--spacing-sm);
}
</style>
