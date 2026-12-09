<template>
  <div class="user-dashboard">
    <!-- PageHeader with Weather -->
    <div class="page-header-section">
      <div class="header-main">
        <div class="header-left">
          <el-avatar :size="64" :src="userStore.user?.avatar" class="user-avatar">
            <el-icon size="32"><User /></el-icon>
          </el-avatar>
          <div class="user-info">
            <h2 class="welcome-title">
              欢迎回来，{{ userStore.user?.nickname || userStore.user?.username }}！
            </h2>
            <p class="welcome-subtitle">{{ currentDate }}</p>
            <p class="user-bio">
               {{ userStore.user?.bio || '这个人很懒，还没有填写个人简介' }}
            </p>
            <div class="user-tags">
              <el-tag :type="userStore.user?.role === 'admin' ? 'danger' : 'success'" size="small">
                {{ getRoleText(userStore.user?.role) }}
              </el-tag>
              <span class="login-info">上次登录：{{ lastLoginTime }}</span>
            </div>
          </div>
        </div>
        <div class="header-right">
          <div class="weather-widget">
            <el-icon size="28" class="weather-icon"><Sunny /></el-icon>
            <div class="weather-info">
              <div class="weather-temp">{{ weather.temp }}°C</div>
              <div class="weather-desc">{{ weather.description }}</div>
            </div>
          </div>
          <el-button type="primary" @click="$router.push('/user/profile')">
            <el-icon><Edit /></el-icon>
            完善资料
          </el-button>
        </div>
      </div>
    </div>

    <!-- 统计卡片网格 - 4列 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card primary-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon size="28"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.totalPosts }}</div>
              <div class="stat-label">我的文章</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card success-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon size="28"><Star /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.totalLikes }}</div>
              <div class="stat-label">获得点赞</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card warning-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon size="28"><View /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.totalViews }}</div>
              <div class="stat-label">访问量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :xs="12" :sm="12" :md="6" :lg="6">
        <el-card class="stat-card danger-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon size="28"><ChatLineSquare /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.totalComments }}</div>
              <div class="stat-label">评论数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 主要内容区 - 左右布局 (8:4) -->
    <el-row :gutter="20" class="main-content-row">
      <!-- 左侧 - 快捷操作 -->
      <el-col :xs="24" :sm="24" :md="16" :lg="16">
        <el-card class="section-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="header-title">快捷操作</span>
              <el-icon class="header-icon"><Operation /></el-icon>
            </div>
          </template>
          
          <el-row :gutter="16" class="actions-grid">
            <el-col :span="8" v-for="action in quickActions" :key="action.id">
              <div class="action-card" @click="handleActionClick(action.path)">
                <div class="action-icon" :style="{ background: action.color }">
                  <el-icon size="32"><component :is="action.icon" /></el-icon>
                </div>
                <div class="action-title">{{ action.title }}</div>
                <div class="action-desc">{{ action.desc }}</div>
              </div>
            </el-col>
          </el-row>
        </el-card>
        
        <!-- 最近文章 -->
        <el-card class="section-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="header-title">最近文章</span>
              <el-button text @click="$router.push('/user/console')">查看更多</el-button>
            </div>
          </template>
          
          <div class="article-list">
            <div v-for="article in recentArticles" :key="article.id" class="article-item">
              <div class="article-content">
                <h4 class="article-title">{{ article.title }}</h4>
                <div class="article-meta">
                  <span class="article-date">{{ article.date }}</span>
                  <el-tag :type="article.status === 'published' ? 'success' : 'warning'" size="small">
                    {{ article.status === 'published' ? '已发布' : '草稿' }}
                  </el-tag>
                </div>
              </div>
              <div class="article-stats">
                <span><el-icon><View /></el-icon> {{ article.views }}</span>
                <span><el-icon><Star /></el-icon> {{ article.likes }}</span>
              </div>
            </div>
            
            <el-empty v-if="recentArticles.length === 0" description="暂无文章" :image-size="100" />
          </div>
        </el-card>
      </el-col>
      
      <!-- 右侧 - 活动与通知 -->
      <el-col :xs="24" :sm="24" :md="8" :lg="8">
        <!-- 最近活动 -->
        <el-card class="section-card activity-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="header-title">最近活动</span>
              <el-icon class="header-icon"><Clock /></el-icon>
            </div>
          </template>
          
          <div class="activity-list">
            <div v-for="activity in recentActivities" :key="activity.id" class="activity-item">
              <div class="activity-dot" :style="{ background: activity.color }"></div>
              <div class="activity-content">
                <div class="activity-title">{{ activity.title }}</div>
                <div class="activity-time">{{ activity.time }}</div>
              </div>
            </div>
            
            <el-empty v-if="recentActivities.length === 0" description="暂无活动" :image-size="80" />
          </div>
        </el-card>
        
        <!-- 系统通知 -->
        <el-card class="section-card notification-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="header-title">系统通知</span>
              <el-badge :value="3" class="notification-badge">
                <el-icon class="header-icon"><Bell /></el-icon>
              </el-badge>
            </div>
          </template>
          
          <div class="notification-list">
            <div v-for="notification in notifications" :key="notification.id" class="notification-item">
              <el-icon :color="notification.color" size="18">
                <component :is="notification.icon" />
              </el-icon>
              <div class="notification-content">
                <div class="notification-text">{{ notification.text }}</div>
                <div class="notification-time">{{ notification.time }}</div>
              </div>
            </div>
            
            <el-empty v-if="notifications.length === 0" description="暂无通知" :image-size="80" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { 
  User, 
  Edit, 
  Document, 
  Star, 
  View, 
  ChatLineSquare, 
  Monitor, 
  Setting,
  Operation,
  Clock,
  Bell,
  Files,
  DataAnalysis,
  Sunny
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

// 天气数据
const weather = reactive({
  temp: 22,
  description: '晴朗'
})

const currentDate = computed(() => {
  return new Date().toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
})

const lastLoginTime = ref('2025-01-02 10:30:00')

const stats = reactive({
  totalPosts: 12,
  totalLikes: 156,
  totalViews: 2341,
  totalComments: 89
})

const quickActions = [
  { id: 1, title: '控制台', desc: '内容管理', icon: 'Monitor', color: 'linear-gradient(135deg, #409eff 0%, #66b1ff 100%)', path: '/user/console' },
  { id: 2, title: '个人资料', desc: '编辑信息', icon: 'User', color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)', path: '/user/profile' },
  { id: 3, title: '文件管理', desc: '查看文件', icon: 'Files', color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)', path: '/user/console' },
  { id: 4, title: '数据统计', desc: '查看报表', icon: 'DataAnalysis', color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)', path: '/user/console' },
  { id: 5, title: '账户设置', desc: '修改密码', icon: 'Setting', color: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)', path: '/user/profile' },
  { id: 6, title: '消息中心', desc: '查看通知', icon: 'Bell', color: 'linear-gradient(135deg, #30cfd0 0%, #330867 100%)', path: '/user/console' }
]

const recentArticles = ref([
  { id: 1, title: 'Vue 3 组件开发最佳实践', date: '2025-01-08', status: 'published', views: 234, likes: 45 },
  { id: 2, title: 'TypeScript 高级类型详解', date: '2025-01-05', status: 'published', views: 189, likes: 32 },
  { id: 3, title: '前端性能优化技巧', date: '2025-01-02', status: 'draft', views: 0, likes: 0 }
])

const recentActivities = ref([
  { id: 1, title: '更新了个人资料', time: '2小时前', color: '#409eff' },
  { id: 2, title: '发表了新文章', time: '1天前', color: '#67c23a' },
  { id: 3, title: '收到新评论', time: '2天前', color: '#e6a23c' },
  { id: 4, title: '修改了账户设置', time: '3天前', color: '#f56c6c' }
])

const notifications = ref([
  { id: 1, text: '系统将于今晚进行维护', time: '1小时前', icon: 'Warning', color: '#e6a23c' },
  { id: 2, text: '您的文章获得了新评论', time: '3小时前', icon: 'ChatLineSquare', color: '#409eff' },
  { id: 3, text: '账户安全提醒', time: '1天前', icon: 'Lock', color: '#f56c6c' }
])

const getRoleText = (role) => {
  const roleMap = {
    admin: '管理员',
    user: '普通用户',
    vip: 'VIP用户'
  }
  return roleMap[role] || '用户'
}

const handleActionClick = (path) => {
  if (path) {
    router.push(path)
  }
}
</script>

<style scoped>
.user-dashboard {
  padding: 0;
}

/* PageHeader */
.page-header-section {
  margin-bottom: 20px;
}

.header-main {
  background: var(--glass-bg);
  backdrop-filter: blur(10px);
  border-radius: var(--border-radius-lg);
  padding: 24px 28px;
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
  gap: 20px;
}

.user-avatar {
  box-shadow: 0 4px 12px rgba(var(--primary-color-rgb), 0.3);
}

.user-info {
  flex: 1;
}

.welcome-title {
  font-size: 24px;
  font-weight: 700;
  margin: 0 0 6px 0;
  background: var(--bg-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.welcome-subtitle {
  font-size: 14px;
  margin: 0 0 8px 0;
  color: var(--text-secondary);
}

.user-bio {
  font-size: 13px;
  margin: 0 0 12px 0;
  color: var(--text-primary);
  line-height: 1.6;
  font-style: italic;
  opacity: 0.85;
  padding: 8px 12px;
  background: rgba(var(--primary-color-rgb), 0.05);
  border-radius: 8px;
  border-left: 3px solid var(--primary-color);
}

.user-tags {
  display: flex;
  align-items: center;
  gap: 12px;
}

.login-info {
  font-size: 13px;
  color: var(--text-secondary);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.weather-widget {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  background: rgba(var(--primary-color-rgb), 0.08);
  border-radius: var(--border-radius-md);
  border: 1px solid rgba(var(--primary-color-rgb), 0.15);
}

.weather-icon {
  color: var(--accent-color);
}

.weather-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.weather-temp {
  font-size: 16px;
  font-weight: 700;
  color: var(--text-primary);
}

.weather-desc {
  font-size: 12px;
  color: var(--text-secondary);
  background: rgba(255, 255, 255, 0.2);
  padding: 4px 12px;
  border-radius: 12px;
}

.banner-right {
  flex-shrink: 0;
}

/* 统计卡片 */
.stats-row {
  margin-bottom: 16px;
}

.stat-card {
  border-radius: 10px;
  border: none;
  transition: all 0.3s ease;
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
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 12px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  transition: all 0.3s ease;
}

.primary-card .stat-icon { background: linear-gradient(135deg, var(--primary-color), var(--primary-hover)); }
.success-card .stat-icon { background: linear-gradient(135deg, #5ce1e6, #2dccd3); }
.warning-card .stat-icon { background: linear-gradient(135deg, #ffa751, #ffe259); }
.danger-card .stat-icon { background: linear-gradient(135deg, #ff6b95, #ff758c); }

.stat-card:hover .stat-icon {
  transform: scale(1.1) rotate(5deg);
}

.stat-number {
  font-size: 22px;
  font-weight: 700;
  color: #303133;
  line-height: 1;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  color: #909399;
}

/* 主要内容区 */
.main-content-row {
  margin-bottom: 16px;
}

.section-card {
  margin-bottom: 16px;
  border-radius: 10px;
  border: none;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.header-icon {
  font-size: 18px;
  color: #909399;
}

/* 快捷操作网格 */
.actions-grid {
  margin: -8px;
}

.action-card {
  text-align: center;
  padding: 20px;
  border-radius: 12px;
  background: #f5f7fa;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-bottom: 16px;
}

.action-card:hover {
  background: white;
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.action-icon {
  width: 64px;
  height: 64px;
  margin: 0 auto 12px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  transition: all 0.3s ease;
}

.action-card:hover .action-icon {
  transform: scale(1.1) rotate(5deg);
}

.action-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 6px;
}

.action-desc {
  font-size: 13px;
  color: #909399;
}

/* 文章列表 */
.article-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.article-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.article-title {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  margin: 0 0 8px 0;
}

.article-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.article-date {
  font-size: 13px;
  color: #909399;
}

.article-stats {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #909399;
  flex-shrink: 0;
}

.article-stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 活动列表 */
.activity-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.activity-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.activity-item:hover {
  background: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.activity-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  margin-top: 6px;
  flex-shrink: 0;
}

.activity-title {
  font-size: 14px;
  color: #303133;
  margin-bottom: 4px;
}

.activity-time {
  font-size: 12px;
  color: #909399;
}

/* 通知列表 */
.notification-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.notification-item:hover {
  background: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.notification-text {
  font-size: 14px;
  color: #303133;
  margin-bottom: 4px;
}

.notification-time {
  font-size: 12px;
  color: #909399;
}

.notification-badge {
  margin-left: 8px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .banner-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 20px;
  }
  
  .welcome-title {
    font-size: 20px;
  }
  
  .actions-grid .el-col {
    margin-bottom: 12px;
  }
}
</style>
