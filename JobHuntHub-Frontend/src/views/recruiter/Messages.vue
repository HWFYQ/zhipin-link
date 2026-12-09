<template>
  <div class="messages-container">
    <div class="page-header">
      <div class="header-content">
        <h1 class="page-title">消息中心</h1>
        <p class="page-subtitle">管理您的所有面试沟通与联系人</p>
      </div>
    </div>

    <el-row :gutter="20" class="main-content">
      <!-- 左侧：联系人列表 -->
      <el-col :xs="24" :lg="6">
        <el-card class="contact-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span class="header-title">最近联系</span>
              <el-input
                v-model="searchQuery"
                placeholder="搜索求职者或职位"
                prefix-icon="Search"
                clearable
                class="search-input"
              />
            </div>
          </template>

          <div v-loading="loading" class="contact-list">
            <div 
              v-for="contact in filteredContacts" 
              :key="contact.interviewId"
              :class="['contact-item', { 'active': selectedContact?.interviewId === contact.interviewId }]"
              @click="selectContact(contact)"
            >
              <el-avatar :size="48" :src="formatAvatarUrl(contact.jobseekerAvatar)" class="contact-avatar" />
              <div class="contact-info">
                <div class="contact-top">
                  <span class="company-name">{{ contact.jobTitle }}</span>
                  <span class="last-time">{{ formatTime(contact.lastMessageTime) }}</span>
                </div>
                <div class="contact-bottom">
                  <span class="hr-name">{{ contact.jobseekerName }}</span>
                  <span class="last-msg text-ellipsis">{{ contact.lastMessage || '点击开始沟通' }}</span>
                </div>
              </div>
              <el-badge v-if="contact.unreadCount > 0" :value="contact.unreadCount" class="unread-dot" />
            </div>
            
            <el-empty v-if="filteredContacts.length === 0" description="暂无联系人" />
          </div>
        </el-card>
      </el-col>

      <!-- 中间：对话窗口 -->
      <el-col :xs="24" :lg="10">
        <el-card class="chat-window-card" shadow="never">
          <div v-if="selectedContact" class="chat-wrapper fixed-height">
            <interview-chat 
              :interview-id="selectedContact.interviewId" 
              :other-user-id="selectedContact.jobseekerId"
              :other-user-name="selectedContact.jobseekerName"
              :other-user-avatar="selectedContact.jobseekerAvatar"
            />
          </div>
          <div v-else class="empty-state">
            <div class="empty-content">
              <div class="icon-circle">
                <el-icon :size="48"><ChatLineSquare /></el-icon>
              </div>
              <h3>请选择一个联系人开始对话</h3>
              <p>所有的面试沟通记录都会在这里保存</p>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：求职者信息 -->
      <el-col :xs="24" :lg="8">
        <el-card v-if="selectedContact" class="jobseeker-info-card" shadow="never">
          <template #header>
            <div class="info-header">
              <span class="header-title">求职者信息</span>
              <div class="header-actions">
                <el-button type="primary" size="small" @click="viewResume" :loading="resumeLoading">
                  <el-icon><Document /></el-icon>
                  查看简历
                </el-button>
              </div>
            </div>
          </template>

          <div v-loading="jobseekerInfoLoading" class="jobseeker-info">
            <div class="info-section basic-info">
              <div class="info-avatar">
                <el-avatar :size="80" :src="formatAvatarUrl(selectedContact.jobseekerAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png')" />
              </div>
              <div class="info-content">
                <h3 class="jobseeker-name">{{ selectedContact.jobseekerName || '求职者' }}</h3>
                <div class="info-meta">
                  <div class="meta-item" v-if="jobseekerInfo.gender">
                    <el-icon><User /></el-icon>
                    <span>{{ jobseekerInfo.gender === 'M' ? '男' : '女' }}</span>
                  </div>
                  <div class="meta-item" v-if="jobseekerInfo.age">
                    <el-icon><Calendar /></el-icon>
                    <span>{{ jobseekerInfo.age }}岁</span>
                  </div>
                </div>
              </div>
            </div>

            <el-divider />

            <div class="info-section contact-info">
              <h4 class="section-title">联系方式</h4>
              <div class="info-item" v-if="jobseekerInfo.phone">
                <el-icon><Phone /></el-icon>
                <span class="info-label">电话：</span>
                <span class="info-value">{{ jobseekerInfo.phone }}</span>
              </div>
              <div class="info-item" v-if="jobseekerInfo.email">
                <el-icon><Message /></el-icon>
                <span class="info-label">邮箱：</span>
                <span class="info-value">{{ jobseekerInfo.email }}</span>
              </div>
            </div>

            <el-divider />

            <div class="info-section interview-info">
              <h4 class="section-title">面试信息</h4>
              <div class="info-item">
                <el-icon><Briefcase /></el-icon>
                <span class="info-label">应聘职位：</span>
                <span class="info-value">{{ selectedContact.jobTitle }}</span>
              </div>
              <div class="info-item" v-if="interviewInfo.interviewTime">
                <el-icon><Timer /></el-icon>
                <span class="info-label">面试时间：</span>
                <span class="info-value">{{ formatDateTime(interviewInfo.interviewTime) }}</span>
              </div>
              <div class="info-item" v-if="interviewInfo.interviewType">
                <el-icon><VideoCamera /></el-icon>
                <span class="info-label">面试方式：</span>
                <span class="info-value">{{ getInterviewTypeText(interviewInfo.interviewType) }}</span>
              </div>
              <div class="info-item" v-if="interviewInfo.location">
                <el-icon><Location /></el-icon>
                <span class="info-label">面试地点：</span>
                <span class="info-value">{{ interviewInfo.location }}</span>
              </div>
              <div class="info-item" v-if="interviewInfo.status !== undefined">
                <el-icon><InfoFilled /></el-icon>
                <span class="info-label">面试状态：</span>
                <el-tag :type="getStatusType(interviewInfo.status)" size="small">
                  {{ getStatusText(interviewInfo.status) }}
                </el-tag>
              </div>
            </div>

            <el-divider />

            <div class="info-section application-info">
              <h4 class="section-title">投递信息</h4>
              <div class="info-item" v-if="applicationInfo.createTime">
                <el-icon><Calendar /></el-icon>
                <span class="info-label">投递时间：</span>
                <span class="info-value">{{ formatDateTime(applicationInfo.createTime) }}</span>
              </div>
              <div class="info-item" v-if="applicationInfo.resumeId">
                <el-icon><Document /></el-icon>
                <span class="info-label">简历ID：</span>
                <span class="info-value">{{ applicationInfo.resumeId }}</span>
              </div>
            </div>
          </div>
        </el-card>
        <div v-else class="empty-info-state">
          <el-empty description="请选择一个联系人查看详细信息" />
        </div>
      </el-col>
    </el-row>

    <!-- 简历查看对话框 -->
    <el-dialog
      v-model="showResumeDialog"
      title="求职者简历"
      width="80%"
      :fullscreen="isMobile"
      destroy-on-close
    >
      <div v-loading="resumeLoading" class="resume-container">
        <div v-if="resumeData" class="resume-content">
          <div class="resume-header">
            <h2>{{ resumeData.name || selectedContact?.jobseekerName }}</h2>
            <div class="resume-meta">
              <span v-if="resumeData.phone">{{ resumeData.phone }}</span>
              <span v-if="resumeData.email">{{ resumeData.email }}</span>
              <span v-if="resumeData.jobIntention">求职意向：{{ resumeData.jobIntention }}</span>
            </div>
          </div>

          <el-divider content-position="left">教育经历</el-divider>
          <div class="resume-section" v-if="resumeData.educationExperience && resumeData.educationExperience.length > 0">
            <div v-for="(edu, index) in parseJsonField(resumeData.educationExperience)" :key="index" class="resume-item">
              <div class="item-header">
                <h3>{{ edu.school }}</h3>
                <span class="item-date">{{ edu.startDate }} - {{ edu.endDate || '至今' }}</span>
              </div>
              <div class="item-content">
                <p><strong>专业：</strong>{{ edu.major }}</p>
                <p><strong>学位：</strong>{{ edu.degree }}</p>
                <p v-if="edu.gpa"><strong>GPA：</strong>{{ edu.gpa }}</p>
                <p v-if="edu.achievements"><strong>成就：</strong>{{ edu.achievements }}</p>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无教育经历" />

          <el-divider content-position="left">工作经历</el-divider>
          <div class="resume-section" v-if="resumeData.workExperience && resumeData.workExperience.length > 0">
            <div v-for="(work, index) in parseJsonField(resumeData.workExperience)" :key="index" class="resume-item">
              <div class="item-header">
                <h3>{{ work.company }}</h3>
                <span class="item-date">{{ work.startDate }} - {{ work.endDate || '至今' }}</span>
              </div>
              <div class="item-content">
                <p><strong>职位：</strong>{{ work.position }}</p>
                <p v-if="work.location"><strong>地点：</strong>{{ work.location }}</p>
                <p v-if="work.description"><strong>描述：</strong>{{ work.description }}</p>
                <p v-if="work.responsibilities"><strong>职责：</strong>{{ work.responsibilities }}</p>
                <p v-if="work.achievements"><strong>成就：</strong>{{ work.achievements }}</p>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无工作经历" />

          <el-divider content-position="left">项目经历</el-divider>
          <div class="resume-section" v-if="resumeData.projectExperience && resumeData.projectExperience.length > 0">
            <div v-for="(project, index) in parseJsonField(resumeData.projectExperience)" :key="index" class="resume-item">
              <div class="item-header">
                <h3>{{ project.name }}</h3>
                <span class="item-date">{{ project.startDate }} - {{ project.endDate || '至今' }}</span>
              </div>
              <div class="item-content">
                <p><strong>角色：</strong>{{ project.role }}</p>
                <p v-if="project.techStack"><strong>技术栈：</strong>{{ project.techStack }}</p>
                <p v-if="project.description"><strong>描述：</strong>{{ project.description }}</p>
                <p v-if="project.responsibilities"><strong>职责：</strong>{{ project.responsibilities }}</p>
                <p v-if="project.achievements"><strong>成就：</strong>{{ project.achievements }}</p>
              </div>
            </div>
          </div>
          <el-empty v-else description="暂无项目经历" />

          <el-divider content-position="left">技能特长</el-divider>
          <div class="resume-section skills-section" v-if="resumeData.skills">
            <p>{{ resumeData.skills }}</p>
          </div>
          <el-empty v-else description="暂无技能特长" />

          <el-divider content-position="left">自我评价</el-divider>
          <div class="resume-section self-evaluation" v-if="resumeData.selfEvaluation">
            <p>{{ resumeData.selfEvaluation }}</p>
          </div>
          <el-empty v-else description="暂无自我评价" />
        </div>
        <el-empty v-else-if="!resumeLoading" description="暂无简历信息" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { 
  Search, ChatLineSquare, User, Calendar, Phone, Message, 
  Document, Briefcase, Timer, VideoCamera, Location, InfoFilled 
} from '@element-plus/icons-vue'
import InterviewChat from '@/components/chat/InterviewChat.vue'
import { getRecruiterInterviewsApi, getInterviewByIdApi } from '@/api/interview'
import { getChatHistoryApi } from '@/api/chat'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getUserByIdApi } from '@/api/user'
import { getApplicationByIdApi } from '@/api/application'
import { viewResumeByIdApi } from '@/api/resume'
import webSocketManager from '@/utils/websocket'
import { formatAvatarUrl } from '@/utils/url'

const loading = ref(false)
const searchQuery = ref('')
const contacts = ref([])
const selectedContact = ref(null)

// 求职者信息相关
const jobseekerInfoLoading = ref(false)
const jobseekerInfo = ref({})
const interviewInfo = ref({})
const applicationInfo = ref({})

// 简历相关
const showResumeDialog = ref(false)
const resumeLoading = ref(false)
const resumeData = ref(null)

// 响应式布局
const isMobile = ref(window.innerWidth <= 768)

// WebSocket相关
const userStore = useUserStore()
const currentUserId = ref(userStore.user?.id || userStore.userId)
const jobseekerCache = ref({}) // 缓存求职者信息

const filteredContacts = computed(() => {
  if (!searchQuery.value) return contacts.value
  const query = searchQuery.value.toLowerCase()
  return contacts.value.filter(c => 
    c.jobTitle.toLowerCase().includes(query) || 
    c.jobseekerName.toLowerCase().includes(query)
  )
})

const fetchContacts = async () => {
  loading.value = true
  try {
    const res = await getRecruiterInterviewsApi({ page: 1, pageSize: 100 })
    if (res.code === 200 || res.success) {
      console.log('获取到的面试列表:', res.data.records)
      // 提取联系人信息
      const contactsList = res.data.records.map(item => ({
        interviewId: item.id,
        jobseekerId: item.userId, // 求职者ID实际上是userId字段
        jobTitle: item.jobTitle || '未知职位',
        jobseekerAvatar: item.jobseekerAvatar, // 从后端获取求职者头像
        originalJobseekerName: item.applicantName, // 保留原始联系人信息
        jobseekerName: item.applicantName || '求职者',
        lastMessage: '', // 初始为空，后面会更新
        lastMessageTime: item.createTime,
        unreadCount: 0,
        applicationId: item.applicationId || null // 添加applicationId用于获取简历信息
      }))
      
      // 获取每个联系人的最后一条消息
      for (const contact of contactsList) {
        try {
          const chatRes = await getChatHistoryApi(contact.interviewId, 1, 1)
          if ((chatRes.code === 200 || chatRes.success) && chatRes.data && chatRes.data.length > 0) {
            const lastMsg = chatRes.data[0]
            contact.lastMessage = lastMsg.content
            contact.lastMessageTime = lastMsg.createTime
            
            // 计算未读消息数
            if (lastMsg.senderId === contact.jobseekerId && lastMsg.isRead === 0) {
              contact.unreadCount = 1 // 至少有一条未读
            }
          }
        } catch (e) {
          console.error(`获取联系人 ${contact.interviewId} 的最后消息失败:`, e)
        }
      }
      
      contacts.value = contactsList
      
      // 如果后端没有返回头像，则获取求职者信息
      const contactsWithoutAvatar = contactsList.filter(c => !c.jobseekerAvatar)
      if (contactsWithoutAvatar.length > 0) {
        await fetchJobseekersInfo(contactsWithoutAvatar)
      }
    }
  } catch (error) {
    console.error('获取联系人列表失败:', error)
    ElMessage.error('获取联系人列表失败')
  } finally {
    loading.value = false
  }
}

// 获取求职者信息
const fetchJobseekersInfo = async (contactsList) => {
  const jobseekerIds = [...new Set(contactsList.map(item => item.jobseekerId))].filter(id => id && id !== 'undefined' && id !== 'null')
  
  for (const jobseekerId of jobseekerIds) {
    // 如果缓存中已有该求职者信息，则跳过
    if (jobseekerCache.value[jobseekerId]) continue
    
    try {
      // 确保jobseekerId是有效值
      if (!jobseekerId || jobseekerId === 'undefined') {
        console.warn('跳过无效的jobseekerId:', jobseekerId)
        continue
      }
      
      const res = await getUserByIdApi(jobseekerId)
      if (res.code === 200 || res.success) {
        jobseekerCache.value[jobseekerId] = res.data
      }
    } catch (error) {
      console.error(`获取求职者 ${jobseekerId} 信息失败:`, error)
    }
  }
  
  // 更新联系人列表中的求职者信息
  contacts.value = contacts.value.map(contact => {
    const jobseeker = jobseekerCache.value[contact.jobseekerId]
    if (jobseeker) {
      return {
        ...contact,
        jobseekerName: jobseeker.nickname || jobseeker.username || '求职者',
        jobseekerAvatar: jobseeker.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
      }
    }
    return contact
  })
  
  console.log('更新后的联系人列表:', contacts.value)
}

// 获取求职者详细信息
const fetchJobseekerDetail = async () => {
  if (!selectedContact.value) return
  
  jobseekerInfoLoading.value = true
  
  try {
    // 重置信息
    jobseekerInfo.value = {}
    interviewInfo.value = {}
    applicationInfo.value = {}
    
    // 获取求职者基本信息
    const jobseekerId = selectedContact.value.jobseekerId
    
    // 确保jobseekerId是有效值
    if (!jobseekerId || jobseekerId === 'undefined' || jobseekerId === 'null') {
      console.warn('无效的jobseekerId:', jobseekerId)
      jobseekerInfoLoading.value = false
      return
    }
    
    const jobseeker = jobseekerCache.value[jobseekerId]
    if (jobseeker) {
      jobseekerInfo.value = jobseeker
      console.log('从缓存获取求职者信息:', jobseeker)
    } else {
      try {
        const userRes = await getUserByIdApi(jobseekerId)
        if (userRes.code === 200 || userRes.success) {
          jobseekerInfo.value = userRes.data
          jobseekerCache.value[jobseekerId] = userRes.data
          console.log('从API获取求职者信息:', userRes.data)
        }
      } catch (error) {
        console.error(`获取求职者 ${jobseekerId} 信息失败:`, error)
      }
    }
    
    // 获取面试信息
    if (selectedContact.value.interviewId) {
      const interviewRes = await getInterviewByIdApi(selectedContact.value.interviewId)
      if (interviewRes.code === 200 || interviewRes.success) {
        interviewInfo.value = interviewRes.data
        console.log('获取面试信息:', interviewRes.data)
        
        // 如果面试信息中有applicationId但联系人中没有，则更新联系人的applicationId
        if (interviewRes.data.applicationId && !selectedContact.value.applicationId) {
          selectedContact.value.applicationId = interviewRes.data.applicationId
        }
      }
    }
    
    // 获取投递信息
    if (selectedContact.value.applicationId) {
      const appRes = await getApplicationByIdApi(selectedContact.value.applicationId)
      if (appRes.code === 200 || appRes.success) {
        applicationInfo.value = appRes.data
        console.log('获取投递信息:', appRes.data)
      }
    } else if (interviewInfo.value.applicationId) {
      // 如果联系人没有applicationId但面试信息中有，则使用面试信息中的applicationId
      const appRes = await getApplicationByIdApi(interviewInfo.value.applicationId)
      if (appRes.code === 200 || appRes.success) {
        applicationInfo.value = appRes.data
        console.log('从面试信息获取投递信息:', appRes.data)
      }
    }
  } catch (error) {
    console.error('获取求职者详细信息失败:', error)
  } finally {
    jobseekerInfoLoading.value = false
  }
}

// 查看简历
const viewResume = async () => {
  if (!applicationInfo.value.resumeId) {
    ElMessage.warning('未找到关联的简历信息')
    return
  }
  
  resumeLoading.value = true
  showResumeDialog.value = true
  
  try {
    const res = await viewResumeByIdApi(applicationInfo.value.resumeId)
    if (res.code === 200 || res.success) {
      resumeData.value = res.data
    } else {
      ElMessage.error('获取简历信息失败')
    }
  } catch (error) {
    console.error('获取简历信息失败:', error)
    ElMessage.error('获取简历信息失败')
  } finally {
    resumeLoading.value = false
  }
}

// 解析JSON字段
const parseJsonField = (field) => {
  if (!field) return []
  try {
    if (typeof field === 'string') {
      return JSON.parse(field)
    }
    return field
  } catch (e) {
    console.error('解析JSON字段失败:', e)
    return []
  }
}

const selectContact = (contact) => {
  selectedContact.value = contact
  // 选择联系人时重置未读计数
  if (contact.unreadCount > 0) {
    contact.unreadCount = 0
  }
  
  // 获取求职者详细信息
  fetchJobseekerDetail()
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return `${date.getMonth() + 1}-${date.getDate()}`
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

const getInterviewTypeText = (type) => {
  const texts = {
    onsite: '现场面试',
    video: '视频面试',
    phone: '电话面试'
  }
  return texts[type] || '未知'
}

const getStatusType = (status) => {
  const types = {
    0: 'info',
    1: 'primary',
    2: 'success',
    3: 'warning',
    4: 'danger'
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
  return texts[status] || '未知'
}

// 处理收到的聊天消息
const handleChatMessage = (data) => {
  // 查找对应的联系人
  const contact = contacts.value.find(c => c.interviewId == data.interviewId)
  if (contact) {
    // 更新最后一条消息
    contact.lastMessage = data.content
    contact.lastMessageTime = data.createTime
    
    // 如果不是当前选中的联系人，增加未读计数
    if (selectedContact.value?.interviewId !== contact.interviewId && 
        data.senderId === contact.jobseekerId) {
      contact.unreadCount++
    }
  }
}

// 监听窗口大小变化
const handleResize = () => {
  isMobile.value = window.innerWidth <= 768
}

onMounted(() => {
  fetchContacts()
  
  // 初始化WebSocket连接
  webSocketManager.init(currentUserId.value)
  
  // 注册消息处理器
  webSocketManager.registerHandler('chat', handleChatMessage, 'recruiter-messages-page')
  webSocketManager.registerHandler('init_ack', (data) => {
    console.log('Messages页面收到初始化确认:', data)
  }, 'recruiter-messages-page')
  
  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => { 
  // 移除消息处理器
  webSocketManager.removeHandlers('recruiter-messages-page')
  
  // 移除窗口大小变化监听
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.messages-container {
  padding: 0;
  height: calc(100vh - 120px);
  display: flex;
  flex-direction: column;
}

.page-header {
  margin-bottom: 24px;
}

.header-content {
  border-left: 4px solid var(--primary-color);
  padding-left: 16px;
}

.page-title {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 8px 0;
}

.page-subtitle {
  font-size: 14px;
  color: #8c8c8c;
  margin: 0;
}

.main-content {
  flex: 1;
  min-height: 0;
}

.contact-card, .chat-window-card, .jobseeker-info-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  border: 1px solid #f0f0f0;
  border-radius: 12px;
}

.contact-card :deep(.el-card__header),
.jobseeker-info-card :deep(.el-card__header) {
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.card-header, .info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #262626;
}

.contact-list {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
  margin-bottom: 4px;
}

.contact-item:hover {
  background: #f5f7fa;
}

.contact-item.active {
  background: #e6f7ff;
}

.contact-avatar {
  flex-shrink: 0;
  border: 1px solid #f0f0f0;
}

.contact-info {
  flex: 1;
  min-width: 0;
}

.contact-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.company-name {
  font-size: 15px;
  font-weight: 600;
  color: #262626;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.last-time {
  font-size: 12px;
  color: #bfbfbf;
}

.contact-bottom {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.hr-name {
  font-size: 13px;
  color: #595959;
}

.last-msg {
  font-size: 12px;
  color: #8c8c8c;
}

.unread-dot {
  position: absolute;
  right: 16px;
  bottom: 16px;
}

.chat-wrapper {
  height: 100%;
}

.fixed-height {
  height: 600px;
  max-height: calc(100vh - 200px);
  overflow: hidden;
}

.empty-state, .empty-info-state {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fafafa;
}

.empty-content {
  text-align: center;
}

.icon-circle {
  width: 100px;
  height: 100px;
  background: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #bfbfbf;
  margin: 0 auto 24px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.empty-content h3 {
  font-size: 18px;
  color: #262626;
  margin: 0 0 12px 0;
}

.empty-content p {
  font-size: 14px;
  color: #8c8c8c;
  margin: 0;
}

.text-ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 隐藏 el-card 默认 body 的 padding 以便 chat 组件撑满 */
.chat-window-card :deep(.el-card__body) {
  padding: 0;
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 求职者信息卡片样式 */
.jobseeker-info {
  padding: 20px;
  overflow-y: auto;
}

.info-section {
  margin-bottom: 20px;
}

.basic-info {
  display: flex;
  gap: 16px;
  align-items: center;
}

.info-avatar {
  flex-shrink: 0;
}

.info-content {
  flex: 1;
}

.jobseeker-name {
  font-size: 18px;
  font-weight: 600;
  color: #262626;
  margin: 0 0 8px 0;
}

.info-meta {
  display: flex;
  gap: 16px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #595959;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #262626;
  margin: 0 0 12px 0;
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  font-size: 14px;
  color: #595959;
}

.info-item .el-icon {
  margin-right: 8px;
  color: #8c8c8c;
}

.info-label {
  width: 80px;
  color: #8c8c8c;
}

.info-value {
  flex: 1;
  color: #262626;
}

/* 简历对话框样式 */
.resume-container {
  min-height: 500px;
}

.resume-content {
  padding: 20px;
}

.resume-header {
  text-align: center;
  margin-bottom: 24px;
}

.resume-header h2 {
  font-size: 24px;
  font-weight: 600;
  color: #262626;
  margin: 0 0 12px 0;
}

.resume-meta {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 16px;
  font-size: 14px;
  color: #595959;
}

.resume-section {
  margin-bottom: 24px;
}

.resume-item {
  margin-bottom: 16px;
  padding: 16px;
  background: #f9f9f9;
  border-radius: 8px;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.item-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #262626;
  margin: 0;
}

.item-date {
  font-size: 14px;
  color: #8c8c8c;
}

.item-content p {
  margin: 8px 0;
  font-size: 14px;
  color: #595959;
  line-height: 1.6;
}

.skills-section, .self-evaluation {
  padding: 16px;
  background: #f9f9f9;
  border-radius: 8px;
  font-size: 14px;
  color: #595959;
  line-height: 1.6;
}

@media (max-width: 768px) {
  .messages-container {
    height: auto;
    min-height: calc(100vh - 120px);
  }
  
  .main-content {
    flex-direction: column;
  }
  
  .contact-card, .chat-window-card, .jobseeker-info-card {
    height: auto;
    margin-bottom: 16px;
  }
  
  .contact-list {
    max-height: 300px;
  }
  
  .fixed-height {
    height: 500px;
    max-height: 500px;
  }
  
  .jobseeker-info {
    max-height: 400px;
  }
}
</style>
