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
      <el-col :xs="24" :lg="8">
        <el-card class="contact-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span class="header-title">最近联系</span>
              <el-input
                v-model="searchQuery"
                placeholder="搜索公司或HR"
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
              <el-avatar :size="48" :src="formatAvatarUrl(contact.recruiterAvatar || contact.companyLogo)" class="contact-avatar" />
              <div class="contact-info">
                <div class="contact-top">
                  <span class="company-name">{{ contact.companyName }}</span>
                  <span class="last-time">{{ formatTime(contact.lastMessageTime) }}</span>
                </div>
                <div class="contact-bottom">
                  <span class="hr-name">{{ contact.contactPerson }}</span>
                  <span class="last-msg text-ellipsis">{{ contact.lastMessage || '点击开始沟通' }}</span>
                </div>
              </div>
              <el-badge v-if="contact.unreadCount > 0" :value="contact.unreadCount" class="unread-dot" />
            </div>
            
            <el-empty v-if="filteredContacts.length === 0" description="暂无联系人" />
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：对话窗口 -->
      <el-col :xs="24" :lg="16">
        <el-card class="chat-window-card" shadow="never">
          <div v-if="selectedContact" class="chat-wrapper">
            <interview-chat 
              :interview-id="selectedContact.interviewId" 
              :other-user-id="selectedContact.recruiterId"
              :other-user-name="selectedContact.contactPerson"
              :other-user-avatar="selectedContact.recruiterAvatar"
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
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { Search, ChatLineSquare } from '@element-plus/icons-vue'
import InterviewChat from '@/components/chat/InterviewChat.vue'
import { getJobseekerInterviewsApi } from '@/api/interview'
import { getChatHistoryApi } from '@/api/chat'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getUserByIdApi } from '@/api/user'
import webSocketManager from '@/utils/websocket'

import { formatAvatarUrl } from '@/utils/url'

const loading = ref(false)
const searchQuery = ref('')
const contacts = ref([])
const selectedContact = ref(null)

// WebSocket相关
const userStore = useUserStore()
const currentUserId = ref(userStore.user?.id || userStore.userId)
const recruiterCache = ref({}) // 缓存招聘者信息

const filteredContacts = computed(() => {
  if (!searchQuery.value) return contacts.value
  const query = searchQuery.value.toLowerCase()
  return contacts.value.filter(c => 
    c.companyName.toLowerCase().includes(query) || 
    c.contactPerson.toLowerCase().includes(query)
  )
})

const fetchContacts = async () => {
  loading.value = true
  try {
    const res = await getJobseekerInterviewsApi({ page: 1, pageSize: 100 })
    if (res.code === 200 || res.success) {
      // 提取联系人信息
      const contactsList = res.data.records.map(item => ({
        interviewId: item.id,
        recruiterId: item.recruiterId,
        companyName: item.companyName,
        companyLogo: item.companyLogo,
        recruiterAvatar: item.recruiterAvatar, // 从后端获取招聘者头像
        originalContactPerson: item.contactPerson, // 保留原始联系人信息
        contactPerson: item.recruiterName || item.contactPerson || '企业HR',
        recruiterName: item.recruiterName,
        lastMessage: '', // 初始为空，后面会更新
        lastMessageTime: item.createTime,
        unreadCount: 0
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
            if (lastMsg.senderId === contact.recruiterId && lastMsg.isRead === 0) {
              contact.unreadCount = 1 // 至少有一条未读
            }
          }
        } catch (e) {
          console.error(`获取联系人 ${contact.interviewId} 的最后消息失败:`, e)
        }
      }
      
      contacts.value = contactsList
      
      // 如果后端没有返回头像，则获取招聘者信息
      const contactsWithoutAvatar = contactsList.filter(c => !c.recruiterAvatar)
      if (contactsWithoutAvatar.length > 0) {
        await fetchRecruitersInfo(contactsWithoutAvatar)
      }
    }
  } catch (error) {
    ElMessage.error('获取联系人列表失败')
  } finally {
    loading.value = false
  }
}

// 获取招聘者信息
const fetchRecruitersInfo = async (contactsList) => {
  const recruiterIds = [...new Set(contactsList.map(item => item.recruiterId))]
  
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
  
  // 更新联系人列表中的招聘者信息
  contacts.value = contacts.value.map(contact => {
    const recruiter = recruiterCache.value[contact.recruiterId]
    if (recruiter) {
      return {
        ...contact,
        recruiterName: recruiter.nickname || recruiter.username,
        recruiterAvatar: recruiter.avatar,
        contactPerson: recruiter.nickname || recruiter.username
      }
    }
    return contact
  })
}

const selectContact = (contact) => {
  selectedContact.value = contact
  // 选择联系人时重置未读计数
  if (contact.unreadCount > 0) {
    contact.unreadCount = 0
  }
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return `${date.getMonth() + 1}-${date.getDate()}`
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
        data.senderId === contact.recruiterId) {
      contact.unreadCount++
    }
  }
}

onMounted(() => {
  fetchContacts()
  
  // 初始化WebSocket连接
  webSocketManager.init(currentUserId.value)
  
  // 注册消息处理器
  webSocketManager.registerHandler('chat', handleChatMessage, 'messages-page')
  webSocketManager.registerHandler('init_ack', (data) => {
    console.log('Messages页面收到初始化确认:', data)
  }, 'messages-page')
})

onUnmounted(() => { 
  // 移除消息处理器
  webSocketManager.removeHandlers('messages-page')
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

.contact-card, .chat-window-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  border: 1px solid #f0f0f0;
  border-radius: 12px;
}

.contact-card :deep(.el-card__header) {
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.card-header {
  display: flex;
  flex-direction: column;
  gap: 16px;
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

.empty-state {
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
}
</style>
