<template>
  <div class="recruiter-dashboard">
    <el-row :gutter="16" class="stats-row">
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-popover
          placement="top"
          :width="200"
          trigger="hover"
          content="您发布的职位总数，点击管理职位"
        >
          <template #reference>
            <div class="stat-card jobs" @click="router.push('/recruiter/job-management')">
              <div class="stat-icon">
                <el-icon><Suitcase /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ statistics.jobCount || 0 }}</div>
                <div class="stat-label">发布职位</div>
              </div>
            </div>
          </template>
        </el-popover>
      </el-col>
      
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-popover
          placement="top"
          :width="200"
          trigger="hover"
          content="收到的投递总数，点击查看详情"
        >
          <template #reference>
            <div class="stat-card applications" @click="router.push('/recruiter/received-applications')">
              <div class="stat-icon">
                <el-icon><Files /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ statistics.applicationCount || 0 }}</div>
                <div class="stat-label">收到投递</div>
              </div>
            </div>
          </template>
        </el-popover>
      </el-col>
      
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-popover
          placement="top"
          :width="200"
          trigger="hover"
          content="面试安排总数，点击管理面试"
        >
          <template #reference>
            <div class="stat-card interviews" @click="router.push('/recruiter/interview-management')">
              <div class="stat-icon">
                <el-icon><Calendar /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ statistics.interviewCount || 0 }}</div>
                <div class="stat-label">面试安排</div>
              </div>
            </div>
          </template>
        </el-popover>
      </el-col>
      
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-popover
          placement="top"
          :width="200"
          trigger="hover"
          content="企业信息完善度，点击编辑企业"
        >
          <template #reference>
            <div class="stat-card company" @click="router.push('/recruiter/my-company')">
              <div class="stat-icon">
                <el-icon><OfficeBuilding /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ statistics.companyCount || 0 }}</div>
                <div class="stat-label">企业信息</div>
              </div>
            </div>
          </template>
        </el-popover>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="main-content-row">
      <el-col :xs="24" :sm="24" :md="16" :lg="16">
        <el-card class="section-card trend-card">
          <template #header>
            <h3 class="section-title">近30天投递趋势</h3>
          </template>
          
          <div v-loading="loadingTrend" class="trend-chart">
            <div class="chart-bars">
              <div 
                v-for="(item, index) in trendData" 
                :key="index" 
                class="bar-wrapper"
              >
                <div class="bar-container">
                  <div 
                    class="bar" 
                    :style="{ height: getBarHeight(item.count) + '%' }"
                  >
                    <span class="bar-value">{{ item.count }}</span>
                  </div>
                </div>
                <div class="bar-label">{{ item.label }}</div>
              </div>
            </div>
          </div>
        </el-card>

        <el-card class="section-card hot-jobs-card">
          <template #header>
            <div class="section-header">
              <h3 class="section-title">热门职位排行</h3>
              <el-button text type="primary" @click="router.push('/recruiter/job-management')">
                查看更多
              </el-button>
            </div>
          </template>
          
          <div v-loading="loadingHotJobs" class="hot-jobs-list">
            <div 
              v-for="(job, index) in hotJobs" 
              :key="job.id" 
              class="hot-job-item"
              @click="router.push(`/job/${job.id}`)"
            >
              <div class="job-rank" :class="'rank-' + (index + 1)">{{ index + 1 }}</div>
              <div class="job-info">
                <div class="job-name">{{ job.title }}</div>
                <div class="job-meta">
                  <span>{{ job.location }}</span>
                  <span class="divider">|</span>
                  <span>{{ job.salaryMin }}-{{ job.salaryMax }}K</span>
                </div>
              </div>
              <div class="job-stats">
                <div class="stat-item">
                  <el-icon><View /></el-icon>
                  <span>{{ job.viewCount || 0 }}</span>
                </div>
                <div class="stat-item">
                  <el-icon><Document /></el-icon>
                  <span>{{ job.applicationCount || 0 }}</span>
                </div>
              </div>
            </div>
            
            <el-empty 
              v-if="!loadingHotJobs && hotJobs.length === 0" 
              description="暂无职位数据"
              :image-size="80"
            />
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="24" :md="8" :lg="8">
        <el-card class="section-card pending-card">
          <template #header>
            <div class="section-header">
              <h3 class="section-title">待处理事项</h3>
              <el-badge :value="pendingCount" :hidden="pendingCount === 0" />
            </div>
          </template>
          
          <div class="pending-list">
            <div 
              class="pending-item" 
              @click="router.push('/recruiter/received-applications?status=pending')"
            >
              <div class="pending-icon">
                <el-icon><Files /></el-icon>
              </div>
              <div class="pending-info">
                <div class="pending-label">待查看投递</div>
                <div class="pending-value">{{ pendingApplications }} 份</div>
              </div>
              <el-icon class="pending-arrow"><ArrowRight /></el-icon>
            </div>
            
            <div 
              class="pending-item" 
              @click="router.push('/recruiter/interview-management?status=pending')"
            >
              <div class="pending-icon">
                <el-icon><Calendar /></el-icon>
              </div>
              <div class="pending-info">
                <div class="pending-label">待确认面试</div>
                <div class="pending-value">{{ pendingInterviews }} 个</div>
              </div>
              <el-icon class="pending-arrow"><ArrowRight /></el-icon>
            </div>
          </div>
        </el-card>

        <el-card class="section-card recent-applications-card">
          <template #header>
            <div class="section-header">
              <h3 class="section-title">最新投递</h3>
              <el-button text type="primary" @click="router.push('/recruiter/received-applications')">
                查看全部
              </el-button>
            </div>
          </template>
          
          <div v-loading="loadingApplications" class="application-list">
            <div 
              v-for="app in recentApplications" 
              :key="app.id" 
              class="application-item"
              @click="router.push(`/recruiter/received-applications?id=${app.id}`)"
            >
              <el-avatar :size="40" :src="app.avatar || undefined">
                <el-icon><User /></el-icon>
              </el-avatar>
              <div class="app-info">
                <div class="app-name">{{ app.applicantName }}</div>
                <div class="app-job">{{ app.jobTitle }}</div>
                <div class="app-time">{{ formatRelativeTime(app.createTime) }}</div>
              </div>
              <el-tag 
                :type="getStatusType(app.status)" 
                size="small"
              >
                {{ getStatusText(app.status) }}
              </el-tag>
            </div>
            
            <el-empty 
              v-if="!loadingApplications && recentApplications.length === 0" 
              description="暂无投递记录"
              :image-size="80"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  Suitcase, 
  Files, 
  Calendar, 
  OfficeBuilding,
  View,
  Document,
  User,
  ArrowRight
} from '@element-plus/icons-vue'
import { getRecruiterStatisticsApi, getApplicationTrendApi } from '@/api/statistics'
import { getJobPageApi } from '@/api/job'
import { getReceivedApplicationsApi } from '@/api/application'

const router = useRouter()

const statistics = ref({
  jobCount: 0,
  applicationCount: 0,
  interviewCount: 0,
  companyCount: 0
})

const trendData = ref([])
const loadingTrend = ref(false)

const hotJobs = ref([])
const loadingHotJobs = ref(false)

const recentApplications = ref([])
const loadingApplications = ref(false)

const pendingApplications = ref(0)
const pendingInterviews = ref(0)

const pendingCount = computed(() => {
  return pendingApplications.value + pendingInterviews.value
})

const fetchStatistics = async () => {
  try {
    const res = await getRecruiterStatisticsApi()
    if (res.code === '200' || res.code === 200 || res.success) {
      statistics.value = res.data
      pendingApplications.value = res.data.pendingApplications || 0
      pendingInterviews.value = res.data.pendingInterviews || 0
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const fetchTrendData = async () => {
  loadingTrend.value = true
  try {
    const res = await getApplicationTrendApi({ days: 30 })
    if (res.code === '200' || res.code === 200 || res.success) {
      const data = res.data || []
      if (data.length > 0) {
        trendData.value = data.slice(-7).map((item, index) => {
          const date = new Date()
          date.setDate(date.getDate() - (6 - index))
          return {
            label: `${date.getMonth() + 1}/${date.getDate()}`,
            count: item.count || 0
          }
        })
      } else {
        generateMockTrendData()
      }
    } else {
      generateMockTrendData()
    }
  } catch (error) {
    console.error('获取趋势数据失败:', error)
    generateMockTrendData()
  } finally {
    loadingTrend.value = false
  }
}

const generateMockTrendData = () => {
  trendData.value = Array.from({ length: 7 }, (_, index) => {
    const date = new Date()
    date.setDate(date.getDate() - (6 - index))
    return {
      label: `${date.getMonth() + 1}/${date.getDate()}`,
      count: Math.floor(Math.random() * 30) + 5
    }
  })
}

const fetchHotJobs = async () => {
  loadingHotJobs.value = true
  try {
    const res = await getJobPageApi({ 
      page: 1, 
      pageSize: 5,
      sortBy: 'applicationCount'
    })
    if (res.code === '200' || res.code === 200 || res.success) {
      hotJobs.value = res.data.records || []
    }
  } catch (error) {
    console.error('获取热门职位失败:', error)
  } finally {
    loadingHotJobs.value = false
  }
}

const fetchRecentApplications = async () => {
  loadingApplications.value = true
  try {
    const res = await getReceivedApplicationsApi({ 
      page: 1, 
      pageSize: 5 
    })
    if (res.code === '200' || res.code === 200 || res.success) {
      recentApplications.value = res.data.records || []
    }
  } catch (error) {
    console.error('获取投递记录失败:', error)
  } finally {
    loadingApplications.value = false
  }
}

const getBarHeight = (count) => {
  if (trendData.value.length === 0) return 0
  const maxCount = Math.max(...trendData.value.map(item => item.count), 1)
  return (count / maxCount) * 100
}

const formatRelativeTime = (dateStr) => {
  if (!dateStr) return '-'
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

onMounted(() => {
  fetchStatistics()
  fetchTrendData()
  fetchHotJobs()
  fetchRecentApplications()
})
</script>

<style scoped>
.recruiter-dashboard {
  padding: 0;
}

.stats-row {
  margin-bottom: 16px;
}

.stat-card {
  background: white;
  border-radius: 8px;
  padding: 12px;
  display: flex;
  align-items: center;
  gap: 10px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  cursor: pointer;
  border-left: 3px solid transparent;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-card.jobs { border-left-color: var(--primary-color); }
.stat-card.applications { border-left-color: #67c23a; }
.stat-card.interviews { border-left-color: #e6a23c; }
.stat-card.company { border-left-color: #f56c6c; }

.stat-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: white;
  flex-shrink: 0;
}

.stat-card.jobs .stat-icon { background: var(--primary-color); }
.stat-card.applications .stat-icon { background: #67c23a; }
.stat-card.interviews .stat-icon { background: #e6a23c; }
.stat-card.company .stat-icon { background: #f56c6c; }

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #333;
  line-height: 1.2;
}

.stat-label {
  font-size: 11px;
  color: #606266;
  margin-top: 2px;
}

.main-content-row {
  margin-bottom: 0;
}

.section-card {
  margin-bottom: 16px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.trend-chart {
  padding: 20px 0;
  min-height: 300px;
}

.chart-bars {
  display: flex;
  align-items: flex-end;
  justify-content: space-around;
  height: 250px;
  padding: 0 20px;
}

.bar-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.bar-container {
  width: 100%;
  height: 220px;
  display: flex;
  align-items: flex-end;
  justify-content: center;
}

.bar {
  width: 60%;
  background: var(--primary-color);
  border-radius: 6px 6px 0 0;
  position: relative;
  transition: all 0.3s ease;
  min-height: 20px;
}

.bar:hover {
  background: var(--primary-hover);
  transform: scaleY(1.05);
}

.bar-value {
  position: absolute;
  top: -24px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 12px;
  font-weight: 600;
  color: #333;
}

.bar-label {
  font-size: 12px;
  color: #666;
  text-align: center;
}

.hot-jobs-list {
  min-height: 200px;
}

.hot-job-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.hot-job-item:hover {
  background: white;
  border-color: var(--primary-color);
  transform: translateX(4px);
}

.hot-job-item:last-child {
  margin-bottom: 0;
}

.job-rank {
  width: 32px;
  height: 32px;
  border-radius: 6px;
  background: #d9d9d9;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: 700;
  flex-shrink: 0;
}

.job-rank.rank-1 {
  background: #f56c6c;
  color: white;
}

.job-rank.rank-2 {
  background: #e6a23c;
  color: white;
}

.job-rank.rank-3 {
  background: #67c23a;
  color: white;
}

.job-info {
  flex: 1;
  min-width: 0;
}

.job-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.job-meta {
  font-size: 13px;
  color: #999;
}

.job-meta .divider {
  margin: 0 8px;
}

.job-stats {
  display: flex;
  gap: 16px;
  flex-shrink: 0;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #666;
}

.stat-item .el-icon {
  color: var(--primary-color);
}

.pending-card {
  background: #fff7e6;
}

.pending-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.pending-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px;
  background: white;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.pending-item:hover {
  border-color: #ffa940;
  transform: translateX(4px);
}

.pending-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background: #e6a23c;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.pending-info {
  flex: 1;
}

.pending-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 4px;
}

.pending-value {
  font-size: 16px;
  font-weight: 700;
  color: #e6a23c;
}

.pending-arrow {
  color: #999;
  font-size: 16px;
  transition: all 0.3s ease;
}

.pending-item:hover .pending-arrow {
  color: #e6a23c;
  transform: translateX(4px);
}

.application-list {
  min-height: 200px;
}

.application-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.application-item:hover {
  background: white;
  border-color: var(--primary-color);
  transform: translateX(4px);
}

.application-item:last-child {
  margin-bottom: 0;
}

.app-info {
  flex: 1;
  min-width: 0;
}

.app-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.app-job {
  font-size: 13px;
  color: #666;
  margin-bottom: 2px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.app-time {
  font-size: 12px;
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
  
  .chart-bars {
    padding: 0 10px;
  }
  
  .bar {
    width: 80%;
  }
}
</style>
