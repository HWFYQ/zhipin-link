<template>
  <el-card class="ai-recommendation-card">
    <template #header>
      <div class="card-header">
        <el-icon><MagicStick /></el-icon>
        <span>AI智能推荐</span>
      </div>
    </template>
    
    <el-button 
      type="primary" 
      :loading="loading" 
      @click="getRecommendations"
      class="recommend-btn">
      <el-icon><Refresh /></el-icon>
      获取推荐职位
    </el-button>

    <div v-if="recommendations.length > 0" class="recommendations-list">
      <div 
        v-for="(item, index) in recommendations" 
        :key="index" 
        class="recommendation-item">
        <div class="item-header">
          <h4>{{ item.jobTitle }}</h4>
          <el-tag type="primary">{{ item.matchRate }}</el-tag>
        </div>
        <p class="reason">{{ item.reason }}</p>
        <div class="key-points">
          <el-tag 
            v-for="(point, idx) in item.keyPoints" 
            :key="idx" 
            size="small"
            effect="plain">
            {{ point }}
          </el-tag>
        </div>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { ref } from 'vue'
import { recommendJobs } from '@/api/smartAi'
import { ElMessage } from 'element-plus'
import { MagicStick, Refresh } from '@element-plus/icons-vue'

const loading = ref(false)
const recommendations = ref([])

const getRecommendations = async () => {
  loading.value = true
  try {
    const res = await recommendJobs(5)
    if (res.success && res.data && res.data.status === 1) {
      const content = res.data.content
      const jsonMatch = content.match(/```json\s*([\s\S]*?)\s*```/)
      if (jsonMatch) {
        recommendations.value = JSON.parse(jsonMatch[1])
      } else {
        recommendations.value = JSON.parse(content)
      }
      ElMessage.success('AI推荐成功')
    } else {
      ElMessage.error(res.data?.message || '推荐失败')
    }
  } catch (error) {
    console.error('AI推荐失败:', error)
    ElMessage.error('AI服务暂时不可用')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.ai-recommendation-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: bold;
}

.recommend-btn {
  width: 100%;
  margin-bottom: 16px;
}

.recommendations-list {
  margin-top: 16px;
}

.recommendation-item {
  padding: 12px;
  border: 1px solid #eee;
  border-radius: 8px;
  margin-bottom: 12px;
  transition: all 0.3s;
}

.recommendation-item:hover {
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
  transform: translateY(-2px);
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.item-header h4 {
  margin: 0;
  font-size: 16px;
}

.reason {
  color: #666;
  font-size: 14px;
  margin: 8px 0;
}

.key-points {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
</style>
