<template>
  <el-button
    :type="type"
    :size="size"
    :class="{ 'has-icon': !loading }"
    :loading="loading"
    :disabled="disabled || !aiAvailable"
    @click="handleClick"
    class="ai-generate-button"
  >
    <el-icon v-if="loading" class="is-loading">
      <Loading />
    </el-icon>
    <el-icon v-else>
      <MagicStick />
    </el-icon>
    <span>{{ buttonText }}</span>
  </el-button>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { ElButton, ElIcon, ElMessage } from 'element-plus'
import { MagicStick, Loading } from '@element-plus/icons-vue'
import { getAiStatusApi } from '@/api/ai'

// Props
const props = defineProps({
  // 按钮类型
  type: {
    type: String,
    default: 'primary'
  },
  // 按钮尺寸
  size: {
    type: String,
    default: 'default'
  },
  // 按钮文本
  text: {
    type: String,
    default: 'AI辅助生成'
  },
  // 生成中的文本
  loadingText: {
    type: String,
    default: 'AI生成中...'
  },
  // 是否禁用
  disabled: {
    type: Boolean,
    default: false
  },
  // 是否正在生成
  loading: {
    type: Boolean,
    default: false
  },
  // AI生成类型
  generateType: {
    type: String,
    default: 'POST_CONTENT'
  }
})

// Emits
const emit = defineEmits(['click'])

// 响应式数据
const aiAvailable = ref(true)

// 计算属性
const buttonText = computed(() => {
  if (props.loading) {
    return props.loadingText
  }
  if (!aiAvailable.value) {
    return 'AI服务不可用'
  }
  return props.text
})

// 方法
const handleClick = () => {
  if (props.disabled || props.loading || !aiAvailable.value) {
    return
  }
  
  emit('click', {
    generateType: props.generateType
  })
}

// 检查AI服务状态
const checkAiStatus = async () => {
  try {
    const response = await getAiStatusApi()
    if (response.success && response.data) {
      aiAvailable.value = response.data.available
    } else {
      aiAvailable.value = false
    }
  } catch (error) {
    console.warn('检查AI服务状态失败:', error)
    aiAvailable.value = false
  }
}

// 生命周期
onMounted(() => {
  checkAiStatus()
})

// 暴露方法供父组件调用
defineExpose({
  checkAiStatus
})
</script>

<style scoped>
.ai-generate-button {
  --el-button-bg-color: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  --el-button-border-color: transparent;
  position: relative;
}

.ai-generate-button:hover {
  --el-button-bg-color: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.ai-generate-button:active {
  transform: translateY(0);
}

.ai-generate-button.is-disabled {
  --el-button-bg-color: #a8abb2;
  --el-button-border-color: #a8abb2;
  --el-button-text-color: #ffffff;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.ai-generate-button .el-icon {
  margin-right: 6px;
}

.ai-generate-button .is-loading {
  animation: rotating 2s linear infinite;
}

@keyframes rotating {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

/* 魔法按钮效果 */
.ai-generate-button::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: inherit;
  opacity: 0;
  transition: opacity 0.3s ease;
  z-index: -1;
}

.ai-generate-button:hover::before {
  opacity: 0.1;
}
</style>
