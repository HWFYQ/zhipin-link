import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getCompanyPageApi,
  getCompanyByIdApi,
  createCompanyApi,
  updateCompanyApi,
  deleteCompanyApi,
  updateCertificationStatusApi
} from '@/api/company'

export const useCompanyStore = defineStore('company', () => {
  const companyList = ref([])
  const currentCompany = ref(null)
  const myCompany = ref(null)
  const loading = ref(false)
  const total = ref(0)

  const hasCompany = computed(() => !!myCompany.value)
  const isCertified = computed(() => myCompany.value?.certificationStatus === 2)
  const certificationPending = computed(() => myCompany.value?.certificationStatus === 1)

  const fetchCompanyPage = async (params) => {
    try {
      loading.value = true
      const response = await getCompanyPageApi(params)
      if (response.success) {
        companyList.value = response.data.records || []
        total.value = response.data.total || 0
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '获取企业列表失败')
        return { success: false }
      }
    } catch (error) {
      console.error('获取企业列表错误:', error)
      ElMessage.error('获取企业列表失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const fetchCompanyById = async (id) => {
    try {
      loading.value = true
      const response = await getCompanyByIdApi(id)
      if (response.success) {
        currentCompany.value = response.data
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '获取企业详情失败')
        return { success: false }
      }
    } catch (error) {
      console.error('获取企业详情错误:', error)
      ElMessage.error('获取企业详情失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const createCompany = async (data) => {
    try {
      loading.value = true
      const response = await createCompanyApi(data)
      if (response.success) {
        myCompany.value = response.data
        ElMessage.success('创建企业成功')
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '创建企业失败')
        return { success: false }
      }
    } catch (error) {
      console.error('创建企业错误:', error)
      ElMessage.error('创建企业失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const updateCompany = async (data) => {
    try {
      loading.value = true
      const response = await updateCompanyApi(data)
      if (response.success) {
        if (myCompany.value && myCompany.value.id === data.id) {
          myCompany.value = { ...myCompany.value, ...response.data }
        }
        if (currentCompany.value && currentCompany.value.id === data.id) {
          currentCompany.value = { ...currentCompany.value, ...response.data }
        }
        ElMessage.success('更新企业信息成功')
        return { success: true, data: response.data }
      } else {
        ElMessage.error(response.message || '更新企业信息失败')
        return { success: false }
      }
    } catch (error) {
      console.error('更新企业信息错误:', error)
      ElMessage.error('更新企业信息失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const deleteCompany = async (id) => {
    try {
      loading.value = true
      const response = await deleteCompanyApi(id)
      if (response.success) {
        if (myCompany.value && myCompany.value.id === id) {
          myCompany.value = null
        }
        ElMessage.success('删除企业成功')
        return { success: true }
      } else {
        ElMessage.error(response.message || '删除企业失败')
        return { success: false }
      }
    } catch (error) {
      console.error('删除企业错误:', error)
      ElMessage.error('删除企业失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const updateCertificationStatus = async (data) => {
    try {
      loading.value = true
      const response = await updateCertificationStatusApi(data)
      if (response.success) {
        ElMessage.success('更新认证状态成功')
        return { success: true }
      } else {
        ElMessage.error(response.message || '更新认证状态失败')
        return { success: false }
      }
    } catch (error) {
      console.error('更新认证状态错误:', error)
      ElMessage.error('更新认证状态失败')
      return { success: false }
    } finally {
      loading.value = false
    }
  }

  const setMyCompany = (company) => {
    myCompany.value = company
  }

  const clearCurrentCompany = () => {
    currentCompany.value = null
  }

  const reset = () => {
    companyList.value = []
    currentCompany.value = null
    myCompany.value = null
    total.value = 0
    loading.value = false
  }

  return {
    companyList,
    currentCompany,
    myCompany,
    loading,
    total,
    hasCompany,
    isCertified,
    certificationPending,
    fetchCompanyPage,
    fetchCompanyById,
    createCompany,
    updateCompany,
    deleteCompany,
    updateCertificationStatus,
    setMyCompany,
    clearCurrentCompany,
    reset
  }
})

