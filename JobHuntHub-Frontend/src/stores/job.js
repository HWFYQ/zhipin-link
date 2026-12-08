import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getJobPageApi,
  getJobByIdApi,
  createJobApi,
  updateJobApi,
  deleteJobApi,
  updateJobStatusApi,
  getHotJobsApi
} from '@/api/job'
import {
  addFavoriteApi,
  removeFavoriteApi,
  getFavoriteListApi,
  checkFavoriteApi
} from '@/api/favorite'

export const useJobStore = defineStore('job', () => {
  const jobList = ref([])
  const currentJob = ref(null)
  const hotJobs = ref([])
  const favoriteJobs = ref([])
  const favoriteJobIds = ref(new Set())
  const loading = ref(false)
  const total = ref(0)
  const favoriteTotal = ref(0)

  const isJobFavorited = computed(() => (jobId) => {
    return favoriteJobIds.value.has(jobId)
  })

  const fetchJobPage = async (params) => {
    try {
      loading.value = true
      const response = await getJobPageApi(params)
      if (response.success) {
        jobList.value = response.data.records || []
        total.value = response.data.total || 0
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '获取职位列表失败')
        return { success: false }
      }
    } catch (error) {
      console.error('获取职位列表错误:', error)
      ElMessage.error('获取职位列表失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const fetchJobById = async (id) => {
    try {
      loading.value = true
      const response = await getJobByIdApi(id)
      if (response.success) {
        currentJob.value = response.data
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '获取职位详情失败')
        return { success: false }
      }
    } catch (error) {
      console.error('获取职位详情错误:', error)
      ElMessage.error('获取职位详情失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const createJob = async (data) => {
    try {
      loading.value = true
      const response = await createJobApi(data)
      if (response.success) {
        ElMessage.success('发布职位成功')
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '发布职位失败')
        return { success: false }
      }
    } catch (error) {
      console.error('发布职位错误:', error)
      ElMessage.error('发布职位失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const updateJob = async (data) => {
    try {
      loading.value = true
      const response = await updateJobApi(data)
      if (response.success) {
        if (currentJob.value && currentJob.value.id === data.id) {
          currentJob.value = { ...currentJob.value, ...response.data }
        }
        ElMessage.success('更新职位成功')
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '更新职位失败')
        return { success: false }
      }
    } catch (error) {
      console.error('更新职位错误:', error)
      ElMessage.error('更新职位失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const deleteJob = async (id) => {
    try {
      loading.value = true
      const response = await deleteJobApi(id)
      if (response.success) {
        ElMessage.success('删除职位成功')
        return { success: true }
      } else {
        ElMessage.error(response.message || '删除职位失败')
        return { success: false }
      }
    } catch (error) {
      console.error('删除职位错误:', error)
      ElMessage.error('删除职位失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const updateJobStatus = async (data) => {
    try {
      loading.value = true
      const response = await updateJobStatusApi(data)
      if (response.success) {
        if (currentJob.value && currentJob.value.id === data.id) {
          currentJob.value.status = data.status
        }
        ElMessage.success('更新职位状态成功')
        return { success: true }
      } else {
        ElMessage.error(response.message || '更新职位状态失败')
        return { success: false }
      }
    } catch (error) {
      console.error('更新职位状态错误:', error)
      ElMessage.error('更新职位状态失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const fetchHotJobs = async (params) => {
    try {
      const response = await getHotJobsApi(params)
      if (response.success) {
        hotJobs.value = response.data || []
        return { success: true, data: response.data }
      } else {
        return { success: false }
      }
    } catch (error) {
      console.error('获取热门职位错误:', error)
      return { success: false }
    }
  }

  const addFavorite = async (jobId) => {
    try {
      const response = await addFavoriteApi(jobId)
      if (response.success) {
        favoriteJobIds.value.add(jobId)
        ElMessage.success('收藏成功')
        return { success: true }
      } else {
        ElMessage.error(response.message || '收藏失败')
        return { success: false }
      }
    } catch (error) {
      console.error('收藏职位错误:', error)
      ElMessage.error('收藏失败')
      return { success: false }
    }
  }

  const removeFavorite = async (jobId) => {
    try {
      const response = await removeFavoriteApi(jobId)
      if (response.success) {
        favoriteJobIds.value.delete(jobId)
        favoriteJobs.value = favoriteJobs.value.filter(job => job.jobId !== jobId)
        ElMessage.success('取消收藏成功')
        return { success: true }
      } else {
        ElMessage.error(response.message || '取消收藏失败')
        return { success: false }
      }
    } catch (error) {
      console.error('取消收藏错误:', error)
      ElMessage.error('取消收藏失败')
      return { success: false }
    }
  }

  const fetchFavoriteList = async (params) => {
    try {
      loading.value = true
      const response = await getFavoriteListApi(params)
      if (response.success) {
        favoriteJobs.value = response.data.records || []
        favoriteTotal.value = response.data.total || 0
        favoriteJobIds.value = new Set(favoriteJobs.value.map(item => item.jobId))
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '获取收藏列表失败')
        return { success: false }
      }
    } catch (error) {
      console.error('获取收藏列表错误:', error)
      ElMessage.error('获取收藏列表失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const checkFavorite = async (jobId) => {
    try {
      const response = await checkFavoriteApi(jobId)
      if (response.success && response.data) {
        favoriteJobIds.value.add(jobId)
      } else {
        favoriteJobIds.value.delete(jobId)
      }
      return response.data
    } catch (error) {
      console.error('检查收藏状态错误:', error)
      return false
    }
  }

  const clearCurrentJob = () => {
    currentJob.value = null
  }

  const reset = () => {
    jobList.value = []
    currentJob.value = null
    hotJobs.value = []
    favoriteJobs.value = []
    favoriteJobIds.value = new Set()
    total.value = 0
    favoriteTotal.value = 0
    loading.value = false
  }

  return {
    jobList,
    currentJob,
    hotJobs,
    favoriteJobs,
    favoriteJobIds,
    loading,
    total,
    favoriteTotal,
    isJobFavorited,
    fetchJobPage,
    fetchJobById,
    createJob,
    updateJob,
    deleteJob,
    updateJobStatus,
    fetchHotJobs,
    addFavorite,
    removeFavorite,
    fetchFavoriteList,
    checkFavorite,
    clearCurrentJob,
    reset
  }
})

