<template>
  <div class="admin-layout">
    <el-container>
      <!-- 顶部导航 -->
      <el-header class="admin-header">
        <div class="header-left">
          <el-icon
            class="menu-toggle"
            size="20"
            @click="toggleSidebar"
          >
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>

          <div class="admin-title">
            <div class="logo-icon">
              <el-icon size="20"><Suitcase /></el-icon>
            </div>
            <span class="logo-text">智聘Link</span>
            <span class="logo-badge">管理后台</span>
          </div>

          <!-- 面包屑导航 -->
          <el-breadcrumb class="breadcrumb" separator="/">
            <el-breadcrumb-item
              v-for="item in breadcrumbList"
              :key="item.path"
              :to="item.path"
            >
              {{ item.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <!-- 工具栏 -->
          <div class="header-tools">
            <el-tooltip content="刷新页面" placement="bottom">
              <el-icon class="tool-icon" :size="30" @click="refreshPage">
                <Refresh  />
              </el-icon>
            </el-tooltip>

            <el-tooltip content="全屏" placement="bottom">
              <el-icon class="tool-icon" :size="30" @click="toggleFullscreen">
                <FullScreen />
              </el-icon>
            </el-tooltip>
          </div>

          <!-- 用户信息 -->
          <el-dropdown @command="handleUserCommand" trigger="click">
            <div class="user-info">
              <el-avatar :size="32" :src="userStore.user?.avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.user?.nickname || userStore.user?.username }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu class="user-dropdown-menu">
                <div class="dropdown-header">
                  <el-avatar :size="50" :src="userStore.user?.avatar">
                    <el-icon><User /></el-icon>
                  </el-avatar>
                  <div class="dropdown-user-info">
                    <div class="dropdown-username">{{ userStore.user?.nickname || userStore.user?.username }}</div>
                    <div class="dropdown-email">{{ userStore.user?.email || '未设置邮箱' }}</div>
                  </div>
                </div>
                <div class="dropdown-divider"></div>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  <span>个人资料</span>
                </el-dropdown-item>
                <el-dropdown-item command="home">
                  <el-icon><House /></el-icon>
                  <span>返回首页</span>
                </el-dropdown-item>
                <div class="dropdown-divider"></div>
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-container class="main-container">
        <!-- 侧边栏 -->
        <el-aside class="admin-sidebar" :width="sidebarWidth">
          <el-menu
            :default-active="activeMenu"
            :collapse="isCollapse"
                      class="sidebar-menu"
            @select="handleMenuSelect"
          >
            <el-menu-item index="/admin/dashboard">
              <el-icon><Odometer /></el-icon>
              <template #title>仪表盘</template>
            </el-menu-item>

            <el-menu-item index="/admin/users">
              <el-icon><User /></el-icon>
              <template #title>用户管理</template>
            </el-menu-item>

            <el-menu-item index="/admin/companies">
              <el-icon><OfficeBuilding /></el-icon>
              <template #title>企业管理</template>
            </el-menu-item>

            <el-menu-item index="/admin/job-audit">
              <el-icon><Suitcase /></el-icon>
              <template #title>职位审核</template>
            </el-menu-item>

            <el-menu-item index="/admin/application-statistics">
              <el-icon><DataAnalysis /></el-icon>
              <template #title>投递统计</template>
            </el-menu-item>

            <el-menu-item index="/admin/settings">
              <el-icon><Setting /></el-icon>
              <template #title>系统设置</template>
            </el-menu-item>

            <el-menu-item index="/admin/profile">
              <el-icon><User /></el-icon>
              <template #title>个人资料</template>
            </el-menu-item>
          </el-menu>
        </el-aside>

        <!-- 主内容区 -->
        <el-main class="admin-main">
          <div class="main-content">
            <router-view v-slot="{ Component, route }">
              <transition name="fade" mode="out-in">
                <component :is="Component" :key="route.path" />
              </transition>
            </router-view>
          </div>
        </el-main>
      </el-container>

      <!-- 底部 -->
      <el-footer class="admin-footer">
        <div class="footer-content">
          <div class="footer-left">
            2026 智聘Link 管理后台 | 智能招聘平台
          </div>
          <div class="footer-right">
            <span class="status-indicator">
              <el-icon class="status-icon" color="#409eff"><CircleCheckFilled /></el-icon>
              系统运行正常
            </span>
          </div>
        </div>
      </el-footer>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import {
  Fold,
  Expand,
  Setting,
  Refresh,
  FullScreen,
  User,
  ArrowDown,
  House,
  SwitchButton,
  Odometer,
  Document,
  CircleCheckFilled,
  OfficeBuilding,
  Suitcase,
  DataAnalysis
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const activeMenu = ref('/admin/dashboard')

const sidebarWidth = computed(() => isCollapse.value ? '64px' : '220px')

// 面包屑导航数据
const breadcrumbList = computed(() => {
  const pathArray = route.path.split('/').filter(path => path)
  const breadcrumbs = []

  let currentPath = ''
  pathArray.forEach((path, index) => {
    currentPath += `/${path}`

    if (index === 0) {
      breadcrumbs.push({ title: '管理后台', path: '/admin' })
    } else {
      let title = path
      switch (path) {
        case 'dashboard':
          title = '仪表盘'
          break
        case 'users':
          title = '用户管理'
          break
        case 'companies':
          title = '企业管理'
          break
        case 'job-audit':
          title = '职位审核'
          break
        case 'application-statistics':
          title = '投递统计'
          break
        case 'settings':
          title = '系统设置'
          break
        case 'profile':
          title = '个人资料'
          break
      }
      breadcrumbs.push({ title, path: currentPath })
    }
  })

  return breadcrumbs
})

// 监听路由变化
watch(
  () => route.path,
  (newPath) => {
    activeMenu.value = newPath
  },
  { immediate: true }
)

// 切换侧边栏
const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
}

// 菜单选择
const handleMenuSelect = (index) => {
  if (index !== route.path) {
    router.push(index)
  }
}

// 用户操作
const handleUserCommand = async (command) => {
  switch (command) {
    case 'profile':
      router.push('/admin/profile')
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

// 刷新页面
const refreshPage = () => {
  location.reload()
}

// 全屏切换
const toggleFullscreen = () => {
  if (document.fullscreenElement) {
    document.exitFullscreen()
  } else {
    document.documentElement.requestFullscreen()
  }
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
  overflow: hidden;
}

.admin-header {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  border-bottom: none;
  padding: 0 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  box-shadow: 0 2px 12px rgba(255, 106, 0, 0.3);
  position: relative;
  z-index: 10;
}

.admin-header::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 2px;
  background: linear-gradient(to right, transparent, rgba(255, 255, 255, 0.3), transparent);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.menu-toggle {
  cursor: pointer;
  color: rgba(255, 255, 255, 0.85);
  transition: all 0.3s;
}

.menu-toggle:hover {
  color: #fff;
  transform: scale(1.1);
}

.admin-title {
  display: flex;
  align-items: center;
  gap: 8px;
  position: relative;
  padding-left: 2px;
}

.logo-icon {
  background: rgba(255, 255, 255, 0.2);
  color: white;
  border-radius: 8px;
  padding: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.admin-title:hover .logo-icon {
  background: rgba(255, 255, 255, 0.3);
  transform: scale(1.05);
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 0.5px;
}

.logo-badge {
  font-size: 11px;
  font-weight: 500;
  color: #fff;
  background: rgba(255, 255, 255, 0.2);
  padding: 2px 8px;
  border-radius: 10px;
  margin-left: 4px;
}

.breadcrumb {
  margin-left: 20px;
  padding: 6px 14px;
  background-color: rgba(255, 255, 255, 0.15);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

:deep(.el-breadcrumb__item) {
  display: inline-flex;
  align-items: center;
}

:deep(.el-breadcrumb__inner) {
  font-weight: 500;
  transition: all 0.3s ease;
  color: rgba(255, 255, 255, 0.85);
}

:deep(.el-breadcrumb__inner.is-link) {
  color: rgba(255, 255, 255, 0.85);
}

:deep(.el-breadcrumb__inner.is-link:hover) {
  color: #fff;
  text-decoration: none;
}

:deep(.el-breadcrumb__separator) {
  color: rgba(255, 255, 255, 0.5);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.header-tools {
  display: flex;
  align-items: center;
  gap: 15px;
}

.tool-icon {
  cursor: pointer;
  color: rgba(255, 255, 255, 0.85);
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.15);
  padding: 6px;
  border-radius: 50%;
}

.tool-icon:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.25);
  transform: translateY(-2px);
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 6px 16px;
  height: 44px;
  border-radius: 22px;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.2);
  position: relative;
  overflow: hidden;
}

.user-info::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(120deg, rgba(255,255,255,0) 30%, rgba(255,255,255,0.8) 50%, rgba(255,255,255,0) 70%);
  transform: translateX(-100%);
  transition: all 0.6s ease;
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.25);
  transform: translateY(-2px);
  border-color: rgba(255, 255, 255, 0.3);
}

.user-info:hover::before {
  transform: translateX(100%);
}

.username {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  line-height: 1.2;
  margin-left: 8px;
}

.user-role-tag {
  font-size: 11px;
  color: #909399;
  line-height: 1.2;
}

.dropdown-icon {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.85);
  margin-left: 4px;
  transition: transform 0.3s ease;
}

.user-info:hover .dropdown-icon {
  transform: rotate(180deg);
  color: #fff;
}

.main-container {
  height: calc(100vh - 64px - 56px);
}

.admin-sidebar {
  background: white;
  transition: width 0.3s;
  border-right: 1px solid rgba(0, 0, 0, 0.06);
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.04);
}

.sidebar-menu {
  border-right: none;
  background: white;
  height: 100%;
}

.sidebar-menu :deep(.el-menu-item),
.sidebar-menu :deep(.el-sub-menu .el-sub-menu__title) {
  color: var(--text-primary);
  background: transparent;
  transition: all 0.3s ease;
  margin: 4px 12px;
  border-radius: var(--border-radius-sm);
  font-weight: 500;
}

/* 子菜单项样式 */
.sidebar-menu :deep(.el-sub-menu .el-menu) {
  background: rgba(var(--primary-color-rgb), 0.02);
}

.sidebar-menu :deep(.el-sub-menu .el-menu .el-menu-item) {
  color: var(--text-secondary);
  background: transparent;
  margin: 4px 12px;
  border-radius: var(--border-radius-sm);
}

.sidebar-menu :deep(.el-menu-item:hover),
.sidebar-menu :deep(.el-sub-menu .el-sub-menu__title:hover),
.sidebar-menu :deep(.el-sub-menu .el-menu .el-menu-item:hover) {
  color: var(--primary-color);
  background: rgba(var(--primary-color-rgb), 0.1);
  transform: translateX(4px);
}

.sidebar-menu :deep(.el-menu-item.is-active),
.sidebar-menu :deep(.el-sub-menu .el-menu .el-menu-item.is-active) {
  color: white;
  background: var(--bg-gradient);
  box-shadow: 0 4px 12px rgba(var(--primary-color-rgb), 0.3);
  font-weight: 600;
}

.sidebar-menu :deep(.el-menu-item.is-active)::before,
.sidebar-menu :deep(.el-sub-menu .el-menu .el-menu-item.is-active)::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 60%;
  background: white;
  border-radius: 0 2px 2px 0;
}

.admin-main {
  background: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}

.main-content {
  min-height: calc(100vh - 140px);
}

.admin-footer {
  background: white;
  border-top: 1px solid rgba(0, 0, 0, 0.06);
  padding: 0 28px;
  height: 56px;
  position: relative;
}

.admin-footer::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 2px;
  background: linear-gradient(to right, transparent, rgba(var(--primary-color-rgb), 0.12), transparent);
}

.footer-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  font-size: 14px;
  color: #909399;
}

.status-indicator {
  display: flex;
  align-items: center;
  gap: 5px;
}

.status-icon {
  font-size: 14px;
}

/* 下拉菜单样式 */
.user-dropdown-menu {
  min-width: 240px;
  padding: 0;
  overflow: hidden;
  border-radius: 8px;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
}

.dropdown-header {
  padding: 16px;
  background: linear-gradient(135deg, rgba(var(--primary-color-rgb), 0.05), rgba(var(--secondary-color-rgb), 0.05));
  display: flex;
  align-items: center;
}

.dropdown-user-info {
  margin-left: 12px;
  overflow: hidden;
}

.dropdown-username {
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
  font-size: 15px;
}

.dropdown-email {
  color: #909399;
  font-size: 12px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.dropdown-divider {
  height: 1px;
  background-color: #f0f0f0;
  margin: 4px 0;
}

:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  line-height: 1.5;
  font-size: 14px;
  transition: all 0.3s ease;
}

:deep(.el-dropdown-menu__item:hover) {
  background-color: rgba(var(--primary-color-rgb), 0.05);
  transform: translateX(5px);
}

:deep(.el-dropdown-menu__item .el-icon) {
  margin-right: 10px;
  font-size: 16px;
  color: #606266;
  transition: all 0.3s ease;
}

:deep(.el-dropdown-menu__item:hover .el-icon) {
  color: var(--primary-color);
  transform: scale(1.1);
}

/* 动画效果 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .admin-header {
    padding: 0 15px;
  }

  .header-left {
    gap: 15px;
  }

  .breadcrumb {
    display: none;
  }

  .admin-main {
    padding: 15px;
  }

  .sidebar-menu {
    width: 200px;
  }
}
</style>
