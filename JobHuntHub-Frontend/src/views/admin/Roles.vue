<template>
  <div class="admin-roles">
    <div class="stats-row">
      <div class="stat-box total-bg">
        <span class="stat-num">{{ roleList.length }}</span>
        <span class="stat-txt">总角色</span>
      </div>
      <div class="stat-box enabled-bg">
        <span class="stat-num">{{ roleList.filter(r => r.status).length }}</span>
        <span class="stat-txt">启用角色</span>
      </div>
      <div class="stat-box users-bg">
        <span class="stat-num">{{ roleList.reduce((sum, r) => sum + r.userCount, 0) }}</span>
        <span class="stat-txt">总用户</span>
      </div>
      <div class="stat-box perm-bg">
        <span class="stat-num">{{ permissionTree.length }}</span>
        <span class="stat-txt">权限模块</span>
      </div>
    </div>

    <div class="toolbar">
      <h2 class="page-title">角色管理</h2>
      <el-button type="primary" @click="handleAddRole" :icon="Plus" size="small">
        新增角色
      </el-button>
    </div>

    <!-- 角色列表 -->
    <el-row :gutter="16" class="role-list">
      <el-col :span="8" v-for="role in roleList" :key="role.id">
        <el-card class="role-card" :class="{ active: selectedRole?.id === role.id }" @click="selectRole(role)">
          <template #header>
            <div class="role-header">
              <div class="role-info">
                <el-icon :size="24" :color="role.color">
                  <component :is="role.icon" />
                </el-icon>
                <div class="role-details">
                  <h3>{{ role.name }}</h3>
                  <span class="role-code">{{ role.code }}</span>
                </div>
              </div>
              <div class="role-actions">
                <el-dropdown @command="handleRoleAction" trigger="click">
                  <el-icon class="action-trigger"><MoreFilled /></el-icon>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item :command="{ action: 'edit', role }">
                        <el-icon><Edit /></el-icon>
                        编辑
                      </el-dropdown-item>
                      <el-dropdown-item :command="{ action: 'delete', role }" divided>
                        <el-icon><Delete /></el-icon>
                        删除
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>
            </div>
          </template>
          
          <div class="role-content">
            <p class="role-description">{{ role.description }}</p>
            <div class="role-stats">
              <div class="stat-item">
                <span class="stat-label">用户数:</span>
                <span class="stat-value">{{ role.userCount }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-label">权限数:</span>
                <span class="stat-value">{{ role.permissions?.length || 0 }}</span>
              </div>
              <div class="stat-item">
                <span class="stat-label">状态:</span>
                <el-tag :type="role.status ? 'success' : 'danger'" size="small">
                  {{ role.status ? '启用' : '禁用' }}
                </el-tag>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 权限配置 -->
    <el-card class="permission-card" v-if="selectedRole" style="margin: 20px 24px 0;">
      <template #header>
        <div class="permission-header">
          <span>{{ selectedRole.name }} - 权限配置</span>
          <el-button type="primary" size="small" @click="handleSavePermissions" :loading="saving">
            {{ saving ? '保存中...' : '保存权限' }}
          </el-button>
        </div>
      </template>
      
      <div class="permission-content">
        <el-tree
          ref="permissionTreeRef"
          :data="permissionTree"
          :props="{ children: 'children', label: 'name' }"
          node-key="id"
          show-checkbox
          :default-checked-keys="selectedRole.permissions || []"
          @check="handlePermissionCheck"
        >
          <template #default="{ node, data }">
            <div class="permission-node">
              <el-icon v-if="data.icon" :size="16">
                <component :is="data.icon" />
              </el-icon>
              <span class="permission-name">{{ data.name }}</span>
              <span class="permission-code">{{ data.code }}</span>
            </div>
          </template>
        </el-tree>
      </div>
    </el-card>

    <!-- 角色编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      @closed="handleDialogClosed"
    >
      <el-form
        ref="roleFormRef"
        :model="roleForm"
        :rules="roleRules"
        label-width="80px"
      >
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="roleForm.name" placeholder="请输入角色名称" />
        </el-form-item>
        
        <el-form-item label="角色代码" prop="code">
          <el-input v-model="roleForm.code" placeholder="请输入角色代码" :disabled="!isAdd" />
        </el-form-item>
        
        <el-form-item label="角色描述" prop="description">
          <el-input 
            v-model="roleForm.description" 
            type="textarea" 
            :rows="3"
            placeholder="请输入角色描述"
          />
        </el-form-item>
        
        <el-form-item label="角色图标" prop="icon">
          <el-select v-model="roleForm.icon" placeholder="请选择图标">
            <el-option label="用户" value="User" />
            <el-option label="管理员" value="UserFilled" />
            <el-option label="VIP" value="Star" />
            <el-option label="设置" value="Setting" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="角色颜色" prop="color">
          <el-color-picker v-model="roleForm.color" />
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="roleForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveRole" :loading="saving">
            {{ saving ? '保存中...' : '保存' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, 
  Edit, 
  Delete, 
  MoreFilled,
  User,
  UserFilled,
  Star,
  Setting,
  Document,
  Management,
  Monitor,
  DataAnalysis,
  Upload,
  Download
} from '@element-plus/icons-vue'
import { 
  getRoleListApi, 
  createRoleApi, 
  updateRoleApi, 
  deleteRoleApi, 
  updateRolePermissionsApi, 
  getPermissionTreeApi 
} from '@/api/role'

// 响应式数据
const loading = ref(false)
const saving = ref(false)
const dialogVisible = ref(false)
const isAdd = ref(false)
const selectedRole = ref(null)
const roleList = ref([])
const permissionTreeRef = ref()
const roleFormRef = ref()

// 角色表单
const roleForm = reactive({
  id: '',
  name: '',
  code: '',
  description: '',
  icon: 'User',
  color: '#409eff',
  status: 1
})

// 表单验证规则
const roleRules = {
  name: [
    { required: true, message: '请输入角色名称', trigger: 'blur' },
    { min: 2, max: 20, message: '角色名称长度在2-20个字符', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入角色代码', trigger: 'blur' },
    { pattern: /^[a-zA-Z_][a-zA-Z0-9_]*$/, message: '角色代码只能包含字母、数字和下划线，且不能以数字开头', trigger: 'blur' }
  ],
  description: [
    { max: 200, message: '描述不能超过200个字符', trigger: 'blur' }
  ]
}

// 权限树数据
const permissionTree = ref([
  {
    id: 'user',
    name: '用户管理',
    code: 'user',
    icon: 'User',
    children: [
      { id: 'user.list', name: '用户列表', code: 'user.list' },
      { id: 'user.add', name: '新增用户', code: 'user.add' },
      { id: 'user.edit', name: '编辑用户', code: 'user.edit' },
      { id: 'user.delete', name: '删除用户', code: 'user.delete' },
      { id: 'user.export', name: '导出用户', code: 'user.export' }
    ]
  },
  {
    id: 'role',
    name: '角色管理',
    code: 'role',
    icon: 'UserFilled',
    children: [
      { id: 'role.list', name: '角色列表', code: 'role.list' },
      { id: 'role.add', name: '新增角色', code: 'role.add' },
      { id: 'role.edit', name: '编辑角色', code: 'role.edit' },
      { id: 'role.delete', name: '删除角色', code: 'role.delete' },
      { id: 'role.permission', name: '权限配置', code: 'role.permission' }
    ]
  },
  {
    id: 'system',
    name: '系统管理',
    code: 'system',
    icon: 'Setting',
    children: [
      { id: 'system.setting', name: '系统设置', code: 'system.setting' },
      { id: 'system.log', name: '操作日志', code: 'system.log' },
      { id: 'system.monitor', name: '系统监控', code: 'system.monitor' }
    ]
  },
  {
    id: 'file',
    name: '文件管理',
    code: 'file',
    icon: 'Document',
    children: [
      { id: 'file.upload', name: '文件上传', code: 'file.upload' },
      { id: 'file.download', name: '文件下载', code: 'file.download' },
      { id: 'file.delete', name: '文件删除', code: 'file.delete' }
    ]
  }
])

// 计算属性
const dialogTitle = computed(() => isAdd.value ? '新增角色' : '编辑角色')

// 方法
const selectRole = (role) => {
  selectedRole.value = role
}

// 权限选择处理
const handlePermissionCheck = () => {
  // 权限变更处理
}

// 新增角色
const handleAddRole = () => {
  isAdd.value = true
  dialogVisible.value = true
  resetRoleForm()
}

// 角色操作处理
const handleRoleAction = ({ action, role }) => {
  switch (action) {
    case 'edit':
      handleEditRole(role)
      break
    case 'delete':
      handleDeleteRole(role)
      break
  }
}

// 编辑角色
const handleEditRole = (role) => {
  isAdd.value = false
  dialogVisible.value = true
  Object.assign(roleForm, {
    id: role.id,
    name: role.name,
    code: role.code,
    description: role.description,
    icon: role.icon,
    color: role.color,
    status: role.status
  })
}

// 删除角色
const handleDeleteRole = async (role) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除角色 "${role.name}" 吗？删除后该角色下的用户将失去相应权限！`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const response = await deleteRoleApi(role.id)
    if (response.success) {
      ElMessage.success('删除成功')
      getRoleList()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除角色失败:', error)
      ElMessage.error('删除失败，请稍后重试')
    }
  }
}

// 保存角色
const handleSaveRole = async () => {
  try {
    await roleFormRef.value.validate()
    saving.value = true
    
    let response
    if (isAdd.value) {
      response = await createRoleApi(roleForm)
    } else {
      response = await updateRoleApi(roleForm.id, roleForm)
    }
    
    if (response.success) {
      ElMessage.success(isAdd.value ? '新增成功' : '更新成功')
      dialogVisible.value = false
      getRoleList()
    } else {
      ElMessage.error(response.message || '保存失败')
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

// 保存权限
const handleSavePermissions = async () => {
  if (!selectedRole.value) {
    ElMessage.warning('请先选择角色')
    return
  }
  
  try {
    saving.value = true
    const checkedKeys = permissionTreeRef.value.getCheckedKeys()
    
    const response = await updateRolePermissionsApi(selectedRole.value.id, checkedKeys)
    if (response.success) {
      // 更新本地数据
      selectedRole.value.permissions = checkedKeys
      ElMessage.success('权限保存成功')
    } else {
      ElMessage.error(response.message || '权限保存失败')
    }
  } catch (error) {
    console.error('保存权限失败:', error)
    ElMessage.error('保存权限失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

// 重置表单
const resetRoleForm = () => {
  Object.assign(roleForm, {
    id: '',
    name: '',
    code: '',
    description: '',
    icon: 'User',
    color: '#409eff',
    status: 1
  })
}

// 对话框关闭处理
const handleDialogClosed = () => {
  resetRoleForm()
  roleFormRef.value?.clearValidate()
}

// 获取角色列表
const getRoleList = async () => {
  try {
    loading.value = true
    const response = await getRoleListApi()
    if (response.success) {
      roleList.value = response.data || []
      // 默认选择第一个角色
      if (roleList.value.length > 0) {
        selectedRole.value = roleList.value[0]
      }
    } else {
      ElMessage.error(response.message || '获取角色列表失败')
      // 降级为模拟数据
      loadMockRoleData()
    }
  } catch (error) {
    console.error('获取角色列表失败:', error)
    ElMessage.error('获取角色列表失败，使用模拟数据')
    // 降级为模拟数据
    loadMockRoleData()
  } finally {
    loading.value = false
  }
}

// 加载模拟数据（后端未实现时的降级方案）
const loadMockRoleData = () => {
  roleList.value = [
    {
      id: 1,
      name: '超级管理员',
      code: 'super_admin',
      description: '拥有系统所有权限的超级管理员',
      icon: 'Star',
      color: '#f56c6c',
      status: 1,
      userCount: 1,
      permissions: ['user', 'user.list', 'user.add', 'user.edit', 'user.delete', 'user.export', 'role', 'role.list', 'role.add', 'role.edit', 'role.delete', 'role.permission', 'system', 'system.setting', 'system.log', 'system.monitor', 'file', 'file.upload', 'file.download', 'file.delete']
    },
    {
      id: 2,
      name: '管理员',
      code: 'admin',
      description: '系统管理员，拥有大部分管理权限',
      icon: 'UserFilled',
      color: '#409eff',
      status: 1,
      userCount: 3,
      permissions: ['user', 'user.list', 'user.add', 'user.edit', 'file', 'file.upload', 'file.download']
    },
    {
      id: 3,
      name: '普通用户',
      code: 'user',
      description: '普通用户，只能管理自己的信息',
      icon: 'User',
      color: '#409eff',
      status: 1,
      userCount: 15,
      permissions: ['file.upload', 'file.download']
    },
    {
      id: 4,
      name: 'VIP用户',
      code: 'vip',
      description: 'VIP用户，拥有更多特权',
      icon: 'Star',
      color: '#e6a23c',
      status: 1,
      userCount: 5,
      permissions: ['file', 'file.upload', 'file.download']
    }
  ]
  
  // 默认选择第一个角色
  if (roleList.value.length > 0) {
    selectedRole.value = roleList.value[0]
  }
}

// 页面加载
onMounted(() => {
  getRoleList()
})
</script>

<style scoped>
.admin-roles {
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
.stat-box.enabled-bg { background: linear-gradient(135deg, var(--primary-color) 0%, #ffb580 100%); }

.stat-box.users-bg { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.stat-box.perm-bg { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }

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

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
  background: #fff;
  padding: 10px 12px;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.page-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

@media (max-width: 768px) {
  .stats-row { flex-wrap: wrap; }
  .stat-box { flex: 1 1 45%; }
  .toolbar { flex-direction: column; align-items: flex-start; }
}

.role-list {
  margin-bottom: 16px;
}

/* Role Cards */
.role-card {
  margin-bottom: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid rgba(255, 106, 0, 0.1);
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.role-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
  border-color: rgba(255, 106, 0, 0.3);
}

.role-card.active {
  border-color: var(--primary-color);
  box-shadow: 0 4px 16px rgba(255, 106, 0, 0.25);
  background: rgba(255, 106, 0, 0.02);
}

.role-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.role-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.role-details h3 {
  margin: 0 0 4px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.role-code {
  font-size: 12px;
  color: #909399;
  background: rgba(255, 106, 0, 0.08);
  padding: 2px 6px;
  border-radius: 4px;
}

.role-actions {
  display: flex;
  align-items: center;
}

.action-trigger {
  cursor: pointer;
  color: #909399;
  font-size: 16px;
  padding: 4px;
  border-radius: 4px;
  transition: color 0.3s;
}

.action-trigger:hover {
  color: var(--primary-color);
  background: rgba(255, 106, 0, 0.06);
}

.role-content {
  margin-top: 16px;
}

.role-description {
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
  margin: 0 0 16px 0;
}

.role-stats {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
}

.stat-label {
  color: #909399;
}

.stat-value {
  color: #303133;
  font-weight: 500;
}

/* Permission Card */
.permission-card {
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  margin-top: 16px;
}

.permission-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.permission-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  color: #303133;
}

.permission-content {
  max-height: 400px;
  overflow-y: auto;
}

.permission-node {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.permission-name {
  font-weight: 500;
  color: #303133;
}

.permission-code {
  font-size: 12px;
  color: #909399;
  background: rgba(255, 106, 0, 0.08);
  padding: 2px 8px;
  border-radius: 4px;
  margin-left: auto;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* Element Plus Card Overrides */
.role-card :deep(.el-card__header) {
  padding: 12px 14px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  background: rgba(255, 106, 0, 0.02);
}

.role-card :deep(.el-card__body) {
  padding: 14px;
}

.permission-card :deep(.el-card__header) {
  padding: 16px 20px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  background: rgba(255, 106, 0, 0.02);
}

.permission-card :deep(.el-card__body) {
  padding: 20px;
}

.permission-card :deep(.el-tree-node__content) {
  height: 36px;
  border-radius: 4px;
  transition: all 0.2s ease;
}

.permission-card :deep(.el-tree-node__content:hover) {
  background: rgba(255, 106, 0, 0.06);
}

/* Dialog */
:deep(.el-dialog) {
  border-radius: 8px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
}

:deep(.el-dialog__header) {
  background: var(--primary-color);
  color: white;
  padding: 16px 20px;
  border-radius: 8px 8px 0 0;
}

:deep(.el-dialog__title) {
  color: white;
  font-weight: 600;
}

:deep(.el-dialog__body) {
  padding: 20px;
}

:deep(.el-dialog__footer) {
  padding: 14px 20px;
  border-top: 1px solid rgba(0, 0, 0, 0.05);
}

/* Responsive Design */
@media (max-width: 1200px) {
  .role-card {
    margin-bottom: 16px;
  }
}

@media (max-width: 768px) {
  .header-main {
    flex-direction: column;
    align-items: flex-start;
    padding: 16px 20px;
  }
  
  .header-left {
    width: 100%;
  }
  
  .header-actions {
    width: 100%;
  }
  
  .header-actions .el-button {
    flex: 1;
  }
  
  .role-stats {
    flex-direction: column;
    gap: 8px;
  }
  
  .permission-content {
    max-height: 300px;
  }
}

@media (max-width: 576px) {
  .header-icon {
    width: 40px;
    height: 40px;
  }
  
  .header-title {
    font-size: 18px;
  }
}
</style>