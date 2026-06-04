import request from './request'

const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

export async function getPresignedUrl(filename, contentType, silent = false) {
  if (USE_MOCK) {
    return { uploadUrl: null, objectKey: `mock/${Date.now()}_${filename}`, accessUrl: '' }
  }
  return request({
    url: '/v1/files/presigned-url',
    method: 'get',
    params: { filename, contentType },
    silent,
  })
}

export async function uploadFileDirect(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({ url: '/v1/files/upload', method: 'post', data: formData })
}

export async function uploadFile(file) {
  if (USE_MOCK) {
    return { accessUrl: URL.createObjectURL(file) }
  }
  const contentType = file.type || 'image/jpeg'
  try {
    // 尝试 MinIO 预签名直传（静默失败）
    const { uploadUrl, objectKey, accessUrl } = await getPresignedUrl(file.name, contentType, true)
    if (!uploadUrl) return { objectKey, accessUrl }
    await fetch(uploadUrl, {
      method: 'put',
      body: file,
      headers: { 'Content-Type': contentType },
    })
    return { objectKey, accessUrl }
  } catch {
    // MinIO 不可用，降级为后端直传
    const data = await uploadFileDirect(file)
    return { objectKey: data.objectKey, accessUrl: data.accessUrl }
  }
}
