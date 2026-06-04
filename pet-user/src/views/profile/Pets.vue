<template>
  <div class="pets-page">
    <div class="page-header">
      <el-button link @click="$router.push('/profile')"><el-icon><ArrowLeft /></el-icon> 返回</el-button>
      <h1>宠物档案</h1>
      <el-button type="primary" @click="openAdd"><el-icon><Plus /></el-icon> 添加宠物</el-button>
    </div>

    <!-- empty -->
    <div v-if="petStore.pets.length === 0 && !showDialog" class="state-box">
      <el-empty description="还没有添加宠物">
        <el-button type="primary" @click="openAdd">添加宠物</el-button>
      </el-empty>
    </div>

    <!-- pet cards -->
    <el-row v-if="petStore.pets.length > 0" :gutter="16">
      <el-col v-for="pet in petStore.pets" :key="pet.id" :span="8">
        <el-card shadow="hover" class="pet-card">
          <div class="pet-top">
            <el-avatar :size="56" icon="Guide" />
            <div class="pet-info">
              <h3>{{ pet.name }} <el-tag size="small">{{ pet.gender === 1 ? '公' : pet.gender === 2 ? '母' : '未知' }}</el-tag></h3>
              <p>{{ pet.breed }} · {{ pet.age }}岁</p>
              <p class="pet-vaccine"><el-icon color="#67C23A"><CircleCheck /></el-icon> {{ pet.vaccineHistory?.length || 0 }}次疫苗记录</p>
              <p v-if="pet.allergies?.length" class="pet-allergy"><el-icon color="#E6A23C"><WarningFilled /></el-icon> 过敏：{{ pet.allergies.join(', ') }}</p>
            </div>
          </div>
          <div class="pet-actions">
            <el-button size="small" @click="openEdit(pet)"><el-icon><Edit /></el-icon> 编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(pet.id)"><el-icon><Delete /></el-icon></el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Dialog -->
    <el-dialog
      :title="editingPet ? '编辑宠物' : '添加宠物'"
      v-model="showDialog"
      width="480px"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="form" label-width="80px">
        <el-form-item label="名字" required><el-input v-model="form.name" placeholder="如：旺财" /></el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="种类">
              <el-select v-model="form.species"><el-option label="狗" value="dog" /><el-option label="猫" value="cat" /><el-option label="其他" value="other" /></el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别">
              <el-select v-model="form.gender"><el-option label="公" :value="1" /><el-option label="母" :value="2" /><el-option label="未知" :value="0" /></el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="品种" required><el-input v-model="form.breed" placeholder="如：金毛寻回犬" /></el-form-item>
        <el-form-item label="年龄" required><el-input-number v-model="form.age" :min="0" :max="30" /></el-form-item>
        <el-form-item label="过敏史"><el-input v-model="form.allergiesStr" placeholder="多个用逗号分隔，如：鸡肉,花粉" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">{{ editingPet ? '保存' : '添加' }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ArrowLeft, Plus, Edit, Delete, CircleCheck, WarningFilled } from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { usePetStore } from '@/stores/pet'
import dayjs from 'dayjs'

const petStore = usePetStore()

onMounted(() => {
  petStore.fetchPets()
})

const showDialog = ref(false)
const editingPet = ref(null)
const form = reactive({ name: '', species: 'dog', breed: '', age: 1, gender: 1, allergiesStr: '' })

function openAdd() { editingPet.value = null; clearForm(); showDialog.value = true }
function openEdit(pet) {
  editingPet.value = pet
  form.name = pet.name; form.species = pet.species; form.breed = pet.breed
  form.age = pet.age; form.gender = pet.gender
  form.allergiesStr = (pet.allergies || []).join(', ')
  showDialog.value = true
}
function clearForm() {
  form.name = ''; form.species = 'dog'; form.breed = ''; form.age = 1; form.gender = 1; form.allergiesStr = ''
}
function resetForm() { editingPet.value = null; clearForm() }

function handleSubmit() {
  if (!form.name || !form.breed) { ElMessage.warning('请填写名字和品种'); return }
  const speciesMap = { dog: '狗', cat: '猫', other: '其他' }
  const petData = {
    name: form.name, species: speciesMap[form.species] || form.species, breed: form.breed,
    gender: form.gender,
    birthday: form.age > 0 ? dayjs().subtract(form.age, 'year').format('YYYY-MM-DD') : undefined,
    allergyHistory: form.allergiesStr || '无',
  }
  if (editingPet.value) {
    petStore.updatePet(editingPet.value.id, petData)
    ElMessage.success('已更新')
  } else {
    petStore.addPet({ ...petData })
    ElMessage.success('已添加')
  }
  showDialog.value = false
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('确定要删除此宠物档案吗？', '提示', { type: 'warning' })
    petStore.deletePet(id)
    ElMessage.success('已删除')
  } catch { /* 取消 */ }
}
</script>

<style scoped>
.pets-page { max-width: var(--content-max-width); margin: 0 auto; padding: 24px 16px; }
.page-header { display: flex; align-items: center; gap: 16px; margin-bottom: 24px; }
.page-header h1 { flex: 1; font-size: 22px; font-weight: 700; margin: 0; }
.state-box { padding: 80px 0; }

.pet-card { margin-bottom: 16px; }
.pet-top { display: flex; gap: 14px; margin-bottom: 16px; }
.pet-info h3 { margin: 0 0 4px; font-size: 16px; display: flex; align-items: center; gap: 8px; }
.pet-info p { margin: 0 0 4px; color: var(--text-secondary); font-size: var(--el-font-size-small); }
.pet-vaccine { display: flex; align-items: center; gap: 4px; }
.pet-allergy { display: flex; align-items: center; gap: 4px; color: #E6A23C; font-size: var(--el-font-size-small); }
.pet-actions { display: flex; gap: 8px; justify-content: flex-end; }
</style>
