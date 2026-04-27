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

const pendingRequests = new Map()

const generateRequestKey = (config) => {
  const { method, url, params, data } = config
  return [method, url, JSON.stringify(params), JSON.stringify(data)].join('&')
}

const addPendingRequest = (config) => {
  const requestKey = generateRequestKey(config)
  config.cancelToken = config.cancelToken || new axios.CancelToken((cancel) => {
    if (!pendingRequests.has(requestKey)) {
      pendingRequests.set(requestKey, cancel)
    }
  })
}

const removePendingRequest = (config) => {
  const requestKey = generateRequestKey(config)
  if (pendingRequests.has(requestKey)) {
    const cancel = pendingRequests.get(requestKey)
    cancel('Duplicate request canceled')
    pendingRequests.delete(requestKey)
  }
}

request.interceptors.request.use(
  (config) => {
    removePendingRequest(config)
    addPendingRequest(config)
    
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
    removePendingRequest(response.config)
    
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
      return Promise.reject({ ...res, response })
    } else {
      const url = response.config.url || ''
      if (url.includes('/auth/login') || url.includes('/captcha/')) {
        return Promise.reject({ ...res, response })
      }
      
      ElMessage.error(res.message || '请求失败')
      return Promise.reject({ ...res, response })
    }
  },
  (error) => {
    if (error.config) {
      removePendingRequest(error.config)
    }
    
    console.error('Request Error:', error)
    
    if (error.code === 'ECONNABORTED' && error.message.includes('timeout')) {
      return handleTimeout(error)
    } else if (error.message === 'Network Error') {
      return handleNetworkError(error)
    } else if (error.response) {
      const { status, data } = error.response
      
      if (status === 401) {
        if (!isRefreshing) {
          isRefreshing = true
          localStorage.removeItem('token')
          router.push('/login')
          isRefreshing = false
        }
        return Promise.reject(new Error('未授权'))
      } else if (status === 403) {
        ElMessage.error('没有权限访问该资源')
      } else if (status === 404) {
        ElMessage.error('请求的资源不存在')
      } else if (status === 500) {
        ElMessage.error('服务器内部错误，请稍后重试')
      } else if (status === 502 || status === 503 || status === 504) {
        ElMessage.error('服务器暂时不可用，请稍后重试')
      } else {
        ElMessage.error(`请求失败: ${status}`)
      }
    } else if (error.code === 'ECONNABORTED') {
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

const handleTimeout = (error) => {
  return new Promise((resolve, reject) => {
    ElMessageBox.confirm('请求超时，是否重试？', '提示', {
      confirmButtonText: '重试',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      request(error.config)
        .then(response => resolve(response))
        .catch(err => reject(err))
    }).catch(() => {
      reject(error)
    })
  })
}

const handleNetworkError = (error) => {
  return new Promise((resolve, reject) => {
    ElMessageBox.confirm('网络连接失败，是否重试？', '提示', {
      confirmButtonText: '重试',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      request(error.config)
        .then(response => resolve(response))
        .catch(err => reject(err))
    }).catch(() => {
      reject(error)
    })
  })
}

export default request
