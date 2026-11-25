import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

/**
 * Axios 请求封装
 * 统一处理请求/响应拦截、错误处理、认证等
 */
const request = axios.create({
  baseURL: '',
  timeout: 15000,
  withCredentials: true // 携带Cookie
})

// 请求拦截器：附加token等
request.interceptors.request.use(
  config => {
    const token = sessionStorage.getItem('token')
    if (token) {
      config.headers['token'] = token
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器：统一处理错误
request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res
    }
    // 未登录
    if (res.code === 401) {
      ElMessage.error('登录已过期，请重新登录')
      sessionStorage.clear()
      router.push('/login')
      return Promise.reject(new Error('未登录'))
    }
    ElMessage.error(res.msg || '请求失败')
    return Promise.reject(new Error(res.msg))
  },
  error => {
    if (error.response) {
      if (error.response.status === 401) {
        ElMessage.error('登录已过期，请重新登录')
        sessionStorage.clear()
        router.push('/login')
      } else {
        ElMessage.error('网络请求错误')
      }
    } else {
      ElMessage.error('网络连接失败')
    }
    return Promise.reject(error)
  }
)

export default request
