<template>
  <el-header class="header">
    <div class="header-container">
      <div class="logo-section">
        <router-link to="/" class="logo-link">
          <div class="logo-icon-wrapper">
            <el-icon class="logo-icon" size="24">
              <Briefcase />
            </el-icon>
          </div>
          <div class="logo-text-wrapper">
            <span class="logo-text">智聘Link</span>
            <span class="logo-subtitle">Recruitment Platform</span>
          </div>
        </router-link>
      </div>

      <nav class="nav-section">
        <div class="nav-menu">
          <template v-if="!userStore.isLoggedIn">
            <router-link to="/login" :class="['nav-item']">
              <el-icon><Search /></el-icon>
              <span>职位搜索</span>
            </router-link>
          </template>

          <template v-if="userStore.isJobseeker">
            <router-link to="/jobseeker/dashboard" :class="['nav-item', { active: isActiveRoute('/jobseeker/dashboard') }]">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </router-link>
            <router-link to="/jobseeker/job-search" :class="['nav-item', { active: isActiveRoute('/jobseeker/job-search') }]">
              <el-icon><Search /></el-icon>
              <span>职位搜索</span>
            </router-link>
            <router-link to="/jobseeker/my-resumes" :class="['nav-item', { active: isActiveRoute('/jobseeker/my-resumes') }]">
              <el-icon><Document /></el-icon>
              <span>我的简历</span>
            </router-link>
          </template>

          <template v-if="userStore.isRecruiter">
            <router-link to="/recruiter/dashboard" :class="['nav-item', { active: isActiveRoute('/recruiter/dashboard') }]">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </router-link>
            <router-link to="/recruiter/my-company" :class="['nav-item', { active: isActiveRoute('/recruiter/my-company') }]">
              <el-icon><OfficeBuilding /></el-icon>
              <span>我的企业</span>
            </router-link>
            <router-link to="/recruiter/job-management" :class="['nav-item', { active: isActiveRoute('/recruiter/job-management') }]">
              <el-icon><Suitcase /></el-icon>
              <span>职位管理</span>
            </router-link>
          </template>

          <template v-if="userStore.isAdmin">
            <router-link to="/admin/dashboard" :class="['nav-item', { active: isActiveRoute('/admin/dashboard') }]">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </router-link>
            <router-link to="/admin/users" :class="['nav-item', { active: isActiveRoute('/admin/users') }]">
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </router-link>
            <router-link to="/admin/companies" :class="['nav-item', { active: isActiveRoute('/admin/companies') }]">
              <el-icon><OfficeBuilding /></el-icon>
              <span>企业管理</span>
            </router-link>
          </template>
        </div>
      </nav>

      <div class="user-section">
        <template v-if="!userStore.isLoggedIn">
          <el-button @click="$router.push('/login')" class="auth-btn login-btn">
            <el-icon><User /></el-icon>
            登录
          </el-button>
          <el-button @click="$router.push('/register')" type="primary" class="auth-btn register-btn">
            <el-icon><UserFilled /></el-icon>
            注册
          </el-button>
        </template>
        <template v-else>
          <el-dropdown @command="handleUserCommand" trigger="click" class="user-dropdown">
            <div class="user-info">
              <el-avatar :size="36" :src="userStore.userAvatar" class="user-avatar">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.user?.nickname || userStore.user?.username }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu class="user-dropdown-menu">
                <div class="dropdown-user-header">
                  <el-avatar :size="50" :src="userStore.userAvatar">
                    <el-icon><User /></el-icon>
                  </el-avatar>
                  <div class="dropdown-user-info">
                    <div class="dropdown-username">{{ userStore.user?.nickname || userStore.user?.username }}</div>
                    <div class="dropdown-role">{{ getRoleLabel() }}</div>
                  </div>
                </div>
                <el-divider style="margin: 8px 0" />
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人资料
                </el-dropdown-item>
                <el-divider style="margin: 8px 0" />
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </div>

      <div class="mobile-menu-btn" @click="toggleMobileMenu">
        <el-icon size="24"><Menu /></el-icon>
      </div>
    </div>

    <div v-if="showMobileMenu" class="mobile-menu-overlay" @click="toggleMobileMenu">
      <div class="mobile-menu" @click.stop>
        <div class="mobile-menu-header">
          <span>菜单</span>
          <el-icon @click="toggleMobileMenu"><Close /></el-icon>
        </div>
        <div class="mobile-menu-items">
          <template v-if="!userStore.isLoggedIn">
            <router-link to="/login" class="mobile-menu-item" @click="toggleMobileMenu">
              <el-icon><Search /></el-icon>
              <span>职位搜索</span>
            </router-link>
          </template>

          <template v-if="userStore.isJobseeker">
            <router-link to="/jobseeker/dashboard" class="mobile-menu-item" @click="toggleMobileMenu">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </router-link>
            <router-link to="/jobseeker/job-search" class="mobile-menu-item" @click="toggleMobileMenu">
              <el-icon><Search /></el-icon>
              <span>职位搜索</span>
            </router-link>
            <router-link to="/jobseeker/my-applications" class="mobile-menu-item" @click="toggleMobileMenu">
              <el-icon><Files /></el-icon>
              <span>我的投递</span>
            </router-link>
            <router-link to="/jobseeker/my-resumes" class="mobile-menu-item" @click="toggleMobileMenu">
              <el-icon><Document /></el-icon>
              <span>我的简历</span>
            </router-link>
          </template>

          <template v-if="userStore.isRecruiter">
            <router-link to="/recruiter/dashboard" class="mobile-menu-item" @click="toggleMobileMenu">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </router-link>
            <router-link to="/recruiter/my-company" class="mobile-menu-item" @click="toggleMobileMenu">
              <el-icon><OfficeBuilding /></el-icon>
              <span>我的企业</span>
            </router-link>
            <router-link to="/recruiter/job-management" class="mobile-menu-item" @click="toggleMobileMenu">
              <el-icon><Suitcase /></el-icon>
              <span>职位管理</span>
            </router-link>
          </template>

          <template v-if="userStore.isAdmin">
            <router-link to="/admin/dashboard" class="mobile-menu-item" @click="toggleMobileMenu">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </router-link>
            <router-link to="/admin/users" class="mobile-menu-item" @click="toggleMobileMenu">
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </router-link>
            <router-link to="/admin/companies" class="mobile-menu-item" @click="toggleMobileMenu">
              <el-icon><OfficeBuilding /></el-icon>
              <span>企业管理</span>
            </router-link>
          </template>
        </div>
      </div>
    </div>
  </el-header>
</template>

<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  Briefcase,
  User,
  UserFilled,
  ArrowDown,
  SwitchButton,
  HomeFilled,
  Menu,
  Close,
  Search,
  Document,
  OfficeBuilding,
  Suitcase,
  Files
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const showMobileMenu = ref(false)

const isActiveRoute = (path) => {
  return route.path === path || route.path.startsWith(path + '/')
}

const getRoleLabel = () => {
  if (userStore.isAdmin) return '管理员'
  if (userStore.isRecruiter) return '招聘者'
  if (userStore.isJobseeker) return '求职者'
  return '用户'
}

watch(
  () => route.path,
  () => {
    showMobileMenu.value = false
  }
)

const toggleMobileMenu = () => {
  showMobileMenu.value = !showMobileMenu.value
}

const handleUserCommand = async (command) => {
  switch (command) {
    case 'profile':
      const role = userStore.userRole
      if (role === 'admin') {
        router.push('/admin/profile')
      } else if (role === 'recruiter') {
        router.push('/recruiter/profile')
      } else if (role === 'jobseeker') {
        router.push('/jobseeker/profile')
      }
      break
    case 'logout':
      await userStore.logout()
      router.push('/login')
      break
  }
}
</script>

<style scoped>
.header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  padding: 0;
  height: 64px;
  position: sticky;
  top: 0;
  z-index: 1000;
  transition: all 0.3s ease;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

.header-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 4%;
  position: relative;
}

.logo-section {
  flex-shrink: 0;
  z-index: 2;
}

.logo-link {
  display: flex;
  align-items: center;
  gap: 12px;
  text-decoration: none;
  transition: all 0.3s ease;
}

.logo-link:hover {
  
}

.logo-icon-wrapper {
  width: 44px;
  height: 44px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(255, 106, 0, 0.3);
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
}

.logo-icon-wrapper::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, transparent 0%, rgba(255,255,255,0.3) 50%, transparent 100%);
  transform: translateX(-100%) rotate(45deg);
  transition: transform 0.6s ease;
}

.logo-link:hover .logo-icon-wrapper::before {
  transform: translateX(100%) rotate(45deg);
}

.logo-link:hover .logo-icon-wrapper {
  box-shadow: 0 6px 16px rgba(255, 106, 0, 0.4);
  
}

.logo-icon {
  color: white;
  position: relative;
  z-index: 1;
}

.logo-text-wrapper {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.logo-text {
  font-size: 20px;
  font-weight: 700;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -0.5px;
  line-height: 1.2;
}

.logo-subtitle {
  font-size: 10px;
  color: #999;
  font-weight: 500;
  letter-spacing: 0.5px;
  text-transform: uppercase;
  line-height: 1;
}

.nav-section {
  flex: 1;
  display: flex;
  justify-content: center;
  padding: 0 20px;
}

.nav-menu {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 18px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  color: #333;
  text-decoration: none;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.nav-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(255, 106, 0, 0.08);
  transform: scaleX(0);
  transform-origin: left;
  transition: transform 0.3s ease;
  z-index: -1;
}

.nav-item:hover {
  color: var(--primary-color);
  
}

.nav-item:hover::before {
  transform: scaleX(1);
}

.nav-item.active {
  color: white;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  box-shadow: 0 4px 12px rgba(255, 106, 0, 0.3);
  font-weight: 600;
}

.nav-item.active::before {
  display: none;
}

.nav-item .el-icon {
  font-size: 16px;
}

.user-section {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.auth-btn {
  padding: 10px 20px;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: none;
}

.login-btn {
  background: white;
  color: var(--primary-color);
  border: 1px solid rgba(255, 106, 0, 0.3);
}

.login-btn:hover {
  background: rgba(255, 106, 0, 0.1);
  border-color: var(--primary-color);
  
}

.register-btn {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(255, 106, 0, 0.3);
}

.register-btn:hover {
  box-shadow: 0 6px 16px rgba(255, 106, 0, 0.4);
  
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 6px 14px 6px 6px;
  height: 48px;
  border-radius: 24px;
  transition: all 0.3s ease;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  border: 1px solid rgba(0, 0, 0, 0.06);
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
  background: linear-gradient(120deg, transparent 0%, rgba(255, 106, 0, 0.1) 50%, transparent 100%);
  transform: translateX(-100%);
  transition: transform 0.6s ease;
}

.user-info:hover::before {
  transform: translateX(100%);
}

.user-info:hover {
  box-shadow: 0 4px 12px rgba(255, 106, 0, 0.2);
  
  border-color: rgba(255, 106, 0, 0.3);
}

.user-avatar {
  flex-shrink: 0;
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-icon {
  font-size: 12px;
  color: #999;
  transition: transform 0.3s ease;
}

.user-info:hover .dropdown-icon {
  transform: rotate(180deg);
  color: var(--primary-color);
}

.user-dropdown-menu {
  min-width: 220px;
  padding: 0;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.dropdown-user-header {
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  background: linear-gradient(135deg, rgba(255, 106, 0, 0.05), rgba(232, 95, 0, 0.05));
}

.dropdown-user-info {
  flex: 1;
  overflow: hidden;
}

.dropdown-username {
  font-weight: 600;
  color: #333;
  font-size: 15px;
  margin-bottom: 4px;
}

.dropdown-role {
  font-size: 12px;
  color: #999;
}

.mobile-menu-btn {
  display: none;
  cursor: pointer;
  padding: 8px;
  border-radius: 8px;
  transition: all 0.3s ease;
  color: #333;
}

.mobile-menu-btn:hover {
  background: rgba(255, 106, 0, 0.1);
  color: var(--primary-color);
}

.mobile-menu-overlay {
  position: fixed;
  top: 64px;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 999;
  animation: fadeIn 0.3s ease;
}

.mobile-menu {
  position: absolute;
  top: 0;
  right: 0;
  width: 280px;
  height: 100%;
  background: white;
  box-shadow: -4px 0 20px rgba(0, 0, 0, 0.15);
  animation: slideIn 0.3s ease;
}

.mobile-menu-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
  font-weight: 600;
  font-size: 16px;
}

.mobile-menu-header .el-icon {
  cursor: pointer;
  font-size: 20px;
  color: #999;
  transition: all 0.2s ease;
}

.mobile-menu-header .el-icon:hover {
  color: var(--primary-color);
}

.mobile-menu-items {
  padding: 12px;
}

.mobile-menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border-radius: 8px;
  color: #333;
  text-decoration: none;
  transition: all 0.2s ease;
  margin-bottom: 6px;
  font-weight: 500;
}

.mobile-menu-item:hover {
  background: rgba(255, 106, 0, 0.08);
  color: var(--primary-color);
}

.mobile-menu-item .el-icon {
  font-size: 18px;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideIn {
  from { transform: translateX(100%); }
  to { transform: translateX(0); }
}

@media (max-width: 1024px) {
  .header-container {
    padding: 0 3%;
  }

  .logo-text {
    font-size: 18px;
  }

  .nav-item {
    padding: 10px 14px;
    font-size: 13px;
  }
}

@media (max-width: 768px) {
  .header {
    height: 60px;
  }

  .header-container {
    padding: 0 4%;
  }

  .logo-icon-wrapper {
    width: 40px;
    height: 40px;
  }

  .logo-text-wrapper {
    display: none;
  }

  .nav-section {
    display: none;
  }

  .user-section .auth-btn {
    padding: 8px 16px;
    font-size: 14px;
  }

  .username {
    display: none;
  }

  .mobile-menu-btn {
    display: flex;
  }

  .mobile-menu-overlay {
    top: 60px;
  }
}

@media (max-width: 480px) {
  .user-section .auth-btn span {
    display: none;
  }

  .user-section .auth-btn {
    padding: 8px 12px;
  }

  .logo-icon-wrapper {
    width: 36px;
    height: 36px;
  }

  .logo-icon {
    font-size: 20px;
  }
}
</style>
