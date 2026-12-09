<template>
  <div class="my-resumes">
    <div class="page-header">
      <h2 class="page-title">我的简历</h2>
      <el-button type="primary" :icon="Plus" @click="handleCreate">
        创建新简历
      </el-button>
    </div>

    <div v-loading="loading" class="resume-grid">
      <div 
        v-for="resume in resumeList" 
        :key="resume.id" 
        :class="['resume-card', { 'is-default': resume.isDefault }]"
      >
        <div class="card-ribbon" v-if="resume.isDefault">默认</div>
        
        <div class="card-main">
          <div class="card-left">
            <div class="avatar-wrapper">
              <el-avatar :size="56" :src="resume.avatar">
                <el-icon :size="28"><User /></el-icon>
              </el-avatar>
            </div>
          </div>
          
          <div class="card-right">
            <div class="card-title-row">
              <h3 class="resume-name">{{ resume.name || '未命名简历' }}</h3>
              <el-tag v-if="resume.jobIntention" size="small" type="info">
                {{ resume.jobIntention }}
              </el-tag>
            </div>
            
            <div class="card-info-row">
              <span class="info-tag" v-if="resume.phone">
                <el-icon><Phone /></el-icon>{{ resume.phone }}
              </span>
              <span class="info-tag" v-if="resume.email">
                <el-icon><Message /></el-icon>{{ resume.email }}
              </span>
            </div>
            
            <div class="card-meta-row">
              <span class="meta-item">
                <el-icon><Clock /></el-icon>{{ formatDate(resume.updateTime) }}
              </span>
              <span class="meta-item" v-if="resume.status === 1">
                <el-icon><CircleCheck /></el-icon>已完善
              </span>
              <span class="meta-item warning" v-else>
                <el-icon><Warning /></el-icon>待完善
              </span>
            </div>
          </div>
        </div>
        
        <div class="card-actions">
          <el-button size="small" :icon="View" @click="handlePreview(resume)">预览</el-button>
          <el-button size="small" type="primary" :icon="Edit" @click="handleEdit(resume)">编辑</el-button>
          <el-button size="small" type="warning" :icon="MagicStick" @click="handleAiOptimize(resume)">AI优化</el-button>
          <el-button v-if="!resume.isDefault" size="small" type="primary" plain :icon="Star" @click="handleSetDefault(resume.id)">设为默认</el-button>
          <el-button size="small" type="danger" :icon="Delete" @click="handleDelete(resume.id)">删除</el-button>
        </div>
      </div>

      <div class="resume-card add-card" @click="handleCreate">
        <div class="add-content">
          <el-icon :size="32"><Plus /></el-icon>
          <span>创建新简历</span>
        </div>
      </div>

      <el-empty 
        v-if="!loading && resumeList.length === 0" 
        description="暂无简历，点击上方卡片创建"
        :image-size="100"
        style="grid-column: 1 / -1;"
      />
    </div>

    <el-drawer
      v-model="showEditDrawer"
      :title="editingResume.id ? '编辑简历' : '创建简历'"
      size="60%"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="formRef"
        :model="editingResume" 
        label-width="100px"
        label-position="top"
      >
        <el-tabs v-model="activeTab">
          <el-tab-pane label="基本信息" name="basic">
            <el-form-item label="简历名称" required>
              <el-input v-model="editingResume.name" placeholder="例如：前端开发工程师简历" />
            </el-form-item>
            
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="姓名" required>
                  <el-input v-model="editingResume.basicInfo.name" placeholder="请输入姓名" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="性别">
                  <el-radio-group v-model="editingResume.basicInfo.gender">
                    <el-radio value="男">男</el-radio>
                    <el-radio value="女">女</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="出生日期">
                  <el-date-picker 
                    v-model="editingResume.basicInfo.birthdate" 
                    type="date"
                    placeholder="选择出生日期"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="电话" required>
                  <el-input v-model="editingResume.basicInfo.phone" placeholder="请输入联系电话" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="邮箱" required>
                  <el-input v-model="editingResume.basicInfo.email" placeholder="请输入邮箱" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="居住地">
                  <el-input v-model="editingResume.basicInfo.location" placeholder="例如：北京市朝阳区" />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-form-item label="求职意向">
              <el-input v-model="editingResume.basicInfo.jobIntention" placeholder="例如：前端开发工程师" />
            </el-form-item>
          </el-tab-pane>

          <el-tab-pane label="教育经历" name="education">
            <div 
              v-for="(edu, index) in editingResume.education" 
              :key="index" 
              class="dynamic-item"
            >
              <div class="item-header">
                <span>教育经历 {{ index + 1 }}</span>
                <el-button 
                  text 
                  type="danger" 
                  :icon="Delete"
                  @click="removeEducation(index)"
                >
                  删除
                </el-button>
              </div>
              
              <el-row :gutter="16">
                <el-col :span="12">
                  <el-form-item label="学校名称">
                    <el-input v-model="edu.school" placeholder="请输入学校名称" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="专业">
                    <el-input v-model="edu.major" placeholder="请输入专业" />
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-row :gutter="16">
                <el-col :span="12">
                  <el-form-item label="学历">
                    <el-select v-model="edu.degree" placeholder="请选择学历" style="width: 100%">
                      <el-option label="高中" value="高中" />
                      <el-option label="大专" value="大专" />
                      <el-option label="本科" value="本科" />
                      <el-option label="硕士" value="硕士" />
                      <el-option label="博士" value="博士" />
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="在校时间">
                    <el-date-picker 
                      v-model="edu.duration" 
                      type="daterange"
                      range-separator="至"
                      start-placeholder="开始日期"
                      end-placeholder="结束日期"
                      style="width: 100%"
                    />
                  </el-form-item>
                </el-col>
              </el-row>
            </div>
            
            <el-button @click="addEducation" :icon="Plus">添加教育经历</el-button>
          </el-tab-pane>

          <el-tab-pane label="工作经历" name="work">
            <div 
              v-for="(work, index) in editingResume.workExperience" 
              :key="index" 
              class="dynamic-item"
            >
              <div class="item-header">
                <span>工作经历 {{ index + 1 }}</span>
                <el-button 
                  text 
                  type="danger" 
                  :icon="Delete"
                  @click="removeWork(index)"
                >
                  删除
                </el-button>
              </div>
              
              <el-row :gutter="16">
                <el-col :span="12">
                  <el-form-item label="公司名称">
                    <el-input v-model="work.company" placeholder="请输入公司名称" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="职位">
                    <el-input v-model="work.position" placeholder="请输入职位" />
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-form-item label="工作时间">
                <el-date-picker 
                  v-model="work.duration" 
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  style="width: 100%"
                />
              </el-form-item>
              
              <el-form-item label="工作描述">
                <el-input 
                  v-model="work.description" 
                  type="textarea" 
                  :rows="4"
                  placeholder="请描述你的工作内容和职责"
                />
              </el-form-item>
            </div>
            
            <el-button @click="addWork" :icon="Plus">添加工作经历</el-button>
          </el-tab-pane>

          <el-tab-pane label="项目经历" name="project">
            <div 
              v-for="(project, index) in editingResume.projectExperience" 
              :key="index" 
              class="dynamic-item"
            >
              <div class="item-header">
                <span>项目经历 {{ index + 1 }}</span>
                <el-button 
                  text 
                  type="danger" 
                  :icon="Delete"
                  @click="removeProject(index)"
                >
                  删除
                </el-button>
              </div>
              
              <el-form-item label="项目名称">
                <el-input v-model="project.name" placeholder="请输入项目名称" />
              </el-form-item>
              
              <el-form-item label="项目角色">
                <el-input v-model="project.role" placeholder="例如：前端负责人" />
              </el-form-item>
              
              <el-form-item label="项目时间">
                <el-date-picker 
                  v-model="project.duration" 
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  style="width: 100%"
                />
              </el-form-item>
              
              <el-form-item label="项目描述">
                <el-input 
                  v-model="project.description" 
                  type="textarea" 
                  :rows="4"
                  placeholder="请描述项目内容和你的贡献"
                />
              </el-form-item>
            </div>
            
            <el-button @click="addProject" :icon="Plus">添加项目经历</el-button>
          </el-tab-pane>

          <el-tab-pane label="技能特长" name="skills">
            <el-form-item label="专业技能">
              <el-input 
                v-model="editingResume.skills" 
                type="textarea" 
                :rows="6"
                placeholder="例如：&#10;1. 熟练掌握Vue.js、React等前端框架&#10;2. 熟悉HTML5、CSS3、JavaScript&#10;3. 了解Node.js后端开发"
              />
            </el-form-item>
          </el-tab-pane>

          <el-tab-pane label="自我评价" name="summary">
            <el-form-item>
              <template #label>
                <div style="display: flex; align-items: center; gap: 10px;">
                  <span>自我评价</span>
                  <el-button
                    type="primary"
                    size="small"
                    :loading="aiGenerating"
                    @click="handleGenerateSelfEvaluation"
                    style="background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%); border: none;"
                  >
                    <el-icon style="margin-right: 4px;"><MagicStick /></el-icon>
                    AI生成
                  </el-button>
                </div>
              </template>
              <el-input 
                v-model="editingResume.selfEvaluation" 
                type="textarea" 
                :rows="8"
                placeholder="请简要介绍自己的优势和特点，或点击上方AI生成按钮"
              />
            </el-form-item>
            
            <el-alert
              v-if="aiGenerating"
              title="AI正在生成自我评价..."
              type="info"
              :closable="false"
              style="margin-top: 10px;"
            >
              <template #default>
                <div style="display: flex; align-items: center; gap: 8px;">
                  <el-icon class="is-loading"><Loading /></el-icon>
                  <span>根据您的简历信息，AI正在为您生成专业的自我评价，请稍候...</span>
                </div>
              </template>
            </el-alert>
          </el-tab-pane>
        </el-tabs>
      </el-form>
      
      <template #footer>
        <div style="display: flex; justify-content: space-between; width: 100%;">
          <el-button
            @click="handleGetOptimizationAdvice"
            style="background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%); color: white; border: none;"
          >
            <el-icon style="margin-right: 4px;" :class="{ 'is-loading': optimizing }"><MagicStick /></el-icon>
            AI优化建议
          </el-button>
          <div>
            <el-button @click="showEditDrawer = false">取消</el-button>
            <el-button type="primary" @click="handleSave" :loading="saving">
              保存简历
            </el-button>
          </div>
        </div>
      </template>
    </el-drawer>

    <el-dialog
      v-model="showPreviewDialog"
      title="简历预览"
      width="800px"
      class="preview-dialog"
      top="2vh"
    >
      <div class="resume-preview">
        <div class="preview-header">
          <h2>{{ previewResume.basicInfo?.name }}</h2>
          <div class="preview-contact">
            <span v-if="previewResume.basicInfo?.phone">
              <el-icon><Phone /></el-icon> {{ previewResume.basicInfo.phone }}
            </span>
            <span v-if="previewResume.basicInfo?.email">
              <el-icon><Message /></el-icon> {{ previewResume.basicInfo.email }}
            </span>
            <span v-if="previewResume.basicInfo?.location">
              <el-icon><Location /></el-icon> {{ previewResume.basicInfo.location }}
            </span>
          </div>
        </div>
        
        <div v-if="previewResume.basicInfo?.jobIntention" class="preview-section">
          <h3>求职意向</h3>
          <p>{{ previewResume.basicInfo.jobIntention }}</p>
        </div>
        
        <div v-if="previewResume.education?.length" class="preview-section">
          <h3>教育经历</h3>
          <div v-for="(edu, index) in previewResume.education" :key="index" class="preview-item">
            <div class="item-title">
              <strong>{{ edu.school }}</strong>
              <span class="item-time">{{ formatPreviewDateRange(edu.startDate, edu.endDate) }}</span>
            </div>
            <div class="item-subtitle">{{ edu.major }} | {{ edu.degree }}</div>
            <div v-if="edu.gpa" class="item-detail">GPA: {{ edu.gpa }}</div>
            <div v-if="edu.achievements" class="item-detail">{{ edu.achievements }}</div>
          </div>
        </div>
        
        <div v-if="previewResume.workExperience?.length" class="preview-section">
          <h3>工作经历</h3>
          <div v-for="(work, index) in previewResume.workExperience" :key="index" class="preview-item">
            <div class="item-title">
              <strong>{{ work.company }}</strong>
              <span class="item-time">{{ formatPreviewDateRange(work.startDate, work.endDate) }}</span>
            </div>
            <div class="item-subtitle">{{ work.position }}</div>
            <p v-if="work.description" class="item-desc">{{ work.description }}</p>
            <div v-if="work.responsibilities" class="item-detail" style="white-space: pre-line;">{{ work.responsibilities }}</div>
            <div v-if="work.achievements" class="item-achievements">{{ work.achievements }}</div>
          </div>
        </div>
        
        <div v-if="previewResume.projectExperience?.length" class="preview-section">
          <h3>项目经历</h3>
          <div v-for="(project, index) in previewResume.projectExperience" :key="index" class="preview-item">
            <div class="item-title">
              <strong>{{ project.name }}</strong>
              <span class="item-time">{{ formatPreviewDateRange(project.startDate, project.endDate) }}</span>
            </div>
            <div class="item-subtitle">{{ project.role }}</div>
            <div v-if="project.techStack" class="item-tech">技术栈: {{ project.techStack }}</div>
            <p v-if="project.description" class="item-desc">{{ project.description }}</p>
            <div v-if="project.responsibilities" class="item-detail" style="white-space: pre-line;">{{ project.responsibilities }}</div>
            <div v-if="project.achievements" class="item-achievements">{{ project.achievements }}</div>
          </div>
        </div>
        
        <div v-if="previewResume.skills" class="preview-section">
          <h3>专业技能</h3>
          <p class="skills-content">{{ previewResume.skills }}</p>
        </div>
        
        <div v-if="previewResume.selfEvaluation" class="preview-section">
          <h3>自我评价</h3>
          <p class="evaluation-content">{{ previewResume.selfEvaluation }}</p>
        </div>
      </div>
    </el-dialog>

    <el-dialog
      v-model="showOptimizationDialog"
      title="AI简历优化建议"
      width="700px"
      :close-on-click-modal="false"
    >
      <div v-loading="optimizing" class="optimization-content">
        <el-alert
          v-if="optimizing"
          title="AI正在分析您的简历..."
          type="info"
          :closable="false"
          style="margin-bottom: 20px;"
        >
          <template #default>
            <div style="display: flex; align-items: center; gap: 8px;">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>根据您的简历内容，AI正在生成优化建议，通常需要10-30秒...</span>
            </div>
          </template>
        </el-alert>

        <div v-if="optimizationAdvice.length > 0 && !optimizing" class="advice-list">
          <div 
            v-for="(advice, index) in optimizationAdvice" 
            :key="index"
            class="advice-item"
          >
            <div class="advice-header">
              <div class="advice-number">{{ index + 1 }}</div>
              <h4 class="advice-title">{{ advice.title }}</h4>
            </div>
            <div class="advice-content">{{ advice.content }}</div>
            <el-tag 
              :type="advice.priority === 'high' ? 'danger' : advice.priority === 'medium' ? 'warning' : 'info'"
              size="small"
              style="margin-top: 8px;"
            >
              {{ advice.priority === 'high' ? '重要' : advice.priority === 'medium' ? '建议' : '提示' }}
            </el-tag>
          </div>
        </div>

        <el-empty
          v-if="optimizationAdvice.length === 0 && !optimizing"
          description="暂无优化建议"
        />
      </div>
      
      <template #footer>
        <el-button @click="showOptimizationDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, 
  Edit, 
  Delete, 
  View, 
  Star, 
  Clock, 
  User, 
  Phone,
  Message,
  Location,
  MagicStick,
  Loading,
  CircleCheck,
  Warning
} from '@element-plus/icons-vue'
import { 
  getResumeListApi, 
  getResumeByIdApi,
  createResumeApi, 
  updateResumeApi, 
  deleteResumeApi, 
  setDefaultResumeApi 
} from '@/api/resume'
import {
  generateResumeSelfEvaluationApi,
  generateResumeOptimizationApi
} from '@/api/ai'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const saving = ref(false)
const resumeList = ref([])
const showEditDrawer = ref(false)
const showPreviewDialog = ref(false)
const showOptimizationDialog = ref(false)
const activeTab = ref('basic')
const formRef = ref(null)
const aiGenerating = ref(false)
const optimizing = ref(false)
const optimizationAdvice = ref([])
const currentResumeId = ref(null)

const editingResume = reactive({
  id: null,
  name: '',
  basicInfo: {
    name: '',
    gender: '男',
    birthdate: '',
    phone: '',
    email: '',
    location: '',
    jobIntention: ''
  },
  education: [],
  workExperience: [],
  projectExperience: [],
  skills: '',
  selfEvaluation: ''
})

const previewResume = ref({})

const fetchResumes = async () => {
  loading.value = true
  try {
    const res = await getResumeListApi()
    if (res.code === '200' || res.code === 200 || res.success) {
      resumeList.value = res.data || []
    }
  } catch (error) {
    console.error('获取简历列表失败:', error)
    ElMessage.error('获取简历列表失败')
  } finally {
    loading.value = false
  }
}

const handleCreate = () => {
  Object.assign(editingResume, {
    id: null,
    name: '',
    basicInfo: {
      name: '',
      gender: '男',
      birthdate: '',
      phone: '',
      email: '',
      location: '',
      jobIntention: ''
    },
    education: [],
    workExperience: [],
    projectExperience: [],
    skills: '',
    selfEvaluation: ''
  })
  activeTab.value = 'basic'
  showEditDrawer.value = true
}

const handleEdit = async (resume) => {
  try {
    const res = await getResumeByIdApi(resume.id)
    if (res.code === '200' || res.code === 200 || res.success) {
      const data = res.data
      
      let educationList = []
      if (data.educationExperience) {
        try {
          const parsed = typeof data.educationExperience === 'string' 
            ? JSON.parse(data.educationExperience) 
            : data.educationExperience
          educationList = Array.isArray(parsed) ? parsed.map(edu => ({
            ...edu,
            duration: parseDateRangeFromBackend(edu.startDate, edu.endDate)
          })) : []
        } catch (e) {
          educationList = []
        }
      }
      
      let workList = []
      if (data.workExperience) {
        try {
          const parsed = typeof data.workExperience === 'string' 
            ? JSON.parse(data.workExperience) 
            : data.workExperience
          workList = Array.isArray(parsed) ? parsed.map(work => ({
            ...work,
            duration: parseDateRangeFromBackend(work.startDate, work.endDate)
          })) : []
        } catch (e) {
          workList = []
        }
      }
      
      let projectList = []
      if (data.projectExperience) {
        try {
          const parsed = typeof data.projectExperience === 'string' 
            ? JSON.parse(data.projectExperience) 
            : data.projectExperience
          projectList = Array.isArray(parsed) ? parsed.map(project => ({
            ...project,
            duration: parseDateRangeFromBackend(project.startDate, project.endDate)
          })) : []
        } catch (e) {
          projectList = []
        }
      }
      
      Object.assign(editingResume, {
        id: data.id,
        name: data.name || '',
        basicInfo: {
          name: data.name || '',
          gender: data.gender || '男',
          birthdate: data.birthdate || '',
          phone: data.phone || '',
          email: data.email || '',
          location: '',
          jobIntention: data.jobIntention || ''
        },
        education: educationList,
        workExperience: workList,
        projectExperience: projectList,
        skills: data.skills || '',
        selfEvaluation: data.selfEvaluation || ''
      })
      activeTab.value = 'basic'
      showEditDrawer.value = true
    }
  } catch (error) {
    console.error('获取简历详情失败:', error)
    ElMessage.error('获取简历详情失败')
  }
}

const handleSave = async () => {
  if (!editingResume.name) {
    ElMessage.warning('请填写简历名称')
    return
  }
  
  if (!editingResume.basicInfo.name) {
    ElMessage.warning('请填写姓名')
    return
  }
  
  if (!editingResume.basicInfo.phone) {
    ElMessage.warning('请填写联系电话')
    return
  }
  
  if (!editingResume.basicInfo.email) {
    ElMessage.warning('请填写邮箱')
    return
  }
  
  saving.value = true
  try {
    const data = {
      id: editingResume.id,
      name: editingResume.name,
      basicInfo: {
        ...editingResume.basicInfo,
        birthdate: formatDateForBackend(editingResume.basicInfo.birthdate)
      },
      education: editingResume.education.map(edu => ({
        ...edu,
        startDate: formatDateRangeForBackend(edu.duration)?.[0],
        endDate: formatDateRangeForBackend(edu.duration)?.[1]
      })),
      workExperience: editingResume.workExperience.map(work => ({
        ...work,
        startDate: formatDateRangeForBackend(work.duration)?.[0],
        endDate: formatDateRangeForBackend(work.duration)?.[1]
      })),
      projectExperience: editingResume.projectExperience.map(project => ({
        ...project,
        startDate: formatDateRangeForBackend(project.duration)?.[0],
        endDate: formatDateRangeForBackend(project.duration)?.[1]
      })),
      skills: editingResume.skills,
      selfEvaluation: editingResume.selfEvaluation
    }
    
    const res = editingResume.id 
      ? await updateResumeApi(data)
      : await createResumeApi(data)
    
    if (res.code === '200' || res.code === 200 || res.success) {
      ElMessage.success(editingResume.id ? '更新成功' : '创建成功')
      showEditDrawer.value = false
      fetchResumes()
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (error) {
    console.error('保存简历失败:', error)
    ElMessage.error('保存简历失败')
  } finally {
    saving.value = false
  }
}

const handleAiOptimize = async (resume) => {
  currentResumeId.value = resume.id
  showOptimizationDialog.value = true
  optimizing.value = true
  optimizationAdvice.value = []
  
  try {
    const res = await generateResumeOptimizationApi({ resumeId: resume.id })
    if ((res.code === '200' || res.code === 200 || res.success) && res.data) {
      const content = res.data.content || res.data
      if (typeof content === 'string') {
        optimizationAdvice.value = parseOptimizationText(content)
      } else if (Array.isArray(content)) {
        optimizationAdvice.value = content
      } else {
        optimizationAdvice.value = [{ title: 'AI优化建议', content: JSON.stringify(content), priority: 'medium' }]
      }
      ElMessage.success('AI优化建议生成成功')
    } else {
      ElMessage.error(res.message || 'AI优化失败')
      // 确保在API返回错误时也重置optimizing状态
      optimizationAdvice.value = []
    }
  } catch (error) {
    console.error('AI优化失败:', error)
    ElMessage.error('AI服务暂时不可用')
    // 确保在API调用出错时也重置optimizing状态
    optimizationAdvice.value = []
  } finally {
    // 无论成功或失败，都确保重置optimizing状态
    optimizing.value = false
  }
}


const handleDelete = (id) => {
  ElMessageBox.confirm(
    '确定要删除该简历吗？删除后将无法恢复',
    '删除简历',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const res = await deleteResumeApi(id)
      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success('删除成功')
        fetchResumes()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      console.error('删除简历失败:', error)
      ElMessage.error('删除简历失败')
    }
  }).catch(() => {})
}

const handleSetDefault = async (id) => {
  try {
    const res = await setDefaultResumeApi(id)
    if (res.code === '200' || res.code === 200 || res.success) {
      ElMessage.success('设置默认简历成功')
      fetchResumes()
    } else {
      ElMessage.error(res.message || '设置失败')
    }
  } catch (error) {
    console.error('设置默认简历失败:', error)
    ElMessage.error('设置失败')
  }
}

const handlePreview = async (resume) => {
  try {
    const res = await getResumeByIdApi(resume.id)
    if (res.code === '200' || res.code === 200 || res.success) {
      const data = res.data
      
      let educationList = []
      if (data.educationExperience) {
        try {
          educationList = typeof data.educationExperience === 'string' 
            ? JSON.parse(data.educationExperience) 
            : data.educationExperience
          if (!Array.isArray(educationList)) educationList = []
        } catch (e) {
          educationList = []
        }
      }
      
      let workList = []
      if (data.workExperience) {
        try {
          workList = typeof data.workExperience === 'string' 
            ? JSON.parse(data.workExperience) 
            : data.workExperience
          if (!Array.isArray(workList)) workList = []
        } catch (e) {
          workList = []
        }
      }
      
      let projectList = []
      if (data.projectExperience) {
        try {
          projectList = typeof data.projectExperience === 'string' 
            ? JSON.parse(data.projectExperience) 
            : data.projectExperience
          if (!Array.isArray(projectList)) projectList = []
        } catch (e) {
          projectList = []
        }
      }
      
      previewResume.value = {
        ...data,
        basicInfo: {
          name: data.name,
          phone: data.phone,
          email: data.email,
          location: data.location || '',
          jobIntention: data.jobIntention
        },
        education: educationList,
        workExperience: workList,
        projectExperience: projectList
      }
      showPreviewDialog.value = true
    }
  } catch (error) {
    console.error('获取简历详情失败:', error)
    ElMessage.error('获取简历详情失败')
  }
}

const handleGenerateSelfEvaluation = async () => {
  if (!editingResume.basicInfo.name && !editingResume.basicInfo.jobIntention) {
    ElMessage.warning('请先填写基本信息和求职意向')
    return
  }

  if (!editingResume.id) {
    ElMessage.warning('请先保存简历后再生成AI自我评价')
    return
  }

  aiGenerating.value = true
  try {
    const res = await generateResumeSelfEvaluationApi({ resumeId: editingResume.id })
    
    if ((res.code === '200' || res.code === 200 || res.success) && res.data) {
      const content = res.data.content || res.data
      editingResume.selfEvaluation = typeof content === 'string' ? content : JSON.stringify(content)
      ElMessage.success('AI自我评价生成成功')
    } else {
      ElMessage.error(res.message || 'AI生成失败，请稍后重试')
    }
  } catch (error) {
    console.error('AI生成自我评价失败:', error)
    ElMessage.error('AI生成失败，请检查网络连接或稍后重试')
  } finally {
    aiGenerating.value = false
  }
}

const handleGetOptimizationAdvice = async () => {
  if (!editingResume.basicInfo.name) {
    ElMessage.warning('请先填写简历基本信息')
    return
  }

  if (!editingResume.id) {
    ElMessage.warning('请先保存简历后再获取AI优化建议')
    return
  }

  try {
    optimizing.value = true
    optimizationAdvice.value = []
    showOptimizationDialog.value = true

    const res = await generateResumeOptimizationApi({ resumeId: editingResume.id })
    
    if ((res.code === '200' || res.code === 200 || res.success) && res.data) {
      const content = res.data.content || res.data
      if (Array.isArray(content)) {
        optimizationAdvice.value = content
      } else if (typeof content === 'string') {
        optimizationAdvice.value = parseOptimizationText(content)
      } else {
        optimizationAdvice.value = [{ title: 'AI优化建议', content: JSON.stringify(content), priority: 'medium' }]
      }
      
      if (optimizationAdvice.value.length === 0) {
        ElMessage.info('您的简历已经很完善了！')
      } else {
        ElMessage.success('AI优化建议已生成')
      }
    } else {
      ElMessage.error(res.message || 'AI分析失败，请稍后重试')
      // 确保在API返回错误时也重置optimizing状态
      optimizationAdvice.value = []
    }
  } catch (error) {
    console.error('AI生成优化建议失败:', error)
    ElMessage.error('AI分析失败，请检查网络连接或稍后重试')
    // 确保在API调用出错时也重置optimizing状态
    optimizationAdvice.value = []
  } finally {
    // 无论成功或失败，都确保重置optimizing状态
    optimizing.value = false
  }
}

const parseOptimizationText = (text) => {
  const advice = []
  const sections = text.split(/(?=###?\s*\d+[\.\、])|(?=\n\d+[\.\、]\s)/)
  
  sections.forEach((section) => {
    const trimmed = section.trim()
    if (!trimmed) return
    
    const titleMatch = trimmed.match(/^###?\s*(\d+)[\.\、]\s*(.+?)(?:\n|$)/)
    if (titleMatch) {
      const title = titleMatch[2].replace(/[:：]$/, '').trim()
      const content = trimmed.substring(titleMatch[0].length).trim()
      advice.push({
        title: title || `建议 ${titleMatch[1]}`,
        content: content,
        priority: parseInt(titleMatch[1]) <= 2 ? 'high' : parseInt(titleMatch[1]) <= 4 ? 'medium' : 'low'
      })
    } else {
      const numMatch = trimmed.match(/^(\d+)[\.\、]\s*(.+)/)
      if (numMatch) {
        const firstLine = numMatch[2].split('\n')[0].trim()
        const restContent = trimmed.substring(numMatch[0].indexOf('\n') + 1).trim()
        advice.push({
          title: firstLine.replace(/[:：]$/, ''),
          content: restContent || firstLine,
          priority: parseInt(numMatch[1]) <= 2 ? 'high' : parseInt(numMatch[1]) <= 4 ? 'medium' : 'low'
        })
      } else if (advice.length === 0 && trimmed.length > 10) {
        advice.push({
          title: 'AI优化建议',
          content: trimmed,
          priority: 'medium'
        })
      }
    }
  })
  
  if (advice.length === 0 && text.trim()) {
    advice.push({
      title: 'AI优化建议',
      content: text.trim(),
      priority: 'medium'
    })
  }
  
  return advice
}

const addEducation = () => {
  editingResume.education.push({
    school: '',
    major: '',
    degree: '',
    duration: null
  })
}

const removeEducation = (index) => {
  editingResume.education.splice(index, 1)
}

const addWork = () => {
  editingResume.workExperience.push({
    company: '',
    position: '',
    duration: null,
    description: ''
  })
}

const removeWork = (index) => {
  editingResume.workExperience.splice(index, 1)
}

const addProject = () => {
  editingResume.projectExperience.push({
    name: '',
    role: '',
    duration: null,
    description: ''
  })
}

const removeProject = (index) => {
  editingResume.projectExperience.splice(index, 1)
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = (date.getMonth() + 1).toString().padStart(2, '0')
  const day = date.getDate().toString().padStart(2, '0')
  return `${year}-${month}-${day}`
}

const formatDateRange = (range) => {
  if (!range || !Array.isArray(range) || range.length < 2) return '-'
  const start = new Date(range[0])
  const end = new Date(range[1])
  return `${start.getFullYear()}.${start.getMonth() + 1} - ${end.getFullYear()}.${end.getMonth() + 1}`
}

const formatDateForBackend = (date) => {
  if (!date) return null
  if (typeof date === 'string') return date
  const d = new Date(date)
  if (isNaN(d.getTime())) return null
  const year = d.getFullYear()
  const month = (d.getMonth() + 1).toString().padStart(2, '0')
  const day = d.getDate().toString().padStart(2, '0')
  return `${year}-${month}-${day}`
}

const formatDateRangeForBackend = (range) => {
  if (!range || !Array.isArray(range) || range.length < 2) return null
  return [
    formatDateForBackend(range[0]),
    formatDateForBackend(range[1])
  ]
}

const parseDateRangeFromBackend = (startDate, endDate) => {
  if (!startDate || !endDate) return null
  return [new Date(startDate), new Date(endDate)]
}

const formatPreviewDateRange = (startDate, endDate) => {
  if (!startDate) return '-'
  
  const formatSingleDate = (dateStr) => {
    if (!dateStr) return ''
    if (dateStr === '至今' || dateStr === '现在' || dateStr === 'present') return '至今'
    const date = new Date(dateStr)
    if (isNaN(date.getTime())) {
      if (dateStr.match(/^\d{4}-\d{2}$/)) {
        const [year, month] = dateStr.split('-')
        return `${year}.${parseInt(month)}`
      }
      return dateStr
    }
    return `${date.getFullYear()}.${date.getMonth() + 1}`
  }
  
  const startStr = formatSingleDate(startDate)
  const endStr = endDate ? formatSingleDate(endDate) : '至今'
  return `${startStr} - ${endStr}`
}

onMounted(() => {
  fetchResumes()
  
  const queryId = route.query.id
  if (queryId) {
    const resume = resumeList.value.find(r => r.id == queryId)
    if (resume) {
      handlePreview(resume)
    }
  }
})
</script>

<style scoped>
.my-resumes {
  padding: 0;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.page-title {
  font-size: 22px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.resume-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 16px;
}

.resume-card {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.25s ease;
  border: 1px solid #eee;
  overflow: hidden;
  position: relative;
}

.resume-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(255, 106, 0, 0.12);
  border-color: var(--primary-color);
}

.resume-card.is-default {
  border-color: #52c41a;
  background: linear-gradient(135deg, #f6ffed 0%, #fff 30%);
}

.resume-card.is-default:hover {
  border-color: #52c41a;
  box-shadow: 0 6px 16px rgba(82, 196, 26, 0.15);
}

.card-ribbon {
  position: absolute;
  top: 10px;
  right: -28px;
  background: linear-gradient(135deg, #52c41a, #73d13d);
  color: white;
  font-size: 11px;
  padding: 3px 30px;
  transform: rotate(45deg);
  font-weight: 500;
  box-shadow: 0 2px 4px rgba(82, 196, 26, 0.3);
}

.card-main {
  padding: 16px;
  display: flex;
  gap: 14px;
}

.card-left {
  flex-shrink: 0;
}

.avatar-wrapper {
  border: 2px solid #f0f0f0;
  border-radius: 50%;
  padding: 2px;
}

.card-right {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.card-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.resume-name {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-info-row {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.info-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #666;
  background: #f5f5f5;
  padding: 2px 8px;
  border-radius: 4px;
}

.info-tag .el-icon {
  font-size: 12px;
  color: #999;
}

.card-meta-row {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  color: #999;
}

.meta-item .el-icon {
  font-size: 12px;
}

.meta-item.warning {
  color: #faad14;
}

.card-actions {
  padding: 10px 16px;
  border-top: 1px solid #f5f5f5;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  background: #fafafa;
}

.add-card {
  border: 2px dashed #d9d9d9;
  background: #fafafa;
  cursor: pointer;
  min-height: 140px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.add-card:hover {
  border-color: var(--primary-color);
  background: #f0f7ff;
}

.add-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #999;
}

.add-card:hover .add-content {
  color: var(--primary-color);
}

.dynamic-item {
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 14px;
}

.item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  font-weight: 600;
  color: #333;
}

.resume-preview {
  padding: 30px 40px;
  background: white;
  max-height: calc(96vh - 100px);
  overflow-y: auto;
  font-size: 13px;
  line-height: 1.6;
}

.preview-header {
  text-align: center;
  padding-bottom: 12px;
  border-bottom: 2px solid var(--primary-color);
  margin-bottom: 16px;
}

.preview-header h2 {
  font-size: 22px;
  font-weight: 700;
  color: #333;
  margin: 0 0 8px 0;
}

.preview-contact {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  flex-wrap: wrap;
  font-size: 13px;
  color: #666;
}

.preview-contact span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.preview-section {
  margin-bottom: 14px;
}

.preview-section h3 {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
  padding-bottom: 4px;
  border-bottom: 1px solid #e8e8e8;
}

.preview-item {
  margin-bottom: 10px;
}

.preview-item:last-child {
  margin-bottom: 0;
}

.item-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 4px;
}

.item-title strong {
  font-size: 13px;
  color: #333;
}

.item-time {
  font-size: 12px;
  color: #999;
}

.preview-item p {
  margin: 4px 0 0 0;
  line-height: 1.5;
  color: #666;
  font-size: 12px;
}

.item-subtitle {
  font-size: 12px;
  color: #666;
  margin-bottom: 4px;
}

.item-detail {
  font-size: 12px;
  color: #888;
  line-height: 1.5;
  margin-top: 4px;
}

.item-desc {
  font-size: 12px;
  color: #666;
  line-height: 1.5;
  margin: 4px 0;
}

.item-tech {
  font-size: 12px;
  color: var(--primary-color);
  background: #f0f7ff;
  padding: 4px 8px;
  border-radius: 4px;
  display: inline-block;
  margin: 6px 0;
}

.item-achievements {
  font-size: 12px;
  color: #52c41a;
  margin-top: 4px;
  padding-left: 10px;
  border-left: 2px solid #52c41a;
}

.skills-content {
  font-size: 12px;
  line-height: 1.6;
  color: #666;
  white-space: pre-wrap;
}

.evaluation-content {
  font-size: 12px;
  line-height: 1.6;
  color: #666;
  white-space: pre-wrap;
}

@media (max-width: 1200px) {
  .resume-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    align-items: stretch;
    gap: 16px;
  }
  
  .page-header .el-button {
    width: 100%;
  }
  
  .card-actions {
    flex-direction: column;
  }
  
  .card-actions .el-button {
    width: 100%;
  }
}

.optimization-content {
  max-height: 600px;
  overflow-y: auto;
}

.advice-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.advice-item {
  padding: 14px;
  background: #f8f9fa;
  border-radius: 8px;
  border-left: 3px solid var(--primary-color);
}

.advice-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.advice-number {
  width: 28px;
  height: 28px;
  background: var(--primary-color);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 14px;
  flex-shrink: 0;
}

.advice-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.advice-content {
  color: #666;
  line-height: 1.8;
  margin-left: 40px;
  white-space: pre-wrap;
  font-size: 14px;
}

.is-loading {
  animation: rotating 2s linear infinite;
}

@keyframes rotating {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
