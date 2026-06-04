<template>
  <div class="review-page">
    <h1 class="page-title">提交评价</h1>

    <!-- 订单商品预览 -->
    <el-card v-if="order" class="section">
      <template #header><h3>评价商品</h3></template>
      <div v-for="it in (order.items || [])" :key="it.id" class="item-row">
        <el-image :src="it.productImage || it.image || it.product?.image" fit="cover" lazy style="width:48px;height:48px;border-radius:4px" />
        <span class="item-name">{{ it.productName || it.name || it.product?.name }}</span>
      </div>
    </el-card>

    <!-- 评价表单 -->
    <el-card class="section">
      <template #header><h3>您的评价</h3></template>
      <el-form label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="rating" :max="5" show-score />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="content"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
            placeholder="分享您的使用体验..."
          />
        </el-form-item>
        <el-form-item label="上传图片">
          <el-upload
            v-model:file-list="fileList"
            list-type="picture-card"
            :limit="9"
            :auto-upload="false"
            accept="image/jpeg,image/png,image/gif,image/webp"
            :http-request="handleUpload"
            :before-upload="beforeUpload"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <p class="upload-hint">最多 9 张，单张 ≤10MB，支持 jpg/png/gif/webp</p>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" :disabled="rating === 0" @click="handleSubmit">
            提交评价
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useOrderStore } from '@/stores/order'
import { createReview } from '@/api/review'
import { useUpload } from '@/composables/useUpload'

const route = useRoute()
const router = useRouter()
const orderStore = useOrderStore()

const orderId = route.query.orderId
const order = ref(null)
const rating = ref(0)
const content = ref('')
const { uploadFile } = useUpload({ maxSize: 10 * 1024 * 1024 })
const fileList = ref([])
const uploadedUrls = ref([])
const submitting = ref(false)

function beforeUpload(file) {
  const allowed = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
  if (!allowed.includes(file.type)) { ElMessage.error('不支持的文件类型'); return false }
  if (file.size > 10 * 1024 * 1024) { ElMessage.error('文件大小不能超过 10MB'); return false }
  return true
}

async function handleUpload(options) {
  const result = await uploadFile(options.file)
  if (result) {
    uploadedUrls.value.push(result.accessUrl)
    // 替换 fileList 中的 url 为真实 accessUrl
    const item = fileList.value.find(f => f.uid === options.file.uid)
    if (item) item.url = result.accessUrl
  }
}

onMounted(() => {
  order.value = orderStore.orders.find(o => String(o.id) === String(orderId)) || null
})

async function handleSubmit() {
  if (rating.value === 0) return
  submitting.value = true
  try {
    await createReview({
      orderId: Number(orderId),
      star: rating.value,
      content: content.value,
      photoUrls: uploadedUrls.value,
    })
    orderStore.updateOrderStatus(orderId, 50)
    ElMessage.success('评价提交成功')
    router.push('/orders')
  } catch {
    ElMessage.error('提交失败，请重试')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.review-page { max-width: 680px; margin: 0 auto; padding: 24px 16px 40px; }
.page-title { font-size: 22px; font-weight: 700; margin: 0 0 24px; }
.section { margin-bottom: 16px; }
.section h3 { margin: 0; font-size: 16px; }

.item-row { display: flex; align-items: center; gap: 12px; padding: 8px 0; }
.item-name { font-weight: 500; }

.upload-hint { color: var(--text-placeholder); font-size: var(--el-font-size-small); margin-top: 4px; }
</style>
