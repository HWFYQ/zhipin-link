import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  applyJobApi,
  withdrawApplicationApi,
  getMyApplicationsApi,
  getReceivedApplicationsApi,
  getAllApplicationsApi,
  getApplicationByIdApi,
  updateApplicationStatusApi
} from '@/api/application'

export const useApplicationStore = defineStore('application', () => {
  const myApplications = ref([])
  const receivedApplications = ref([])
  const allApplications = ref([])
  const currentApplication = ref(null)
  const loading = ref(false)
  const myTotal = ref(0)
  const receivedTotal = ref(0)
  const allTotal = ref(0)

  const pendingApplications = computed(() => 
    myApplications.value.filter(app => app.status === 0)
  )

  const interviewInvitations = computed(() => 
    myApplications.value.filter(app => app.status === 3)
  )

  const pendingCount = computed(() => pendingApplications.value.length)
  const interviewCount = computed(() => interviewInvitations.value.length)

  const applyJob = async (data) => {
    try {
      loading.value = true
      const response = await applyJobApi(data)
      if (response.success) {
        ElMessage.success('投递成功')
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '投递失败')
        return { success: false, message: response.message }
      }
    } catch (error) {
      console.error('投递错误:', error)
      const message = error.response?.data?.message || '投递失败'
      ElMessage.error(message)
      return { success: false, message }
    } finally {
      loading.value = false
    }
  }

  const withdrawApplication = async (id) => {
    try {
      loading.value = true
      const response = await withdrawApplicationApi(id)
      if (response.success) {
        myApplications.value = myApplications.value.filter(app => app.id !== id)
        ElMessage.success('撤回投递成功')
        return { success: true }
      } else {
        ElMessage.error(response.message || '撤回投递失败')
        return { success: false }
      }
    } catch (error) {
      console.error('撤回投递错误:', error)
      ElMessage.error('撤回投递失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const fetchMyApplications = async (params) => {
    try {
      loading.value = true
      const response = await getMyApplicationsApi(params)
      if (response.success) {
        myApplications.value = response.data.records || []
        myTotal.value = response.data.total || 0
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '获取投递记录失败')
        return { success: false }
      }
    } catch (error) {
      console.error('获取投递记录错误:', error)
      ElMessage.error('获取投递记录失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const fetchReceivedApplications = async (params) => {
    try {
      loading.value = true
      const response = await getReceivedApplicationsApi(params)
      if (response.success) {
        receivedApplications.value = response.data.records || []
        receivedTotal.value = response.data.total || 0
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '获取收到的投递失败')
        return { success: false }
      }
    } catch (error) {
      console.error('获取收到的投递错误:', error)
      ElMessage.error('获取收到的投递失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const fetchAllApplications = async (params) => {
    try {
      loading.value = true
      const response = await getAllApplicationsApi(params)
      if (response.success) {
        allApplications.value = response.data.records || []
        allTotal.value = response.data.total || 0
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '获取所有投递记录失败')
        return { success: false }
      }
    } catch (error) {
      console.error('获取所有投递记录错误:', error)
      ElMessage.error('获取所有投递记录失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const fetchApplicationById = async (id) => {
    try {
      loading.value = true
      const response = await getApplicationByIdApi(id)
      if (response.success) {
        currentApplication.value = response.data
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '获取投递详情失败')
        return { success: false }
      }
    } catch (error) {
      console.error('获取投递详情错误:', error)
      ElMessage.error('获取投递详情失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const updateApplicationStatus = async (data) => {
    try {
      loading.value = true
      const response = await updateApplicationStatusApi(data)
      if (response.success) {
        if (currentApplication.value && currentApplication.value.id === data.id) {
          currentApplication.value.status = data.status
        }
        const receivedIndex = receivedApplications.value.findIndex(app => app.id === data.id)
        if (receivedIndex !== -1) {
          receivedApplications.value[receivedIndex].status = data.status
        }
        ElMessage.success('更新投递状态成功')
        return { success: true }
      } else {
        ElMessage.error(response.message || '更新投递状态失败')
        return { success: false }
      }
    } catch (error) {
      console.error('更新投递状态错误:', error)
      ElMessage.error('更新投递状态失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const clearCurrentApplication = () => {
    currentApplication.value = null
  }

  const reset = () => {
    myApplications.value = []
    receivedApplications.value = []
    allApplications.value = []
    currentApplication.value = null
    myTotal.value = 0
    receivedTotal.value = 0
    allTotal.value = 0
    loading.value = false
  }

  return {
    myApplications,
    receivedApplications,
    allApplications,
    currentApplication,
    loading,
    myTotal,
    receivedTotal,
    allTotal,
    pendingApplications,
    interviewInvitations,
    pendingCount,
    interviewCount,
    applyJob,
    withdrawApplication,
    fetchMyApplications,
    fetchReceivedApplications,
    fetchAllApplications,
    fetchApplicationById,
    updateApplicationStatus,
    clearCurrentApplication,
    reset
  }
})

