<template>
  <div class="user-console">
    <!-- PageHeader -->
    <div class="page-header-section">
      <div class="header-main">
        <div class="header-left">
          <div class="header-icon">
            <el-icon size="32"><Monitor /></el-icon>
          </div>
          <div class="header-info">
            <h1 class="header-title">控制台</h1>
            <p class="header-subtitle">管理您的内容和数据</p>
          </div>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="handleCreateContent">
            <el-icon><Plus /></el-icon>
            新建内容
          </el-button>
        </div>
      </div>
    </div>

    <!-- 统计卡片 - 4列网格 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <div class="stat-card primary-stat">
          <div class="stat-icon-wrapper">
            <el-icon size="32"><Document /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ stats.articles }}</div>
            <div class="stat-label">总文章</div>
            <div class="stat-trend up">
              <el-icon><Top /></el-icon>
              <span>12%</span>
            </div>
          </div>
        </div>
      </el-col>
      
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <div class="stat-card success-stat">
          <div class="stat-icon-wrapper">
            <el-icon size="32"><View /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ stats.views }}</div>
            <div class="stat-label">总阅读</div>
            <div class="stat-trend up">
              <el-icon><Top /></el-icon>
              <span>25%</span>
            </div>
          </div>
        </div>
      </el-col>
      
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <div class="stat-card warning-stat">
          <div class="stat-icon-wrapper">
            <el-icon size="32"><Star /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ stats.likes }}</div>
            <div class="stat-label">总点赞</div>
            <div class="stat-trend up">
              <el-icon><Top /></el-icon>
              <span>18%</span>
            </div>
          </div>
        </div>
      </el-col>
      
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <div class="stat-card danger-stat">
          <div class="stat-icon-wrapper">
            <el-icon size="32"><ChatLineSquare /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ stats.comments }}</div>
            <div class="stat-label">总评论</div>
            <div class="stat-trend down">
              <el-icon><Bottom /></el-icon>
              <span>5%</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 主内容区 - 左右布局 (16:8) -->
    <el-row :gutter="20" class="main-row">
      <!-- 左侧 - 内容管理 -->
      <el-col :xs="24" :sm="24" :md="16" :lg="16">
        <!-- 我的文章 -->
        <el-card class="content-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon><Document /></el-icon>
                <span>我的文章</span>
              </div>
              <el-button type="primary" text @click="handleViewAll('articles')">
                查看全部
              </el-button>
            </div>
          </template>

          <div class="article-list">
            <div v-for="article in articles" :key="article.id" class="article-item">
              <div class="article-cover">
                <img :src="article.cover" :alt="article.title">
              </div>
              <div class="article-info">
                <h4 class="article-title">{{ article.title }}</h4>
                <p class="article-desc">{{ article.desc }}</p>
                <div class="article-meta">
                  <el-tag :type="article.statusType" size="small">{{ article.statusText }}</el-tag>
                  <span class="article-date">{{ article.date }}</span>
                  <div class="article-stats">
                    <span><el-icon><View /></el-icon> {{ article.views }}</span>
                    <span><el-icon><Star /></el-icon> {{ article.likes }}</span>
                  </div>
                </div>
              </div>
              <div class="article-actions">
                <el-button type="primary" text @click="handleEdit(article)">
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button type="danger" text @click="handleDelete(article)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
            
            <el-empty v-if="articles.length === 0" description="暂无文章" :image-size="100" />
          </div>
        </el-card>

        <!-- 文件管理 -->
        <el-card class="content-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon><Folder /></el-icon>
                <span>我的文件</span>
              </div>
              <el-upload
                action="/api/upload"
                :show-file-list="false"
                :on-success="handleUploadSuccess"
              >
                <el-button type="primary" text>
                  <el-icon><Upload /></el-icon>
                  上传文件
                </el-button>
              </el-upload>
            </div>
          </template>

          <el-row :gutter="16" class="file-grid">
            <el-col :xs="12" :sm="8" :md="6" :lg="6" v-for="file in files" :key="file.id">
              <div class="file-card">
                <div class="file-icon">
                  <el-icon size="48" :color="getFileColor(file.type)">
                    <component :is="getFileIcon(file.type)" />
                  </el-icon>
                </div>
                <div class="file-name">{{ file.name }}</div>
                <div class="file-size">{{ file.size }}</div>
              </div>
            </el-col>
          </el-row>
          
          <el-empty v-if="files.length === 0" description="暂无文件" :image-size="100" />
        </el-card>
      </el-col>

      <!-- 右侧 - 活动与数据 -->
      <el-col :xs="24" :sm="24" :md="8" :lg="8">
        <!-- 数据趋势 -->
        <el-card class="trend-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon><TrendCharts /></el-icon>
                <span>数据趋势</span>
              </div>
            </div>
          </template>

          <div class="trend-list">
            <div class="trend-item">
              <div class="trend-label">今日访问</div>
              <div class="trend-value">
                <span class="value">245</span>
                <span class="change up">+15%</span>
              </div>
              <div class="trend-bar">
                <div class="trend-bar-fill" style="width: 75%"></div>
              </div>
            </div>

            <div class="trend-item">
              <div class="trend-label">今日点赞</div>
              <div class="trend-value">
                <span class="value">89</span>
                <span class="change up">+8%</span>
              </div>
              <div class="trend-bar">
                <div class="trend-bar-fill" style="width: 60%"></div>
              </div>
            </div>

            <div class="trend-item">
              <div class="trend-label">今日评论</div>
              <div class="trend-value">
                <span class="value">32</span>
                <span class="change down">-3%</span>
              </div>
              <div class="trend-bar">
                <div class="trend-bar-fill" style="width: 40%"></div>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 最近活动 -->
        <el-card class="activity-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon><Clock /></el-icon>
                <span>最近活动</span>
              </div>
            </div>
          </template>

          <el-timeline class="activity-timeline">
            <el-timeline-item
              v-for="activity in activities"
              :key="activity.id"
              :timestamp="activity.time"
              :color="activity.color"
            >
              <div class="timeline-content">
                <div class="timeline-title">{{ activity.title }}</div>
                <div class="timeline-desc">{{ activity.desc }}</div>
              </div>
            </el-timeline-item>
          </el-timeline>
          
          <el-empty v-if="activities.length === 0" description="暂无活动" :image-size="80" />
        </el-card>

        <!-- 快捷功能 -->
        <el-card class="quick-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-icon><Operation /></el-icon>
                <span>快捷功能</span>
              </div>
            </div>
          </template>

          <div class="quick-list">
            <div class="quick-item" @click="$router.push('/user/profile')">
              <div class="quick-icon">
                <el-icon color="#409eff"><User /></el-icon>
              </div>
              <span>个人资料</span>
            </div>
            
            <div class="quick-item" @click="handleCreateContent">
              <div class="quick-icon">
                <el-icon color="#67c23a"><EditPen /></el-icon>
              </div>
              <span>写文章</span>
            </div>
            
            <div class="quick-item">
              <div class="quick-icon">
                <el-icon color="#e6a23c"><Setting /></el-icon>
              </div>
              <span>设置</span>
            </div>
            
            <div class="quick-item">
              <div class="quick-icon">
                <el-icon color="#f56c6c"><DataAnalysis /></el-icon>
              </div>
              <span>数据分析</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import {
  Document,
  View,
  Star,
  ChatLineSquare,
  Plus,
  Edit,
  Delete,
  Folder,
  Upload,
  TrendCharts,
  Clock,
  Operation,
  User,
  EditPen,
  Setting,
  DataAnalysis,
  Top,
  Bottom,
  Picture,
  Files,
  VideoPlay
} from '@element-plus/icons-vue'

const router = useRouter()

const stats = reactive({
  articles: 24,
  views: 3567,
  likes: 892,
  comments: 245
})

const articles = ref([
  {
    id: 1,
    title: 'Vue 3 Composition API 实战指南',
    desc: '深入理解Vue 3的Composition API,掌握现代化的组件开发方式',
    cover: 'https://picsum.photos/seed/article1/300/200',
    date: '2025-01-08',
    views: 456,
    likes: 89,
    statusType: 'success',
    statusText: '已发布'
  },
  {
    id: 2,
    title: 'TypeScript 高级类型系统详解',
    desc: '掌握TypeScript的高级类型系统,提升代码质量和开发效率',
    cover: 'https://picsum.photos/seed/article2/300/200',
    date: '2025-01-05',
    views: 324,
    likes: 67,
    statusType: 'success',
    statusText: '已发布'
  },
  {
    id: 3,
    title: '前端性能优化实践总结',
    desc: '从多个维度总结前端性能优化的最佳实践',
    cover: 'https://picsum.photos/seed/article3/300/200',
    date: '2025-01-02',
    views: 0,
    likes: 0,
    statusType: 'warning',
    statusText: '草稿'
  }
])

const files = ref([
  { id: 1, name: 'avatar.jpg', type: 'image', size: '256KB' },
  { id: 2, name: 'document.pdf', type: 'pdf', size: '1.2MB' },
  { id: 3, name: 'video.mp4', type: 'video', size: '15.6MB' },
  { id: 4, name: 'project.zip', type: 'zip', size: '8.9MB' }
])

const activities = ref([
  { id: 1, title: '发表了新文章', desc: 'Vue 3 Composition API 实战指南', time: '2小时前', color: '#409eff' },
  { id: 2, title: '收到新评论', desc: '有用户评论了你的文章', time: '5小时前', color: '#67c23a' },
  { id: 3, title: '上传了文件', desc: 'project.zip', time: '1天前', color: '#e6a23c' },
  { id: 4, title: '更新了资料', desc: '修改了个人简介', time: '2天前', color: '#909399' }
])

const handleCreateContent = () => {
  ElMessage.info('新建内容功能开发中...')
}

const handleViewAll = (type) => {
  ElMessage.info(`查看全部${type}功能开发中...`)
}

const handleEdit = (article) => {
  ElMessage.info(`编辑文章：${article.title}`)
}

const handleDelete = async (article) => {
  try {
    await ElMessageBox.confirm(`确定要删除文章"${article.title}"吗?`, '提示', {
      type: 'warning'
    })
    ElMessage.success('删除成功')
  } catch {
    // 取消删除
  }
}

const handleUploadSuccess = () => {
  ElMessage.success('文件上传成功')
}

const getFileIcon = (type) => {
  const iconMap = {
    image: 'Picture',
    pdf: 'Document',
    video: 'VideoPlay',
    zip: 'Files'
  }
  return iconMap[type] || 'Document'
}

const getFileColor = (type) => {
  const colorMap = {
    image: '#67c23a',
    pdf: '#f56c6c',
    video: '#409eff',
    zip: '#e6a23c'
  }
  return colorMap[type] || '#909399'
}
</script>

<style scoped>
.user-console {
  padding: 0;
}

/* 页面标题 */
/* PageHeader */
.page-header-section {
  margin-bottom: 24px;
}

.header-main {
  background: var(--glass-bg);
  backdrop-filter: blur(10px);
  border-radius: var(--border-radius-lg);
  padding: 20px 24px;
  box-shadow: var(--card-shadow);
  border: 1px solid var(--glass-border);
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
  position: relative;
  overflow: hidden;
}

.header-main::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: var(--bg-gradient);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
  flex: 1;
}

.header-icon {
  width: 48px;
  height: 48px;
  background: var(--bg-gradient);
  border-radius: var(--border-radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 4px 12px rgba(var(--primary-color-rgb), 0.3);
}

.header-info {
  flex: 1;
}

.header-title {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 4px 0;
}

.header-subtitle {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
}

/* 统计卡片 */
.stats-row {
  margin-bottom: 16px;
}

.stat-card {
  background: white;
  border-radius: 10px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 14px;
  transition: all 0.3s ease;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, var(--primary-color), var(--secondary-color));
  transform: scaleX(0);
  transition: transform 0.3s ease;
}

.stat-card:hover::before {
  transform: scaleX(1);
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.stat-icon-wrapper {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.primary-stat .stat-icon-wrapper { background: linear-gradient(135deg, var(--primary-color), var(--primary-hover)); }
.success-stat .stat-icon-wrapper { background: linear-gradient(135deg, #5ce1e6, #2dccd3); }
.warning-stat .stat-icon-wrapper { background: linear-gradient(135deg, #ffa751, #ffe259); }
.danger-stat .stat-icon-wrapper { background: linear-gradient(135deg, #ff6b95, #ff758c); }

.stat-content {
  flex: 1;
}

.stat-number {
  font-size: 22px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 2px;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
}

.stat-trend {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 12px;
}

.stat-trend.up {
  color: #67c23a;
  background: rgba(103, 194, 58, 0.1);
}

.stat-trend.down {
  color: #f56c6c;
  background: rgba(245, 108, 108, 0.1);
}

/* 主内容区 */
.main-row {
  margin-bottom: 16px;
}

.content-card,
.trend-card,
.activity-card,
.quick-card {
  border-radius: 16px;
  border: none;
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

/* 文章列表 */
.article-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.article-item {
  display: flex;
  gap: 16px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.article-item:hover {
  background: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transform: translateX(5px);
}

.article-cover {
  width: 120px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.article-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.article-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.article-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  line-height: 1.4;
}

.article-desc {
  font-size: 13px;
  color: #909399;
  margin: 0;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 12px;
  color: #909399;
}

.article-stats {
  display: flex;
  gap: 12px;
  margin-left: auto;
}

.article-stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.article-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex-shrink: 0;
}

/* 文件网格 */
.file-grid {
  margin: -8px;
}

.file-card {
  text-align: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 12px;
  transition: all 0.3s ease;
  cursor: pointer;
  margin-bottom: 16px;
}

.file-card:hover {
  background: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transform: translateY(-5px);
}

.file-icon {
  margin-bottom: 12px;
}

.file-name {
  font-size: 14px;
  color: #303133;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-size {
  font-size: 12px;
  color: #909399;
}

/* 数据趋势 */
.trend-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.trend-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.trend-label {
  font-size: 14px;
  color: #606266;
}

.trend-value {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.trend-value .value {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}

.trend-value .change {
  font-size: 12px;
  font-weight: 600;
}

.trend-value .change.up {
  color: #67c23a;
}

.trend-value .change.down {
  color: #f56c6c;
}

.trend-bar {
  height: 8px;
  background: #f5f7fa;
  border-radius: 4px;
  overflow: hidden;
}

.trend-bar-fill {
  height: 100%;
  background: linear-gradient(90deg, var(--primary-color), var(--secondary-color));
  border-radius: 4px;
  transition: width 0.3s ease;
}

/* 活动时间线 */
.activity-timeline {
  padding: 8px 0;
}

.timeline-content {
  padding: 4px 0;
}

.timeline-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.timeline-desc {
  font-size: 12px;
  color: #909399;
}

/* 快捷功能 */
.quick-list {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.quick-item:hover {
  background: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transform: translateY(-3px);
}

.quick-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.quick-item span {
  font-size: 14px;
  color: #606266;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header-main {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .header-left {
    width: 100%;
  }

  .article-item {
    flex-direction: column;
  }

  .article-cover {
    width: 100%;
    height: 180px;
  }

  .article-actions {
    flex-direction: row;
  }

  .quick-list {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
