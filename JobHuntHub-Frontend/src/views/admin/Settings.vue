<template>
  <div class="admin-settings">
    <el-row :gutter="16">
      <el-col :span="5">
        <el-card class="menu-card">
          <el-menu
            :default-active="activeTab"
            @select="handleTabChange"
            class="settings-menu"
          >
            <el-menu-item index="basic">
              <el-icon><Setting /></el-icon>
              <span>基础设置</span>
            </el-menu-item>
            <el-menu-item index="email">
              <el-icon><Message /></el-icon>
              <span>邮件配置</span>
            </el-menu-item>
            <el-menu-item index="storage">
              <el-icon><FolderOpened /></el-icon>
              <span>存储设置</span>
            </el-menu-item>
            <el-menu-item index="security">
              <el-icon><Lock /></el-icon>
              <span>安全设置</span>
            </el-menu-item>
            <el-menu-item index="backup">
              <el-icon><Download /></el-icon>
              <span>备份恢复</span>
            </el-menu-item>
          </el-menu>
        </el-card>
      </el-col>
      
      <el-col :span="19">
        <!-- 基础设置 -->
        <el-card v-show="activeTab === 'basic'" class="content-card" header="基础设置">
          <el-form
            ref="basicFormRef"
            :model="basicSettings"
            :rules="basicRules"
            label-width="90px"
            size="small"
          >
            <el-form-item label="网站名称" prop="siteName">
              <el-input v-model="basicSettings.siteName" placeholder="请输入网站名称" />
            </el-form-item>
            
            <el-form-item label="网站描述" prop="siteDescription">
              <el-input
                v-model="basicSettings.siteDescription"
                type="textarea"
                :rows="2"
                placeholder="请输入网站描述"
              />
            </el-form-item>
            
            <el-form-item label="网站关键词" prop="siteKeywords">
              <el-input v-model="basicSettings.siteKeywords" placeholder="请输入关键词，用逗号分隔" />
            </el-form-item>
            
            <el-form-item label="网站URL" prop="siteUrl">
              <el-input v-model="basicSettings.siteUrl" placeholder="https://example.com" />
            </el-form-item>
            
            <el-form-item label="ICP备案号" prop="icpNumber">
              <el-input v-model="basicSettings.icpNumber" placeholder="请输入备案号" />
            </el-form-item>
            
            <el-form-item label="站长邮箱" prop="adminEmail">
              <el-input v-model="basicSettings.adminEmail" placeholder="admin@example.com" />
            </el-form-item>
            
            <el-form-item label="用户注册" prop="allowRegister">
              <el-switch
                v-model="basicSettings.allowRegister"
                active-text="允许"
                inactive-text="禁止"
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleSaveBasic" :loading="saving">
                {{ saving ? '保存中...' : '保存设置' }}
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 邮件配置 -->
        <el-card v-show="activeTab === 'email'" class="content-card" header="邮件配置">
          <el-form
            ref="emailFormRef"
            :model="emailSettings"
            :rules="emailRules"
            label-width="90px"
            size="small"
          >
            <el-form-item label="SMTP服务器" prop="smtpHost">
              <el-input v-model="emailSettings.smtpHost" placeholder="smtp.example.com" />
            </el-form-item>
            
            <el-form-item label="SMTP端口" prop="smtpPort">
              <el-input-number v-model="emailSettings.smtpPort" :min="1" :max="65535" />
            </el-form-item>
            
            <el-form-item label="加密方式" prop="encryption">
              <el-select v-model="emailSettings.encryption" placeholder="请选择加密方式">
                <el-option label="无加密" value="none" />
                <el-option label="SSL" value="ssl" />
                <el-option label="TLS" value="tls" />
              </el-select>
            </el-form-item>
            
            <el-form-item label="用户名" prop="username">
              <el-input v-model="emailSettings.username" placeholder="邮箱用户名" />
            </el-form-item>
            
            <el-form-item label="密码/授权码" prop="password">
              <el-input 
                v-model="emailSettings.password" 
                type="password" 
                placeholder="请输入密码或授权码"
                show-password
              />
            </el-form-item>
            
            <el-form-item label="发件人名称" prop="fromName">
              <el-input v-model="emailSettings.fromName" placeholder="网站名称" />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleSaveEmail" :loading="saving">
                {{ saving ? '保存中...' : '保存配置' }}
              </el-button>
              <el-button @click="handleTestEmail" :loading="testing" class="ml-10">
                {{ testing ? '测试中...' : '测试邮件' }}
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 存储设置 -->
        <el-card v-show="activeTab === 'storage'" class="content-card" header="存储设置">
          <div class="storage-panel">
            <div class="storage-grid">
              <div class="storage-item total-bg">
                <span class="storage-val">{{ storageStats.totalSpace }}</span>
                <span class="storage-lbl">总空间</span>
              </div>
              <div class="storage-item used-bg">
                <span class="storage-val">{{ storageStats.usedSpace }}</span>
                <span class="storage-lbl">已使用</span>
              </div>
              <div class="storage-item free-bg">
                <span class="storage-val">{{ storageStats.freeSpace }}</span>
                <span class="storage-lbl">剩余</span>
              </div>
            </div>
          </div>
          
          <el-form
            :model="storageSettings"
            label-width="90px"
            size="small"
          >
            <el-form-item label="存储方式">
              <el-radio-group v-model="storageSettings.type">
                <el-radio value="local">本地存储</el-radio>
                <el-radio value="oss">阿里云OSS</el-radio>
                <el-radio value="qiniu">七牛云</el-radio>
              </el-radio-group>
            </el-form-item>
            
            <el-form-item label="最大文件大小">
              <el-input-number 
                v-model="storageSettings.maxFileSize" 
                :min="1" 
                :max="100" 
                class="mr-10"
              />
              <span>MB</span>
            </el-form-item>
            
            <el-form-item label="允许的文件类型">
              <el-input
                v-model="storageSettings.allowedTypes"
                type="textarea"
                :rows="2"
                placeholder="jpg,jpeg,png,gif,pdf,doc,docx"
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleSaveStorage" :loading="saving">
                {{ saving ? '保存中...' : '保存设置' }}
              </el-button>
              <el-button @click="handleCleanCache" :loading="cleaning" class="ml-10">
                {{ cleaning ? '清理中...' : '清理缓存' }}
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 安全设置 -->
        <el-card v-show="activeTab === 'security'" class="content-card" header="安全设置">
          <el-form
            :model="securitySettings"
            label-width="90px"
            size="small"
          >
            <el-form-item label="密码最小长度">
              <el-input-number 
                v-model="securitySettings.minPasswordLength" 
                :min="6" 
                :max="20"
              />
            </el-form-item>
            
            <el-form-item label="密码复杂度">
              <el-checkbox-group v-model="securitySettings.passwordComplexity">
                <el-checkbox value="lowercase">小写字母</el-checkbox>
                <el-checkbox value="uppercase">大写字母</el-checkbox>
                <el-checkbox value="number">数字</el-checkbox>
                <el-checkbox value="special">特殊字符</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            
            <el-form-item label="登录失败锁定">
              <el-switch
                v-model="securitySettings.loginLockEnabled"
                active-text="启用"
                inactive-text="禁用"
              />
            </el-form-item>
            
            <el-form-item v-if="securitySettings.loginLockEnabled" label="最大失败次数">
              <el-input-number 
                v-model="securitySettings.maxLoginAttempts" 
                :min="3" 
                :max="10"
              />
            </el-form-item>
            
            <el-form-item v-if="securitySettings.loginLockEnabled" label="锁定时间">
              <el-input-number 
                v-model="securitySettings.lockDuration" 
                :min="5" 
                :max="60"
                class="mr-10"
              />
              <span>分钟</span>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="handleSaveSecurity" :loading="saving">
                {{ saving ? '保存中...' : '保存设置' }}
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 备份恢复 -->
        <el-card v-show="activeTab === 'backup'" class="content-card" header="备份恢复">
          <div class="backup-actions">
            <div class="action-group">
              <h3>数据库备份</h3>
              <p>备份系统数据库，确保数据安全</p>
              <el-button type="primary" @click="handleDatabaseBackup" :loading="backing">
                {{ backing ? '备份中...' : '立即备份' }}
              </el-button>
            </div>
            
            <div class="action-group">
              <h3>文件备份</h3>
              <p>备份上传的文件和附件</p>
              <el-button type="success" @click="handleFileBackup" :loading="backing">
                {{ backing ? '备份中...' : '备份文件' }}
              </el-button>
            </div>
          </div>
          
          <div class="backup-history">
            <h3>备份历史</h3>
            <el-table :data="backupHistory" stripe size="small" class="custom-table">
              <el-table-column prop="name" label="备份名称" />
              <el-table-column prop="type" label="类型" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.type === 'database' ? 'primary' : 'success'" size="small">
                    {{ row.type === 'database' ? '数据库' : '文件' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="size" label="大小" width="100" />
              <el-table-column prop="createTime" label="创建时间" width="180" />
              <el-table-column label="操作" width="150">
                <template #default="{ row }">
                  <el-button type="primary" text @click="handleDownloadBackup(row)">
                    下载
                  </el-button>
                  <el-button type="danger" text @click="handleDeleteBackup(row)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Setting, 
  Message, 
  FolderOpened, 
  Lock, 
  Download, 
  Document 
} from '@element-plus/icons-vue'

const activeTab = ref('basic')
const saving = ref(false)
const testing = ref(false)
const cleaning = ref(false)
const backing = ref(false)
// 基础设置
const basicSettings = reactive({
  siteName: 'VueSpringBase',
  siteDescription: '基于Vue3和Spring Boot的现代化Web应用',
  siteKeywords: 'Vue3,Spring Boot,管理系统',
  siteUrl: 'https://example.com',
  icpNumber: '',
  adminEmail: 'admin@example.com',
  allowRegister: true
})

const basicRules = {
  siteName: [
    { required: true, message: '请输入网站名称', trigger: 'blur' }
  ],
  siteUrl: [
    { type: 'url', message: '请输入有效的URL', trigger: 'blur' }
  ],
  adminEmail: [
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
  ]
}

// 邮件设置
const emailSettings = reactive({
  smtpHost: 'smtp.qq.com',
  smtpPort: 587,
  encryption: 'tls',
  username: '',
  password: '',
  fromName: 'VueSpringBase'
})

const emailRules = {
  smtpHost: [
    { required: true, message: '请输入SMTP服务器', trigger: 'blur' }
  ],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

// 存储设置
const storageSettings = reactive({
  type: 'local',
  maxFileSize: 10,
  allowedTypes: 'jpg,jpeg,png,gif,pdf,doc,docx'
})

const storageStats = reactive({
  totalSpace: '100GB',
  usedSpace: '45GB',
  freeSpace: '55GB'
})

// 安全设置
const securitySettings = reactive({
  minPasswordLength: 6,
  passwordComplexity: ['lowercase', 'number'],
  loginLockEnabled: true,
  maxLoginAttempts: 5,
  lockDuration: 30
})

// 备份历史
const backupHistory = ref([
  {
    id: 1,
    name: 'database_backup_2025_01_15.sql',
    type: 'database',
    size: '2.3MB',
    createTime: '2025-01-15 10:30:00'
  },
  {
    id: 2,
    name: 'files_backup_2025_01_14.zip',
    type: 'files',
    size: '156MB',
    createTime: '2025-01-14 15:20:00'
  }
])

// 切换选项卡
const handleTabChange = (tab) => {
  activeTab.value = tab
}

// 保存基础设置
const handleSaveBasic = async () => {
  saving.value = true
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    ElMessage.success('基础设置保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 保存邮件设置
const handleSaveEmail = async () => {
  saving.value = true
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    ElMessage.success('邮件配置保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 测试邮件
const handleTestEmail = async () => {
  testing.value = true
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 2000))
    ElMessage.success('测试邮件发送成功')
  } catch (error) {
    ElMessage.error('邮件发送失败')
  } finally {
    testing.value = false
  }
}

// 保存存储设置
const handleSaveStorage = async () => {
  saving.value = true
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    ElMessage.success('存储设置保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 清理缓存
const handleCleanCache = async () => {
  cleaning.value = true
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 2000))
    ElMessage.success('缓存清理完成')
  } catch (error) {
    ElMessage.error('清理失败')
  } finally {
    cleaning.value = false
  }
}

// 保存安全设置
const handleSaveSecurity = async () => {
  saving.value = true
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    ElMessage.success('安全设置保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 数据库备份
const handleDatabaseBackup = async () => {
  backing.value = true
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 3000))
    ElMessage.success('数据库备份完成')
  } catch (error) {
    ElMessage.error('备份失败')
  } finally {
    backing.value = false
  }
}

// 文件备份
const handleFileBackup = async () => {
  backing.value = true
  try {
    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 5000))
    ElMessage.success('文件备份完成')
  } catch (error) {
    ElMessage.error('备份失败')
  } finally {
    backing.value = false
  }
}

// 下载备份
const handleDownloadBackup = (backup) => {
  ElMessage.info(`下载备份：${backup.name}`)
}

// 删除备份
const handleDeleteBackup = async (backup) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除备份"${backup.name}"吗？`,
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const index = backupHistory.value.findIndex(item => item.id === backup.id)
    if (index > -1) {
      backupHistory.value.splice(index, 1)
    }
    
    ElMessage.success('备份删除成功')
  } catch (error) {
    // 用户取消操作
  }
}

</script>

<style scoped>
.admin-settings {
  padding: 0;
}

.menu-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.menu-card :deep(.el-card__body) {
  padding: 8px;
}

.settings-menu {
  border-right: none;
}

.settings-menu :deep(.el-menu-item) {
  border-radius: 6px;
  margin: 4px 0;
  font-size: 14px;
}

.settings-menu :deep(.el-menu-item.is-active) {
  background: var(--primary-color);
  color: white;
  font-weight: 500;
}

.content-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.content-card :deep(.el-card__header) {
  font-weight: 600;
  color: #303133;
  font-size: 15px;
  padding: 14px 18px;
  background: #f5f7fa;
}

.custom-table {
  border-radius: 8px;
  overflow: hidden;
  margin-top: 15px;
}

.custom-table :deep(.el-table__header) {
  background: #f5f7fa;
}

.custom-table :deep(.el-table__header th) {
  font-weight: 600;
  color: #606266;
}

.custom-table :deep(.el-table__row:hover td) {
  background-color: #ecf5ff !important;
}

.storage-panel {
  margin-bottom: 16px;
}

.storage-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.storage-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 12px 10px;
  border-radius: 8px;
  color: #fff;
  transition: all 0.2s ease;
}

.storage-item:hover {
  transform: translateY(-2px);
  filter: brightness(1.05);
}

.storage-item.total-bg { background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%); }
.storage-item.used-bg { background: linear-gradient(135deg, #e6a23c 0%, #f5c563 100%); }
.storage-item.free-bg { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }

.storage-val {
  font-size: 20px;
  font-weight: 700;
  line-height: 1;
}

.storage-lbl {
  font-size: 11px;
  opacity: 0.9;
  margin-top: 4px;
}

.backup-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.action-group {
  padding: 18px;
  background: #f5f7fa;
  border-radius: 8px;
  text-align: center;
}

.action-group h3 {
  margin: 0 0 8px 0;
  color: #303133;
  font-size: 15px;
}

.action-group p {
  font-size: 12px;
  color: #909399;
  margin: 0 0 14px 0;
}

.backup-history {
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid #e4e7ed;
}

.backup-history h3 {
  margin: 0 0 16px 0;
  color: #303133;
  font-size: 15px;
}

.ml-10 {
  margin-left: 10px;
}

.mr-10 {
  margin-right: 10px;
}

@media (max-width: 992px) {
  .admin-settings .el-col {
    margin-bottom: 16px;
  }
  
  .backup-actions {
    flex-direction: column;
    gap: 16px;
  }
}
</style>