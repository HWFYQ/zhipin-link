<template>
  <div class="job-management">
    <el-row :gutter="16" class="stats-cards">
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <el-popover placement="bottom" :width="200" trigger="hover">
          <template #reference>
            <div class="mini-stat-card total-card">
              <div class="mini-stat-value">{{ total }}</div>
              <div class="mini-stat-label">总职位数</div>
            </div>
          </template>
          <div class="popover-info">
            <p>您发布的所有职位</p>
          </div>
        </el-popover>
      </el-col>
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <el-popover placement="bottom" :width="200" trigger="hover">
          <template #reference>
            <div class="mini-stat-card active-card">
              <div class="mini-stat-value">{{ statusCounts[1] || 0 }}</div>
              <div class="mini-stat-label">招聘中</div>
            </div>
          </template>
          <div class="popover-info">
            <p>正在招聘的职位</p>
            <p>可接收投递</p>
          </div>
        </el-popover>
      </el-col>
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <el-popover placement="bottom" :width="200" trigger="hover">
          <template #reference>
            <div class="mini-stat-card paused-card">
              <div class="mini-stat-value">{{ statusCounts[2] || 0 }}</div>
              <div class="mini-stat-label">已暂停</div>
            </div>
          </template>
          <div class="popover-info">
            <p>暂停招聘的职位</p>
            <p>可随时恢复</p>
          </div>
        </el-popover>
      </el-col>
      <el-col :xs="12" :sm="6" :md="6" :lg="6">
        <el-popover placement="bottom" :width="200" trigger="hover">
          <template #reference>
            <div class="mini-stat-card closed-card">
              <div class="mini-stat-value">{{ statusCounts[3] || 0 }}</div>
              <div class="mini-stat-label">已关闭</div>
            </div>
          </template>
          <div class="popover-info">
            <p>已关闭的职位</p>
            <p>不再接收投递</p>
          </div>
        </el-popover>
      </el-col>
    </el-row>

    <div class="top-bar">
      <el-button type="primary" :icon="Plus" @click="handleCreate">
        发布职位
      </el-button>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索职位名称"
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
      :data="jobList"
      v-loading="loading"
      class="job-table"
      size="small"
      stripe
    >
      <el-table-column type="index" label="序号" width="50" align="center" />
      <el-table-column prop="title" label="职位名称"  show-overflow-tooltip />
      <el-table-column label="薪资" width="120">
        <template #default="{ row }">
          <span>{{ row.salaryMin }}-{{ row.salaryMax }}K</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)" size="small">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="viewCount" label="浏览" width="70" align="center" />
      <el-table-column prop="applicationCount" label="投递" width="70" align="center" />
      <el-table-column label="发布时间" width="100">
        <template #default="{ row }">
          <span>{{ formatDate(row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="350" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="handlePreview(row.id)">
            预览
          </el-button>
          <el-button text type="primary" size="small" @click="handleEdit(row)">
            编辑
          </el-button>
          <el-button text type="warning" size="small" @click="handleAiOptimize(row)">
            AI优化
          </el-button>
          <el-dropdown @command="(cmd) => handleStatusCommand(cmd, row)">
            <el-button text type="info" size="small">
              状态<el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="1" :disabled="row.status === 1">
                  招聘中
                </el-dropdown-item>
                <el-dropdown-item command="2" :disabled="row.status === 2">
                  暂停招聘
                </el-dropdown-item>
                <el-dropdown-item command="3" :disabled="row.status === 3">
                  关闭职位
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-popconfirm
            title="确定删除该职位吗？"
            @confirm="handleDelete(row.id)"
          >
            <template #reference>
              <el-button text type="danger" size="small">删除</el-button>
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
      @size-change="fetchJobList"
      @current-change="fetchJobList"
    />

    <el-drawer
      v-model="showEditDrawer"
      :title="isCreate ? '发布职位' : '编辑职位'"
      size="65%"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="editForm"
        :rules="formRules"
        label-width="100px"
        label-position="top"
      >
        <el-form-item label="职位名称" prop="title">
          <el-input v-model="editForm.title" placeholder="请输入职位名称" />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="最低薪资（K/月）" prop="salaryMin">
              <el-input-number
                v-model="editForm.salaryMin"
                :min="1"
                :max="999"
                :step="1"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最高薪资（K/月）" prop="salaryMax">
              <el-input-number
                v-model="editForm.salaryMax"
                :min="1"
                :max="999"
                :step="1"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="工作地点" prop="location">
              <el-select v-model="editForm.location" placeholder="请选择工作地点" style="width: 100%">
                <el-option label="北京" value="北京" />
                <el-option label="上海" value="上海" />
                <el-option label="广州" value="广州" />
                <el-option label="深圳" value="深圳" />
                <el-option label="杭州" value="杭州" />
                <el-option label="成都" value="成都" />
                <el-option label="武汉" value="武汉" />
                <el-option label="西安" value="西安" />
                <el-option label="南京" value="南京" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="职位类型" prop="type">
              <el-select v-model="editForm.type" placeholder="请选择职位类型" style="width: 100%">
                <el-option label="全职" value="全职" />
                <el-option label="兼职" value="兼职" />
                <el-option label="实习" value="实习" />
                <el-option label="远程" value="远程" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="学历要求" prop="education">
              <el-select v-model="editForm.education" placeholder="请选择学历要求" style="width: 100%">
                <el-option label="不限" value="不限" />
                <el-option label="大专" value="大专" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="经验要求" prop="experience">
              <el-select v-model="editForm.experience" placeholder="请选择经验要求" style="width: 100%">
                <el-option label="不限" value="不限" />
                <el-option label="应届生" value="应届生" />
                <el-option label="1年以下" value="1年以下" />
                <el-option label="1-3年" value="1-3年" />
                <el-option label="3-5年" value="3-5年" />
                <el-option label="5-10年" value="5-10年" />
                <el-option label="10年以上" value="10年以上" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="职位描述" prop="description">
          <Editor v-model="editForm.description" placeholder="请输入职位描述" height="300px" />
        </el-form-item>

        <el-form-item label="职位要求" prop="requirements">
          <Editor v-model="editForm.requirements" placeholder="请输入职位要求" height="300px" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showEditDrawer = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">
          保存
        </el-button>
      </template>
    </el-drawer>

    <el-dialog
      v-model="showOptimizeDialog"
      title="AI职位优化建议"
      width="700px"
      :close-on-click-modal="false"
    >
      <div v-loading="optimizing" class="optimize-content">
        <el-alert
          v-if="optimizing"
          title="AI正在分析职位描述..."
          type="info"
          :closable="false"
          style="margin-bottom: 20px;"
        >
          <template #default>
            <div style="display: flex; align-items: center; gap: 8px;">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>根据职位信息，AI正在生成优化建议，通常需要10-30秒...</span>
            </div>
          </template>
        </el-alert>

        <div v-if="optimizationResult && !optimizing" class="optimization-result">
          <div class="result-section" v-for="(section, index) in optimizationResult" :key="index" :data-type="section.type" :style="{ borderLeftColor: getSectionColor(section.type) }">
            <div class="section-header">
              <el-icon :color="getSectionColor(section.type)">
                <component :is="getSectionIcon(section.type)" />
              </el-icon>
              <h4>{{ section.title }}</h4>
            </div>
            <div class="section-content" :class="{ 'optimized-content': section.isOptimizedContent }">
              <template v-if="section.isOptimizedContent">
                <div v-html="section.content"></div>
              </template>
              <template v-else>
                {{ section.content }}
              </template>
            </div>
            <el-tag
              v-if="section.priority"
              :type="section.priority === 'high' ? 'danger' : section.priority === 'medium' ? 'warning' : 'success'"
              size="small"
              style="margin-top: 8px;"
            >
              {{ section.priority === 'high' ? '重要' : section.priority === 'medium' ? '建议' : '良好' }}
            </el-tag>
          </div>
        </div>

        <el-empty
          v-if="!optimizationResult && !optimizing"
          description="暂无优化建议"
        />
      </div>

      <template #footer>
        <el-button @click="showOptimizeDialog = false">关闭</el-button>
        <el-button type="primary" @click="applyOptimization" v-if="optimizationResult && !optimizing">
          应用建议
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Edit,
  Delete,
  View,
  Search,
  ArrowDown,
  Loading,
  CircleCheck,
  Warning,
  InfoFilled
} from '@element-plus/icons-vue'
import {
  getMyJobPageApi,
  createJobApi,
  updateJobApi,
  deleteJobApi,
  updateJobStatusApi
} from '@/api/job'
import { optimizeJobDescriptionApi } from '@/api/smartAi'
import { getMyCompanyApi } from '@/api/company'
import { useUserStore } from '@/stores/user'
import Editor from '@/components/Editor.vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const saving = ref(false)
const jobList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const activeStatus = ref('all')
const showEditDrawer = ref(false)
const isCreate = ref(false)
const formRef = ref(null)
const companyInfo = ref(null)
const showOptimizeDialog = ref(false)
const optimizing = ref(false)
const optimizationResult = ref(null)
const currentOptimizeJob = ref(null)

const statusOptions = [
  { label: '全部', value: 'all' },
  { label: '招聘中', value: 1 },
  { label: '已暂停', value: 2 },
  { label: '已关闭', value: 3 }
]

const statusCounts = computed(() => {
  const counts = { all: total.value, 1: 0, 2: 0, 3: 0 }
  jobList.value.forEach(job => {
    if (counts[job.status] !== undefined) {
      counts[job.status]++
    }
  })
  return counts
})

const editForm = reactive({
  id: null,
  companyId: null,
  title: '',
  salaryMin: null,
  salaryMax: null,
  location: '',
  type: '',
  education: '',
  experience: '',
  description: '',
  requirements: ''
})

const formRules = {
  title: [
    { required: true, message: '请输入职位名称', trigger: 'blur' }
  ],
  salaryMin: [
    { required: true, message: '请输入最低薪资', trigger: 'blur' }
  ],
  salaryMax: [
    { required: true, message: '请输入最高薪资', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请选择工作地点', trigger: 'change' }
  ],
  type: [
    { required: true, message: '请选择职位类型', trigger: 'change' }
  ],
  education: [
    { required: true, message: '请选择学历要求', trigger: 'change' }
  ],
  experience: [
    { required: true, message: '请选择经验要求', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入职位描述', trigger: 'blur' }
  ],
  requirements: [
    { required: true, message: '请输入职位要求', trigger: 'blur' }
  ]
}

const fetchCompanyInfo = async () => {
  try {
    const res = await getMyCompanyApi()
    if ((res.code === '200' || res.code === 200 || res.success) && res.data) {
      companyInfo.value = res.data
    } else {
      companyInfo.value = null
    }
  } catch (error) {
    console.error('获取企业信息失败:', error)
  }
}

const fetchJobList = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value,
      title: searchKeyword.value
    }

    if (activeStatus.value !== 'all') {
      params.status = activeStatus.value
    }

    const res = await getMyJobPageApi(params)
    if (res.code === '200' || res.code === 200 || res.success) {
      jobList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取职位列表失败:', error)
    ElMessage.error('获取职位列表失败')
  } finally {
    loading.value = false
  }
}

const handleStatusChange = () => {
  currentPage.value = 1
  fetchJobList()
}

const handleSearch = () => {
  currentPage.value = 1
  fetchJobList()
}

const handleCreate = async () => {
  if (!companyInfo.value) {
    ElMessageBox.confirm(
      '您还没有创建企业信息，是否前往创建？',
      '提示',
      {
        confirmButtonText: '前往创建',
        cancelButtonText: '取消',
        type: 'warning'
      }
    ).then(() => {
      router.push('/recruiter/my-company')
    })
    return
  }

  isCreate.value = true
  Object.assign(editForm, {
    id: null,
    companyId: companyInfo.value.id,
    title: '',
    salaryMin: null,
    salaryMax: null,
    location: '',
    type: '',
    education: '',
    experience: '',
    description: '',
    requirements: ''
  })
  showEditDrawer.value = true
}

const handleEdit = (row) => {
  isCreate.value = false
  Object.assign(editForm, {
    id: row.id,
    companyId: row.companyId,
    title: row.title,
    salaryMin: row.salaryMin,
    salaryMax: row.salaryMax,
    location: row.location,
    type: row.type,
    education: row.education,
    experience: row.experience,
    description: row.description || '',
    requirements: row.requirements || ''
  })
  showEditDrawer.value = true
}

const handleSave = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    if (editForm.salaryMin >= editForm.salaryMax) {
      ElMessage.warning('最高薪资必须大于最低薪资')
      return
    }

    saving.value = true
    try {
      const data = { ...editForm }
      const res = isCreate.value
        ? await createJobApi(data)
        : await updateJobApi(data)

      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success(isCreate.value ? '发布成功' : '更新成功')
        showEditDrawer.value = false
        fetchJobList()
      } else {
        ElMessage.error(res.message || '保存失败')
      }
    } catch (error) {
      console.error('保存职位失败:', error)
      ElMessage.error('保存失败')
    } finally {
      saving.value = false
    }
  })
}

const handleStatusCommand = async (command, row) => {
  const statusTexts = {
    1: '招聘中',
    2: '暂停招聘',
    3: '关闭职位'
  }

  ElMessageBox.confirm(
    `确定要将职位状态修改为“${statusTexts[command]}”吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const res = await updateJobStatusApi({
        jobId: row.id,
        status: parseInt(command)
      })

      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success('状态修改成功')
        fetchJobList()
      } else {
        ElMessage.error(res.message || '状态修改失败')
      }
    } catch (error) {
      console.error('修改职位状态失败:', error)
      ElMessage.error('状态修改失败')
    }
  }).catch(() => {})
}

const handleAiOptimize = async (job) => {
  currentOptimizeJob.value = job
  showOptimizeDialog.value = true
  optimizing.value = true
  optimizationResult.value = null

  try {
    const res = await optimizeJobDescriptionApi(job.id)
    if (res.success && res.data && res.data.status === 1) {
      const content = res.data.content
      optimizationResult.value = parseOptimizationContent(content)
      ElMessage.success('AI优化建议生成成功')
    } else {
      ElMessage.error(res.data?.message || 'AI优化失败')
    }
  } catch (error) {
    console.error('AI优化失败:', error)
    ElMessage.error('AI服务暂时不可用')
  } finally {
    optimizing.value = false
  }
}

const parseOptimizationContent = (content) => {
  try {
    let parsed = content
    if (typeof content === 'string') {
      // 处理可能包含的Markdown代码块
      let jsonStr = content
      const markdownMatch = content.match(/```json\n?([\s\S]*?)\n?```/)
      if (markdownMatch && markdownMatch[1]) {
        jsonStr = markdownMatch[1].trim()
      }
      parsed = JSON.parse(jsonStr)
    }

    // 如果已经是数组格式，直接返回
    if (Array.isArray(parsed)) {
      return parsed
    }

    // 将对象格式转换为展示数组
    const result = []

    // 吸引力评分
    if (parsed.attractiveness !== undefined) {
      const score = parsed.attractiveness
      result.push({
        type: score >= 7 ? 'success' : score >= 4 ? 'warning' : 'danger',
        title: '职位吸引力评分',
        content: `当前评分: ${score}/10分`,
        priority: score >= 7 ? 'low' : score >= 4 ? 'medium' : 'high'
      })
    }

    // 优化建议
    if (parsed.suggestions && Array.isArray(parsed.suggestions) && parsed.suggestions.length > 0) {
      result.push({
        type: 'warning',
        title: '优化建议',
        content: parsed.suggestions.map((s, i) => `${i + 1}. ${s}`).join('\n'),
        priority: 'high'
      })
    }

    // 关键词推荐
    if (parsed.keywords && Array.isArray(parsed.keywords) && parsed.keywords.length > 0) {
      result.push({
        type: 'info',
        title: '推荐关键词',
        content: parsed.keywords.join('、'),
        priority: 'medium'
      })
    }

    // 优化后的职位描述
    if (parsed.optimizedDescription) {
      result.push({
        type: 'primary',
        title: '优化后的职位描述',
        content: parsed.optimizedDescription,
        priority: 'medium',
        fullContent: parsed.optimizedDescription,
        isOptimizedContent: true
      })
    }

    // 优化后的职位要求
    if (parsed.optimizedRequirements) {
      result.push({
        type: 'primary',
        title: '优化后的职位要求',
        content: parsed.optimizedRequirements,
        priority: 'medium',
        fullContent: parsed.optimizedRequirements,
        isOptimizedContent: true
      })
    }

    // 如果没有解析出任何内容，显示原始内容
    if (result.length === 0) {
      return [{
        type: 'info',
        title: 'AI优化建议',
        content: typeof content === 'string' ? content : JSON.stringify(parsed, null, 2),
        priority: 'medium'
      }]
    }

    return result
  } catch (error) {
    console.error('解析AI优化结果失败:', error)
    // 解析失败时，尝试直接显示内容
    return [{
      type: 'info',
      title: 'AI优化建议',
      content: typeof content === 'string' ? content : JSON.stringify(content, null, 2),
      priority: 'medium'
    }]
  }
}

const getSectionIcon = (type) => {
  const iconMap = {
    'primary': CircleCheck,
    'success': CircleCheck,
    'warning': Warning,
    'danger': Warning,
    'info': InfoFilled,
    'suggestion': InfoFilled
  }
  return iconMap[type] || InfoFilled
}

const getSectionColor = (type) => {
  const colorMap = {
    'primary': '#409eff',
    'success': '#67c23a',
    'warning': '#e6a23c',
    'danger': '#f56c6c',
    'info': '#409eff',
    'suggestion': '#409eff'
  }
  return colorMap[type] || '#409eff'
}

const applyOptimization = () => {
  if (!optimizationResult.value || !currentOptimizeJob.value) return

  const descSection = optimizationResult.value.find(s => s.title.includes('职位描述'))
  const reqSection = optimizationResult.value.find(s => s.title.includes('职位要求'))

  if (descSection?.fullContent || reqSection?.fullContent) {
    ElMessageBox.confirm(
      '是否应用AI优化后的职位描述和要求？',
      '确认应用',
      {
        confirmButtonText: '应用',
        cancelButtonText: '取消',
        type: 'info'
      }
    ).then(() => {
      handleEdit(currentOptimizeJob.value)

      setTimeout(() => {
        if (descSection?.fullContent) {
          editForm.description = descSection.fullContent
        }
        if (reqSection?.fullContent) {
          editForm.requirements = reqSection.fullContent
        }
        ElMessage.success('已应用AI优化建议')
      }, 300)

      showOptimizeDialog.value = false
    }).catch(() => {})
  } else {
    ElMessage.info('请手动将优化建议应用到职位编辑中')
    showOptimizeDialog.value = false
    handleEdit(currentOptimizeJob.value)
  }
}

const handleDelete = (id) => {
  ElMessageBox.confirm(
    '确定要删除这个职位吗？删除后将无法恢复。',
    '提示',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const res = await deleteJobApi(id)
      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success('删除成功')
        fetchJobList()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      console.error('删除职位失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const handlePreview = (id) => {
  router.push(`/job/${id}`)
}

const getStatusType = (status) => {
  const types = {
    1: 'primary',
    2: 'warning',
    3: 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    1: '招聘中',
    2: '已暂停',
    3: '已关闭'
  }
  return texts[status] || '未知'
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${month}-${day}`
}

onMounted(() => {
  fetchCompanyInfo()
  fetchJobList()
})
</script>

<style scoped>
.job-management {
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

.mini-stat-card.active-card {
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  box-shadow: 0 2px 8px rgba(255, 106, 0, 0.3);
}

.mini-stat-card.active-card:hover {
  box-shadow: 0 6px 16px rgba(103, 194, 58, 0.4);
}

.mini-stat-card.paused-card {
  background: linear-gradient(135deg, #e6a23c 0%, #f5c563 100%);
  box-shadow: 0 2px 8px rgba(230, 162, 60, 0.3);
}

.mini-stat-card.paused-card:hover {
  box-shadow: 0 6px 16px rgba(230, 162, 60, 0.4);
}

.mini-stat-card.closed-card {
  background: linear-gradient(135deg, #909399 0%, #b3b8bd 100%);
  box-shadow: 0 2px 8px rgba(144, 147, 153, 0.3);
}

.mini-stat-card.closed-card:hover {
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

.job-table {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.job-table :deep(.el-table__header) {
  background: #f5f7fa;
}

.job-table :deep(.el-table__header th) {
  font-weight: 600;
  color: #606266;
}

.job-table :deep(.el-table__row) {
  transition: all 0.2s ease;
}

.job-table :deep(.el-table__row:hover) {
  background: #ecf5ff;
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

@media (max-width: 768px) {
  .top-bar {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }

  .search-input {
    width: 100%;
  }

  /* 移动端表格优化 */
  .el-table :deep(.el-table__header) {
    display: none;
  }

  .el-table :deep(.el-table__body) {
    display: block;
  }

  .el-table :deep(.el-table__row) {
    display: block;
    border: 1px solid #ebeef5;
    border-radius: 8px;
    margin-bottom: 12px;
    padding: 16px;
    background: white;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  }

  .el-table :deep(.el-table__cell) {
    display: flex;
    justify-content: space-between;
    align-items: center;
    border: none;
    padding: 8px 0;
    border-bottom: 1px solid #f0f2f5;
  }

  .el-table :deep(.el-table__cell:last-child) {
    border-bottom: none;
  }

  .el-table :deep(.el-table__cell::before) {
    content: attr(data-label);
    font-weight: 600;
    color: #606266;
    min-width: 80px;
    text-align: left;
  }

  /* 为每个单元格添加标签 */
  .el-table :deep(.el-table__cell:nth-child(1)::before) {
    content: "职位名称";
  }

  .el-table :deep(.el-table__cell:nth-child(2)::before) {
    content: "企业名称";
  }

  .el-table :deep(.el-table__cell:nth-child(3)::before) {
    content: "状态";
  }

  .el-table :deep(.el-table__cell:nth-child(4)::before) {
    content: "浏览量";
  }

  .el-table :deep(.el-table__cell:nth-child(5)::before) {
    content: "投递量";
  }

  .el-table :deep(.el-table__cell:nth-child(6)::before) {
    content: "发布时间";
  }

  .el-table :deep(.el-table__cell:nth-child(7)::before) {
    content: "操作";
  }

  /* 状态筛选移动端优化 */
  .status-filter {
    flex-wrap: wrap;
    gap: 8px;
  }

  .status-filter .el-button {
    flex: 1;
    min-width: 80px;
  }

  /* 分页移动端优化 */
  .pagination {
    justify-content: center;
    overflow-x: auto;
    padding: 0 4px;
  }
}

@media (max-width: 480px) {
  .el-table :deep(.el-table__cell) {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }

  .el-table :deep(.el-table__cell::before) {
    min-width: auto;
  }

  .status-filter .el-button {
    font-size: 12px;
    padding: 8px 12px;
  }
}

.optimize-content {
  min-height: 200px;
}

.optimization-result {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.result-section {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  border-left: 4px solid var(--primary-color);
}

.result-section[data-type="success"] {
  border-left-color: #67c23a;
}

.result-section[data-type="warning"] {
  border-left-color: #e6a23c;
}

.result-section[data-type="danger"] {
  border-left-color: #f56c6c;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.section-header h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.section-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  white-space: pre-line;
}

.section-content.optimized-content {
  background: #fff;
  padding: 12px;
  border-radius: 6px;
  border: 1px solid #e4e7ed;
  white-space: normal;
}

.section-content.optimized-content :deep(p) {
  margin: 8px 0;
}

.section-content.optimized-content :deep(ul),
.section-content.optimized-content :deep(ol) {
  padding-left: 20px;
  margin: 8px 0;
}

.section-content.optimized-content :deep(li) {
  margin: 4px 0;
}

.section-content.optimized-content :deep(strong) {
  color: #303133;
}
</style>
