import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadFile } from '@/api/file'

const ALLOWED_TYPES = ['image/jpeg', 'image/png', 'image/gif', 'image/webp', 'video/mp4', 'application/pdf']
const DEFAULT_MAX_SIZE = 10 * 1024 * 1024 // 10MB

/**
 * @param {{ maxSize?: number, allowedTypes?: string[] }} options
 */
export function useUpload(options = {}) {
  const maxSize = options.maxSize || DEFAULT_MAX_SIZE
  const allowedTypes = options.allowedTypes || ALLOWED_TYPES

  const fileList = ref([])
  const uploading = ref(false)

  async function doUpload(rawFile) {
    // ① JS 端校验 MIME
    if (!allowedTypes.includes(rawFile.type)) {
      ElMessage.error(`不支持的文件类型：${rawFile.type}`)
      return null
    }

    // ② JS 端校验大小
    if (rawFile.size > maxSize) {
      const limitMB = (maxSize / 1024 / 1024).toFixed(0)
      ElMessage.error(`文件大小不能超过 ${limitMB}MB`)
      return null
    }

    uploading.value = true
    try {
      // ③ 统一上传（自动 MinIO → 降级直传）
      const result = await uploadFile(rawFile)
      return { objectKey: result.objectKey, accessUrl: result.accessUrl }
    } catch {
      ElMessage.error('上传失败，请重试')
      return null
    } finally {
      uploading.value = false
    }
  }

  function removeFile(index) {
    fileList.value.splice(index, 1)
  }

  function clearFiles() {
    fileList.value = []
  }

  return { fileList, uploading, uploadFile: doUpload, removeFile, clearFiles }
}
