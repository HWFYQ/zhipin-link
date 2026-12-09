<template>
  <div class="interview-management">
    <el-row :gutter="16" class="stats-cards">
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <el-popover placement="bottom" :width="200" trigger="hover">
          <template #reference>
            <div class="mini-stat-card total-card">
              <div class="mini-stat-value">{{ total }}</div>
              <div class="mini-stat-label">总面试数</div>
            </div>
          </template>
          <div class="popover-info">
            <p>所有面试记录总数</p>
          </div>
        </el-popover>
      </el-col>
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <el-popover placement="bottom" :width="200" trigger="hover">
          <template #reference>
            <div class="mini-stat-card pending-card">
              <div class="mini-stat-value">{{ statusCounts[0] || 0 }}</div>
              <div class="mini-stat-label">待确认</div>
            </div>
          </template>
          <div class="popover-info">
            <p>等待候选人确认的面试</p>
          </div>
        </el-popover>
      </el-col>
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <el-popover placement="bottom" :width="200" trigger="hover">
          <template #reference>
            <div class="mini-stat-card confirmed-card">
              <div class="mini-stat-value">{{ statusCounts[1] || 0 }}</div>
              <div class="mini-stat-label">已确认</div>
            </div>
          </template>
          <div class="popover-info">
            <p>候选人已确认的面试</p>
          </div>
        </el-popover>
      </el-col>
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <el-popover placement="bottom" :width="200" trigger="hover">
          <template #reference>
            <div class="mini-stat-card completed-card">
              <div class="mini-stat-value">{{ statusCounts[2] || 0 }}</div>
              <div class="mini-stat-label">已完成</div>
            </div>
          </template>
          <div class="popover-info">
            <p>已完成的面试</p>
          </div>
        </el-popover>
      </el-col>
    </el-row>

    <div class="top-bar">
      <el-button type="primary" :icon="Plus" @click="handleCreate">
        创建面试
      </el-button>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索求职者姓名"
        :prefix-icon="Search"
        clearable
        class="search-input"
        @input="handleSearch"
      />
    </div>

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

    <el-table
      :data="interviewList"
      v-loading="loading"
      class="interview-table"
      size="small"
      stripe
    >
      <el-table-column label="求职者" min-width="140">
        <template #default="{ row }">
          <div class="applicant-info">
            <el-avatar :src="formatAvatarUrl(row.jobseekerAvatar)" :size="40" />
            <span class="applicant-name">{{ row.jobseekerName }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="jobTitle" label="应聘职位" min-width="140" show-overflow-tooltip />
      <el-table-column label="面试时间" width="150">
        <template #default="{ row }">
          <div class="interview-time">
            <div>{{ formatDateTime(row.interviewTime) }}</div>
            <div class="time-weekday">{{ getWeekday(row.interviewTime) }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="面试方式" width="90">
        <template #default="{ row }">
          <el-tag size="small">{{ getInterviewTypeText(row.interviewType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="interviewLocation" label="面试地点/方式" min-width="130" show-overflow-tooltip />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)" size="small">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="handleViewDetail(row)">
            详情
          </el-button>
          <el-button 
            text 
            type="warning" 
            size="small"
            @click="handleAiGenerateQuestions(row)"
          >
            AI问题
          </el-button>
          <el-button 
            text 
            type="primary" 
            size="small"
            @click="handleEdit(row)"
            v-if="row.status === 0 || row.status === 1"
          >
            编辑
          </el-button>
          <el-popconfirm
            title="确定取消该面试吗？"
            @confirm="handleCancel(row.id)"
            v-if="row.status === 0 || row.status === 1"
          >
            <template #reference>
              <el-button text type="danger" size="small">取消</el-button>
            </template>
          </el-popconfirm>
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
      @size-change="fetchInterviewList"
      @current-change="fetchInterviewList"
    />

    <el-dialog
      v-model="showEditDialog"
      :title="isCreate ? '创建面试' : '编辑面试'"
      width="700px"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="formRef"
        :model="editForm" 
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="选择投递" prop="applicationId" v-if="isCreate">
          <el-select 
            v-model="editForm.applicationId" 
            placeholder="请选择投递记录" 
            style="width: 100%"
            @change="handleApplicationChange"
            filterable
          >
            <el-option 
              v-for="app in applicationOptions" 
              :key="app.id" 
              :label="`${app.applicantName} - ${app.jobTitle}`" 
              :value="app.id" 
            />
          </el-select>
          <div class="form-tip">只显示初选通过和面试邀约状态的投递</div>
        </el-form-item>

        <el-form-item label="求职者" v-if="!isCreate">
          <el-input :value="editForm.jobseekerName" disabled />
        </el-form-item>

        <el-form-item label="应聘职位" v-if="!isCreate">
          <el-input :value="editForm.jobTitle" disabled />
        </el-form-item>

        <el-form-item label="面试时间" prop="interviewTime">
          <el-date-picker
            v-model="editForm.interviewTime"
            type="datetime"
            placeholder="选择面试时间"
            style="width: 100%"
            :disabled-date="disabledDate"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>

        <el-form-item label="面试方式" prop="interviewType">
          <el-radio-group v-model="editForm.interviewType">
            <el-radio value="onsite">现场面试</el-radio>
            <el-radio value="video">视频面试</el-radio>
            <el-radio value="phone">电话面试</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item 
          :label="editForm.interviewType === 'onsite' ? '面试地点' : '面试方式'" 
          prop="interviewLocation"
        >
          <el-input 
            v-model="editForm.interviewLocation" 
            :placeholder="editForm.interviewType === 'onsite' ? '请输入面试地点' : '请输入视频/电话面试方式'"
          />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactPerson">
              <el-input v-model="editForm.contactPerson" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="editForm.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="面试说明">
          <el-input 
            v-model="editForm.remark" 
            type="textarea" 
            :rows="4"
            placeholder="请输入面试说明"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">
          保存
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showDetailDialog"
      title="面试详情"
      width="650px"
    >
      <div v-if="currentInterview" class="interview-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="求职者">
            <div class="applicant-info">
              <el-avatar :src="formatAvatarUrl(currentInterview.jobseekerAvatar)" size="small" />
              <span>{{ currentInterview.jobseekerName }}</span>
            </div>
          </el-descriptions-item>
          <el-descriptions-item label="应聘职位">
            {{ currentInterview.jobTitle }}
          </el-descriptions-item>
          <el-descriptions-item label="面试时间" :span="2">
            {{ formatDateTime(currentInterview.interviewTime) }} {{ getWeekday(currentInterview.interviewTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="面试方式">
            {{ getInterviewTypeText(currentInterview.interviewType) }}
          </el-descriptions-item>
          <el-descriptions-item label="面试地点/方式">
            {{ currentInterview.interviewLocation }}
          </el-descriptions-item>
          <el-descriptions-item label="联系人">
            {{ currentInterview.contactPerson }}
          </el-descriptions-item>
          <el-descriptions-item label="联系电话">
            {{ currentInterview.contactPhone }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(currentInterview.status)">
              {{ getStatusText(currentInterview.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDateTime(currentInterview.createTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="面试说明" :span="2">
            {{ currentInterview.remark || '无' }}
          </el-descriptions-item>
          <el-descriptions-item 
            label="取消原因" 
            :span="2" 
            v-if="currentInterview.status === 'cancelled'"
          >
            {{ currentInterview.cancelReason || '未提供' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <el-dialog
      v-model="showQuestionsDialog"
      title="AI面试问题生成"
      width="700px"
      :close-on-click-modal="false"
    >
      <div v-loading="generating" class="questions-content">
        <el-alert
          v-if="generating"
          title="AI正在生成面试问题..."
          type="info"
          :closable="false"
          style="margin-bottom: 20px;"
        >
          <template #default>
            <div style="display: flex; align-items: center; gap: 8px;">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>根据职位和候选人信息，AI正在生成面试问题，通常需要10-30秒...</span>
            </div>
          </template>
        </el-alert>

        <div v-if="generatedQuestions.length > 0 && !generating" class="questions-list">
          <div 
            v-for="(category, index) in generatedQuestions" 
            :key="index"
            class="question-category"
          >
            <div class="category-header">
              <el-icon :color="getCategoryColor(category.type)">
                <component :is="getCategoryIcon(category.type)" />
              </el-icon>
              <h4>{{ category.title }}</h4>
              <el-tag size="small" :type="getCategoryTagType(category.type)">
                {{ category.questions.length }}题
              </el-tag>
            </div>
            
            <div class="questions-items">
              <div 
                v-for="(question, qIndex) in category.questions" 
                :key="qIndex"
                class="question-item"
              >
                <div class="question-number">Q{{ qIndex + 1 }}</div>
                <div class="question-content">
                  <div class="question-text">{{ question.question }}</div>
                  <div class="question-tip" v-if="question.tip">
                    <el-icon><InfoFilled /></el-icon>
                    <span>{{ question.tip }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <el-empty
          v-if="generatedQuestions.length === 0 && !generating"
          description="暂无生成的面试问题"
        />
      </div>
      
      <template #footer>
        <el-button @click="showQuestionsDialog = false">关闭</el-button>
        <el-button type="primary" @click="handleCopyQuestions" v-if="generatedQuestions.length > 0 && !generating">
          复制问题
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { 
  Plus, 
  Edit, 
  View,
  Search,
  Close,
  Loading,
  InfoFilled,
  Document,
  ChatDotRound,
  TrendCharts
} from '@element-plus/icons-vue'
import { 
  getRecruiterInterviewsApi,
  createInterviewApi,
  updateInterviewApi,
  cancelInterviewApi
} from '@/api/interview'
import { getReceivedApplicationsApi } from '@/api/application'
import { generateInterviewQuestionsApi } from '@/api/smartAi'
import { useUserStore } from '@/stores/user'
import { formatAvatarUrl } from '@/utils/url'

const userStore = useUserStore()
const router = useRouter()

const loading = ref(false)
const saving = ref(false)
const interviewList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const activeStatus = ref('all')
const showEditDialog = ref(false)
const showDetailDialog = ref(false)
const isCreate = ref(false)
const formRef = ref(null)
const currentInterview = ref(null)
const applicationOptions = ref([])
const showQuestionsDialog = ref(false)
const generating = ref(false)
const generatedQuestions = ref([])
const currentInterviewForQuestions = ref(null)

const statusOptions = [
  { label: '全部', value: 'all' },
  { label: '待确认', value: 0 },
  { label: '已确认', value: 1 },
  { label: '已完成', value: 2 },
  { label: '已取消', value: 3 }
]

const statusCounts = computed(() => {
  const counts = { 
    all: total.value, 
    0: 0, 
    1: 0, 
    2: 0, 
    3: 0 
  }
  interviewList.value.forEach(interview => {
    if (counts[interview.status] !== undefined) {
      counts[interview.status]++
    }
  })
  return counts
})

const editForm = reactive({
  id: null,
  applicationId: null,
  jobseekerId: null,
  jobId: null,
  jobseekerName: '',
  jobTitle: '',
  interviewTime: null,
  interviewType: 'onsite',
  interviewLocation: '',
  contactPerson: '',
  contactPhone: '',
  remark: ''
})

const formRules = {
  applicationId: [
    { required: true, message: '请选择投递记录', trigger: 'change' }
  ],
  interviewTime: [
    { required: true, message: '请选择面试时间', trigger: 'change' }
  ],
  interviewType: [
    { required: true, message: '请选择面试方式', trigger: 'change' }
  ],
  interviewLocation: [
    { required: true, message: '请输入面试地点/方式', trigger: 'blur' }
  ],
  contactPerson: [
    { required: true, message: '请输入联系人', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ]
}

const fetchApplicationOptions = async () => {
  try {
    // 获取初选通过(status=2)和面试邀约(status=3)状态的投递
    const [res2, res3] = await Promise.all([
      getReceivedApplicationsApi({ page: 1, pageSize: 100, status: 2 }),
      getReceivedApplicationsApi({ page: 1, pageSize: 100, status: 3 })
    ])
    
    const apps2 = (res2.code === '200' || res2.code === 200 || res2.success) ? (res2.data.records || []) : []
    const apps3 = (res3.code === '200' || res3.code === 200 || res3.success) ? (res3.data.records || []) : []
    
    applicationOptions.value = [...apps2, ...apps3]
  } catch (error) {
    console.error('获取投递列表失败:', error)
  }
}

const fetchInterviewList = async () => {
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
    
    const res = await getRecruiterInterviewsApi(params)
    if (res.code === '200' || res.code === 200 || res.success) {
      console.log('面试列表数据:', res.data.records)
      // 确保每个面试记录都有正确的求职者信息
      interviewList.value = (res.data.records || []).map(item => ({
        ...item,
        // 确保applicantName映射到jobseekerName
        jobseekerName: item.applicantName || item.jobseekerName || '未知求职者',
        // 设置默认头像
        jobseekerAvatar: item.jobseekerAvatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
      }))
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取面试列表失败:', error)
    ElMessage.error('获取面试列表失败')
  } finally {
    loading.value = false
  }
}

const handleStatusChange = () => {
  currentPage.value = 1
  fetchInterviewList()
}

const handleSearch = () => {
  currentPage.value = 1
  fetchInterviewList()
}

const handleCreate = async () => {
  await fetchApplicationOptions()
  if (applicationOptions.value.length === 0) {
    ElMessage.warning('暂无可安排面试的投递记录')
    return
  }
  
  isCreate.value = true
  Object.assign(editForm, {
    id: null,
    applicationId: null,
    jobseekerId: null,
    jobId: null,
    jobseekerName: '',
    jobTitle: '',
    interviewTime: null,
    interviewType: 'onsite',
    interviewLocation: '',
    contactPerson: '',
    contactPhone: '',
    remark: ''
  })
  showEditDialog.value = true
}

const handleEdit = (row) => {
  isCreate.value = false
  Object.assign(editForm, {
    id: row.id,
    applicationId: row.applicationId,
    jobseekerId: row.jobseekerId,
    jobId: row.jobId,
    jobseekerName: row.jobseekerName,
    jobTitle: row.jobTitle,
    interviewTime: row.interviewTime,
    interviewType: row.interviewType,
    interviewLocation: row.interviewLocation,
    contactPerson: row.contactPerson,
    contactPhone: row.contactPhone,
    remark: row.remark || ''
  })
  showEditDialog.value = true
}

const handleApplicationChange = (appId) => {
  const app = applicationOptions.value.find(a => a.id === appId)
  if (app) {
    editForm.jobseekerId = app.jobseekerId
    editForm.jobId = app.jobId
  }
}

const handleSave = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    saving.value = true
    try {
      const data = { ...editForm }
      const res = isCreate.value 
        ? await createInterviewApi(data)
        : await updateInterviewApi(data)
      
      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success(isCreate.value ? '创建成功' : '更新成功')
        showEditDialog.value = false
        fetchInterviewList()
      } else {
        ElMessage.error(res.message || '保存失败')
      }
    } catch (error) {
      console.error('保存面试失败:', error)
      ElMessage.error('保存失败')
    } finally {
      saving.value = false
    }
  })
}

const handleCancel = (id) => {
  ElMessageBox.prompt('请输入取消原因', '取消面试', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputType: 'textarea',
    inputValidator: (value) => {
      if (!value || value.trim() === '') {
        return '请输入取消原因'
      }
      return true
    }
  }).then(async ({ value }) => {
    try {
      const res = await cancelInterviewApi({
        interviewId: id,
        cancelReason: value
      })
      
      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success('取消成功')
        fetchInterviewList()
      } else {
        ElMessage.error(res.message || '取消失败')
      }
    } catch (error) {
      console.error('取消面试失败:', error)
      ElMessage.error('取消失败')
    }
  }).catch(() => {})
}

const handleAiGenerateQuestions = async (interview) => {
  currentInterviewForQuestions.value = interview
  showQuestionsDialog.value = true
  generating.value = true
  generatedQuestions.value = []
  
  try {
    const res = await generateInterviewQuestionsApi(interview.jobId)
    if (res.success && res.data && res.data.status === 1) {
      const content = res.data.content
      generatedQuestions.value = parseQuestionsContent(content)
      ElMessage.success('AI问题生成成功')
    } else {
      ElMessage.error(res.data?.message || 'AI问题生成失败')
    }
  } catch (error) {
    console.error('AI问题生成失败:', error)
    ElMessage.error('AI服务暂时不可用')
  } finally {
    generating.value = false
  }
}

const parseQuestionsContent = (content) => {
  try {
    if (typeof content === 'string') {
      // 处理可能包含的Markdown代码块
      let jsonStr = content
      
      // 检查是否包含Markdown代码块标记
      const markdownMatch = content.match(/```json\n([\s\S]*?)\n```/)
      if (markdownMatch && markdownMatch[1]) {
        jsonStr = markdownMatch[1]
        console.log('提取到的JSON字符串:', jsonStr)
      }
      
      const parsed = JSON.parse(jsonStr)
      if (Array.isArray(parsed)) {
        // 将解析后的问题按类型分组
        const groupedQuestions = {}
        
        parsed.forEach(item => {
          const type = item.type?.toLowerCase() || 'general'
          if (!groupedQuestions[type]) {
            groupedQuestions[type] = {
              type: type,
              title: getTypeName(type),
              questions: []
            }
          }
          
          groupedQuestions[type].questions.push({
            question: item.question,
            tip: item.tip || item.focus
          })
        })
        
        return Object.values(groupedQuestions)
      }
    }
    return []
  } catch (error) {
    console.error('解析面试问题失败:', error)
    return []
  }
}

const getTypeName = (type) => {
  const typeMap = {
    '技术': '技术能力问题',
    'technical': '技术能力问题',
    '行为': '行为面试问题',
    'behavioral': '行为面试问题',
    '项目': '项目经验问题',
    'project': '项目经验问题',
    '综合': '综合能力问题',
    'general': '综合能力问题',
    'situational': '情景模拟问题'
  }
  return typeMap[type] || '面试问题'
}

const getCategoryIcon = (type) => {
  const iconMap = {
    'technical': Document,
    'behavioral': ChatDotRound,
    'situational': TrendCharts,
    'general': InfoFilled
  }
  return iconMap[type] || InfoFilled
}

const getCategoryColor = (type) => {
  const colorMap = {
    'technical': '#409eff',
    'behavioral': '#67c23a',
    'situational': '#e6a23c',
    'general': '#909399'
  }
  return colorMap[type] || '#909399'
}

const getCategoryTagType = (type) => {
  const typeMap = {
    'technical': 'primary',
    'behavioral': 'success',
    'situational': 'warning',
    'general': 'info'
  }
  return typeMap[type] || 'info'
}

const handleCopyQuestions = () => {
  let text = ''
  generatedQuestions.value.forEach((category, index) => {
    text += `${index + 1}. ${category.title}\n\n`
    category.questions.forEach((q, qIndex) => {
      text += `Q${qIndex + 1}: ${q.question}\n`
      if (q.tip) {
        text += `提示: ${q.tip}\n`
      }
      text += '\n'
    })
    text += '\n'
  })
  
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success('问题已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

const handleViewDetail = (row) => {
  router.push(`/recruiter/interview/${row.id}`)
}

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

const getStatusType = (status) => {
  const types = {
    0: 'info',
    1: 'primary',
    2: 'primary',
    3: 'warning',
    4: 'danger'
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    0: '待确认',
    1: '已确认',
    2: '已完成',
    3: '已取消'
  }
  return texts[status] || '未知'
}

const getInterviewTypeText = (type) => {
  const texts = {
    onsite: '现场面试',
    video: '视频面试',
    phone: '电话面试'
  }
  return texts[type] || '未知'
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

const getWeekday = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return weekdays[date.getDay()]
}

onMounted(() => {
  fetchInterviewList()
})
</script>

<style scoped>
.interview-management {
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
  transform: translateY(-3px);
}

.mini-stat-card.total-card {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  box-shadow: 0 2px 8px rgba(255, 106, 0, 0.3);
}

.mini-stat-card.total-card:hover {
  box-shadow: 0 6px 16px rgba(255, 106, 0, 0.4);
}

.mini-stat-card.pending-card {
  background: linear-gradient(135deg, #e6a23c 0%, #f5c563 100%);
  box-shadow: 0 2px 8px rgba(230, 162, 60, 0.3);
}

.mini-stat-card.pending-card:hover {
  box-shadow: 0 6px 16px rgba(230, 162, 60, 0.4);
}

.mini-stat-card.confirmed-card {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  box-shadow: 0 2px 8px rgba(255, 106, 0, 0.3);
}

.mini-stat-card.confirmed-card:hover {
  box-shadow: 0 6px 16px rgba(255, 106, 0, 0.4);
}

.mini-stat-card.completed-card {
  background: linear-gradient(135deg, #909399 0%, #b3b8bd 100%);
  box-shadow: 0 2px 8px rgba(144, 147, 153, 0.3);
}

.mini-stat-card.completed-card:hover {
  box-shadow: 0 6px 16px rgba(144, 147, 153, 0.4);
}

.mini-stat-value {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 2px;
}

.mini-stat-label {
  font-size: 11px;
  opacity: 0.9;
}

.popover-info p {
  margin: 6px 0;
  font-size: 13px;
  color: #606266;
}

.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  gap: 12px;
}

.search-input {
  width: 300px;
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

.interview-table {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.interview-table :deep(.el-table__header) {
  background: #f5f7fa;
}

.interview-table :deep(.el-table__header th) {
  font-weight: 600;
  color: #606266;
}

.interview-table :deep(.el-table__row) {
  transition: all 0.2s ease;
}

.interview-table :deep(.el-table__row:hover) {
  background: #ecf5ff;
}

.applicant-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.applicant-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.interview-time {
  line-height: 1.6;
}

.time-weekday {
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

.form-tip {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.interview-detail {
  padding: 10px 0;
}

.interview-detail .applicant-info {
  gap: 8px;
}

@media (max-width: 768px) {
  .top-bar {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-input {
    width: 100%;
  }
}

.questions-content {
  min-height: 300px;
}

.questions-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.question-category {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 16px;
  background: #fff;
}

.category-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}

.category-header h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  flex: 1;
}

.questions-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.question-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 6px;
  transition: all 0.3s;
}

.question-item:hover {
  background: #ecf5ff;
}

.question-number {
  font-size: 14px;
  font-weight: 600;
  color: var(--primary-color);
  min-width: 30px;
  flex-shrink: 0;
}

.question-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.question-text {
  font-size: 14px;
  color: #303133;
  line-height: 1.6;
}

.question-tip {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  font-size: 13px;
  color: #909399;
  padding: 8px;
  background: #fff;
  border-radius: 4px;
  border-left: 3px solid #e6a23c;
}

.question-tip .el-icon {
  margin-top: 2px;
  flex-shrink: 0;
}
</style>
