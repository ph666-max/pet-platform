import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/components/Layout.vue'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/login/Index.vue'),
    meta: { title: '登录' },
  },
  {
    path: '/403',
    name: 'forbidden',
    component: () => import('@/views/error/403.vue'),
    meta: { title: '无权限' },
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('@/views/dashboard/Index.vue'),
        meta: { title: '运营大屏', requireAuth: true },
      },
      {
        path: 'product',
        name: 'product',
        component: () => import('@/views/product/Index.vue'),
        meta: { title: '商品管理', requireAuth: true, permission: 'product:view' },
      },
      {
        path: 'category',
        name: 'category',
        component: () => import('@/views/category/Index.vue'),
        meta: { title: '分类管理', requireAuth: true, permission: 'product:view' },
      },
      {
        path: 'live-pet',
        name: 'live-pet',
        component: () => import('@/views/live-pet/Index.vue'),
        meta: { title: '活体管理', requireAuth: true, permission: 'product:view' },
      },
      {
        path: 'order',
        name: 'order',
        component: () => import('@/views/order/Index.vue'),
        meta: { title: '订单管理', requireAuth: true, permission: 'order:view' },
      },
      {
        path: 'employee',
        name: 'employee',
        component: () => import('@/views/employee/Index.vue'),
        meta: { title: '员工管理', requireAuth: true, permission: 'employee:view' },
      },
      {
        path: 'store',
        name: 'store',
        component: () => import('@/views/store/Index.vue'),
        meta: { title: '门店管理', requireAuth: true, permission: 'store:view' },
      },
      {
        path: 'schedule',
        name: 'schedule',
        component: () => import('@/views/schedule/Index.vue'),
        meta: { title: '排班管理', requireAuth: true, permission: 'schedule:view' },
      },
      {
        path: 'coupon',
        name: 'coupon',
        component: () => import('@/views/coupon/Index.vue'),
        meta: { title: '优惠券管理', requireAuth: true, permission: 'product:view' },
      },
      {
        path: 'finance',
        name: 'finance',
        component: () => import('@/views/finance/Index.vue'),
        meta: { title: '财务报表', requireAuth: true, permission: 'finance:view' },
      },
      {
        path: 'system',
        name: 'system',
        component: () => import('@/views/system/Index.vue'),
        meta: { title: '系统管理', requireAuth: true, permission: 'system:admin' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 管理后台` : '管理后台'
  const store = useUserStore()

  // 恢复 session（仅首次导航时）
  if (!store.isLoggedIn && localStorage.getItem('admin_token')) {
    store.restoreSession()
  }

  if (to.path === '/login') {
    if (store.isLoggedIn) return next('/dashboard')
    return next()
  }

  if (to.meta.requireAuth && !store.isLoggedIn) {
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }

  if (to.meta.permission && !store.hasPermission(to.meta.permission)) {
    return next('/403')
  }

  next()
})

export default router
