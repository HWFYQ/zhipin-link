<template>
  <div class="job-search">
    <IntelligentSearch @search="handleIntelligentSearch" />

    <el-card class="search-card">
      <el-input
        v-model="searchParams.keyword"
        placeholder="搜索职位名称或企业名称"
        size="large"
        clearable
        @keyup.enter="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
        <template #append>
          <el-button :icon="Search" @click="handleSearch">搜索</el-button>
        </template>
      </el-input>
    </el-card>

    <el-card class="filter-card">
      <el-row :gutter="16" class="filter-row">
        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <div class="filter-item">
            <label>工作地点</label>
            <el-select
              v-model="searchParams.location"
              placeholder="不限"
              clearable
              @change="handleSearch"
            >
              <el-option label="不限" value="" />
              <el-option label="北京" value="北京" />
              <el-option label="上海" value="上海" />
              <el-option label="广州" value="广州" />
              <el-option label="深圳" value="深圳" />
              <el-option label="杭州" value="杭州" />
              <el-option label="成都" value="成都" />
              <el-option label="武汉" value="武汉" />
              <el-option label="西安" value="西安" />
            </el-select>
          </div>
        </el-col>

        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <div class="filter-item">
            <label>职位类型</label>
            <el-select
              v-model="searchParams.jobType"
              placeholder="不限"
              clearable
              @change="handleSearch"
            >
              <el-option label="不限" value="" />
              <el-option label="全职" value="全职" />
              <el-option label="兼职" value="兼职" />
              <el-option label="实习" value="实习" />
              <el-option label="远程" value="远程" />
            </el-select>
          </div>
        </el-col>

        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <div class="filter-item">
            <label>学历要求</label>
            <el-select
              v-model="searchParams.education"
              placeholder="不限"
              clearable
              @change="handleSearch"
            >
              <el-option label="不限" value="" />
              <el-option label="不限学历" value="不限学历" />
              <el-option label="大专" value="大专" />
              <el-option label="本科" value="本科" />
              <el-option label="硕士" value="硕士" />
              <el-option label="博士" value="博士" />
            </el-select>
          </div>
        </el-col>

        <el-col :xs="24" :sm="12" :md="8" :lg="6">
          <div class="filter-item">
            <label>经验要求</label>
            <el-select
              v-model="searchParams.experience"
              placeholder="不限"
              clearable
              @change="handleSearch"
            >
              <el-option label="不限" value="" />
              <el-option label="不限经验" value="不限经验" />
              <el-option label="应届生" value="应届生" />
              <el-option label="1年以下" value="1年以下" />
              <el-option label="1-3年" value="1-3年" />
              <el-option label="3-5年" value="3-5年" />
              <el-option label="5-10年" value="5-10年" />
              <el-option label="10年以上" value="10年以上" />
            </el-select>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="filter-row">
        <el-col :xs="24" :sm="24" :md="12" :lg="12">
          <div class="filter-item">
            <label>薪资范围（K）</label>
            <el-slider
              v-model="salaryRange"
              range
              :min="0"
              :max="100"
              :step="5"
              @change="handleSalaryChange"
            />
            <div class="salary-display">
              {{ salaryRange[0] }}K - {{ salaryRange[1] }}K{{ salaryRange[1] >= 100 ? '+' : '' }}
            </div>
          </div>
        </el-col>

        <el-col :xs="24" :sm="24" :md="12" :lg="12">
          <div class="filter-item">
            <label>职位状态</label>
            <el-radio-group v-model="searchParams.status" @change="handleSearch">
              <el-radio-button :value="1">招聘中</el-radio-button>
              <el-radio-button :value="null">全部</el-radio-button>
            </el-radio-group>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-row :gutter="16">
      <el-col :xs="24" :sm="24" :md="18" :lg="18">
        <el-card class="result-card">
          <template #header>
            <div class="result-header">
              <span class="result-count">找到 <strong>{{ total }}</strong> 个职位</span>
              <el-button text @click="handleReset">
                <el-icon><RefreshLeft /></el-icon> 重置筛选
              </el-button>
            </div>
          </template>

      <div v-loading="loading" class="job-list">
        <div
          v-for="job in jobList"
          :key="job.id"
          class="job-item"
          @click="handleJobClick(job.id)"
        >
          <div class="job-logo">
            <img :src="job.companyLogo || 'https://via.placeholder.com/80'" alt="company">
          </div>

          <div class="job-content">
            <div class="job-title-row">
              <h3 class="job-title">{{ job.title }}</h3>
              <div class="job-salary">{{ job.salaryMin }}-{{ job.salaryMax }}K</div>
            </div>

            <div class="job-company">{{ job.companyName }}</div>

            <div class="job-tags">
              <el-tag size="small">{{ job.location }}</el-tag>
              <el-tag size="small" type="info">{{ job.experience }}</el-tag>
              <el-tag size="small" type="warning">{{ job.education }}</el-tag>
              <el-tag size="small" type="primary" plain>{{ job.jobType }}</el-tag>
            </div>

            <div v-if="job.description" class="job-desc" v-html="job.description"></div>
          </div>

          <div class="job-actions">
            <el-button
              :type="job.isFavorite ? 'warning' : ''"
              :icon="job.isFavorite ? Star : StarFilled"
              circle
              @click.stop="handleToggleFavorite(job)"
            />
          </div>
        </div>

        <el-empty
          v-if="!loading && jobList.length === 0"
          description="暂无符合条件的职位"
          :image-size="120"
        />
      </div>

      <el-pagination
        v-model:current-page="searchParams.page"
        v-model:page-size="searchParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
        class="pagination"
      />
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="24" :md="6" :lg="6">
        <el-card class="sidebar-card hot-tags-card">
          <template #header>
            <el-popover
              placement="left"
              :width="220"
              trigger="hover"
              content="点击标签快速搜索相关职位，帮助您快速找到心仪的工作"
            >
              <template #reference>
                <span class="sidebar-title">热门标签</span>
              </template>
            </el-popover>
          </template>
          <div class="hot-tags">
            <el-tag
              v-for="tag in hotTags"
              :key="tag"
              class="hot-tag"
              @click="handleTagClick(tag)"
            >
              {{ tag }}
            </el-tag>
          </div>
        </el-card>

        <el-card class="sidebar-card recommended-companies-card">
          <template #header>
            <el-popover
              placement="left"
              :width="220"
              trigger="hover"
              content="精选优质企业推荐，点击查看企业详情和在招职位"
            >
              <template #reference>
                <span class="sidebar-title">推荐企业</span>
              </template>
            </el-popover>
          </template>
          <div class="company-list">
            <div
              v-for="company in recommendedCompanies"
              :key="company.id"
              class="company-item"
              @click="router.push(`/company/${company.id}`)"
            >
              <img :src="company.logo" class="company-logo" />
              <div class="company-info">
                <div class="company-name">{{ company.name }}</div>
                <div class="company-desc">{{ company.industry }}</div>
              </div>
            </div>
          </div>
        </el-card>

        <el-card class="sidebar-card search-history-card">
          <template #header>
            <div class="history-header">
              <span class="sidebar-title">搜索历史</span>
              <el-button text size="small" @click="clearHistory">清空</el-button>
            </div>
          </template>
          <div class="history-list">
            <div
              v-for="(item, index) in searchHistory"
              :key="index"
              class="history-item"
              @click="handleHistoryClick(item)"
            >
              <el-icon><Clock /></el-icon>
              <span>{{ item }}</span>
            </div>
            <el-empty v-if="searchHistory.length === 0" description="暂无搜索历史" :image-size="60" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-drawer
      v-model="showJobDrawer"
      title="职位详情"
      size="60%"
      direction="rtl"
    >
      <div v-if="selectedJob" class="job-detail-drawer">
        <div class="drawer-header">
          <img :src="selectedJob.companyLogo || 'https://via.placeholder.com/80'" class="drawer-logo" />
          <div class="drawer-info">
            <h2>{{ selectedJob.title }}</h2>
            <p>{{ selectedJob.companyName }}</p>
          </div>
        </div>
        <div class="drawer-salary">{{ selectedJob.salaryMin }}-{{ selectedJob.salaryMax }}K</div>
        <div class="drawer-tags">
          <el-tag>{{ selectedJob.location }}</el-tag>
          <el-tag type="info">{{ selectedJob.experience }}</el-tag>
          <el-tag type="warning">{{ selectedJob.education }}</el-tag>
          <el-tag type="primary" plain>{{ selectedJob.jobType }}</el-tag>
        </div>
        <el-divider />
        <div class="drawer-section">
          <h3>职位描述</h3>
          <div class="rich-text-content" v-html="selectedJob.description || '<p>暂无描述</p>'"></div>
        </div>
        <div class="drawer-actions">
          <el-button type="primary" size="large" @click="handleApply(selectedJob.id)">立即投递</el-button>
          <el-button size="large" @click="handleToggleFavorite(selectedJob)">{{ selectedJob.isFavorite ? '取消收藏' : '收藏职位' }}</el-button>
        </div>
      </div>
    </el-drawer>

    <el-dialog
      v-model="showApplyDialog"
      title="投递职位"
      width="600px"
      :close-on-click-modal="false">
      <el-form :model="applyForm" label-width="80px">
        <el-form-item label="选择简历" required>
          <el-select
            v-model="applyForm.resumeId"
            placeholder="请选择要投递的简历"
            style="width: 100%">
            <el-option
              v-for="resume in myResumes"
              :key="resume.id"
              :label="resume.name + (resume.isDefault === 1 ? ' (默认)' : '')"
              :value="resume.id">
              <div style="display: flex; justify-content: space-between; align-items: center;">
                <span>{{ resume.name }}</span>
                <el-tag v-if="resume.isDefault === 1" type="primary" plain size="small">默认</el-tag>
              </div>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="附带消息">
          <el-input
            v-model="applyForm.coverLetter"
            type="textarea"
            :rows="6"
            placeholder="向HR介绍一下自己吧，让他更了解你（选填）"
            maxlength="500"
            show-word-limit />
        </el-form-item>

        <el-alert
          title="温馨提示"
          type="info"
          :closable="false"
          show-icon>
          <template #default>
            <div style="font-size: 13px; line-height: 1.6;">
              <p style="margin: 0 0 8px 0;">• 请确保简历信息真实完整</p>
              <p style="margin: 0 0 8px 0;">• 附带消息可以提高投递成功率</p>
              <p style="margin: 0;">• 投递后可在"我的投递"中查看进度</p>
            </div>
          </template>
        </el-alert>
      </el-form>

      <template #footer>
        <el-button @click="showApplyDialog = false">取消</el-button>
        <el-button
          type="primary"
          :loading="submittingApplication"
          @click="submitApplication">
          确认投递
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Star, StarFilled, RefreshLeft, Clock } from '@element-plus/icons-vue'
import { getJobPageApi, getJobDetailApi, addFavoriteApi, removeFavoriteApi, applyJobApi } from '@/api/job'
import { getMyResumesApi } from '@/api/resume'
import IntelligentSearch from '@/components/ai/IntelligentSearch.vue'

const router = useRouter()

const searchParams = reactive({
  keyword: '',
  location: '',
  jobType: '',
  education: '',
  experience: '',
  salaryMin: 0,
  salaryMax: 100,
  page: 1,
  pageSize: 10,
  status: 1
})

const salaryRange = ref([0, 100])

const jobList = ref([])
const total = ref(0)
const loading = ref(false)

const showJobDrawer = ref(false)
const selectedJob = ref(null)

const showApplyDialog = ref(false)
const applyForm = ref({
  jobId: null,
  resumeId: null,
  coverLetter: ''
})
const myResumes = ref([])
const submittingApplication = ref(false)

const hotTags = ref(['Java开发', 'Python', '前端开发工程师', '产品经理', '数据分析', 'UI设计', '运营专员', '市场营销'])

const recommendedCompanies = ref([
  { id: 1, name: '阿里巴巴', logo: 'https://images.unsplash.com/photo-1549923746-c502d488b3ea?w=80&h=80&fit=crop', industry: '互联网' },
  { id: 2, name: '腾讯', logo: 'https://images.unsplash.com/photo-1560179707-f14e90ef3623?w=80&h=80&fit=crop', industry: '互联网' },
  { id: 3, name: '字节跳动', logo: 'https://images.unsplash.com/photo-1572021335469-31706a17aaef?w=80&h=80&fit=crop', industry: '互联网' },
  { id: 4, name: '华为', logo: 'https://images.unsplash.com/photo-1563013544-824ae1b704d3?w=80&h=80&fit=crop', industry: '通信' }
])

const searchHistory = ref(JSON.parse(localStorage.getItem('jobSearchHistory') || '[]'))

const fetchJobs = async () => {
  loading.value = true
  try {
    const params = {
      page: searchParams.page,
      pageSize: searchParams.pageSize,
      title: searchParams.keyword || null,
      location: searchParams.location || null,
      jobType: searchParams.jobType || null,
      education: searchParams.education || null,
      experience: searchParams.experience || null,
      salaryMin: salaryRange.value[0] || null,
      salaryMax: salaryRange.value[1] >= 100 ? null : salaryRange.value[1],
      status: searchParams.status
    }

    const res = await getJobPageApi(params)
    console.log('搜索参数:', params)
    console.log('API响应:', res)

    if (res.code === '200' || res.code === 200 || res.success) {
      jobList.value = res.data.records || []
      total.value = res.data.total || 0

      await checkFavoriteStatus()
    } else {
      console.error('响应code不匹配:', res.code)
      ElMessage.error(res.message || '获取职位列表失败')
    }
  } catch (error) {
    console.error('获取职位列表失败:', error)
    ElMessage.error('获取职位列表失败')
  } finally {
    loading.value = false
  }
}

const checkFavoriteStatus = async () => {
  for (const job of jobList.value) {
    try {
      const res = await checkFavoriteApi(job.id)
      if (res.code === 200) {
        job.isFavorite = res.data
      }
    } catch (error) {
      job.isFavorite = false
    }
  }
}

const handleSearch = () => {
  searchParams.page = 1

  if (searchParams.keyword && !searchHistory.value.includes(searchParams.keyword)) {
    searchHistory.value.unshift(searchParams.keyword)
    if (searchHistory.value.length > 10) {
      searchHistory.value = searchHistory.value.slice(0, 10)
    }
    localStorage.setItem('jobSearchHistory', JSON.stringify(searchHistory.value))
  }

  fetchJobs()
}

const handleIntelligentSearch = (searchResult) => {
  if (searchResult.keywords && searchResult.keywords.length > 0) {
    searchParams.keyword = searchResult.keywords.join(' ')
  }

  if (searchResult.location) {
    searchParams.location = searchResult.location
  }

  if (searchResult.salaryRange) {
    const match = searchResult.salaryRange.match(/(\d+)k?-(\d+)k?/i)
    if (match) {
      searchParams.salaryMin = parseInt(match[1])
      searchParams.salaryMax = parseInt(match[2])
      salaryRange.value = [searchParams.salaryMin, searchParams.salaryMax]
    }
  }

  if (searchResult.experience) {
    searchParams.experience = searchResult.experience
  }

  if (searchResult.education) {
    searchParams.education = searchResult.education
  }

  handleSearch()
}

const handleSalaryChange = () => {
  handleSearch()
}

const handleReset = () => {
  searchParams.keyword = ''
  searchParams.location = ''
  searchParams.jobType = ''
  searchParams.education = ''
  searchParams.experience = ''
  searchParams.status = 1
  salaryRange.value = [0, 100]
  handleSearch()
}

const handlePageChange = (page) => {
  searchParams.page = page
  fetchJobs()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const handleSizeChange = (size) => {
  searchParams.pageSize = size
  searchParams.page = 1
  fetchJobs()
}

const handleJobClick = (jobId) => {
  const job = jobList.value.find(j => j.id === jobId)
  if (job) {
    selectedJob.value = job
    showJobDrawer.value = true
  }
}

const handleTagClick = (tag) => {
  searchParams.keyword = tag
  handleSearch()
}

const handleHistoryClick = (keyword) => {
  searchParams.keyword = keyword
  handleSearch()
}

const clearHistory = () => {
  searchHistory.value = []
  localStorage.removeItem('jobSearchHistory')
  ElMessage.success('已清空搜索历史')
}

const handleApply = async (jobId) => {
  console.log('点击投递按钮, 职位ID:', jobId)

  showJobDrawer.value = false

  applyForm.value.jobId = jobId
  applyForm.value.resumeId = null
  applyForm.value.coverLetter = ''

  try {
    console.log('开始获取简历列表...')
    const res = await getMyResumesApi()
    console.log('简历API响应:', res)

    if (res.code === 200 || res.code === '200' || res.success === true) {
      myResumes.value = res.data || []
      console.log('简历数量:', myResumes.value.length)

      if (myResumes.value.length === 0) {
        console.log('用户没有简历')
        ElMessageBox.confirm(
          '您还没有创建简历，是否前往创建？',
          '提示',
          {
            confirmButtonText: '去创建',
            cancelButtonText: '取消',
            type: 'warning'
          }
        ).then(() => {
          router.push('/jobseeker/my-resumes')
        }).catch(() => {
          console.log('用户取消创建简历')
        })
        return
      }

      const defaultResume = myResumes.value.find(r => r.isDefault === 1)
      if (defaultResume) {
        applyForm.value.resumeId = defaultResume.id
        console.log('自动选中默认简历:', defaultResume.name)
      } else {
        console.log('没有默认简历，请手动选择')
      }

      setTimeout(() => {
        console.log('打开投递对话框')
        showApplyDialog.value = true
      }, 300)
    } else {
      console.error('获取简历列表失败:', res)
      ElMessage.error(res.message || '获取简历列表失败')
    }
  } catch (error) {
    console.error('获取简历列表异常:', error)
    ElMessage.error('获取简历列表失败，请稍后重试')
  }
}

const submitApplication = async () => {
  if (!applyForm.value.resumeId) {
    ElMessage.warning('请选择简历')
    return
  }

  submittingApplication.value = true
  try {
    const res = await applyJobApi({
      jobId: applyForm.value.jobId,
      resumeId: applyForm.value.resumeId,
      coverLetter: applyForm.value.coverLetter
    })

    console.log('投递API响应:', res)

    if (res.code === 200 || res.code === '200' || res.success === true) {
      ElMessage.success('投递成功')
      showApplyDialog.value = false
      showJobDrawer.value = false

      const job = jobList.value.find(j => j.id === applyForm.value.jobId)
      if (job) {
        job.hasApplied = true
      }

      if (selectedJob.value && selectedJob.value.id === applyForm.value.jobId) {
        selectedJob.value.hasApplied = true
      }

      await fetchJobs()
    } else {
      ElMessage.error(res.message || '投递失败')
    }
  } catch (error) {
    console.error('投递失败:', error)
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('投递失败，请稍后重试')
    }
  } finally {
    submittingApplication.value = false
  }
}

const handleToggleFavorite = async (job) => {
  try {
    if (job.isFavorite) {
      const res = await removeFavoriteApi(job.id)
      console.log('取消收藏响应:', res)
      if (res.code === 200 || res.code === '200' || res.success === true) {
        job.isFavorite = false
        ElMessage({ type: 'success', message: '取消收藏成功' })
      } else {
        ElMessage({ type: 'error', message: res.message || '操作失败' })
      }
    } else {
      const res = await addFavoriteApi(job.id)
      console.log('添加收藏响应:', res)
      if (res.code === 200 || res.code === '200' || res.success === true) {
        job.isFavorite = true
        ElMessage({ type: 'success', message: '收藏成功' })
      } else {
        ElMessage({ type: 'error', message: res.message || '操作失败' })
      }
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
    ElMessage({ type: 'error', message: '操作失败，请稍后重试' })
  }
}

onMounted(() => {
  fetchJobs()
})
</script>

<style scoped>
.job-search {
  padding: 0;
}

.search-card {
  margin-bottom: 16px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.search-card :deep(.el-card__body) {
  padding: 20px;
}

.search-card :deep(.el-input__wrapper) {
  border-radius: 24px 0 0 24px;
  padding: 8px 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.search-card :deep(.el-input-group__append) {
  background: #409eff;
  border: none;
  width: 100px;
  border-radius: 0 24px 24px 0;
  padding: 0;
}

.search-card :deep(.el-input-group__append .el-button) {
  background: transparent;
  border: none;
  color: white;
  font-weight: 500;
  padding: 0 20px;
}

.filter-card {
  margin-bottom: 16px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.filter-card :deep(.el-card__body) {
  padding: 18px;
}

.filter-row {
  margin-bottom: 12px;
}

.filter-row:last-child {
  margin-bottom: 0;
}

.filter-item {
  margin-bottom: 8px;
}

.filter-item label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  color: #666;
  margin-bottom: 6px;
}

.filter-item :deep(.el-select),
.filter-item :deep(.el-input) {
  width: 100%;
}

.salary-display {
  text-align: center;
  font-size: 14px;
  color: #409eff;
  font-weight: 600;
  margin-top: 8px;
}

.result-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.result-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.result-count {
  font-size: 16px;
  color: #666;
}

.result-count strong {
  color: #409eff;
  font-size: 18px;
}

.job-list {
  min-height: 400px;
}

.job-item {
  display: flex;
  gap: 14px;
  padding: 14px;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.job-item:hover {
  background: white;
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.15);
  border-color: #409eff;
  transform: translateY(-2px);
}

.job-item:last-child {
  margin-bottom: 0;
}

.job-logo {
  flex-shrink: 0;
}

.job-logo img {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  object-fit: cover;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.job-content {
  flex: 1;
  min-width: 0;
}

.job-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 8px;
}

.job-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}

.job-salary {
  font-size: 18px;
  font-weight: 700;
  color: #f5576c;
  flex-shrink: 0;
}

.job-company {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.job-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  margin-bottom: 6px;
}

.job-desc {
  font-size: 12px;
  color: #999;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.job-desc :deep(p) {
  margin: 0;
  padding: 0;
}

.job-desc :deep(ul), .job-desc :deep(ol) {
  margin: 0;
  padding-left: 20px;
}

.job-desc :deep(li) {
  margin: 0;
}

.job-actions {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 8px;
  flex-shrink: 0;
}

.job-actions .el-button {
  width: 44px;
  height: 44px;
}

.pagination {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

.sidebar-card {
  margin-bottom: 16px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.sidebar-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.hot-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.hot-tag {
  cursor: pointer;
  transition: all 0.3s ease;
}

.hot-tag:hover {
  transform: scale(1.05);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

.company-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.company-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.company-item:hover {
  background: #e8f4ff;
  transform: translateX(4px);
}

.company-logo {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  object-fit: cover;
}

.company-info {
  flex: 1;
  min-width: 0;
}

.company-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.company-desc {
  font-size: 12px;
  color: #999;
}

.history-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: #f8f9fa;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 13px;
  color: #666;
}

.history-item:hover {
  background: #e8f4ff;
  color: #409eff;
}

.job-detail-drawer {
  padding: 0 20px;
}

.drawer-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.drawer-logo {
  width: 80px;
  height: 80px;
  border-radius: 12px;
  object-fit: cover;
}

.drawer-info h2 {
  font-size: 24px;
  font-weight: 700;
  color: #333;
  margin: 0 0 8px 0;
}

.drawer-info p {
  font-size: 16px;
  color: #666;
  margin: 0;
}

.drawer-salary {
  font-size: 28px;
  font-weight: 700;
  color: #f5576c;
  margin-bottom: 16px;
}

.drawer-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.drawer-section {
  margin-bottom: 24px;
}

.drawer-section h3 {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 12px 0;
}

.drawer-section p {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
  margin: 0;
}

.drawer-section .rich-text-content {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
}

.drawer-section .rich-text-content :deep(p) {
  margin: 0 0 12px 0;
}

.drawer-section .rich-text-content :deep(ul),
.drawer-section .rich-text-content :deep(ol) {
  margin: 0 0 12px 0;
  padding-left: 24px;
}

.drawer-section .rich-text-content :deep(li) {
  margin-bottom: 6px;
}

.drawer-actions {
  display: flex;
  gap: 12px;
  padding: 20px 0;
  border-top: 1px solid #f0f0f0;
}

@media (max-width: 1024px) {
  .filter-row {
    margin-bottom: 16px;
  }

  .filter-item {
    margin-bottom: 12px;
  }
}

@media (max-width: 768px) {
  .search-card :deep(.el-card__body) {
    padding: 16px;
  }

  .filter-card :deep(.el-card__body) {
    padding: 16px;
  }

  .filter-row {
    margin-bottom: 12px;
  }

  /* 筛选条件移动端优化 */
  .filter-item {
    margin-bottom: 16px;
  }

  .filter-item .filter-label {
    margin-bottom: 6px;
    font-size: 13px;
  }

  /* 搜索框移动端优化 */
  .search-input {
    margin-bottom: 12px;
  }

  .search-btn {
    width: 100%;
    margin-top: 8px;
  }

  /* 职位列表移动端优化 */
  .job-item {
    flex-direction: column;
    gap: 12px;
    padding: 16px;
    margin-bottom: 12px;
  }

  .job-title-row {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .job-logo {
    align-self: center;
  }

  .job-logo img {
    width: 60px;
    height: 60px;
  }

  .job-title {
    font-size: 16px;
    white-space: normal;
    line-height: 1.4;
  }

  .job-salary {
    font-size: 18px;
    align-self: flex-start;
  }

  .job-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .job-tags {
    flex-wrap: wrap;
    gap: 6px;
  }

  .job-tag {
    font-size: 11px;
    padding: 2px 6px;
  }

  .job-actions {
    flex-direction: row;
    justify-content: space-between;
    width: 100%;
    margin-top: 8px;
  }

  .job-actions .el-button {
    flex: 1;
    margin: 0 4px;
  }

  /* 分页移动端优化 */
  .pagination {
    overflow-x: auto;
    padding: 0 4px;
  }

  .pagination :deep(.el-pagination) {
    flex-wrap: nowrap;
    justify-content: center;
  }

  .pagination :deep(.el-pagination .el-pager) {
    display: flex;
    flex-wrap: nowrap;
  }

  /* 结果统计移动端优化 */
  .result-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .sort-options {
    width: 100%;
    justify-content: flex-end;
  }
}

@media (max-width: 480px) {
  .job-item {
    padding: 12px;
  }

  .job-logo img {
    width: 50px;
    height: 50px;
  }

  .job-title {
    font-size: 15px;
  }

  .job-salary {
    font-size: 16px;
  }

  .job-actions {
    flex-direction: column;
    gap: 8px;
  }

  .job-actions .el-button {
    margin: 0;
  }

  /* 筛选条件超小屏优化 */
  .filter-card {
    margin-bottom: 12px;
  }

  .salary-range :deep(.el-slider) {
    margin: 12px 0;
  }

  /* 搜索结果超小屏优化 */
  .result-count {
    font-size: 14px;
  }

  .result-count strong {
    font-size: 16px;
  }
}
</style>
