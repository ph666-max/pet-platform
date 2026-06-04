import axios from 'axios'
import { ElMessage, ElNotification } from 'element-plus'

const BIZ_ERROR_MAP = {
  3005: '商品价格已变动，请重新结算',
  3006: '购物车已变动，请重新结算',
  1040: '登录已过期，请重新登录',
  1041: '权限不足',
}

function isTokenExpiringSoon() {
  const raw = localStorage.getItem('pet-auth')
  if (!raw) return true
  try {
    const parsed = JSON.parse(raw)
    if (!parsed.token) return true
    const parts = parsed.token.split('.')
    if (parts.length !== 3) return true
    const payload = JSON.parse(atob(parts[1]))
    if (!payload.exp) return true
    return Date.now() > payload.exp * 1000 - 5 * 60 * 1000
  } catch {
    return true
  }
}

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
  paramsSerializer: {
    serialize(params) {
      const parts = []
      for (const [key, val] of Object.entries(params)) {
        if (Array.isArray(val)) {
          val.forEach(v => parts.push(`${encodeURIComponent(key)}=${encodeURIComponent(v)}`))
        } else if (val !== undefined && val !== null) {
          parts.push(`${encodeURIComponent(key)}=${encodeURIComponent(val)}`)
        }
      }
      return parts.join('&')
    },
  },
})

let tokenExpiryNotified = false

request.interceptors.request.use(
  (config) => {
    const raw = localStorage.getItem('pet-auth')
    if (raw) {
      try {
        const parsed = JSON.parse(raw)
        if (parsed.token) {
          // 主动检查 token 是否过期
          const parts = parsed.token.split('.')
          if (parts.length === 3) {
            const payload = JSON.parse(atob(parts[1]))
            if (payload.exp && Date.now() > payload.exp * 1000) {
              // token 已过期，阻止请求，弹出登录
              if (!tokenExpiryNotified) {
                tokenExpiryNotified = true
                localStorage.removeItem('pet-auth')
                ElNotification({
                  title: '登录已过期',
                  message: '请重新登录后再继续操作',
                  type: 'warning',
                  duration: 5000,
                })
                window.dispatchEvent(new CustomEvent('auth:logout'))
                window.dispatchEvent(new CustomEvent('auth:needLogin'))
              }
              return Promise.reject(new Error('TOKEN_EXPIRED'))
            }
            // 即将过期提醒（剩余 < 2小时）
            if (payload.exp && Date.now() > payload.exp * 1000 - 2 * 60 * 60 * 1000) {
              if (!tokenExpiryNotified) {
                tokenExpiryNotified = true
                ElNotification({
                  title: '登录即将过期',
                  message: '您的登录状态即将过期，建议尽快保存操作并重新登录',
                  type: 'info',
                  duration: 8000,
                })
              }
            } else {
              tokenExpiryNotified = false
            }
          }
          config.headers.Authorization = `Bearer ${parsed.token}`
        }
      } catch {}
    }
    return config
  },
  (error) => Promise.reject(error),
)

request.interceptors.response.use(
  (res) => {
    const body = res.data
    if (!body || typeof body.code === 'undefined') {
      if (!res.config?.silent) {
        ElMessage.error('响应格式异常')
      }
      return Promise.reject(new Error('INVALID_RESPONSE'))
    }
    if (body.code == 200) {
      return body.data
    }
    if (!res.config?.silent) {
      const friendlyMsg = BIZ_ERROR_MAP[body.code] || body.msg || '请求失败'
      ElMessage.error(friendlyMsg)
    }
    const err = new Error(body.msg || '请求失败')
    err.code = body.code
    if (body.code == 1040 || body.code == 1041) {
      localStorage.removeItem('pet-auth')
      window.dispatchEvent(new CustomEvent('auth:logout'))
    }
    return Promise.reject(err)
  },
  (error) => {
    if (error.response) {
      const { status, data } = error.response
      if (status === 401 || status === 403) {
        localStorage.removeItem('pet-auth')
        if (!error.config?.silent) {
          ElNotification({
            title: '登录已过期',
            message: '请重新登录后再继续操作',
            type: 'warning',
            duration: 5000,
          })
        }
        window.dispatchEvent(new CustomEvent('auth:logout'))
        window.dispatchEvent(new CustomEvent('auth:needLogin'))
        return Promise.reject(error)
      }
      if (!error.config?.silent) {
        const msg = data?.msg || '服务器异常'
        ElMessage.error(msg)
      }
      return Promise.reject(error)
    }
    return Promise.reject(error)
  },
)

export { isTokenExpiringSoon }
export default request
