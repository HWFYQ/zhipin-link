<template>
  <div class="my-applications">
    <el-row :gutter="16" class="stats-row">
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <el-popover
          placement="top"
          :width="200"
          trigger="hover"
          content="查看所有投递记录，包括各种状态的职位申请"
        >
          <template #reference>
            <div class="stat-card">
              <div class="stat-icon total">
                <el-icon><Files /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ statusCounts.all }}</div>
                <div class="stat-label">总投递</div>
              </div>
            </div>
          </template>
        </el-popover>
      </el-col>
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <el-popover
          placement="top"
          :width="200"
          trigger="hover"
          content="HR尚未查看的投递，耐心等待HR查看简历"
        >
          <template #reference>
            <div class="stat-card">
              <div class="stat-icon pending">
                <el-icon><Clock /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ statusCounts[0] }}</div>
                <div class="stat-label">待查看</div>
              </div>
            </div>
          </template>
        </el-popover>
      </el-col>
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <el-popover
          placement="top"
          :width="200"
          trigger="hover"
          content="收到的面试邀请，请及时确认面试时间"
        >
          <template #reference>
            <div class="stat-card">
              <div class="stat-icon interview">
                <el-icon><Calendar /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ statusCounts[3] }}</div>
                <div class="stat-label">面试邀约</div>
              </div>
            </div>
          </template>
        </el-popover>
      </el-col>
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <el-popover
          placement="top"
          :width="200"
          trigger="hover"
          content="通过初步筛选的职位，恭喜您离成功更近一步"
        >
          <template #reference>
            <div class="stat-card">
              <div class="stat-icon accepted">
                <el-icon><CircleCheck /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ statusCounts[2] }}</div>
                <div class="stat-label">已通过</div>
              </div>
            </div>
          </template>
        </el-popover>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :xs="24" :sm="24" :md="16" :lg="16">
        <el-card class="filter-card">
      <el-tabs v-model="activeStatus" @tab-change="handleStatusChange">
        <el-tab-pane label="全部" name="all">
          <template #label>
            <span class="tab-label">全部 <el-badge :value="statusCounts.all" :hidden="statusCounts.all === 0" /></span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="待查看" name="0">
          <template #label>
            <span class="tab-label">待查看 <el-badge :value="statusCounts[0]" :hidden="statusCounts[0] === 0" /></span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="已查看" name="1">
          <template #label>
            <span class="tab-label">已查看 <el-badge :value="statusCounts[1]" :hidden="statusCounts[1] === 0" /></span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="面试邀约" name="3">
          <template #label>
            <span class="tab-label">面试邀约 <el-badge :value="statusCounts[3]" :hidden="statusCounts[3] === 0" /></span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="已录用" name="4">
          <template #label>
            <span class="tab-label">已录用 <el-badge :value="statusCounts[4]" :hidden="statusCounts[4] === 0" /></span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="已拒绝" name="5">
          <template #label>
            <span class="tab-label">已拒绝 <el-badge :value="statusCounts[5]" :hidden="statusCounts[5] === 0" /></span>
          </template>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-card class="list-card">
      <div v-loading="loading" class="application-list">
        <div 
          v-for="app in applicationList" 
          :key="app.id" 
          class="application-item"
        >
          <div class="app-left">
            <img :src="app.companyLogo || 'https://via.placeholder.com/80'" class="company-logo" alt="company">
            <div class="app-info">
              <h3 class="job-title" @click="handleJobClick(app.jobId)">{{ app.jobTitle }}</h3>
              <p class="company-name" @click="handleCompanyClick(app.companyId)">{{ app.companyName }}</p>
              <div class="job-meta">
                <span>{{ app.location }}</span>
                <span class="divider">|</span>
                <span>{{ app.salaryMin }}-{{ app.salaryMax }}K</span>
              </div>
            </div>
          </div>

          <div class="app-middle">
            <div class="app-detail">
              <div class="detail-item">
                <el-icon><Clock /></el-icon>
                <span>投递时间：{{ formatDate(app.createTime) }}</span>
              </div>
              <div class="detail-item">
                <el-icon><Document /></el-icon>
                <span>使用简历：{{ app.resumeName }}</span>
              </div>
            </div>
          </div>

          <div class="app-right">
            <el-tag 
              :type="getStatusType(app.status)" 
              size="large"
              class="status-tag"
            >
              {{ getStatusText(app.status) }}
            </el-tag>
            
            <div class="app-actions">
              <el-button 
                v-if="app.status === 0" 
                text 
                type="danger"
                :icon="Delete"
                @click="handleWithdraw(app.id)"
              >
                撤回投递
              </el-button>
              
              <el-button 
                text 
                type="primary"
                :icon="View"
                @click="handleViewResume(app.resumeId)"
              >
                查看简历
              </el-button>
            </div>
          </div>
        </div>

        <el-empty 
          v-if="!loading && applicationList.length === 0" 
          description="暂无投递记录"
          :image-size="120"
        >
          <el-button type="primary" @click="router.push('/jobseeker/job-search')">
            去搜索职位
          </el-button>
        </el-empty>
      </div>

      <el-pagination
        v-if="total > 0"
        v-model:current-page="pageParams.page"
        v-model:page-size="pageParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 30, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
        class="pagination"
      />
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="24" :md="8" :lg="8">
        <el-card class="sidebar-card timeline-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">投递进度</span>
              <el-button text :icon="TrendCharts" @click="showTimelineDrawer = true">查看详情</el-button>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="(item, index) in recentTimeline"
              :key="index"
              :timestamp="item.time"
              placement="top"
              :type="item.type"
            >
              {{ item.content }}
            </el-timeline-item>
          </el-timeline>
        </el-card>

        <el-card class="sidebar-card quick-actions-card">
          <template #header>
            <span class="card-title">快捷操作</span>
          </template>
          <div class="quick-actions">
            <el-button type="primary" @click="router.push('/jobseeker/job-search')">继续投递</el-button>
            <el-button @click="router.push('/jobseeker/my-resumes')">管理简历</el-button>
            <el-button @click="router.push('/jobseeker/my-interviews')">面试安排</el-button>
          </div>
        </el-card>

        <el-card class="sidebar-card tips-card">
          <template #header>
            <span class="card-title">投递建议</span>
          </template>
          <div class="tips-content">
            <p>完善简历可以提高投递成功率</p>
            <p>建议在工作日上午投递</p>
            <p>主动跟进投递进度</p>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-drawer
      v-model="showTimelineDrawer"
      title="完整投递进度"
      size="50%"
      direction="rtl"
    >
      <el-timeline>
        <el-timeline-item
          v-for="(item, index) in fullTimeline"
          :key="index"
          :timestamp="item.time"
          placement="top"
          :type="item.type"
        >
          <h4>{{ item.title }}</h4>
          <p>{{ item.content }}</p>
        </el-timeline-item>
      </el-timeline>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Clock, Document, Delete, View, Files, Calendar, CircleCheck, TrendCharts } from '@element-plus/icons-vue'
import { getMyApplicationsApi, withdrawApplicationApi } from '@/api/application'

const router = useRouter()

const activeStatus = ref('all')
const loading = ref(false)
const applicationList = ref([])
const total = ref(0)

const pageParams = reactive({
  page: 1,
  pageSize: 10
})

const statusCounts = reactive({
  all: 0,
  0: 0,
  1: 0,
  2: 0,
  3: 0,
  4: 0,
  5: 0
})

const showTimelineDrawer = ref(false)

const recentTimeline = ref([
  { time: '今天 14:30', content: '投递了前端开发工程师职位', type: 'primary' },
  { time: '今天 10:20', content: '收到阿里巴巴面试邀约', type: 'primary' },
  { time: '昨天 16:45', content: '投递了Java后端开发职位', type: 'primary' },
  { time: '昨天 09:30', content: '简历被查看', type: 'info' }
])

const fullTimeline = ref([
  { time: '今天 14:30', title: '投递职位', content: '投递了前端开发工程师职位 - 腾讯', type: 'primary' },
  { time: '今天 10:20', title: '面试邀约', content: '收到阿里巴巴Java开发工程师面试邀约', type: 'primary' },
  { time: '昨天 16:45', title: '投递职位', content: '投递了Java后端开发职位 - 字节跳动', type: 'primary' },
  { time: '昨天 09:30', title: '简历被查看', content: '你的简历被腾讯HR查看', type: 'info' },
  { time: '3天前', title: '投递职位', content: '投递了产品经理职位 - 网易', type: 'primary' },
  { time: '5天前', title: '简历被查看', content: '你的简历被字节跳动HR查看', type: 'info' },
  { time: '1周前', title: '投递职位', content: '投递了UI设计师职位 - 美团', type: 'primary' }
])

const fetchApplications = async () => {
  loading.value = true
  try {
    const params = {
      ...pageParams,
      status: activeStatus.value === 'all' ? null : Number(activeStatus.value)
    }
    
    const res = await getMyApplicationsApi(params)
    if (res.code === '200' || res.code === 200 || res.success) {
      applicationList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取投递记录失败:', error)
    ElMessage.error('获取投递记录失败')
  } finally {
    loading.value = false
  }
}

const fetchStatusCounts = async () => {
  try {
    const statusList = [0, 1, 2, 3, 4, 5]

    const allRes = await getMyApplicationsApi({ page: 1, pageSize: 1 })
    statusCounts.all = allRes.data?.total || 0

    for (const status of statusList) {
      const res = await getMyApplicationsApi({ status, page: 1, pageSize: 1 })
      statusCounts[status] = res.data?.total || 0
    }
  } catch (error) {
    console.error('获取状态统计失败:', error)
  }
}

const handleStatusChange = () => {
  pageParams.page = 1
  fetchApplications()
}

const handlePageChange = (page) => {
  pageParams.page = page
  fetchApplications()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const handleSizeChange = (size) => {
  pageParams.pageSize = size
  pageParams.page = 1
  fetchApplications()
}

const handleWithdraw = (id) => {
  ElMessageBox.confirm(
    '确定要撤回该投递吗？撤回后将无法恢复',
    '撤回投递',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const res = await withdrawApplicationApi(id)
      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success('撤回成功')
        fetchApplications()
        fetchStatusCounts()
      } else {
        ElMessage.error(res.message || '撤回失败')
      }
    } catch (error) {
      console.error('撤回失败:', error)
      ElMessage.error('撤回失败')
    }
  }).catch(() => {})
}

const handleViewResume = (resumeId) => {
  router.push(`/jobseeker/my-resumes?id=${resumeId}`)
}

const handleJobClick = (jobId) => {
  router.push(`/job/${jobId}`)
}

const handleCompanyClick = (companyId) => {
  router.push(`/company/${companyId}`)
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = (date.getMonth() + 1).toString().padStart(2, '0')
  const day = date.getDate().toString().padStart(2, '0')
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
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
  fetchApplications()
  fetchStatusCounts()
})
</script>

<style scoped>
.my-applications {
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
  height: 100%;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  color: white;
  flex-shrink: 0;
}

.stat-icon.total { background: var(--primary-color); }
.stat-icon.pending { background: #e6a23c; }
.stat-icon.interview { background: var(--primary-color); }
.stat-icon.accepted { background: var(--primary-color); }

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
  color: #666;
  margin-top: 2px;
}

.sidebar-card {
  margin-bottom: 16px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.quick-actions .el-button {
  width: 100%;
}

.tips-content {
  font-size: 13px;
  color: #666;
  line-height: 1.8;
}

.tips-content p {
  margin: 0 0 8px 0;
  padding-left: 12px;
  position: relative;
}

.tips-content p::before {
  content: '';
  position: absolute;
  left: 0;
  top: 8px;
  width: 4px;
  height: 4px;
  background: var(--primary-color);
  border-radius: 50%;
}

.filter-card {
  margin-bottom: 16px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.filter-card :deep(.el-card__body) {
  padding: 0;
}

.filter-card :deep(.el-tabs__header) {
  margin: 0;
  padding: 0 20px;
}

.filter-card :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
}

.tab-label {
  display: flex;
  align-items: center;
  gap: 8px;
}

.list-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.application-list {
  min-height: 400px;
}

.application-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 10px;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.application-item:hover {
  background: white;
  border-color: var(--primary-color);
  box-shadow: 0 4px 12px rgba(255, 106, 0, 0.15);
  transform: translateY(-2px);
}

.application-item:last-child {
  margin-bottom: 0;
}

.app-left {
  display: flex;
  align-items: center;
  gap: 16px;
  flex: 1;
  min-width: 0;
}

.company-logo {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.app-info {
  flex: 1;
  min-width: 0;
}

.job-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 6px 0;
  cursor: pointer;
  transition: color 0.3s ease;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.job-title:hover {
  color: var(--primary-color);
}

.company-name {
  font-size: 14px;
  color: #666;
  margin: 0 0 6px 0;
  cursor: pointer;
  transition: color 0.3s ease;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.company-name:hover {
  color: var(--primary-color);
}

.job-meta {
  font-size: 14px;
  color: #999;
}

.job-meta .divider {
  margin: 0 8px;
}

.app-middle {
  flex: 1;
  min-width: 0;
}

.app-detail {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #666;
}

.detail-item .el-icon {
  color: var(--primary-color);
  font-size: 16px;
}

.app-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 12px;
  flex-shrink: 0;
}

.status-tag {
  font-size: 14px;
  font-weight: 600;
  padding: 8px 16px;
}

.app-actions {
  display: flex;
  gap: 8px;
}

.pagination {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

@media (max-width: 1200px) {
  .application-item {
    flex-wrap: wrap;
  }
  
  .app-left {
    flex: 0 0 100%;
  }
  
  .app-middle {
    flex: 0 0 60%;
  }
  
  .app-right {
    flex: 0 0 35%;
  }
}

@media (max-width: 768px) {
  .filter-card :deep(.el-tabs__header) {
    padding: 0 12px;
  }
  
  .filter-card :deep(.el-tabs__item) {
    padding: 0 12px;
    font-size: 14px;
  }
  
  .application-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
    padding: 16px;
  }
  
  .app-left {
    width: 100%;
  }
  
  .company-logo {
    width: 60px;
    height: 60px;
  }
  
  .job-title {
    font-size: 16px;
  }
  
  .app-middle {
    width: 100%;
  }
  
  .app-right {
    width: 100%;
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
  }
  
  .app-actions {
    flex-direction: column;
    align-items: flex-end;
  }
  
  .pagination {
    overflow-x: auto;
  }
}
</style>
