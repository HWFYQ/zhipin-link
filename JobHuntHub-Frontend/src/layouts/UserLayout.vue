<template>
  <div class="user-layout"> 
    <!-- 顶部导航栏 -->
    <header class="user-header">
      <div class="header-container">
        <div class="header-left">
          <div class="logo-section" @click="router.push('/')">
            <el-icon class="logo-icon" size="28">
              <User />
            </el-icon>
            <span class="logo-text">用户中心</span>
          </div>
          
          <!-- 主导航菜单 -->
          <nav class="main-nav">
            <a 
              v-for="item in navItems" 
              :key="item.path"
              :class="['nav-item', { active: activeMenu === item.path }]"
              @click="handleNavClick(item.path)"
            >
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.title }}</span>
            </a>
          </nav>
        </div>
        
        <div class="header-right">
          <!-- 通知 -->
          <el-badge :value="3" :max="99" class="notification-badge">
            <el-button class="icon-btn" circle>
              <el-icon><Bell /></el-icon>
            </el-button>
          </el-badge>
          
          <!-- 用户信息 -->
          <el-dropdown @command="handleUserCommand" trigger="click">
            <div class="user-info">
              <el-avatar :size="36" :src="userStore.user?.avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.user?.nickname || userStore.user?.username }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  <span>个人资料</span>
                </el-dropdown-item>
                <el-dropdown-item command="home">
                  <el-icon><House /></el-icon>
                  <span>返回首页</span>
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>
    
    <!-- 主内容区域 -->
    <main class="user-main">
      <div class="content-container">
        <router-view v-slot="{ Component, route }">
          <transition name="fade" mode="out-in">
            <component :is="Component" :key="route.path" />
          </transition>
        </router-view>
      </div>
    </main>
    
    <!-- 底部 -->
    <footer class="user-footer">
      <div class="footer-container">
        <div class="footer-left">
          <span>© 2026 EchoOfMemories</span>
        </div>
        <div class="footer-right">
          <span class="user-role-tag">
            {{ userStore.user?.role === 'admin' ? '管理员' : '普通用户' }}
          </span>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { 
  User, 
  ArrowDown, 
  House, 
  SwitchButton,
  Odometer,
  Monitor,
  Bell
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = ref('/user/dashboard')

// 导航菜单项
const navItems = [
  { path: '/user/dashboard', title: '首页', icon: 'Odometer' },
  { path: '/user/profile', title: '个人资料', icon: 'User' },
  { path: '/user/console', title: '控制台', icon: 'Monitor' }
]

// 监听路由变化
watch(
  () => route.path,
  (newPath) => {
    activeMenu.value = newPath
  },
  { immediate: true }
)

// 导航点击
const handleNavClick = (path) => {
  if (path !== route.path) {
    router.push(path)
  }
}

// 用户操作
const handleUserCommand = async (command) => {
  switch (command) {
    case 'profile':
      router.push('/user/profile')
      break
    case 'home':
      router.push('/')
      break
    case 'logout':
      await userStore.logout()
      router.push('/login')
      break
  }
}
</script>

<style scoped>
.user-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

/* 顶部导航栏 */
.user-header {
  background: var(--glass-bg);
  backdrop-filter: blur(10px);
  box-shadow: var(--card-shadow);
  border-bottom: 1px solid var(--glass-border);
  position: sticky;
  top: 0;
  z-index: 100;
  height: 64px;
}

.header-container {
  width: 100%;
  height: 100%;
  padding: 0 8%;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 40px;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.logo-section:hover {
  transform: translateY(-2px);
}

.logo-icon {
  background: var(--bg-gradient);
  color: white;
  border-radius: var(--border-radius-md);
  padding: 6px;
  box-shadow: 0 4px 12px rgba(var(--primary-color-rgb), 0.3);
  transition: var(--transition-normal);
}

.logo-text {
  font-size: 20px;
  font-weight: 700;
  background: var(--bg-gradient);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.main-nav {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: var(--border-radius-md);
  font-size: 15px;
  font-weight: 500;
  color: var(--text-secondary);
  cursor: pointer;
  transition: var(--transition-normal);
  position: relative;
  text-decoration: none;
}

.nav-item:hover {
  color: var(--primary-color);
  background: rgba(var(--primary-color-rgb), 0.08);
  transform: translateY(-1px);
}

.nav-item.active {
  color: white;
  background: var(--bg-gradient);
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(var(--primary-color-rgb), 0.3);
}

.nav-item.active::after {
  display: none;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.notification-badge {
  cursor: pointer;
}

.icon-btn {
  width: 40px;
  height: 40px;
  background: rgba(var(--primary-color-rgb), 0.05);
  border: none;
  transition: var(--transition-normal);
}

.icon-btn:hover {
  background: rgba(var(--primary-color-rgb), 0.12);
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(var(--primary-color-rgb), 0.15);
}

.notification-badge :deep(.el-badge__content) {
  background: var(--bg-gradient);
  border: none;
  font-weight: 600;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 12px 6px 6px;
  border-radius: var(--border-radius-full);
  background: rgba(var(--primary-color-rgb), 0.05);
  cursor: pointer;
  transition: var(--transition-normal);
}

.user-info:hover {
  background: rgba(var(--primary-color-rgb), 0.12);
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(var(--primary-color-rgb), 0.15);
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-icon {
  font-size: 12px;
  color: #909399;
  transition: transform 0.3s ease;
}

.user-info:hover .dropdown-icon {
  transform: rotate(180deg);
}

:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
}

:deep(.el-dropdown-menu__item:hover) {
  background-color: rgba(var(--primary-color-rgb), 0.05);
}

/* 主内容区域 - 84%宽度 */
.user-main {
  flex: 1;
  width: 100%;
  padding: 24px 0;
}

.content-container {
  width: 84%;
  margin: 0 auto;
  min-height: calc(100vh - 64px - 80px);
}

/* 底部 */
.user-footer {
  background: var(--glass-bg);
  backdrop-filter: blur(10px);
  border-top: 1px solid var(--glass-border);
  padding: 20px 0;
  margin-top: auto;
  position: relative;
}

.user-footer::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: var(--bg-gradient);
  opacity: 0.3;
}

.footer-container {
  width: 84%;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
  color: var(--text-secondary);
}

.separator {
  color: var(--text-light);
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-role-tag {
  padding: 6px 14px;
  background: var(--bg-gradient);
  color: white;
  border-radius: var(--border-radius-full);
  font-size: 12px;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(var(--primary-color-rgb), 0.3);
}

/* 动画效果 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease, transform 0.3s ease;
}

.fade-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .header-container,
  .content-container,
  .footer-container {
    width: 90%;
  }
}

@media (max-width: 992px) {
  .header-container,
  .content-container,
  .footer-container {
    width: 95%;
  }
  
  .header-left {
    gap: 20px;
  }
  
  .logo-text {
    display: none;
  }
}

@media (max-width: 768px) {
  .main-nav {
    display: none;
  }
  
  .username {
    display: none;
  }
  
  .footer-left span:not(.separator) {
    font-size: 12px;
  }
}
</style>
