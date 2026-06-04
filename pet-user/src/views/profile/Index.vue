<template>
  <div class="profile-page">
    <!-- 用户信息卡片 -->
    <el-card class="user-card">
      <div class="user-info">
        <el-avatar :size="72" :icon="UserFilled" />
        <div class="user-detail">
          <h2>{{ authStore.user?.nickname || '用户' }}</h2>
          <p class="phone">{{ authStore.displayPhone }}</p>
        </div>
        <el-button @click="$router.push('/profile/settings')">
          <el-icon><Edit /></el-icon> 编辑资料
        </el-button>
      </div>
    </el-card>

    <!-- 数据卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6">
        <el-card shadow="never" class="stat-card" @click="$router.push('/profile/pets')">
          <div class="stat-num">{{ stats.petCount }}</div>
          <div class="stat-label">我的宠物</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card" @click="$router.push('/profile/addresses')">
          <div class="stat-num">{{ stats.addressCount }}</div>
          <div class="stat-label">收货地址</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card" @click="$router.push('/orders')">
          <div class="stat-num">{{ stats.orderCount }}</div>
          <div class="stat-label">全部订单</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="never" class="stat-card" @click="$router.push('/profile/coupons')">
          <div class="stat-num">{{ stats.couponCount }}</div>
          <div class="stat-label">可用优惠券</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 订单快速入口 -->
    <el-card class="order-entry">
      <template #header>
        <div class="card-header">
          <span>我的订单</span>
          <el-button link type="primary" @click="$router.push('/orders')">查看全部 <el-icon><ArrowRight /></el-icon></el-button>
        </div>
      </template>
      <el-row :gutter="16">
        <el-col :span="6" class="order-item" @click="$router.push('/orders?status=10')">
          <el-badge :value="pendingOrders" :hidden="pendingOrders === 0">
            <el-icon :size="28"><Wallet /></el-icon>
          </el-badge>
          <span>待支付</span>
        </el-col>
        <el-col :span="6" class="order-item" @click="$router.push('/orders?status=20')">
          <el-badge :value="0" :hidden="true">
            <el-icon :size="28"><Document /></el-icon>
          </el-badge>
          <span>待发货</span>
        </el-col>
        <el-col :span="6" class="order-item" @click="$router.push('/orders?status=30')">
          <el-badge :value="shippingOrders" :hidden="shippingOrders === 0">
            <el-icon :size="28"><Van /></el-icon>
          </el-badge>
          <span>运输中</span>
        </el-col>
        <el-col :span="6" class="order-item" @click="$router.push('/orders?status=40')">
          <el-badge :value="reviewOrders" :hidden="reviewOrders === 0">
            <el-icon :size="28"><ChatDotSquare /></el-icon>
          </el-badge>
          <span>待评价</span>
        </el-col>
      </el-row>
    </el-card>

    <!-- 菜单列表 -->
    <el-card class="menu-card">
      <div v-for="item in menuItems" :key="item.path" class="menu-item" @click="$router.push(item.path)">
        <el-icon :size="20"><component :is="item.icon" /></el-icon>
        <span class="menu-label">{{ item.label }}</span>
        <span class="menu-desc">{{ item.desc }}</span>
        <el-icon class="menu-arrow"><ArrowRight /></el-icon>
      </div>
    </el-card>

    <!-- 退出登录 -->
    <div class="logout-area">
      <el-button type="danger" @click="handleLogout" style="width:100%">
        退出登录
      </el-button>
    </div>
  </div>
</template>

<script setup>
import {
  UserFilled, Edit, ArrowRight, Wallet, Document, Van, ChatDotSquare, Notebook, Guide, Location, Ticket, Star, Bell, Setting,
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import { usePetStore } from '@/stores/pet'
import { useAddressStore } from '@/stores/address'
import { useOrderStore } from '@/stores/order'
import { useCouponStore } from '@/stores/coupon'
import { useProfile } from '@/composables/useProfile'
import { ElMessageBox } from 'element-plus'
import { onMounted } from 'vue'

const authStore = useAuthStore()
const petStore = usePetStore()
const addressStore = useAddressStore()
const orderStore = useOrderStore()
const couponStore = useCouponStore()
const { stats, pendingOrders, shippingOrders, reviewOrders } = useProfile()

onMounted(() => {
  petStore.fetchPets()
  addressStore.fetchAddresses()
  orderStore.fetchOrders()
  couponStore.fetchCoupons()
})

const menuItems = [
  { icon: Notebook, label: '我的订单', desc: '查看订单状态', path: '/orders' },
  { icon: Guide, label: '宠物档案', desc: '管理宠物信息', path: '/profile/pets' },
  { icon: Location, label: '收货地址', desc: '管理配送地址', path: '/profile/addresses' },
  { icon: Ticket, label: '优惠券', desc: '查看可用优惠', path: '/profile/coupons' },
  { icon: Star, label: '我的收藏', desc: '收藏的商品', path: '/profile/favorites' },
  { icon: Bell, label: '消息中心', desc: '查看通知消息', path: '/notifications' },
  { icon: Setting, label: '账号设置', desc: '修改个人信息', path: '/profile/settings' },
]

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
    authStore.logout()
    window.location.href = '/'
  } catch { /* 取消 */ }
}
</script>

<style scoped>
.profile-page { max-width: var(--content-max-width); margin: 0 auto; padding: 24px 16px; }

/* User card */
.user-card { margin-bottom: 16px; }
.user-info { display: flex; align-items: center; gap: 20px; }
.user-detail { flex: 1; }
.user-detail h2 { margin: 0 0 4px; font-size: 22px; }
.phone { margin: 0; color: var(--text-secondary); }

/* Stats */
.stats-row { margin-bottom: 16px; }
.stat-card { text-align: center; cursor: pointer; padding: 8px 0; }
.stat-num { font-size: 28px; font-weight: 700; color: var(--el-color-primary); margin-bottom: 4px; }
.stat-label { color: var(--text-secondary); font-size: var(--el-font-size-small); }

/* Order entry */
.order-entry { margin-bottom: 16px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.order-item { display: flex; flex-direction: column; align-items: center; gap: 8px; padding: 16px 0; cursor: pointer; color: var(--text-secondary); }
.order-item:hover { color: var(--el-color-primary); }
.order-item span { font-size: var(--el-font-size-small); }

/* Menu */
.menu-card { margin-bottom: 16px; }
.menu-item { display: flex; align-items: center; gap: 12px; padding: 14px 0; cursor: pointer; border-bottom: 1px solid var(--border-color); }
.menu-item:last-child { border-bottom: none; }
.menu-label { flex: 1; font-weight: 500; }
.menu-desc { color: var(--text-placeholder); font-size: var(--el-font-size-small); }
.menu-arrow { color: var(--text-placeholder); }

.logout-area { padding-top: 8px; }
</style>
