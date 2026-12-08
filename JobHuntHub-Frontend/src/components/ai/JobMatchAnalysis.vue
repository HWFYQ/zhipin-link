<template>
  <el-dialog
    v-model="visible"
    title="AI职位匹配分析"
    width="700px"
    :before-close="handleClose">
    
    <el-button 
      v-if="!matchResult"
      type="primary" 
      :loading="loading"
      @click="analyzeMatch"
      class="analyze-btn">
      <el-icon><DataAnalysis /></el-icon>
      开始AI分析
    </el-button>

    <div v-if="matchResult" class="match-result">
      <div class="match-header">
        <el-progress 
          type="circle" 
          :percentage="parseInt(matchResult.matchRate)"
          :width="120">
          <template #default="{ percentage }">
            <span class="percentage-value">{{ percentage }}%</span>
            <span class="percentage-label">匹配度</span>
          </template>
        </el-progress>
        <div class="match-level">
          <el-tag :type="getLevelType(matchResult.matchLevel)" size="large">
            {{ matchResult.matchLevel }}
          </el-tag>
        </div>
      </div>

      <el-divider />

      <div class="analysis-section">
        <h4><el-icon><TrendCharts /></el-icon> 优势分析</h4>
        <ul class="analysis-list">
          <li v-for="(strength, index) in matchResult.strengths" :key="index">
            <el-icon color="#409eff"><Check /></el-icon>
            {{ strength }}
          </li>
        </ul>
      </div>

      <div class="analysis-section">
        <h4><el-icon><Warning /></el-icon> 差距分析</h4>
        <ul class="analysis-list">
          <li v-for="(gap, index) in matchResult.gaps" :key="index">
            <el-icon color="#e6a23c"><InfoFilled /></el-icon>
            {{ gap }}
          </li>
        </ul>
      </div>

      <div class="analysis-section">
        <h4><el-icon><Notebook /></el-icon> 面试建议</h4>
        <ul class="analysis-list">
          <li v-for="(tip, index) in matchResult.interviewTips" :key="index">
            <el-icon color="#409eff"><Pointer /></el-icon>
            {{ tip }}
          </li>
        </ul>
      </div>

      <el-alert 
        :title="matchResult.summary" 
        type="info" 
        :closable="false"
        show-icon
        class="summary-alert" />
    </div>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue'
import { analyzeJobMatch } from '@/api/smartAi'
import { ElMessage } from 'element-plus'
import { 
  DataAnalysis, 
  TrendCharts, 
  Warning, 
  Notebook,
  Check,
  InfoFilled,
  Pointer
} from '@element-plus/icons-vue'

const props = defineProps({
  resumeId: {
    type: Number,
    required: true
  },
  jobId: {
    type: Number,
    required: true
  }
})

const visible = ref(false)
const loading = ref(false)
const matchResult = ref(null)

const open = () => {
  visible.value = true
  matchResult.value = null
}

const handleClose = () => {
  visible.value = false
}

const analyzeMatch = async () => {
  loading.value = true
  try {
    const res = await analyzeJobMatch(props.resumeId, props.jobId)
    if (res.success && res.data && res.data.status === 1) {
      const content = res.data.content
      const jsonMatch = content.match(/```json\s*([\s\S]*?)\s*```/)
      if (jsonMatch) {
        matchResult.value = JSON.parse(jsonMatch[1])
      } else {
        matchResult.value = JSON.parse(content)
      }
      ElMessage.success('AI分析完成')
    } else {
      ElMessage.error(res.data?.message || '分析失败')
    }
  } catch (error) {
    console.error('AI分析失败:', error)
    ElMessage.error('AI服务暂时不可用')
  } finally {
    loading.value = false
  }
}

const getLevelType = (level) => {
  const typeMap = {
    '优秀': 'primary',
    '良好': 'primary',
    '一般': 'warning',
    '较低': 'danger'
  }
  return typeMap[level] || 'info'
}

defineExpose({ open })
</script>

<style scoped>
.analyze-btn {
  width: 100%;
  margin-bottom: 20px;
}

.match-result {
  padding: 20px 0;
}

.match-header {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 40px;
  margin-bottom: 20px;
}

.percentage-value {
  display: block;
  font-size: 28px;
  font-weight: bold;
}

.percentage-label {
  display: block;
  font-size: 14px;
  color: #666;
  margin-top: 4px;
}

.analysis-section {
  margin: 20px 0;
}

.analysis-section h4 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  font-size: 16px;
}

.analysis-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.analysis-list li {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 8px 0;
  line-height: 1.6;
}

.summary-alert {
  margin-top: 20px;
}
</style>
