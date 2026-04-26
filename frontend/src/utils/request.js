import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
})

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

let isRefreshing = false

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res
    } else if (res.code === 401) {
      if (!isRefreshing) {
        isRefreshing = true
        ElMessageBox.confirm('登录状态已过期，请重新登录', '系统提示', {
          confirmButtonText: '重新登录',
          cancelButtonText: '取消',
          type: 'warning',
          showClose: false
        }).then(() => {
          const userStore = useUserStore()
          userStore.logout()
        }).finally(() => {
          isRefreshing = false
        })
      }
      return Promise.reject(new Error(res.message || '未授权'))
    } else {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || 'Error'))
    }
  },
  (error) => {
    console.error('Request Error:', error)
    
    if (error.response) {
      if (error.response.status === 401) {
        if (!isRefreshing) {
          isRefreshing = true
          localStorage.removeItem('token')
          router.push('/login')
          isRefreshing = false
        }
        return Promise.reject(new Error('未授权'))
      }
      ElMessage.error(`请求失败: ${error.response.status}`)
    } else if (error.code === 'ECONNABORTED' || error.message.includes('timeout')) {
      ElMessage.error('请求超时，请稍后重试')
    } else if (error.message === 'Network Error') {
      console.warn('Network Error - 后端服务可能未启动或跨域问题')
      ElMessage.error('网络错误，请检查后端服务是否启动')
    } else {
      ElMessage.error(error.message || '网络错误')
    }
    
    return Promise.reject(error)
  }
)

export default request
