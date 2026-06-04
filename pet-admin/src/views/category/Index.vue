<script setup>
import { ref, onMounted } from 'vue'
import { getCategoryTree, createCategory, updateCategory, deleteCategory } from '@/api/product'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const treeData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增分类')
const form = ref({ name: '', parentId: 0, sort: 0, status: 1 })
const editingId = ref(null)
const parentOptions = ref([])

const fetchTree = async () => {
  loading.value = true
  try {
    const res = await getCategoryTree()
    treeData.value = res.data || []
    parentOptions.value = [{ id: 0, name: '顶级分类' }, ...flattenTree(res.data || [])]
  } catch {} finally {
    loading.value = false
  }
}

const flattenTree = (tree) => {
  const result = []
  for (const node of tree) {
    result.push({ id: node.id, name: node.name })
    if (node.children?.length) {
      result.push(...flattenTree(node.children))
    }
  }
  return result
}

const onAdd = (parentId = 0) => {
  dialogTitle.value = '新增分类'
  editingId.value = null
  form.value = { name: '', parentId, sort: 0, status: 1 }
  dialogVisible.value = true
}

const onEdit = (row) => {
  dialogTitle.value = '编辑分类'
  editingId.value = row.id
  form.value = { name: row.name, parentId: row.parentId || 0, sort: row.sort || 0, status: row.status }
  dialogVisible.value = true
}

const onDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除分类「${row.name}」吗？`, '删除确认', { type: 'warning' })
    await deleteCategory(row.id)
    ElMessage.success('已删除')
    fetchTree()
  } catch {}
}

const onSubmit = async () => {
  if (!form.value.name.trim()) return ElMessage.warning('请输入分类名称')
  try {
    if (editingId.value) {
      await updateCategory(editingId.value, form.value)
      ElMessage.success('修改成功')
    } else {
      await createCategory(form.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchTree()
  } catch {}
}

const statusTag = (status) => status === 1 ? 'success' : 'info'
const statusText = (status) => status === 1 ? '启用' : '禁用'

onMounted(fetchTree)
</script>

<template>
  <div class="page">
    <el-page-header>
      <template #content>
        <span class="page-title">分类管理</span>
      </template>
    </el-page-header>

    <el-card style="margin-top: var(--spacing-base)">
      <template #header>
        <div class="card-header">
          <el-button type="success" @click="onAdd()">新增分类</el-button>
        </div>
      </template>

      <el-skeleton v-if="loading" :rows="5" animated />
      <el-empty v-else-if="!treeData.length" description="暂无分类">
        <el-button type="success" @click="onAdd()">新增分类</el-button>
      </el-empty>
      <el-table v-else :data="treeData" row-key="id" default-expand-all
        :tree-props="{ children: 'children' }" border>
        <el-table-column prop="name" label="分类名称" min-width="200" />
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" align="center">
          <template #default="{ row }">
            <el-button type="primary" link @click="onAdd(row.id)">添加子分类</el-button>
            <el-button type="primary" link @click="onEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="onDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="520px" destroy-on-close>
      <el-form :model="form" label-width="80px">
        <el-form-item label="父分类">
          <el-select v-model="form.parentId" placeholder="请选择">
            <el-option v-for="p in parentOptions" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类名称">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page {
  padding: var(--spacing-base);
}
.page-title {
  font-size: var(--font-md);
  font-weight: var(--weight-semibold);
}
.card-header {
  display: flex;
  justify-content: flex-end;
}
</style>
