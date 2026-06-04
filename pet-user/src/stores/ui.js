import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUIStore = defineStore('ui', () => {
  const showLoginDialog = ref(false)
  const showRegisterDialog = ref(false)
  const globalLoading = ref(false)

  function openLogin() {
    showRegisterDialog.value = false
    showLoginDialog.value = true
  }

  function closeLogin() {
    showLoginDialog.value = false
  }

  function openRegister() {
    showLoginDialog.value = false
    showRegisterDialog.value = true
  }

  function closeRegister() {
    showRegisterDialog.value = false
  }

  if (typeof window !== 'undefined') {
    window.addEventListener('auth:needLogin', () => {
      openLogin()
    })
  }

  return {
    showLoginDialog,
    showRegisterDialog,
    globalLoading,
    openLogin,
    closeLogin,
    openRegister,
    closeRegister,
  }
})
