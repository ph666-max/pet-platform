<template>
  <el-dialog
    v-model="visible"
    title="欢迎回来"
    width="420px"
    :close-on-click-modal="false"
    @closed="handleClosed"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-position="top"
      @submit.prevent="handleSubmit"
    >
      <el-form-item label="用户名" prop="username">
        <el-input
          v-model="form.username"
          maxlength="20"
          placeholder="请输入用户名"
          autocomplete="username"
        />
      </el-form-item>

      <el-form-item label="密码" prop="password">
        <el-input
          v-model="form.password"
          type="password"
          show-password
          placeholder="请输入密码"
          minlength="6"
          autocomplete="current-password"
        />
      </el-form-item>

      <el-form-item>
        <el-button
          type="primary"
          class="w-full"
          :loading="submitting"
          @click="handleSubmit"
        >
          {{ submitting ? '登录中...' : '登录' }}
        </el-button>
      </el-form-item>
    </el-form>

    <div class="dialog-footer-text">
      还没有账号？
      <el-button link type="primary" @click="switchToRegister">
        立即注册
      </el-button>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { useUIStore } from '@/stores/ui'
import { useCartStore } from '@/stores/cart'
import { login } from '@/api/auth'

const authStore = useAuthStore()
const uiStore = useUIStore()
const cartStore = useCartStore()

const visible = computed({
  get: () => uiStore.showLoginDialog,
  set: (val) => { if (!val) uiStore.closeLogin() },
})

const formRef = ref(null)
const submitting = ref(false)

const form = ref({
  username: '',
  password: '',
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20位', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' },
  ],
}

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    const data = await login({
      username: form.value.username,
      password: form.value.password,
    })
    // data = { userId, token, nickname, phone, avatar? }
    authStore.setSession(data, data.token)
    cartStore.fetchCart()
    uiStore.closeLogin()
    resetForm()
  } catch {
    // 错误由 request.js 拦截器统一 ElMessage.error 提示
  } finally {
    submitting.value = false
  }
}

function switchToRegister() {
  resetForm()
  uiStore.openRegister()
}

function resetForm() {
  form.value.username = ''
  form.value.password = ''
  formRef.value?.resetFields()
}

function handleClosed() {
  resetForm()
}
</script>

<style scoped>
.w-full {
  width: 100%;
}

.dialog-footer-text {
  text-align: center;
  font-size: var(--el-font-size-base);
  color: var(--text-secondary);
  margin-top: var(--spacing-base);
}
</style>
