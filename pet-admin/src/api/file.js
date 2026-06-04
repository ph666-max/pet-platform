import request from '@/utils/request'

export function getPresignedUrl(filename, contentType, silent = false) {
  return request({ url: '/v1/files/presigned-url', method: 'get', params: { filename, contentType }, silent })
}

export function uploadFileDirect(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({ url: '/v1/files/upload', method: 'post', data: formData })
}

/**
 * 统一上传：先尝试 MinIO 预签名直传（静默失败），降级为后端直传。
 */
export async function smartUpload(file) {
  try {
    const { data } = await getPresignedUrl(file.name, file.type, true)
    const axios = (await import('axios')).default
    await axios.put(data.uploadUrl, file, { headers: { 'Content-Type': file.type } })
    return { objectKey: data.objectKey, accessUrl: data.accessUrl }
  } catch {
    const { data } = await uploadFileDirect(file)
    return { objectKey: data.objectKey, accessUrl: data.accessUrl }
  }
}
