<script setup>
import { ref, onMounted } from 'vue'
import { getProductList, createProduct, updateProduct, deleteProduct, shelveProduct, getCategoryTree } from '@/api/product'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const searchForm = ref({ name: '', categoryId: null, brand: '' })
const categoryTree = ref([])
const categoryOptions = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('新增商品')
const form = ref({
  categoryId: null, name: '', brand: '', subtitle: '', mainImage: '',
  images: [], detail: '', price: null, marketPrice: null, stock: 0, skus: [],
})
const editingId = ref(null)

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getProductList({ page: page.value, size: size.value, ...searchForm.value })
    list.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch {} finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  try {
    const res = await getCategoryTree()
    categoryTree.value = res.data || []
    categoryOptions.value = flattenTree(res.data || [])
  } catch {}
}

const flattenTree = (tree) => {
  const result = []
  for (const node of tree) {
    result.push({ id: node.id, name: node.name })
    if (node.children?.length) result.push(...flattenTree(node.children))
  }
  return result
}

const onSearch = () => { page.value = 1; fetchData() }
const onPageChange = (p) => { page.value = p; fetchData() }

const onAdd = () => {
  dialogTitle.value = '新增商品'
  editingId.value = null
  form.value = { categoryId: null, name: '', brand: '', subtitle: '', mainImage: '', images: [], detail: '', price: null, marketPrice: null, stock: 0, skus: [] }
  dialogVisible.value = true
}

const onEdit = (row) => {
  dialogTitle.value = '编辑商品'
  editingId.value = row.id
  form.value = {
    categoryId: row.categoryId, name: row.name, brand: row.brand || '',
    subtitle: row.subtitle || '', mainImage: row.mainImage, images: row.images ? JSON.parse(row.images) : [],
    detail: row.detail || '', price: row.price, marketPrice: row.marketPrice, stock: row.stock,
    skus: row.skus || [],
  }
  dialogVisible.value = true
}

const onDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除商品「${row.name}」吗？`, '删除确认', { type: 'warning' })
    await deleteProduct(row.id)
    ElMessage.success('已删除')
    fetchData()
  } catch {}
}

const onShelve = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const text = newStatus === 1 ? '上架' : '下架'
  try {
    await ElMessageBox.confirm(`确定${text}「${row.name}」吗？`, `${text}确认`)
    await shelveProduct(row.id, newStatus)
    ElMessage.success(`已${text}`)
    fetchData()
  } catch {}
}

const addSku = () => {
  form.value.skus.push({ skuCode: '', specs: '', price: null, stock: 0 })
}

const removeSku = (index) => {
  form.value.skus.splice(index, 1)
}

const onSubmit = async () => {
  if (!form.value.name.trim()) return ElMessage.warning('请输入商品名称')
  if (!form.value.categoryId) return ElMessage.warning('请选择分类')
  if (!form.value.price) return ElMessage.warning('请输入价格')
  try {
    if (editingId.value) {
      await updateProduct(editingId.value, form.value)
      ElMessage.success('修改成功')
    } else {
      await createProduct(form.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch {}
}

onMounted(() => {
  fetchCategories()
  fetchData()
})
</script>

<template>
  <div class="page">
    <el-page-header>
      <template #content>
        <span class="page-title">商品管理</span>
      </template>
    </el-page-header>

    <el-card style="margin-top: var(--spacing-base)">
      <el-form :inline="true" :model="searchForm" @submit.prevent="onSearch">
        <el-form-item label="商品名称">
          <el-input v-model="searchForm.name" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="品牌">
          <el-input v-model="searchForm.brand" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择" clearable>
            <el-option v-for="c in categoryOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSearch">搜索</el-button>
          <el-button type="success" @click="onAdd">新增商品</el-button>
        </el-form-item>
      </el-form>

      <el-skeleton v-if="loading" :rows="5" animated />
      <el-empty v-else-if="!list.length" description="暂无商品">
        <el-button type="success" @click="onAdd">新增商品</el-button>
      </el-empty>
      <template v-else>
        <el-table :data="list" border>
          <el-table-column prop="name" label="商品名称" min-width="180" />
          <el-table-column prop="brand" label="品牌" width="100" />
          <el-table-column prop="categoryName" label="分类" width="120" />
          <el-table-column label="价格" width="100" align="right">
            <template #default="{ row }">
              <span style="color: var(--color-danger); font-weight: var(--weight-semibold)">
                ¥{{ row.price }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="stock" label="库存" width="80" align="center" />
          <el-table-column prop="sales" label="销量" width="80" align="center" />
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'">
                {{ row.status === 1 ? '上架' : '下架' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220" align="center" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="onEdit(row)">编辑</el-button>
              <el-button :type="row.status === 1 ? 'warning' : 'success'" link @click="onShelve(row)">
                {{ row.status === 1 ? '下架' : '上架' }}
              </el-button>
              <el-button type="danger" link @click="onDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination">
          <el-pagination
            v-model:current-page="page"
            :page-size="size"
            :total="total"
            layout="total, prev, pager, next"
            @current-change="onPageChange"
          />
        </div>
      </template>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="680px" destroy-on-close>
      <el-form :model="form" label-width="80px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="商品名称">
              <el-input v-model="form.name" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类">
              <el-select v-model="form.categoryId" placeholder="请选择">
                <el-option v-for="c in categoryOptions" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="品牌">
              <el-input v-model="form.brand" placeholder="请输入" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="副标题">
              <el-input v-model="form.subtitle" placeholder="请输入" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="售价">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="市场价">
              <el-input-number v-model="form.marketPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="库存">
              <el-input-number v-model="form.stock" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="主图URL">
          <el-input v-model="form.mainImage" placeholder="主图地址" />
        </el-form-item>
        <el-form-item label="商品详情">
          <el-input v-model="form.detail" type="textarea" :rows="3" placeholder="商品详情" />
        </el-form-item>

        <el-divider content-position="left">SKU 管理</el-divider>
        <div v-for="(sku, i) in form.skus" :key="i" class="sku-row">
          <el-input v-model="sku.skuCode" placeholder="SKU编码" style="width: 150px" />
          <el-input v-model="sku.specs" placeholder='规格JSON 如{"颜色":"白"}' style="flex: 1" />
          <el-input-number v-model="sku.price" :min="0" :precision="2" placeholder="价格" style="width: 120px" />
          <el-input-number v-model="sku.stock" :min="0" placeholder="库存" style="width: 100px" />
          <el-button type="danger" link @click="removeSku(i)">删除</el-button>
        </div>
        <el-button type="primary" plain @click="addSku" style="margin-top: var(--spacing-sm)">+ 添加 SKU</el-button>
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
.pagination {
  margin-top: var(--spacing-base);
  display: flex;
  justify-content: flex-end;
}
.sku-row {
  display: flex;
  gap: var(--spacing-sm);
  align-items: center;
  margin-bottom: var(--spacing-sm);
}
</style>
