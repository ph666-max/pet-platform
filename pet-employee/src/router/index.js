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
    path: '/',
    component: Layout,
    meta: { requireAuth: true },
    children: [
      {
        path: 'task',
        name: 'task',
        component: () => import('@/views/task/Index.vue'),
        meta: { title: '任务看板' },
      },
      {
        path: 'booking',
        name: 'booking',
        component: () => import('@/views/booking/Index.vue'),
        meta: { title: '预约管理', permission: 'booking:view' },
      },
      {
        path: 'foster',
        name: 'foster',
        component: () => import('@/views/foster/Index.vue'),
        meta: { title: '寄养管理', permission: 'foster:view' },
      },
      {
        path: 'notifications',
        name: 'notifications',
        component: () => import('@/views/notification/Index.vue'),
        meta: { title: '消息中心' },
      },
      {
        path: 'profile',
        name: 'profile',
        component: () => import('@/views/profile/Index.vue'),
        meta: { title: '个人中心' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 员工端` : '员工端'
  const store = useUserStore()

  // 页面刷新后：token 已从 localStorage 恢复，但仍需解码 JWT 补全 userId/username 并检查过期
  if (store.isLoggedIn && !store.userId && localStorage.getItem('employee_token')) {
    store.restoreSession()
  }

  // Token 已过期（isLoggedIn 检查了 exp），清理残留 localStorage
  if (!store.isLoggedIn && localStorage.getItem('employee_token')) {
    store.logout()
  }

  const loggedIn = store.isLoggedIn

  // 根路径重定向
  if (to.path === '/') {
    return next({ path: loggedIn ? '/task' : '/login', replace: true })
  }

  // 登录页：已登录则跳任务页
  if (to.path === '/login') {
    if (loggedIn) return next({ path: '/task', replace: true })
    return next()
  }

  // 需要认证的页面（检查 matched 中是否有 requireAuth）
  const requiresAuth = to.matched.some(r => r.meta.requireAuth)
  if (requiresAuth && !loggedIn) {
    return next({ path: '/login', query: { redirect: to.fullPath }, replace: true })
  }

  // 权限检查（取最深层路由的 permission）
  const perm = to.meta.permission
  if (perm && !store.hasPermission(perm)) {
    return next({ path: '/task', replace: true })
  }

  next()
})

export default router
