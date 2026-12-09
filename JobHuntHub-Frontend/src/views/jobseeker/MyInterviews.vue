<template>
  <div class="my-interviews">
    <el-row :gutter="16" class="stats-row">
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <el-popover
          placement="top"
          :width="200"
          trigger="hover"
          content="所有面试安排的总数，包括待确认、已确认、已完成等"
        >
          <template #reference>
            <div class="stat-card">
              <div class="stat-icon total">
                <el-icon><Calendar /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ statusCounts.all }}</div>
                <div class="stat-label">总面试</div>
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
          content="等待您确认的面试邀请，请及时回复"
        >
          <template #reference>
            <div class="stat-card">
              <div class="stat-icon pending">
                <el-icon><Clock /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ statusCounts.pending }}</div>
                <div class="stat-label">待确认</div>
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
          content="已确认参加的面试，请提前做好准备"
        >
          <template #reference>
            <div class="stat-card">
              <div class="stat-icon confirmed">
                <el-icon><Check /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ statusCounts.confirmed }}</div>
                <div class="stat-label">已确认</div>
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
          content="已经完成的面试，耐心等待结果通知"
        >
          <template #reference>
            <div class="stat-card">
              <div class="stat-icon completed">
                <el-icon><CircleCheck /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ statusCounts.completed }}</div>
                <div class="stat-label">已完成</div>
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
        <el-tab-pane label="待确认" name="pending">
          <template #label>
            <span class="tab-label">待确认 <el-badge :value="statusCounts.pending" :hidden="statusCounts.pending === 0" /></span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="已确认" name="confirmed">
          <template #label>
            <span class="tab-label">已确认 <el-badge :value="statusCounts.confirmed" :hidden="statusCounts.confirmed === 0" /></span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="已完成" name="completed">
          <template #label>
            <span class="tab-label">已完成 <el-badge :value="statusCounts.completed" :hidden="statusCounts.completed === 0" /></span>
          </template>
        </el-tab-pane>
        <el-tab-pane label="已取消" name="cancelled">
          <template #label>
            <span class="tab-label">已取消 <el-badge :value="statusCounts.cancelled" :hidden="statusCounts.cancelled === 0" /></span>
          </template>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <el-card class="list-card">
      <div v-loading="loading" class="interview-list">
        <div 
          v-for="interview in interviewList" 
          :key="interview.id" 
          :class="[
            'interview-item', 
            { 'is-pending': interview.status === 0 },
            { 'is-urgent': isUrgent(interview.interviewTime) && interview.status !== 3 && interview.status !== 2 }
          ]"
          @click="handleViewDetail(interview)"
        >
          <div class="item-left">
            <img :src="formatCompanyLogo(interview.companyLogo)" class="company-logo" alt="company">
            <div class="interview-info">
              <h3 class="job-title" @click.stop="handleJobClick(interview.jobId)">{{ interview.jobTitle }}</h3>
              <p class="company-name" @click.stop="handleCompanyClick(interview.companyId)">{{ interview.companyName }}</p>
              <div class="job-meta">
                <span>{{ interview.jobLocation }}</span>
              </div>
            </div>
          </div>

          <div class="item-middle">
            <div class="interview-detail">
              <div class="detail-item time-item">
                <el-icon><Clock /></el-icon>
                <div>
                  <div class="detail-label">面试时间</div>
                  <div class="detail-value">{{ formatDateTime(interview.interviewTime) }}</div>
                  <el-tag v-if="isUrgent(interview.interviewTime) && interview.status !== 3 && interview.status !== 2" type="danger" size="small">
                    即将开始
                  </el-tag>
                </div>
              </div>
              
              <div v-if="interview.location" class="detail-item">
                <el-icon><Location /></el-icon>
                <div>
                  <div class="detail-label">面试地点</div>
                  <div class="detail-value">{{ interview.location }}</div>
                </div>
              </div>
              
              <div class="detail-item">
                <el-icon><User /></el-icon>
                <div>
                  <div class="detail-label">联系人</div>
                  <div class="detail-value">{{ interview.contactPerson || '企业HR' }} {{ interview.contactPhone }}</div>
                </div>
              </div>
            </div>
          </div>

          <div class="item-right">
            <el-tag 
              :type="getStatusType(interview.status)" 
              size="large"
              class="status-tag"
            >
              {{ getStatusText(interview.status) }}
            </el-tag>
            
            <div class="interview-actions" @click.stop>
              <el-button 
                type="primary"
                plain
                :icon="ChatDotRound"
                @click="handleViewDetail(interview)"
              >
                联系 HR
              </el-button>
              
              <el-button 
                v-if="interview.status === 0" 
                type="primary"
                :icon="Check"
                @click="handleConfirm(interview.id)"
              >
                确认面试
              </el-button>
              
              <el-button 
                v-if="interview.status === 0 || interview.status === 1"
                type="danger"
                plain
                :icon="Close"
                @click="handleCancel(interview.id)"
              >
                取消面试
              </el-button>
            </div>
          </div>
        </div>

        <el-empty 
          v-if="!loading && interviewList.length === 0" 
          description="暂无面试安排"
          :image-size="120"
        />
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
        <el-card class="sidebar-card calendar-card">
          <template #header>
            <span class="card-title">近期面试</span>
          </template>
          <div class="upcoming-interviews">
            <div
              v-for="item in upcomingInterviews"
              :key="item.id"
              class="upcoming-item"
              @click="handleViewDetail(item)"
            >
              <div class="upcoming-date">
                <div class="date-day">{{ formatDay(item.interviewTime) }}</div>
                <div class="date-month">{{ formatMonth(item.interviewTime) }}</div>
              </div>
              <div class="upcoming-info">
                <div class="upcoming-title">{{ item.jobTitle }}</div>
                <div class="upcoming-company">{{ item.companyName }}</div>
                <div class="upcoming-time">{{ formatTime(item.interviewTime) }}</div>
              </div>
            </div>
            <el-empty v-if="upcomingInterviews.length === 0" description="暂无近期面试" :image-size="60" />
          </div>
        </el-card>

        <el-card class="sidebar-card checklist-card">
          <template #header>
            <span class="card-title">面试准备清单</span>
          </template>
          <div class="checklist">
            <div class="checklist-item">
              <el-icon class="checklist-icon"><CircleCheck /></el-icon>
              <span>准备简历复印件</span>
            </div>
            <div class="checklist-item">
              <el-icon class="checklist-icon"><CircleCheck /></el-icon>
              <span>了解公司背景</span>
            </div>
            <div class="checklist-item">
              <el-icon class="checklist-icon"><CircleCheck /></el-icon>
              <span>准备自我介绍</span>
            </div>
            <div class="checklist-item">
              <el-icon class="checklist-icon"><CircleCheck /></el-icon>
              <span>确认面试地点</span>
            </div>
            <div class="checklist-item">
              <el-icon class="checklist-icon"><CircleCheck /></el-icon>
              <span>准备常见问题</span>
            </div>
          </div>
        </el-card>

        <el-card class="sidebar-card tips-card">
          <template #header>
            <span class="card-title">面试建议</span>
          </template>
          <div class="tips-content">
            <p>提前15分钟到达面试地点</p>
            <p>着装得体，保持良好形象</p>
            <p>保持自信，积极互动</p>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-drawer
      v-model="showDetailDrawer"
      title="面试详情"
      size="50%"
      direction="rtl"
    >
      <div v-if="selectedInterview" class="interview-detail-drawer">
        <div class="drawer-section">
          <h3>职位信息</h3>
          <div class="info-row">
            <span class="info-label">职位名称：</span>
            <span class="info-value">{{ selectedInterview.jobTitle }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">公司名称：</span>
            <span class="info-value">{{ selectedInterview.companyName }}</span>
          </div>
          <div class="info-row">
            <span class="info-label">工作地点：</span>
            <span class="info-value">{{ selectedInterview.jobLocation }}</span>
          </div>
        </div>
        <el-divider />
        <div class="drawer-section">
          <h3>面试安排</h3>
          <div class="info-row">
            <span class="info-label">面试时间：</span>
            <span class="info-value">{{ formatDateTime(selectedInterview.interviewTime) }}</span>
          </div>
          <div class="info-row" v-if="selectedInterview.location">
            <span class="info-label">面试地点：</span>
            <span class="info-value">{{ selectedInterview.location }}</span>
          </div>
          <div class="info-row" v-if="selectedInterview.contactPerson">
            <span class="info-label">联系人：</span>
            <span class="info-value">{{ selectedInterview.contactPerson }} {{ selectedInterview.contactPhone }}</span>
          </div>
        </div>
        <el-divider />
        <div class="drawer-section">
          <h3>面试状态</h3>
          <el-tag :type="getStatusType(selectedInterview.status)" size="large">
            {{ getStatusText(selectedInterview.status) }}
          </el-tag>
        </div>
      </div>
    </el-drawer>

    <el-dialog
      v-model="showCancelDialog"
      title="取消面试"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form :model="cancelForm" label-width="100px">
        <el-form-item label="取消原因" required>
          <el-input 
            v-model="cancelForm.reason" 
            type="textarea" 
            :rows="4"
            placeholder="请填写取消面试的原因"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showCancelDialog = false">取消</el-button>
        <el-button type="danger" @click="handleConfirmCancel" :loading="cancelling">
          确认取消
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Clock, Location, User, Check, Close, Calendar, CircleCheck, InfoFilled, ChatDotRound } from '@element-plus/icons-vue'
import { getJobseekerInterviewsApi, confirmInterviewApi, cancelInterviewApi } from '@/api/interview'
import { getUserByIdApi } from '@/api/user'
import { formatAvatarUrl } from '@/utils/url'

const router = useRouter()

const activeStatus = ref('all')
const loading = ref(false)
const cancelling = ref(false)
const interviewList = ref([])
const total = ref(0)
const recruiterCache = ref({}) // 缓存招聘者信息

const pageParams = reactive({
  page: 1,
  pageSize: 10
})

const statusCounts = reactive({
  all: 0,
  pending: 0,
  confirmed: 0,
  completed: 0,
  cancelled: 0
})

const showCancelDialog = ref(false)
const cancellingInterviewId = ref(null)
const cancelForm = reactive({
  reason: ''
})

const showDetailDrawer = ref(false)
const selectedInterview = ref(null)

const upcomingInterviews = ref([
  { id: 1, jobTitle: 'Java开发工程师', companyName: '阿里巴巴', interviewTime: '2025-01-10 14:00' },
  { id: 2, jobTitle: '前端开发工程师', companyName: '腾讯', interviewTime: '2025-01-12 10:30' },
  { id: 3, jobTitle: '产品经理', companyName: '字节跳动', interviewTime: '2025-01-15 15:00' }
])

const mapStringToStatus = (statusString) => {
  const reverseMap = {
    'pending': 0,
    'confirmed': 1,
    'completed': 2,
    'cancelled': 3
  }
  return reverseMap[statusString]
}

const fetchInterviews = async () => {
  loading.value = true
  try {
    const statusParam = activeStatus.value === 'all' ? null : mapStringToStatus(activeStatus.value)
    const params = {
      ...pageParams,
      status: statusParam
    }
    
    console.log('面试列表请求参数:', params, '原始activeStatus:', activeStatus.value)
    
    const res = await getJobseekerInterviewsApi(params)
    console.log('面试列表响应:', res)
    
    if (res.code === '200' || res.code === 200 || res.success) {
      const records = res.data.records || []
      interviewList.value = records
      total.value = res.data.total || 0
      console.log('转换后的面试列表:', interviewList.value)
      
      // 获取招聘者信息
      await fetchRecruitersInfo(interviewList.value)
    }
  } catch (error) {
    console.error('获取面试列表失败:', error)
    ElMessage.error('获取面试列表失败')
  } finally {
    loading.value = false
  }
}

// 获取招聘者信息
const fetchRecruitersInfo = async (interviews) => {
  const recruiterIds = [...new Set(interviews.map(item => item.recruiterId))]
  
  for (const recruiterId of recruiterIds) {
    // 如果缓存中已有该招聘者信息，则跳过
    if (recruiterCache.value[recruiterId]) continue
    
    try {
      const res = await getUserByIdApi(recruiterId)
      if (res.code === 200 || res.success) {
        recruiterCache.value[recruiterId] = res.data
      }
    } catch (error) {
      console.error(`获取招聘者 ${recruiterId} 信息失败:`, error)
    }
  }
  
  // 更新面试列表中的招聘者信息
  interviewList.value = interviewList.value.map(interview => {
    const recruiter = recruiterCache.value[interview.recruiterId]
    if (recruiter) {
      return {
        ...interview,
        recruiterName: recruiter.nickname || recruiter.username,
        recruiterAvatar: recruiter.avatar,
        // 保留原有contactPerson作为备用
        originalContactPerson: interview.contactPerson,
        contactPerson: recruiter.nickname || recruiter.username
      }
    }
    return interview
  })
}

const fetchStatusCounts = async () => {
  try {
    const statusList = ['pending', 'confirmed', 'completed', 'cancelled']
    
    const allRes = await getJobseekerInterviewsApi({ page: 1, pageSize: 1 })
    statusCounts.all = allRes.data?.total || 0
    
    for (const statusString of statusList) {
      const statusNum = mapStringToStatus(statusString)
      const res = await getJobseekerInterviewsApi({ status: statusNum, page: 1, pageSize: 1 })
      statusCounts[statusString] = res.data?.total || 0
    }
  } catch (error) {
    console.error('获取状态统计失败:', error)
  }
}

const handleStatusChange = () => {
  pageParams.page = 1
  fetchInterviews()
}

const handlePageChange = (page) => {
  pageParams.page = page
  fetchInterviews()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const handleSizeChange = (size) => {
  pageParams.pageSize = size
  pageParams.page = 1
  fetchInterviews()
}

const handleConfirm = (id) => {
  ElMessageBox.confirm(
    '确认参加该面试吗？',
    '确认面试',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(async () => {
    try {
      const res = await confirmInterviewApi(id)
      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success('确认成功')
        fetchInterviews()
        fetchStatusCounts()
      } else {
        ElMessage.error(res.message || '确认失败')
      }
    } catch (error) {
      console.error('确认面试失败:', error)
      ElMessage.error('确认失败')
    }
  }).catch(() => {})
}

const handleCancel = (id) => {
  cancellingInterviewId.value = id
  cancelForm.reason = ''
  showCancelDialog.value = true
}

const handleConfirmCancel = async () => {
  if (!cancelForm.reason) {
    ElMessage.warning('请填写取消原因')
    return
  }
  
  cancelling.value = true
  try {
    const res = await cancelInterviewApi({
      interviewId: cancellingInterviewId.value,
      cancelReason: cancelForm.reason
    })
    
    if (res.code === '200' || res.code === 200 || res.success) {
      ElMessage.success('取消成功')
      showCancelDialog.value = false
      fetchInterviews()
      fetchStatusCounts()
    } else {
      ElMessage.error(res.message || '取消失败')
    }
  } catch (error) {
    console.error('取消面试失败:', error)
    ElMessage.error('取消失败')
  } finally {
    cancelling.value = false
  }
}

const handleJobClick = (jobId) => {
  router.push(`/job/${jobId}`)
}

const handleCompanyClick = (companyId) => {
  router.push(`/company/${companyId}`)
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = (date.getMonth() + 1).toString().padStart(2, '0')
  const day = date.getDate().toString().padStart(2, '0')
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const weekday = weekdays[date.getDay()]
  return `${year}-${month}-${day} ${weekday} ${hours}:${minutes}`
}

const isUrgent = (dateStr) => {
  if (!dateStr) return false
  const now = new Date()
  const interviewDate = new Date(dateStr)
  const diff = interviewDate - now
  const hoursDiff = diff / (1000 * 60 * 60)
  return hoursDiff > 0 && hoursDiff <= 24
}

const getStatusType = (status) => {
  const types = {
    0: 'warning',
    1: 'primary',
    2: 'info',
    3: 'danger'
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    0: '待确认',
    1: '已确认',
    2: '已完成',
    3: '已取消'
  }
  return texts[status] || status
}

const handleViewDetail = (interview) => {
  router.push(`/jobseeker/interview/${interview.id}`)
}

const formatDay = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.getDate().toString().padStart(2, '0')
}

const formatMonth = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const month = date.getMonth() + 1
  return `${month}月`
}

const formatTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  return `${hours}:${minutes}`
}

// 处理公司Logo URL
const formatCompanyLogo = (logoUrl) => {
  if (!logoUrl) {
    return 'https://cube.elemecdn.com/9/c2/f0ee8a3c7c9638a54940382568c9dpng.png'
  }
  return formatAvatarUrl(logoUrl)
}

onMounted(() => {
  fetchInterviews()
  fetchStatusCounts()
})
</script>

<style scoped>
.my-interviews {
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
.stat-icon.confirmed { background: var(--primary-color); }
.stat-icon.completed { background: var(--primary-color); }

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

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.upcoming-interviews {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.upcoming-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.upcoming-item:hover {
  background: #e8f4ff;
  transform: translateX(4px);
}

.upcoming-date {
  width: 50px;
  text-align: center;
  flex-shrink: 0;
}

.date-day {
  font-size: 24px;
  font-weight: 700;
  color: var(--primary-color);
  line-height: 1;
}

.date-month {
  font-size: 12px;
  color: #666;
  margin-top: 4px;
}

.upcoming-info {
  flex: 1;
  min-width: 0;
}

.upcoming-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.upcoming-company {
  font-size: 13px;
  color: #666;
  margin-bottom: 4px;
}

.upcoming-time {
  font-size: 12px;
  color: #999;
}

.checklist {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.checklist-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #666;
}

.checklist-icon {
  color: var(--primary-color);
  font-size: 16px;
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

.interview-detail-drawer {
  padding: 0 20px;
}

.drawer-section {
  margin-bottom: 20px;
}

.drawer-section h3 {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 12px 0;
}

.info-row {
  display: flex;
  margin-bottom: 12px;
  font-size: 14px;
}

.info-label {
  color: #666;
  min-width: 80px;
}

.info-value {
  color: #333;
  font-weight: 500;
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

.interview-list {
  min-height: 400px;
}

.interview-item {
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

.interview-item:hover {
  background: white;
  border-color: var(--primary-color);
  box-shadow: 0 4px 12px rgba(255, 106, 0, 0.15);
  transform: translateY(-2px);
}

.interview-item:last-child {
  margin-bottom: 0;
}

.interview-item.is-pending {
  background: #fff7e6;
  border-color: #ffa940;
}

.interview-item.is-pending:hover {
  background: #fff7e6;
  border-color: #fa8c16;
}

.interview-item.is-urgent {
  animation: urgent-pulse 2s ease-in-out infinite;
}

@keyframes urgent-pulse {
  0%, 100% {
    box-shadow: 0 0 0 0 rgba(245, 87, 108, 0.4);
  }
  50% {
    box-shadow: 0 0 0 10px rgba(245, 87, 108, 0);
  }
}

.item-left {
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

.interview-info {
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

.item-middle {
  flex: 1.5;
  min-width: 0;
}

.interview-detail {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.detail-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.detail-item.time-item {
  align-items: center;
}

.detail-item .el-icon {
  color: var(--primary-color);
  font-size: 18px;
  margin-top: 2px;
  flex-shrink: 0;
}

.detail-label {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}

.detail-value {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.item-right {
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

.interview-actions {
  display: flex;
  gap: 8px;
  flex-direction: column;
}

.pagination {
  margin-top: 24px;
  display: flex;
  justify-content: center;
}

@media (max-width: 1200px) {
  .interview-item {
    flex-wrap: wrap;
  }
  
  .item-left {
    flex: 0 0 100%;
  }
  
  .item-middle {
    flex: 0 0 60%;
  }
  
  .item-right {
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
  
  .interview-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
    padding: 16px;
  }
  
  .item-left {
    width: 100%;
  }
  
  .company-logo {
    width: 60px;
    height: 60px;
  }
  
  .job-title {
    font-size: 16px;
  }
  
  .item-middle {
    width: 100%;
  }
  
  .item-right {
    width: 100%;
    flex-direction: row;
    align-items: center;
    justify-content: space-between;
  }
  
  .interview-actions {
    flex-direction: row;
    align-items: center;
  }
  
  .pagination {
    overflow-x: auto;
  }
}
</style>
