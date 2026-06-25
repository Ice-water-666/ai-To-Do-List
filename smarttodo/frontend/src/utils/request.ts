import axios, { type AxiosInstance } from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import type { ApiResult } from '@/types'

const request: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 请求拦截器：附加 Token
request.interceptors.request.use((config) => {
  const token = localStorage.getItem('smarttodo_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    const res: ApiResult<unknown> = response.data
    if (res.code === 200) {
      return res.data as any
    }
    if (res.code === 401) {
      ElMessage.warning('请先登录')
      localStorage.removeItem('smarttodo_token')
      localStorage.removeItem('smarttodo_user')
      router.push('/login')
    } else {
      ElMessage.error(res.message || '操作失败')
    }
    return Promise.reject(new Error(res.message || 'Error'))
  },
  (error) => {
    if (error.response?.status === 401) {
      ElMessage.warning('登录已失效')
      localStorage.removeItem('smarttodo_token')
      localStorage.removeItem('smarttodo_user')
      router.push('/login')
    } else {
      ElMessage.error(error.response?.data?.message || error.message || '网络异常')
    }
    return Promise.reject(error)
  }
)

export default request
