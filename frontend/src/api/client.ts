import axios from 'axios'
import type { ApiEnvelope } from './types'

// 创建统一的 Axios 实例。前端所有接口都从这里发出，方便统一配置 baseURL、超时和拦截器。
const client = axios.create({
  baseURL: '/api',
  timeout: 30000,
})

client.interceptors.request.use((config) => {
  // 登录后 token 保存在 localStorage。每次请求自动带上 Authorization，后端拦截器会验证它。
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

client.interceptors.response.use(
  (response) => {
    const body = response.data as ApiEnvelope<unknown>
    // 如果不是后端约定的 ApiEnvelope 格式，就保持原样返回。
    if (!body || typeof body.code !== 'number') {
      return response
    }
    if (body.code !== 0) {
      // 401 表示登录失效：清空本地会话并跳转到登录页。
      if (body.code === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        if (!window.location.pathname.includes('/login')) {
          window.location.href = '/login'
        }
      }
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    // 请求成功时只把 data 返回给业务页面，页面就不用每次都写 res.data.data。
    return { ...response, data: body.data }
  },
  (err) => Promise.reject(err),
)

export async function unwrap<T>(p: Promise<{ data: T }>): Promise<T> {
  const res = await p
  return res.data
}

export { client }
