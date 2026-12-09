<template>
  <div class="my-favorites">
    <el-row :gutter="16" class="stats-row">
      <el-col :xs="8" :sm="8" :md="8" :lg="8">
        <el-popover
          placement="top"
          :width="200"
          trigger="hover"
          content="所有收藏的职位总数，包括有效和已关闭的职位"
        >
          <template #reference>
            <div class="stat-card">
              <div class="stat-icon total">
                <el-icon><Star /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ total }}</div>
                <div class="stat-label">总收藏</div>
              </div>
            </div>
          </template>
        </el-popover>
      </el-col>
      <el-col :xs="8" :sm="8" :md="8" :lg="8">
        <el-popover
          placement="top"
          :width="200"
          trigger="hover"
          content="仍在招聘中的职位，可以随时投递简历"
        >
          <template #reference>
            <div class="stat-card">
              <div class="stat-icon active">
                <el-icon><CircleCheck /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ activeCount }}</div>
                <div class="stat-label">有效职位</div>
              </div>
            </div>
          </template>
        </el-popover>
      </el-col>
      <el-col :xs="8" :sm="8" :md="8" :lg="8">
        <el-popover
          placement="top"
          :width="200"
          trigger="hover"
          content="已停止招聘或删除的职位，建议定期清理"
        >
          <template #reference>
            <div class="stat-card">
              <div class="stat-icon closed">
                <el-icon><WarningFilled /></el-icon>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ closedCount }}</div>
                <div class="stat-label">已关闭</div>
              </div>
            </div>
          </template>
        </el-popover>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :xs="24" :sm="24" :md="18" :lg="18">
        <el-card class="toolbar-card">
      <div class="toolbar">
        <div class="toolbar-left">
          <el-checkbox 
            v-model="selectAll" 
            :indeterminate="isIndeterminate"
            @change="handleSelectAll"
          >
            全选
          </el-checkbox>
          
          <el-button 
            type="danger" 
            :disabled="selectedIds.length === 0"
            @click="handleBatchRemove"
          >
            批量取消收藏（{{ selectedIds.length }}）
          </el-button>
        </div>
        
        <div class="toolbar-right">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索职位或企业"
            clearable
            style="width: 300px"
            @input="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
      </div>
    </el-card>

    <div v-loading="loading" class="favorites-grid">
      <div 
        v-for="job in favoriteList" 
        :key="job.id" 
        :class="['job-card', { disabled: job.jobStatus === 2 || job.jobStatus === 3 }]"
      >
        <div class="card-checkbox">
          <el-checkbox 
            :model-value="selectedIds.includes(job.id)"
            @change="handleSelectItem(job.id)"
          />
        </div>
        
        <div class="card-content" @click="handleJobClick(job.jobId)">
          <div class="company-logo-wrapper">
            <img :src="job.companyLogo || 'https://via.placeholder.com/80'" class="company-logo" alt="company">
          </div>
          
          <div class="job-info">
            <h3 class="job-title">{{ job.jobTitle }}</h3>
            <p class="company-name">{{ job.companyName }}</p>
            <div class="job-salary">{{ job.salaryMin }}-{{ job.salaryMax }}K</div>
            
            <div class="job-tags">
              <el-tag size="small">{{ job.location }}</el-tag>
            </div>
            
            <div class="job-footer">
              <span class="favorite-time">收藏于 {{ formatDate(job.createTime) }}</span>
              
              <el-tag 
                v-if="job.jobStatus === 2" 
                type="info" 
                size="small"
              >
                已暂停
              </el-tag>
              
              <el-tag 
                v-if="job.jobStatus === 3" 
                type="danger" 
                size="small"
              >
                已关闭
              </el-tag>
            </div>
          </div>
        </div>
        
        <div class="card-actions">
          <el-button 
            type="danger" 
            text
            :icon="Delete"
            @click.stop="handleRemoveFavorite(job.id)"
          >
            取消收藏
          </el-button>
        </div>
      </div>

      <el-empty 
        v-if="!loading && favoriteList.length === 0" 
        description="暂无收藏职位"
        :image-size="120"
      >
        <el-button type="primary" @click="router.push('/jobseeker/job-search')">
          去搜索职位
        </el-button>
      </el-empty>
    </div>

    <el-pagination
      v-if="total > 0"
      v-model:current-page="pageParams.page"
      v-model:page-size="pageParams.pageSize"
      :total="total"
      :page-sizes="[12, 24, 36, 48]"
      layout="total, sizes, prev, pager, next, jumper"
      @current-change="handlePageChange"
      @size-change="handleSizeChange"
      class="pagination"
    />
      </el-col>

      <el-col :xs="24" :sm="24" :md="6" :lg="6">
        <el-card class="sidebar-card filter-sidebar">
          <template #header>
            <div class="card-header">
              <span class="card-title">筛选条件</span>
              <el-button text :icon="Filter" @click="resetFilters">重置</el-button>
            </div>
          </template>
          <div class="filter-section">
            <div class="filter-label">职位状态</div>
            <el-radio-group v-model="filterStatus" @change="handleFilterChange" size="small">
              <el-radio-button value="all">全部</el-radio-button>
              <el-radio-button value="active">有效</el-radio-button>
              <el-radio-button value="closed">已关闭</el-radio-button>
            </el-radio-group>
          </div>
          <div class="filter-section">
            <div class="filter-label">工作地点</div>
            <el-select v-model="filterLocation" placeholder="不限" clearable @change="handleFilterChange" size="small" style="width: 100%">
              <el-option label="不限" value="" />
              <el-option label="北京" value="北京" />
              <el-option label="上海" value="上海" />
              <el-option label="深圳" value="深圳" />
              <el-option label="杭州" value="杭州" />
            </el-select>
          </div>
        </el-card>

        <el-card class="sidebar-card similar-jobs-card">
          <template #header>
            <span class="card-title">相似职位推荐</span>
          </template>
          <div class="similar-jobs">
            <div
              v-for="job in similarJobs"
              :key="job.id"
              class="similar-job-item"
              @click="router.push(`/job/${job.id}`)"
            >
              <div class="job-title">{{ job.title }}</div>
              <div class="job-company">{{ job.company }}</div>
              <div class="job-salary">{{ job.salary }}</div>
            </div>
          </div>
        </el-card>

        <el-card class="sidebar-card tips-card">
          <template #header>
            <span class="card-title">收藏建议</span>
          </template>
          <div class="tips-content">
            <p>定期清理已关闭的职位</p>
            <p>及时投递感兴趣的职位</p>
            <p>关注职位更新动态</p>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Delete, Star, CircleCheck, WarningFilled, Filter } from '@element-plus/icons-vue'
import { getFavoriteListApi, removeFavoriteApi } from '@/api/favorite'
import { onMounted } from 'vue'

const router = useRouter()

const loading = ref(false)
const favoriteList = ref([])
const total = ref(0)
const searchKeyword = ref('')

const activeCount = ref(0)
const closedCount = ref(0)
const filterStatus = ref('all')
const filterLocation = ref('')

const similarJobs = ref([
  { id: 1, title: '前端开发工程师', company: '阿里巴巴', salary: '20-40K' },
  { id: 2, title: 'Vue开发工程师', company: '腾讯', salary: '18-35K' },
  { id: 3, title: '全栈开发工程师', company: '字节跳动', salary: '25-45K' },
  { id: 4, title: 'React开发工程师', company: '美团', salary: '22-40K' }
])

const pageParams = reactive({
  page: 1,
  pageSize: 12
})

const selectedIds = ref([])
const selectAll = ref(false)

const isIndeterminate = computed(() => {
  const selected = selectedIds.value.length
  const totalItems = favoriteList.value.length
  return selected > 0 && selected < totalItems
})

watch(selectedIds, (newVal) => {
  const totalItems = favoriteList.value.length
  if (totalItems === 0) {
    selectAll.value = false
  } else {
    selectAll.value = newVal.length === totalItems
  }
}, { deep: true })

const fetchFavorites = async () => {
  loading.value = true
  try {
    const params = {
      ...pageParams,
      keyword: searchKeyword.value || undefined,
      status: filterStatus.value === 'all' ? undefined : filterStatus.value,
      location: filterLocation.value || undefined
    }
    
    const res = await getFavoriteListApi(params)
    if (res.code === '200' || res.code === 200 || res.success) {
      favoriteList.value = res.data.records || []
      total.value = res.data.total || 0
      
      activeCount.value = favoriteList.value.filter(j => j.status !== 'closed' && j.status !== 'deleted').length
      closedCount.value = favoriteList.value.filter(j => j.status === 'closed' || j.status === 'deleted').length
      
      selectedIds.value = []
    }
  } catch (error) {
    console.error('获取收藏列表失败:', error)
    ElMessage.error('获取收藏列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageParams.page = 1
  fetchFavorites()
}

const handlePageChange = (page) => {
  pageParams.page = page
  fetchFavorites()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const handleSizeChange = (size) => {
  pageParams.pageSize = size
  pageParams.page = 1
  fetchFavorites()
}

const handleSelectAll = (val) => {
  if (val) {
    selectedIds.value = favoriteList.value.map(job => job.id)
  } else {
    selectedIds.value = []
  }
}

const handleSelectItem = (id) => {
  const index = selectedIds.value.indexOf(id)
  if (index > -1) {
    selectedIds.value.splice(index, 1)
  } else {
    selectedIds.value.push(id)
  }
}

const handleRemoveFavorite = (id) => {
  ElMessageBox.confirm(
    '确定要取消收藏该职位吗？',
    '取消收藏',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const favorite = favoriteList.value.find(f => f.id === id)
      if (!favorite) return
      
      const res = await removeFavoriteApi(favorite.jobId)
      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success('取消收藏成功')
        fetchFavorites()
      } else {
        ElMessage.error(res.message || '取消收藏失败')
      }
    } catch (error) {
      console.error('取消收藏失败:', error)
      ElMessage.error('取消收藏失败')
    }
  }).catch(() => {})
}

const handleBatchRemove = () => {
  ElMessageBox.confirm(
    `确定要取消收藏选中的 ${selectedIds.value.length} 个职位吗？`,
    '批量取消收藏',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const promises = selectedIds.value.map(id => {
        const favorite = favoriteList.value.find(f => f.id === id)
        if (favorite) {
          return removeFavoriteApi(favorite.jobId)
        }
        return Promise.resolve({ code: 200 })
      })
      
      await Promise.all(promises)
      
      ElMessage.success('批量取消收藏成功')
      fetchFavorites()
    } catch (error) {
      console.error('批量取消收藏失败:', error)
      ElMessage.error('批量取消收藏失败')
    }
  }).catch(() => {})
}

const handleJobClick = (jobId) => {
  router.push(`/job/${jobId}`)
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = (date.getMonth() + 1).toString().padStart(2, '0')
  const day = date.getDate().toString().padStart(2, '0')
  return `${year}-${month}-${day}`
}

const handleFilterChange = () => {
  pageParams.page = 1
  fetchFavorites()
}

const resetFilters = () => {
  filterStatus.value = 'all'
  filterLocation.value = ''
  handleFilterChange()
}

onMounted(() => {
  fetchFavorites()
})
</script>

<style scoped>
.my-favorites {
  padding: 0;
}

.stats-row {
  margin-bottom: 16px;
}

.stat-card {
  background: white;
  border-radius: 8px;
  padding: 12px;
  display: flex;
  align-items: center;
  gap: 10px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  cursor: pointer;
  height: 100%;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  color: white;
  flex-shrink: 0;
}

.stat-icon.total { background: var(--primary-color); }
.stat-icon.active { background: var(--primary-color); }
.stat-icon.closed { background: #e6a23c; }

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #333;
  line-height: 1.2;
}

.stat-label {
  font-size: 11px;
  color: #666;
  margin-top: 2px;
}

.sidebar-card {
  margin-bottom: 16px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.filter-section {
  margin-bottom: 16px;
}

.filter-section:last-child {
  margin-bottom: 0;
}

.filter-label {
  font-size: 14px;
  font-weight: 500;
  color: #666;
  margin-bottom: 8px;
}

.similar-jobs {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.similar-job-item {
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.similar-job-item:hover {
  background: #e8f4ff;
  transform: translateX(4px);
}

.similar-job-item .job-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.similar-job-item .job-company {
  font-size: 13px;
  color: #666;
  margin-bottom: 6px;
}

.similar-job-item .job-salary {
  font-size: 14px;
  font-weight: 600;
  color: var(--accent-color);
}

.tips-content {
  font-size: 13px;
  color: #666;
  line-height: 1.8;
}

.tips-content p {
  margin: 0 0 8px 0;
  padding-left: 12px;
  position: relative;
}

.tips-content p::before {
  content: '';
  position: absolute;
  left: 0;
  top: 8px;
  width: 4px;
  height: 4px;
  background: var(--primary-color);
  border-radius: 50%;
}

.toolbar-card {
  margin-bottom: 16px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.favorites-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 14px;
  margin-bottom: 16px;
  min-height: 400px;
}

.job-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 2px solid transparent;
  position: relative;
  overflow: hidden;
}

.job-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 106, 0, 0.15);
  border-color: var(--primary-color);
}

.job-card.disabled {
  opacity: 0.6;
  background: #f5f5f5;
}

.job-card.disabled:hover {
  transform: none;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  border-color: transparent;
}

.card-checkbox {
  position: absolute;
  top: 12px;
  left: 12px;
  z-index: 10;
}

.card-content {
  padding: 14px;
  cursor: pointer;
}

.company-logo-wrapper {
  text-align: center;
  margin-bottom: 12px;
}

.company-logo {
  width: 64px;
  height: 64px;
  border-radius: 8px;
  object-fit: cover;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.job-info {
  text-align: center;
}

.job-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin: 0 0 6px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.company-name {
  font-size: 13px;
  color: #666;
  margin: 0 0 10px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.job-salary {
  font-size: 18px;
  font-weight: 700;
  color: var(--accent-color);
  margin-bottom: 10px;
}

.job-tags {
  display: flex;
  gap: 6px;
  justify-content: center;
  flex-wrap: wrap;
  margin-bottom: 10px;
}

.job-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  flex-wrap: wrap;
  padding-top: 10px;
  border-top: 1px solid #f0f0f0;
}

.favorite-time {
  font-size: 12px;
  color: #999;
}

.card-actions {
  padding: 10px 16px;
  border-top: 1px solid #f0f0f0;
  text-align: center;
}

.pagination {
  display: flex;
  justify-content: center;
}

@media (max-width: 1200px) {
  .favorites-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .toolbar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .toolbar-left,
  .toolbar-right {
    width: 100%;
    justify-content: space-between;
  }
  
  .toolbar-right {
    margin-top: 12px;
  }
  
  .toolbar-right .el-input {
    width: 100%;
  }
  
  .favorites-grid {
    grid-template-columns: 1fr;
  }
  
  .pagination {
    overflow-x: auto;
  }
}
</style>
