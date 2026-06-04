<template>
  <el-dialog
    v-model="visible"
    title="创建账号"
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
          placeholder="请输入用户名（3-20位）"
          autocomplete="username"
        />
      </el-form-item>

      <el-form-item label="昵称（选填）" prop="nickname">
        <el-input
          v-model="form.nickname"
          maxlength="20"
          placeholder="给自己取个名字吧"
        />
      </el-form-item>

      <el-form-item label="密码" prop="password">
        <el-input
          v-model="form.password"
          type="password"
          show-password
          placeholder="请设置密码（至少6位）"
          minlength="6"
        />
      </el-form-item>

      <el-form-item label="确认密码" prop="confirmPassword">
        <el-input
          v-model="form.confirmPassword"
          type="password"
          placeholder="请再次输入密码"
        />
      </el-form-item>

      <el-form-item>
        <el-button
          type="primary"
          class="w-full"
          :loading="submitting"
          @click="handleSubmit"
        >
          {{ submitting ? '注册中...' : '注册' }}
        </el-button>
      </el-form-item>
    </el-form>

    <div class="dialog-footer-text">
      已有账号？
      <el-button link type="primary" @click="switchToLogin">
        立即登录
      </el-button>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useUIStore } from '@/stores/ui'
import { useCartStore } from '@/stores/cart'
import { register } from '@/api/auth'

const authStore = useAuthStore()
const uiStore = useUIStore()
const cartStore = useCartStore()

const visible = computed({
  get: () => uiStore.showRegisterDialog,
  set: (val) => { if (!val) uiStore.closeRegister() },
})

const formRef = ref(null)
const submitting = ref(false)

const form = ref({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: '',
})

const validateConfirmPassword = (_rule, value, callback) => {
  if (!value) {
    callback(new Error('请确认密码'))
  } else if (value !== form.value.password) {
    callback(new Error('两次密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度3-20位', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请设置密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' },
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
    const data = await register({
      username: form.value.username,
      password: form.value.password,
      nickname: form.value.nickname || undefined,
    })
    // data = { userId, token, nickname, username }
    authStore.setSession(data, data.token)
    cartStore.fetchCart()
    uiStore.closeRegister()
    resetForm()
  } catch {
    // 错误由 request.js 拦截器统一 ElMessage.error 提示
  } finally {
    submitting.value = false
  }
}

function switchToLogin() {
  resetForm()
  uiStore.openLogin()
}

function resetForm() {
  form.value = { username: '', nickname: '', password: '', confirmPassword: '' }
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
