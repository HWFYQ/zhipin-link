<template>
  <div class="received-applications">
    <el-row :gutter="16" class="stats-cards">
      <el-col :xs="12" :sm="8" :md="4" :lg="4">
        <el-popover placement="bottom" :width="180" trigger="hover">
          <template #reference>
            <div class="mini-stat-card total-card">
              <div class="mini-stat-value">{{ total }}</div>
              <div class="mini-stat-label">总投递</div>
            </div>
          </template>
          <div class="popover-info"><p>收到的所有投递</p></div>
        </el-popover>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4" :lg="4">
        <el-popover placement="bottom" :width="180" trigger="hover">
          <template #reference>
            <div class="mini-stat-card pending-card">
              <div class="mini-stat-value">{{ statusCounts[0] || 0 }}</div>
              <div class="mini-stat-label">待查看</div>
            </div>
          </template>
          <div class="popover-info"><p>需要及时处理</p></div>
        </el-popover>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4" :lg="4">
        <el-popover placement="bottom" :width="180" trigger="hover">
          <template #reference>
            <div class="mini-stat-card screening-card">
              <div class="mini-stat-value">{{ statusCounts[2] || 0 }}</div>
              <div class="mini-stat-label">初选通过</div>
            </div>
          </template>
          <div class="popover-info"><p>通过初步筛选</p></div>
        </el-popover>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4" :lg="4">
        <el-popover placement="bottom" :width="180" trigger="hover">
          <template #reference>
            <div class="mini-stat-card interview-card">
              <div class="mini-stat-value">{{ statusCounts[3] || 0 }}</div>
              <div class="mini-stat-label">面试邀约</div>
            </div>
          </template>
          <div class="popover-info"><p>已发送面试邀请</p></div>
        </el-popover>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4" :lg="4">
        <el-popover placement="bottom" :width="180" trigger="hover">
          <template #reference>
            <div class="mini-stat-card hired-card">
              <div class="mini-stat-value">{{ statusCounts[4] || 0 }}</div>
              <div class="mini-stat-label">已录用</div>
            </div>
          </template>
          <div class="popover-info"><p>成功录用的候选人</p></div>
        </el-popover>
      </el-col>
      <el-col :xs="12" :sm="8" :md="4" :lg="4">
        <el-popover placement="bottom" :width="180" trigger="hover">
          <template #reference>
            <div class="mini-stat-card rejected-card">
              <div class="mini-stat-value">{{ statusCounts[5] || 0 }}</div>
              <div class="mini-stat-label">已拒绝</div>
            </div>
          </template>
          <div class="popover-info"><p>不符合要求的投递</p></div>
        </el-popover>
      </el-col>
    </el-row>

    <el-tabs v-model="activeStatus" @tab-change="handleStatusChange" class="status-tabs">
      <el-tab-pane 
        v-for="item in statusOptions" 
        :key="item.value" 
        :label="item.label" 
        :name="item.value"
      >
        <template #label>
          <span>{{ item.label }}</span>
          <el-badge 
            v-if="statusCounts[item.value] !== undefined" 
            :value="statusCounts[item.value]" 
            :max="99"
            class="status-badge"
          />
        </template>
      </el-tab-pane>
    </el-tabs>

    <div class="filter-bar">
      <div class="filter-left">
        <el-select 
          v-model="selectedJobId" 
          placeholder="筛选职位" 
          clearable 
          style="width: 200px"
          @change="handleJobChange"
        >
          <el-option 
            v-for="job in jobOptions" 
            :key="job.id" 
            :label="job.title" 
            :value="job.id" 
          />
        </el-select>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索求职者姓名"
          :prefix-icon="Search"
          clearable
          style="width: 250px"
          @input="handleSearch"
        />
        <el-button 
          type="warning" 
          :icon="MagicStick"
          @click="handleAiRecommend"
          :disabled="!selectedJobId"
        >
          AI推荐候选人
        </el-button>
      </div>
      <div class="filter-right" v-if="selectedRows.length > 0">
        <span class="selected-count">已选择 {{ selectedRows.length }} 项</span>
        <el-dropdown @command="handleBatchCommand">
          <el-button type="primary">
            批量操作<el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="viewed">标记为已查看</el-dropdown-item>
              <el-dropdown-item command="screening">初选通过</el-dropdown-item>
              <el-dropdown-item command="interview">面试邀约</el-dropdown-item>
              <el-dropdown-item command="accepted">已录用</el-dropdown-item>
              <el-dropdown-item command="rejected" divided>已拒绝</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <el-table
      :data="applicationList"
      v-loading="loading"
      class="application-table"
      size="small"
      stripe
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="50" />
      <el-table-column label="求职者" min-width="160">
        <template #default="{ row }">
          <div class="applicant-info">
            <el-avatar :src="formatAvatarUrl(row.applicantAvatar)" :size="40" />
            <div class="applicant-details">
              <div class="applicant-name">{{ row.applicantName }}</div>
              <div class="applicant-phone">{{ row.applicantPhone || '-' }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="jobTitle" label="应聘职位" min-width="140" show-overflow-tooltip />
      <el-table-column label="简历" min-width="130">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="handleViewResume(row.resumeId)">
            <el-icon><Document /></el-icon>
            {{ row.resumeName || '查看简历' }}
          </el-button>
        </template>
      </el-table-column>
      <el-table-column label="投递时间" width="100">
        <template #default="{ row }">
          <span>{{ formatDate(row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)" size="small">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="handleViewResume(row.resumeId)">
            查看简历
          </el-button>
          <el-dropdown @command="(cmd) => handleCommand(cmd, row)">
            <el-button text type="info" size="small">
              状态<el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="1" :disabled="row.status === 1">
                  标记已查看
                </el-dropdown-item>
                <el-dropdown-item command="2">初选通过</el-dropdown-item>
                <el-dropdown-item command="3">面试邀约</el-dropdown-item>
                <el-dropdown-item command="4" divided>已录用</el-dropdown-item>
                <el-dropdown-item command="5">已拒绝</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button 
            text 
            type="primary" 
            size="small"
            @click="handleCreateInterview(row)"
            v-if="row.status === 2 || row.status === 3"
          >
            安排面试
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :total="total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next, jumper"
      class="pagination"
      @size-change="fetchApplicationList"
      @current-change="fetchApplicationList"
    />

    <el-dialog
      v-model="showResumeDialog"
      title="简历详情"
      width="850px"
      :close-on-click-modal="false"
    >
      <div v-if="currentResume" class="resume-preview">
        <div class="resume-header">
          <div class="resume-basic">
            <h2 class="resume-name">{{ currentResume.name }}</h2>
            <div class="resume-contact">
              <span v-if="currentResume.phone">
                <el-icon><Phone /></el-icon> {{ currentResume.phone }}
              </span>
              <span v-if="currentResume.email">
                <el-icon><Message /></el-icon> {{ currentResume.email }}
              </span>
              <span v-if="currentResume.location">
                <el-icon><Location /></el-icon> {{ currentResume.location }}
              </span>
            </div>
            <div class="resume-info">
              <span v-if="currentResume.gender">{{ currentResume.gender }}</span>
              <span v-if="currentResume.birthDate">{{ formatBirthDate(currentResume.birthDate) }}</span>
              <span v-if="currentResume.jobIntention">期望职位：{{ currentResume.jobIntention }}</span>
            </div>
          </div>
        </div>

        <el-divider />

        <div v-if="currentResume.educationList?.length" class="resume-section">
          <h3 class="section-title">教育经历</h3>
          <div v-for="(edu, index) in currentResume.educationList" :key="index" class="section-item">
            <div class="item-header">
              <strong>{{ edu.school }}</strong>
              <span class="item-date">{{ edu.startDate }} - {{ edu.endDate }}</span>
            </div>
            <div class="item-content">
              {{ edu.major }} · {{ edu.degree }}
            </div>
          </div>
        </div>

        <el-divider />

        <div v-if="currentResume.workList?.length" class="resume-section">
          <h3 class="section-title">工作经历</h3>
          <div v-for="(work, index) in currentResume.workList" :key="index" class="section-item">
            <div class="item-header">
              <strong>{{ work.company }} - {{ work.position }}</strong>
              <span class="item-date">{{ work.startDate }} - {{ work.endDate }}</span>
            </div>
            <div class="item-content">{{ work.description }}</div>
          </div>
        </div>

        <el-divider />

        <div v-if="currentResume.projectList?.length" class="resume-section">
          <h3 class="section-title">项目经历</h3>
          <div v-for="(project, index) in currentResume.projectList" :key="index" class="section-item">
            <div class="item-header">
              <strong>{{ project.projectName }} - {{ project.role }}</strong>
              <span class="item-date">{{ project.startDate }} - {{ project.endDate }}</span>
            </div>
            <div class="item-content">{{ project.description }}</div>
          </div>
        </div>

        <el-divider />

        <div v-if="currentResume.skills" class="resume-section">
          <h3 class="section-title">专业技能</h3>
          <div class="section-content">{{ currentResume.skills }}</div>
        </div>

        <el-divider />

        <div v-if="currentResume.selfEvaluation" class="resume-section">
          <h3 class="section-title">自我评价</h3>
          <div class="section-content">{{ currentResume.selfEvaluation }}</div>
        </div>
      </div>
    </el-dialog>

    <el-dialog
      v-model="showInterviewDialog"
      title="安排面试"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="interviewFormRef"
        :model="interviewForm" 
        :rules="interviewRules"
        label-width="100px"
      >
        <el-form-item label="面试时间" prop="interviewTime">
          <el-date-picker
            v-model="interviewForm.interviewTime"
            type="datetime"
            placeholder="选择面试时间"
            style="width: 100%"
            :disabled-date="disabledDate"
          />
        </el-form-item>

        <el-form-item label="面试方式" prop="interviewType">
          <el-radio-group v-model="interviewForm.interviewType">
            <el-radio value="onsite">现场面试</el-radio>
            <el-radio value="video">视频面试</el-radio>
            <el-radio value="phone">电话面试</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="面试地点" prop="interviewLocation" v-if="interviewForm.interviewType === 'onsite'">
          <el-input v-model="interviewForm.interviewLocation" placeholder="请输入面试地点" />
        </el-form-item>

        <el-form-item label="联系人" prop="contactPerson">
          <el-input v-model="interviewForm.contactPerson" placeholder="请输入联系人" />
        </el-form-item>

        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="interviewForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>

        <el-form-item label="面试说明">
          <el-input 
            v-model="interviewForm.remark" 
            type="textarea" 
            :rows="4"
            placeholder="请输入面试说明"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showInterviewDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSaveInterview" :loading="savingInterview">
          确定
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showRecommendDialog"
      title="AI候选人推荐"
      width="800px"
      :close-on-click-modal="false"
    >
      <div v-loading="recommending" class="recommend-content">
        <el-alert
          v-if="recommending"
          title="AI正在分析候选人..."
          type="info"
          :closable="false"
          style="margin-bottom: 20px;"
        >
          <template #default>
            <div style="display: flex; align-items: center; gap: 8px;">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>根据职位要求，AI正在推荐最匹配的候选人，通常需要10-30秒...</span>
            </div>
          </template>
        </el-alert>

        <div v-if="recommendedCandidates.length > 0 && !recommending" class="candidates-list">
          <div 
            v-for="(candidate, index) in recommendedCandidates" 
            :key="index"
            class="candidate-card"
          >
            <div class="candidate-header">
              <div class="candidate-rank">TOP {{ index + 1 }}</div>
              <div class="candidate-basic">
                <el-avatar :src="formatAvatarUrl(candidate.avatar)" :size="50" />
                <div class="candidate-info">
                  <div class="candidate-name">{{ candidate.name }}</div>
                  <div class="candidate-title">{{ candidate.position || '求职者' }}</div>
                </div>
              </div>
              <div class="match-score">
                <el-progress 
                  type="circle" 
                  :percentage="candidate.matchScore" 
                  :width="60"
                  :color="getMatchColor(candidate.matchScore)"
                />
                <div class="score-label">匹配度</div>
              </div>
            </div>
            
            <div class="candidate-body">
              <div class="info-section">
                <h4>基本信息</h4>
                <div class="info-grid">
                  <div class="info-item">
                    <span class="label">工作经验：</span>
                    <span>{{ candidate.experience || '-' }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">教育背景：</span>
                    <span>{{ candidate.education || '-' }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">期望薪资：</span>
                    <span>{{ candidate.expectedSalary || '-' }}</span>
                  </div>
                </div>
              </div>
              
              <div class="info-section">
                <h4>匹配优势</h4>
                <ul class="advantage-list">
                  <li v-for="(adv, idx) in candidate.advantages" :key="idx">
                    <el-icon color="#409eff"><CircleCheck /></el-icon>
                    <span>{{ adv }}</span>
                  </li>
                </ul>
              </div>
              
              <div class="info-section" v-if="candidate.suggestions && candidate.suggestions.length > 0">
                <h4>注意事项</h4>
                <ul class="suggestion-list">
                  <li v-for="(sug, idx) in candidate.suggestions" :key="idx">
                    <el-icon color="#e6a23c"><Warning /></el-icon>
                    <span>{{ sug }}</span>
                  </li>
                </ul>
              </div>
            </div>
            
            <div class="candidate-footer">
              <el-button size="small" @click="handleViewCandidateResume(candidate.resumeId)">
                查看简历
              </el-button>
              <el-button type="primary" size="small" @click="handleContactCandidate(candidate)">
                联系候选人
              </el-button>
            </div>
          </div>
        </div>

        <el-empty
          v-if="recommendedCandidates.length === 0 && !recommending"
          description="暂无推荐候选人"
        />
      </div>
      
      <template #footer>
        <el-button @click="showRecommendDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Search,
  ArrowDown,
  Calendar,
  Phone,
  Message,
  Location,
  MagicStick,
  Loading,
  CircleCheck,
  Warning,
  Document
} from '@element-plus/icons-vue'
import { 
  getReceivedApplicationsApi,
  updateApplicationStatusApi
} from '@/api/application'
import { viewResumeByIdApi } from '@/api/resume'
import { getMyJobPageApi } from '@/api/job'
import { createInterviewApi } from '@/api/interview'
import { recommendCandidatesApi } from '@/api/smartAi'
import { useUserStore } from '@/stores/user'
import { formatAvatarUrl } from '@/utils/url'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const savingInterview = ref(false)
const applicationList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const activeStatus = ref('all')
const selectedJobId = ref(null)
const jobOptions = ref([])
const selectedRows = ref([])
const showResumeDialog = ref(false)
const currentResume = ref(null)
const showInterviewDialog = ref(false)
const currentApplication = ref(null)
const interviewFormRef = ref(null)
const showRecommendDialog = ref(false)
const recommending = ref(false)
const recommendedCandidates = ref([])

const statusOptions = [
  { label: '全部', value: 'all' },
  { label: '待查看', value: 0 },
  { label: '已查看', value: 1 },
  { label: '初选通过', value: 2 },
  { label: '面试邀约', value: 3 },
  { label: '已录用', value: 4 },
  { label: '已拒绝', value: 5 }
]

const statusCounts = computed(() => {
  const counts = { 
    all: total.value, 
    0: 0, 
    1: 0, 
    2: 0, 
    3: 0, 
    4: 0, 
    5: 0 
  }
  applicationList.value.forEach(app => {
    if (counts[app.status] !== undefined) {
      counts[app.status]++
    }
  })
  return counts
})

const interviewForm = reactive({
  applicationId: null,
  jobseekerId: null,
  jobId: null,
  interviewTime: null,
  interviewType: 'onsite',
  interviewLocation: '',
  contactPerson: '',
  contactPhone: '',
  remark: ''
})

const interviewRules = {
  interviewTime: [
    { required: true, message: '请选择面试时间', trigger: 'change' }
  ],
  interviewType: [
    { required: true, message: '请选择面试方式', trigger: 'change' }
  ],
  interviewLocation: [
    { required: true, message: '请输入面试地点', trigger: 'blur' },
  ],
  contactPerson: [
    { required: true, message: '请输入联系人', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ]
}

// 最终修复版：直接传递本地时间，不做UTC转换
const formatDateTimeForBackend = (dateStr) => {
  if (!dateStr) return null;
  
  // 如果是 Date 对象直接使用，否则创建 Date 对象
  const date = typeof dateStr === 'object' ? dateStr : new Date(dateStr);
  
  // 关键：获取本地时间（东八区），而非UTC时间
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  const hours = String(date.getHours()).padStart(2, '0');
  const minutes = String(date.getMinutes()).padStart(2, '0');
  const seconds = String(date.getSeconds()).padStart(2, '0');
  
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
}

const fetchJobOptions = async () => {
  try {
    const res = await getMyJobPageApi({
      page: 1,
      pageSize: 100
    })
    if (res.code === '200' || res.code === 200 || res.success) {
      jobOptions.value = res.data.records || []
    }
  } catch (error) {
    console.error('获取职位列表失败:', error)
  }
}

const fetchApplicationList = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value,
      keyword: searchKeyword.value
    }
    
    if (activeStatus.value !== 'all') {
      params.status = activeStatus.value
    }
    
    if (selectedJobId.value) {
      params.jobId = selectedJobId.value
    }
    
    const res = await getReceivedApplicationsApi(params)
    if (res.code === '200' || res.code === 200 || res.success) {
      applicationList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取投递列表失败:', error)
    ElMessage.error('获取投递列表失败')
  } finally {
    loading.value = false
  }
}

const handleStatusChange = () => {
  currentPage.value = 1
  fetchApplicationList()
}

const handleJobChange = () => {
  currentPage.value = 1
  fetchApplicationList()
}

const handleSearch = () => {
  currentPage.value = 1
  fetchApplicationList()
}

const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

const handleCommand = async (command, row) => {
  updateStatus([row.id], parseInt(command))
}

const handleBatchCommand = (command) => {
  const ids = selectedRows.value.map(row => row.id)
  updateStatus(ids, command)
}

const updateStatus = async (ids, status) => {
  // 确保ids不为空
  if (!ids || ids.length === 0) {
    ElMessage.warning('请选择要更新的投递记录')
    return
  }
  
  // 状态文本映射
  const statusTexts = {
    0: '待查看',
    1: '已查看',
    2: '初选通过',
    3: '面试邀约',
    4: '已录用',
    5: '已拒绝',
    'viewed': '已查看',
    'screening': '初选通过',
    'interview': '面试邀约',
    'accepted': '已录用',
    'rejected': '已拒绝'
  }
  
  // 状态值映射
  const statusMap = {
    'viewed': 1,
    'screening': 2,
    'interview': 3,
    'accepted': 4,
    'rejected': 5
  }
  
  // 如果状态是字符串命令，转换为数字
  const numericStatus = typeof status === 'string' && statusMap[status] !== undefined ? 
    statusMap[status] : parseInt(status)
  
  // 确认对话框
  ElMessageBox.confirm(
    `确定要将投递状态修改为"${statusTexts[status] || statusTexts[numericStatus]}"吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      // 确保每个请求都包含正确的applicationId和status参数
      const promises = ids.map(id => {
        console.log('更新投递状态:', { applicationId: id, status: numericStatus })
        return updateApplicationStatusApi({ 
          applicationId: id, // 使用正确的参数名applicationId
          status: numericStatus // 使用转换后的数字状态
        })
      })
      
      await Promise.all(promises)
      ElMessage.success('状态修改成功')
      selectedRows.value = []
      fetchApplicationList()
    } catch (error) {
      console.error('修改投递状态失败:', error)
      ElMessage.error('状态修改失败: ' + (error.message || '未知错误'))
    }
  }).catch(() => {})
}

const handleViewResume = async (resumeId) => {
  if (!resumeId) {
    ElMessage.warning('该求职者未提交简历')
    return
  }
  try {
    const res = await viewResumeByIdApi(resumeId)
    if (res.code === '200' || res.code === 200 || res.success) {
      const resume = res.data
      try {
        resume.educationList = resume.educationExperience ? JSON.parse(resume.educationExperience) : []
      } catch (e) { resume.educationList = [] }
      try {
        resume.workList = resume.workExperience ? JSON.parse(resume.workExperience) : []
      } catch (e) { resume.workList = [] }
      try {
        resume.projectList = resume.projectExperience ? JSON.parse(resume.projectExperience) : []
      } catch (e) { resume.projectList = [] }
      currentResume.value = resume
      showResumeDialog.value = true
    } else {
      ElMessage.error(res.message || '获取简历详情失败')
    }
  } catch (error) {
    console.error('获取简历详情失败:', error)
    ElMessage.error('获取简历详情失败')
  }
}

const handleCreateInterview = (row) => {
  currentApplication.value = row
  Object.assign(interviewForm, {
    applicationId: row.id,
    jobseekerId: row.jobseekerId,
    jobId: row.jobId,
    interviewTime: null,
    interviewType: 'onsite',
    interviewLocation: '',
    contactPerson: '',
    contactPhone: '',
    remark: ''
  })
  showInterviewDialog.value = true
}

const handleSaveInterview = async () => {
  if (!interviewFormRef.value) return
  
  await interviewFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    savingInterview.value = true
    try {
      const data = { ...interviewForm }
      
      // 使用修复后的日期格式化函数
      data.interviewTime = formatDateTimeForBackend(data.interviewTime);
      
      const res = await createInterviewApi(data)
      
      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success('面试安排成功')
        showInterviewDialog.value = false
        fetchApplicationList()
      } else {
        ElMessage.error(res.message || '面试安排失败')
      }
    } catch (error) {
      console.error('安排面试失败:', error)
      ElMessage.error('面试安排失败')
    } finally {
      savingInterview.value = false
    }
  })
}

const handleAiRecommend = async () => {
  if (!selectedJobId.value) {
    ElMessage.warning('请先选择职位')
    return
  }
  
  showRecommendDialog.value = true
  recommending.value = true
  recommendedCandidates.value = []
  
  try {
    const res = await recommendCandidatesApi(selectedJobId.value)
    if (res.success && res.data && res.data.status === 1) {
      const content = res.data.content
      recommendedCandidates.value = parseRecommendContent(content)
      ElMessage.success('AI推荐完成')
    } else {
      ElMessage.error(res.data?.message || 'AI推荐失败')
    }
  } catch (error) {
    console.error('AI推荐失败:', error)
    ElMessage.error('AI服务暂时不可用')
  } finally {
    recommending.value = false
  }
}

const parseRecommendContent = (content) => {
  try {
    if (typeof content === 'string') {
      // 处理markdown格式的JSON，提取```json和```之间的内容
      let jsonContent = content
      if (content.includes('```json')) {
        const start = content.indexOf('```json') + 7
        const end = content.lastIndexOf('```')
        if (start > 6 && end > start) {
          jsonContent = content.substring(start, end).trim()
        }
      }
      
      const parsed = JSON.parse(jsonContent)
      if (Array.isArray(parsed)) {
        return parsed
      }
    }
    return []
  } catch (error) {
    console.error('解析AI推荐内容失败:', error)
    return []
  }
}

const getMatchColor = (score) => {
  if (score >= 80) return '#409eff'
  if (score >= 60) return '#e6a23c'
  return '#f56c6c'
}

const handleViewCandidateResume = (resumeId) => {
  router.push(`/common/resume-detail/${resumeId}`)
}

const handleContactCandidate = (candidate) => {
  ElMessage.info(`联系候选人：${candidate.name}`)
  showRecommendDialog.value = false
}

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

const getStatusType = (status) => {
  const types = {
    0: 'info',
    1: '',
    2: 'warning',
    3: 'warning',
    4: 'primary',
    5: 'danger'
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    0: '待查看',
    1: '已查看',
    2: '初选通过',
    3: '面试邀约',
    4: '已录用',
    5: '已拒绝'
  }
  return texts[status] || '未知'
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${month}-${day} ${hours}:${minutes}`
}

const formatBirthDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const age = new Date().getFullYear() - date.getFullYear()
  return `${age}岁`
}

onMounted(() => {
  fetchJobOptions()
  fetchApplicationList()
})
</script>

<style scoped>
.received-applications {
  padding: 0;
}

.stats-cards {
  margin-bottom: 16px;
}

.mini-stat-card {
  border-radius: 8px;
  padding: 12px 10px;
  text-align: center;
  color: #fff;
  transition: all 0.3s ease;
  cursor: pointer;
}

.mini-stat-card:hover {
  transform: translateY(-2px);
}

.mini-stat-card.total-card {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  box-shadow: 0 2px 6px rgba(255, 106, 0, 0.3);
}

.mini-stat-card.pending-card {
  background: linear-gradient(135deg, #e6a23c 0%, #f5c563 100%);
  box-shadow: 0 2px 6px rgba(230, 162, 60, 0.3);
}

.mini-stat-card.screening-card {
  background: linear-gradient(135deg, var(--primary-color) 0%, #ffb580 100%);
  box-shadow: 0 2px 6px rgba(255, 106, 0, 0.3);
}

.mini-stat-card.interview-card {
  background: linear-gradient(135deg, var(--primary-color) 0%, #ffb580 100%);
  box-shadow: 0 2px 6px rgba(255, 106, 0, 0.3);
}

.mini-stat-card.hired-card {
  background: linear-gradient(135deg, #337ecc 0%, var(--primary-color) 100%);
  box-shadow: 0 2px 6px rgba(51, 126, 204, 0.3);
}

.mini-stat-card.rejected-card {
  background: linear-gradient(135deg, #909399 0%, #b3b8bd 100%);
  box-shadow: 0 2px 6px rgba(144, 147, 153, 0.3);
}

.mini-stat-value {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 2px;
}

.mini-stat-label {
  font-size: 11px;
  opacity: 0.9;
}

.popover-info p {
  margin: 4px 0;
  font-size: 13px;
  color: #606266;
}

.status-tabs {
  margin-bottom: 16px;
  background: #fff;
  padding: 12px 16px 0;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.status-tabs :deep(.el-tabs__item) {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-badge {
  margin-left: 4px;
}

.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  gap: 16px;
}

.filter-left {
  display: flex;
  gap: 12px;
  flex: 1;
}

.filter-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.selected-count {
  font-size: 14px;
  color: #666;
}

.application-table {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.application-table :deep(.el-table__header) {
  background: #f5f7fa;
}

.application-table :deep(.el-table__header th) {
  font-weight: 600;
  color: #606266;
}

.application-table :deep(.el-table__row) {
  transition: all 0.2s ease;
}

.application-table :deep(.el-table__row:hover) {
  background: #ecf5ff;
}

.applicant-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.applicant-details {
  flex: 1;
}

.applicant-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}

.applicant-phone {
  font-size: 12px;
  color: #999;
}

.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
  background: #fff;
  padding: 12px 16px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.resume-preview {
  padding: 20px;
  background: #fff;
  max-height: 70vh;
  overflow-y: auto;
}

.resume-header {
  margin-bottom: 20px;
}

.resume-name {
  font-size: 24px;
  font-weight: 700;
  color: #333;
  margin: 0 0 12px 0;
}

.resume-contact {
  display: flex;
  gap: 20px;
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.resume-contact span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.resume-info {
  display: flex;
  gap: 16px;
  font-size: 14px;
  color: #999;
}

.resume-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin: 0 0 12px 0;
  padding-bottom: 6px;
  border-bottom: 2px solid var(--primary-color);
}

.section-item {
  margin-bottom: 16px;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.item-header strong {
  font-size: 14px;
  color: #333;
}

.item-date {
  font-size: 13px;
  color: #999;
}

.item-content {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  white-space: pre-line;
}

.section-content {
  font-size: 14px;
  color: #666;
  line-height: 1.8;
  white-space: pre-line;
}

@media (max-width: 768px) {
  .filter-bar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .filter-left {
    flex-direction: column;
  }
  
  .filter-left .el-select,
  .filter-left .el-input {
    width: 100% !important;
  }
}

.recommend-content {
  min-height: 300px;
}

.candidates-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.candidate-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 20px;
  background: #fff;
  transition: all 0.3s;
}

.candidate-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.candidate-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
}

.candidate-rank {
  font-size: 20px;
  font-weight: bold;
  color: var(--primary-color);
  min-width: 60px;
}

.candidate-basic {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.candidate-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.candidate-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.candidate-title {
  font-size: 14px;
  color: #909399;
}

.match-score {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.score-label {
  font-size: 12px;
  color: #606266;
}

.candidate-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 16px;
}

.info-section h4 {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.info-item {
  font-size: 14px;
  color: #606266;
}

.info-item .label {
  color: #909399;
}

.advantage-list,
.suggestion-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.advantage-list li,
.suggestion-list li {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.advantage-list li .el-icon,
.suggestion-list li .el-icon {
  margin-top: 2px;
  flex-shrink: 0;
}

.candidate-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}
</style>