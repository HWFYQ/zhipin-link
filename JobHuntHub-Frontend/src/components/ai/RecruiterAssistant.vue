<template>
  <div class="recruiter-assistant">
    <!-- 浮标按钮 -->
    <div 
      v-show="!isOpen" 
      class="assistant-float-btn"
      @click="toggleAssistant"
    >
      <el-icon :size="24"><Service /></el-icon>
      <div v-if="hasUnreadMessage" class="unread-dot"></div>
    </div>

    <!-- 聊天窗口 -->
    <transition name="slide-up">
      <div v-show="isOpen" class="assistant-chat-window">
        <!-- 头部 -->
        <div class="chat-header">
          <div class="header-info">
            <el-icon class="robot-icon"><Service /></el-icon>
            <div class="header-text">
              <span class="title">{{ props.title }}</span>
              <span class="subtitle">{{ isLoading ? '正在思考...' : props.subtitle }}</span>
            </div>
          </div>
          <div class="header-actions">
            <el-button 
              class="minimize-btn" 
              circle 
              size="small"
              @click="toggleAssistant"
            >
              <el-icon><ArrowDown /></el-icon>
            </el-button>
          </div>
        </div>

        <!-- 消息列表 -->
        <div class="chat-messages" ref="messagesContainer">
          <div v-if="messages.length === 0" class="welcome-message">
            <div class="welcome-icon">
              <el-icon :size="32"><ChatDotRound /></el-icon>
            </div>
            <p class="welcome-text">您好！我是您的专属AI助手</p>
            <p class="welcome-subtext">我可以帮您：职位搜索建议、简历优化、面试问题准备等</p>
          </div>
          
          <div 
            v-for="(message, index) in messages" 
            :key="index"
            :class="['message-item', message.role]"
          >
            <div class="message-avatar">
              <el-icon v-if="message.role === 'assistant'"><Service /></el-icon>
              <el-icon v-else><User /></el-icon>
            </div>
            <div class="message-content">
              <div class="message-bubble">
                <div
                  v-if="!(isLoading && message.role === 'assistant' && index === messages.length - 1 && !message.content)"
                  class="message-text"
                  v-html="formatMessage(message.content)"
                ></div>
                <div
                  v-else
                  class="typing-indicator"
                >
                  <span></span>
                  <span></span>
                  <span></span>
                </div>
              </div>
              <div class="message-time">{{ message.time }}</div>
            </div>
          </div>
        </div>

        <!-- 快捷操作 -->
        <div class="quick-actions" v-if="messages.length === 0">
          <div class="quick-action-item" @click="sendQuickMessage('如何撰写一个吸引人的前端工程师职位描述？')">
            <el-icon><Edit /></el-icon>
            <span>撰写职位描述</span>
          </div>
          <div class="quick-action-item" @click="sendQuickMessage('请为Java开发工程师岗位生成5个面试问题')">
            <el-icon><QuestionFilled /></el-icon>
            <span>生成面试问题</span>
          </div>
          <div class="quick-action-item" @click="sendQuickMessage('如何评估候选人的技术能力？')">
            <el-icon><DataAnalysis /></el-icon>
            <span>候选人评估</span>
          </div>
        </div>

        <!-- 输入框 -->
        <div class="chat-input">
          <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="2"
            placeholder="请输入您的问题..."
            resize="none"
            @keydown.enter.prevent="handleSendMessage"
            :disabled="isLoading"
          />
          <el-button 
            type="primary" 
            :disabled="!inputMessage.trim() || isLoading"
            @click="handleSendMessage"
            class="send-btn"
          >
            <el-icon><Promotion /></el-icon>
          </el-button>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, watch, onBeforeUnmount, nextTick } from 'vue'
import { 
  Service, ArrowDown, ChatDotRound, User, Edit, 
  QuestionFilled, DataAnalysis, Promotion 
} from '@element-plus/icons-vue'

const props = defineProps({
  title: { type: String, default: 'AI助手' },
  subtitle: { type: String, default: '随时为您服务' },
  endpoint: { type: String, default: '/api/ai/chat-stream' },
  chatIdPrefix: { type: String, default: 'chat' }
})

// 响应式数据
const isOpen = ref(false)
const isLoading = ref(false)
const hasUnreadMessage = ref(false)
const inputMessage = ref('')
const messages = ref([])
const messagesContainer = ref(null)

// 生成唯一的聊天ID
const chatId = ref(`${props.chatIdPrefix}-${Date.now()}`)

watch(
  () => props.chatIdPrefix,
  (prefix) => {
    chatId.value = `${prefix}-${Date.now()}`
  }
)

// SSE 连接
let eventSource = null

// 切换助手显示状态
const toggleAssistant = () => {
  isOpen.value = !isOpen.value
  if (isOpen.value) {
    hasUnreadMessage.value = false
    nextTick(() => {
      scrollToBottom()
    })
  }
}

// 发送快捷消息
const sendQuickMessage = (message) => {
  inputMessage.value = message
  handleSendMessage()
}

// 发送消息
const handleSendMessage = () => {
  if (!inputMessage.value.trim() || isLoading.value) return
  
  const userMessage = inputMessage.value.trim()
  inputMessage.value = ''
  
  // 添加用户消息
  messages.value.push({
    role: 'user',
    content: userMessage,
    time: new Date().toLocaleTimeString()
  })
  
  scrollToBottom()
  
  // 关闭旧连接
  if (eventSource) {
    eventSource.close()
  }
  
  isLoading.value = true
  
  // 创建空的AI消息
  const aiMessageIndex = messages.value.length
  messages.value.push({
    role: 'assistant',
    content: '',
    time: new Date().toLocaleTimeString()
  })
  
  // 建立SSE连接
  const url = `${props.endpoint}?message=${encodeURIComponent(userMessage)}&chatId=${chatId.value}`
  eventSource = new EventSource(url)
  
  // 接收流式数据
  eventSource.onmessage = (event) => {
    const data = event.data
    if (data && data !== '[DONE]') {
      messages.value[aiMessageIndex].content += data
      scrollToBottom()
    }
    
    if (data === '[DONE]') {
      isLoading.value = false
      eventSource.close()
      eventSource = null
      
      // 如果窗口未打开，显示未读提示
      if (!isOpen.value) {
        hasUnreadMessage.value = true
      }
    }
  }
  
  // 错误处理
  eventSource.onerror = (error) => {
    console.error('AI助手连接失败', error)
    if (messages.value[aiMessageIndex]?.content === '') {
      messages.value[aiMessageIndex].content = '抱歉，服务暂时不可用，请稍后重试'
    }
    isLoading.value = false
    if (eventSource) {
      eventSource.close()
      eventSource = null
    }
  }
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

// 格式化消息内容
const formatMessage = (content) => {
  return content
    .replace(/\n/g, '<br>')
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
    .replace(/\*(.*?)\*/g, '<em>$1</em>')
}

// 组件卸载时清理连接
onBeforeUnmount(() => {
  if (eventSource) {
    eventSource.close()
  }
})
</script>

<style scoped>
.recruiter-assistant {
  position: fixed;
  bottom: 24px;
  right: 24px;
  z-index: 3000;
}

/* 浮标按钮 */
.assistant-float-btn {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  cursor: pointer;
  box-shadow: 0 4px 20px rgba(255, 106, 0, 0.3);
  transition: all 0.3s ease;
  position: relative;
}

.assistant-float-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 25px rgba(255, 106, 0, 0.4);
}

.unread-dot {
  position: absolute;
  top: 8px;
  right: 8px;
  width: 12px;
  height: 12px;
  background: #ff4757;
  border-radius: 50%;
  border: 2px solid white;
}

/* 聊天窗口 */
.assistant-chat-window {
  width: 380px;
  height: 500px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  margin-bottom: 16px;
}

/* 头部 */
.chat-header {
  padding: 16px 20px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.robot-icon {
  font-size: 24px;
}

.header-text .title {
  font-size: 16px;
  font-weight: 600;
  display: block;
}

.header-text .subtitle {
  font-size: 12px;
  opacity: 0.9;
}

.minimize-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
}

/* 消息列表 */
.chat-messages {
  flex: 1;
  padding: 16px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.welcome-message {
  text-align: center;
  padding: 20px;
  color: #666;
}

.welcome-icon {
  color: var(--primary-color);
  margin-bottom: 12px;
}

.welcome-text {
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 8px 0;
  color: #333;
}

.welcome-subtext {
  font-size: 14px;
  margin: 0;
  line-height: 1.5;
}

.message-item {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  flex-shrink: 0;
}

.message-item.assistant .message-avatar {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  color: white;
}

.message-item.user .message-avatar {
  background: #f0f0f0;
  color: #666;
}

.message-content {
  max-width: 70%;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 16px;
  word-break: break-word;
  line-height: 1.5;
}

.message-item.assistant .message-bubble {
  background: #f8f9ff;
  border: 1px solid #e8ebff;
}

.message-item.user .message-bubble {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  color: white;
}

.message-bubble.loading {
  background: #f8f9ff;
  border: 1px solid #e8ebff;
}

.message-time {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
  text-align: right;
}

.message-item.assistant .message-time {
  text-align: left;
}

/* 加载动画 */
.typing-indicator {
  display: flex;
  gap: 4px;
  align-items: center;
}

.typing-indicator span {
  width: 6px;
  height: 6px;
  background: var(--primary-color);
  border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 80%, 100% {
    transform: scale(0.8);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

/* 快捷操作 */
.quick-actions {
  padding: 0 16px 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.quick-action-item {
  padding: 12px 16px;
  background: #f0f8ff;
  border: 1px solid #d6e9ff;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: var(--primary-color);
}

.quick-action-item:hover {
  background: #e6f4ff;
  transform: translateY(-1px);
}

/* 输入框 */
.chat-input {
  padding: 16px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.chat-input :deep(.el-textarea__inner) {
  border-radius: 12px;
  border: 1px solid #e8ebff;
  resize: none;
}

.chat-input :deep(.el-textarea__inner):focus {
  border-color: var(--primary-color);
}

.send-btn {
  height: 40px;
  border-radius: 12px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  border: none;
}

/* 滚动条样式 */
.chat-messages::-webkit-scrollbar {
  width: 4px;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: #ddd;
  border-radius: 2px;
}

.chat-messages::-webkit-scrollbar-track {
  background: transparent;
}

/* 动画 */
.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.3s ease;
}

.slide-up-enter-from {
  transform: translateY(20px);
  opacity: 0;
}

.slide-up-leave-to {
  transform: translateY(20px);
  opacity: 0;
}

/* 响应式 */
@media (max-width: 480px) {
  .assistant-chat-window {
    width: calc(100vw - 32px);
    height: 400px;
  }
  
  .recruiter-assistant {
    right: 16px;
    bottom: 16px;
  }
}
</style>
