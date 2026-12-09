<template>
  <div class="admin-profile">
    <el-row :gutter="16">
      <el-col :xs="24" :sm="24" :md="8" :lg="7">
        <el-card class="avatar-card">
          <div class="avatar-section">
            <el-avatar :src="formatAvatarUrl(userInfo.avatar)" :size="140" />
            <el-upload
              class="avatar-uploader"
              :show-file-list="false"
              :http-request="handleAvatarUpload"
              accept="image/*"
            >
              <el-button type="primary" :icon="Upload" class="upload-btn">
                更换头像
              </el-button>
            </el-upload>
            <div class="user-role">
              <el-tag type="danger" size="large">系统管理员</el-tag>
            </div>
          </div>
        </el-card>

        <el-card class="stats-card">
          <template #header>
            <h3 class="card-title">管理统计</h3>
          </template>
          <div class="mini-stats-grid">
            <el-popover placement="top" :width="160" trigger="hover" content="系统用户总数">
              <template #reference>
                <div class="mini-stat users-bg" @click="$router.push('/admin/users')">
                  <el-icon><User /></el-icon>
                  <span class="mini-val">{{ statistics.users }}</span>
                  <span class="mini-lbl">用户</span>
                </div>
              </template>
            </el-popover>
            <el-popover placement="top" :width="160" trigger="hover" content="系统职位总数">
              <template #reference>
                <div class="mini-stat jobs-bg" @click="$router.push('/admin/jobs')">
                  <el-icon><Briefcase /></el-icon>
                  <span class="mini-val">{{ statistics.jobs }}</span>
                  <span class="mini-lbl">职位</span>
                </div>
              </template>
            </el-popover>
            <el-popover placement="top" :width="160" trigger="hover" content="入驻企业总数">
              <template #reference>
                <div class="mini-stat companies-bg" @click="$router.push('/admin/companies')">
                  <el-icon><OfficeBuilding /></el-icon>
                  <span class="mini-val">{{ statistics.companies }}</span>
                  <span class="mini-lbl">企业</span>
                </div>
              </template>
            </el-popover>
            <el-popover placement="top" :width="160" trigger="hover" content="累计登录次数">
              <template #reference>
                <div class="mini-stat logins-bg">
                  <el-icon><Clock /></el-icon>
                  <span class="mini-val">{{ statistics.logins }}</span>
                  <span class="mini-lbl">登录</span>
                </div>
              </template>
            </el-popover>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="24" :md="16" :lg="17">
        <el-card class="info-card">
          <template #header>
            <h3 class="card-title">账户信息</h3>
          </template>
          <div class="account-info">
            <div class="info-row">
              <div class="info-item">
                <span class="info-label">用户名</span>
                <span class="info-value">{{ userInfo.username }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">角色</span>
                <span class="info-value">{{ getRoleText(userInfo.role) }}</span>
              </div>
            </div>
            <div class="info-row">
              <div class="info-item">
                <span class="info-label">注册时间</span>
                <span class="info-value">{{ formatDate(userInfo.createTime) }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">上次登录</span>
                <span class="info-value">{{ formatDate(userInfo.lastLoginTime) }}</span>
              </div>
            </div>
          </div>
        </el-card>

        <el-card class="form-card">
          <template #header>
            <h3 class="card-title">基本信息</h3>
          </template>
          <el-form
            ref="formRef"
            :model="userInfo"
            :rules="formRules"
            label-width="100px"
          >
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="用户名" prop="username">
                  <el-input v-model="userInfo.username" disabled />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="userInfo.email" placeholder="请输入邮箱" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="userInfo.phone" placeholder="请输入手机号" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="性别">
                  <el-radio-group v-model="userInfo.gender">
                    <el-radio value="M">男</el-radio>
                    <el-radio value="F">女</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="个人简介">
              <el-input
                v-model="userInfo.bio"
                type="textarea"
                :rows="4"
                placeholder="介绍一下自己..."
              />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="handleSaveInfo" :loading="saving">
                保存信息
              </el-button>
              <el-button @click="handleReset">取消</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card class="password-card">
          <template #header>
            <h3 class="card-title">修改密码</h3>
          </template>
          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-width="100px"
          >
            <el-form-item label="原密码" prop="oldPassword">
              <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                placeholder="请输入原密码"
                show-password
              />
            </el-form-item>

            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                placeholder="请输入新密码（6-20位）"
                show-password
              />
            </el-form-item>

            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                show-password
              />
            </el-form-item>

            <el-form-item>
              <el-button type="primary" @click="handleChangePassword" :loading="changingPassword">
                修改密码
              </el-button>
              <el-button @click="handleResetPassword">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload, User, Briefcase, OfficeBuilding, Clock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getUserInfoApi, updateUserInfoApi, updateAvatarApi, changePasswordApi } from '@/api/user'
import { uploadAvatarApi } from '@/api/file'
import { formatAvatarUrl } from '@/utils/image'

const userStore = useUserStore()

const saving = ref(false)
const changingPassword = ref(false)
const formRef = ref(null)
const passwordFormRef = ref(null)

const userInfo = reactive({
  username: '',
  email: '',
  phone: '',
  gender: '',
  bio: '',
  avatar: '',
  role: '',
  createTime: '',
  lastLoginTime: ''
})

const statistics = reactive({
  users: 156,
  jobs: 328,
  companies: 45,
  logins: 89
})

const originalUserInfo = reactive({})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const formRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20位', trigger: 'blur' }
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

const fetchUserInfo = async () => {
  try {
    const res = await getUserInfoApi()
    if (res.code === '200' || res.code === 200 || res.success === true) {
      Object.assign(userInfo, res.data)
      Object.assign(originalUserInfo, res.data)
    } else {
      ElMessage.error(res.message || '获取用户信息失败')
    }
  } catch (error) {
    console.error('获取用户信息异常:', error)
    ElMessage.error('获取用户信息失败')
  }
}

const handleAvatarUpload = async ({ file }) => {
  try {
    const uploadRes = await uploadAvatarApi(file)
    if (uploadRes.code === '200' || uploadRes.code === 200 || uploadRes.success === true) {
      const avatarUrl = uploadRes.data.fileUrl
      const updateRes = await updateAvatarApi(avatarUrl)
      if (updateRes.code === '200' || updateRes.code === 200 || updateRes.success === true) {
        userInfo.avatar = avatarUrl
        userStore.updateAvatar(avatarUrl)
        await userStore.fetchUserInfo()
        ElMessage.success('头像更新成功')
      } else {
        ElMessage.error(updateRes.message || '头像更新失败')
      }
    } else {
      ElMessage.error(uploadRes.message || '头像上传失败')
    }
  } catch (error) {
    console.error('头像上传失败:', error)
    ElMessage.error('头像上传失败，请稍后重试')
  }
}

const handleSaveInfo = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    saving.value = true
    try {
      const data = {
        email: userInfo.email,
        phone: userInfo.phone,
        gender: userInfo.gender,
        bio: userInfo.bio
      }
      const res = await updateUserInfoApi(data)
      if (res.code === '200' || res.code === 200 || res.success === true) {
        ElMessage.success('保存成功')
        Object.assign(originalUserInfo, userInfo)
        await userStore.fetchUserInfo()
      } else {
        ElMessage.error(res.message || '保存失败')
      }
    } catch (error) {
      console.error('保存用户信息异常:', error)
      ElMessage.error('保存失败，请稍后重试')
    } finally {
      saving.value = false
    }
  })
}

const handleReset = () => {
  Object.assign(userInfo, originalUserInfo)
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    changingPassword.value = true
    try {
      const res = await changePasswordApi(
        passwordForm.oldPassword,
        passwordForm.newPassword
      )
      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success('密码修改成功，请重新登录')
        setTimeout(() => {
          userStore.logout()
        }, 1500)
      } else {
        ElMessage.error(res.message || '密码修改失败')
      }
    } catch (error) {
      console.error('修改密码失败:', error)
      ElMessage.error('密码修改失败')
    } finally {
      changingPassword.value = false
    }
  })
}

const handleResetPassword = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  if (passwordFormRef.value) {
    passwordFormRef.value.clearValidate()
  }
}

const getRoleText = (role) => {
  const roleMap = {
    admin: '系统管理员',
    jobseeker: '求职者',
    recruiter: '招聘者'
  }
  return roleMap[role] || role
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.admin-profile {
  padding: 0;
}

.avatar-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  margin-bottom: 16px;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
}

.upload-btn {
  width: 100%;
}

.user-role {
  width: 100%;
  text-align: center;
}

.stats-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  margin-bottom: 16px;
}

.mini-stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.mini-stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 10px 8px;
  border-radius: 8px;
  color: #fff;
  cursor: pointer;
  transition: all 0.2s ease;
  font-size: 14px;
}

.mini-stat:hover {
  transform: translateY(-2px);
  filter: brightness(1.05);
}

.mini-stat.users-bg { background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%); }
.mini-stat.jobs-bg { background: linear-gradient(135deg, var(--primary-color) 0%, #ffb580 100%); }
.mini-stat.companies-bg { background: linear-gradient(135deg, #e6a23c 0%, #f5c563 100%); }
.mini-stat.logins-bg { background: linear-gradient(135deg, #f56c6c 0%, #f89898 100%); }

.mini-val {
  font-size: 18px;
  font-weight: 700;
  line-height: 1;
  margin: 4px 0 2px;
}

.mini-lbl {
  font-size: 10px;
  opacity: 0.9;
}

.stat-icon {
  width: 32px;
  height: 32px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: white;
  flex-shrink: 0;
}

.stat-icon.users { background: var(--primary-color); }
.stat-icon.jobs { background: var(--primary-color); }
.stat-icon.companies { background: #e6a23c; }
.stat-icon.logins { background: #f56c6c; }

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 18px;
  font-weight: 700;
  color: #333;
  line-height: 1.2;
}

.stat-label {
  font-size: 11px;
  color: #666;
  margin-top: 2px;
}

.info-card,
.form-card,
.password-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  margin-bottom: 16px;
}

.card-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.account-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-row {
  display: flex;
  gap: 24px;
}

.info-row .info-item {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: #f8f9fa;
  border-radius: 6px;
}

.info-label {
  color: #909399;
  font-size: 13px;
}

.info-value {
  color: #303133;
  font-size: 13px;
  font-weight: 500;
}

@media (max-width: 768px) {
  .avatar-card {
    margin-bottom: 20px;
  }
  
  .info-row {
    flex-direction: column;
    gap: 12px;
  }
}
</style>
