<template>
  <el-dialog
    v-model="dialogVisible"
    :title="dialogTitle"
    width="700px"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    destroy-on-close
    class="ai-prompt-dialog"
  >
    <div class="dialog-content">
      <!-- 提示词模板选择 -->
      <div class="template-section" v-if="showTemplateSelector">
        <label class="section-label">选择模板（可选）</label>
        <el-select
          v-model="selectedTemplate"
          placeholder="选择提示词模板"
          clearable
          class="template-select"
          @change="handleTemplateChange"
        >
          <el-option
            v-for="(template, key) in templates"
            :key="key"
            :label="template.name"
            :value="key"
          />
        </el-select>
      </div>

      <!-- 话题输入（模板模式） -->
      <div class="topic-section" v-if="selectedTemplate">
        <label class="section-label">话题内容</label>
        <el-input
          v-model="topicInput"
          placeholder="请输入具体的话题内容，如：Vue 3 新特性"
          @input="updatePromptFromTemplate"
        />
      </div>

      <!-- 提示词输入 -->
      <div class="prompt-section">
        <label class="section-label">
          {{ selectedTemplate ? '生成的提示词（可编辑）' : '输入提示词' }}
        </label>
        <el-input
          v-model="promptText"
          type="textarea"
          :rows="6"
          :placeholder="promptPlaceholder"
          show-word-limit
          :maxlength="2000"
          class="prompt-textarea"
        />
      </div>

      <!-- 上下文内容（摘要和标签生成时显示） -->
      <div class="context-section" v-if="needsContext">
        <label class="section-label">参考内容</label>
        <el-input
          v-model="contextText"
          type="textarea"
          :rows="4"
          placeholder="粘贴需要生成摘要/标签的文章内容"
          show-word-limit
          :maxlength="5000"
          class="context-textarea"
        />
      </div>

      <!-- 高级选项 -->
      <div class="advanced-section" v-if="showAdvancedOptions">
        <el-collapse v-model="advancedCollapse">
          <el-collapse-item title="高级选项" name="advanced">
            <div class="advanced-options">
              <div class="option-item">
                <label>最大字数:</label>
                <el-input-number
                  v-model="maxTokens"
                  :min="10"
                  :max="4000"
                  :step="100"
                  size="small"
                />
              </div>
              <div class="option-item">
                <label>创造性:</label>
                <el-slider
                  v-model="temperature"
                  :min="0"
                  :max="2"
                  :step="0.1"
                  show-tooltip
                  class="temperature-slider"
                />
              </div>
            </div>
          </el-collapse-item>
        </el-collapse>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleCancel">取消</el-button>
        <el-button 
          type="primary" 
          @click="handleConfirm"
          :disabled="!promptText.trim()"
          :loading="generating"
        >
          {{ generating ? '生成中...' : '开始生成' }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { ElDialog, ElSelect, ElOption, ElInput, ElInputNumber, ElSlider, ElButton, ElCollapse, ElCollapseItem } from 'element-plus'
import { AI_PROMPT_TEMPLATES, AI_GENERATE_TYPES } from '@/api/ai'

// Props
const props = defineProps({
  // 对话框显示状态
  visible: {
    type: Boolean,
    default: false
  },
  // 生成类型
  generateType: {
    type: String,
    default: 'POST_CONTENT'
  },
  // 初始提示词
  initialPrompt: {
    type: String,
    default: ''
  },
  // 初始上下文
  initialContext: {
    type: String,
    default: ''
  },
  // 是否显示模板选择器
  showTemplateSelector: {
    type: Boolean,
    default: true
  },
  // 是否显示高级选项
  showAdvancedOptions: {
    type: Boolean,
    default: true
  },
  // 生成状态
  generating: {
    type: Boolean,
    default: false
  }
})

// Emits
const emit = defineEmits(['update:visible', 'confirm', 'cancel'])

// 响应式数据
const dialogVisible = ref(false)
const selectedTemplate = ref('')
const topicInput = ref('')
const promptText = ref('')
const contextText = ref('')
const maxTokens = ref(1000)
const temperature = ref(0.7)
const advancedCollapse = ref([])

// 计算属性
const dialogTitle = computed(() => {
  const typeLabels = {
    'POST_CONTENT': 'AI内容生成',
    'POST_SUMMARY': 'AI摘要生成',
    'POST_TAGS': 'AI标签生成',
    'GENERAL_CONTENT': 'AI内容生成'
  }
  return typeLabels[props.generateType] || 'AI内容生成'
})

const promptPlaceholder = computed(() => {
  const placeholders = {
    'POST_CONTENT': '请描述您想要生成的内容，例如：请帮我写一篇关于Vue 3组合式API的技术文章...',
    'POST_SUMMARY': '请描述摘要要求，或直接点击"开始生成"使用默认设置',
    'POST_TAGS': '请描述标签要求，或直接点击"开始生成"使用默认设置',
    'GENERAL_CONTENT': '请输入您的提示词...'
  }
  return placeholders[props.generateType] || '请输入您的提示词...'
})

const needsContext = computed(() => {
  return ['POST_SUMMARY', 'POST_TAGS'].includes(props.generateType)
})

const templates = computed(() => {
  // 根据生成类型过滤模板
  if (props.generateType !== 'POST_CONTENT') {
    return {}
  }
  return AI_PROMPT_TEMPLATES
})

// 监听器
watch(() => props.visible, (newVal) => {
  dialogVisible.value = newVal
  if (newVal) {
    initializeDialog()
  }
})

watch(dialogVisible, (newVal) => {
  emit('update:visible', newVal)
})

// 方法
const initializeDialog = () => {
  promptText.value = props.initialPrompt
  contextText.value = props.initialContext
  selectedTemplate.value = ''
  topicInput.value = ''
  maxTokens.value = 1000
  temperature.value = 0.7
  advancedCollapse.value = []
}

const handleTemplateChange = (templateKey) => {
  if (!templateKey) {
    promptText.value = props.initialPrompt
    topicInput.value = ''
    return
  }
  
  updatePromptFromTemplate()
}

const updatePromptFromTemplate = () => {
  if (!selectedTemplate.value || !topicInput.value) {
    return
  }
  
  const template = templates.value[selectedTemplate.value]
  if (template) {
    promptText.value = template.prompt.replace('{topic}', topicInput.value)
  }
}

const handleConfirm = () => {
  const requestData = {
    prompt: promptText.value,
    type: props.generateType,
    maxTokens: maxTokens.value,
    temperature: temperature.value
  }
  
  if (needsContext.value && contextText.value) {
    requestData.context = contextText.value
  }
  
  emit('confirm', requestData)
}

const handleCancel = () => {
  dialogVisible.value = false
  emit('cancel')
}

// 暴露方法
defineExpose({
  initializeDialog
})
</script>

<style scoped>
.ai-prompt-dialog {
  --el-dialog-margin-top: 8vh;
}

.dialog-content {
  padding: 0 4px;
}

.section-label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #303133;
  font-size: 14px;
}

.template-section,
.topic-section,
.prompt-section,
.context-section {
  margin-bottom: 20px;
}

.template-select {
  width: 100%;
}

.prompt-textarea,
.context-textarea {
  --el-input-border-color: #e4e7ed;
  --el-input-focus-border-color: var(--primary-color);
}

.prompt-textarea:focus-within,
.context-textarea:focus-within {
  --el-input-border-color: var(--primary-color);
}

.advanced-section {
  margin-top: 16px;
}

.advanced-options {
  display: flex;
  gap: 24px;
  align-items: center;
  flex-wrap: wrap;
}

.option-item {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 200px;
}

.option-item label {
  font-size: 13px;
  color: #606266;
  white-space: nowrap;
}

.temperature-slider {
  flex: 1;
  margin-left: 12px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .ai-prompt-dialog {
    --el-dialog-width: 90vw;
    --el-dialog-margin-top: 4vh;
  }
  
  .advanced-options {
    flex-direction: column;
    align-items: stretch;
  }
  
  .option-item {
    min-width: unset;
    justify-content: space-between;
  }
}
</style>
