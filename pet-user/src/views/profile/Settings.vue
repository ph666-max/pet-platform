<template>
  <div class="settings-page">
    <div class="page-header">
      <el-button link @click="$router.push('/profile')"><el-icon><ArrowLeft /></el-icon> 返回</el-button>
      <h1>账号设置</h1>
    </div>

    <el-card>
      <el-form :model="form" label-width="80px" class="settings-form">
        <el-form-item label="头像">
          <el-avatar :size="64" :src="authStore.user?.avatar || ''">
            {{ (form.nickname || '?')[0] }}
          </el-avatar>
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" maxlength="20" placeholder="给自己取个名字" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input :model-value="maskPhone(authStore.user?.phone || '')" disabled />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ArrowLeft } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { updateProfile } from '@/api/auth'
import { maskPhone } from '@/utils/mask'

const authStore = useAuthStore()
const saving = ref(false)
const form = reactive({ nickname: '' })

onMounted(() => {
  form.nickname = authStore.user?.nickname || ''
})

async function handleSave() {
  saving.value = true
  try {
    await updateProfile({ nickname: form.nickname })
    authStore.user = { ...authStore.user, nickname: form.nickname }
    authStore.persistToSession()
    ElMessage.success('保存成功')
  } catch {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.settings-page { max-width: var(--content-max-width); margin: 0 auto; padding: 24px 16px; }
.page-header { display: flex; align-items: center; gap: 16px; margin-bottom: 24px; }
.page-header h1 { font-size: 22px; font-weight: 700; margin: 0; }
.settings-form { max-width: 420px; padding-top: 8px; }
</style>
