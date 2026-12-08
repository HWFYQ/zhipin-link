import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  createInterviewApi,
  updateInterviewApi,
  confirmInterviewApi,
  cancelInterviewApi,
  getJobseekerInterviewsApi,
  getRecruiterInterviewsApi,
  getAllInterviewsApi,
  getInterviewByIdApi,
  updateInterviewStatusApi
} from '@/api/interview'

export const useInterviewStore = defineStore('interview', () => {
  const jobseekerInterviews = ref([])
  const recruiterInterviews = ref([])
  const allInterviews = ref([])
  const currentInterview = ref(null)
  const loading = ref(false)
  const jobseekerTotal = ref(0)
  const recruiterTotal = ref(0)
  const allTotal = ref(0)

  const pendingInterviews = computed(() => 
    jobseekerInterviews.value.filter(interview => interview.status === 0)
  )

  const confirmedInterviews = computed(() => 
    jobseekerInterviews.value.filter(interview => interview.status === 1)
  )

  const upcomingInterviews = computed(() => {
    const now = new Date()
    return confirmedInterviews.value.filter(interview => {
      const interviewTime = new Date(interview.interviewTime)
      return interviewTime > now
    })
  })

  const pendingCount = computed(() => pendingInterviews.value.length)
  const upcomingCount = computed(() => upcomingInterviews.value.length)

  const createInterview = async (data) => {
    try {
      loading.value = true
      const response = await createInterviewApi(data)
      if (response.success) {
        ElMessage.success('创建面试邀请成功')
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '创建面试邀请失败')
        return { success: false }
      }
    } catch (error) {
      console.error('创建面试邀请错误:', error)
      ElMessage.error('创建面试邀请失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const updateInterview = async (data) => {
    try {
      loading.value = true
      const response = await updateInterviewApi(data)
      if (response.success) {
        if (currentInterview.value && currentInterview.value.id === data.id) {
          currentInterview.value = { ...currentInterview.value, ...response.data }
        }
        ElMessage.success('更新面试信息成功')
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '更新面试信息失败')
        return { success: false }
      }
    } catch (error) {
      console.error('更新面试信息错误:', error)
      ElMessage.error('更新面试信息失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const confirmInterview = async (id) => {
    try {
      loading.value = true
      const response = await confirmInterviewApi(id)
      if (response.success) {
        const index = jobseekerInterviews.value.findIndex(interview => interview.id === id)
        if (index !== -1) {
          jobseekerInterviews.value[index].status = 1
        }
        if (currentInterview.value && currentInterview.value.id === id) {
          currentInterview.value.status = 1
        }
        ElMessage.success('确认面试成功')
        return { success: true }
      } else {
        ElMessage.error(response.message || '确认面试失败')
        return { success: false }
      }
    } catch (error) {
      console.error('确认面试错误:', error)
      ElMessage.error('确认面试失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const cancelInterview = async (data) => {
    try {
      loading.value = true
      const response = await cancelInterviewApi(data)
      if (response.success) {
        const index = jobseekerInterviews.value.findIndex(interview => interview.id === data.id)
        if (index !== -1) {
          jobseekerInterviews.value[index].status = 3
        }
        if (currentInterview.value && currentInterview.value.id === data.id) {
          currentInterview.value.status = 3
        }
        ElMessage.success('取消面试成功')
        return { success: true }
      } else {
        ElMessage.error(response.message || '取消面试失败')
        return { success: false }
      }
    } catch (error) {
      console.error('取消面试错误:', error)
      ElMessage.error('取消面试失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const fetchJobseekerInterviews = async (params) => {
    try {
      loading.value = true
      const response = await getJobseekerInterviewsApi(params)
      if (response.success) {
        jobseekerInterviews.value = response.data.records || []
        jobseekerTotal.value = response.data.total || 0
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '获取面试列表失败')
        return { success: false }
      }
    } catch (error) {
      console.error('获取面试列表错误:', error)
      ElMessage.error('获取面试列表失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const fetchRecruiterInterviews = async (params) => {
    try {
      loading.value = true
      const response = await getRecruiterInterviewsApi(params)
      if (response.success) {
        recruiterInterviews.value = response.data.records || []
        recruiterTotal.value = response.data.total || 0
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '获取面试列表失败')
        return { success: false }
      }
    } catch (error) {
      console.error('获取面试列表错误:', error)
      ElMessage.error('获取面试列表失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const fetchAllInterviews = async (params) => {
    try {
      loading.value = true
      const response = await getAllInterviewsApi(params)
      if (response.success) {
        allInterviews.value = response.data.records || []
        allTotal.value = response.data.total || 0
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '获取所有面试记录失败')
        return { success: false }
      }
    } catch (error) {
      console.error('获取所有面试记录错误:', error)
      ElMessage.error('获取所有面试记录失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const fetchInterviewById = async (id) => {
    try {
      loading.value = true
      const response = await getInterviewByIdApi(id)
      if (response.success) {
        currentInterview.value = response.data
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '获取面试详情失败')
        return { success: false }
      }
    } catch (error) {
      console.error('获取面试详情错误:', error)
      ElMessage.error('获取面试详情失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const updateInterviewStatus = async (data) => {
    try {
      loading.value = true
      const response = await updateInterviewStatusApi(data)
      if (response.success) {
        if (currentInterview.value && currentInterview.value.id === data.id) {
          currentInterview.value.status = data.status
        }
        ElMessage.success('更新面试状态成功')
        return { success: true }
      } else {
        ElMessage.error(response.message || '更新面试状态失败')
        return { success: false }
      }
    } catch (error) {
      console.error('更新面试状态错误:', error)
      ElMessage.error('更新面试状态失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const clearCurrentInterview = () => {
    currentInterview.value = null
  }

  const reset = () => {
    jobseekerInterviews.value = []
    recruiterInterviews.value = []
    allInterviews.value = []
    currentInterview.value = null
    jobseekerTotal.value = 0
    recruiterTotal.value = 0
    allTotal.value = 0
    loading.value = false
  }

  return {
    jobseekerInterviews,
    recruiterInterviews,
    allInterviews,
    currentInterview,
    loading,
    jobseekerTotal,
    recruiterTotal,
    allTotal,
    pendingInterviews,
    confirmedInterviews,
    upcomingInterviews,
    pendingCount,
    upcomingCount,
    createInterview,
    updateInterview,
    confirmInterview,
    cancelInterview,
    fetchJobseekerInterviews,
    fetchRecruiterInterviews,
    fetchAllInterviews,
    fetchInterviewById,
    updateInterviewStatus,
    clearCurrentInterview,
    reset
  }
})

