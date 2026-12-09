<template>
  <div class="jobseeker-profile">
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
              <el-tag type="primary" size="large">求职者</el-tag>
            </div>
          </div>
        </el-card>

        <el-card class="stats-card">
          <template #header>
            <h3 class="card-title">数据统计</h3>
          </template>
          <div class="stats-grid">
            <el-popover
              placement="top"
              :width="200"
              trigger="hover"
              content="您的总投递数，点击查看详情"
            >
              <template #reference>
                <div class="stat-card" @click="$router.push('/jobseeker/my-applications')">
                  <div class="stat-icon applications">
                    <el-icon><Document /></el-icon>
                  </div>
                  <div class="stat-content">
                    <div class="stat-value">{{ statistics.applications }}</div>
                    <div class="stat-label">投递数</div>
                  </div>
                </div>
              </template>
            </el-popover>

            <el-popover
              placement="top"
              :width="200"
              trigger="hover"
              content="您的总面试数，点击查看详情"
            >
              <template #reference>
                <div class="stat-card" @click="$router.push('/jobseeker/my-interviews')">
                  <div class="stat-icon interviews">
                    <el-icon><Calendar /></el-icon>
                  </div>
                  <div class="stat-content">
                    <div class="stat-value">{{ statistics.interviews }}</div>
                    <div class="stat-label">面试数</div>
                  </div>
                </div>
              </template>
            </el-popover>

            <el-popover
              placement="top"
              :width="200"
              trigger="hover"
              content="您的总收藏数，点击查看详情"
            >
              <template #reference>
                <div class="stat-card" @click="$router.push('/jobseeker/my-favorites')">
                  <div class="stat-icon favorites">
                    <el-icon><Star /></el-icon>
                  </div>
                  <div class="stat-content">
                    <div class="stat-value">{{ statistics.favorites }}</div>
                    <div class="stat-label">收藏数</div>
                  </div>
                </div>
              </template>
            </el-popover>

            <el-popover
              placement="top"
              :width="200"
              trigger="hover"
              content="您的总简历数，点击查看详情"
            >
              <template #reference>
                <div class="stat-card" @click="$router.push('/jobseeker/my-resumes')">
                  <div class="stat-icon resumes">
                    <el-icon><Tickets /></el-icon>
                  </div>
                  <div class="stat-content">
                    <div class="stat-value">{{ statistics.resumes }}</div>
                    <div class="stat-label">简历数</div>
                  </div>
                </div>
              </template>
            </el-popover>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="24" :md="16" :lg="17">
        <el-card class="achievement-card">
          <template #header>
            <h3 class="card-title">成就展示</h3>
          </template>
          <div class="achievements">
            <div class="achievement-item" v-for="achievement in achievements" :key="achievement.id">
              <div class="achievement-icon" :class="achievement.type">
                <el-icon><TrophyBase /></el-icon>
              </div>
              <div class="achievement-info">
                <div class="achievement-title">{{ achievement.title }}</div>
                <div class="achievement-desc">{{ achievement.desc }}</div>
              </div>
            </div>
          </div>
        </el-card>

        <!-- <el-card class="competitiveness-card">
          <template #header>
            <div class="card-header-flex">
              <h3 class="card-title">AI竞争力分析</h3>
              <el-button 
                type="warning" 
                :icon="DataAnalysis"
                @click="analyzeCompetitiveness"
                :loading="analyzing"
              >
                {{ analyzing ? '分析中...' : '开始分析' }}
              </el-button>
            </div>
          </template>
          
          <div v-if="!competitivenessData && !analyzing" class="empty-state">
            <el-empty description="点击按钮开始AI竞争力分析">
              <el-icon :size="60" color="#409eff"><TrendCharts /></el-icon>
            </el-empty>
          </div>
          
          <div v-if="analyzing" class="analyzing-state">
            <el-icon class="is-loading" :size="40"><Loading /></el-icon>
            <p>AI正在分析您的求职竞争力...</p>
          </div>
          
          <div v-if="competitivenessData && !analyzing" class="competitiveness-content">
            <div class="score-section">
              <div class="overall-score">
                <div class="score-value">{{ competitivenessData.overallScore }}</div>
                <div class="score-label">综合评分</div>
              </div>
              <div class="score-details">
                <div class="score-item" v-for="item in competitivenessData.dimensions" :key="item.name">
                  <div class="score-item-name">{{ item.name }}</div>
                  <el-progress 
                    :percentage="item.score" 
                    :color="getScoreColor(item.score)"
                    :stroke-width="12"
                  />
                </div>
              </div>
            </div>
            
            <el-divider />
            
            <div class="analysis-section">
              <h4>优势分析</h4>
              <ul class="analysis-list">
                <li v-for="(advantage, index) in competitivenessData.advantages" :key="index">
                  <el-icon color="#409eff"><CircleCheck /></el-icon>
                  <span>{{ advantage }}</span>
                </li>
              </ul>
              
              <h4>提升建议</h4>
              <ul class="analysis-list">
                <li v-for="(suggestion, index) in competitivenessData.suggestions" :key="index">
                  <el-icon color="#e6a23c"><Warning /></el-icon>
                  <span>{{ suggestion }}</span>
                </li>
              </ul>
            </div>
          </div>
        </el-card> -->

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
import { Upload, Document, Calendar, Star, Tickets, TrophyBase, Medal, DataAnalysis, TrendCharts, Loading, CircleCheck, Warning } from '@element-plus/icons-vue'
import { 
  getUserInfoApi, 
  updateUserInfoApi,
  updateAvatarApi,
  changePasswordApi
} from '@/api/user'
import { uploadAvatarApi } from '@/api/file'
import { analyzeCompetitivenessApi } from '@/api/smartAi'
import { useUserStore } from '@/stores/user'
import { formatAvatarUrl } from '@/utils/image'

const userStore = useUserStore()

const saving = ref(false)
const changingPassword = ref(false)
const formRef = ref(null)
const passwordFormRef = ref(null)
const analyzing = ref(false)
const competitivenessData = ref(null)

const userInfo = reactive({
  username: '',
  email: '',
  phone: '',
  gender: '',
  bio: '',
  avatar: ''
})

const statistics = reactive({
  applications: 28,
  interviews: 12,
  favorites: 45,
  resumes: 3
})

const achievements = ref([
  { id: 1, title: '积极求职者', desc: '已投遐20+份简历', type: 'gold' },
  { id: 2, title: '面试达人', desc: '获得10+次面试机会', type: 'silver' },
  { id: 3, title: '简历完善', desc: '简历完整度达90%', type: 'bronze' },
  { id: 4, title: '活跃用户', desc: '连续7天登录', type: 'bronze' }
])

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
    console.log('获取用户信息响应:', res)
    if (res.code === '200' || res.code === 200 || res.success === true) {
      console.log('用户数据:', res.data)
      Object.assign(userInfo, res.data)
      Object.assign(originalUserInfo, res.data)
      console.log('userInfo已更新:', userInfo)
    } else {
      console.error('获取用户信息失败，响应码:', res.code)
      ElMessage.error(res.message || '获取用户信息失败')
    }
  } catch (error) {
    console.error('获取用户信息异常:', error)
    ElMessage.error('获取用户信息失败')
  }
}

const analyzeCompetitiveness = async () => {
  analyzing.value = true
  competitivenessData.value = null
  
  try {
    const res = await analyzeCompetitivenessApi()
    if (res.success && res.data && res.data.status === 1) {
      const content = res.data.content
      competitivenessData.value = parseCompetitivenessContent(content)
      ElMessage.success('竞争力分析完成')
    } else {
      ElMessage.error(res.data?.message || '分析失败')
    }
  } catch (error) {
    console.error('竞争力分析失败:', error)
    ElMessage.error('AI服务暂时不可用')
  } finally {
    analyzing.value = false
  }
}

const parseCompetitivenessContent = (content) => {
  try {
    if (typeof content === 'object' && content !== null) {
      return content
    }
    
    if (typeof content === 'string') {
      const jsonMatch = content.match(/```json\s*([\s\S]*?)\s*```/)
      if (jsonMatch) {
        const parsed = JSON.parse(jsonMatch[1].trim())
        return parsed
      }
      
      const codeMatch = content.match(/```\s*([\s\S]*?)\s*```/)
      if (codeMatch) {
        const parsed = JSON.parse(codeMatch[1].trim())
        return parsed
      }
      
      try {
        const parsed = JSON.parse(content)
        return parsed
      } catch (e) {
        console.warn('无法直接解析JSON，尝试其他方式')
      }
    }
    
    console.log('使用默认竞争力数据')
    return {
      overallScore: 75,
      dimensions: [
        { name: '技能匹配度', score: 80 },
        { name: '工作经验', score: 70 },
        { name: '教育背景', score: 75 },
        { name: '综合素质', score: 75 }
      ],
      advantages: [
        '技能掌握扎实，具备良好的专业基础',
        '学习能力强，能快速适应新技术',
        '工作态度积极，有较强的责任心'
      ],
      suggestions: [
        '增加项目经验，参与更多实际项目开发',
        '提升沟通能力，加强团队协作',
        '拓展技术广度，学习相关领域知识'
      ]
    }
  } catch (error) {
    console.error('解析竞争力内容失败:', error, content)
    return {
      overallScore: 75,
      dimensions: [
        { name: '技能匹配度', score: 80 },
        { name: '工作经验', score: 70 },
        { name: '教育背景', score: 75 },
        { name: '综合素质', score: 75 }
      ],
      advantages: [
        '技能掌握扎实，具备良好的专业基础',
        '学习能力强，能快速适应新技术'
      ],
      suggestions: [
        '增加项目经验，参与更多实际项目开发',
        '提升沟通能力，加强团队协作'
      ]
    }
  }
}

const getScoreColor = (score) => {
  if (score >= 80) return '#409eff'
  if (score >= 60) return '#e6a23c'
  return '#f56c6c'
}

const handleAvatarUpload = async ({ file }) => {
  try {
    console.log('开始上传头像文件:', file.name)
    
    const uploadRes = await uploadAvatarApi(file)
    console.log('文件上传响应:', uploadRes)
    
    if (uploadRes.code === '200' || uploadRes.code === 200 || uploadRes.success === true) {
      const avatarUrl = uploadRes.data.fileUrl
      console.log('文件上传成功，路径:', avatarUrl)
      
      const updateRes = await updateAvatarApi(avatarUrl)
      console.log('头像更新响应:', updateRes)
      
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
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('头像上传失败，请稍后重试')
    }
  }
}

const handleSaveInfo = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) {
      console.log('表单验证失败')
      return
    }
    
    saving.value = true
    try {
      const data = {
        email: userInfo.email,
        phone: userInfo.phone,
        gender: userInfo.gender,
        bio: userInfo.bio
      }
      
      console.log('准备提交用户信息:', data)
      
      const res = await updateUserInfoApi(data)
      
      console.log('更新用户信息响应:', res)
      
      if (res.code === '200' || res.code === 200 || res.success === true) {
        ElMessage.success('保存成功')
        Object.assign(originalUserInfo, userInfo)
        await userStore.fetchUserInfo()
        console.log('用户信息已刷新')
      } else {
        console.error('保存失败，响应码:', res.code, '消息:', res.message)
        ElMessage.error(res.message || '保存失败')
      }
    } catch (error) {
      console.error('保存用户信息异常:', error)
      if (error.response?.data?.message) {
        ElMessage.error(error.response.data.message)
      } else {
        ElMessage.error('保存失败，请稍后重试')
      }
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
.jobseeker-profile {
  padding: 0;
}

.stats-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  margin-bottom: 16px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.stat-card {
  background: white;
  border-radius: 8px;
  padding: 10px;
  display: flex;
  align-items: center;
  gap: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  cursor: pointer;
  height: 100%;
  border-left: 4px solid var(--primary-color);
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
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
  background-color: var(--primary-color);
}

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

.achievement-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  margin-bottom: 16px;
}

.achievements {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
}

.achievement-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px;
  background: var(--primary-color);
  border-radius: 8px;
  transition: all 0.3s ease;
}

.achievement-item:hover {
  background: var(--primary-hover);
  transform: translateX(4px);
}

.achievement-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: white;
  flex-shrink: 0;
  background-color: var(--primary-color);
}

.achievement-info {
  flex: 1;
  min-width: 0;
}

.achievement-title {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
}

.achievement-desc {
  font-size: 12px;
  color: #666;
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

@media (max-width: 768px) {
  .avatar-card {
    margin-bottom: 20px;
  }
}

.competitiveness-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  margin-bottom: 16px;
}

.card-header-flex {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.empty-state,
.analyzing-state {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
}

.analyzing-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.competitiveness-content {
  padding: 8px 0;
}

.score-section {
  display: flex;
  gap: 32px;
  margin-bottom: 24px;
}

.overall-score {
  text-align: center;
  padding: 20px;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  border-radius: 8px;
  color: white;
  min-width: 120px;
}

.score-value {
  font-size: 48px;
  font-weight: bold;
  line-height: 1;
  margin-bottom: 8px;
}

.score-label {
  font-size: 14px;
  opacity: 0.9;
}

.score-details {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.score-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.score-item-name {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.analysis-section h4 {
  font-size: 16px;
  color: #303133;
  margin: 16px 0 12px 0;
  font-weight: 600;
}

.analysis-list {
  list-style: none;
  padding: 0;
  margin: 0 0 16px 0;
}

.analysis-list li {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 8px 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.analysis-list li .el-icon {
  margin-top: 2px;
  flex-shrink: 0;
  color: var(--primary-color);
}
</style>
