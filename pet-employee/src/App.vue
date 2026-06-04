<script setup>
import { watch } from 'vue'
import { useUserStore } from '@/stores/user'
import { useWebSocket } from '@/composables/useWebSocket'

const userStore = useUserStore()
const { connect, disconnect } = useWebSocket()

userStore.restoreSession()

watch(() => userStore.isLoggedIn, (loggedIn) => {
  if (loggedIn) {
    connect(userStore.userId, userStore.token)
  } else {
    disconnect()
  }
}, { immediate: true })
</script>

<template>
  <router-view />
</template>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  background-color: var(--bg-page);
  color: var(--text-primary);
}

a {
  text-decoration: none;
  color: inherit;
}
</style>
