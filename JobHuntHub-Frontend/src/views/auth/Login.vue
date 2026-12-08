<template>
  <div class="login-page">
    <div class="login-container">
      <!-- 左侧品牌展示区 -->
      <div class="intro-section">
        <div class="intro-bg"></div>
        <div class="intro-overlay"></div>
        <div class="intro-content">
          <!-- 品牌头部 -->
          <div class="brand-header">
            <div class="logo-wrapper">
              <el-icon class="logo-icon" size="56"><Briefcase /></el-icon>
            </div>
            <h1 class="brand-name">智聘Link</h1>
            <p class="brand-tagline">连接人才·成就未来</p>
          </div>

          <!-- 主要介绍 -->
          <div class="intro-main">
            <h2 class="intro-headline">智能招聘管理平台</h2>
            <p class="intro-text">
              为企业和求职者搭建高效沟通桥梁，提供智能职位匹配、在线简历管理、AI简历优化等功能。
              让招聘更简单，让求职更高效。
            </p>

            <!-- 特性卡片 -->
            <div class="features-grid">
              <div class="feature-card">
                <div class="feature-icon">
                  <el-icon><TrendCharts /></el-icon>
                </div>
                <div class="feature-content">
                  <h4>智能匹配</h4>
                  <p>职位精准推荐</p>
                </div>
              </div>
              <div class="feature-card">
                <div class="feature-icon">
                  <el-icon><ChatDotRound /></el-icon>
                </div>
                <div class="feature-content">
                  <h4>高效沟通</h4>
                  <p>在线面试安排</p>
                </div>
              </div>
              <div class="feature-card">
                <div class="feature-icon">
                  <el-icon><DataAnalysis /></el-icon>
                </div>
                <div class="feature-content">
                  <h4>数据分析</h4>
                  <p>招聘进度追踪</p>
                </div>
              </div>
              <div class="feature-card">
                <div class="feature-icon">
                  <el-icon><MagicStick /></el-icon>
                </div>
                <div class="feature-content">
                  <h4>AI辅助</h4>
                  <p>简历智能优化</p>
                </div>
              </div>
            </div>

            <!-- 展示图片 -->
            <div class="showcase-images">
              <div class="showcase-image">
                <img src="https://images.unsplash.com/photo-1521737711867-e3b97375f902?w=800&q=80" alt="职位搜索" />
                <div class="image-label">海量职位</div>
              </div>
              <div class="showcase-image">
                <img src="https://images.unsplash.com/photo-1600880292203-757bb62b4baf?w=800&q=80" alt="在线面试" />
                <div class="image-label">在线面试</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧登录表单 -->
      <div class="login-form-container">
        <div class="form-decoration"></div>

        <div class="login-header">
          <h1 class="login-title">欢迎回来</h1>
          <p class="login-subtitle">登录您的智聘Link账户</p>
        </div>

        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
          label-position="top"
          size="large"
        >
          <el-form-item label="用户名" prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
              clearable
              @keyup.enter="handleLogin"
            />
          </el-form-item>

          <el-form-item>
            <div class="form-options">
              <el-checkbox v-model="rememberMe">记住我</el-checkbox>
              <el-link type="primary" :underline="false">忘记密码？</el-link>
            </div>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              class="login-btn"
              :loading="loading"
              @click="handleLogin"
            >
              {{ loading ? '登录中...' : '登录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="divider">
          <span>或</span>
        </div>

        <div class="login-footer">
          <span>还没有账号？</span>
          <el-link type="primary" :underline="false" @click="$router.push('/register')">
            立即注册
          </el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import { User, Lock, Briefcase, TrendCharts, DataAnalysis, ChatDotRound, MagicStick } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref()
const loading = ref(false)
const rememberMe = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3到20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6到20个字符', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  try {
    await loginFormRef.value.validate()

    loading.value = true

    const result = await userStore.login(loginForm)

    if (result.success) {
      await userStore.getUserInfo()

      const role = userStore.userRole
      if (role === 'admin') {
        router.push('/admin/dashboard')
      } else if (role === 'recruiter') {
        router.push('/recruiter/dashboard')
      } else if (role === 'jobseeker') {
        router.push('/jobseeker/dashboard')
      } else {
        router.push('/login')
      }
    }
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error('登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
  position: relative;
  overflow: hidden;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.login-container {
  display: flex;
  width: 100%;
  min-height: 100vh;
  position: relative;
  z-index: 1;
  animation: fadeIn 0.5s ease;
}

.intro-section {
  flex: 1;
  position: relative;
  color: #333333;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: linear-gradient(135deg, #e6f7ff 0%, #f0f9ff 100%);
}

.intro-bg {
  position: absolute;
  inset: 0;
  background-image: url('https://images.unsplash.com/photo-1497366216548-37526070297c?w=1400&q=80');
  background-size: cover;
  background-position: center;
  opacity: 0.06;
  z-index: 0;
}

.intro-overlay {
  display: none;
}

.intro-content {
  padding: 60px 50px;
  max-width: 90%;
  z-index: 2;
}

.brand-header {
  text-align: center;
  margin-bottom: 48px;
}

.logo-wrapper {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  border-radius: 16px;
  margin-bottom: 20px;
  box-shadow: 0 10px 30px rgba(24, 144, 255, 0.25);
  transition: all 0.3s ease;
}

.logo-wrapper:hover {
  transform: translateY(-4px);
  box-shadow: 0 14px 40px rgba(24, 144, 255, 0.35);
}

.logo-icon {
  color: #ffffff;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.1));
}

.brand-name {
  font-size: 42px;
  font-weight: 900;
  margin: 0 0 8px 0;
  letter-spacing: -0.5px;
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.brand-tagline {
  font-size: 15px;
  color: #666;
  margin: 0;
}

.intro-main {
  margin-top: 24px;
}

.intro-headline {
  font-size: 26px;
  font-weight: 800;
  margin-bottom: 16px;
  color: #1a1a1a;
  line-height: 1.3;
}

.intro-text {
  font-size: 15px;
  line-height: 1.8;
  margin-bottom: 32px;
  color: #666;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
  margin-bottom: 32px;
}

.feature-card {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 18px;
  background: white;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.feature-card:hover {
  border-color: #1890ff;
  box-shadow: 0 4px 12px rgba(24, 144, 255, 0.15);
  transform: translateY(-2px);
}

.feature-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  border-radius: 8px;
  flex-shrink: 0;
}

.feature-icon .el-icon {
  font-size: 20px;
  color: white;
}

.feature-content h4 {
  font-size: 15px;
  font-weight: 700;
  margin: 0 0 4px 0;
  color: #1a1a1a;
}

.feature-content p {
  font-size: 13px;
  margin: 0;
  color: #666;
}

.showcase-images {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
  margin-top: 24px;
}

.showcase-image {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 1px solid #e5e7eb;
}

.showcase-image:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
}

.showcase-image img {
  width: 100%;
  height: 160px;
  object-fit: cover;
  display: block;
}

.image-label {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 10px 12px;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.65), transparent);
  color: white;
  font-size: 13px;
  font-weight: 600;
}

.login-form-container {
  width: 500px;
  background: white;
  padding: 60px 50px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  position: relative;
  overflow-y: auto;
}

.login-form-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, #1890ff 0%, #096dd9 100%);
}

.form-decoration {
  position: absolute;
  top: -100px;
  right: -100px;
  width: 300px;
  height: 300px;
  background: linear-gradient(135deg, rgba(24, 144, 255, 0.1) 0%, rgba(9, 109, 217, 0.05) 100%);
  border-radius: 50%;
  z-index: 0;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
  position: relative;
  z-index: 1;
}

.login-title {
  font-size: 32px;
  font-weight: 800;
  color: #1a1a1a;
  margin-bottom: 10px;
  background: linear-gradient(135deg, #1890ff, #096dd9);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.login-subtitle {
  color: #666;
  font-size: 16px;
  margin: 0;
  font-weight: 300;
  letter-spacing: 0.3px;
}

.login-form {
  margin-bottom: 20px;
  position: relative;
  z-index: 1;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.login-btn {
  width: 100%;
  height: 52px;
  font-size: 17px;
  font-weight: 600;
  border-radius: 26px;
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  border: none;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: 0 8px 20px rgba(24, 144, 255, 0.35);
  letter-spacing: 0.5px;
  margin-top: 8px;
}

.login-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 30px rgba(24, 144, 255, 0.45);
}

.login-btn:active {
  transform: translateY(0);
  box-shadow: 0 6px 18px rgba(24, 144, 255, 0.35);
}

.login-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg,
    transparent,
    rgba(255, 255, 255, 0.25),
    transparent);
  transition: left 0.6s ease;
}

.login-btn:hover::before {
  left: 100%;
}

.divider {
  text-align: center;
  position: relative;
  margin: 20px 0;
  color: #999;
  font-size: 14px;
}

.divider::before,
.divider::after {
  content: '';
  position: absolute;
  top: 50%;
  width: 40%;
  height: 1px;
  background: #e5e7eb;
}

.divider::before {
  left: 0;
}

.divider::after {
  right: 0;
}

.login-footer {
  text-align: center;
  color: #909399;
  font-size: 14px;
  margin-bottom: 20px;
  position: relative;
  z-index: 1;
}

.login-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 10px;
  font-size: 15px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  border: 1px solid rgba(0, 0, 0, 0.06);
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border-color: rgba(24, 144, 255, 0.3);
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 3px rgba(24, 144, 255, 0.15), 0 4px 12px rgba(0, 0, 0, 0.08);
  border-color: #1890ff;
}

@media (max-width: 1024px) {
  .login-container {
    flex-direction: column;
  }

  .intro-section {
    min-height: 400px;
  }

  .login-form-container {
    width: 100%;
  }

  .features-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .brand-name {
    font-size: 32px;
  }

  .intro-headline {
    font-size: 22px;
  }

  .login-title {
    font-size: 28px;
  }

  .login-form-container {
    padding: 40px 30px;
  }

  .showcase-images {
    grid-template-columns: 1fr;
  }
}
</style>
