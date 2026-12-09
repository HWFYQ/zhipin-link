<template>
  <div class="jobseeker-layout">
    <Header />
    
    <div class="layout-container">
      <aside :class="['sidebar', { collapsed: sidebarCollapsed }]">
        <div class="sidebar-header">
          <h3 v-if="!sidebarCollapsed" class="sidebar-title">求职者中心</h3>
          <el-button 
            class="collapse-btn" 
            :icon="sidebarCollapsed ? Expand : Fold"
            circle 
            @click="toggleSidebar"
          />
        </div>
        
        <el-menu
          :default-active="activeMenu"
          class="sidebar-menu"
          :collapse="sidebarCollapsed"
          :collapse-transition="false"
          @select="handleMenuSelect"
        >
          <el-menu-item index="/jobseeker/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <template #title>首页</template>
          </el-menu-item>
          
          <el-menu-item index="/jobseeker/job-search">
            <el-icon><Search /></el-icon>
            <template #title>职位搜索</template>
          </el-menu-item>
          
          <el-menu-item index="/jobseeker/my-applications">
            <el-icon><Files /></el-icon>
            <template #title>我的投递</template>
          </el-menu-item>
          
          <el-menu-item index="/jobseeker/my-favorites">
            <el-icon><Star /></el-icon>
            <template #title>我的收藏</template>
          </el-menu-item>
          
          <el-menu-item index="/jobseeker/my-resumes">
            <el-icon><Document /></el-icon>
            <template #title>我的简历</template>
          </el-menu-item>
          
          <el-menu-item index="/jobseeker/my-interviews">
            <el-icon><Calendar /></el-icon>
            <template #title>我的面试</template>
          </el-menu-item>

          <el-menu-item index="/jobseeker/messages">
            <el-icon><ChatLineSquare /></el-icon>
            <template #title>消息中心</template>
          </el-menu-item>
          
          <el-menu-item index="/jobseeker/profile">
            <el-icon><User /></el-icon>
            <template #title>个人资料</template>
          </el-menu-item>
        </el-menu>
      </aside>
      
      <main class="main-content">
        <div class="content-wrapper">
          <router-view v-slot="{ Component }">
            <transition name="fade" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </div>
      </main>
    </div>
    
    <Footer />
    
    <div 
      v-if="showMobileSidebar" 
      class="mobile-sidebar-overlay"
      @click="showMobileSidebar = false"
    >
      <div class="mobile-sidebar" @click.stop>
        <div class="mobile-sidebar-header">
          <h3>求职者中心</h3>
          <el-icon @click="showMobileSidebar = false" class="close-icon">
            <Close />
          </el-icon>
        </div>
        <el-menu
          :default-active="activeMenu"
          class="mobile-menu"
          @select="handleMobileMenuSelect"
        >
          <el-menu-item index="/jobseeker/dashboard">
            <el-icon><HomeFilled /></el-icon>
            <template #title>首页</template>
          </el-menu-item>
          <el-menu-item index="/jobseeker/job-search">
            <el-icon><Search /></el-icon>
            <template #title>职位搜索</template>
          </el-menu-item>
          <el-menu-item index="/jobseeker/my-applications">
            <el-icon><Files /></el-icon>
            <template #title>我的投递</template>
          </el-menu-item>
          <el-menu-item index="/jobseeker/my-favorites">
            <el-icon><Star /></el-icon>
            <template #title>我的收藏</template>
          </el-menu-item>
          <el-menu-item index="/jobseeker/my-resumes">
            <el-icon><Document /></el-icon>
            <template #title>我的简历</template>
          </el-menu-item>
          <el-menu-item index="/jobseeker/my-interviews">
            <el-icon><Calendar /></el-icon>
            <template #title>我的面试</template>
          </el-menu-item>
          <el-menu-item index="/jobseeker/messages">
            <el-icon><ChatLineSquare /></el-icon>
            <template #title>消息中心</template>
          </el-menu-item>
          <el-menu-item index="/jobseeker/profile">
            <el-icon><User /></el-icon>
            <template #title>个人资料</template>
          </el-menu-item>
        </el-menu>
      </div>
    </div>
    
    <el-button 
      class="mobile-menu-btn"
      :icon="Menu"
      circle
      @click="showMobileSidebar = true"
    />
  </div>
</template>

<script setup>
import { ref, watch, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Header from './Header.vue'
import Footer from './Footer.vue'
import {
  HomeFilled,
  Search,
  Files,
  Star,
  Document,
  Calendar,
  User,
  Fold,
  Expand,
  Menu,
  Close,
  ChatLineSquare
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const activeMenu = ref(route.path)
const sidebarCollapsed = ref(false)
const showMobileSidebar = ref(false)

watch(
  () => route.path,
  (newPath) => {
    activeMenu.value = newPath
  }
)

const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value
}

const handleMenuSelect = (index) => {
  if (index !== route.path) {
    router.push(index)
  }
}

const handleMobileMenuSelect = (index) => {
  showMobileSidebar.value = false
  if (index !== route.path) {
    router.push(index)
  }
}

const handleResize = () => {
  if (window.innerWidth <= 768) {
    sidebarCollapsed.value = false
  }
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
  handleResize()
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.jobseeker-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.layout-container {
  display: flex;
  flex: 1;
  position: relative;
  min-height: calc(100vh - 120px);
}

.sidebar {
  width: 220px;
  background: white;
  border-right: 1px solid rgba(0, 0, 0, 0.06);
  transition: width 0.3s ease;
  position: sticky;
  top: 64px;
  height: calc(100vh - 120px);
  overflow-y: auto;
  flex-shrink: 0;
}

.sidebar.collapsed {
  width: 64px;
}

.sidebar-header {
  padding: 20px 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

.sidebar-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.collapse-btn {
  border: 1px solid rgba(0, 0, 0, 0.06);
}

.sidebar-menu {
  border: none;
  padding: 8px;
}

.sidebar-menu :deep(.el-menu-item) {
  border-radius: 8px;
  margin-bottom: 4px;
  height: 44px;
  line-height: 44px;
  transition: all 0.3s ease;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 106, 0, 0.08);
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(255, 106, 0, 0.3);
}

.sidebar-menu :deep(.el-menu-item.is-active .el-icon) {
  color: white;
}

.sidebar-menu :deep(.el-icon) {
  font-size: 18px;
  color: #666;
  transition: color 0.3s ease;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow-x: hidden;
}

.content-wrapper {
  width: 100%;
  margin: 0;
  padding: 24px;
  flex: 1;
}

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

.mobile-menu-btn {
  display: none;
  position: fixed;
  right: 20px;
  bottom: 80px;
  width: 56px;
  height: 56px;
  z-index: 999;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  border: none;
  box-shadow: 0 6px 20px rgba(255, 106, 0, 0.4);
}

.mobile-menu-btn:hover {
  box-shadow: 0 8px 24px rgba(255, 106, 0, 0.5);
  
}

.mobile-sidebar-overlay {
  display: none;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 1000;
  animation: fadeIn 0.3s ease;
}

.mobile-sidebar {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 280px;
  background: white;
  box-shadow: 4px 0 20px rgba(0, 0, 0, 0.15);
  animation: slideInLeft 0.3s ease;
  overflow-y: auto;
}

.mobile-sidebar-header {
  padding: 20px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.mobile-sidebar-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.close-icon {
  font-size: 24px;
  color: #999;
  cursor: pointer;
  transition: color 0.3s ease;
}

.close-icon:hover {
  color: var(--primary-color);
}

.mobile-menu {
  border: none;
  padding: 12px;
}

.mobile-menu :deep(.el-menu-item) {
  border-radius: 8px;
  margin-bottom: 4px;
  height: 48px;
  line-height: 48px;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideInLeft {
  from { transform: translateX(-100%); }
  to { transform: translateX(0); }
}

@media (max-width: 1200px) {
  .content-wrapper {
    width: 100%;
    padding: 20px;
  }
}

@media (max-width: 768px) {
  .sidebar {
    display: none;
  }
  
  .content-wrapper {
    width: 100%;
    padding: 16px;
    margin: 0;
  }
  
  .mobile-menu-btn {
    display: flex;
  }
  
  .mobile-sidebar-overlay {
    display: block;
  }
}
</style>

