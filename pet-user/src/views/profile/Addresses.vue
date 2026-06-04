<template>
  <div class="addresses-page">
    <div class="page-header">
      <el-button link @click="$router.push('/profile')"><el-icon><ArrowLeft /></el-icon> 返回</el-button>
      <h1>收货地址</h1>
      <el-button type="primary" @click="openAdd"><el-icon><Plus /></el-icon> 添加地址</el-button>
    </div>

    <!-- empty -->
    <div v-if="addressStore.addresses.length === 0 && !showDialog" class="state-box">
      <el-empty description="还没有收货地址">
        <el-button type="primary" @click="openAdd">添加地址</el-button>
      </el-empty>
    </div>

    <!-- address cards -->
    <div v-if="addressStore.addresses.length > 0" class="addr-list">
      <el-card
        v-for="addr in addressStore.addresses"
        :key="addr.id"
        shadow="hover"
        class="addr-card"
        :class="{ default: addr.isDefault }"
      >
        <div class="addr-body">
          <div class="addr-top">
            <strong>{{ addr.name }}</strong>
            <span class="addr-phone">{{ maskPhone(addr.phone) }}</span>
            <el-tag v-if="addr.isDefault" type="primary" size="small">默认</el-tag>
          </div>
          <p class="addr-detail">{{ addr.province }}{{ addr.city }}{{ addr.district }} {{ addr.detail }}</p>
          <div class="addr-actions">
            <el-button v-if="!addr.isDefault" size="small" link type="primary" @click="addressStore.setDefault(addr.id)">设为默认</el-button>
            <el-button size="small" link @click="openEdit(addr)"><el-icon><Edit /></el-icon></el-button>
            <el-button size="small" link type="danger" @click="handleDelete(addr.id)"><el-icon><Delete /></el-icon></el-button>
          </div>
        </div>
      </el-card>
    </div>

    <!-- Dialog -->
    <el-dialog
      :title="editingAddr ? '编辑地址' : '新增地址'"
      v-model="showDialog"
      width="520px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="true"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" label-position="top">
        <el-form-item label="收货人" prop="name">
          <el-input v-model="form.name" placeholder="请输入收货人姓名" maxlength="20" />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>

        <el-form-item label="所在地区" prop="region">
          <el-cascader
            v-model="form.region"
            :options="regionData"
            placeholder="请选择省/市/区"
            style="width:100%"
            :props="{ expandTrigger: 'hover' }"
          />
        </el-form-item>

        <el-form-item label="详细地址" prop="detail">
          <el-input
            v-model="form.detail"
            type="textarea"
            :rows="2"
            placeholder="小区/街道/门牌号等详细地址"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>

        <el-form-item>
          <el-checkbox v-model="form.isDefault">设为默认地址</el-checkbox>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="handleCancel">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ editingAddr ? '保存' : '确定' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ArrowLeft, Plus, Edit, Delete } from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useAddressStore } from '@/stores/address'
import { maskPhone } from '@/utils/mask'
import { regionData } from '@/utils/region'

const addressStore = useAddressStore()

const showDialog = ref(false)
const editingAddr = ref(null)
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  name: '',
  phone: '',
  region: [],
  detail: '',
  isDefault: false,
})

const rules = {
  name: [
    { required: true, message: '请输入收货人姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度为2-20个字符', trigger: 'blur' },
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' },
  ],
  region: [
    { required: true, message: '请选择所在地区', trigger: 'change', type: 'array' },
  ],
  detail: [
    { required: true, message: '请输入详细地址', trigger: 'blur' },
    { min: 5, max: 200, message: '详细地址长度为5-200个字符', trigger: 'blur' },
  ],
}

function openAdd() {
  editingAddr.value = null
  clearForm()
  showDialog.value = true
}

function openEdit(addr) {
  editingAddr.value = addr
  form.name = addr.name
  form.phone = addr.phone
  form.region = [addr.province, addr.city, addr.district].filter(Boolean)
  form.detail = addr.detail
  form.isDefault = !!addr.isDefault
  showDialog.value = true
}

function clearForm() {
  form.name = ''
  form.phone = ''
  form.region = []
  form.detail = ''
  form.isDefault = false
}

function resetForm() {
  editingAddr.value = null
  clearForm()
  formRef.value?.resetFields()
}

function handleCancel() {
  showDialog.value = false
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
  } catch {
    return
  }

  submitting.value = true
  const data = {
    name: form.name,
    phone: form.phone,
    province: form.region[0] || '',
    city: form.region[1] || '',
    district: form.region[2] || '',
    detail: form.detail,
    isDefault: form.isDefault ? 1 : 0,
  }

  try {
    if (editingAddr.value) {
      await addressStore.editAddress(editingAddr.value.id, data)
      if (data.isDefault) await addressStore.setDefault(editingAddr.value.id)
      ElMessage.success('地址已更新')
    } else {
      await addressStore.addAddress(data)
      ElMessage.success('地址已添加')
    }
    showDialog.value = false
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  } finally {
    submitting.value = false
  }
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('确定要删除此地址吗？', '提示', { type: 'warning' })
    await addressStore.removeAddress(id)
    ElMessage.success('已删除')
  } catch { /* 取消 */ }
}

addressStore.fetchAddresses()
</script>

<style scoped>
.addresses-page { max-width: var(--content-max-width); margin: 0 auto; padding: 24px 16px; }
.page-header { display: flex; align-items: center; gap: 16px; margin-bottom: 24px; }
.page-header h1 { flex: 1; font-size: 22px; font-weight: 700; margin: 0; }
.state-box { padding: 80px 0; }

.addr-list { display: flex; flex-direction: column; gap: 12px; }
.addr-card { border: 2px solid transparent; }
.addr-card.default { border-color: var(--el-color-primary); }
.addr-body { }
.addr-top { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.addr-phone { color: var(--text-secondary); font-size: var(--el-font-size-small); }
.addr-detail { margin: 0 0 8px; color: var(--text-secondary); font-size: var(--el-font-size-small); }
.addr-actions { display: flex; gap: 8px; justify-content: flex-end; }
</style>
