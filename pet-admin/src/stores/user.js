import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi } from '@/api/auth'

/**
 * 角色→权限映射（临时方案，后端 /v1/users/me 就绪后替换）
 */
const ROLE_PERMISSIONS = {
  admin: [
    'system:admin', 'system:role', 'system:log',
    'product:view', 'product:create', 'product:edit', 'product:delete', 'product:shelve',
    'order:view', 'order:ship', 'order:refund',
    'employee:view', 'employee:create', 'employee:edit',
    'store:view', 'store:edit',
    'schedule:view', 'schedule:edit',
    'finance:view', 'finance:export',
    'dashboard:view',
  ],
  employee: [
    'product:view', 'order:view', 'schedule:view',
    'booking:view', 'booking:checkin', 'foster:view', 'foster:log',
  ],
  user: [],
}

function decodeJwt(token) {
  try {
    const payload = token.split('.')[1]
    return JSON.parse(atob(payload))
  } catch {
    return {}
  }
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('admin_token') || '')
  const userId = ref(null)
  const username = ref('')
  const nickname = ref('')
  const avatar = ref('')
  const role = ref('')
  const permissions = ref([])

  const isLoggedIn = computed(() => !!token.value)

  function hasPermission(perm) {
    if (!perm) return true
    if (role.value === 'admin') return true
    return permissions.value.includes(perm)
  }

  async function login(credentials) {
    const res = await loginApi(credentials)
    const data = res.data
    token.value = data.token
    userId.value = data.userId
    username.value = data.username
    nickname.value = data.nickname
    avatar.value = data.avatar || ''

    role.value = data.role || decodeJwt(data.token).role || 'user'
    permissions.value = data.permissions && data.permissions.length > 0
      ? data.permissions
      : (ROLE_PERMISSIONS[role.value] || [])

    localStorage.setItem('admin_token', data.token)
    localStorage.setItem('admin_role', role.value)
    localStorage.setItem('admin_permissions', JSON.stringify(permissions.value))
    return data
  }

  function logout() {
    token.value = ''
    userId.value = null
    username.value = ''
    nickname.value = ''
    avatar.value = ''
    role.value = ''
    permissions.value = []
    localStorage.removeItem('admin_token')
    localStorage.removeItem('admin_role')
    localStorage.removeItem('admin_permissions')
  }

  function restoreSession() {
    const saved = localStorage.getItem('admin_token')
    if (!saved) return false
    token.value = saved
    const claims = decodeJwt(saved)
    if (claims.exp && claims.exp * 1000 < Date.now()) {
      logout()
      return false
    }
    userId.value = Number(claims.sub) || null
    username.value = claims.username || ''

    const savedRole = localStorage.getItem('admin_role')
    const savedPerms = localStorage.getItem('admin_permissions')
    role.value = savedRole || claims.role || 'user'
    if (savedPerms) {
      try {
        const parsed = JSON.parse(savedPerms)
        permissions.value = Array.isArray(parsed) && parsed.length > 0
          ? parsed
          : (ROLE_PERMISSIONS[role.value] || [])
      } catch {
        permissions.value = ROLE_PERMISSIONS[role.value] || []
      }
    } else {
      permissions.value = ROLE_PERMISSIONS[role.value] || []
    }
    return true
  }

  return { token, userId, username, nickname, avatar, role, permissions, isLoggedIn, hasPermission, login, logout, restoreSession }
})
