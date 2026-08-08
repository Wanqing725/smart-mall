import axios from 'axios'
import { ElLoading, ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/loading/style/css'
import router from '@/router'

// 用于刷新 Token 的裸请求实例（避免拦截器循环）
const raw = axios.create({
  baseURL: '/api',
  timeout: 15000
})

let refreshPromise = null

function delay(ms) {
  return new Promise((resolve) => {
    setTimeout(resolve, ms)
  })
}

function isAdminRequest(url) {
  return String(url || '').startsWith('/admin')
}

function getToken(url) {
  return isAdminRequest(url)
    ? localStorage.getItem('adminToken')
    : localStorage.getItem('token')
}

/**
 * 刷新 Token（并发请求只刷新一次）
 */
function refreshTokens() {
  if (!refreshPromise) {
    refreshPromise = raw
      .post('/auth/refresh', { refreshToken: localStorage.getItem('refreshToken') })
      .then((response) => {
        const res = response.data
        if (res.code !== 200) {
          throw new Error(res.message || '登录已过期')
        }
        localStorage.setItem('token', res.data.accessToken)
        localStorage.setItem('refreshToken', res.data.refreshToken)
        return res.data.accessToken
      })
      .catch((error) => {
        localStorage.removeItem('token')
        localStorage.removeItem('refreshToken')
        localStorage.removeItem('user')
        throw error
      })
      .finally(() => {
        refreshPromise = null
      })
  }
  return refreshPromise
}

function toLoginPage() {
  if (router.currentRoute.value.path !== '/login') {
    router.push({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
  }
}

/**
 * Axios 实例：统一 Token、Loading、错误提示与 Result<T> 解包
 */
const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 请求拦截器：自动携带 JWT、按需开启全局 Loading
request.interceptors.request.use((config) => {
  const token = getToken(config.url)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  if (config.showLoading) {
    config._loadingInstance = ElLoading.service({
      lock: true,
      text: '加载中...',
      background: 'rgba(255, 255, 255, 0.6)'
    })
  }
  return config
})

// 响应拦截器：统一处理后端 Result 结构
request.interceptors.response.use(
  (response) => {
    closeLoading(response.config)
    const res = response.data
    if (res.code === 200) {
      return res
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    closeLoading(error.config)
    const { config } = error
    const status = error.response?.status
    const url = String(config?.url || '')
    const isAuthRequest = url.includes('/auth/login') || url.includes('/auth/refresh')
    const method = String(config?.method || 'get').toLowerCase()

    // 网络异常或 5xx：GET/DELETE 自动重试一次（带退避）
    if (
      config &&
      !config._retried &&
      (!status || status >= 500) &&
      !isAuthRequest &&
      ['get', 'delete'].includes(method)
    ) {
      config._retried = true
      return delay(300).then(() => request(config))
    }

    // Access Token 过期：尝试用 Refresh Token 刷新后重放请求
    if (status === 401 && config && !config._retried && !isAuthRequest && !isAdminRequest(url)) {
      return refreshTokens()
        .then((newToken) => {
          config._retried = true
          config.headers = config.headers || {}
          config.headers.Authorization = `Bearer ${newToken}`
          return request(config)
        })
        .catch(() => {
          ElMessage.error('登录已过期，请重新登录')
          toLoginPage()
          return Promise.reject(error)
        })
    }
    if (status === 401) {
      if (isAdminRequest(url)) {
        localStorage.removeItem('adminToken')
        localStorage.removeItem('adminUser')
        if (router.currentRoute.value.path !== '/admin/login') {
          router.push('/admin/login')
        }
      } else {
        localStorage.removeItem('token')
        localStorage.removeItem('refreshToken')
        localStorage.removeItem('user')
        toLoginPage()
      }
      ElMessage.error('未登录或登录已过期')
    } else {
      ElMessage.error(error.response?.data?.message || error.message || '网络异常')
    }
    return Promise.reject(error)
  }
)

function closeLoading(config) {
  if (config?._loadingInstance) {
    config._loadingInstance.close()
  }
}

export default request
