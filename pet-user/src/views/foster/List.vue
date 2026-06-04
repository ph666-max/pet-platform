<template>
  <div class="foster-page">
    <div class="page-header">
      <h1>我的寄养</h1>
      <el-button type="primary" @click="showCheckin = true"><el-icon><Plus /></el-icon> 预约入住</el-button>
    </div>

    <!-- empty -->
    <div v-if="fosterStore.records.length === 0" class="state-box">
      <el-empty description="暂无寄养记录">
        <el-button type="primary" @click="showCheckin = true">预约入住</el-button>
      </el-empty>
    </div>

    <!-- table -->
    <el-table v-else :data="fosterStore.records" class="foster-table">
      <el-table-column label="宠物" min-width="140">
        <template #default="{ row }"><strong>{{ row.petName }}</strong><br><span class="sub">{{ row.petBreed }}</span></template>
      </el-table-column>
      <el-table-column label="入住日期" width="120" prop="checkInDate" />
      <el-table-column label="预计退房" width="120" prop="expectedCheckOutDate" />
      <el-table-column label="日租" width="80" align="center"><template #default="{ row }"><span>¥{{ row.dailyFee || 128 }}</span></template></el-table-column>
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="statusTag(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="$router.push(`/foster/${row.id}`)">查看详情</el-button>
          <el-button v-if="row.status === 40" link type="warning" size="small" @click="$router.push('/orders')">去支付</el-button>
          <el-button v-if="row.status === 10" link type="danger" size="small" @click="handleCancel(row.id)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 预约入住 Dialog -->
    <el-dialog v-model="showCheckin" title="预约入住" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="选择宠物" required>
          <el-select v-model="form.petId" placeholder="请选择宠物" style="width:100%">
            <el-option v-for="p in petStore.pets" :key="p.id" :label="`${p.name} (${p.breed})`" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入住日期" required>
          <el-date-picker v-model="form.checkInDate" type="date" placeholder="选择日期" style="width:100%" :disabled-date="d => dayjs(d).isBefore(dayjs(),'day')" />
        </el-form-item>
        <el-form-item label="预计退房" required>
          <el-date-picker v-model="form.expectedCheckOutDate" type="date" placeholder="选择日期" style="width:100%" :disabled-date="d => form.checkInDate && dayjs(d).isBefore(form.checkInDate,'day')" />
        </el-form-item>
        <el-form-item label="费用预估">
          <span v-if="estimatedDays > 0" class="fee">¥128 × {{ estimatedDays }}天 = ¥{{ estimatedFee }}</span>
          <span v-else class="fee-hint">请选择日期</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCheckin = false">取消</el-button>
        <el-button type="primary" :disabled="!canSubmit" :loading="submitting" @click="handleCheckin">确认预约</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useFosterStore } from '@/stores/foster'
import { usePetStore } from '@/stores/pet'
import dayjs from 'dayjs'

const fosterStore = useFosterStore()
const petStore = usePetStore()

onMounted(() => {
  fosterStore.fetchRecords()
  petStore.fetchPets()
})

const showCheckin = ref(false)
const submitting = ref(false)
const form = reactive({ petId: null, checkInDate: '', expectedCheckOutDate: '', dailyFee: 128, storeId: null, storeName: '' })

const estimatedDays = computed(() => {
  if (!form.checkInDate || !form.expectedCheckOutDate) return 0
  return Math.max(1, dayjs(form.expectedCheckOutDate).diff(dayjs(form.checkInDate), 'day'))
})
const estimatedFee = computed(() => (form.dailyFee || 128) * estimatedDays.value)
const canSubmit = computed(() => form.petId && form.checkInDate && form.expectedCheckOutDate && estimatedDays.value > 0)

function statusLabel(s) {
  const map = { 10: '待入住', 20: '寄养中', 30: '已退房', 40: '待结算', 50: '已完成', 99: '已取消' }
  return map[s] || '未知'
}
function statusTag(s) {
  const map = { 10: 'warning', 20: '', 30: 'success', 40: 'warning', 50: 'success', 99: 'info' }
  return map[s] || ''
}

async function handleCheckin() {
  submitting.value = true
  try {
    const pet = petStore.pets.find(p => p.id === form.petId)
    fosterStore.addRecord({
      petId: form.petId, petName: pet?.name, petBreed: pet?.breed,
      storeId: form.storeId || 1, storeName: form.storeName || '待分配', dailyFee: form.dailyFee || 128,
      checkInDate: dayjs(form.checkInDate).format('YYYY-MM-DD'),
      expectedCheckOutDate: dayjs(form.expectedCheckOutDate).format('YYYY-MM-DD'),
    })
    ElMessage.success('预约成功')
    showCheckin.value = false
    form.petId = null; form.checkInDate = ''; form.expectedCheckOutDate = ''
  } catch {
    ElMessage.error('预约失败，请重试')
  } finally {
    submitting.value = false
  }
}

async function handleCancel(id) {
  try {
    await ElMessageBox.confirm('确定要取消此寄养预约吗？', '提示', { type: 'warning' })
    fosterStore.cancelRecord(id)
    ElMessage.success('已取消')
  } catch { /* 取消 */ }
}
</script>

<style scoped>
.foster-page { max-width: var(--content-max-width); margin: 0 auto; padding: 24px 16px; }
.page-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 24px; }
.page-header h1 { font-size: 22px; font-weight: 700; margin: 0; }
.state-box { padding: 80px 0; }
.foster-table { margin-top: 16px; }
.sub { color: var(--text-placeholder); font-size: var(--el-font-size-small); }
.fee { font-size: 18px; font-weight: 700; color: var(--color-price); }
.fee-hint { color: var(--text-placeholder); }
</style>
