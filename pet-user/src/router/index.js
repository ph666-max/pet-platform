import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useUIStore } from '@/stores/ui'

const routes = [
  // === 不需要登录 ===
  {
    path: '/',
    name: 'home',
    component: () => import('@/views/home/Index.vue'),
    meta: { keepAlive: true },
  },
  {
    path: '/products',
    name: 'product-list',
    component: () => import('@/views/product/List.vue'),
    meta: { keepAlive: true },
  },
  {
    path: '/products/:id',
    name: 'product-detail',
    component: () => import('@/views/product/Detail.vue'),
    meta: { keepAlive: false },
  },
  {
    path: '/pets',
    name: 'pet-list',
    component: () => import('@/views/pet/List.vue'),
    meta: { keepAlive: true },
  },
  {
    path: '/pets/:id',
    name: 'pet-detail',
    component: () => import('@/views/pet/Detail.vue'),
    meta: { keepAlive: false },
  },
  {
    path: '/services',
    name: 'service-list',
    component: () => import('@/views/service/List.vue'),
    meta: { keepAlive: true },
  },
  {
    path: '/cart',
    name: 'cart',
    component: () => import('@/views/cart/Index.vue'),
    meta: { keepAlive: false, requireAuth: true },
  },

  // === 需要登录 ===
  {
    path: '/services/book',
    name: 'service-book',
    component: () => import('@/views/service/Book.vue'),
    meta: { keepAlive: false, requireAuth: true },
  },
  {
    path: '/checkout',
    name: 'checkout',
    component: () => import('@/views/order/Checkout.vue'),
    meta: { keepAlive: false, requireAuth: true },
  },
  {
    path: '/pay',
    name: 'pay',
    component: () => import('@/views/order/Pay.vue'),
    meta: { keepAlive: false, requireAuth: true },
  },
  {
    path: '/review',
    name: 'review',
    component: () => import('@/views/order/Review.vue'),
    meta: { keepAlive: false, requireAuth: true },
  },
  {
    path: '/orders',
    name: 'order-list',
    component: () => import('@/views/order/List.vue'),
    meta: { keepAlive: true, requireAuth: true },
  },
  {
    path: '/orders/:id',
    name: 'order-detail',
    component: () => import('@/views/order/Detail.vue'),
    meta: { keepAlive: false, requireAuth: true },
  },
  {
    path: '/orders/:id/refund',
    name: 'order-refund',
    component: () => import('@/views/order/Refund.vue'),
    meta: { keepAlive: false, requireAuth: true },
  },
  {
    path: '/profile',
    name: 'profile',
    component: () => import('@/views/profile/Index.vue'),
    meta: { keepAlive: true, requireAuth: true },
  },
  {
    path: '/profile/pets',
    name: 'profile-pets',
    component: () => import('@/views/profile/Pets.vue'),
    meta: { keepAlive: false, requireAuth: true },
  },
  {
    path: '/profile/addresses',
    name: 'profile-addresses',
    component: () => import('@/views/profile/Addresses.vue'),
    meta: { keepAlive: false, requireAuth: true },
  },
  {
    path: '/profile/coupons',
    name: 'profile-coupons',
    component: () => import('@/views/profile/Coupons.vue'),
    meta: { keepAlive: false, requireAuth: true },
  },
  {
    path: '/profile/settings',
    name: 'profile-settings',
    component: () => import('@/views/profile/Settings.vue'),
    meta: { keepAlive: false, requireAuth: true },
  },
  {
    path: '/profile/favorites',
    name: 'profile-favorites',
    component: () => import('@/views/profile/Favorites.vue'),
    meta: { keepAlive: false, requireAuth: true },
  },
  {
    path: '/foster',
    name: 'foster-list',
    component: () => import('@/views/foster/List.vue'),
    meta: { keepAlive: true, requireAuth: true },
  },
  {
    path: '/foster/:id',
    name: 'foster-detail',
    component: () => import('@/views/foster/Detail.vue'),
    meta: { keepAlive: false, requireAuth: true },
  },
  {
    path: '/notifications',
    name: 'notifications',
    component: () => import('@/views/profile/Notifications.vue'),
    meta: { keepAlive: false, requireAuth: true },
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior() {
    return { top: 0 }
  },
})

// 路由守卫 — 未登录拦截
router.beforeEach((to, _from, next) => {
  if (to.meta.requireAuth) {
    const authStore = useAuthStore()
    if (!authStore.isLoggedIn) {
      const restored = authStore.restoreSession()
      if (!restored) {
        const uiStore = useUIStore()
        uiStore.openLogin()
        return next({ path: '/', replace: true })
      }
    }
    if (authStore.isTokenExpiring) {
      authStore.logout()
      const uiStore = useUIStore()
      uiStore.openLogin()
      return next({ path: '/', replace: true })
    }
  }
  next()
})

export default router
