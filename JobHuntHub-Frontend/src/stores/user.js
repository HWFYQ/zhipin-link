import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { loginApi, registerApi, getUserInfoApi } from '@/api/user'
import { formatDataUrls } from '@/utils/url'

export const useUserStore = defineStore('user', () => {
  // 状态
  const user = ref(null)
  const token = ref(localStorage.getItem('token') || '')

  // 计算属性
  const isLoggedIn = computed(() => !!token.value && !!user.value)
  const isAdmin = computed(() => user.value?.role === 'admin')
  const isJobseeker = computed(() => user.value?.role === 'jobseeker')
  const isRecruiter = computed(() => user.value?.role === 'recruiter')
  const userName = computed(() => user.value?.username || '')
  const userId = computed(() => user.value?.id || null)
  const userAvatar = computed(() => user.value?.avatar || '')
  const userRole = computed(() => user.value?.role || '')
  const userInfo = computed(() => user.value) // 别名，保持向后兼容

  // 动作
  const setToken = (newToken) => {
    token.value = newToken
    if (newToken) {
      localStorage.setItem('token', newToken)
    } else {
      localStorage.removeItem('token')
    }
  }

  const setUser = (userData) => {
    if (userData) {
      // 自动处理用户数据中的URL字段
      const processedData = formatDataUrls(userData)
      user.value = { ...user.value, ...processedData }
    } else {
      user.value = userData
    }
  }

  const login = async (credentials) => {
    try {
      const response = await loginApi(credentials)
      if (response.success) {
        setToken(response.data.token)
        setUser(response.data.user)
        ElMessage.success('登录成功')
        return { success: true }
      } else {
        ElMessage.error(response.message || '登录失败')
        return { success: false, message: response.message }
      }
    } catch (error) {
      console.error('登录错误:', error)
      ElMessage.error('登录过程中发生错误')
      return { success: false, message: '登录过程中发生错误' }
    }
  }

  const register = async (userData) => {
    try {
      const response = await registerApi(userData)
      if (response.success) {
        ElMessage.success('注册成功，请登录')
        return { success: true }
      } else {
        ElMessage.error(response.message || '注册失败')
        return { success: false, message: response.message }
      }
    } catch (error) {
      console.error('注册错误:', error)
      ElMessage.error('注册过程中发生错误')
      return { success: false, message: '注册过程中发生错误' }
    }
  }

  const logout = () => {
    setToken('')
    setUser(null)
    ElMessage.success('已退出登录')
  }

  const getUserInfo = async () => {
    try {
      if (!token.value) {
        return { success: false, message: '未登录' }
      }

      const response = await getUserInfoApi()
      if (response.success && response.data) {
        setUser(response.data)
        console.log('用户信息更新成功:', response.data)
        return { success: true }
      } else {
        console.error('获取用户信息失败:', response.message)
        return { success: false, message: response.message || '获取用户信息失败' }
      }
    } catch (error) {
      console.error('获取用户信息错误:', error)
      if (error.response?.status === 401) {
        logout()
        return { success: false, message: '登录已过期，请重新登录' }
      }
      return { success: false, message: '获取用户信息失败' }
    }
  }

  const fetchUserInfo = async () => {
    return await getUserInfo()
  }

  const updateAvatar = (avatarUrl) => {
    if (user.value) {
      user.value.avatar = avatarUrl
    }
  }

  // 初始化时获取用户信息
  if (token.value) {
    getUserInfo()
  }

  return {
    // 状态
    user,
    token,
    // 计算属性
    isLoggedIn,
    isAdmin,
    isJobseeker,
    isRecruiter,
    userName,
    userId,
    userAvatar,
    userRole,
    userInfo, // 别名
    // 动作
    login,
    register,
    logout,
    getUserInfo,
    fetchUserInfo,
    updateAvatar,
    setUser,
    setToken
  }
})