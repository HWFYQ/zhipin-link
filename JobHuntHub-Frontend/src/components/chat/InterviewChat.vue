<template>
  <div class="interview-chat-container">
    <div class="chat-header">
      <div class="header-left">
        <div class="avatar-wrapper">
          <el-avatar :size="42" :src="displayOtherUserAvatar" class="header-avatar" />
          <div class="online-indicator"></div>
        </div>
        <div class="header-info">
          <span class="user-name">{{ otherUserName }}</span>
          <div class="status-info">
            <span class="status-dot"></span>
            <span class="status-text">实时在线</span>
          </div>
        </div>
      </div>
      <div class="header-right">
        <el-tooltip content="清除未读" placement="bottom">
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="unread-badge">
            <el-button class="action-btn" circle @click="markAllAsRead">
              <el-icon><Bell /></el-icon>
            </el-button>
          </el-badge>
        </el-tooltip>
      </div>
    </div>
    
    <div class="chat-body" ref="chatBodyRef">
      <div v-if="loading" class="chat-loading">
        <el-skeleton :rows="8" animated />
      </div>
      
      <template v-else>
        <div v-if="messages.length === 0" class="empty-chat">
          <div class="empty-icon-wrapper">
            <el-icon :size="60"><ChatSquare /></el-icon>
          </div>
          <p class="empty-text">开始你们的对话吧</p>
          <span class="empty-subtext">发送一条消息，让沟通更有温度</span>
        </div>
        
        <div v-else class="message-list">
          <div 
            v-for="(message, index) in messages" 
            :key="message.id || index"
            :class="['message-group', { 'my-message': message.senderId === currentUserId }]"
          >
            <div v-if="shouldShowTime(index)" class="time-divider">
              <span class="time-inner">{{ formatTime(message.createTime) }}</span>
            </div>

            <div class="message-item">
              <div class="message-avatar">
                <el-avatar 
                  :size="40" 
                  :src="message.senderId === currentUserId ? currentUserAvatar : displayOtherUserAvatar" 
                  class="avatar-shadow"
                />
              </div>
              <div class="message-bubble-wrapper">
                <div class="message-bubble">
                  <div class="message-text">{{ message.content }}</div>
                </div>
                <div class="message-status-line" v-if="message.senderId === currentUserId">
                  <span class="read-status" :class="{ 'is-read': message.isRead }">
                    {{ message.isRead ? '已读' : '已发送' }}
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </template>
    </div>
    
    <div class="chat-footer">
      <div class="footer-toolbar">
        <div class="toolbar-left">
          <el-popover
            placement="top-start"
            :width="320"
            trigger="click"
            popper-class="modern-emoji-popover"
            :append-to-body="true"
          >
            <template #reference>
              <div class="tool-btn">
                <el-icon :size="20"><Sugar /></el-icon>
                <span>表情</span>
              </div>
            </template>
            <div class="emoji-container">
              <div class="emoji-header">选择表情</div>
              <div class="emoji-grid">
                <span 
                  v-for="emoji in emojis" 
                  :key="emoji" 
                  class="emoji-tile"
                  @click="addEmoji(emoji)"
                >
                  {{ emoji }}
                </span>
              </div>
            </div>
          </el-popover>
          
          <el-popover
            placement="top-start"
            :width="280"
            trigger="click"
            popper-class="modern-emoji-popover"
          >
            <template #reference>
              <div class="tool-btn">
                <el-icon :size="20"><ChatDotRound /></el-icon>
                <span>常用语</span>
              </div>
            </template>
            <div class="phrase-container">
              <div class="phrase-header">快捷常用语</div>
              <div class="phrase-list">
                <div 
                  v-for="phrase in phrases" 
                  :key="phrase" 
                  class="phrase-item"
                  @click="addPhrase(phrase)"
                >
                  {{ phrase }}
                </div>
              </div>
            </div>
          </el-popover>
        </div>
      </div>
      
      <div class="input-container">
        <el-input
          v-model="newMessage"
          type="textarea"
          :rows="4"
          placeholder="在此输入您的消息，按 Enter 发送..."
          resize="none"
          @keydown.enter.prevent="handleEnterKey"
          class="modern-chat-input"
        />
        <div class="input-actions">
          <span class="keyboard-hint"><b>Shift + Enter</b> 换行</span>
          <el-button 
            type="primary" 
            :disabled="!newMessage.trim()"
            @click="handleSendMessage"
            class="send-massive-btn"
          >
            发送消息
            <el-icon class="el-icon--right"><Promotion /></el-icon>
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, watch, onUnmounted, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { getChatHistoryApi, markMessagesAsReadApi, getUnreadCountApi } from '@/api/chat'
import { ElMessage } from 'element-plus'
import { Promotion, Bell, Sugar, ChatDotRound, ChatSquare } from '@element-plus/icons-vue'
import { formatAvatarUrl } from '@/utils/url'
import webSocketManager from '@/utils/websocket'

const props = defineProps({
  interviewId: {
    type: [Number, String],
    required: true
  },
  otherUserId: {
    type: [Number, String],
    required: true
  },
  otherUserName: {
    type: String,
    default: '面试官'
  },
  otherUserAvatar: {
    type: String,
    default: ''
  }
})

const userStore = useUserStore()
const currentUserId = ref(userStore.user?.id || userStore.userId)
const currentUserAvatar = computed(() => formatAvatarUrl(userStore.user?.avatar))

const displayOtherUserAvatar = computed(() => formatAvatarUrl(props.otherUserAvatar))

const messages = ref([])
const newMessage = ref('')
const loading = ref(false)
const unreadCount = ref(0)
const chatBodyRef = ref(null)

const emojis = ['😊', '😂', '🤣', '😍', '😒', '😘', '😁', '😉', '😜', '😎', '😭', '😱', '👍', '👎', '👌', '🤝', '🙏', '🔥', '✨', '💯', '🎉', '💡', '🚀', '✅', '❌', '❓', '⭐', '🎈', '🎁']
const phrases = [
  '您好，我已经准备好参加面试了。',
  '感谢贵司给予的面试机会。',
  '请问面试大概需要多长时间？',
  '面试结束后，大概多久会有结果通知？',
  '不好意思，我这边网络可能有点延迟。',
  '非常感谢您的解答。'
]

// 获取聊天记录
const fetchMessages = async () => {
  if (!props.interviewId) return
  try {
    const res = await getChatHistoryApi(props.interviewId)
    if (res.code === 200 || res.success) {
      messages.value = res.data || []
      scrollToBottom()
      if (messages.value.length > 0) markAllAsRead()
    }
  } catch (error) {
    console.error('Fetch error:', error)
  }
}

// 确保WebSocket连接已初始化
const ensureWebSocketConnected = () => {
  webSocketManager.init(currentUserId.value)
}

// 发送消息
const handleSendMessage = async () => {
  if (!newMessage.value.trim()) return
  
  // 确保WebSocket连接已建立
  ensureWebSocketConnected()
  
  const content = newMessage.value.trim()
  const messageData = {
    type: 'chat',
    interviewId: props.interviewId,
    senderId: currentUserId.value,
    receiverId: props.otherUserId,
    content: content,
    messageType: 0,
    senderName: userStore.userInfo?.name || '我'
  }
  
  const tempId = `temp-${Date.now()}`
  const tempMessage = { 
    ...messageData, 
    id: tempId, 
    createTime: new Date().toISOString(), 
    isRead: 0 
  }
  
  messages.value.push(tempMessage)
  newMessage.value = ''
  scrollToBottom()
  
  try {
    // 通过WebSocketManager发送消息
    webSocketManager.send(messageData)
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error('发送失败，请重试')
    messages.value = messages.value.filter(msg => msg.id !== tempId)
    newMessage.value = content
  }
}

const handleEnterKey = (e) => {
  if (!e.shiftKey) handleSendMessage()
}

const addEmoji = (emoji) => newMessage.value += emoji
const addPhrase = (phrase) => newMessage.value = phrase

const markAllAsRead = async () => {
  try {
    await markMessagesAsReadApi(props.interviewId)
    unreadCount.value = 0
  } catch (e) {}
}

const scrollToBottom = async () => {
  await nextTick()
  if (chatBodyRef.value) {
    chatBodyRef.value.scrollTo({ top: chatBodyRef.value.scrollHeight, behavior: 'smooth' })
  }
}

const formatTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const h = date.getHours().toString().padStart(2, '0')
  const m = date.getMinutes().toString().padStart(2, '0')
  return `${h}:${m}`
}

const shouldShowTime = (index) => {
  if (index === 0) return true
  const curr = new Date(messages.value[index].createTime)
  const prev = new Date(messages.value[index - 1].createTime)
  return (curr - prev) > 5 * 60 * 1000
}

// 处理聊天消息
const handleChatMessage = (data) => {
  // 检查是否是当前聊天的消息
  if (data.interviewId == props.interviewId) {
    // 检查消息是否已存在（避免重复）
    const existingMsg = messages.value.find(msg => 
      // 检查ID是否相同或者是否为临时消息
      (msg.id === data.id) || 
      (msg.id && msg.id.toString().startsWith('temp-') && 
       msg.senderId === data.senderId && 
       msg.content === data.content && 
       Math.abs(new Date(msg.createTime) - new Date(data.createTime)) < 5000)
    )
    
    if (existingMsg && existingMsg.id.toString().startsWith('temp-')) {
      // 如果是临时消息，更新为真实消息
      const index = messages.value.findIndex(m => m.id === existingMsg.id)
      if (index !== -1) {
        messages.value[index] = data
      }
    } else if (!existingMsg) {
      // 如果不是重复消息，添加到消息列表
      messages.value.push(data)
      scrollToBottom()
      
      // 如果是对方发送的消息，标记为已读
      if (data.senderId == props.otherUserId) {
        markAllAsRead()
      }
    }
  }
}



// 获取未读消息数
const getUnreadCount = async () => {
  try {
    const res = await getUnreadCountApi(props.interviewId)
    if (res.code === 200 || res.success) {
      unreadCount.value = res.data || 0
    }
  } catch (e) {}
}

onMounted(() => {
  // 确保WebSocket连接已初始化
  ensureWebSocketConnected()
  
  // 注册消息处理器
  webSocketManager.registerHandler('chat', handleChatMessage, `interview-chat-${props.interviewId}`)
  webSocketManager.registerHandler('init_ack', (data) => {
    console.log('InterviewChat组件收到初始化确认:', data)
  }, `interview-chat-${props.interviewId}`)
  
  // 立即获取历史消息，不等待WebSocket响应
  loading.value = true
  fetchMessages().finally(() => loading.value = false)
  
  // 获取未读消息数
  getUnreadCount()
})

onUnmounted(() => { 
  // 移除消息处理器
  webSocketManager.removeHandlers(`interview-chat-${props.interviewId}`)
})

watch(() => props.interviewId, () => fetchMessages())
</script>

<style scoped>
.interview-chat-container {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  background: #ffffff;
  border-radius: 24px;
  overflow: hidden;
  width: 100%;
  box-sizing: border-box;
  max-height: 100%;
}

/* Header */
.chat-header {
  height: 72px;
  background: #ffffff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  border-bottom: 1px solid #f1f5f9;
  z-index: 10;
  width: 100%;
  box-sizing: border-box;
}

.chat-body {
  flex: 1;
  padding: 32px;
  background-color: #f8fafc;
  overflow-y: auto;
  width: 100%;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.message-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
  width: 100%;
}

.message-group {
  display: flex;
  flex-direction: column;
  width: 100%;
}

.message-item {
  display: flex;
  gap: 14px;
  max-width: 85%;
  animation: fadeIn 0.4s ease;
  width: fit-content;
}

.my-message .message-item {
  flex-direction: row-reverse;
  align-self: flex-end;
}

.message-bubble-wrapper {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 12px;
  background: #ffffff;
  color: #334155;
  font-size: 14px;
  line-height: 1.5;
  border: 1px solid #e2e8f0;
  position: relative;
  word-break: break-word;
  width: fit-content;
  max-width: 100%;
  box-sizing: border-box;
}

.my-message .message-bubble {
  background: var(--primary-color);
  color: #ffffff;
  border: none;
}

.message-status-line {
  display: flex;
  justify-content: flex-end;
}

.read-status {
  font-size: 11px;
  color: #bfbfbf;
}

.read-status.is-read {
  color: var(--primary-color);
}

.chat-footer {
  background: #ffffff;
  border-top: 1px solid #f1f5f9;
  padding: 24px 32px;
  width: 100%;
  box-sizing: border-box;
}

.footer-toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.toolbar-left {
  display: flex;
  gap: 16px;
}

.tool-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 12px;
  cursor: pointer;
  color: #595959;
  transition: all 0.2s;
  background: #f8f9fa;
}

.tool-btn:hover {
  background: #f0f7ff;
  color: var(--primary-color);
}

.tool-btn span {
  font-size: 13px;
  font-weight: 500;
}

.input-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
  background: #f9fbff;
  border-radius: 16px;
  padding: 8px;
  border: 1px solid #eef2f7;
  transition: all 0.3s;
}

.input-container:focus-within {
  border-color: var(--primary-color);
  background: #ffffff;
  box-shadow: 0 4px 20px rgba(255, 106, 0, 0.08);
}

.modern-chat-input :deep(.el-textarea__inner) {
  border: none;
  background: transparent;
  padding: 12px;
  box-shadow: none !important;
  font-size: 15px;
  color: #262626;
  line-height: 1.5;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 8px 8px;
}

.keyboard-hint {
  font-size: 12px;
  color: #bfbfbf;
}

.send-massive-btn {
  height: 44px;
  padding: 0 28px;
  border-radius: 14px;
  font-weight: 600;
  letter-spacing: 0.5px;
  background: linear-gradient(135deg, var(--primary-color) 0%, #337ecc 100%);
  border: none;
  box-shadow: 0 4px 15px rgba(255, 106, 0, 0.25);
}

/* Emoji Popover Styles */
.emoji-container {
  padding: 12px;
  max-height: 300px;
  overflow-y: auto;
}

.emoji-header, .phrase-header {
  font-size: 13px;
  font-weight: 600;
  color: #8c8c8c;
  margin-bottom: 12px;
  padding-left: 4px;
  position: sticky;
  top: 0;
  background: #fff;
  z-index: 1;
  padding-bottom: 8px;
}

.emoji-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
  max-height: 250px;
  overflow-y: auto;
}

.emoji-tile {
  font-size: 22px;
  cursor: pointer;
  text-align: center;
  padding: 6px;
  border-radius: 8px;
  transition: all 0.2s;
}

.emoji-tile:hover {
  background: #f0f7ff;
  transform: scale(1.15);
}

.phrase-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
  max-height: 250px;
  overflow-y: auto;
}

.phrase-item {
  padding: 12px 16px;
  font-size: 14px;
  color: #434343;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  background: rgba(255, 255, 255, 0.5);
  border: 1px solid transparent;
}

.phrase-item:hover {
  background: #ffffff;
  border-color: rgba(255, 106, 0, 0.2);
  color: var(--primary-color);
  transform: translateX(4px);
  box-shadow: 0 4px 12px rgba(255, 106, 0, 0.08);
}

.empty-chat {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.empty-icon-wrapper {
  width: 100px;
  height: 100px;
  background: #f0f7ff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--primary-color);
  margin-bottom: 20px;
}

.empty-text {
  font-size: 18px;
  font-weight: 700;
  color: #262626;
  margin: 0;
}

.empty-subtext {
  font-size: 14px;
  color: #8c8c8c;
  margin-top: 8px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-name {
  font-size: 18px;
  font-weight: 700;
  color: #0f172a;
  letter-spacing: -0.3px;
}

.status-info {
  display: flex;
  align-items: center;
  gap: 6px;
  background: #f0fdf4;
  padding: 4px 10px;
  border-radius: 99px;
  border: 1px solid #dcfce7;
}

.status-dot {
  width: 6px;
  height: 6px;
  background-color: #22c55e;
  border-radius: 50%;
  box-shadow: 0 0 0 2px rgba(34, 197, 94, 0.2);
}

.status-text {
  font-size: 12px;
  font-weight: 600;
  color: #15803d;
}

/* Custom Scrollbar */
.chat-body::-webkit-scrollbar {
  width: 6px;
}
.chat-body::-webkit-scrollbar-thumb {
  background: #e8e8e8;
  border-radius: 3px;
}
.chat-body::-webkit-scrollbar-track {
  background: transparent;
}
</style>

