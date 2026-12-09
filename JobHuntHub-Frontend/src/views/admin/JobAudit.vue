<template>
  <div class="job-audit">
    <div class="stats-row">
      <el-popover placement="bottom" :width="180" trigger="hover">
        <template #reference>
          <div class="stat-box total-bg">
            <span class="stat-num">{{ total }}</span>
            <span class="stat-txt">总职位</span>
          </div>
        </template>
        <div class="tip-info"><p>发布职位总数</p><p>活跃率: {{ total > 0 ? ((statusCounts[1] / total) * 100).toFixed(1) : 0 }}%</p></div>
      </el-popover>
      <el-popover placement="bottom" :width="180" trigger="hover">
        <template #reference>
          <div class="stat-box active-bg">
            <span class="stat-num">{{ statusCounts[1] || 0 }}</span>
            <span class="stat-txt">招聘中</span>
          </div>
        </template>
        <div class="tip-info"><p>正在招聘</p><p>可接收投递</p></div>
      </el-popover>
      <el-popover placement="bottom" :width="180" trigger="hover">
        <template #reference>
          <div class="stat-box paused-bg">
            <span class="stat-num">{{ statusCounts[2] || 0 }}</span>
            <span class="stat-txt">已暂停</span>
          </div>
        </template>
        <div class="tip-info"><p>暂停招聘</p><p>可恢复</p></div>
      </el-popover>
      <el-popover placement="bottom" :width="180" trigger="hover">
        <template #reference>
          <div class="stat-box closed-bg">
            <span class="stat-num">{{ statusCounts[3] || 0 }}</span>
            <span class="stat-txt">已关闭</span>
          </div>
        </template>
        <div class="tip-info"><p>已关闭</p><p>不再接收投递</p></div>
      </el-popover>
    </div>

    <div class="toolbar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索职位名称或企业名称"
        :prefix-icon="Search"
        clearable
        class="search-input"
        @input="handleSearch"
      />
<!--      <el-button size="small" type="primary" @click="handleExport">-->
<!--        <el-icon><Download /></el-icon>-->
<!--        导出-->
<!--      </el-button>-->
<!--      <el-button size="small" type="success" @click="handleViewStats">-->
<!--        <el-icon><DataAnalysis /></el-icon>-->
<!--        统计-->
<!--      </el-button>-->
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
      <el-table-column prop="title" label="职位名称" min-width="160" show-overflow-tooltip />
      <el-table-column prop="companyName" label="企业名称" min-width="130" show-overflow-tooltip />
      <el-table-column prop="publisherName" label="发布者" width="100" show-overflow-tooltip />
      <el-table-column label="薪资" width="100">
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
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="handleViewDetail(row)">
            详情
          </el-button>
          <el-button
            text
            type="success"
            size="small"
            @click="handleEdit(row)"
          >
            编辑
          </el-button>
          <el-button
            text
            type="warning"
            size="small"
            @click="handleCloseJob(row)"
            v-if="row.status !== 3"
          >
            关闭
          </el-button>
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
      v-model="showDetailDrawer"
      title="职位详情"
      size="700px"
    >
      <div v-if="currentJob" class="job-detail">
        <div class="detail-header">
          <h2 class="detail-title">{{ currentJob.title }}</h2>
          <div class="detail-salary">{{ currentJob.salaryMin }}-{{ currentJob.salaryMax }}K/月</div>
          <div class="detail-tags">
            <el-tag>{{ currentJob.location }}</el-tag>
            <el-tag type="info">{{ currentJob.experience }}</el-tag>
            <el-tag type="warning">{{ currentJob.education }}</el-tag>
            <el-tag :type="getStatusType(currentJob.status)">
              {{ getStatusText(currentJob.status) }}
            </el-tag>
          </div>
        </div>

        <el-divider />

        <el-descriptions :column="1" border>
          <el-descriptions-item label="企业名称">
            {{ currentJob.companyName }}
          </el-descriptions-item>
          <el-descriptions-item label="发布者">
            {{ currentJob.publisherName }}
          </el-descriptions-item>
          <el-descriptions-item label="职位类型">
            {{ currentJob.jobType }}
          </el-descriptions-item>
          <el-descriptions-item label="浏览量">
            {{ currentJob.viewCount || 0 }}
          </el-descriptions-item>
          <el-descriptions-item label="投递量">
            {{ currentJob.applicationCount || 0 }}
          </el-descriptions-item>
          <el-descriptions-item label="发布时间">
            {{ formatDateTime(currentJob.createTime) }}
          </el-descriptions-item>
        </el-descriptions>

        <el-divider />

        <div class="detail-section">
          <h3 class="section-title">职位描述</h3>
          <div class="section-content" v-html="currentJob.description || '暂无描述'"></div>
        </div>

        <el-divider />

        <div class="detail-section">
          <h3 class="section-title">职位要求</h3>
          <div class="section-content" v-html="currentJob.requirements || '暂无要求'"></div>
        </div>
      </div>
    </el-drawer>

    <el-dialog
      v-model="showCloseDialog"
      title="关闭职位"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="closeFormRef"
        :model="closeForm"
        :rules="closeRules"
        label-width="100px"
      >
        <el-form-item label="职位名称">
          <el-input :value="closeForm.jobTitle" disabled />
        </el-form-item>

        <el-form-item label="关闭原因" prop="reason">
          <el-input
            v-model="closeForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入关闭原因（必填）"
          />
        </el-form-item>

        <el-alert
          title="提示"
          type="warning"
          :closable="false"
          show-icon
        >
          关闭后该职位将无法继续接收投递，发布者也无法修改状态
        </el-alert>
      </el-form>

      <template #footer>
        <el-button @click="showCloseDialog = false">取消</el-button>
        <el-button type="warning" @click="handleSubmitClose" :loading="closing">
          确认关闭
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showEditDialog"
      title="编辑职位信息"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="100px"
      >
        <el-form-item label="职位名称" prop="title">
          <el-input v-model="editForm.title" placeholder="请输入职位名称" />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="最低薪资" prop="salaryMin">
              <el-input-number
                v-model="editForm.salaryMin"
                :min="1"
                :max="999"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="最高薪资" prop="salaryMax">
              <el-input-number
                v-model="editForm.salaryMax"
                :min="1"
                :max="999"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="工作地点" prop="location">
          <el-input v-model="editForm.location" placeholder="请输入工作地点" />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="工作经验" prop="experience">
              <el-select v-model="editForm.experience" placeholder="请选择" style="width: 100%">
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
          <el-col :span="12">
            <el-form-item label="学历要求" prop="education">
              <el-select v-model="editForm.education" placeholder="请选择" style="width: 100%">
                <el-option label="不限" value="不限" />
                <el-option label="初中及以下" value="初中及以下" />
                <el-option label="高中" value="高中" />
                <el-option label="大专" value="大专" />
                <el-option label="本科" value="本科" />
                <el-option label="硕士" value="硕士" />
                <el-option label="博士" value="博士" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="职位类型" prop="type">
          <el-select v-model="editForm.jobType" placeholder="请选择职位类型" style="width: 100%">
            <el-option label="全职" value="全职" />
            <el-option label="兼职" value="兼职" />
            <el-option label="实习" value="实习" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitEdit" :loading="editing">
          保存修改
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  View,
  Delete,
  Close,
  Download,
  DataAnalysis
} from '@element-plus/icons-vue'
import {
  getJobPageApi,
  deleteJobApi,
  updateJobStatusApi,
  updateJobApi
} from '@/api/job'

const loading = ref(false)
const closing = ref(false)
const editing = ref(false)
const jobList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const activeStatus = ref('all')
const showDetailDrawer = ref(false)
const showCloseDialog = ref(false)
const showEditDialog = ref(false)
const currentJob = ref(null)
const closeFormRef = ref(null)
const editFormRef = ref(null)

const statusOptions = [
  { label: '全部', value: 'all' },
  { label: '招聘中', value: 1 },
  { label: '已暂停', value: 2 },
  { label: '已关闭', value: 3 }
]

const statusCounts = computed(() => {
  const counts = {
    all: total.value,
    1: 0,
    2: 0,
    3: 0
  }
  jobList.value.forEach(job => {
    if (counts[job.status] !== undefined) {
      counts[job.status]++
    }
  })
  return counts
})

const closeForm = reactive({
  id: null,
  jobTitle: '',
  reason: ''
})

const closeRules = {
  reason: [
    { required: true, message: '请输入关闭原因', trigger: 'blur' }
  ]
}

const editForm = reactive({
  id: null,
  companyId: null,
  title: '',
  salaryMin: null,
  salaryMax: null,
  location: '',
  experience: '',
  education: '',
  jobType: ''
})

const editRules = {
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
    { required: true, message: '请输入工作地点', trigger: 'blur' }
  ],
  experience: [
    { required: true, message: '请选择工作经验', trigger: 'change' }
  ],
  education: [
    { required: true, message: '请选择学历要求', trigger: 'change' }
  ],
  jobType: [
    { required: true, message: '请选择职位类型', trigger: 'change' }
  ]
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

    const res = await getJobPageApi(params)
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

const handleViewDetail = (row) => {
  currentJob.value = row
  showDetailDrawer.value = true
}

const handleCloseJob = (row) => {
  Object.assign(closeForm, {
    id: row.id,
    jobTitle: row.title,
    reason: ''
  })
  showCloseDialog.value = true
}

const handleSubmitClose = async () => {
  if (!closeFormRef.value) return

  await closeFormRef.value.validate(async (valid) => {
    if (!valid) return

    closing.value = true
    try {
      const res = await updateJobStatusApi({
        jobId: closeForm.id,
        status: 3
      })

      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success('职位已关闭')
        showCloseDialog.value = false
        fetchJobList()
      } else {
        ElMessage.error(res.message || '关闭失败')
      }
    } catch (error) {
      console.error('关闭职位失败:', error)
      ElMessage.error('关闭失败')
    } finally {
      closing.value = false
    }
  })
}

const handleEdit = (row) => {
  Object.assign(editForm, {
    id: row.id,
    companyId: row.companyId,
    title: row.title,
    salaryMin: row.salaryMin,
    salaryMax: row.salaryMax,
    location: row.location,
    experience: row.experience,
    education: row.education,
    jobType: row.jobType
  })
  showEditDialog.value = true
}

const handleSubmitEdit = async () => {
  if (!editFormRef.value) return

  await editFormRef.value.validate(async (valid) => {
    if (!valid) return

    editing.value = true
    try {
      const res = await updateJobApi(editForm)

      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success('修改成功')
        showEditDialog.value = false
        fetchJobList()
      } else {
        ElMessage.error(res.message || '修改失败')
      }
    } catch (error) {
      console.error('修改职位失败:', error)
      ElMessage.error('修改失败')
    } finally {
      editing.value = false
    }
  })
}

const handleDelete = async (id) => {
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
}

const handleExport = () => {
  ElMessage.info('数据导出功能开发中')
}

const handleViewStats = () => {
  ElMessage.info('数据统计功能开发中')
}

const getStatusType = (status) => {
  const types = {
    0: 'info',
    1: 'success',
    2: 'warning',
    3: 'info'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    0: '草稿',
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

const formatDateTime = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  fetchJobList()
})
</script>

<style scoped>
.job-audit {
  padding: 0;
}

.stats-row {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.stat-box {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 14px 12px;
  border-radius: 8px;
  color: #fff;
  cursor: pointer;
  transition: all 0.2s ease;
}

.stat-box:hover {
  transform: translateY(-2px);
  filter: brightness(1.05);
}

.stat-box.total-bg { background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%); }
.stat-box.active-bg { background: linear-gradient(135deg, var(--primary-color) 0%, #ffb580 100%); }
.stat-box.paused-bg { background: linear-gradient(135deg, #e6a23c 0%, #f5c563 100%); }
.stat-box.closed-bg { background: linear-gradient(135deg, #909399 0%, #b3b8bd 100%); }

.stat-num {
  font-size: 22px;
  font-weight: 700;
  line-height: 1;
}

.stat-txt {
  font-size: 12px;
  opacity: 0.9;
  margin-top: 4px;
}

.tip-info p {
  margin: 4px 0;
  font-size: 12px;
  color: #606266;
}

.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
  background: #fff;
  padding: 10px 12px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.search-input {
  width: 300px;
}

@media (max-width: 768px) {
  .stats-row { flex-wrap: wrap; }
  .stat-box { flex: 1 1 45%; }
  .toolbar { flex-direction: column; align-items: flex-start; }
  .search-input { width: 100%; }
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

.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  gap: 12px;
  background: #fff;
  padding: 12px 16px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.search-input {
  width: 300px;
}

.action-buttons {
  display: flex;
  gap: 8px;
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

.job-detail {
  padding: 10px 0;
}

.detail-header {
  text-align: center;
  margin-bottom: 16px;
}

.detail-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 10px 0;
}

.detail-salary {
  font-size: 22px;
  font-weight: 700;
  color: var(--primary-color);
  margin-bottom: 10px;
}

.detail-tags {
  display: flex;
  gap: 8px;
  justify-content: center;
  flex-wrap: wrap;
}

.detail-section {
  margin-top: 16px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin: 0 0 10px 0;
  padding-bottom: 6px;
  border-bottom: 2px solid var(--primary-color);
}

.section-content {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
}

.section-content :deep(*) {
  margin: 0;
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
</style>
