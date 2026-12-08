import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getResumeListApi,
  getResumeByIdApi,
  createResumeApi,
  updateResumeApi,
  deleteResumeApi,
  setDefaultResumeApi,
  getDefaultResumeApi
} from '@/api/resume'

export const useResumeStore = defineStore('resume', () => {
  const resumeList = ref([])
  const currentResume = ref(null)
  const defaultResume = ref(null)
  const loading = ref(false)

  const hasResume = computed(() => resumeList.value.length > 0)
  const hasDefaultResume = computed(() => !!defaultResume.value)
  const draftResumes = computed(() => resumeList.value.filter(r => r.status === 0))
  const completedResumes = computed(() => resumeList.value.filter(r => r.status === 1))

  const fetchResumeList = async () => {
    try {
      loading.value = true
      const response = await getResumeListApi()
      if (response.success) {
        resumeList.value = response.data || []
        const defaultOne = resumeList.value.find(r => r.isDefault === 1)
        if (defaultOne) {
          defaultResume.value = defaultOne
        }
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '获取简历列表失败')
        return { success: false }
      }
    } catch (error) {
      console.error('获取简历列表错误:', error)
      ElMessage.error('获取简历列表失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const fetchResumeById = async (id) => {
    try {
      loading.value = true
      const response = await getResumeByIdApi(id)
      if (response.success) {
        currentResume.value = response.data
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '获取简历详情失败')
        return { success: false }
      }
    } catch (error) {
      console.error('获取简历详情错误:', error)
      ElMessage.error('获取简历详情失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const createResume = async (data) => {
    try {
      loading.value = true
      const response = await createResumeApi(data)
      if (response.success) {
        await fetchResumeList()
        ElMessage.success('创建简历成功')
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '创建简历失败')
        return { success: false }
      }
    } catch (error) {
      console.error('创建简历错误:', error)
      ElMessage.error('创建简历失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const updateResume = async (data) => {
    try {
      loading.value = true
      const response = await updateResumeApi(data)
      if (response.success) {
        if (currentResume.value && currentResume.value.id === data.id) {
          currentResume.value = { ...currentResume.value, ...response.data }
        }
        await fetchResumeList()
        ElMessage.success('更新简历成功')
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '更新简历失败')
        return { success: false }
      }
    } catch (error) {
      console.error('更新简历错误:', error)
      ElMessage.error('更新简历失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const deleteResume = async (id) => {
    try {
      loading.value = true
      const response = await deleteResumeApi(id)
      if (response.success) {
        await fetchResumeList()
        if (defaultResume.value && defaultResume.value.id === id) {
          defaultResume.value = null
        }
        ElMessage.success('删除简历成功')
        return { success: true }
      } else {
        ElMessage.error(response.message || '删除简历失败')
        return { success: false }
      }
    } catch (error) {
      console.error('删除简历错误:', error)
      ElMessage.error('删除简历失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const setDefaultResume = async (id) => {
    try {
      loading.value = true
      const response = await setDefaultResumeApi(id)
      if (response.success) {
        await fetchResumeList()
        const newDefault = resumeList.value.find(r => r.id === id)
        if (newDefault) {
          defaultResume.value = newDefault
        }
        ElMessage.success('设置默认简历成功')
        return { success: true }
      } else {
        ElMessage.error(response.message || '设置默认简历失败')
        return { success: false }
      }
    } catch (error) {
      console.error('设置默认简历错误:', error)
      ElMessage.error('设置默认简历失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const fetchDefaultResume = async () => {
    try {
      const response = await getDefaultResumeApi()
      if (response.success && response.data) {
        defaultResume.value = response.data
        return { success: true, data: response.data }
      }
      return { success: false }
    } catch (error) {
      console.error('获取默认简历错误:', error)
      return { success: false }
    }
  }

  const setCurrentResume = (resume) => {
    currentResume.value = resume
  }

  const clearCurrentResume = () => {
    currentResume.value = null
  }

  const reset = () => {
    resumeList.value = []
    currentResume.value = null
    defaultResume.value = null
    loading.value = false
  }

  return {
    resumeList,
    currentResume,
    defaultResume,
    loading,
    hasResume,
    hasDefaultResume,
    draftResumes,
    completedResumes,
    fetchResumeList,
    fetchResumeById,
    createResume,
    updateResume,
    deleteResume,
    setDefaultResume,
    fetchDefaultResume,
    setCurrentResume,
    clearCurrentResume,
    reset
  }
})

