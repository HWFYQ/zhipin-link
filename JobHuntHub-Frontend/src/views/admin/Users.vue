<template>
  <div class="admin-users">
    <el-tabs v-model="activeRole" @tab-change="handleRoleChange" class="role-tabs">
      <el-tab-pane
        v-for="item in roleOptions"
        :key="item.value"
        :label="item.label"
        :name="item.value"
      >
        <template #label>
          <span>{{ item.label }}</span>
          <el-badge
            v-if="roleCounts[item.value] !== undefined"
            :value="roleCounts[item.value]"
            :max="99"
            class="role-badge"
          />
        </template>
      </el-tab-pane>
    </el-tabs>

    <div class="stats-row">
      <el-popover placement="bottom" :width="180" trigger="hover">
        <template #reference>
          <div class="stat-box total-bg">
            <span class="stat-num">{{ total }}</span>
            <span class="stat-txt">总用户</span>
          </div>
        </template>
        <div class="tip-info"><p>注册用户总数</p><p>活跃: {{ Math.floor(total * 0.7) }}</p></div>
      </el-popover>
      <el-popover placement="bottom" :width="180" trigger="hover">
        <template #reference>
          <div class="stat-box jobseeker-bg">
            <span class="stat-num">{{ roleCounts.jobseeker }}</span>
            <span class="stat-txt">求职者</span>
          </div>
        </template>
        <div class="tip-info"><p>找工作的用户</p><p>占比: {{ total > 0 ? ((roleCounts.jobseeker / total) * 100).toFixed(1) : 0 }}%</p></div>
      </el-popover>
      <el-popover placement="bottom" :width="180" trigger="hover">
        <template #reference>
          <div class="stat-box recruiter-bg">
            <span class="stat-num">{{ roleCounts.recruiter }}</span>
            <span class="stat-txt">招聘者</span>
          </div>
        </template>
        <div class="tip-info"><p>企业招聘人员</p><p>占比: {{ total > 0 ? ((roleCounts.recruiter / total) * 100).toFixed(1) : 0 }}%</p></div>
      </el-popover>
      <el-popover placement="bottom" :width="180" trigger="hover">
        <template #reference>
          <div class="stat-box admin-bg">
            <span class="stat-num">{{ roleCounts.admin }}</span>
            <span class="stat-txt">管理员</span>
          </div>
        </template>
        <div class="tip-info"><p>系统管理人员</p><p>最高权限</p></div>
      </el-popover>
    </div>

    <div class="toolbar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索用户名、邮箱或企业名称"
        :prefix-icon="Search"
        clearable
        class="search-input"
        @input="handleSearch"
      />
      <div class="batch-actions" v-if="selectedUsers.length > 0">
        <el-button size="small" @click="handleBatchEnable" type="success">
          批量启用 ({{ selectedUsers.length }})
        </el-button>
        <el-button size="small" @click="handleBatchDisable" type="warning">
          批量禁用 ({{ selectedUsers.length }})
        </el-button>
      </div>
    </div>

    <el-table
      :data="userList"
      v-loading="loading"
      class="user-table"
      size="small"
      stripe
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="50" />
      <el-table-column label="头像" width="70">
        <template #default="{ row }">
          <el-popover placement="right" :width="280" trigger="hover">
            <template #reference>
              <el-avatar
                :src="row.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
                :size="40"
                class="user-avatar"
              />
            </template>
            <div class="avatar-popover">
              <el-avatar
                :src="row.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
                :size="80"
              />
              <div class="avatar-info">
                <h4>{{ row.username }}</h4>
                <p>{{ row.email }}</p>
                <el-tag :type="getRoleType(row.role)" size="small">{{ getRoleText(row.role) }}</el-tag>
              </div>
            </div>
          </el-popover>
        </template>
      </el-table-column>
      <el-table-column prop="username" label="用户名" min-width="130" />
      <el-table-column prop="email" label="邮箱" min-width="160" show-overflow-tooltip />
      <el-table-column label="角色" width="90">
        <template #default="{ row }">
          <el-tag :type="getRoleType(row.role)" size="small">
            {{ getRoleText(row.role) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="所属企业" min-width="150" show-overflow-tooltip>
        <template #default="{ row }">
          <span v-if="row.role === 'recruiter' && row.companyName" class="company-name">
            {{ row.companyName }}
          </span>
          <span v-else class="text-muted">—</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="注册时间" width="100">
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
            type="warning"
            size="small"
            @click="handleChangeRole(row)"
            v-if="row.role !== 'admin'"
          >
            角色
          </el-button>
          <el-button
            text
            :type="row.status === 1 ? 'danger' : 'success'"
            size="small"
            @click="handleToggleStatus(row)"
          >
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
          <el-popconfirm
            title="确定删除该用户吗？"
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
      @size-change="fetchUserList"
      @current-change="fetchUserList"
    />

    <el-drawer
      v-model="showDetailDrawer"
      :title="currentUser ? `${currentUser.username} 的详情` : '用户详情'"
      size="650px"
    >
      <div v-if="currentUser" class="user-detail">
        <div class="detail-header">
          <el-avatar
            :src="currentUser.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
            :size="80"
          />
          <div class="header-info">
            <h2 class="user-name">{{ currentUser.username }}</h2>
            <div class="user-tags">
              <el-tag :type="getRoleType(currentUser.role)">
                {{ getRoleText(currentUser.role) }}
              </el-tag>
              <el-tag :type="currentUser.status === 1 ? 'success' : 'danger'" size="small">
                {{ currentUser.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </div>
          </div>
        </div>

        <el-divider />

        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户名">
            {{ currentUser.username }}
          </el-descriptions-item>
          <el-descriptions-item label="邮箱">
            {{ currentUser.email }}
          </el-descriptions-item>
          <el-descriptions-item label="手机号">
            {{ currentUser.phone || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="角色">
            <el-tag :type="getRoleType(currentUser.role)">
              {{ getRoleText(currentUser.role) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="所属企业" v-if="currentUser.role === 'recruiter'">
            <span v-if="currentUser.companyName">{{ currentUser.companyName }}</span>
            <span v-else class="text-muted">未绑定企业</span>
          </el-descriptions-item>
          <el-descriptions-item label="注册时间">
            {{ formatDateTime(currentUser.createTime) }}
          </el-descriptions-item>
        </el-descriptions>

        <el-divider />

        <div v-if="currentUser.role === 'jobseeker' && userStats" class="stats-section">
          <h3 class="section-title">求职者统计</h3>
          <el-row :gutter="16" class="stats-grid">
            <el-col :span="12">
              <div class="stat-box">
                <div class="stat-value">{{ userStats.applicationCount || 0 }}</div>
                <div class="stat-label">投递数</div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="stat-box">
                <div class="stat-value">{{ userStats.interviewCount || 0 }}</div>
                <div class="stat-label">面试数</div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="stat-box">
                <div class="stat-value">{{ userStats.favoriteCount || 0 }}</div>
                <div class="stat-label">收藏数</div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="stat-box">
                <div class="stat-value">{{ userStats.resumeCount || 0 }}</div>
                <div class="stat-label">简历数</div>
              </div>
            </el-col>
          </el-row>
        </div>

        <div v-if="currentUser.role === 'recruiter' && userStats" class="stats-section">
          <h3 class="section-title">招聘者统计</h3>
          <el-row :gutter="16" class="stats-grid">
            <el-col :span="12">
              <div class="stat-box">
                <div class="stat-value">{{ userStats.companyCount || 0 }}</div>
                <div class="stat-label">企业数</div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="stat-box">
                <div class="stat-value">{{ userStats.jobCount || 0 }}</div>
                <div class="stat-label">职位数</div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="stat-box">
                <div class="stat-value">{{ userStats.receivedApplicationCount || 0 }}</div>
                <div class="stat-label">收到投递</div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="stat-box">
                <div class="stat-value">{{ userStats.interviewCount || 0 }}</div>
                <div class="stat-label">面试数</div>
              </div>
            </el-col>
          </el-row>
        </div>
      </div>
    </el-drawer>

    <el-dialog
      v-model="showRoleDialog"
      title="修改用户角色"
      width="450px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="roleFormRef"
        :model="roleForm"
        :rules="roleRules"
        label-width="80px"
      >
        <el-form-item label="用户名">
          <el-input :value="roleForm.username" disabled />
        </el-form-item>

        <el-form-item label="当前角色">
          <el-tag :type="getRoleType(roleForm.currentRole)">
            {{ getRoleText(roleForm.currentRole) }}
          </el-tag>
        </el-form-item>

        <el-form-item label="新角色" prop="newRole">
          <el-radio-group v-model="roleForm.newRole">
            <el-radio value="jobseeker">求职者</el-radio>
            <el-radio value="recruiter">招聘者</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-alert
          title="提示"
          type="warning"
          :closable="false"
          show-icon
        >
          修改角色后，用户的权限和功能将发生变化，请谨慎操作
        </el-alert>
      </el-form>

      <template #footer>
        <el-button @click="showRoleDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitRoleChange" :loading="changing">
          确认修改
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
  Check
} from '@element-plus/icons-vue'
import {
  getUserPageApi,
  updateUserStatusApi,
  updateUserRoleApi,
  deleteUserApi,
  getUserStatisticsApi
} from '@/api/user'

const loading = ref(false)
const changing = ref(false)
const userList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const activeRole = ref('all')
const showDetailDrawer = ref(false)
const showRoleDialog = ref(false)
const currentUser = ref(null)
const userStats = ref(null)
const selectedUsers = ref([])
const roleFormRef = ref(null)

const roleOptions = [
  { label: '全部', value: 'all' },
  { label: '求职者', value: 'jobseeker' },
  { label: '招聘者', value: 'recruiter' },
  { label: '管理员', value: 'admin' }
]

const roleCounts = computed(() => {
  const counts = {
    all: total.value,
    jobseeker: 0,
    recruiter: 0,
    admin: 0
  }
  userList.value.forEach(user => {
    if (counts[user.role] !== undefined) {
      counts[user.role]++
    }
  })
  return counts
})

const roleForm = reactive({
  id: null,
  username: '',
  currentRole: '',
  newRole: 'jobseeker'
})

const roleRules = {
  newRole: [
    { required: true, message: '请选择新角色', trigger: 'change' }
  ]
}

const fetchUserList = async () => {
  loading.value = true
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value
    }

    if (activeRole.value !== 'all') {
      params.role = activeRole.value
    }

    const res = await getUserPageApi(params)
    if (res.code === '200' || res.code === 200 || res.success) {
      userList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

const fetchUserStatistics = async (userId, role) => {
  if (role === 'admin') {
    userStats.value = null
    return
  }

  try {
    const res = await getUserStatisticsApi(userId)
    if (res.code === '200' || res.code === 200 || res.success) {
      userStats.value = res.data
    }
  } catch (error) {
    console.error('获取用户统计失败:', error)
    userStats.value = null
  }
}

const handleRoleChange = () => {
  currentPage.value = 1
  fetchUserList()
}

const handleSearch = () => {
  currentPage.value = 1
  fetchUserList()
}

const handleSelectionChange = (selection) => {
  selectedUsers.value = selection
}

const handleViewDetail = async (row) => {
  currentUser.value = row
  showDetailDrawer.value = true
  await fetchUserStatistics(row.id, row.role)
}

const handleChangeRole = (row) => {
  if (row.role === 'admin') {
    ElMessage.warning('管理员角色不可修改')
    return
  }

  Object.assign(roleForm, {
    id: row.id,
    username: row.username,
    currentRole: row.role,
    newRole: row.role === 'jobseeker' ? 'recruiter' : 'jobseeker'
  })
  showRoleDialog.value = true
}

const handleSubmitRoleChange = async () => {
  if (!roleFormRef.value) return

  await roleFormRef.value.validate(async (valid) => {
    if (!valid) return

    if (roleForm.currentRole === roleForm.newRole) {
      ElMessage.warning('新角色与当前角色相同')
      return
    }

    ElMessageBox.confirm(
      `确定要将用户 "${roleForm.username}" 的角色从 "${getRoleText(roleForm.currentRole)}" 修改为 "${getRoleText(roleForm.newRole)}" 吗？`,
      '确认修改',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    ).then(async () => {
      changing.value = true
      try {
        const res = await updateUserRoleApi({
          userId: roleForm.id,
          role: roleForm.newRole
        })

        if (res.code === '200' || res.code === 200 || res.success) {
          ElMessage.success('角色修改成功')
          showRoleDialog.value = false
          fetchUserList()
        } else {
          ElMessage.error(res.message || '角色修改失败')
        }
      } catch (error) {
        console.error('修改角色失败:', error)
        ElMessage.error('角色修改失败')
      } finally {
        changing.value = false
      }
    }).catch(() => {
      changing.value = false
    })
  })
}

const handleToggleStatus = (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '启用' : '禁用'

  ElMessageBox.confirm(
    `确定要${action}用户 "${row.username}" 吗？`,
    '确认操作',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const res = await updateUserStatusApi(row.id, newStatus)

      if (res.code === '200' || res.code === 200 || res.success) {
        ElMessage.success(`${action}成功`)
        fetchUserList()
      } else {
        ElMessage.error(res.message || `${action}失败`)
      }
    } catch (error) {
      console.error(`${action}用户失败:`, error)
      ElMessage.error(`${action}失败`)
    }
  }).catch(() => {})
}

const handleDelete = async (id) => {
  try {
    const res = await deleteUserApi(id)
    if (res.code === '200' || res.code === 200 || res.success) {
      ElMessage.success('删除成功')
      fetchUserList()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    console.error('删除用户失败:', error)
    ElMessage.error('删除失败')
  }
}

const handleBatchEnable = () => {
  ElMessageBox.confirm(
    `确定要启用选中的 ${selectedUsers.value.length} 个用户吗？`,
    '批量启用',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    }
  ).then(async () => {
    try {
      const promises = selectedUsers.value.map(user =>
        updateUserStatusApi(user.id, 1)
      )
      await Promise.all(promises)
      ElMessage.success('批量启用成功')
      fetchUserList()
    } catch (error) {
      console.error('批量启用失败:', error)
      ElMessage.error('批量启用失败')
    }
  }).catch(() => {})
}

const handleBatchDisable = () => {
  ElMessageBox.confirm(
    `确定要禁用选中的 ${selectedUsers.value.length} 个用户吗？`,
    '批量禁用',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const promises = selectedUsers.value.map(user =>
        updateUserStatusApi(user.id, 0)
      )
      await Promise.all(promises)
      ElMessage.success('批量禁用成功')
      fetchUserList()
    } catch (error) {
      console.error('批量禁用失败:', error)
      ElMessage.error('批量禁用失败')
    }
  }).catch(() => {})
}

const getRoleType = (role) => {
  const types = {
    jobseeker: 'primary',
    recruiter: 'success',
    admin: 'danger'
  }
  return types[role] || ''
}

const getRoleText = (role) => {
  const texts = {
    jobseeker: '求职者',
    recruiter: '招聘者',
    admin: '管理员'
  }
  return texts[role] || '未知'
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
  fetchUserList()
})
</script>

<style scoped>
.admin-users {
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
.stat-box.jobseeker-bg { background: linear-gradient(135deg, var(--primary-color) 0%, #ffb580 100%); }
.stat-box.recruiter-bg { background: linear-gradient(135deg, #e6a23c 0%, #f5c563 100%); }
.stat-box.admin-bg { background: linear-gradient(135deg, #909399 0%, #b3b8bd 100%); }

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

.batch-actions {
  display: flex;
  gap: 8px;
}

@media (max-width: 768px) {
  .stats-row { flex-wrap: wrap; }
  .stat-box { flex: 1 1 45%; }
  .toolbar { flex-direction: column; align-items: flex-start; }
  .search-input { width: 100%; }
}

.user-avatar {
  cursor: pointer;
  transition: all 0.3s ease;
}

.user-avatar:hover {
  transform: scale(1.1);
}

.avatar-popover {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar-info h4 {
  margin: 0 0 6px 0;
  font-size: 15px;
  color: #333;
}

.avatar-info p {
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

.role-tabs {
  margin-bottom: 16px;
  background: #fff;
  padding: 12px 16px 0;
  border-radius: 8px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.role-tabs :deep(.el-tabs__item) {
  display: flex;
  align-items: center;
  gap: 8px;
}

.role-badge {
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

.batch-actions {
  display: flex;
  gap: 8px;
}

.user-table {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.user-table :deep(.el-table__header) {
  background: #f5f7fa;
}

.user-table :deep(.el-table__header th) {
  font-weight: 600;
  color: #606266;
}

.user-table :deep(.el-table__row) {
  transition: all 0.2s ease;
}

.user-table :deep(.el-table__row:hover) {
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

.user-detail {
  padding: 10px 0;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 20px;
}

.header-info {
  flex: 1;
}

.user-name {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0 0 12px 0;
}

.user-tags {
  display: flex;
  gap: 8px;
}

.stats-section {
  margin-top: 24px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 16px 0;
  padding-bottom: 8px;
  border-bottom: 2px solid var(--primary-color);
}

.stats-grid {
  margin-top: 12px;
}

.stat-box {
  background: #f5f7fa;
  border-radius: 6px;
  padding: 16px;
  text-align: center;
  transition: all 0.3s ease;
}

.stat-box:hover {
  //background: #ecf5ff;
  transform: translateY(-2px);
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: var(--primary-color);
  margin-bottom: 6px;
}

.stat-label {
  font-size: 13px;
  color: #606266;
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
    content: "头像";
  }

  .el-table :deep(.el-table__cell:nth-child(2)::before) {
    content: "用户名";
  }

  .el-table :deep(.el-table__cell:nth-child(3)::before) {
    content: "昵称";
  }

  .el-table :deep(.el-table__cell:nth-child(4)::before) {
    content: "邮箱";
  }

  .el-table :deep(.el-table__cell:nth-child(5)::before) {
    content: "角色";
  }

  .el-table :deep(.el-table__cell:nth-child(6)::before) {
    content: "状态";
  }

  .el-table :deep(.el-table__cell:nth-child(7)::before) {
    content: "注册时间";
  }

  .el-table :deep(.el-table__cell:nth-child(8)::before) {
    content: "操作";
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

  .role-filter {
    flex-wrap: wrap;
    gap: 8px;
  }

  .role-filter .el-button {
    flex: 1;
    min-width: 80px;
  }
}
</style>
