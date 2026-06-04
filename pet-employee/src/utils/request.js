import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000,
})

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('employee_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

request.interceptors.response.use(
  (response) => {
    if (response.config.responseType === 'blob') {
      return response
    }
    const res = response.data
    if (res.code != 200) {
      if (!response.config?.silent) {
        ElMessage.error(res.msg || '请求失败')
      }
      if (res.code == 401) {
        localStorage.removeItem('employee_token')
        router.push('/login')
      }
      return Promise.reject(new Error(res.msg))
    }
    return res
  },
  (error) => {
    const status = error.response?.status
    // 401 或 403（Token 过期/无效）→ 清除登录态，跳转登录页
    if (status === 401 || status === 403) {
      localStorage.removeItem('employee_token')
      localStorage.removeItem('employee_role')
      localStorage.removeItem('employee_permissions')
      router.push('/login')
      return Promise.reject(error)
    }
    if (!error.config?.silent) {
      ElMessage.error(error.response?.data?.msg || error.message || '网络错误')
    }
    return Promise.reject(error)
  }
)

export default request
