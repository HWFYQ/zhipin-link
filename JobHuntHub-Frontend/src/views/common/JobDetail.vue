<template>
  <div class="job-detail-wrapper">
    <div v-loading="loading" class="job-detail">
      <el-row :gutter="24" v-if="!loading && jobDetail">
      <el-col :xs="24" :sm="24" :md="16" :lg="16">
        <el-card class="job-header-card">
          <div class="job-title-row">
            <h1 class="job-title">{{ jobDetail.title }}</h1>
            <div class="job-salary">{{ jobDetail.salaryMin }}-{{ jobDetail.salaryMax }}K/月</div>
          </div>
          
          <div class="job-meta">
            <span class="meta-item"><el-icon><Location /></el-icon>{{ jobDetail.location }}</span>
            <span class="meta-item"><el-icon><Briefcase /></el-icon>{{ jobDetail.experience }}</span>
            <span class="meta-item"><el-icon><Reading /></el-icon>{{ jobDetail.education }}</span>
            <span class="meta-item"><el-icon><Tickets /></el-icon>{{ jobDetail.type }}</span>
          </div>

          <div class="job-stats-row">
            <span class="stat-item"><el-icon><View /></el-icon>{{ jobStats.views }}</span>
            <span class="stat-item"><el-icon><Position /></el-icon>{{ jobStats.applications }}人投递</span>
            <span class="stat-item"><el-icon><Clock /></el-icon>{{ formatPublishTime(jobDetail.createTime) }}</span>
          </div>

          <div class="action-buttons">
            <el-button 
              v-if="!hasApplied"
              type="primary" 
              size="large"
              :icon="Position"
              @click="handleApply"
              class="apply-btn"
            >
              立即投递
            </el-button>
            
            <el-button 
              v-if="hasApplied"
              type="primary" 
              size="large"
              :icon="View"
              @click="handleViewApplication"
              class="apply-btn"
            >
              查看投递详情
            </el-button>
            
            <el-button 
              size="large"
              :icon="isFavorite ? StarFilled : Star"
              @click="handleToggleFavorite"
              class="action-btn"
            >
              {{ isFavorite ? '已收藏' : '收藏' }}
            </el-button>
            
            <el-button 
              size="large"
              :icon="Share"
              @click="handleShare"
              class="action-btn"
            >
              分享
            </el-button>
            
            <el-button 
              size="large"
              :icon="DataAnalysis"
              @click="openMatchAnalysis"
              class="action-btn ai-btn"
              type="warning"
            >
              AI匹配分析
            </el-button>
          </div>
        </el-card>

        <JobMatchAnalysis 
          ref="matchAnalysisRef"
          :resume-id="defaultResumeId"
          :job-id="jobId" />

        <el-card class="section-card">
          <template #header>
            <h3 class="section-title"><el-icon><Star /></el-icon>职位亮点</h3>
          </template>
          <div class="highlights-grid">
            <div class="highlight-tag" v-for="(highlight, index) in jobHighlights" :key="index">
              <el-icon><CircleCheckFilled /></el-icon>
              <span>{{ highlight }}</span>
            </div>
          </div>
        </el-card>

        <el-card class="section-card">
          <template #header>
            <h3 class="section-title">职位描述</h3>
          </template>
          <div class="rich-text-content" v-html="jobDetail.description"></div>
        </el-card>

        <el-card class="section-card">
          <template #header>
            <h3 class="section-title">职位要求</h3>
          </template>
          <div class="rich-text-content" v-html="jobDetail.requirements"></div>
        </el-card>

        <el-card class="section-card">
          <template #header>
            <h3 class="section-title"><el-icon><Present /></el-icon>福利待遇</h3>
          </template>
          <div class="benefits-grid">
            <span v-for="(benefit, index) in jobBenefits" :key="index" class="benefit-item">
              {{ benefit }}
            </span>
          </div>
        </el-card>

        <el-card class="section-card">
          <template #header>
            <div class="section-header">
              <h3 class="section-title"><el-icon><Grid /></el-icon>相似职位</h3>
              <el-button text type="primary" @click="router.push('/jobseeker/job-search')">
                更多 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          
          <div class="similar-jobs-list">
            <div 
              v-for="job in similarJobs" 
              :key="job.id" 
              class="similar-job-item"
              @click="handleSimilarJobClick(job.id)"
            >
              <div class="job-left">
                <img :src="job.companyLogo || 'https://via.placeholder.com/48'" class="job-logo" alt="company">
                <div class="job-info">
                  <h4 class="job-name">{{ job.title }}</h4>
                  <p class="company-name">{{ job.companyName }}</p>
                </div>
              </div>
              <div class="job-right">
                <div class="job-salary-text">{{ job.salaryMin }}-{{ job.salaryMax }}K</div>
                <div class="job-tags-mini">
                  <span>{{ job.location }}</span>
                  <span>{{ job.experience }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="24" :md="8" :lg="8">
        <el-card class="company-card" @click="handleCompanyClick">
          <div class="company-logo-wrapper">
            <img :src="companyInfo.logo || 'https://via.placeholder.com/120'" class="company-logo" alt="company">
          </div>
          
          <h3 class="company-name">{{ companyInfo.name }}</h3>
          
          <div v-if="companyInfo.certificationStatus === 'certified'" class="company-certified">
            <el-icon color="#52c41a"><CircleCheckFilled /></el-icon>
            <span>已认证企业</span>
          </div>
          
          <el-divider />
          
          <div class="company-info-list">
            <div class="company-info-item">
              <el-icon><OfficeBuilding /></el-icon>
              <span class="label">行业：</span>
              <span class="value">{{ companyInfo.industry || '-' }}</span>
            </div>
            
            <div class="company-info-item">
              <el-icon><User /></el-icon>
              <span class="label">规模：</span>
              <span class="value">{{ companyInfo.scale || '-' }}</span>
            </div>
            
            <div class="company-info-item">
              <el-icon><Location /></el-icon>
              <span class="label">地址：</span>
              <span class="value">{{ companyInfo.address || '-' }}</span>
            </div>
          </div>
          
          <el-button type="primary" plain class="view-company-btn" @click.stop="handleCompanyClick">
            查看企业详情
          </el-button>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog
      v-model="showResumeDialog"
      title="选择简历投递"
      width="900px"
      :close-on-click-modal="false"
    >
      <div v-loading="loadingResumes">
        <el-row :gutter="16" v-if="resumeList.length > 0">
          <el-col :span="10">
            <div class="resume-select-panel">
              <h4 class="panel-title">我的简历</h4>
              <el-radio-group v-model="selectedResumeId" class="resume-list">
                <div 
                  v-for="resume in resumeList" 
                  :key="resume.id" 
                  class="resume-item-card"
                  :class="{ 'selected': selectedResumeId === resume.id }"
                  @click="handleSelectResume(resume.id)"
                >
                  <el-radio :value="resume.id">
                    <div class="resume-card-content">
                      <div class="resume-header">
                        <span class="resume-name">{{ resume.name }}</span>
                        <el-tag v-if="resume.isDefault" type="primary" size="small">默认</el-tag>
                      </div>
                      <div class="resume-meta">
                        <span v-if="resume.updateTime" class="meta-item">
                          <el-icon><Clock /></el-icon>
                          {{ formatDate(resume.updateTime) }}
                        </span>
                      </div>
                    </div>
                  </el-radio>
                </div>
              </el-radio-group>
            </div>
          </el-col>
          
          <el-col :span="14">
            <div class="resume-preview-panel">
              <div class="preview-header">
                <h4 class="panel-title">简历预览</h4>
                <el-button 
                  text 
                  type="primary" 
                  @click="handleViewFullResume"
                  v-if="selectedResumeId"
                >
                  查看完整简历
                </el-button>
              </div>
              
              <div v-if="selectedResumeId" class="resume-preview-content">
                <div v-if="selectedResumeDetail" class="preview-card">
                  <div class="preview-section">
                    <h5>基本信息</h5>
                    <div class="info-row">
                      <span class="label">姓名：</span>
                      <span class="value">{{ selectedResumeDetail.realName || '-' }}</span>
                    </div>
                    <div class="info-row">
                      <span class="label">性别：</span>
                      <span class="value">{{ selectedResumeDetail.gender || '-' }}</span>
                    </div>
                    <div class="info-row">
                      <span class="label">年龄：</span>
                      <span class="value">{{ selectedResumeDetail.age || '-' }}</span>
                    </div>
                    <div class="info-row">
                      <span class="label">手机：</span>
                      <span class="value">{{ selectedResumeDetail.phone || '-' }}</span>
                    </div>
                    <div class="info-row">
                      <span class="label">邮箱：</span>
                      <span class="value">{{ selectedResumeDetail.email || '-' }}</span>
                    </div>
                  </div>
                  
                  <div class="preview-section" v-if="selectedResumeDetail.education">
                    <h5>教育背景</h5>
                    <div class="text-content">{{ selectedResumeDetail.education }}</div>
                  </div>
                  
                  <div class="preview-section" v-if="selectedResumeDetail.workExperience">
                    <h5>工作经历</h5>
                    <div class="text-content">{{ selectedResumeDetail.workExperience }}</div>
                  </div>
                  
                  <div class="preview-section" v-if="selectedResumeDetail.projectExperience">
                    <h5>项目经验</h5>
                    <div class="text-content">{{ selectedResumeDetail.projectExperience }}</div>
                  </div>
                  
                  <div class="preview-section" v-if="selectedResumeDetail.skills">
                    <h5>专业技能</h5>
                    <div class="text-content">{{ selectedResumeDetail.skills }}</div>
                  </div>
                </div>
                
                <div v-else class="preview-loading">
                  <el-icon class="is-loading"><Loading /></el-icon>
                  <span>加载简历详情中...</span>
                </div>
              </div>
              
              <el-empty 
                v-else 
                description="请选择一份简历"
                :image-size="80"
              />
            </div>
          </el-col>
        </el-row>
        
        <el-empty 
          v-if="!loadingResumes && resumeList.length === 0" 
          description="暂无简历，请先创建简历"
          :image-size="120"
        >
          <el-button type="primary" @click="router.push('/jobseeker/my-resumes')">
            去创建简历
          </el-button>
        </el-empty>
      </div>
      
      <template #footer>
        <el-button @click="showResumeDialog = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="handleConfirmApply"
          :disabled="!selectedResumeId || resumeList.length === 0"
        >
          确认投递
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showShareDialog"
      title="分享职位"
      width="500px"
    >
      <div class="share-content">
        <el-alert
          title="分享链接"
          type="info"
          :closable="false"
          style="margin-bottom: 20px"
        >
          <template #default>
            <p style="margin: 0; word-break: break-all;">{{ shareLink }}</p>
          </template>
        </el-alert>
        
        <div class="share-actions">
          <el-button type="primary" :icon="CopyDocument" @click="handleCopyLink">
            复制链接
          </el-button>
        </div>
      </div>
    </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Position, 
  Star, 
  StarFilled, 
  Share,
  CircleCheckFilled,
  OfficeBuilding,
  User,
  Location,
  CopyDocument,
  View,
  Clock,
  Briefcase,
  Reading,
  Tickets,
  Present,
  Grid,
  ArrowRight,
  Loading,
  DataAnalysis
} from '@element-plus/icons-vue'
import { getJobByIdApi, getJobPageApi } from '@/api/job'
import { getCompanyByIdApi } from '@/api/company'
import { addFavoriteApi, removeFavoriteApi, checkFavoriteApi } from '@/api/favorite'
import { applyJobApi, getMyApplicationsApi } from '@/api/application'
import { getResumeListApi, getResumeByIdApi } from '@/api/resume'
import { useUserStore } from '@/stores/user'
import JobMatchAnalysis from '@/components/ai/JobMatchAnalysis.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const jobId = ref(route.params.id)
const matchAnalysisRef = ref(null)
const defaultResumeId = ref(null)
const loading = ref(false)
const jobDetail = ref(null)
const companyInfo = ref({})
const isFavorite = ref(false)
const hasApplied = ref(false)
const applicationDetail = ref(null)
const similarJobs = ref([])

const showResumeDialog = ref(false)
const loadingResumes = ref(false)
const resumeList = ref([])
const selectedResumeId = ref(null)
const selectedResumeDetail = ref(null)

const showShareDialog = ref(false)
const shareLink = ref('')

const jobStats = ref({
  views: 1234,
  applications: 89,
  favorites: 156
})

const jobHighlights = ref([
  '五险一金，带薪年假',
  '弹性工作，远程办公',
  '技术氛围好，大牛带队',
  '晋升空间大，发展前景好'
])

const jobBenefits = ref([
  '五险一金',
  '带薪年假',
  '年终奖',
  '股票期权',
  '弹性工作',
  '免费三餐',
  '健身房',
  '团建活动',
  '节日福利',
  '员工体检',
  '技术培训',
  '交通补助'
])

const fetchJobDetail = async () => {
  loading.value = true
  try {
    const res = await getJobByIdApi(jobId.value)
    if (res.code === '200' || res.code === 200 || res.success) {
      jobDetail.value = res.data
      
      await Promise.all([
        fetchCompanyInfo(res.data.companyId),
        checkFavoriteStatus(),
        checkApplicationStatus(),
        fetchSimilarJobs()
      ])
    } else {
      ElMessage.error(res.message || '获取职位详情失败')
    }
  } catch (error) {
    console.error('获取职位详情失败:', error)
    ElMessage.error('获取职位详情失败')
  } finally {
    loading.value = false
  }
}

const fetchCompanyInfo = async (companyId) => {
  try {
    const res = await getCompanyByIdApi(companyId)
    if (res.code === '200' || res.code === 200 || res.success) {
      companyInfo.value = res.data
    }
  } catch (error) {
    console.error('获取企业信息失败:', error)
  }
}

const checkFavoriteStatus = async () => {
  if (!userStore.isLoggedIn) return
  
  try {
    const res = await checkFavoriteApi(jobId.value)
    if (res.code === '200' || res.code === 200 || res.success) {
      isFavorite.value = res.data
    }
  } catch (error) {
    console.error('检查收藏状态失败:', error)
  }
}

const checkApplicationStatus = async () => {
  if (!userStore.isLoggedIn) return
  
  try {
    const res = await getMyApplicationsApi({ jobId: jobId.value, page: 1, pageSize: 1 })
    if ((res.code === '200' || res.code === 200 || res.success) && res.data.records && res.data.records.length > 0) {
      hasApplied.value = true
      applicationDetail.value = res.data.records[0]
    }
  } catch (error) {
    console.error('检查投递状态失败:', error)
  }
}

const fetchSimilarJobs = async () => {
  try {
    const res = await getJobPageApi({
      type: jobDetail.value.type,
      page: 1,
      pageSize: 6
    })
    if (res.code === '200' || res.code === 200 || res.success) {
      similarJobs.value = (res.data.records || []).filter(job => job.id !== jobId.value).slice(0, 5)
    }
  } catch (error) {
    console.error('获取相似职位失败:', error)
  }
}

const handleApply = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  if (hasApplied.value) {
    ElMessage.info('您已投递过该职位')
    return
  }
  
  loadingResumes.value = true
  showResumeDialog.value = true
  selectedResumeDetail.value = null
  
  try {
    const res = await getResumeListApi()
    if (res.code === '200' || res.code === 200 || res.success) {
      resumeList.value = res.data || []
      const defaultResume = resumeList.value.find(r => r.isDefault)
      if (defaultResume) {
        selectedResumeId.value = defaultResume.id
        await loadResumeDetail(defaultResume.id)
      } else if (resumeList.value.length > 0) {
        selectedResumeId.value = resumeList.value[0].id
        await loadResumeDetail(resumeList.value[0].id)
      }
    }
  } catch (error) {
    console.error('获取简历列表失败:', error)
    ElMessage.error('获取简历列表失败')
  } finally {
    loadingResumes.value = false
  }
}

const handleSelectResume = async (resumeId) => {
  selectedResumeId.value = resumeId
  await loadResumeDetail(resumeId)
}

const loadResumeDetail = async (resumeId) => {
  if (!resumeId) return
  
  try {
    selectedResumeDetail.value = null
    const res = await getResumeByIdApi(resumeId)
    if (res.code === '200' || res.code === 200 || res.success) {
      selectedResumeDetail.value = res.data
    }
  } catch (error) {
    console.error('获取简历详情失败:', error)
  }
}

const handleViewFullResume = () => {
  if (selectedResumeId.value) {
    window.open(`/jobseeker/my-resumes?id=${selectedResumeId.value}`, '_blank')
  }
}

const handleViewApplication = () => {
  if (applicationDetail.value) {
    router.push({
      path: '/jobseeker/my-applications',
      query: { 
        jobId: jobId.value,
        applicationId: applicationDetail.value.id
      }
    })
  } else {
    ElMessage.warning('未找到投递记录')
  }
}

const handleConfirmApply = async () => {
  if (!selectedResumeId.value) {
    ElMessage.warning('请选择简历')
    return
  }
  
  try {
    const res = await applyJobApi({
      jobId: jobId.value,
      resumeId: selectedResumeId.value
    })
    
    if (res.code === '200' || res.code === 200 || res.success) {
      ElMessage.success('投递成功')
      showResumeDialog.value = false
      hasApplied.value = true
    } else {
      ElMessage.error(res.message || '投递失败')
    }
  } catch (error) {
    console.error('投递失败:', error)
    ElMessage.error('投递失败')
  }
}

const handleToggleFavorite = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    if (isFavorite.value) {
      const res = await removeFavoriteApi(jobId.value)
      if (res.code === '200' || res.code === 200 || res.success) {
        isFavorite.value = false
        ElMessage.success('取消收藏成功')
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    } else {
      const res = await addFavoriteApi(jobId.value)
      if (res.code === '200' || res.code === 200 || res.success) {
        isFavorite.value = true
        ElMessage.success('收藏成功')
      } else {
        ElMessage.error(res.message || '操作失败')
      }
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
    ElMessage.error('操作失败')
  }
}

const handleShare = () => {
  shareLink.value = window.location.href
  showShareDialog.value = true
}

const openMatchAnalysis = async () => {
  if (!defaultResumeId.value) {
    try {
      const res = await getResumeListApi()
      if (res.code === '200' || res.code === 200 || res.success) {
        const resumes = res.data || []
        const defaultResume = resumes.find(item => item.isDefault)
        const targetResume = defaultResume || resumes[0]
        if (targetResume) {
          defaultResumeId.value = targetResume.id
        } else {
          ElMessage.warning('请先创建简历')
          router.push('/jobseeker/my-resumes')
          return
        }
      } else {
        ElMessage.warning(res.message || '请先创建简历')
        router.push('/jobseeker/my-resumes')
        return
      }
    } catch (error) {
      ElMessage.error('获取简历失败')
      return
    }
  }

  matchAnalysisRef.value?.open()
}

const handleCopyLink = () => {
  navigator.clipboard.writeText(shareLink.value).then(() => {
    ElMessage.success('链接已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败，请手动复制')
  })
}

const handleCompanyClick = () => {
  if (companyInfo.value.id) {
    router.push(`/company/${companyInfo.value.id}`)
  }
}

const handleSimilarJobClick = (id) => {
  router.push(`/job/${id}`)
  jobId.value = id
  fetchJobDetail()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const formatPublishTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (days === 0) return '今天发布'
  if (days === 1) return '昨天发布'
  if (days < 7) return `${days}天前发布`
  if (days < 30) return `${Math.floor(days / 7)}周前发布`
  return `${Math.floor(days / 30)}个月前发布`
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

onMounted(() => {
  fetchJobDetail()
  window.scrollTo({ top: 0, behavior: 'smooth' })
})
</script>

<style scoped>
.job-detail-wrapper {
  padding: 24px;
  min-height: calc(100vh - 60px);
  background: #f5f7fa;
}

.job-detail {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0;
}

.job-header-card {
  margin-bottom: 16px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
}

.job-header-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.job-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.job-title {
  font-size: 24px;
  font-weight: 700;
  color: #333;
  margin: 0;
  flex: 1;
}

.job-salary {
  font-size: 28px;
  font-weight: 700;
  color: var(--accent-color);
  flex-shrink: 0;
}

.job-meta {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
  margin-bottom: 12px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #666;
  padding: 6px 12px;
  background: #f5f7fa;
  border-radius: 6px;
}

.meta-item .el-icon {
  color: var(--primary-color);
  font-size: 14px;
}

.job-stats-row {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
  margin-bottom: 16px;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #999;
}

.stat-item .el-icon {
  color: var(--primary-color);
  font-size: 14px;
}

.highlights-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.highlight-tag {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  background: #f0f9ff;
  border-radius: 8px;
  font-size: 13px;
  color: #333;
  transition: all 0.3s ease;
  border: 1px solid #e6f4ff;
}

.highlight-tag:hover {
  background: #e6f4ff;
  border-color: #91caff;
  transform: translateX(2px);
}

.highlight-tag .el-icon {
  color: #52c41a;
  font-size: 16px;
  flex-shrink: 0;
}

.benefits-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.benefit-item {
  padding: 8px 14px;
  background: #f5f7fa;
  border-radius: 6px;
  font-size: 13px;
  color: #333;
  transition: all 0.3s ease;
  border: 1px solid #e4e7ed;
}

.benefit-item:hover {
  background: #e6f4ff;
  border-color: #91caff;
  color: var(--primary-color);
  transform: translateY(-1px);
}

.action-buttons {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.apply-btn {
  flex: 2;
  min-width: 140px;
  font-weight: 600;
}

.action-btn {
  flex: 1;
  min-width: 100px;
}

.section-card {
  margin-bottom: 16px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
}

.section-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-title .el-icon {
  color: var(--primary-color);
  font-size: 18px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.rich-text-content {
  line-height: 1.8;
  color: #666;
  font-size: 15px;
}

.rich-text-content :deep(p) {
  margin: 12px 0;
}

.rich-text-content :deep(ul),
.rich-text-content :deep(ol) {
  margin: 12px 0;
  padding-left: 24px;
}

.rich-text-content :deep(li) {
  margin: 8px 0;
}

.similar-jobs-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.similar-job-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px;
  background: #fafafa;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.similar-job-item:hover {
  background: #f0f9ff;
  border-color: #91caff;
  transform: translateX(4px);
}

.job-left {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.job-logo {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.job-info {
  flex: 1;
  min-width: 0;
}

.job-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin: 0 0 4px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.company-name {
  font-size: 12px;
  color: #999;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.job-right {
  text-align: right;
  flex-shrink: 0;
}

.job-salary-text {
  font-size: 16px;
  font-weight: 700;
  color: var(--accent-color);
  margin-bottom: 4px;
}

.job-tags-mini {
  display: flex;
  gap: 6px;
  justify-content: flex-end;
}

.job-tags-mini span {
  font-size: 11px;
  color: #999;
  padding: 2px 6px;
  background: #f0f0f0;
  border-radius: 4px;
}

.company-card {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.3s ease;
  position: sticky;
  top: 80px;
}

.company-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.company-logo-wrapper {
  text-align: center;
  margin-bottom: 16px;
}

.company-logo {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  object-fit: cover;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.company-name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  text-align: center;
  margin: 0 0 12px 0;
}

.company-certified {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: #52c41a;
  font-size: 14px;
  margin-bottom: 12px;
}

.company-info-list {
  margin: 16px 0;
}

.company-info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  font-size: 14px;
  color: #666;
}

.company-info-item .el-icon {
  color: var(--primary-color);
  font-size: 16px;
}

.company-info-item .label {
  font-weight: 500;
}

.company-info-item .value {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.view-company-btn {
  width: 100%;
  margin-top: 8px;
}

.resume-select-panel,
.resume-preview-panel {
  height: 500px;
  overflow-y: auto;
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  padding: 16px;
  background: #fafafa;
}

.panel-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin: 0 0 16px 0;
  padding-bottom: 12px;
  border-bottom: 2px solid var(--primary-color);
}

.preview-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.resume-list {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.resume-item-card {
  padding: 14px;
  border: 2px solid #e4e7ed;
  border-radius: 8px;
  background: white;
  cursor: pointer;
  transition: all 0.3s ease;
}

.resume-item-card:hover {
  border-color: var(--primary-color);
  box-shadow: 0 2px 8px rgba(255, 106, 0, 0.1);
  transform: translateX(2px);
}

.resume-item-card.selected {
  border-color: var(--primary-color);
  background: #f0f9ff;
  box-shadow: 0 2px 12px rgba(255, 106, 0, 0.15);
}

.resume-card-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.resume-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}

.resume-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  flex: 1;
}

.resume-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: #999;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.resume-preview-content {
  height: calc(100% - 50px);
  overflow-y: auto;
}

.preview-card {
  background: white;
  border-radius: 8px;
  padding: 16px;
}

.preview-section {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.preview-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.preview-section h5 {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin: 0 0 12px 0;
  padding-left: 8px;
  border-left: 3px solid var(--primary-color);
}

.info-row {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 8px;
  font-size: 13px;
}

.info-row .label {
  color: #666;
  font-weight: 500;
  min-width: 60px;
  flex-shrink: 0;
}

.info-row .value {
  color: #333;
  flex: 1;
  word-break: break-all;
}

.text-content {
  font-size: 13px;
  color: #666;
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
}

.preview-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  gap: 12px;
  color: #999;
  font-size: 14px;
}

.preview-loading .el-icon {
  font-size: 32px;
  color: var(--primary-color);
}

.resume-item {
  padding: 16px;
  border: 2px solid #f0f0f0;
  border-radius: 8px;
  margin-bottom: 12px;
  transition: all 0.3s ease;
}

.resume-item:hover {
  border-color: var(--primary-color);
  background: #f0f9ff;
}

.resume-item:last-child {
  margin-bottom: 0;
}

.resume-item :deep(.el-radio) {
  width: 100%;
}

.resume-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  width: 100%;
}

.resume-name {
  font-size: 15px;
  font-weight: 500;
  color: #333;
}

.share-content {
  text-align: center;
}

.share-actions {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

@media (max-width: 768px) {
  .job-detail-wrapper {
    padding: 16px;
  }
  
  .job-title {
    font-size: 22px;
  }
  
  .job-salary {
    font-size: 24px;
  }
  
  .job-title-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .job-actions {
    flex-direction: column;
  }
  
  .job-actions .el-button {
    width: 100%;
  }
  
  .company-card {
    position: static;
    margin-bottom: 24px;
  }
  
  .similar-job-card {
    width: 180px;
  }
}
</style>
