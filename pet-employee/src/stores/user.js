import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi } from '@/api/auth'

const ROLE_PERMISSIONS = {
  admin: ['system:admin', 'system:role', 'system:log', 'product:view', 'product:create', 'product:edit', 'product:delete', 'product:shelve', 'order:view', 'order:ship', 'order:refund', 'employee:view', 'employee:create', 'employee:edit', 'store:view', 'store:edit', 'schedule:view', 'schedule:edit', 'finance:view', 'finance:export', 'dashboard:view'],
  employee: ['product:view', 'order:view', 'schedule:view', 'booking:view', 'booking:checkin', 'foster:view', 'foster:log'],
  user: [],
}

function tryParsePermissions() {
  const saved = localStorage.getItem('employee_permissions')
  if (!saved) return []
  try {
    const parsed = JSON.parse(saved)
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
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
  const token = ref(localStorage.getItem('employee_token') || '')
  const userId = ref(null)
  const username = ref('')
  const nickname = ref('')
  const avatar = ref('')
  const role = ref(localStorage.getItem('employee_role') || '')
  const permissions = ref(tryParsePermissions())
  const storeId = ref(localStorage.getItem('employee_storeId') ? Number(localStorage.getItem('employee_storeId')) : null)
  const storeName = ref(localStorage.getItem('employee_storeName') || '')
  const employeeId = ref(localStorage.getItem('employee_employeeId') ? Number(localStorage.getItem('employee_employeeId')) : null)
  const employeeNo = ref(localStorage.getItem('employee_employeeNo') || '')
  const phone = ref(localStorage.getItem('employee_phone') || '')
  const qualification = ref(localStorage.getItem('employee_qualification') || '')
  const workStatus = ref(localStorage.getItem('employee_workStatus') ? Number(localStorage.getItem('employee_workStatus')) : null)

  const isLoggedIn = computed(() => {
    if (!token.value) return false
    // 检查 Token 是否过期
    const claims = decodeJwt(token.value)
    if (claims.exp && claims.exp * 1000 < Date.now()) {
      return false
    }
    return true
  })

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
    storeId.value = data.storeId || null
    storeName.value = data.storeName || ''
    employeeId.value = data.employeeId || null
    employeeNo.value = data.employeeNo || ''
    phone.value = data.phone || ''
    qualification.value = data.qualification || ''
    workStatus.value = data.workStatus || null

    localStorage.setItem('employee_token', data.token)
    localStorage.setItem('employee_role', role.value)
    localStorage.setItem('employee_permissions', JSON.stringify(permissions.value))
    if (data.storeId) localStorage.setItem('employee_storeId', String(data.storeId))
    if (data.storeName) localStorage.setItem('employee_storeName', data.storeName)
    if (data.employeeId) localStorage.setItem('employee_employeeId', String(data.employeeId))
    if (data.employeeNo) localStorage.setItem('employee_employeeNo', data.employeeNo)
    if (data.phone) localStorage.setItem('employee_phone', data.phone)
    if (data.qualification) localStorage.setItem('employee_qualification', data.qualification)
    if (data.workStatus) localStorage.setItem('employee_workStatus', String(data.workStatus))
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
    storeId.value = null
    storeName.value = ''
    employeeId.value = null
    employeeNo.value = ''
    phone.value = ''
    qualification.value = ''
    workStatus.value = null
    localStorage.removeItem('employee_token')
    localStorage.removeItem('employee_role')
    localStorage.removeItem('employee_permissions')
    localStorage.removeItem('employee_storeId')
    localStorage.removeItem('employee_storeName')
    localStorage.removeItem('employee_employeeId')
    localStorage.removeItem('employee_employeeNo')
    localStorage.removeItem('employee_phone')
    localStorage.removeItem('employee_qualification')
    localStorage.removeItem('employee_workStatus')
  }

  function restoreSession() {
    const saved = localStorage.getItem('employee_token')
    if (!saved) return false
    token.value = saved
    const claims = decodeJwt(saved)
    if (claims.exp && claims.exp * 1000 < Date.now()) {
      logout()
      return false
    }
    userId.value = Number(claims.sub) || null
    username.value = claims.username || ''

    const savedRole = localStorage.getItem('employee_role')
    const savedPerms = localStorage.getItem('employee_permissions')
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

    const savedStoreId = localStorage.getItem('employee_storeId')
    const savedStoreName = localStorage.getItem('employee_storeName')
    const savedEmployeeId = localStorage.getItem('employee_employeeId')
    const savedEmployeeNo = localStorage.getItem('employee_employeeNo')
    const savedPhone = localStorage.getItem('employee_phone')
    const savedQualification = localStorage.getItem('employee_qualification')
    const savedWorkStatus = localStorage.getItem('employee_workStatus')
    storeId.value = savedStoreId ? Number(savedStoreId) : null
    storeName.value = savedStoreName || ''
    employeeId.value = savedEmployeeId ? Number(savedEmployeeId) : null
    employeeNo.value = savedEmployeeNo || ''
    phone.value = savedPhone || ''
    qualification.value = savedQualification || ''
    workStatus.value = savedWorkStatus ? Number(savedWorkStatus) : null

    return true
  }

  return { token, userId, username, nickname, avatar, role, permissions, storeId, storeName, employeeId, employeeNo, phone, qualification, workStatus, isLoggedIn, hasPermission, login, logout, restoreSession }
})
