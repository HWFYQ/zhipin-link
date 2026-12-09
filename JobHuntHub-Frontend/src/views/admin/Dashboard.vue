<template>
  <div class="admin-dashboard">
    <el-row :gutter="16" class="welcome-row">
      <el-col :span="24">
        <div class="welcome-banner">
          <div class="welcome-content">
            <h2>智聘Link 招聘管理平台</h2>
            <p>高效管理，精准匹配，助力企业与人才双向奔赴</p>
          </div>
          <div class="welcome-stats">
            <el-popover placement="bottom" :width="200" trigger="hover">
              <template #reference>
                <div class="welcome-stat-item">
                  <span class="stat-num">{{ statistics.userCount || 0 }}</span>
                  <span class="stat-text">注册用户</span>
                </div>
              </template>
              <div class="popover-content">
                <p>求职者: {{ statistics.jobseekerCount || 0 }}</p>
                <p>招聘者: {{ statistics.recruiterCount || 0 }}</p>
                <p>管理员: {{ statistics.adminCount || 0 }}</p>
              </div>
            </el-popover>
            <el-popover placement="bottom" :width="200" trigger="hover">
              <template #reference>
                <div class="welcome-stat-item">
                  <span class="stat-num">{{ statistics.companyCount || 0 }}</span>
                  <span class="stat-text">入驻企业</span>
                </div>
              </template>
              <div class="popover-content">
                <p>已认证: {{ statistics.certifiedCompanyCount || 0 }}</p>
                <p>待审核: {{ pendingCertifications }}</p>
              </div>
            </el-popover>
            <el-popover placement="bottom" :width="200" trigger="hover">
              <template #reference>
                <div class="welcome-stat-item">
                  <span class="stat-num">{{ statistics.jobCount || 0 }}</span>
                  <span class="stat-text">在线职位</span>
                </div>
              </template>
              <div class="popover-content">
                <p>招聘中: {{ statistics.activeJobCount || 0 }}</p>
                <p>已关闭: {{ statistics.closedJobCount || 0 }}</p>
              </div>
            </el-popover>
          </div>
        </div>
      </el-col>
    </el-row>

    <div class="stats-row">
      <el-popover placement="bottom" :width="200" trigger="hover">
        <template #reference>
          <div class="stat-box user-bg" @click="handleNavigate('/admin/users')">
            <span class="stat-num">{{ statistics.userCount || 0 }}</span>
            <span class="stat-txt">总用户</span>
            <span class="stat-badge">+{{ statistics.newUsersToday || 0 }}</span>
          </div>
        </template>
        <div class="pop-detail">
          <p><span>本周新增</span><span>{{ statistics.weekNewUsers || 0 }}</span></p>
          <p><span>活跃用户</span><span>{{ statistics.activeUsers || 0 }}</span></p>
        </div>
      </el-popover>
      <el-popover placement="bottom" :width="200" trigger="hover">
        <template #reference>
          <div class="stat-box company-bg" @click="handleNavigate('/admin/companies')">
            <span class="stat-num">{{ statistics.companyCount || 0 }}</span>
            <span class="stat-txt">企业数</span>
            <span class="stat-badge">+{{ statistics.newCompaniesToday || 0 }}</span>
          </div>
        </template>
        <div class="pop-detail">
          <p><span>已认证</span><span>{{ statistics.certifiedCompanyCount || 0 }}</span></p>
          <p><span>待审核</span><span class="warn">{{ pendingCertifications }}</span></p>
        </div>
      </el-popover>
      <el-popover placement="bottom" :width="200" trigger="hover">
        <template #reference>
          <div class="stat-box job-bg" @click="handleNavigate('/admin/job-audit')">
            <span class="stat-num">{{ statistics.jobCount || 0 }}</span>
            <span class="stat-txt">职位数</span>
            <span class="stat-badge">+{{ statistics.newJobsToday || 0 }}</span>
          </div>
        </template>
        <div class="pop-detail">
          <p><span>招聘中</span><span>{{ statistics.activeJobCount || 0 }}</span></p>
          <p><span>已暂停</span><span>{{ statistics.pausedJobCount || 0 }}</span></p>
        </div>
      </el-popover>
      <el-popover placement="bottom" :width="200" trigger="hover">
        <template #reference>
          <div class="stat-box app-bg" @click="handleNavigate('/admin/application-statistics')">
            <span class="stat-num">{{ statistics.applicationCount || 0 }}</span>
            <span class="stat-txt">投递数</span>
            <span class="stat-badge">+{{ statistics.newApplicationsToday || 0 }}</span>
          </div>
        </template>
        <div class="pop-detail">
          <p><span>待处理</span><span class="warn">{{ statistics.pendingApplications || 0 }}</span></p>
          <p><span>已录用</span><span class="ok">{{ statistics.hiredApplications || 0 }}</span></p>
        </div>
      </el-popover>
    </div>

    <el-row :gutter="16" class="content-row">
      <el-col :xs="24" :sm="24" :md="16" :lg="16">
        <el-row :gutter="16">
          <el-col :span="24">
            <el-card class="trend-card">
              <template #header>
                <div class="card-header">
                  <span class="card-title">数据趋势</span>
                  <el-radio-group v-model="trendType" size="small">
                    <el-radio-button label="user">用户</el-radio-button>
                    <el-radio-button label="application">投递</el-radio-button>
                  </el-radio-group>
                </div>
              </template>
              <div class="trend-chart">
                <div v-for="(item, index) in currentTrendData" :key="index" class="trend-item">
                  <div class="trend-label">{{ item.date }}</div>
                  <div class="trend-bar-container">
                    <div
                      class="trend-bar"
                      :style="{
                        width: getBarWidth(item.count, currentTrendData) + '%',
                        background: trendType === 'user' ? '#409eff' : '#79bbff'
                      }"
                    >
                      <span class="trend-value">{{ item.count }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="16" class="ranking-row">
          <el-col :xs="24" :sm="12" :md="12" :lg="12">
            <el-card class="ranking-card">
              <template #header>
                <div class="card-header">
                  <span class="card-title">热门职位</span>
                  <el-link type="primary" :underline="false" @click="handleNavigate('/admin/job-audit')">更多</el-link>
                </div>
              </template>
              <div class="ranking-list">
                <div
                  v-for="(job, index) in hotJobs.slice(0, 5)"
                  :key="job.id"
                  class="ranking-item"
                >
                  <div class="ranking-index" :class="'rank-' + (index + 1)">{{ index + 1 }}</div>
                  <div class="ranking-info">
                    <div class="ranking-title">{{ job.title }}</div>
                    <div class="ranking-subtitle">{{ job.companyName }}</div>
                  </div>
                  <div class="ranking-count">{{ job.applicationCount }}</div>
                </div>
              </div>
            </el-card>
          </el-col>

          <el-col :xs="24" :sm="12" :md="12" :lg="12">
            <el-card class="ranking-card">
              <template #header>
                <div class="card-header">
                  <span class="card-title">热门企业</span>
                  <el-link type="primary" :underline="false" @click="handleNavigate('/admin/companies')">更多</el-link>
                </div>
              </template>
              <div class="ranking-list">
                <div
                  v-for="(company, index) in hotCompanies.slice(0, 5)"
                  :key="company.id"
                  class="ranking-item"
                >
                  <div class="ranking-index" :class="'rank-' + (index + 1)">{{ index + 1 }}</div>
                  <div class="ranking-info">
                    <div class="ranking-title">{{ company.name }}</div>
                    <div class="ranking-subtitle">{{ company.industry }}</div>
                  </div>
                  <div class="ranking-count">{{ company.jobCount }}</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-col>

      <el-col :xs="24" :sm="24" :md="8" :lg="8">
        <el-card class="notice-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">待办事项</span>
              <el-badge :value="todoCount" :max="99" />
            </div>
          </template>
          <div class="todo-list">
            <div class="todo-item" @click="handleNavigate('/admin/companies')">
              <div class="todo-icon" style="background: #e6a23c">
                <el-icon><Warning /></el-icon>
              </div>
              <div class="todo-info">
                <div class="todo-title">企业认证审核</div>
                <div class="todo-count">{{ pendingCertifications }} 条待处理</div>
              </div>
              <el-icon class="todo-arrow"><ArrowRight /></el-icon>
            </div>
            <div class="todo-item" @click="handleNavigate('/admin/job-audit')">
              <div class="todo-icon" style="background: #409eff">
                <el-icon><DocumentChecked /></el-icon>
              </div>
              <div class="todo-info">
                <div class="todo-title">职位审核</div>
                <div class="todo-count">{{ pendingJobs }} 条待处理</div>
              </div>
              <el-icon class="todo-arrow"><ArrowRight /></el-icon>
            </div>
          </div>
        </el-card>

        <el-card class="notice-card quick-actions">
          <template #header>
            <span class="card-title">快捷操作</span>
          </template>
          <div class="action-grid">
            <div class="action-item" @click="handleNavigate('/admin/users')">
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </div>
            <div class="action-item" @click="handleNavigate('/admin/companies')">
              <el-icon><OfficeBuilding /></el-icon>
              <span>企业管理</span>
            </div>
            <div class="action-item" @click="handleNavigate('/admin/job-audit')">
              <el-icon><Suitcase /></el-icon>
              <span>职位审核</span>
            </div>
            <div class="action-item" @click="handleNavigate('/admin/application-statistics')">
              <el-icon><DataAnalysis /></el-icon>
              <span>数据统计</span>
            </div>
          </div>
        </el-card>

        <el-card class="notice-card system-info">
          <template #header>
            <span class="card-title">系统信息</span>
          </template>
          <div class="info-list">
            <div class="info-item">
              <span class="info-label">系统版本</span>
              <span class="info-value">v1.0.0</span>
            </div>
            <div class="info-item">
              <span class="info-label">运行时间</span>
              <span class="info-value">{{ systemUptime }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">在线用户</span>
              <span class="info-value">{{ statistics.onlineUsers || 0 }}</span>
            </div>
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
  User,
  OfficeBuilding,
  Suitcase,
  Document,
  Warning,
  DocumentChecked,
  ArrowRight,
  DataAnalysis
} from '@element-plus/icons-vue'
import {
  getApplicationTrendApi,
  getHotJobsStatisticsApi,
  getHotCompaniesApi
} from '@/api/statistics'
import { getDashboardApi } from '@/api/user'

const router = useRouter()

const statistics = ref({
  userCount: 0,
  jobseekerCount: 0,
  recruiterCount: 0,
  adminCount: 0,
  newUsersToday: 0,
  weekNewUsers: 0,
  activeUsers: 0,
  companyCount: 0,
  certifiedCompanyCount: 0,
  newCompaniesToday: 0,
  jobCount: 0,
  activeJobCount: 0,
  pausedJobCount: 0,
  closedJobCount: 0,
  newJobsToday: 0,
  applicationCount: 0,
  pendingApplications: 0,
  hiredApplications: 0,
  newApplicationsToday: 0,
  interviewCount: 0,
  resumeCount: 0,
  onlineUsers: 0
})

const trendType = ref('user')
const userTrendData = ref([])
const applicationTrendData = ref([])
const hotJobs = ref([])
const hotCompanies = ref([])
const pendingCertifications = ref(0)
const pendingJobs = ref(0)
const systemUptime = ref('0天')

const currentTrendData = computed(() => {
  return trendType.value === 'user' ? userTrendData.value : applicationTrendData.value
})

const todoCount = computed(() => {
  return pendingCertifications.value + pendingJobs.value
})

const fetchStatistics = async () => {
  try {
    const res = await getDashboardApi()
    if (res.code === '200' || res.code === 200 || res.success) {
      const data = res.data || {}
      statistics.value = {
        userCount: data.userCount || data.totalUsers || 0,
        jobseekerCount: data.jobseekerCount || 0,
        recruiterCount: data.recruiterCount || 0,
        adminCount: data.adminCount || 0,
        newUsersToday: data.newUsersToday || 0,
        weekNewUsers: data.weekNewUsers || 0,
        activeUsers: data.activeUsers || 0,
        companyCount: data.companyCount || 0,
        certifiedCompanyCount: data.certifiedCompanyCount || 0,
        newCompaniesToday: data.newCompaniesToday || 0,
        jobCount: data.jobCount || 0,
        activeJobCount: data.activeJobCount || 0,
        pausedJobCount: data.pausedJobCount || 0,
        closedJobCount: data.closedJobCount || 0,
        newJobsToday: data.newJobsToday || 0,
        applicationCount: data.applicationCount || 0,
        pendingApplications: data.pendingApplications || 0,
        hiredApplications: data.hiredApplications || 0,
        newApplicationsToday: data.newApplicationsToday || 0,
        interviewCount: data.interviewCount || 0,
        resumeCount: data.resumeCount || 0,
        onlineUsers: data.onlineUsers || 0
      }

      pendingCertifications.value = data.pendingCertifications || 0
      pendingJobs.value = data.pendingJobs || 0
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const fetchTrendData = async () => {
  try {
    const res = await getApplicationTrendApi({ days: 30 })
    if (res.code === '200' || res.code === 200 || res.success) {
      const data = res.data || []

      if (data.length > 0) {
        applicationTrendData.value = data.slice(-7).map(item => ({
          date: formatDate(item.date),
          count: item.count || 0
        }))

        userTrendData.value = applicationTrendData.value.map(item => ({ ...item, count: 0 }))
      } else {
        generateMockTrendData()
      }
    } else {
      generateMockTrendData()
    }
  } catch (error) {
    console.error('获取趋势数据失败:', error)
    generateMockTrendData()
  }
}

const fetchHotJobs = async () => {
  try {
    const res = await getHotJobsStatisticsApi({ limit: 10 })
    if (res.code === '200' || res.code === 200 || res.success) {
      hotJobs.value = (res.data || []).map(item => ({
        id: item.jobId,
        title: item.jobTitle,
        companyName: item.companyName,
        applicationCount: item.applicationCount || 0
      }))
    }
  } catch (error) {
    console.error('获取热门职位失败:', error)
  }
}

const fetchHotCompanies = async () => {
  try {
    const res = await getHotCompaniesApi({ limit: 10 })
    if (res.code === '200' || res.code === 200 || res.success) {
      hotCompanies.value = (res.data || []).map(item => ({
        id: item.companyId,
        name: item.companyName,
        industry: item.industry,
        jobCount: item.jobCount || 0,
        applicationCount: item.applicationCount || 0
      }))
    }
  } catch (error) {
    console.error('获取热门企业失败:', error)
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${month}-${day}`
}

const getBarWidth = (value, data) => {
  if (!data || data.length === 0) return 0
  const max = Math.max(...data.map(item => item.count))
  if (max === 0) return 0
  return Math.max((value / max) * 100, 5)
}

const handleNavigate = (path) => {
  router.push(path)
}


const generateMockTrendData = () => {
  const today = new Date()
  userTrendData.value = Array.from({ length: 7 }, (_, i) => {
    const date = new Date(today)
    date.setDate(date.getDate() - (6 - i))
    return {
      date: formatDate(date.toISOString()),
      count: 0
    }
  })

  applicationTrendData.value = Array.from({ length: 7 }, (_, i) => {
    const date = new Date(today)
    date.setDate(date.getDate() - (6 - i))
    return {
      date: formatDate(date.toISOString()),
      count: 0
    }
  })
}

const calculateUptime = () => {
  systemUptime.value = '运行中'
}

onMounted(() => {
  fetchStatistics()
  fetchTrendData()
  fetchHotJobs()
  fetchHotCompanies()
  calculateUptime()
})
</script>

<style scoped>
.admin-dashboard {
  padding: 0;
}

.welcome-row {
  margin-bottom: 16px;
}

.welcome-banner {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  border-radius: 12px;
  padding: 24px 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #fff;
  box-shadow: 0 4px 12px rgba(255, 106, 0, 0.3);
}

.welcome-content h2 {
  margin: 0 0 8px 0;
  font-size: 22px;
  font-weight: 600;
}

.welcome-content p {
  margin: 0;
  font-size: 14px;
  opacity: 0.9;
}

.welcome-stats {
  display: flex;
  gap: 32px;
}

.welcome-stat-item {
  text-align: center;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.welcome-stat-item:hover {
  background: rgba(255, 255, 255, 0.15);
}

.welcome-stat-item .stat-num {
  display: block;
  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;
}

.welcome-stat-item .stat-text {
  font-size: 13px;
  opacity: 0.9;
}

.popover-content p {
  margin: 6px 0;
  font-size: 13px;
  color: #606266;
}

.popover-detail {
  padding: 4px 0;
}

.popover-row {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  font-size: 13px;
  border-bottom: 1px solid #f0f0f0;
}

.popover-row:last-child {
  border-bottom: none;
}

.popover-row .warning {
  color: #e6a23c;
  font-weight: 600;
}

.popover-row .success {
  color: var(--primary-color);
  font-weight: 600;
}

.stats-row {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.stat-box {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 14px 12px;
  border-radius: 8px;
  color: #fff;
  cursor: pointer;
  transition: all 0.2s ease;
  position: relative;
}

.stat-box:hover {
  transform: translateY(-2px);
  filter: brightness(1.05);
}

.stat-box.user-bg { background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%); }
.stat-box.company-bg { background: linear-gradient(135deg, var(--primary-color) 0%, #ffb580 100%); }
.stat-box.job-bg { background: linear-gradient(135deg, #e6a23c 0%, #f5c563 100%); }
.stat-box.app-bg { background: linear-gradient(135deg, #909399 0%, #b3b8bd 100%); }

.stat-box .stat-num {
  font-size: 22px;
  font-weight: 700;
  line-height: 1;
  color: #fff;
}

.stat-box .stat-txt {
  font-size: 12px;
  opacity: 0.9;
  margin-top: 4px;
}

.stat-box .stat-badge {
  position: absolute;
  top: 6px;
  right: 6px;
  font-size: 10px;
  background: rgba(255,255,255,0.25);
  padding: 2px 6px;
  border-radius: 10px;
}

@media (max-width: 768px) {
  .stats-row { flex-wrap: wrap; }
  .stat-box { flex: 1 1 45%; }
}

.stat-badge {
  position: absolute;
  top: 6px;
  right: 8px;
  font-size: 10px;
  padding: 1px 4px;
  border-radius: 4px;
  font-weight: 500;
}

.stat-badge.positive {
  color: var(--primary-color);
  background: rgba(255, 106, 0, 0.1);
}

.pop-detail p {
  display: flex;
  justify-content: space-between;
  margin: 4px 0;
  font-size: 12px;
  color: #606266;
}

.pop-detail .warn { color: #e6a23c; font-weight: 600; }
.pop-detail .ok { color: var(--primary-color); font-weight: 600; }

@media (max-width: 576px) {
  .stats-grid { max-width: 100%; }
}

.content-row {
  margin-bottom: 16px;
}

.trend-card {
  margin-bottom: 12px;
  border-radius: 10px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.trend-chart {
  display: flex;
  flex-direction: column;
  gap: 10px;
  min-height: 220px;
  padding: 8px 0;
}

.trend-item {
  display: flex;
  align-items: center;
  gap: 10px;
}

.trend-label {
  width: 45px;
  font-size: 11px;
  color: #999;
  flex-shrink: 0;
}

.trend-bar-container {
  flex: 1;
  height: 28px;
  background: #f5f7fa;
  border-radius: 6px;
  overflow: hidden;
}

.trend-bar {
  height: 100%;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding-right: 8px;
  transition: all 0.5s ease;
}

.trend-value {
  font-size: 11px;
  font-weight: 600;
  color: #fff;
}

.ranking-row {
  margin-bottom: 0;
}

.ranking-card {
  border-radius: 10px;
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 280px;
  overflow-y: auto;
}

.ranking-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.ranking-item:hover {
  background: #e9ecef;
  transform: translateX(3px);
}

.ranking-index {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 700;
  color: #fff;
  flex-shrink: 0;
}

.ranking-index.rank-1 { background: #f56c6c; }
.ranking-index.rank-2 { background: #e6a23c; }
.ranking-index.rank-3 { background: var(--primary-color); }
.ranking-index:not(.rank-1):not(.rank-2):not(.rank-3) {
  background: #909399;
}

.ranking-info {
  flex: 1;
  min-width: 0;
}

.ranking-title {
  font-size: 13px;
  font-weight: 500;
  color: #333;
  margin-bottom: 3px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ranking-subtitle {
  font-size: 11px;
  color: #999;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ranking-count {
  font-size: 18px;
  font-weight: 700;
  color: var(--primary-color);
  flex-shrink: 0;
}

.notice-card {
  margin-bottom: 12px;
  border-radius: 10px;
}

.todo-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.todo-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.todo-item:hover {
  background: #e9ecef;
  transform: translateX(3px);
}

.todo-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: #fff;
  flex-shrink: 0;
}

.todo-info {
  flex: 1;
  min-width: 0;
}

.todo-title {
  font-size: 13px;
  font-weight: 500;
  color: #333;
  margin-bottom: 3px;
}

.todo-count {
  font-size: 11px;
  color: #909399;
}

.todo-arrow {
  font-size: 16px;
  color: #c0c4cc;
  transition: all 0.3s ease;
}

.todo-item:hover .todo-arrow {
  color: var(--primary-color);
  transform: translateX(3px);
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  gap: 6px;
}

.action-item:hover {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  color: #fff;
  transform: translateY(-2px);
}

.action-item .el-icon {
  font-size: 24px;
}

.action-item span {
  font-size: 12px;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  font-size: 12px;
  color: #909399;
}

.info-value {
  font-size: 13px;
  font-weight: 600;
  color: #333;
}

@media (max-width: 992px) {
  .welcome-banner {
    padding: 20px 24px;
  }

  .welcome-stats {
    gap: 20px;
  }

  .welcome-stat-item .stat-num {
    font-size: 24px;
  }
}

@media (max-width: 768px) {
  .welcome-banner {
    flex-direction: column;
    text-align: center;
    padding: 20px;
  }

  .welcome-stats {
    margin-top: 16px;
    flex-wrap: wrap;
    justify-content: center;
  }

  .stat-card {
    height: auto;
  }

  .trend-chart {
    min-height: 180px;
  }
}
</style>
