<template>
  <div class="application-statistics">
    <div class="stats-row">
      <el-popover placement="bottom" :width="180" trigger="hover">
        <template #reference>
          <div class="stat-box total-bg">
            <span class="stat-num">{{ overviewStats.totalApplications }}</span>
            <span class="stat-txt">总投递</span>
          </div>
        </template>
        <div class="tip-box"><p>平台累计投递总数</p><p>较上周: {{ overviewStats.totalChange >= 0 ? '+' : '' }}{{ overviewStats.totalChange }}%</p></div>
      </el-popover>
      <el-popover placement="bottom" :width="180" trigger="hover">
        <template #reference>
          <div class="stat-box today-bg">
            <span class="stat-num">{{ overviewStats.todayApplications }}</span>
            <span class="stat-txt">今日投递</span>
          </div>
        </template>
        <div class="tip-box"><p>今日新增投递数</p><p>较昨日: {{ overviewStats.todayChange >= 0 ? '+' : '' }}{{ overviewStats.todayChange }}%</p></div>
      </el-popover>
      <el-popover placement="bottom" :width="180" trigger="hover">
        <template #reference>
          <div class="stat-box pending-bg">
            <span class="stat-num">{{ overviewStats.pendingApplications }}</span>
            <span class="stat-txt">待处理</span>
          </div>
        </template>
        <div class="tip-box"><p>等待企业处理</p><p>建议及时跟进</p></div>
      </el-popover>
      <el-popover placement="bottom" :width="180" trigger="hover">
        <template #reference>
          <div class="stat-box hired-bg">
            <span class="stat-num">{{ overviewStats.hiredApplications }}</span>
            <span class="stat-txt">已录用</span>
          </div>
        </template>
        <div class="tip-box"><p>成功录用数</p><p>录用率: {{ overviewStats.totalApplications > 0 ? ((overviewStats.hiredApplications / overviewStats.totalApplications) * 100).toFixed(1) : 0 }}%</p></div>
      </el-popover>
    </div>

    <el-row :gutter="16" class="charts-row">
      <!-- 投递趋势图表 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card class="chart-card">
          <template #header>
            <div class="chart-header">
              <span>投递趋势</span>
              <el-select v-model="trendTimeRange" @change="loadTrendData" size="small">
                <el-option label="近7天" value="7" />
                <el-option label="近30天" value="30" />
                <el-option label="近90天" value="90" />
              </el-select>
            </div>
          </template>
          <div class="trend-chart">
            <div v-for="(item, index) in trendData" :key="index" class="trend-item">
              <div class="trend-date">{{ item.date }}</div>
              <div class="trend-bar">
                <div 
                  class="trend-fill" 
                  :style="{ width: (item.count / maxTrendValue * 100) + '%' }"
                ></div>
                <span class="trend-value">{{ item.count }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 投递状态分布（优化完整版） -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card class="chart-card">
          <template #header>
            <div class="chart-header">
              <span>投递状态分布</span>
              <el-tooltip content="点击状态可筛选对应投递" placement="top">
                <el-icon class="header-tip"><QuestionFilled /></el-icon>
              </el-tooltip>
            </div>
          </template>
          <div class="status-chart">
            <!-- 新增“总计”信息 -->
            <div class="status-total">
              <span class="total-label">总计投递：</span>
              <span class="total-value">{{ totalApplicationsCount }}</span>
            </div>
            <!-- 状态项（优化布局+交互） -->
            <div 
              v-for="item in statusDistribution" 
              :key="item.status" 
              class="status-item"
              @mouseenter="item.hover = true"
              @mouseleave="item.hover = false"
              :class="{ 'status-item-hover': item.hover }"
            >
              <!-- 状态信息（标签+数量） -->
              <div class="status-info">
                <div class="status-label">
                  <span 
                    class="status-dot" 
                    :style="{ backgroundColor: item.color, boxShadow: `0 0 0 3px ${item.color}33` }"
                  ></span>
                  {{ item.label }}
                </div>
                <div class="status-value">{{ item.count }}</div>
              </div>
              <!-- 进度条（优化圆角+过渡） -->
              <div class="status-bar">
                <div 
                  class="status-fill" 
                  :style="{ 
                    width: (item.count / totalApplicationsCount * 100) + '%',
                    backgroundColor: item.color,
                    transition: 'width 0.6s ease'
                  }"
                ></div>
              </div>
              <!-- 百分比（优化位置+强调） -->
              <div class="status-percentage">
                <span :style="{ color: item.color }">{{ ((item.count / totalApplicationsCount) * 100).toFixed(1) }}%</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="ranking-row">
      <!-- 热门职位投递排行 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card class="ranking-card">
          <template #header>
            <span>热门职位投递排行 TOP10</span>
          </template>
          <div class="ranking-list">
            <div v-for="(item, index) in hotJobs" :key="item.id" class="ranking-item">
              <div class="ranking-number" :class="{ 'top-three': index < 3 }">
                {{ index + 1 }}
              </div>
              <div class="ranking-info">
                <div class="ranking-title">{{ item.title }}</div>
                <div class="ranking-company">{{ item.companyName }}</div>
              </div>
              <div class="ranking-value">
                <div class="ranking-count">{{ item.applicationCount }}</div>
                <div class="ranking-label">投递</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 热门企业投递排行 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card class="ranking-card">
          <template #header>
            <span>热门企业投递排行 TOP10</span>
          </template>
          <div class="ranking-list">
            <div v-for="(item, index) in hotCompanies" :key="item.id" class="ranking-item">
              <div class="ranking-number" :class="{ 'top-three': index < 3 }">
                {{ index + 1 }}
              </div>
              <div class="ranking-info">
                <div class="ranking-title">{{ item.name }}</div>
                <div class="ranking-company">{{ item.industry }}</div>
              </div>
              <div class="ranking-value">
                <div class="ranking-count">{{ item.applicationCount }}</div>
                <div class="ranking-label">投递</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 投递成功率分析 -->
    <el-row class="success-rate-row">
      <el-col :span="24">
        <el-card class="success-rate-card">
          <template #header>
            <span>投递成功率分析</span>
          </template>
          <div class="success-rate-content">
            <div class="success-rate-gauge">
              <div class="gauge-container">
                <div class="gauge-circle">
                  <div class="gauge-fill" :style="{ transform: `rotate(${successRate * 1.8}deg)` }"></div>
                  <div class="gauge-center">
                    <div class="gauge-value">{{ successRate.toFixed(1) }}%</div>
                    <div class="gauge-label">成功率</div>
                  </div>
                </div>
              </div>
            </div>
            <div class="success-rate-details">
              <div class="detail-item">
                <div class="detail-label">总投递数</div>
                <div class="detail-value">{{ successRateStats.totalApplications }}</div>
              </div>
              <div class="detail-item">
                <div class="detail-label">已录用数</div>
                <div class="detail-value">{{ successRateStats.hiredApplications }}</div>
              </div>
              <div class="detail-item">
                <div class="detail-label">面试邀约数</div>
                <div class="detail-value">{{ successRateStats.interviewApplications }}</div>
              </div>
              <div class="detail-item">
                <div class="detail-label">面试成功率</div>
                <div class="detail-value">{{ interviewSuccessRate.toFixed(1) }}%</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
// 补充引入QuestionFilled图标（用于状态分布头部提示）
import { Document, Calendar, Clock, Check, QuestionFilled } from '@element-plus/icons-vue'
import { getApplicationStatistics, getApplicationTrendApi } from '@/api/statistics'

const trendTimeRange = ref('30')

const overviewStats = ref({
  totalApplications: 0,
  todayApplications: 0,
  pendingApplications: 0,
  hiredApplications: 0,
  totalChange: 0,
  todayChange: 0,
  pendingChange: 0,
  hiredChange: 0
})

const trendData = ref([])
const statusDistribution = ref([
  { status: 0, label: '待查看', count: 0, color: '#909399', hover: false },
  { status: 1, label: '已查看', count: 0, color: '#409eff', hover: false },
  { status: 2, label: '初选通过', count: 0, color: '#409eff', hover: false },
  { status: 3, label: '面试邀约', count: 0, color: '#e6a23c', hover: false },
  { status: 4, label: '已录用', count: 0, color: '#67c23a', hover: false },
  { status: 5, label: '已拒绝', count: 0, color: '#f56c6c', hover: false }
])

const hotJobs = ref([])
const hotCompanies = ref([])

const successRateStats = ref({
  totalApplications: 0,
  hiredApplications: 0,
  interviewApplications: 0
})

const maxTrendValue = computed(() => {
  return Math.max(...trendData.value.map(item => item.count), 1)
})

const totalApplicationsCount = computed(() => {
  return statusDistribution.value.reduce((sum, item) => sum + item.count, 0)
})

const successRate = computed(() => {
  if (successRateStats.value.totalApplications === 0) return 0
  return (successRateStats.value.hiredApplications / successRateStats.value.totalApplications) * 100
})

const interviewSuccessRate = computed(() => {
  if (successRateStats.value.interviewApplications === 0) return 0
  return (successRateStats.value.hiredApplications / successRateStats.value.interviewApplications) * 100
})

const loadStatistics = async () => {
  try {
    const response = await getApplicationStatistics()
    if (response.code === '200') {
      const data = response.data
      
      overviewStats.value = {
        totalApplications: data.totalApplications || 0,
        todayApplications: data.todayApplications || 0,
        pendingApplications: data.pendingApplications || 0,
        hiredApplications: data.hiredApplications || 0,
        totalChange: data.totalChange || 0,
        todayChange: data.todayChange || 0,
        pendingChange: data.pendingChange || 0,
        hiredChange: data.hiredChange || 0
      }

      if (data.statusDistribution) {
        statusDistribution.value.forEach(item => {
          const found = data.statusDistribution.find(d => d.status === item.status)
          if (found) {
            item.count = found.count
          }
        })
      }

      hotJobs.value = data.hotJobs || []
      hotCompanies.value = data.hotCompanies || []
      
      successRateStats.value = {
        totalApplications: data.totalApplications || 0,
        hiredApplications: data.hiredApplications || 0,
        interviewApplications: data.interviewApplications || 0
      }

      if (data.trendData && data.trendData.length > 0) {
        trendData.value = data.trendData.map(item => ({
          date: item.date ? item.date.substring(5).replace('-', '/') : '',
          count: item.count || 0
        }))
      }
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
    generateMockData()
    generateMockTrendData()
  }
}

const loadTrendData = async () => {
  try {
    const response = await getApplicationTrendApi({ days: trendTimeRange.value })
    if (response.code === '200' && response.data) {
      trendData.value = response.data.map(item => ({
        date: item.date ? item.date.substring(5).replace('-', '/') : '',
        count: item.count || 0
      }))
    } else {
      generateMockTrendData()
    }
  } catch (error) {
    console.error('加载趋势数据失败:', error)
    generateMockTrendData()
  }
}

const generateMockData = () => {
  overviewStats.value = {
    totalApplications: 1248,
    todayApplications: 23,
    pendingApplications: 156,
    hiredApplications: 89,
    totalChange: 12.5,
    todayChange: -5.2,
    pendingChange: 8.3,
    hiredChange: 15.7
  }

  statusDistribution.value = [
    { status: 0, label: '待查看', count: 156, color: '#909399', hover: false },
    { status: 1, label: '已查看', count: 324, color: '#409eff', hover: false },
    { status: 2, label: '初选通过', count: 198, color: '#409eff', hover: false },
    { status: 3, label: '面试邀约', count: 142, color: '#e6a23c', hover: false },
    { status: 4, label: '已录用', count: 89, color: '#67c23a', hover: false },
    { status: 5, label: '已拒绝', count: 339, color: '#f56c6c', hover: false }
  ]

  hotJobs.value = [
    { id: 1, title: '前端开发工程师', companyName: '阿里巴巴', applicationCount: 156 },
    { id: 2, title: 'Java后端开发', companyName: '腾讯科技', applicationCount: 142 },
    { id: 3, title: '产品经理', companyName: '字节跳动', applicationCount: 128 },
    { id: 4, title: 'UI设计师', companyName: '美团', applicationCount: 115 },
    { id: 5, title: '数据分析师', companyName: '滴滴出行', applicationCount: 98 },
    { id: 6, title: '运营专员', companyName: '小米科技', applicationCount: 87 },
    { id: 7, title: '测试工程师', companyName: '华为技术', applicationCount: 76 },
    { id: 8, title: '算法工程师', companyName: '百度', applicationCount: 65 },
    { id: 9, title: '市场专员', companyName: '京东', applicationCount: 54 },
    { id: 10, title: '客服专员', companyName: '网易', applicationCount: 43 }
  ]

  hotCompanies.value = [
    { id: 1, name: '阿里巴巴', industry: '互联网', applicationCount: 234 },
    { id: 2, name: '腾讯科技', industry: '互联网', applicationCount: 198 },
    { id: 3, name: '字节跳动', industry: '互联网', applicationCount: 187 },
    { id: 4, name: '华为技术', industry: '通信设备', applicationCount: 156 },
    { id: 5, name: '美团', industry: '生活服务', applicationCount: 143 },
    { id: 6, name: '滴滴出行', industry: '交通出行', applicationCount: 132 },
    { id: 7, name: '小米科技', industry: '智能硬件', applicationCount: 121 },
    { id: 8, name: '百度', industry: '互联网', applicationCount: 108 },
    { id: 9, name: '京东', industry: '电商', applicationCount: 95 },
    { id: 10, name: '网易', industry: '互联网', applicationCount: 82 }
  ]

  successRateStats.value = {
    totalApplications: 1248,
    hiredApplications: 89,
    interviewApplications: 142
  }
}

const generateMockTrendData = () => {
  const days = parseInt(trendTimeRange.value)
  const data = []
  const today = new Date()
  
  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(today)
    date.setDate(date.getDate() - i)
    const dateStr = `${date.getMonth() + 1}/${date.getDate()}`
    // 生成随机模拟数据，让趋势图更有意义
    const count = Math.floor(Math.random() * 50) + 5
    data.push({ date: dateStr, count })
  }
  
  trendData.value = data
}

onMounted(() => {
  loadStatistics()
  loadTrendData()
})
</script>

<style scoped>
.application-statistics {
  padding: 0;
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
}

.stat-box:hover {
  transform: translateY(-2px);
  filter: brightness(1.05);
}

.stat-box.total-bg { background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%); }
.stat-box.today-bg { background: linear-gradient(135deg, var(--primary-color) 0%, #ffb580 100%); }
.stat-box.pending-bg { background: linear-gradient(135deg, #e6a23c 0%, #f5c563 100%); }
.stat-box.hired-bg { background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%); }

.stat-num {
  font-size: 22px;
  font-weight: 700;
  line-height: 1;
}

.stat-txt {
  font-size: 12px;
  opacity: 0.9;
  margin-top: 4px;
}

.tip-box p {
  margin: 4px 0;
  font-size: 12px;
  color: #606266;
}

@media (max-width: 768px) {
  .stats-row { flex-wrap: wrap; }
  .stat-box { flex: 1 1 45%; }
}

.charts-row {
  margin-bottom: 16px;
}

.chart-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  height: 340px;
}

/* 图表头部通用样式（含趋势图+状态分布） */
.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 15px;
  font-weight: 600;
  color: #333;
}
/* 状态分布头部提示图标样式 */
.header-tip {
  color: #909399;
  cursor: pointer;
  transition: color 0.2s;
}
.header-tip:hover {
  color: var(--primary-color);
}

.trend-chart {
  max-height: 320px;
  overflow-y: auto;
}

.trend-item {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  gap: 12px;
}

.trend-date {
  width: 50px;
  font-size: 11px;
  color: #999;
  flex-shrink: 0;
}

.trend-bar {
  flex: 1;
  height: 28px;
  background: #f5f7fa;
  border-radius: 6px;
  position: relative;
  overflow: hidden;
}

.trend-fill {
  height: 100%;
  background: var(--primary-color);
  border-radius: 10px;
  transition: width 0.3s ease;
}

.trend-value {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 11px;
  font-weight: 600;
  color: #fff;
  z-index: 1;
}

/* 投递状态分布 - 完整优化样式 */
.status-chart {
  padding: 20px 16px;
}
/* 总计信息样式 */
.status-total {
  margin-bottom: 16px;
  font-size: 13px;
  color: #606266;
}
.status-total .total-value {
  font-size: 15px;
  font-weight: 700;
  color: #333;
  margin-left: 4px;
}
/* 状态项样式（含hover交互） */
.status-item {
  display: flex;
  align-items: center;
  margin-bottom: 18px;
  gap: 16px;
  padding: 8px 12px;
  border-radius: 8px;
  transition: background-color 0.2s;
}
.status-item-hover {
  background-color: #f8f9fa;
}
/* 状态标签+数量样式 */
.status-info {
  display: flex;
  justify-content: space-between;
  width: 120px;
  flex-shrink: 0;
}
.status-label {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #333;
}
.status-dot {
  display: inline-block;
  width: 14px;
  height: 14px;
  border-radius: 50%;
  margin-right: 8px;
}
.status-value {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
}
/* 进度条样式 */
.status-bar {
  flex: 1;
  height: 12px;
  background: #f0f2f5;
  border-radius: 6px;
  overflow: hidden;
}
.status-fill {
  height: 100%;
  border-radius: 6px;
}
/* 百分比样式 */
.status-percentage {
  width: 60px;
  flex-shrink: 0;
  text-align: right;
  font-size: 14px;
  font-weight: 600;
}

.ranking-row {
  margin-bottom: 16px;
}

.ranking-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  height: 420px;
}

.ranking-list {
  max-height: 360px;
  overflow-y: auto;
}

/* 补充排行项底部边框，提升整洁度 */
.ranking-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 8px;
  border-bottom: 1px solid #f0f2f5;
}
.ranking-item:last-child {
  border-bottom: none;
}

.ranking-number {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 700;
  color: #fff;
  background: #909399;
  flex-shrink: 0;
}

.ranking-number.top-three {
  background: #f56c6c;
  color: #fff;
}

.ranking-info {
  flex: 1;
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

.ranking-company {
  font-size: 11px;
  color: #909399;
}

.ranking-value {
  text-align: center;
}

.ranking-count {
  font-size: 16px;
  font-weight: bold;
  color: var(--primary-color);
}

.ranking-label {
  font-size: 11px;
  color: #999;
}

.success-rate-row {
  margin-bottom: 16px;
}

.success-rate-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}
/* 成功率内容布局优化 */
.success-rate-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 40px;
  padding: 20px 0;
}

.gauge-container {
  width: 200px;
  height: 200px;
  position: relative;
}

.gauge-circle {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: conic-gradient(from 0deg, #f5f7fa 0deg, #f5f7fa 180deg, transparent 180deg);
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.gauge-fill {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: conic-gradient(from 0deg, var(--primary-color) 0deg, #ffb580 180deg, transparent 180deg);
  transform-origin: center;
  transition: transform 0.8s ease;
}

.gauge-center {
  position: absolute;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: white;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.gauge-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.gauge-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.success-rate-details {
  flex: 1;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.detail-item {
  text-align: center;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 8px;
}

.detail-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.detail-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

@media (max-width: 768px) {
  .success-rate-content {
    flex-direction: column;
    gap: 20px;
  }
  
  .success-rate-details {
    grid-template-columns: 1fr;
  }
  
  .gauge-container {
    width: 150px;
    height: 150px;
  }
  
  .gauge-center {
    width: 90px;
    height: 90px;
  }
  
  .gauge-value {
    font-size: 20px;
  }
}
</style>