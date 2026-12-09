<template>
  <div class="ai-result-preview" v-if="visible">
    <div class="preview-header">
      <div class="header-left">
        <h3 class="title">
          <el-icon class="title-icon"><MagicStick /></el-icon>
          AI生成结果
        </h3>
        <div class="metadata" v-if="result">
          <span class="type-badge">{{ getTypeLabel(result.type) }}</span>
          <span class="model-info" v-if="result.model">{{ result.model }}</span>
          <span class="duration" v-if="result.duration">{{ formatDuration(result.duration) }}</span>
        </div>
      </div>
      <div class="header-actions">
        <el-button
          size="small"
          type="info"
          class="toggle-edit-btn"
          @click="toggleEdit"
        >
          <el-icon>
            <component :is="isEditing ? View : Edit" />
          </el-icon>
          {{ isEditing ? '预览' : '编辑' }}
        </el-button>
        <el-button
          size="small"
          :icon="Close"
          @click="handleClose"
        >
          关闭
        </el-button>
      </div>
    </div>

    <div class="preview-content">
      <!-- 编辑模式 -->
      <div v-if="isEditing" class="edit-mode">
        <el-input
          v-model="editContent"
          type="textarea"
          :rows="calculateRows(editContent)"
          placeholder="编辑生成的内容..."
          show-word-limit
          :maxlength="5000"
          class="edit-textarea"
        />
        <div class="edit-actions">
          <el-button size="small" @click="resetContent">恢复原文</el-button>
          <el-button size="small" type="primary" @click="saveEdit">保存修改</el-button>
        </div>
      </div>

      <!-- 预览模式 -->
      <div v-else class="preview-mode">
        <div class="content-display" v-html="formattedContent"></div>
        
        <!-- Token使用情况 -->
        <div class="usage-info" v-if="result && result.usage">
          <div class="usage-item">
            <span class="usage-label">输入:</span>
            <span class="usage-value">{{ result.usage.promptTokens }} tokens</span>
          </div>
          <div class="usage-item">
            <span class="usage-label">输出:</span>
            <span class="usage-value">{{ result.usage.completionTokens }} tokens</span>
          </div>
          <div class="usage-item total">
            <span class="usage-label">总计:</span>
            <span class="usage-value">{{ result.usage.totalTokens }} tokens</span>
          </div>
        </div>
      </div>
    </div>

    <div class="preview-footer">
      <div class="footer-left">
        <el-button
          size="small"
          :icon="RefreshRight"
          @click="handleRegenerate"
          :disabled="regenerating"
        >
          {{ regenerating ? '重新生成中...' : '重新生成' }}
        </el-button>
        <el-button
          size="small"
          type="primary"
          :icon="CopyDocument"
          @click="handleCopy"
        >
          复制内容
        </el-button>
      </div>
      
      <div class="footer-right">
        <el-button
          type="info"
          size="small"
          @click="handleClose"
        >
          关闭
        </el-button>
      </div>
    </div>

    <!-- 评价反馈 -->
    <div class="feedback-section" v-if="showFeedback">
      <div class="feedback-title">对这次生成结果满意吗？</div>
      <div class="feedback-actions">
        <el-button
          size="small"
          type="primary"
          :icon="Check"
          @click="handleFeedback('good')"
        >
          满意
        </el-button>
        <el-button
          size="small"
          type="warning"
          :icon="Close"
          @click="handleFeedback('bad')"
        >
          不满意
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElButton, ElInput, ElIcon, ElMessage } from 'element-plus'
import { MagicStick, Edit, View, Close, RefreshRight, CopyDocument, Check } from '@element-plus/icons-vue'

// Props
const props = defineProps({
  // 是否显示预览
  visible: {
    type: Boolean,
    default: false
  },
  // AI生成结果
  result: {
    type: Object,
    default: () => null
  },
  // 是否显示反馈区域
  showFeedback: {
    type: Boolean,
    default: true
  },
  // 是否正在重新生成
  regenerating: {
    type: Boolean,
    default: false
  }
})

// Emits
const emit = defineEmits(['close', 'regenerate', 'feedback'])

// 响应式数据
const isEditing = ref(false)
const editContent = ref('')
const originalContent = ref('')

// 计算属性
const currentContent = computed(() => {
  return isEditing.value ? editContent.value : (props.result?.content || '')
})

const formattedContent = computed(() => {
  const content = currentContent.value
  if (!content) return ''
  
  // 将换行符转换为HTML换行
  return content
    .replace(/\n\n/g, '</p><p>')
    .replace(/\n/g, '<br/>')
    .replace(/^(.*)$/, '<p>$1</p>')
    .replace(/<p><\/p>/g, '')
})

// 方法
const getTypeLabel = (type) => {
  const labels = {
    'POST_CONTENT': '内容生成',
    'POST_SUMMARY': '摘要生成',
    'POST_TAGS': '标签生成',
    'GENERAL_CONTENT': '通用生成'
  }
  return labels[type] || '内容生成'
}

const formatDuration = (ms) => {
  if (ms < 1000) {
    return `${ms}ms`
  } else if (ms < 60000) {
    return `${(ms / 1000).toFixed(1)}s`
  } else {
    const minutes = Math.floor(ms / 60000)
    const seconds = Math.floor((ms % 60000) / 1000)
    return `${minutes}m ${seconds}s`
  }
}

const calculateRows = (content) => {
  if (!content) return 6
  const lines = content.split('\n').length
  return Math.max(6, Math.min(20, lines + 2))
}

const toggleEdit = () => {
  isEditing.value = !isEditing.value
  if (isEditing.value && props.result) {
    editContent.value = props.result.content
  }
}

const resetContent = () => {
  if (props.result) {
    editContent.value = props.result.content
  }
}

const saveEdit = () => {
  if (editContent.value.trim()) {
    ElMessage.success('内容已保存')
    isEditing.value = false
  }
}

const handleCopy = async () => {
  try {
    await navigator.clipboard.writeText(currentContent.value)
    ElMessage.success('内容已复制到剪贴板')
  } catch (error) {
    // 降级处理
    const textArea = document.createElement('textarea')
    textArea.value = currentContent.value
    document.body.appendChild(textArea)
    textArea.select()
    try {
      document.execCommand('copy')
      ElMessage.success('内容已复制到剪贴板')
    } catch (err) {
      ElMessage.error('复制失败，请手动复制')
    }
    document.body.removeChild(textArea)
  }
}

const handleClose = () => {
  emit('close')
}

const handleRegenerate = () => {
  emit('regenerate')
}

const handleFeedback = (type) => {
  emit('feedback', {
    type,
    result: props.result,
    timestamp: Date.now()
  })
  ElMessage.success(type === 'good' ? '感谢您的反馈！' : '我们会努力改进')
}

// 监听结果变化
watch(() => props.result, (newResult) => {
  if (newResult && newResult.content) {
    originalContent.value = newResult.content
    editContent.value = newResult.content
    isEditing.value = false
  }
}, { immediate: true })
</script>

<style scoped>
.ai-result-preview {
  background: #ffffff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  max-width: 800px;
  margin: 0 auto;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 8px 8px 0 0;
}

.header-left .title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.title-icon {
  color: #667eea;
}

.metadata {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.type-badge {
  padding: 2px 8px;
  background: #667eea;
  color: white;
  border-radius: 12px;
  font-size: 12px;
}

.model-info {
  font-size: 12px;
  color: #909399;
  font-family: monospace;
}

.duration {
  font-size: 12px;
  color: var(--primary-color);
}

.header-actions {
  display: flex;
  gap: 8px;
}

.preview-content {
  padding: 20px;
  min-height: 200px;
}

.edit-mode .edit-textarea {
  margin-bottom: 16px;
}

.edit-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

.preview-mode .content-display {
  line-height: 1.6;
  color: #303133;
  margin-bottom: 20px;
  min-height: 120px;
}

.content-display :deep(p) {
  margin: 0 0 16px 0;
}

.content-display :deep(p:last-child) {
  margin-bottom: 0;
}

.usage-info {
  display: flex;
  gap: 20px;
  justify-content: center;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 6px;
  margin-top: 16px;
}

.usage-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.usage-item.total {
  border-left: 1px solid #e4e7ed;
  padding-left: 20px;
}

.usage-label {
  font-size: 12px;
  color: #909399;
}

.usage-value {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.preview-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-top: 1px solid #f0f0f0;
  background: #fafafa;
}

.footer-left,
.footer-right {
  display: flex;
  gap: 8px;
}

.feedback-section {
  padding: 16px 20px;
  border-top: 1px solid #f0f0f0;
  background: #f8f9fa;
  text-align: center;
}

.feedback-title {
  font-size: 14px;
  color: #606266;
  margin-bottom: 12px;
}

.feedback-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .ai-result-preview {
    margin: 0;
    border-radius: 0;
    max-width: none;
  }
  
  .preview-header {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }
  
  .header-actions {
    justify-content: flex-end;
  }
  
  .preview-footer {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }
  
  .footer-left,
  .footer-right {
    justify-content: center;
  }
  
  .usage-info {
    flex-direction: column;
    gap: 12px;
  }
  
  .usage-item.total {
    border-left: none;
    border-top: 1px solid #e4e7ed;
    padding-left: 0;
    padding-top: 12px;
  }
}
</style>
