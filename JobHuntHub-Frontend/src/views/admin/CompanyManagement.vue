<template>
  <div class="company-management">
    <div class="stats-row">
      <el-popover placement="bottom" :width="180" trigger="hover">
        <template #reference>
          <div class="stat-box total-bg">
            <span class="stat-num">{{ total }}</span>
            <span class="stat-txt">总企业</span>
          </div>
        </template>
        <div class="tip-info"><p>入驻企业总数</p><p>认证率: {{ total > 0 ? ((statusCounts[2] / total) * 100).toFixed(1) : 0 }}%</p></div>
      </el-popover>
      <el-popover placement="bottom" :width="180" trigger="hover">
        <template #reference>
          <div class="stat-box certified-bg">
            <span class="stat-num">{{ statusCounts[2] || 0 }}</span>
            <span class="stat-txt">已认证</span>
          </div>
        </template>
        <div class="tip-info"><p>通过认证</p><p>可发布职位</p></div>
      </el-popover>
      <el-popover placement="bottom" :width="180" trigger="hover">
        <template #reference>
          <div class="stat-box pending-bg">
            <span class="stat-num">{{ statusCounts[1] || 0 }}</span>
            <span class="stat-txt">待审核</span>
          </div>
        </template>
        <div class="tip-info"><p>等待审核</p><p>请及时处理</p></div>
      </el-popover>
      <el-popover placement="bottom" :width="180" trigger="hover">
        <template #reference>
          <div class="stat-box rejected-bg">
            <span class="stat-num">{{ statusCounts[3] || 0 }}</span>
            <span class="stat-txt">已拒绝</span>
          </div>
        </template>
        <div class="tip-info"><p>认证被拒</p><p>可重新提交</p></div>
      </el-popover>
    </div>

    <div class="toolbar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索企业名称或创建者"
        :prefix-icon="Search"
        clearable
        class="search-input"
        @input="handleSearch"
      />
      <el-button size="small" type="primary" @click="handleExport">
        <el-icon><Download /></el-icon>
        导出数据
      </el-button>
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
      :data="companyList"
      v-loading="loading"
      class="company-table"
      size="small"
      stripe
    >
      <el-table-column label="Logo" width="70">
        <template #default="{ row }">
          <el-popover placement="right" :width="300" trigger="hover">
            <template #reference>
              <el-avatar 
                :src="row.logo || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" 
                :size="45"
                shape="square"
                class="company-logo"
              />
            </template>
            <div class="logo-popover">
              <el-avatar 
                :src="row.logo || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" 
                :size="80"
                shape="square"
              />
              <div class="logo-info">
                <h4>{{ row.name }}</h4>
                <p>{{ row.industry }} | {{ row.scale }}</p>
                <el-tag :type="getCertificationTagType(row.certificationStatus)" size="small">
                  {{ getCertificationText(row.certificationStatus) }}
                </el-tag>
              </div>
            </div>
          </el-popover>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="企业名称" min-width="160" show-overflow-tooltip />
      <el-table-column prop="industry" label="行业" width="100" />
      <el-table-column prop="scale" label="规模" width="100" />
      <el-table-column prop="creatorName" label="创建者" width="100" show-overflow-tooltip />
      <el-table-column label="认证状态" width="90">
        <template #default="{ row }">
          <el-tag :type="getCertificationTagType(row.certificationStatus)" size="small">
            {{ getCertificationText(row.certificationStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="100">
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
            @click="handleAudit(row)"
            v-if="row.certificationStatus === 0"
          >
            审核
          </el-button>
          <el-popconfirm
            title="删除企业将同时删除所有职位，确定删除？"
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
      @size-change="fetchCompanyList"
      @current-change="fetchCompanyList"
    />

    <el-drawer
      v-model="showDetailDrawer"
      title="企业详情"
      size="600px"
    >
      <div v-if="currentCompany" class="company-detail">
        <div class="detail-section">
          <div class="detail-logo">
            <el-avatar 
              :src="currentCompany.logo || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" 
              :size="100"
              shape="square"
            />
          </div>
          <h2 class="detail-name">{{ currentCompany.name }}</h2>
          <div class="detail-tags">
            <el-tag>{{ currentCompany.industry }}</el-tag>
            <el-tag type="info">{{ currentCompany.scale }}</el-tag>
            <el-tag :type="getCertificationTagType(currentCompany.certificationStatus)">
              {{ getCertificationText(currentCompany.certificationStatus) }}
            </el-tag>
          </div>
        </div>

        <el-divider />

        <el-descriptions :column="1" border>
          <el-descriptions-item label="企业简介">
            <div v-html="currentCompany.intro || '暂无简介'"></div>
          </el-descriptions-item>
          <el-descriptions-item label="联系人">
            {{ currentCompany.contactPerson || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="联系电话">
            {{ currentCompany.contactPhone || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="企业地址">
            {{ currentCompany.address || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="企业网站">
            <a v-if="currentCompany.website" :href="currentCompany.website" target="_blank">
              {{ currentCompany.website }}
            </a>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="创建者">
            {{ currentCompany.creatorName }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDateTime(currentCompany.createTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="拒绝原因" v-if="currentCompany.certificationStatus === 3">
            {{ currentCompany.rejectReason || '未提供' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-drawer>

    <el-dialog
      v-model="showAuditDialog"
      title="企业认证审核"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="auditFormRef"
        :model="auditForm" 
        :rules="auditRules"
        label-width="100px"
      >
        <el-form-item label="企业名称">
          <el-input :value="auditForm.companyName" disabled />
        </el-form-item>

        <el-form-item label="审核结果" prop="status">
          <el-radio-group v-model="auditForm.status">
            <el-radio :value="2">通过认证</el-radio>
            <el-radio :value="3">拒绝认证</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="审核意见" prop="opinion">
          <el-input 
            v-model="auditForm.opinion" 
            type="textarea" 
            :rows="4"
            :placeholder="auditForm.status === 2 ? '请输入审核通过意见（可选）' : '请输入拒绝原因（必填）'"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showAuditDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitAudit" :loading="auditing">
          提交审核
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="showEditDialog"
      title="编辑企业信息"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="editFormRef"
        :model="editForm" 
        :rules="editRules"
        label-width="100px"
      >
        <el-form-item label="企业名称" prop="name">
          <el-input v-model="editForm.name" placeholder="请输入企业名称" />
        </el-form-item>

        <el-form-item label="行业" prop="industry">
          <el-input v-model="editForm.industry" placeholder="请输入行业" />
        </el-form-item>

        <el-form-item label="规模" prop="scale">
          <el-select v-model="editForm.scale" placeholder="请选择企业规模">
            <el-option label="0-20人" value="0-20人" />
            <el-option label="20-99人" value="20-99人" />
            <el-option label="100-499人" value="100-499人" />
            <el-option label="500-999人" value="500-999人" />
            <el-option label="1000人以上" value="1000人以上" />
          </el-select>
        </el-form-item>

        <el-form-item label="联系人" prop="contactPerson">
          <el-input v-model="editForm.contactPerson" placeholder="请输入联系人" />
        </el-form-item>

        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="editForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>

        <el-form-item label="企业地址" prop="address">
          <el-input v-model="editForm.address" placeholder="请输入企业地址" />
        </el-form-item>

        <el-form-item label="企业网站" prop="website">
          <el-input v-model="editForm.website" placeholder="请输入企业网站" />
        </el-form-item>

        <el-form-item label="企业简介" prop="intro">
          <el-input 
            v-model="editForm.intro" 
            type="textarea" 
            :rows="4"
            placeholder="请输入企业简介"
          />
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
  Edit,
  Delete,
  Close,
  Check,
  Download
} from '@element-plus/icons-vue'
import { 
  getCompanyPageApi,
  deleteCompanyApi,
  updateCertificationStatusApi,
  updateCompanyApi
} from '@/api/company'

const loading = ref(false)
const auditing = ref(false)
const editing = ref(false)
const companyList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const activeStatus = ref('all')
const showDetailDrawer = ref(false)
const showAuditDialog = ref(false)
const showEditDialog = ref(false)
const currentCompany = ref(null)
const auditFormRef = ref(null)
const editFormRef = ref(null)

const statusOptions = [
  { label: '全部', value: 'all' },
  { label: '未认证', value: 0 },
  { label: '认证中', value: 1 },
  { label: '已认证', value: 2 },
  { label: '认证失败', value: 3 }
]

const statusCounts = computed(() => {
  const counts = { 
    all: total.value, 
    0: 0, 
    1: 0, 
    2: 0, 
    3: 0 
  }
  companyList.value.forEach(company => {
    const status = company.certificationStatus !== undefined ? company.certificationStatus : 0
    if (counts[status] !== undefined) {
      counts[status]++
    }
  })
  return counts
})

const auditForm = reactive({
  id: null,
  companyName: '',
  status: 2,
  opinion: ''
})

const auditRules = {
  status: [
    { required: true, message: '请选择审核结果', trigger: 'change' }
  ],
  opinion: [
    { 
      validator: (rule, value, callback) => {
        if (auditForm.status === 3 && (!value || value.trim() === '')) {
          callback(new Error('拒绝认证时必须填写拒绝原因'))
        } else {
          callback()
        }
      }, 
      trigger: 'blur' 
    }
  ]
}

const editForm = reactive({
  id: null,
  name: '',
  industry: '',
  scale: '',
  contactPerson: '',
  contactPhone: '',
  address: '',
  website: '',
  intro: ''
})

const editRules = {
  name: [
    { required: true, message: '请输入企业名称', trigger: 'blur' }
  ],
  industry: [
    { required: true, message: '请输入行业', trigger: 'blur' }
  ],
  scale: [
    { required: true, message: '请选择企业规模', trigger: 'change' }
  ]
}

const fetchCompanyList = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize.value,
      name: searchKeyword.value
    }
    
    if (activeStatus.value !== 'all') {
      params.certificationStatus = activeStatus.value
    }
    
    const res = await getCompanyPageApi(params)
    if (res.code === '200' || res.code === 200 || res.success) {
      companyList.value = res.data.records || []
      total.value = res.data.total || 0
      // 打印后端返回的整条企业数据，查看认证字段名和数值
      console.log('企业列表数据：',JSON.parse(JSON.stringify(companyList.value)))
    }
  } catch (error) {
    console.error('获取企业列表失败:', error)
    ElMessage.error('获取企业列表失败')
  } finally {
    loading.value = false
  }
}

const handleStatusChange = () => {
  currentPage.value = 1
  fetchCompanyList()
}

const handleSearch = () => {
  currentPage.value = 1
  fetchCompanyList()
}

const handleViewDetail = (row) => {
  currentCompany.value = row
  showDetailDrawer.value = true
}

const handleAudit = (row) => {
  console.log('row =', row)
  auditForm.id = row.id   // 确保这里能拿到数字，不是 undefined
  auditForm.companyName = row.name
  auditForm.status = 2
  auditForm.opinion = ''
  showAuditDialog.value = true
}


const handleSubmitAudit = async () => {
  if (!auditFormRef.value) return
  
  await auditFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    auditing.value = true
    try {
      const data = {
        companyId: auditForm.id,   // 👈 这里改成 companyId
        status: auditForm.status,
        rejectReason: auditForm.status === 3 ? auditForm.opinion : null
      }
      console.log('提交参数data：', data)
      const res = await updateCertificationStatusApi(data)
      
      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success('审核完成')
        showAuditDialog.value = false
        // 关键：切换到全部标签，取消状态筛选
        activeStatus.value = 'all'
        fetchCompanyList() // 新增/保留此行，拉取最新列表
      } else {
        ElMessage.error(res.message || '审核失败')
      }
    } catch (error) {
      console.error('审核失败:', error)
      ElMessage.error('审核失败')
    } finally {
      auditing.value = false
    }
  })
}

const handleEdit = (row) => {
  Object.assign(editForm, {
    id: row.id,
    name: row.name,
    industry: row.industry,
    scale: row.scale,
    contactPerson: row.contactPerson || '',
    contactPhone: row.contactPhone || '',
    address: row.address || '',
    website: row.website || '',
    intro: row.intro || ''
  })
  showEditDialog.value = true
}

const handleSubmitEdit = async () => {
  if (!editFormRef.value) return
  
  await editFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    editing.value = true
    try {
      const res = await updateCompanyApi(editForm)
      
      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success('修改成功')
        showEditDialog.value = false
        fetchCompanyList()
      } else {
        ElMessage.error(res.message || '修改失败')
      }
    } catch (error) {
      console.error('修改企业失败:', error)
      ElMessage.error('修改失败')
    } finally {
      editing.value = false
    }
  })
}

const handleDelete = async (id) => {
  try {
    const res = await deleteCompanyApi(id)
    if (res.code === '200' || res.code === 200 || res.success) {
      ElMessage.success('删除成功')
      fetchCompanyList()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    console.error('删除企业失败:', error)
    ElMessage.error('删除失败')
  }
}

const handleExport = () => {
  ElMessage.info('数据导出功能开发中')
}

const getCertificationTagType = (status) => {
  const types = {
    0: 'info',
    1: 'warning',
    2: 'success',
    3: 'danger'
  }
  return types[status] || 'info'
}

const getCertificationText = (status) => {
  const texts = {
    0: '未认证',
    1: '认证中',
    2: '已认证',
    3: '认证失败'
  }
  return texts[status] || '未认证'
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
  fetchCompanyList()
})
</script>

<style scoped>
.company-management {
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
.stat-box.certified-bg { background: linear-gradient(135deg, var(--primary-color) 0%, #ffb580 100%); }
.stat-box.pending-bg { background: linear-gradient(135deg, #e6a23c 0%, #f5c563 100%); }
.stat-box.rejected-bg { background: linear-gradient(135deg, #f56c6c 0%, #f89898 100%); }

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

.company-logo {
  cursor: pointer;
  transition: all 0.3s ease;
}

.company-logo:hover {
  transform: scale(1.1);
}

.logo-popover {
  display: flex;
  align-items: center;
  gap: 16px;
}

.logo-info h4 {
  margin: 0 0 6px 0;
  font-size: 15px;
  color: #333;
}

.logo-info p {
  margin: 0 0 8px 0;
  font-size: 13px;
  color: #909399;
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

.company-table {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.company-table :deep(.el-table__header) {
  background: #f5f7fa;
}

.company-table :deep(.el-table__header th) {
  font-weight: 600;
  color: #606266;
}

.company-table :deep(.el-table__row) {
  transition: all 0.2s ease;
}

.company-table :deep(.el-table__row:hover) {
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

.company-detail {
  padding: 10px 0;
}

.detail-section {
  text-align: center;
  margin-bottom: 16px;
}

.detail-logo {
  margin-bottom: 12px;
}

.detail-name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 10px 0;
}

.detail-tags {
  display: flex;
  gap: 8px;
  justify-content: center;
  flex-wrap: wrap;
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
    content: "企业名称";
  }
  
  .el-table :deep(.el-table__cell:nth-child(2)::before) {
    content: "Logo";
  }
  
  .el-table :deep(.el-table__cell:nth-child(3)::before) {
    content: "行业";
  }
  
  .el-table :deep(.el-table__cell:nth-child(4)::before) {
    content: "规模";
  }
  
  .el-table :deep(.el-table__cell:nth-child(5)::before) {
    content: "创建者";
  }
  
  .el-table :deep(.el-table__cell:nth-child(6)::before) {
    content: "认证状态";
  }
  
  .el-table :deep(.el-table__cell:nth-child(7)::before) {
    content: "创建时间";
  }
  
  .el-table :deep(.el-table__cell:nth-child(8)::before) {
    content: "操作";
  }
  
  /* 认证状态筛选移动端优化 */
  .status-filter {
    flex-wrap: wrap;
    gap: 8px;
  }
  
  .status-filter .el-button {
    flex: 1;
    min-width: 80px;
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
  
  .detail-name {
    font-size: 18px;
  }
  
  .detail-tags {
    justify-content: flex-start;
  }
}
</style>
