<template>
  <div class="ai-generating-indicator" v-if="visible">
    <!-- 主要指示器 -->
    <div class="main-indicator">
      <div class="loading-wrapper">
        <div class="ai-brain">
          <div class="brain-core"></div>
          <div class="brain-pulse pulse-1"></div>
          <div class="brain-pulse pulse-2"></div>
          <div class="brain-pulse pulse-3"></div>
        </div>
        <div class="loading-dots">
          <span class="dot dot-1"></span>
          <span class="dot dot-2"></span>
          <span class="dot dot-3"></span>
        </div>
      </div>
      
      <div class="status-text">
        <h3 class="main-text">{{ statusText }}</h3>
        <p class="sub-text">{{ subText }}</p>
      </div>
    </div>

    <!-- 进度信息 -->
    <div class="progress-info" v-if="showProgress">
      <div class="progress-item">
        <span class="label">耗时:</span>
        <span class="value">{{ formatDuration(elapsed) }}</span>
      </div>
      <div class="progress-item" v-if="tokenUsed > 0">
        <span class="label">Token:</span>
        <span class="value">{{ tokenUsed }}</span>
      </div>
      <div class="progress-item" v-if="estimatedRemaining">
        <span class="label">预计剩余:</span>
        <span class="value">{{ formatDuration(estimatedRemaining) }}</span>
      </div>
    </div>

    <!-- 取消按钮 -->
    <div class="action-buttons" v-if="showCancelButton">
      <el-button 
        size="small" 
        @click="handleCancel"
        class="cancel-button"
      >
        取消生成
      </el-button>
    </div>

    <!-- 趣味提示 -->
    <div class="fun-tips" v-if="showTips && currentTip">
      <el-icon class="tip-icon"><Opportunity /></el-icon>
      <span class="tip-text">{{ currentTip }}</span>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElButton, ElIcon } from 'element-plus'
import { Opportunity } from '@element-plus/icons-vue'

// Props
const props = defineProps({
  // 是否显示指示器
  visible: {
    type: Boolean,
    default: false
  },
  // 生成类型
  generateType: {
    type: String,
    default: 'POST_CONTENT'
  },
  // 自定义状态文本
  customStatusText: {
    type: String,
    default: ''
  },
  // 是否显示进度信息
  showProgress: {
    type: Boolean,
    default: true
  },
  // 是否显示取消按钮
  showCancelButton: {
    type: Boolean,
    default: true
  },
  // 是否显示趣味提示
  showTips: {
    type: Boolean,
    default: true
  },
  // 已使用的token数量
  tokenUsed: {
    type: Number,
    default: 0
  },
  // 预计剩余时间（毫秒）
  estimatedRemaining: {
    type: Number,
    default: 0
  }
})

// Emits
const emit = defineEmits(['cancel'])

// 响应式数据
const elapsed = ref(0)
const currentTip = ref('')
const timer = ref(null)
const tipTimer = ref(null)

// 计算属性
const statusText = computed(() => {
  if (props.customStatusText) {
    return props.customStatusText
  }
  
  const typeTexts = {
    'POST_CONTENT': 'AI正在创作内容',
    'POST_SUMMARY': 'AI正在生成摘要',
    'POST_TAGS': 'AI正在生成标签',
    'GENERAL_CONTENT': 'AI正在思考'
  }
  
  return typeTexts[props.generateType] || 'AI正在工作'
})

const subText = computed(() => {
  const typeSubTexts = {
    'POST_CONTENT': '正在分析您的需求，创作高质量内容...',
    'POST_SUMMARY': '正在提取关键信息，生成精炼摘要...',
    'POST_TAGS': '正在分析内容主题，生成相关标签...',
    'GENERAL_CONTENT': '正在处理您的请求...'
  }
  
  return typeSubTexts[props.generateType] || '请稍候，AI正在处理中...'
})

// 趣味提示
const funTips = [
  '💡 AI正在调用全宇宙的知识库',
  '🧠 人工神经元正在高速运转',
  '✨ 创意火花正在碰撞',
  '📚 正在翻阅数百万份文档',
  '🎨 文字艺术家正在创作',
  '🔍 正在寻找最佳的表达方式',
  '⚡ 灵感闪电即将到来',
  '🌟 优质内容即将诞生',
  '🎯 正在精确匹配您的需求',
  '🚀 内容火箭正在准备发射'
]

// 方法
const startTiming = () => {
  elapsed.value = 0
  timer.value = setInterval(() => {
    elapsed.value += 100
  }, 100)
}

const stopTiming = () => {
  if (timer.value) {
    clearInterval(timer.value)
    timer.value = null
  }
}

const startTips = () => {
  // 立即显示一个提示
  currentTip.value = funTips[Math.floor(Math.random() * funTips.length)]
  
  // 每3秒切换一个提示
  tipTimer.value = setInterval(() => {
    currentTip.value = funTips[Math.floor(Math.random() * funTips.length)]
  }, 3000)
}

const stopTips = () => {
  if (tipTimer.value) {
    clearInterval(tipTimer.value)
    tipTimer.value = null
  }
  currentTip.value = ''
}

const formatDuration = (ms) => {
  const seconds = Math.floor(ms / 1000)
  const minutes = Math.floor(seconds / 60)
  
  if (minutes > 0) {
    return `${minutes}分${seconds % 60}秒`
  } else {
    return `${seconds}秒`
  }
}

const handleCancel = () => {
  emit('cancel')
}

// 监听可见性变化
const handleVisibilityChange = () => {
  if (props.visible) {
    startTiming()
    if (props.showTips) {
      startTips()
    }
  } else {
    stopTiming()
    stopTips()
  }
}

// 生命周期
onMounted(() => {
  if (props.visible) {
    handleVisibilityChange()
  }
})

onUnmounted(() => {
  stopTiming()
  stopTips()
})

// 监听props变化
import { watch } from 'vue'
watch(() => props.visible, handleVisibilityChange)
</script>

<style scoped>
.ai-generating-indicator {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 32px;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  max-width: 400px;
  margin: 0 auto;
}

.main-indicator {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 24px;
}

.loading-wrapper {
  position: relative;
  margin-bottom: 20px;
}

.ai-brain {
  position: relative;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.brain-core {
  width: 32px;
  height: 32px;
  background: linear-gradient(45deg, #667eea, #764ba2);
  border-radius: 50%;
  animation: pulse-core 2s ease-in-out infinite;
}

.brain-pulse {
  position: absolute;
  border: 2px solid rgba(102, 126, 234, 0.3);
  border-radius: 50%;
  animation: pulse-expand 2s ease-out infinite;
}

.pulse-1 {
  width: 40px;
  height: 40px;
  animation-delay: 0s;
}

.pulse-2 {
  width: 50px;
  height: 50px;
  animation-delay: 0.5s;
}

.pulse-3 {
  width: 60px;
  height: 60px;
  animation-delay: 1s;
}

.loading-dots {
  position: absolute;
  bottom: -16px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 4px;
}

.dot {
  width: 6px;
  height: 6px;
  background: #667eea;
  border-radius: 50%;
  animation: dot-bounce 1.4s ease-in-out infinite;
}

.dot-2 {
  animation-delay: 0.2s;
}

.dot-3 {
  animation-delay: 0.4s;
}

.status-text {
  text-align: center;
}

.main-text {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.sub-text {
  font-size: 14px;
  color: #606266;
  margin: 0;
  line-height: 1.4;
}

.progress-info {
  display: flex;
  gap: 20px;
  justify-content: center;
  margin-bottom: 20px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 8px;
  backdrop-filter: blur(10px);
}

.progress-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.progress-item .label {
  font-size: 12px;
  color: #909399;
}

.progress-item .value {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.action-buttons {
  margin-bottom: 16px;
}

.cancel-button {
  --el-button-text-color: #f56c6c;
  --el-button-border-color: #f56c6c;
  --el-button-hover-text-color: #ffffff;
  --el-button-hover-bg-color: #f56c6c;
}

.fun-tips {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: rgba(103, 194, 58, 0.1);
  border: 1px solid rgba(103, 194, 58, 0.2);
  border-radius: 20px;
  animation: tip-fade-in 0.5s ease-in-out;
}

.tip-icon {
  color: var(--primary-color);
  font-size: 16px;
}

.tip-text {
  font-size: 13px;
  color: var(--primary-color);
  font-weight: 500;
}

/* 动画 */
@keyframes pulse-core {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

@keyframes pulse-expand {
  0% {
    transform: scale(0.8);
    opacity: 1;
  }
  100% {
    transform: scale(1.2);
    opacity: 0;
  }
}

@keyframes dot-bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateY(0);
  }
  40% {
    transform: translateY(-8px);
  }
  60% {
    transform: translateY(-4px);
  }
}

@keyframes tip-fade-in {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 响应式设计 */
@media (max-width: 480px) {
  .ai-generating-indicator {
    padding: 24px 16px;
    max-width: 90vw;
  }
  
  .progress-info {
    gap: 12px;
  }
  
  .fun-tips {
    padding: 8px 12px;
  }
  
  .tip-text {
    font-size: 12px;
  }
}
</style>
