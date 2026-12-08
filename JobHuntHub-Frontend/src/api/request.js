import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import router from '@/router'
import { formatDataUrls } from '@/utils/url'

// 创建axios实例
const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 创建AI专用的axios实例（超时时间更长）
export const aiRequest = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 300000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 通用响应处理函数
const handleResponse = (response) => {
  const { data } = response
  let processedData = data

  if (data.success !== undefined) {
    processedData = data
  } else if (data.code !== undefined) {
    processedData = {
      code: parseInt(data.code) || 200,
      success: data.code === '200',
      message: data.message || '操作成功',
      data: data.data
    }
  } else {
    processedData = {
      code: 200,
      success: true,
      data: data,
      message: 'success'
    }
  }

  if (processedData.success && processedData.data) {
    processedData.data = formatDataUrls(processedData.data)
  }

  return processedData
}

// 通用错误处理函数
const handleError = (error, isAiRequest = false) => {
  const { response, message } = error
  const userStore = useUserStore()

  if (response) {
    const { status, data } = response

    switch (status) {
      case 401:
        ElMessage.error('登录已过期，请重新登录')
        userStore.logout()
        router.push('/login')
        break
      case 403:
        ElMessage.error('没有权限访问该资源')
        break
      case 404:
        ElMessage.error('请求的资源不存在')
        break
      case 500:
        ElMessage.error('服务器内部错误')
        break
      default:
        ElMessage.error(data?.message || `请求失败 (${status})`)
    }
  } else if (message.includes('timeout')) {
    if (isAiRequest) {
      ElMessage.error('AI生成超时，请稍后重试（AI生成通常需要1-3分钟）')
    } else {
      ElMessage.error('请求超时，请检查网络连接')
    }
  } else if (message.includes('Network Error')) {
    ElMessage.error('网络连接错误，请检查网络')
  } else {
    ElMessage.error('请求失败，请稍后重试')
  }

  return Promise.reject(error)
}

// 响应拦截器
request.interceptors.response.use(
  handleResponse,
  (error) => handleError(error, false)
)

// AI请求拦截器
aiRequest.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  (error) => {
    console.error('AI请求错误:', error)
    return Promise.reject(error)
  }
)

aiRequest.interceptors.response.use(
  handleResponse,
  (error) => handleError(error, true)
)

export default request