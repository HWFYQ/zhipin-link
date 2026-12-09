<template>
  <div class="intelligent-search">
    <el-input
      v-model="searchQuery"
      placeholder="试试智能搜索：想找前端开发，工作地点杭州，薪资15k以上"
      @keyup.enter="handleSearch"
      class="search-input">
      <template #append>
        <el-button 
          :icon="Search" 
          :loading="loading"
          @click="handleSearch">
          智能搜索
        </el-button>
      </template>
    </el-input>

    <div v-if="searchResult && searchResult.length > 0" class="search-result">
      <el-alert 
        :title="`AI为您找到 ${searchResult.length} 个匹配职位`" 
        type="info" 
        :closable="false"
        class="result-alert">
        <template #default>
          点击职位卡片查看详情
        </template>
      </el-alert>

      <div class="jobs-grid">
        <div 
          v-for="job in searchResult" 
          :key="job.jobId"
          class="job-card"
          @click="handleJobClick(job)">
          <div class="job-header">
            <h4 class="job-title">{{ job.jobTitle || '职位名称' }}</h4>
            <el-tag type="primary" size="small">{{ job.matchRate || '0%' }}</el-tag>
          </div>
          <p class="company-name">{{ job.companyName || '招聘企业' }}</p>
          <div class="job-info">
            <span class="salary">{{ job.salary || '面议' }}</span>
            <el-divider direction="vertical" />
            <span>{{ job.location || '不限' }}</span>
            <el-divider direction="vertical" />
            <span>{{ job.experience || '不限' }}</span>
          </div>
          <p class="match-reason">{{ job.matchReason || '匹配用户搜索需求' }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { intelligentSearch } from '@/api/smartAi'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'

const emit = defineEmits(['search'])

const searchQuery = ref('')
const loading = ref(false)
const searchResult = ref(null)

const handleSearch = async () => {
  if (!searchQuery.value.trim()) {
    ElMessage.warning('请输入搜索内容')
    return
  }

  loading.value = true
  try {
    const res = await intelligentSearch(searchQuery.value)
    if (res.success && res.data && res.data.status === 1) {
      const content = res.data.content
      const jsonMatch = content.match(/```json\s*([\s\S]*?)\s*```/)
      if (jsonMatch) {
        searchResult.value = JSON.parse(jsonMatch[1])
      } else {
        searchResult.value = JSON.parse(content)
      }
      
      if (searchResult.value && searchResult.value.length > 0) {
        ElMessage.success(`AI为您找到 ${searchResult.value.length} 个匹配职位`)
      } else {
        ElMessage.warning('未找到匹配的职位')
      }
    } else {
      ElMessage.error(res.data?.message || '搜索失败')
    }
  } catch (error) {
    console.error('AI搜索失败:', error)
    ElMessage.error('AI服务暂时不可用')
  } finally {
    loading.value = false
  }
}

const handleJobClick = (job) => {
  ElMessage.info(`职位ID: ${job.jobId}, 匹配度: ${job.matchRate}`)
}
</script>

<style scoped>
.intelligent-search {
  margin-bottom: 20px;
}

.search-input {
  width: 100%;
}

.search-result {
  margin-top: 16px;
}

.result-alert {
  margin-bottom: 12px;
  background-color: rgba(255, 106, 0, 0.1);
  border: 1px solid rgba(255, 106, 0, 0.2);
}

.result-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.result-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.jobs-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
  margin-top: 16px;
}

.job-card {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.job-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 106, 0, 0.15);
  border-color: var(--primary-color);
}

.job-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.job-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  flex: 1;
}

.company-name {
  font-size: 14px;
  color: #606266;
  margin: 0 0 12px 0;
}

.job-info {
  display: flex;
  align-items: center;
  font-size: 13px;
  color: #909399;
  margin-bottom: 12px;
}

.salary {
  font-size: 16px;
  font-weight: 700;
  color: #303133;
}

.match-reason {
  font-size: 13px;
  color: var(--primary-color);
  background: #f0f7ff;
  padding: 8px;
  border-radius: 4px;
  margin: 0;
  line-height: 1.5;
}
</style>
