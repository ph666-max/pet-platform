import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { maskPhone } from '@/utils/mask'
import { isTokenExpiringSoon } from '@/api/request'

export const useAuthStore = defineStore('auth', () => {
  const user = ref(null)
  const token = ref(null)

  const isLoggedIn = computed(() => !!token.value)
  const displayName = computed(() => user.value?.nickname || user.value?.username || '用户')
  const displayPhone = computed(() => user.value?.phone ? maskPhone(user.value.phone) : '')
  const role = computed(() => user.value?.role || '')
  const permissions = computed(() => user.value?.permissions || [])
  const isTokenExpiring = computed(() => isTokenExpiringSoon())

  function setSession(userData, tokenValue) {
    user.value = {
      userId: userData.userId,
      username: userData.username,
      nickname: userData.nickname || userData.username,
      avatar: userData.avatar || null,
      phone: userData.phone || null,
      role: userData.role || '',
      permissions: userData.permissions || [],
    }
    token.value = tokenValue
    persistToSession()
  }

  function clearSession() {
    user.value = null
    token.value = null
    localStorage.removeItem('pet-auth')
  }

  function persistToSession() {
    const payload = {
      user: user.value,
      token: token.value || null,
    }
    localStorage.setItem('pet-auth', JSON.stringify(payload))
  }

  function restoreSession() {
    const raw = localStorage.getItem('pet-auth')
    if (!raw) return false
    try {
      const parsed = JSON.parse(raw)
      if (parsed.token && parsed.user) {
        user.value = parsed.user
        token.value = parsed.token
        return true
      }
    } catch {
      localStorage.removeItem('pet-auth')
    }
    return false
  }

  function logout() {
    clearSession()
    window.dispatchEvent(new CustomEvent('auth:logout'))
  }

  if (typeof window !== 'undefined') {
    window.addEventListener('auth:logout', () => {
      clearSession()
    })
  }

  return {
    user,
    token,
    isLoggedIn,
    displayName,
    displayPhone,
    role,
    permissions,
    isTokenExpiring,
    setSession,
    clearSession,
    restoreSession,
    persistToSession,
    logout,
  }
})
