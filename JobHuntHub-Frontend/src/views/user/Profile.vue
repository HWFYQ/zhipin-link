<template>
  <div class="user-profile">
    <!-- PageHeader -->
    <div class="page-header-section">
      <div class="header-main">
        <div class="header-icon">
          <el-icon size="32"><User /></el-icon>
        </div>
        <div class="header-info">
          <h1 class="header-title">个人资料</h1>
          <p class="header-subtitle">管理您的个人信息和账户设置</p>
        </div>
      </div>
    </div>

    <!-- 主要内容 - 上下布局嵌套 -->
    <el-row :gutter="20">
      <!-- 左侧 - 头像和基本信息 (1/3) -->
      <el-col :xs="24" :sm="24" :md="8" :lg="8">
        <!-- 头像卡片 -->
        <el-card class="avatar-card" shadow="hover">
          <div class="avatar-section">
            <div class="avatar-wrapper">
              <AvatarUpload 
                v-model="profileForm.avatar"
                :size="140"
                @success="handleAvatarSuccess"
                @error="handleAvatarError"
              />
            </div>
            <div class="user-basic-info">
              <h3 class="user-name">{{ profileForm.nickname || profileForm.username }}</h3>
              <p class="user-username">@{{ profileForm.username }}</p>
              <el-tag :type="getRoleType(profileForm.role)" class="user-role-tag">
                {{ getRoleText(profileForm.role) }}
              </el-tag>
            </div>
          </div>
        </el-card>

        <!-- 账户统计卡片 -->
        <el-card class="stats-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>账户统计</span>
              <el-icon><DataAnalysis /></el-icon>
            </div>
          </template>
          
          <div class="stats-list">
            <div class="stats-item">
              <div class="stats-icon">
                <el-icon color="#409eff"><Calendar /></el-icon>
              </div>
              <div class="stats-content">
                <div class="stats-label">注册时间</div>
                <div class="stats-value">{{ formatDate(profileForm.createTime) }}</div>
              </div>
            </div>
            
            <div class="stats-item">
              <div class="stats-icon">
                <el-icon color="#67c23a"><Clock /></el-icon>
              </div>
              <div class="stats-content">
                <div class="stats-label">上次登录</div>
                <div class="stats-value">{{ profileForm.lastLogin || '刚刚' }}</div>
              </div>
            </div>
            
            <div class="stats-item">
              <div class="stats-icon">
                <el-icon color="#e6a23c"><Position /></el-icon>
              </div>
              <div class="stats-content">
                <div class="stats-label">登录次数</div>
                <div class="stats-value">{{ profileForm.loginCount || 0 }}次</div>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 快捷操作 -->
        <el-card class="quick-actions-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>快捷操作</span>
              <el-icon><Operation /></el-icon>
            </div>
          </template>
          
          <div class="action-buttons">
            <el-button type="primary" plain @click="showPasswordDialog = true">
              <el-icon><Lock /></el-icon>
              修改密码
            </el-button>
            <el-button type="success" plain @click="$router.push('/user/console')">
              <el-icon><Setting /></el-icon>
              账户设置
            </el-button>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧 - 详细信息表单 (2/3) -->
      <el-col :xs="24" :sm="24" :md="16" :lg="16">
        <el-card class="form-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>基本信息</span>
              <el-button type="primary" @click="handleUpdateProfile" :loading="loading">
                <el-icon><Select /></el-icon>
                保存修改
              </el-button>
            </div>
          </template>

          <el-form
            ref="profileFormRef"
            :model="profileForm"
            :rules="profileRules"
            label-width="90px"
            label-position="left"
            size="large"
          >
            <!-- 第一行：用户名 + 昵称 -->
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="用户名" prop="username">
                  <el-input 
                    v-model="profileForm.username" 
                    disabled 
                    placeholder="用户名不可修改"
                  >
                    <template #prefix>
                      <el-icon><User /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
              </el-col>
              
              <el-col :span="12">
                <el-form-item label="昵称" prop="nickname">
                  <el-input 
                    v-model="profileForm.nickname" 
                    placeholder="请输入昵称"
                    clearable
                  >
                    <template #prefix>
                      <el-icon><User /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
              </el-col>
            </el-row>

            <!-- 第二行：邮箱 + 手机号 -->
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="邮箱" prop="email">
                  <el-input 
                    v-model="profileForm.email" 
                    placeholder="请输入邮箱地址"
                    clearable
                  >
                    <template #prefix>
                      <el-icon><Message /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
              </el-col>
              
              <el-col :span="12">
                <el-form-item label="手机号" prop="phone">
                  <el-input 
                    v-model="profileForm.phone" 
                    placeholder="请输入手机号码"
                    clearable
                  >
                    <template #prefix>
                      <el-icon><Phone /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
              </el-col>
            </el-row>

            <!-- 第三行：性别 + 年龄 -->
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="性别" prop="gender">
                  <el-select 
                    v-model="profileForm.gender" 
                    placeholder="请选择性别"
                    style="width: 100%"
                  >
                    <el-option label="男" value="M" />
                    <el-option label="女" value="F" />
                    <el-option label="保密" value="U" />
                  </el-select>
                </el-form-item>
              </el-col>
              
              <el-col :span="12">
                <el-form-item label="年龄" prop="age">
                  <el-input-number 
                    v-model="profileForm.age" 
                    :min="1" 
                    :max="150"
                    style="width: 100%"
                    placeholder="请输入年龄"
                  />
                </el-form-item>
              </el-col>
            </el-row>

            <!-- 个人简介 -->
            <el-form-item label="个人简介">
              <el-input
                v-model="profileForm.bio"
                type="textarea"
                :rows="4"
                placeholder="介绍一下自己吧..."
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 安全设置卡片 -->
        <el-card class="security-card" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>安全设置</span>
              <el-icon><Lock /></el-icon>
            </div>
          </template>

          <div class="security-items">
            <div class="security-item">
              <div class="security-left">
                <div class="security-icon">
                  <el-icon color="#409eff" size="24"><Lock /></el-icon>
                </div>
                <div class="security-info">
                  <div class="security-title">登录密码</div>
                  <div class="security-desc">定期更换密码可以保护账户安全</div>
                </div>
              </div>
              <el-button type="primary" text @click="showPasswordDialog = true">
                修改密码
              </el-button>
            </div>

            <div class="security-item">
              <div class="security-left">
                <div class="security-icon">
                  <el-icon color="#67c23a" size="24"><Message /></el-icon>
                </div>
                <div class="security-info">
                  <div class="security-title">邮箱绑定</div>
                  <div class="security-desc">{{ profileForm.email || '未绑定邮箱' }}</div>
                </div>
              </div>
              <el-button type="success" text>
                {{ profileForm.email ? '已绑定' : '去绑定' }}
              </el-button>
            </div>

            <div class="security-item">
              <div class="security-left">
                <div class="security-icon">
                  <el-icon color="#e6a23c" size="24"><Phone /></el-icon>
                </div>
                <div class="security-info">
                  <div class="security-title">手机号绑定</div>
                  <div class="security-desc">{{ profileForm.phone || '未绑定手机号' }}</div>
                </div>
              </div>
              <el-button type="warning" text>
                {{ profileForm.phone ? '已绑定' : '去绑定' }}
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 修改密码对话框 -->
    <el-dialog
      v-model="showPasswordDialog"
      title="修改密码"
      width="500px"
    >
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="100px"
      >
        <el-form-item label="当前密码" prop="oldPassword">
          <el-input
            v-model="passwordForm.oldPassword"
            type="password"
            show-password
            placeholder="请输入当前密码"
          />
        </el-form-item>
        
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            show-password
            placeholder="请输入新密码"
          />
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            show-password
            placeholder="请再次输入新密码"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="handleUpdatePassword" :loading="passwordLoading">
          确认修改
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { updateUserInfoApi, changePasswordApi } from '@/api/user'
import AvatarUpload from '@/components/AvatarUpload.vue'
import {
  User,
  Message,
  Phone,
  Lock,
  Setting,
  DataAnalysis,
  Calendar,
  Clock,
  Position,
  Operation,
  Select
} from '@element-plus/icons-vue'

const userStore = useUserStore()
const profileFormRef = ref(null)
const passwordFormRef = ref(null)

const loading = ref(false)
const passwordLoading = ref(false)
const showPasswordDialog = ref(false)

const profileForm = reactive({
  id: null,
  username: '',
  nickname: '',
  email: '',
  phone: '',
  gender: 'U',
  age: null,
  avatar: '',
  role: 'user',
  bio: '',
  createTime: '',
  lastLogin: '',
  loginCount: 0
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const profileRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 2, max: 20, message: '昵称长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

onMounted(() => {
  loadUserProfile()
})

const loadUserProfile = () => {
  const user = userStore.user
  if (user) {
    Object.assign(profileForm, {
      id: user.id,
      username: user.username,
      nickname: user.nickname || user.username,
      email: user.email || '',
      phone: user.phone || '',
      gender: user.gender || 'U',
      age: user.age || null,
      bio: user.bio || '',
      avatar: user.avatar || '',
      role: user.role || 'user',
      createTime: user.createTime || new Date().toISOString(),
      lastLogin: formatRelativeTime(new Date()),
      loginCount: Math.floor(Math.random() * 100) + 10
    })
  }
}

const handleUpdateProfile = async () => {
  if (!profileFormRef.value) return
  
  await profileFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const response = await updateUserInfoApi({
          nickname: profileForm.nickname,
          email: profileForm.email,
          phone: profileForm.phone,
          gender: profileForm.gender,
          age: profileForm.age,
          bio: profileForm.bio
        })
        
        if (response.success) {
          ElMessage.success('个人信息更新成功')
          await userStore.getUserInfo()
        } else {
          ElMessage.error(response.message || '更新失败')
        }
      } catch (error) {
        console.error('更新个人信息失败:', error)
        ElMessage.error('更新失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }
  })
}

const handleUpdatePassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      passwordLoading.value = true
      try {
        const response = await changePasswordApi(
          passwordForm.oldPassword,
          passwordForm.newPassword
        )
        
        if (response.success) {
          ElMessage.success('密码修改成功，请重新登录')
          showPasswordDialog.value = false
          setTimeout(() => {
            userStore.logout()
          }, 1500)
        } else {
          ElMessage.error(response.message || '密码修改失败')
        }
      } catch (error) {
        console.error('密码修改失败:', error)
        ElMessage.error('密码修改失败，请稍后重试')
      } finally {
        passwordLoading.value = false
      }
    }
  })
}

const handleAvatarSuccess = async (data) => {
  if (data && data.fileUrl) {
    profileForm.avatar = data.fileUrl
    
    try {
      const response = await updateUserInfoApi({
        avatar: data.fileUrl
      })
      
      if (response.success || response.code === 200 || response.code === '200') {
        ElMessage.success('头像更新成功')
        await userStore.getUserInfo()
      } else {
        ElMessage.error(response.message || '头像保存失败')
      }
    } catch (error) {
      console.error('保存头像失败:', error)
      ElMessage.error('头像保存失败')
    }
  }
}

const handleAvatarError = (error) => {
  console.error('头像上传失败:', error)
  ElMessage.error('头像上传失败')
}

const getRoleType = (role) => {
  const typeMap = {
    admin: 'danger',
    user: 'success',
    vip: 'warning'
  }
  return typeMap[role] || 'info'
}

const getRoleText = (role) => {
  const textMap = {
    admin: '管理员',
    user: '普通用户',
    vip: 'VIP用户'
  }
  return textMap[role] || '用户'
}

const formatDate = (dateStr) => {
  if (!dateStr) return '未知'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  })
}

const formatRelativeTime = (date) => {
  const now = new Date()
  const diff = Math.floor((now - date) / 1000)
  
  if (diff < 60) return '刚刚'
  if (diff < 3600) return `${Math.floor(diff / 60)}分钟前`
  if (diff < 86400) return `${Math.floor(diff / 3600)}小时前`
  if (diff < 2592000) return `${Math.floor(diff / 86400)}天前`
  return formatDate(date)
}
</script>

<style scoped>
.user-profile {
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
  align-items: center;
  gap: 16px;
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

/* 通用卡片样式 */
.avatar-card,
.stats-card,
.quick-actions-card,
.form-card,
.security-card {
  border-radius: 16px;
  border: none;
  margin-bottom: 20px;
  transition: all 0.3s ease;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.card-header .el-icon {
  color: #909399;
}

/* 头像卡片 */
.avatar-section {
  text-align: center;
  padding: 20px 0;
}

.avatar-wrapper {
  margin-bottom: 20px;
}

.user-basic-info {
  margin-top: 20px;
}

.user-name {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.user-username {
  font-size: 14px;
  color: #909399;
  margin: 0 0 12px 0;
}

.user-role-tag {
  font-size: 12px;
}

/* 统计列表 */
.stats-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.stats-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.stats-item:hover {
  background: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transform: translateX(5px);
}

.stats-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stats-content {
  flex: 1;
}

.stats-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 4px;
}

.stats-value {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

/* 快捷操作 */
.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.action-buttons .el-button {
  width: 100%;
  justify-content: flex-start;
}

/* 表单卡片 */
.form-card :deep(.el-form-item) {
  margin-bottom: 24px;
}

/* 安全设置 */
.security-items {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.security-item:hover {
  background: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.security-left {
  display: flex;
  align-items: center;
  gap: 16px;
  flex: 1;
}

.security-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.security-info {
  flex: 1;
}

.security-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.security-desc {
  font-size: 13px;
  color: #909399;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-title {
    font-size: 22px;
  }
  
  .avatar-card {
    margin-bottom: 16px;
  }
  
  .security-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .security-item .el-button {
    width: 100%;
  }
}
</style>
