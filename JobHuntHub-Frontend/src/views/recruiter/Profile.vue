<template>
  <div class="recruiter-profile">
    <el-row :gutter="16">
      <el-col :xs="24" :sm="24" :md="8" :lg="7">
        <el-card class="avatar-card">
          <div class="avatar-section">
            <el-avatar :src="userInfo.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" :size="120" />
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
              <el-tag type="primary" size="large">招聘者</el-tag>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="24" :md="16" :lg="17">
        <el-card class="info-card">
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
                    <el-radio value="男">男</el-radio>
                    <el-radio value="女">女</el-radio>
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
import { Upload } from '@element-plus/icons-vue'
import { 
  getUserInfoApi, 
  updateUserInfoApi,
  updateAvatarApi,
  changePasswordApi
} from '@/api/user'
import { useUserStore } from '@/stores/user'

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
  avatar: ''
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
    if (res.code === '200' || res.code === 200 || res.success) {
      Object.assign(userInfo, res.data)
      Object.assign(originalUserInfo, res.data)
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    ElMessage.error('获取用户信息失败')
  }
}

const handleAvatarUpload = async ({ file }) => {
  const reader = new FileReader()
  reader.onload = async (e) => {
    try {
      const res = await updateAvatarApi(e.target.result)
      if (res.code === '200' || res.code === 200 || res.success) {
        userInfo.avatar = e.target.result
        userStore.updateAvatar(e.target.result)
        ElMessage.success('头像更新成功')
      } else {
        ElMessage.error(res.message || '头像更新失败')
      }
    } catch (error) {
      console.error('更新头像失败:', error)
      ElMessage.error('头像更新失败')
    }
  }
  reader.readAsDataURL(file)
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
      
      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success('保存成功')
        Object.assign(originalUserInfo, userInfo)
        userStore.fetchUserInfo()
      } else {
        ElMessage.error(res.message || '保存失败')
      }
    } catch (error) {
      console.error('保存用户信息失败:', error)
      ElMessage.error('保存失败')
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

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.recruiter-profile {
  padding: 0;
}

.avatar-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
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

.info-card,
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

.info-card :deep(.el-card__header),
.password-card :deep(.el-card__header) {
  background: #f5f7fa;
  padding: 16px 20px;
}

@media (max-width: 768px) {
  .avatar-card {
    margin-bottom: 16px;
  }
}
</style>
