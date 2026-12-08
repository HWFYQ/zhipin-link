<template>
  <div class="register-page">
    <div class="register-container">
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
            <h2 class="intro-headline">开启您的职业旅程</h2>
            <p class="intro-text">
              加入智聘Link招聘平台，无论您是寻找理想工作的求职者，
              还是寻找优秀人才的招聘者，我们都为您提供专业的服务。
            </p>

            <!-- 特性卡片 -->
            <div class="features-grid">
              <div class="feature-card">
                <div class="feature-icon">
                  <el-icon><UserFilled /></el-icon>
                </div>
                <div class="feature-content">
                  <h4>快速注册</h4>
                  <p>简单几步即可开始</p>
                </div>
              </div>
              <div class="feature-card">
                <div class="feature-icon">
                  <el-icon><Lock /></el-icon>
                </div>
                <div class="feature-content">
                  <h4>安全保障</h4>
                  <p>多重加密保护隐私</p>
                </div>
              </div>
              <div class="feature-card">
                <div class="feature-icon">
                  <el-icon><Star /></el-icon>
                </div>
                <div class="feature-content">
                  <h4>海量职位</h4>
                  <p>精选优质企业</p>
                </div>
              </div>
              <div class="feature-card">
                <div class="feature-icon">
                  <el-icon><Trophy /></el-icon>
                </div>
                <div class="feature-content">
                  <h4>智能推荐</h4>
                  <p>精准职位匹配</p>
                </div>
              </div>
            </div>

            <!-- 展示图片 -->
            <div class="showcase-images">
              <div class="showcase-image">
                <img src="https://images.unsplash.com/photo-1552664730-d307ca884978?w=800&q=80" alt="团队协作" />
                <div class="image-label">团队协作</div>
              </div>
              <div class="showcase-image">
                <img src="https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=800&q=80" alt="职业发展" />
                <div class="image-label">职业发展</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧注册表单 -->
      <div class="register-form-container">
        <div class="form-decoration"></div>

        <div class="register-header">
          <h1 class="register-title">创建账户</h1>
          <p class="register-subtitle">注册智聘Link，开启职业新征程</p>
        </div>

        <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="registerRules"
          class="register-form"
          label-position="top"
          size="large"
        >
          <el-form-item label="账户类型" prop="role">
            <el-radio-group v-model="registerForm.role" class="role-group">
              <el-radio label="jobseeker" border>
                <el-icon><User /></el-icon>
                <span>求职者</span>
              </el-radio>
              <el-radio label="recruiter" border>
                <el-icon><Briefcase /></el-icon>
                <span>招聘者</span>
              </el-radio>
            </el-radio-group>
          </el-form-item>

          <div class="form-row">
            <el-form-item label="用户名" prop="username" class="form-col">
              <el-input
                v-model="registerForm.username"
                placeholder="请输入用户名"
                :prefix-icon="User"
                clearable
              />
            </el-form-item>

            <el-form-item label="昵称" prop="nickname" class="form-col">
              <el-input
                v-model="registerForm.nickname"
                placeholder="请输入昵称"
                :prefix-icon="UserFilled"
                clearable
              />
            </el-form-item>
          </div>

          <el-form-item label="邮箱" prop="email">
            <el-input
              v-model="registerForm.email"
              placeholder="请输入邮箱地址"
              :prefix-icon="Message"
              clearable
            />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="请输入密码（至少6位）"
              :prefix-icon="Lock"
              show-password
              clearable
            />
          </el-form-item>

          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="请再次输入密码"
              :prefix-icon="Lock"
              show-password
              clearable
              @keyup.enter="handleRegister"
            />
          </el-form-item>

          <el-form-item>
            <el-checkbox v-model="agreeTerms">
              我已阅读并同意
              <el-link type="primary" :underline="false">《用户协议》</el-link>
              和
              <el-link type="primary" :underline="false">《隐私政策》</el-link>
            </el-checkbox>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              class="register-btn"
              :loading="loading"
              @click="handleRegister"
              :disabled="!agreeTerms"
            >
              {{ loading ? '注册中...' : '立即注册' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="register-footer">
          <span>已有账号？</span>
          <el-link type="primary" :underline="false" @click="$router.push('/login')">
            立即登录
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
import { User, UserFilled, Lock, Message, Briefcase, Reading, Star, Trophy } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const registerFormRef = ref()
const loading = ref(false)
const agreeTerms = ref(false)

const registerForm = reactive({
  username: '',
  nickname: '',
  email: '',
  password: '',
  confirmPassword: '',
  role: 'jobseeker'
})

const validatePassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const registerRules = {
  role: [
    { required: true, message: '请选择账户类型', trigger: 'change' }
  ],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3到20个字符', trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '昵称长度在2到20个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: ['blur', 'change'] }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在6到20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validatePassword, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!agreeTerms.value) {
    ElMessage.warning('请先阅读并同意用户协议和隐私政策')
    return
  }

  try {
    await registerFormRef.value.validate()

    loading.value = true

    const result = await userStore.register({
      username: registerForm.username,
      nickname: registerForm.nickname,
      email: registerForm.email,
      password: registerForm.password,
      role: registerForm.role
    })

    if (result.success) {
      ElMessage.success('注册成功！正在跳转登录页...')
      setTimeout(() => {
        router.push('/login')
      }, 1500)
    }
  } catch (error) {
    console.error('注册失败:', error)
    ElMessage.error('注册失败，请检查输入信息')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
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

.register-container {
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

.register-form-container {
  width: 500px;
  background: white;
  padding: 60px 50px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  position: relative;
  overflow-y: auto;
  max-height: 100vh;
}

.register-form-container::before {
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

.register-header {
  text-align: center;
  margin-bottom: 30px;
  position: relative;
  z-index: 1;
}

.register-title {
  font-size: 32px;
  font-weight: 800;
  color: #1a1a1a;
  margin-bottom: 10px;
  background: linear-gradient(135deg, #1890ff, #096dd9);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.register-subtitle {
  color: #666;
  font-size: 16px;
  margin: 0;
  font-weight: 300;
  letter-spacing: 0.3px;
}

.register-form {
  margin-bottom: 20px;
  position: relative;
  z-index: 1;
}

.role-group {
  display: flex;
  gap: 12px;
  width: 100%;
}

.role-group :deep(.el-radio.is-bordered) {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 12px 20px;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.role-group :deep(.el-radio.is-bordered.is-checked) {
  border-color: #1890ff;
  background: rgba(24, 144, 255, 0.05);
}

.role-group :deep(.el-radio__label) {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 600;
}

.form-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.form-col {
  margin-bottom: 0;
}

.register-btn {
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

.register-btn:hover:not(:disabled) {
  transform: translateY(-3px);
  box-shadow: 0 12px 30px rgba(24, 144, 255, 0.45);
}

.register-btn:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 6px 18px rgba(24, 144, 255, 0.35);
}

.register-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.register-footer {
  text-align: center;
  color: #909399;
  font-size: 14px;
  margin-top: 20px;
  position: relative;
  z-index: 1;
}

.register-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #1a1a1a;
  margin-bottom: 10px;
  font-size: 15px;
}

.register-form :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  border: 1px solid rgba(0, 0, 0, 0.06);
}

.register-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border-color: rgba(24, 144, 255, 0.3);
}

.register-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 3px rgba(24, 144, 255, 0.15), 0 4px 12px rgba(0, 0, 0, 0.08);
  border-color: #1890ff;
}

@media (max-width: 1024px) {
  .register-container {
    flex-direction: column;
  }

  .intro-section {
    min-height: 400px;
  }

  .register-form-container {
    width: 100%;
  }

  .features-grid {
    grid-template-columns: 1fr;
  }

  .form-row {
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

  .register-title {
    font-size: 28px;
  }

  .register-form-container {
    padding: 40px 30px;
  }

  .showcase-images {
    grid-template-columns: 1fr;
  }
}
</style>
