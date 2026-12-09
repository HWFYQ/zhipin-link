<template>
  <div class="dashboard">
    <el-row :gutter="16" class="main-content-row">
      <el-col :xs="24" :sm="24" :md="16" :lg="16">
        <el-card class="carousel-card">
          <el-carousel height="320px" :interval="5000" arrow="hover">
            <el-carousel-item v-for="(item, index) in banners" :key="index">
              <div class="carousel-item" :style="{ backgroundImage: `url(${item.image})` }">
                <div class="carousel-overlay">
                  <h3>{{ item.title }}</h3>
                  <p>{{ item.description }}</p>
                </div>
              </div>
            </el-carousel-item>
          </el-carousel>
        </el-card>

        <el-card class="section-card recommended-jobs">
          <template #header>
            <div class="card-header">
              <span class="card-title">推荐职位</span>
              <div class="header-actions">
                <el-button
                  type="warning"
                  size="small"
                  :icon="DataAnalysis"
                  @click="fetchAiRecommendedJobs"
                  :loading="loadingAiJobs"
                >
                  {{ loadingAiJobs ? 'AI推荐中...' : 'AI智能推荐' }}
                </el-button>
                <el-button text type="primary" @click="router.push('/jobseeker/job-search')">
                  查看更多 <el-icon><ArrowRight /></el-icon>
                </el-button>
              </div>
            </div>
          </template>

          <div v-loading="loadingJobs" class="job-grid">
            <div
              v-for="job in recommendedJobs"
              :key="job.id"
              class="job-card"
              @click="router.push(`/job/${job.id}`)"
            >
              <div class="job-header">
                <img :src="job.companyLogo || 'https://via.placeholder.com/60'" class="company-logo" alt="company">
                <div class="job-info">
                  <h4 class="job-title">{{ job.title }}</h4>
                  <p class="company-name">{{ job.companyName }}</p>
                </div>
              </div>
              <div class="job-salary">{{ job.salaryMin }}-{{ job.salaryMax }}K</div>
              <div class="job-tags">
                <el-tag size="small">{{ job.location }}</el-tag>
                <el-tag size="small" type="info">{{ job.experience }}</el-tag>
                <el-tag size="small" type="warning">{{ job.education }}</el-tag>
              </div>
            </div>

            <el-empty v-if="!loadingJobs && recommendedJobs.length === 0" description="暂无推荐职位" />
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="24" :md="8" :lg="8">
        <el-card class="section-card stats-card-container">
          <template #header>
            <div class="card-header">
              <span class="card-title">数据统计</span>
            </div>
          </template>

          <div class="stats-grid">
            <el-popover
              placement="top"
              :width="200"
              trigger="hover"
              content="查看所有投递记录，包括待处理、审核中、面试邀请等状态"
            >
              <template #reference>
                <div class="mini-stat-card applications" @click="router.push('/jobseeker/my-applications')">
                  <div class="mini-stat-icon">
                    <el-icon><Files /></el-icon>
                  </div>
                  <div class="mini-stat-value">{{ statistics.applicationCount || 0 }}</div>
                  <div class="mini-stat-label">投递数</div>
                </div>
              </template>
            </el-popover>

            <el-popover
              placement="top"
              :width="200"
              trigger="hover"
              content="查看所有面试安排，包括待确认、已确认、已完成的面试"
            >
              <template #reference>
                <div class="mini-stat-card interviews" @click="router.push('/jobseeker/my-interviews')">
                  <div class="mini-stat-icon">
                    <el-icon><Calendar /></el-icon>
                  </div>
                  <div class="mini-stat-value">{{ statistics.interviewCount || 0 }}</div>
                  <div class="mini-stat-label">面试数</div>
                </div>
              </template>
            </el-popover>

            <el-popover
              placement="top"
              :width="200"
              trigger="hover"
              content="查看所有收藏的职位，方便随时投递心仪的工作"
            >
              <template #reference>
                <div class="mini-stat-card favorites" @click="router.push('/jobseeker/my-favorites')">
                  <div class="mini-stat-icon">
                    <el-icon><Star /></el-icon>
                  </div>
                  <div class="mini-stat-value">{{ statistics.favoriteCount || 0 }}</div>
                  <div class="mini-stat-label">收藏数</div>
                </div>
              </template>
            </el-popover>

            <el-popover
              placement="top"
              :width="200"
              trigger="hover"
              content="管理个人简历，支持创建多份简历针对不同职位"
            >
              <template #reference>
                <div class="mini-stat-card resumes" @click="router.push('/jobseeker/my-resumes')">
                  <div class="mini-stat-icon">
                    <el-icon><Document /></el-icon>
                  </div>
                  <div class="mini-stat-value">{{ statistics.resumeCount || 0 }}</div>
                  <div class="mini-stat-label">简历数</div>
                </div>
              </template>
            </el-popover>
          </div>
        </el-card>

        <JobRecommendation />

        <!-- <el-card class="section-card interview-reminders">
          <template #header>
            <div class="card-header">
              <span class="card-title">面试提醒</span>
              <el-badge :value="upcomingInterviews.length" :hidden="upcomingInterviews.length === 0" />
            </div>
          </template>

          <div v-loading="loadingInterviews" class="interview-list">
            <div
              v-for="interview in upcomingInterviews"
              :key="interview.id"
              class="interview-item"
            >
              <div class="interview-date">
                <div class="date-day">{{ formatDay(interview.interviewTime) }}</div>
                <div class="date-month">{{ formatMonth(interview.interviewTime) }}</div>
              </div>
              <div class="interview-info">
                <h5>{{ interview.jobTitle }}</h5>
                <p>{{ interview.companyName }}</p>
                <p class="interview-time">{{ formatTime(interview.interviewTime) }}</p>
              </div>
              <el-button
                v-if="interview.status === 0"
                type="primary"
                size="small"
                @click="handleConfirmInterview(interview.id)"
              >
                确认
              </el-button>
            </div>

            <el-empty v-if="!loadingInterviews && upcomingInterviews.length === 0" description="暂无面试安排" :image-size="80" />
          </div>
        </el-card> -->

        <el-card class="section-card recent-applications">
          <template #header>
            <div class="card-header">
              <span class="card-title">最新投递</span>
              <el-button text type="primary" @click="router.push('/jobseeker/my-applications')">
                查看全部
              </el-button>
            </div>
          </template>

          <div v-loading="loadingApplications" class="application-list">
            <div
              v-for="app in recentApplications"
              :key="app.id"
              class="application-item"
            >
              <div class="app-info">
                <h5>{{ app.jobTitle }}</h5>
                <p>{{ app.companyName }}</p>
                <span class="app-time">{{ formatRelativeTime(app.createTime) }}</span>
              </div>
              <el-tag
                :type="getStatusType(app.status)"
                size="small"
              >
                {{ getStatusText(app.status) }}
              </el-tag>
            </div>

            <el-empty v-if="!loadingApplications && recentApplications.length === 0" description="暂无投递记录" :image-size="80" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-drawer
      v-model="showStatsDrawer"
      title="详细统计数据"
      size="50%"
      direction="rtl"
    >
      <div class="stats-drawer-content">
        <el-row :gutter="20">
          <el-col :span="24">
            <div class="chart-card">
              <h4>投递趋势</h4>
              <div ref="trendChartRef" style="width: 100%; height: 300px;"></div>
            </div>
          </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="24">
            <div class="chart-card">
              <h4>职位类型分布</h4>
              <div ref="typeChartRef" style="width: 100%; height: 300px;"></div>
            </div>
          </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="24">
            <div class="stats-summary">
              <h4>求职进度</h4>
              <el-timeline>
                <el-timeline-item timestamp="今天" placement="top">
                  <p>投递了3个职位</p>
                </el-timeline-item>
                <el-timeline-item timestamp="昨天" placement="top">
                  <p>收到2个面试邀请</p>
                </el-timeline-item>
                <el-timeline-item timestamp="3天前" placement="top">
                  <p>完成1次面试</p>
                </el-timeline-item>
                <el-timeline-item timestamp="1周前" placement="top">
                  <p>更新了简历</p>
                </el-timeline-item>
              </el-timeline>
            </div>
          </el-col>
        </el-row>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Files,
  Calendar,
  Star,
  Document,
  ArrowRight,
  TrendCharts,
  DataAnalysis
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getJobseekerStatisticsApi } from '@/api/statistics'
import { getHotJobsApi } from '@/api/job'
import { getMyApplicationsApi } from '@/api/application'
import { getJobseekerInterviewsApi, confirmInterviewApi } from '@/api/interview'
import { recommendJobs } from '@/api/smartAi'
import JobRecommendation from '@/components/ai/JobRecommendation.vue'

const router = useRouter()

const statistics = ref({
  applicationCount: 0,
  interviewCount: 0,
  favoriteCount: 0,
  resumeCount: 0
})

const banners = ref([
  {
    title: '欢迎来到智聘Link平台',
    description: '为您提供最优质的职位推荐服务',
    image: 'https://images.unsplash.com/photo-1521737711867-e3b97375f902?w=800'
  },
  {
    title: '海量优质职位等你来',
    description: '连接企业与人才，成就美好未来',
    image: 'https://images.unsplash.com/photo-1542744173-8e7e53415bb0?w=800'
  },
  {
    title: '找工作，上智聘Link',
    description: '精准匹配，快速入职',
    image: 'https://images.unsplash.com/photo-1553877522-43269d4ea984?w=800'
  }
])

const recommendedJobs = ref([])
const loadingJobs = ref(false)
const loadingAiJobs = ref(false)
const usingAiRecommendation = ref(false)

const upcomingInterviews = ref([])
const loadingInterviews = ref(false)

const recentApplications = ref([])
const loadingApplications = ref(false)

const showStatsDrawer = ref(false)
const trendChartRef = ref(null)
const typeChartRef = ref(null)

const fetchStatistics = async () => {
  try {
    const res = await getJobseekerStatisticsApi()
    if (res.code === '200' || res.code === 200 || res.success) {
      statistics.value = res.data
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const fetchRecommendedJobs = async () => {
  loadingJobs.value = true
  try {
    const res = await getHotJobsApi({ page: 1, pageSize: 6 })
    if (res.code === '200' || res.code === 200 || res.success) {
      recommendedJobs.value = res.data.records || []
    }
  } catch (error) {
    console.error('获取推荐职位失败:', error)
  } finally {
    loadingJobs.value = false
  }
}

const fetchAiRecommendedJobs = async () => {
  loadingAiJobs.value = true
  try {
    const res = await recommendJobs(6)
    if (res.success && res.data && res.data.status === 1) {
      const content = res.data.content
      const aiJobs = parseAiJobsContent(content)
      if (aiJobs && aiJobs.length > 0) {
        recommendedJobs.value = aiJobs
        usingAiRecommendation.value = true
        ElMessage.success('AI推荐完成')
      } else {
        ElMessage.warning('AI推荐结果为空，显示热门职位')
        await fetchRecommendedJobs()
      }
    } else {
      ElMessage.error(res.data?.message || 'AI推荐失败')
      await fetchRecommendedJobs()
    }
  } catch (error) {
    console.error('AI推荐失败:', error)
    ElMessage.error('AI服务暂时不可用，显示热门职位')
    await fetchRecommendedJobs()
  } finally {
    loadingAiJobs.value = false
  }
}

const parseAiJobsContent = (content) => {
  try {
    if (typeof content === 'string') {
      const jsonMatch = content.match(/```json\s*([\s\S]*?)\s*```/)
      if (jsonMatch) {
        const parsed = JSON.parse(jsonMatch[1])
        if (Array.isArray(parsed)) {
          return parsed.map(item => ({
            id: Math.random().toString(36).substr(2, 9),
            title: item.jobTitle || item.title || '职位名称',
            companyName: item.companyName || '公司名称',
            companyLogo: item.companyLogo || 'https://via.placeholder.com/60',
            salaryMin: item.salaryMin || item.salary?.split('-')[0] || '10',
            salaryMax: item.salaryMax || item.salary?.split('-')[1] || '20',
            location: item.location || '北京',
            experience: item.experience || '3-5年',
            education: item.education || '本科',
            matchRate: item.matchRate,
            reason: item.reason,
            keyPoints: item.keyPoints
          }))
        }
      }
      const parsed = JSON.parse(content)
      if (Array.isArray(parsed)) {
        return parsed.map(item => ({
          id: Math.random().toString(36).substr(2, 9),
          title: item.jobTitle || item.title || '职位名称',
          companyName: item.companyName || '公司名称',
          companyLogo: item.companyLogo || 'https://via.placeholder.com/60',
          salaryMin: item.salaryMin || item.salary?.split('-')[0] || '10',
          salaryMax: item.salaryMax || item.salary?.split('-')[1] || '20',
          location: item.location || '北京',
          experience: item.experience || '3-5年',
          education: item.education || '本科',
          matchRate: item.matchRate,
          reason: item.reason,
          keyPoints: item.keyPoints
        }))
      }
    }
    return []
  } catch (error) {
    console.error('解析AI推荐内容失败:', error)
    return []
  }
}

const fetchUpcomingInterviews = async () => {
  loadingInterviews.value = true
  try {
    const res = await getJobseekerInterviewsApi({
      page: 1,
      pageSize: 20
    })
    if (res.code === '200' || res.code === 200 || res.success) {
      const now = new Date()
      const records = res.data?.records || res.data || []
      console.log('面试原始数据:', records)
      console.log('返回数据条数:', records.length)

      upcomingInterviews.value = records
        .filter(item => {
          console.log('检查面试项:', item)
          if (!item.interviewTime) {
            console.log('过滤原因: 无面试时间')
            return false
          }
          const interviewDate = new Date(item.interviewTime)
          if (isNaN(interviewDate.getTime())) {
            console.log('过滤原因: 无效日期格式', item.interviewTime)
            return false
          }
          if (interviewDate <= now) {
            console.log('过滤原因: 已过期', item.interviewTime)
            return false
          }
          const status = Number(item.status)
          const isValidStatus = status === 0 || status === 1 || status === 2
          if (!isValidStatus) {
            console.log('过滤原因: 状态不符', item.status, '(允许状态: 0=待确认, 1=已确认, 2=已完成)')
          }
          return isValidStatus
        })
        .sort((a, b) => new Date(a.interviewTime) - new Date(b.interviewTime))
        .slice(0, 5)

      console.log('过滤后的面试提醒:', upcomingInterviews.value)
      console.log('过滤后数量:', upcomingInterviews.value.length)
    } else {
      console.log('面试提醒响应失败:', res)
    }
  } catch (error) {
    console.error('获取面试提醒失败:', error)
    upcomingInterviews.value = []
  } finally {
    loadingInterviews.value = false
  }
}

const fetchRecentApplications = async () => {
  loadingApplications.value = true
  try {
    const res = await getMyApplicationsApi({ page: 1, pageSize: 5 })
    if (res.code === '200' || res.code === 200 || res.success) {
      recentApplications.value = res.data.records || []
    }
  } catch (error) {
    console.error('获取投递记录失败:', error)
  } finally {
    loadingApplications.value = false
  }
}

const handleConfirmInterview = async (id) => {
  try {
    const res = await confirmInterviewApi(id)
    if (res.code === '200' || res.code === 200 || res.success) {
      ElMessage.success('面试确认成功')
      fetchUpcomingInterviews()
      fetchStatistics()
    } else {
      ElMessage.error(res.message || '确认失败')
    }
  } catch (error) {
    ElMessage.error('确认失败')
  }
}

const formatDay = (dateStr) => {
  const date = new Date(dateStr)
  return date.getDate()
}

const formatMonth = (dateStr) => {
  const date = new Date(dateStr)
  const months = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
  return months[date.getMonth()]
}

const formatTime = (dateStr) => {
  const date = new Date(dateStr)
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  return `${hours}:${minutes}`
}

const formatRelativeTime = (dateStr) => {
  const now = new Date()
  const date = new Date(dateStr)
  const diff = now - date
  const seconds = Math.floor(diff / 1000)
  const minutes = Math.floor(seconds / 60)
  const hours = Math.floor(minutes / 60)
  const days = Math.floor(hours / 24)

  if (days > 0) return `${days}天前`
  if (hours > 0) return `${hours}小时前`
  if (minutes > 0) return `${minutes}分钟前`
  return '刚刚'
}

const getStatusType = (status) => {
  const types = {
    0: '',
    1: 'primary',
    2: 'primary',
    3: 'warning',
    4: 'success',
    5: 'danger'
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    0: '待查看',
    1: '已查看',
    2: '初选通过',
    3: '面试邀约',
    4: '已录用',
    5: '已拒绝'
  }
  return texts[status] || status
}

const initCharts = () => {
  if (trendChartRef.value) {
    const trendChart = echarts.init(trendChartRef.value)
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
      },
      yAxis: { type: 'value' },
      series: [
        {
          name: '投递数',
          type: 'line',
          data: [5, 8, 12, 7, 10, 6, 9],
          smooth: true,
          itemStyle: { color: '#409eff' }
        }
      ]
    })
  }

  if (typeChartRef.value) {
    const typeChart = echarts.init(typeChartRef.value)
    typeChart.setOption({
      tooltip: { trigger: 'item' },
      series: [
        {
          type: 'pie',
          radius: '60%',
          data: [
            { value: 35, name: '技术开发' },
            { value: 25, name: '产品运营' },
            { value: 20, name: '市场销售' },
            { value: 15, name: '设计创意' },
            { value: 5, name: '其他' }
          ]
        }
      ]
    })
  }
}

const handleViewStats = () => {
  showStatsDrawer.value = true
  setTimeout(() => {
    initCharts()
  }, 100)
}

onMounted(() => {
  fetchStatistics()
  fetchRecommendedJobs()
  fetchUpcomingInterviews()
  fetchRecentApplications()
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.stats-card-container {
  margin-bottom: 16px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.mini-stat-card {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 12px 10px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.mini-stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.mini-stat-card.applications {
  border-color: var(--primary-color);
}

.mini-stat-card.applications:hover {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  color: white;
}

.mini-stat-card.interviews {
  border-color: var(--primary-color);
}

.mini-stat-card.interviews:hover {
  background: linear-gradient(135deg, var(--primary-color) 0%, #ffb580 100%);
  color: white;
}

.mini-stat-card.favorites {
  border-color: #e6a23c;
}

.mini-stat-card.favorites:hover {
  background: linear-gradient(135deg, #e6a23c 0%, #ebb563 100%);
  color: white;
}

.mini-stat-card.resumes {
  border-color: #f56c6c;
}

.mini-stat-card.resumes:hover {
  background: linear-gradient(135deg, #f56c6c 0%, #f78989 100%);
  color: white;
}

.mini-stat-icon {
  font-size: 20px;
  margin-bottom: 6px;
  color: inherit;
}

.mini-stat-card:hover .mini-stat-icon,
.mini-stat-card:hover .mini-stat-value,
.mini-stat-card:hover .mini-stat-label {
  color: white;
}

.mini-stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #333;
  line-height: 1.2;
  margin-bottom: 2px;
}

.mini-stat-label {
  font-size: 11px;
  color: #666;
}

.stats-drawer-content {
  padding: 0 20px;
}

.chart-card {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
}

.chart-card h4 {
  margin: 0 0 16px 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.stats-summary {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 20px;
}

.stats-summary h4 {
  margin: 0 0 12px 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.main-content-row {
  margin-bottom: 0;
}

.carousel-card {
  margin-bottom: 16px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.carousel-card :deep(.el-card__body) {
  padding: 0;
}

.carousel-item {
  width: 100%;
  height: 320px;
  background-size: cover;
  background-position: center;
  position: relative;
}

.carousel-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 30px;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.7) 0%, transparent 100%);
  color: white;
}

.carousel-overlay h3 {
  font-size: 24px;
  font-weight: 700;
  margin: 0 0 8px 0;
}

.carousel-overlay p {
  font-size: 16px;
  margin: 0;
  opacity: 0.95;
}

.section-card {
  margin-bottom: 16px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.header-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.recommended-jobs :deep(.el-card__body) {
  padding: 20px;
}

.job-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.job-card {
  background: #f8f9fa;
  border-radius: 10px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.job-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 106, 0, 0.15);
  border-color: var(--primary-color);
}

.job-header {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.company-logo {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.job-info {
  flex: 1;
  min-width: 0;
}

.job-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin: 0 0 4px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.company-name {
  font-size: 13px;
  color: #666;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.job-salary {
  font-size: 18px;
  font-weight: 700;
  color: var(--accent-color);
  margin-bottom: 12px;
}

.job-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.interview-list,
.application-list {
  min-height: 200px;
}

.interview-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 12px;
  transition: all 0.3s ease;
}

.interview-item:hover {
  background: #e8f4ff;
  transform: translateX(4px);
}

.interview-item:last-child {
  margin-bottom: 0;
}

.interview-date {
  width: 50px;
  text-align: center;
  flex-shrink: 0;
}

.date-day {
  font-size: 22px;
  font-weight: 700;
  color: var(--primary-color);
  line-height: 1;
}

.date-month {
  font-size: 12px;
  color: #666;
  margin-top: 2px;
}

.interview-info {
  flex: 1;
  min-width: 0;
}

.interview-info h5 {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin: 0 0 4px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.interview-info p {
  font-size: 12px;
  color: #666;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.interview-time {
  color: var(--primary-color);
  font-weight: 500;
  margin-top: 2px;
}

.application-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 12px;
  transition: all 0.3s ease;
}

.application-item:hover {
  background: #e8f4ff;
  transform: translateX(4px);
}

.application-item:last-child {
  margin-bottom: 0;
}

.app-info {
  flex: 1;
  min-width: 0;
}

.app-info h5 {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin: 0 0 4px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.app-info p {
  font-size: 12px;
  color: #666;
  margin: 0 0 2px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.app-time {
  font-size: 11px;
  color: #999;
}

@media (max-width: 768px) {
  .stats-row {
    margin-bottom: 16px;
  }

  .stat-card {
    padding: 16px;
    margin-bottom: 12px;
  }

  .stat-icon {
    width: 44px;
    height: 44px;
    font-size: 20px;
  }

  .stat-value {
    font-size: 24px;
  }

  .carousel-item {
    height: 240px;
  }

  .carousel-overlay {
    padding: 20px;
  }

  .carousel-overlay h3 {
    font-size: 20px;
  }

  .carousel-overlay p {
    font-size: 14px;
  }

  .job-grid {
    grid-template-columns: 1fr;
  }
}
</style>
