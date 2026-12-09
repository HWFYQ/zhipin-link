<template>
  <div class="my-company">
    <div v-if="!loading && !companyInfo" class="empty-state">
      <el-empty description="您还没有创建企业信息">
        <el-button type="primary" :icon="Plus" @click="handleCreate">
          创建企业
        </el-button>
      </el-empty>
    </div>

    <div v-else-if="companyInfo" class="company-content">
      <el-row :gutter="16">
        <el-col :xs="24" :sm="24" :md="16" :lg="17">
          <el-card class="company-card" v-loading="loading">
            <div class="company-header">
              <div class="company-logo-section">
                <img :src="companyInfo.logo || 'https://via.placeholder.com/120'" class="company-logo" alt="logo">
                <div class="company-basic">
                  <h2 class="company-name">{{ companyInfo.name }}</h2>
                  <div class="company-tags">
                    <el-tag>{{ companyInfo.industry || '未填写行业' }}</el-tag>
                    <el-tag type="info">{{ companyInfo.scale || '未填写规模' }}</el-tag>
                  </div>
                </div>
              </div>
              <el-button type="primary" :icon="Edit" @click="handleEdit">
                编辑企业信息
              </el-button>
            </div>

            <el-divider />

            <div class="company-details">
              <div class="detail-item">
                <div class="detail-label">企业简介</div>
                <div class="detail-value" v-html="companyInfo.intro || '暂无简介'"></div>
              </div>

              <el-row :gutter="16">
                <el-col :span="12">
                  <div class="detail-item">
                    <div class="detail-label">联系人</div>
                    <div class="detail-value">{{ companyInfo.contactPerson || '-' }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="detail-item">
                    <div class="detail-label">联系电话</div>
                    <div class="detail-value">{{ companyInfo.contactPhone || '-' }}</div>
                  </div>
                </el-col>
              </el-row>

              <div class="detail-item">
                <div class="detail-label">企业地址</div>
                <div class="detail-value">{{ companyInfo.address || '-' }}</div>
              </div>

              <div class="detail-item">
                <div class="detail-label">企业网站</div>
                <div class="detail-value">
                  <a v-if="companyInfo.website" :href="companyInfo.website" target="_blank">
                    {{ companyInfo.website }}
                  </a>
                  <span v-else>-</span>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="24" :md="8" :lg="7">
          <el-card class="certification-card">
            <template #header>
              <h3 class="section-title">认证状态</h3>
            </template>

            <div class="certification-status">
              <div class="status-icon" :class="'status-' + companyInfo.certificationStatus">
                <el-icon v-if="companyInfo.certificationStatus === 2"><CircleCheckFilled /></el-icon>
                <el-icon v-else-if="companyInfo.certificationStatus === 1"><Clock /></el-icon>
                <el-icon v-else-if="companyInfo.certificationStatus === 3"><CircleCloseFilled /></el-icon>
                <el-icon v-else><WarningFilled /></el-icon>
              </div>

              <div class="status-text">
                <el-tag 
                  :type="getCertificationTagType(companyInfo.certificationStatus)" 
                  size="large"
                >
                  {{ getCertificationText(companyInfo.certificationStatus) }}
                </el-tag>
              </div>

              <div v-if="companyInfo.certificationStatus === 3" class="status-reason">
                <div class="reason-label">拒绝原因：</div>
                <div class="reason-text">{{ companyInfo.rejectReason || '未提供' }}</div>
              </div>

              <el-button 
                v-if="companyInfo.certificationStatus === 0 || companyInfo.certificationStatus === 3"
                type="primary"
                class="apply-btn"
                @click="handleApplyCertification"
              >
                申请认证
              </el-button>

              <div v-if="companyInfo.certificationStatus === 1" class="status-tip">
                您的认证申请正在审核中，请耐心等待
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-drawer
      v-model="showEditDrawer"
      :title="isCreate ? '创建企业' : '编辑企业信息'"
      size="60%"
      :close-on-click-modal="false"
    >
      <el-form 
        ref="formRef"
        :model="editForm" 
        :rules="formRules"
        label-width="100px"
        label-position="top"
      >
        <el-form-item label="企业logo" prop="logo">
          <el-upload
            class="logo-uploader"
            :show-file-list="false"
            :http-request="handleUpload"
            accept="image/*"
          >
            <img v-if="editForm.logo" :src="editForm.logo" class="logo-preview" />
            <el-icon v-else class="logo-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">建议尺寸：200x200px</div>
        </el-form-item>

        <el-form-item label="企业名称" prop="name">
          <el-input v-model="editForm.name" placeholder="请输入企业名称" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属行业" prop="industry">
              <el-select v-model="editForm.industry" placeholder="请选择行业" style="width: 100%">
                <el-option label="互联网" value="互联网" />
                <el-option label="金融" value="金融" />
                <el-option label="教育" value="教育" />
                <el-option label="医疗" value="医疗" />
                <el-option label="制造业" value="制造业" />
                <el-option label="房地产" value="房地产" />
                <el-option label="零售" value="零售" />
                <el-option label="其他" value="其他" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="企业规模" prop="scale">
              <el-select v-model="editForm.scale" placeholder="请选择规模" style="width: 100%">
                <el-option label="0-20人" value="0-20人" />
                <el-option label="20-99人" value="20-99人" />
                <el-option label="100-499人" value="100-499人" />
                <el-option label="500-999人" value="500-999人" />
                <el-option label="1000-9999人" value="1000-9999人" />
                <el-option label="10000人以上" value="10000人以上" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="企业简介" prop="intro">
          <el-input 
            v-model="editForm.intro" 
            type="textarea" 
            :rows="6"
            placeholder="请输入企业简介"
          />
        </el-form-item>

        <el-row :gutter="20">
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

        <el-form-item label="企业地址" prop="address">
          <el-input v-model="editForm.address" placeholder="请输入企业地址" />
        </el-form-item>

        <el-form-item label="企业网站">
          <el-input v-model="editForm.website" placeholder="请输入企业网站" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showEditDrawer = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">
          保存
        </el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  Plus, 
  Edit, 
  CircleCheckFilled, 
  CircleCloseFilled, 
  Clock,
  WarningFilled
} from '@element-plus/icons-vue'
import { 
  getCompanyByIdApi, 
  getMyCompanyApi,
  createCompanyApi, 
  updateCompanyApi,
  updateCertificationStatusApi
} from '@/api/company'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const saving = ref(false)
const companyInfo = ref(null)
const showEditDrawer = ref(false)
const isCreate = ref(false)
const formRef = ref(null)

const editForm = reactive({
  id: null,
  logo: '',
  name: '',
  industry: '',
  scale: '',
  intro: '',
  contactPerson: '',
  contactPhone: '',
  address: '',
  website: ''
})

const formRules = {
  name: [
    { required: true, message: '请输入企业名称', trigger: 'blur' }
  ],
  industry: [
    { required: true, message: '请选择所属行业', trigger: 'change' }
  ],
  scale: [
    { required: true, message: '请选择企业规模', trigger: 'change' }
  ],
  contactPerson: [
    { required: true, message: '请输入联系人', trigger: 'blur' }
  ],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' }
  ]
}

const fetchCompanyInfo = async () => {
  loading.value = true
  try {
    const res = await getMyCompanyApi()
    if ((res.code === '200' || res.code === 200 || res.success) && res.data) {
      companyInfo.value = res.data
    } else {
      companyInfo.value = null
    }
  } catch (error) {
    console.error('获取企业信息失败:', error)
    companyInfo.value = null
  } finally {
    loading.value = false
  }
}

const handleCreate = () => {
  isCreate.value = true
  Object.assign(editForm, {
    id: null,
    logo: '',
    name: '',
    industry: '',
    scale: '',
    intro: '',
    contactPerson: '',
    contactPhone: '',
    address: '',
    website: ''
  })
  showEditDrawer.value = true
}

const handleEdit = () => {
  isCreate.value = false
  Object.assign(editForm, {
    id: companyInfo.value.id,
    logo: companyInfo.value.logo || '',
    name: companyInfo.value.name || '',
    industry: companyInfo.value.industry || '',
    scale: companyInfo.value.scale || '',
    intro: companyInfo.value.intro || '',
    contactPerson: companyInfo.value.contactPerson || '',
    contactPhone: companyInfo.value.contactPhone || '',
    address: companyInfo.value.address || '',
    website: companyInfo.value.website || ''
  })
  showEditDrawer.value = true
}

const handleUpload = async ({ file }) => {
  const reader = new FileReader()
  reader.onload = (e) => {
    editForm.logo = e.target.result
  }
  reader.readAsDataURL(file)
}

const handleSave = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    saving.value = true
    try {
      const data = { ...editForm }
      const res = isCreate.value 
        ? await createCompanyApi(data)
        : await updateCompanyApi(data)
      
      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success(isCreate.value ? '创建成功' : '更新成功')
        showEditDrawer.value = false
        fetchCompanyInfo()
      } else {
        ElMessage.error(res.message || '保存失败')
      }
    } catch (error) {
      console.error('保存企业信息失败:', error)
      ElMessage.error('保存失败')
    } finally {
      saving.value = false
    }
  })
}

const handleApplyCertification = async () => {
  try {
    const res = await updateCertificationStatusApi({
      id: companyInfo.value.id,
      status: 1
    })
    
    if (res.code === '200' || res.code === 200 || res.success) {
      ElMessage.success('认证申请已提交')
      fetchCompanyInfo()
    } else {
      ElMessage.error(res.message || '申请失败')
    }
  } catch (error) {
    console.error('申请认证失败:', error)
    ElMessage.error('申请失败')
  }
}

const getCertificationTagType = (status) => {
  const types = {
    0: 'info',
    1: 'warning',
    2: 'primary',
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

onMounted(() => {
  fetchCompanyInfo()
})
</script>

<style scoped>
.my-company {
  padding: 0;
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
}

.company-content {
  width: 100%;
}

.company-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.company-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  margin-bottom: 20px;
}

.company-logo-section {
  display: flex;
  align-items: center;
  gap: 20px;
  flex: 1;
}

.company-logo {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  object-fit: cover;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.company-basic {
  flex: 1;
}

.company-name {
  font-size: 20px;
  font-weight: 700;
  color: #333;
  margin: 0 0 10px 0;
}

.company-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.company-details {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.detail-label {
  font-size: 13px;
  font-weight: 500;
  color: #909399;
}

.detail-value {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
}

.detail-value a {
  color: var(--primary-color);
  text-decoration: none;
}

.detail-value a:hover {
  text-decoration: underline;
}

.certification-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

.certification-status {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 16px 0;
}

.status-icon {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
}

.status-icon.status-2 {
  background: #f0f9ff;
  color: #52c41a;
}

.status-icon.status-1 {
  background: #fff7e6;
  color: #faad14;
}

.status-icon.status-3 {
  background: #fff1f0;
  color: #ff4d4f;
}

.status-icon.status-0 {
  background: #fafafa;
  color: #999;
}

.status-text {
  text-align: center;
}

.status-reason {
  width: 100%;
  padding: 12px;
  background: #fff1f0;
  border-radius: 8px;
}

.reason-label {
  font-size: 13px;
  color: #999;
  margin-bottom: 4px;
}

.reason-text {
  font-size: 14px;
  color: #ff4d4f;
}

.apply-btn {
  width: 100%;
}

.status-tip {
  text-align: center;
  font-size: 13px;
  color: #999;
  line-height: 1.6;
}

.logo-uploader {
  width: 100px;
  height: 100px;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.3s ease;
}

.logo-uploader:hover {
  border-color: var(--primary-color);
}

.logo-uploader :deep(.el-upload) {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.logo-uploader-icon {
  font-size: 28px;
  color: #999;
}

.upload-tip {
  font-size: 12px;
  color: #999;
  margin-top: 8px;
}

@media (max-width: 768px) {
  .company-header {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .company-header .el-button {
    width: 100%;
  }
  
  .company-logo-section {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
}
</style>
