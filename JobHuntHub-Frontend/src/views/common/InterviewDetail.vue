<template>
  <div class="interview-detail-wrapper">
    <div class="interview-header-section">
      <div class="header-content">
        <div class="breadcrumb-nav">
          <span>面试管理</span>
          <el-icon><ArrowRight /></el-icon>
          <span class="current">详情</span>
        </div>
        <div class="main-title">
          <h1 class="job-name">{{ interview.jobTitle }}</h1>
          <div class="status-indicator-tag" :class="interview.status">
            {{ getStatusText(interview.status) }}
          </div>
        </div>
      </div>
      <div class="header-actions" v-if="userType === 'jobseeker' && interview.status === 'pending'">
        <el-button type="primary" class="action-btn-main" @click="handleConfirm">接受面试邀请</el-button>
        <el-button class="action-btn-sub" @click="showCancelDialog = true">暂时无法参加</el-button>
      </div>
    </div>

    <el-row :gutter="24" class="content-layout">
      <!-- 左侧：面试档案 -->
      <el-col :xs="24" :lg="8">
        <div class="profile-sidebar">
          <!-- 面试进程卡片 -->
          <div class="modern-card timeline-card">
            <div class="card-header-simple">
              <span class="dot"></span>
              <h3>面试进程</h3>
            </div>
            <div class="vertical-timeline">
              <div class="timeline-item" :class="{ completed: true }">
                <div class="timeline-dot"></div>
                <div class="timeline-info">
                  <div class="label">收到邀请</div>
                  <div class="time">{{ formatDateTime(interview.createTime) }}</div>
                </div>
              </div>
              <div class="timeline-item" :class="{ active: interview.status === 'confirmed', completed: interview.status === 'completed' }">
                <div class="timeline-dot"></div>
                <div class="timeline-info">
                  <div class="label">确认面试</div>
                  <div class="time" v-if="interview.confirmTime">{{ formatDateTime(interview.confirmTime) }}</div>
                </div>
              </div>
              <div class="timeline-item" :class="{ active: interview.status === 'completed' }">
                <div class="timeline-dot"></div>
                <div class="timeline-info">
                  <div class="label">面试评价</div>
                </div>
              </div>
            </div>
          </div>

          <!-- 招聘档案卡片 -->
          <div class="modern-card company-card">
            <div class="card-header-simple">
              <span class="dot"></span>
              <h3>招聘档案</h3>
            </div>
            <div class="company-brand">
              <el-avatar :size="52" :src="getCompanyLogo()" shape="square" class="brand-logo-elevated" />
              <div class="brand-text">
                <div class="name">{{ interview.companyName }}</div>
                <div class="meta-tags">
                  <span class="industry-tag">{{ getIndustry() }}</span>
                  <span class="divider">·</span>
                  <span class="location-text">{{ interview.jobLocation }}</span>
                </div>
              </div>
            </div>
            <div class="profile-meta-list">
              <div class="meta-row">
                <span class="label">职位薪资</span>
                <span class="value salary-highlight">{{ getSalaryRange() }}</span>
              </div>
              <div class="meta-row">
                <span class="label">面试官</span>
                <div class="interviewer-mini">
                  <el-avatar :size="24" :src="getOtherUserAvatar()" />
                  <span class="value">{{ otherUserName }}</span>
                </div>
              </div>
              <div class="meta-row">
                <span class="label">联系方式</span>
                <span class="value contact-link">{{ interview.contactPhone }}</span>
              </div>
            </div>
          </div>

          <!-- 详细安排卡片 -->
          <div class="modern-card schedule-card">
            <div class="card-header-simple">
              <span class="dot"></span>
              <h3>面试安排</h3>
            </div>
            <div class="schedule-grid">
              <div class="schedule-item">
                <div class="icon-box">
                  <el-icon><Clock /></el-icon>
                </div>
                <div class="item-text">
                  <label>面试时间</label>
                  <span>{{ formatDateTime(interview.interviewTime) }}</span>
                </div>
              </div>
              <div class="schedule-item">
                <div class="icon-box">
                  <el-icon><Location /></el-icon>
                </div>
                <div class="item-text">
                  <label>面试地点/形式</label>
                  <span>{{ interview.interviewLocation || '线上视频面试' }}</span>
                </div>
              </div>
              <div class="schedule-item">
                <div class="icon-box">
                  <el-icon><UserFilled /></el-icon>
                </div>
                <div class="item-text">
                  <label>联系人</label>
                  <span>{{ interview.contactPerson || '面试助手' }}</span>
                </div>
              </div>
            </div>
          </div>
          
          <!-- 面试结果卡片 (精细化设计) -->
          <div class="modern-card result-card" v-if="interview.status === 'completed'">
            <div class="card-header-simple">
              <span class="dot highlight"></span>
              <h3>面试反馈</h3>
            </div>
            <div class="result-content-box">
              <div class="result-badge-row">
                <span class="result-status-text" :class="interview.result === '通过' ? 'pass' : 'fail'">
                  {{ interview.result }}
                </span>
              </div>
              <div class="feedback-quote">
                <el-icon class="quote-icon"><Sugar /></el-icon>
                <p class="feedback-text">{{ interview.feedback || '面试官正在整理评价，请耐心等待...' }}</p>
              </div>
            </div>
          </div>

          <!-- 注意事项卡片 -->
          <div class="modern-card note-card" v-if="interview.description">
            <div class="card-header-simple">
              <span class="dot"></span>
              <h3>注意事项</h3>
            </div>
            <p class="note-content">{{ interview.description }}</p>
          </div>
        </div>
      </el-col>

      <!-- 右侧：交流中心 (全高设计) -->
      <el-col :xs="24" :lg="16">
        <div class="chat-container-modern">
          <interview-chat 
            :interview-id="interviewId" 
            :other-user-id="otherUserId"
            :other-user-name="otherUserName"
            :other-user-avatar="otherUserAvatar"
          />
        </div>
      </el-col>
    </el-row>

    <!-- 取消面试对话框 (保持原逻辑) -->
    <el-dialog v-model="showCancelDialog" title="取消面试" width="460px" class="glass-dialog">
      <el-form :model="cancelForm" label-position="top">
        <el-form-item label="取消原因" required>
          <el-input v-model="cancelForm.reason" type="textarea" :rows="4" placeholder="请告知对方取消面试的具体原因..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCancelDialog = false">返回</el-button>
        <el-button type="danger" plain @click="handleConfirmCancel" :loading="cancelling">确认取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Calendar, Clock, Location, UserFilled, ArrowRight, Position 
} from '@element-plus/icons-vue'
import { 
  getInterviewByIdApi, 
  confirmInterviewApi, 
  cancelInterviewApi,
  updateInterviewStatusApi
} from '@/api/interview'
import { getCompanyByIdApi } from '@/api/company'
import { getJobByIdApi } from '@/api/job'
import { getUserByIdApi } from '@/api/user'
import InterviewChat from '@/components/chat/InterviewChat.vue'
import { formatAvatarUrl } from '@/utils/url'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const interviewId = ref(route.params.id)
const interview = ref({})
const loading = ref(true)
const userType = ref(userStore.user?.role || 'jobseeker')

const otherUserId = computed(() => userType.value === 'jobseeker' ? interview.value.recruiterId : interview.value.jobseekerId)
const otherUserName = computed(() => {
  if (userType.value === 'jobseeker') {
    return interview.value.recruiterName || '面试官'
  } else {
    // 对于招聘者，优先使用applicantName，其次是jobseekerName
    return interview.value.applicantName || interview.value.jobseekerName || '求职者'
  }
})
const otherUserAvatar = computed(() => {
  if (userType.value === 'jobseeker') {
    return formatAvatarUrl(interview.value.recruiterAvatar)
  } else {
    return formatAvatarUrl(interview.value.jobseekerAvatar)
  }
})

const getOtherUserAvatar = () => {
  // 如果没有头像，返回默认头像
  if (userType.value === 'jobseeker') {
    return formatAvatarUrl(interview.value.recruiterAvatar)
  } else {
    return formatAvatarUrl(interview.value.jobseekerAvatar)
  }
}

const getCompanyLogo = () => {
  // 如果有公司logo则返回，否则返回默认图片
  if (interview.value.companyLogo) {
    return formatAvatarUrl(interview.value.companyLogo)
  }
  return 'https://cube.elemecdn.com/9/c2/f0ee8a3c7c9638a54940382568c9dpng.png'
}

const getIndustry = () => {
  // 返回行业信息，如果没有则返回默认值
  return interview.value.industry || '互联网'
}

const getSalaryRange = () => {
  // 如果有薪资范围则返回，否则从职位信息中获取或返回默认值
  if (interview.value.salaryRange) {
    return interview.value.salaryRange
  }
  // 尝试从其他字段获取薪资信息
  if (interview.value.salaryMin && interview.value.salaryMax) {
    return `${interview.value.salaryMin}K-${interview.value.salaryMax}K`
  }
  return '薪资面议'
}

const showCancelDialog = ref(false)
const cancelling = ref(false)
const cancelForm = ref({ reason: '' })

const fetchInterviewDetail = async () => {
  loading.value = true
  try {
    // 1. 获取面试基本信息
    const res = await getInterviewByIdApi(interviewId.value)
    if (res.code === 200 || res.success) {
      interview.value = res.data
      console.log('面试详情数据:', res.data)
      
      // 确保求职者信息正确映射
      if (interview.value.applicantName && !interview.value.jobseekerName) {
        interview.value.jobseekerName = interview.value.applicantName
      }
      
      interview.value.status = mapStatusToString(interview.value.status)
      
      // 2. 处理公司logo - 使用后端返回的companyLogo，如果没有则使用默认
      if (!interview.value.companyLogo) {
        interview.value.companyLogo = 'https://cube.elemecdn.com/9/c2/f0ee8a3c7c9638a54940382568c9dpng.png'
      } else {
        // 格式化公司logo URL
        interview.value.companyLogo = formatAvatarUrl(interview.value.companyLogo)
      }
      
      // 设置行业信息
      interview.value.industry = interview.value.industry || '互联网'
      
      // 3. 设置职位信息，包括薪资范围和工作地点
      if (interview.value.jobTitle) {
        // 设置默认薪资范围
        if (!interview.value.salaryMin) interview.value.salaryMin = 20
        if (!interview.value.salaryMax) interview.value.salaryMax = 40
        
        // 设置工作地点
        if (!interview.value.jobLocation) {
          interview.value.jobLocation = interview.value.interviewLocation ? 
            interview.value.interviewLocation.split('区')[0] + '区' : '未知'
        }
      }
      
      // 4. 头像已经从后端返回，不需要额外处理
      // recruiterAvatar 和 jobseekerAvatar 会通过 formatAvatarUrl 在 computed 中处理
    }
  } catch (error) {
    console.error('获取面试详情失败:', error)
    ElMessage.error('详情获取失败')
  } finally {
    loading.value = false
  }
}

const handleConfirm = () => {
  ElMessageBox.confirm('确认参加该面试吗？', '提示', { type: 'info' }).then(async () => {
    const res = await confirmInterviewApi(interviewId.value)
    if (res.code === 200 || res.success) {
      ElMessage.success('确认成功')
      fetchInterviewDetail()
    }
  })
}

const handleConfirmCancel = async () => {
  if (!cancelForm.value.reason) return ElMessage.warning('请填写原因')
  cancelling.value = true
  try {
    const res = await cancelInterviewApi({ id: interviewId.value, reason: cancelForm.value.reason })
    if (res.code === 200 || res.success) {
      ElMessage.success('已取消')
      showCancelDialog.value = false
      fetchInterviewDetail()
    }
  } finally {
    cancelling.value = false
  }
}

const handleCompanyClick = (id) => router.push(`/company/${id}`)

const formatDateTime = (str) => {
  if (!str) return '-'
  const d = new Date(str)
  return `${d.getFullYear()}-${(d.getMonth()+1).toString().padStart(2,'0')}-${d.getDate().toString().padStart(2,'0')} ${d.getHours().toString().padStart(2,'0')}:${d.getMinutes().toString().padStart(2,'0')}`
}

const getStatusText = (s) => {
  const m = { pending: '待确认', confirmed: '待面试', completed: '已结束', cancelled: '已取消' }
  return m[s] || s
}

const mapStatusToString = (s) => {
  const m = { 0: 'pending', 1: 'confirmed', 2: 'completed', 3: 'cancelled' }
  return typeof s === 'number' ? m[s] : String(s).toLowerCase()
}

onMounted(fetchInterviewDetail)
</script>

<style scoped>
.interview-detail-wrapper {
  width: 100%;
  max-width: 100% !important;
  margin: 0;
  padding: 24px;
  min-height: 100vh;
  background-color: #f8fafc;
  animation: slideUp 0.6s cubic-bezier(0.23, 1, 0.32, 1);
  display: flex;
  flex-direction: column;
}

/* Header Section: 扁平化、清晰层级 */
.interview-header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 20px 32px;
  background: white;
  border-bottom: 1px solid #e2e8f0;
  border-radius: 16px;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.05);
}

.header-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.breadcrumb-nav {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #64748b;
}

.breadcrumb-nav .current {
  color: #1e293b;
  font-weight: 600;
}

.main-title {
  display: flex;
  align-items: center;
  gap: 20px;
}

.job-name {
  font-size: 24px;
  font-weight: 800;
  color: #0f172a;
  margin: 0;
  letter-spacing: -0.5px;
}

.status-indicator-tag {
  padding: 6px 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.5px;
}

.status-indicator-tag.pending { background: #fef3c7; color: #d97706; }
.status-indicator-tag.confirmed { background: #dcfce7; color: #16a34a; }
.status-indicator-tag.completed { background: #f1f5f9; color: #475569; }
.status-indicator-tag.cancelled { background: #fee2e2; color: #dc2626; }

.header-actions {
  display: flex;
  gap: 16px;
}

.action-btn-main {
  height: 48px;
  padding: 0 32px;
  border-radius: 10px;
  font-weight: 700;
  font-size: 15px;
  background: #2563eb;
  border: none;
  transition: all 0.3s ease;
}

.action-btn-main:hover {
  background: #1d4ed8;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.2);
}

.action-btn-sub {
  height: 48px;
  padding: 0 24px;
  border-radius: 10px;
  border: 1.5px solid #e2e8f0;
  background: white;
  color: #475569;
  font-weight: 600;
  transition: all 0.2s ease;
}

.action-btn-sub:hover {
  background: #f8fafc;
  border-color: #cbd5e1;
  color: #1e293b;
}

.content-layout {
  flex: 1;
  margin: 0 !important;
  height: calc(100vh - 160px);
}

/* Sidebar: 档案流布局 */
.profile-sidebar {
  display: flex;
  flex-direction: column;
  gap: 20px;
  height: 100%;
  overflow-y: auto;
  padding-right: 8px;
}

.modern-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 24px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.05), 0 1px 2px 0 rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
}

.modern-card:hover {
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  border-color: #cbd5e1;
}

.card-header-simple {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f1f5f9;
}

.card-header-simple .dot {
  width: 6px;
  height: 6px;
  background: var(--primary-color);
  border-radius: 50%;
}

.card-header-simple h3 {
  font-size: 15px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
  letter-spacing: 0.5px;
}

/* Timeline: 精致垂直流 */
.vertical-timeline {
  padding-left: 4px;
}

.timeline-item {
  display: flex;
  gap: 20px;
  padding-bottom: 32px;
  position: relative;
}

.timeline-item::before {
  content: '';
  position: absolute;
  left: 6px;
  top: 24px;
  bottom: 0;
  width: 2px;
  background: #f1f5f9;
}

.timeline-item:last-child::before { display: none; }

.timeline-dot {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: #fff;
  border: 3px solid #e2e8f0;
  margin-top: 6px;
  position: relative;
  z-index: 1;
  transition: all 0.4s ease;
}

.timeline-item.completed .timeline-dot { 
  background: var(--primary-color); 
  border-color: var(--primary-color); 
}

.timeline-item.active .timeline-dot { 
  background: #fff;
  border-color: var(--primary-color); 
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.1); 
}

.timeline-info .label {
  font-size: 15px;
  font-weight: 700;
  color: #1e293b;
}

.timeline-info .time {
  font-size: 12px;
  color: #64748b;
  margin-top: 4px;
}

/*招聘档案: 扁平化展示 */
.company-brand {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.company-brand .el-avatar {
  border: 1px solid #f1f5f9;
  background: #fff;
}

.brand-text .name {
  font-size: 18px;
  font-weight: 800;
  color: #0f172a;
}

.brand-text .meta {
  font-size: 13px;
  color: #64748b;
  margin-top: 2px;
}

.profile-meta-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.meta-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px dashed #f1f5f9;
}

.meta-row:last-child { border-bottom: none; }

.meta-row .label { 
  color: #64748b; 
  font-size: 14px;
  font-weight: 500;
}

.meta-row .value { 
  color: #1e293b; 
  font-weight: 700; 
  font-size: 14px;
}

.meta-row .value.highlight { 
  color: #ef4444; 
  background: #fef2f2;
  padding: 4px 10px;
  border-radius: 6px;
}

/* 安排卡片 */
.info-grid {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-cell {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.info-cell .el-icon {
  font-size: 20px;
  color: #2563eb;
  background: #eff6ff;
  padding: 12px;
  border-radius: 12px;
}

.info-cell .text label {
  display: block;
  font-size: 12px;
  color: #94a3b8;
  margin-bottom: 6px;
  font-weight: 600;
  text-transform: uppercase;
}

.info-cell .text span {
  font-size: 15px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1.5;
}

/* 安排卡片优化 */
.schedule-grid {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.schedule-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 4px 0;
}

.schedule-item .icon-box {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  background: #f0f7ff;
  color: var(--primary-color);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}

.schedule-item .item-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.schedule-item .item-text label {
  font-size: 12px;
  color: #94a3b8;
  font-weight: 500;
}

.schedule-item .item-text span {
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
}

.salary-highlight {
  color: #ef4444;
  background: #fef2f2;
  padding: 2px 8px;
  border-radius: 4px;
  font-weight: 700;
}

.contact-link {
  color: var(--primary-color);
  text-decoration: underline;
  text-underline-offset: 4px;
  cursor: pointer;
}

.interviewer-mini {
  display: flex;
  align-items: center;
  gap: 8px;
}

.brand-logo-elevated {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border: 2px solid #fff;
}

.industry-tag {
  font-size: 12px;
  color: var(--primary-color);
  background: #eff6ff;
  padding: 2px 8px;
  border-radius: 4px;
  font-weight: 500;
}

/* 结果卡片精细化 */
.result-content-box {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.result-badge-row {
  display: flex;
  justify-content: center;
}

.result-status-text {
  font-size: 18px;
  font-weight: 800;
  padding: 8px 24px;
  border-radius: 12px;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.result-status-text.pass {
  background: #dcfce7;
  color: #16a34a;
  border: 1px solid #bbf7d0;
}

.result-status-text.fail {
  background: #fee2e2;
  color: #dc2626;
  border: 1px solid #fecaca;
}

.feedback-quote {
  position: relative;
  padding: 20px;
  background: #f8fafc;
  border-radius: 12px;
  border-left: 4px solid var(--primary-color);
}

.quote-icon {
  position: absolute;
  top: -10px;
  left: 10px;
  font-size: 20px;
  color: var(--primary-color);
  background: #fff;
  padding: 2px;
}

.feedback-text {
  font-size: 14px;
  color: #475569;
  line-height: 1.6;
  margin: 0;
  font-style: italic;
}

/* Chat Container: 全沉浸设计 */
.chat-container-modern {
  height: 100%;
  background: white;
  border-radius: 24px;
  overflow: hidden;
  border: 1px solid #e2e8f0;
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.05), 0 8px 10px -6px rgba(0, 0, 0, 0.05);
}

@media (max-width: 1024px) {
  .chat-container-modern {
    height: 700px;
    margin-top: 40px;
  }
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
