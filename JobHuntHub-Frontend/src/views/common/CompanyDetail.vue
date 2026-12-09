<template>
  <div class="company-detail-wrapper">
    <div class="company-detail">
      <div v-loading="loading" class="detail-container">
        <el-row :gutter="24" v-if="companyInfo">
        <el-col :xs="24" :sm="24" :md="16" :lg="16">
          <el-card class="company-header-card">
            <div class="company-header">
              <img 
                :src="companyInfo.logo || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" 
                class="company-logo"
                alt="logo"
              />
              <div class="company-main">
                <div class="company-name-row">
                  <h1 class="company-name">{{ companyInfo.name }}</h1>
                  <el-tag 
                    v-if="companyInfo.certificationStatus === 'certified'" 
                    type="primary" 
                    size="small"
                    class="cert-tag"
                  >
                    <el-icon><CircleCheckFilled /></el-icon>
                    已认证
                  </el-tag>
                </div>
                <div class="company-meta">
                  <span class="meta-tag"><el-icon><OfficeBuilding /></el-icon>{{ companyInfo.industry || '未知行业' }}</span>
                  <span class="meta-tag"><el-icon><User /></el-icon>{{ companyInfo.scale || '未知规模' }}</span>
                </div>
              </div>
            </div>
          </el-card>

          <el-card class="section-card">
            <template #header>
              <h3 class="card-title"><el-icon><Reading /></el-icon>企业简介</h3>
            </template>
            <div class="intro-content" v-html="companyInfo.introduction || '暂无企业简介'"></div>
          </el-card>

          <el-card class="section-card">
            <template #header>
              <h3 class="card-title"><el-icon><TrophyBase /></el-icon>企业文化</h3>
            </template>
            <div class="culture-grid">
              <div class="culture-item" v-for="(item, index) in companyCulture" :key="index">
                <div class="culture-icon">
                  <el-icon><TrophyBase /></el-icon>
                </div>
                <div class="culture-content">
                  <div class="culture-title">{{ item.title }}</div>
                  <div class="culture-desc">{{ item.desc }}</div>
                </div>
              </div>
            </div>
          </el-card>

          <el-card class="section-card">
            <template #header>
              <h3 class="card-title"><el-icon><Clock /></el-icon>发展历程</h3>
            </template>
            <el-timeline>
              <el-timeline-item
                v-for="(event, index) in companyTimeline"
                :key="index"
                :timestamp="event.year"
                placement="top"
                :type="index === 0 ? 'primary' : ''"
              >
                <div class="timeline-content">
                  <h4>{{ event.title }}</h4>
                  <p>{{ event.desc }}</p>
                </div>
              </el-timeline-item>
            </el-timeline>
          </el-card>

          <el-card class="section-card">
            <template #header>
              <div class="card-header-row">
                <h3 class="card-title"><el-icon><Briefcase /></el-icon>在招职位</h3>
                <span class="job-count">{{ total }} 个</span>
              </div>
            </template>
            
            <div v-if="jobList.length > 0" class="jobs-list">
              <div 
                v-for="job in jobList" 
                :key="job.id"
                class="job-card"
                @click="handleViewJob(job.id)"
              >
                <div class="job-header">
                  <h3 class="job-title">{{ job.title }}</h3>
                  <div class="job-salary">{{ job.salaryMin }}-{{ job.salaryMax }}K</div>
                </div>
                <div class="job-tags">
                  <el-tag size="small">{{ job.location }}</el-tag>
                  <el-tag size="small" type="info">{{ job.experience }}</el-tag>
                  <el-tag size="small" type="warning">{{ job.education }}</el-tag>
                  <el-tag size="small" plain>{{ job.type }}</el-tag>
                </div>
                <div class="job-stats">
                  <span><el-icon><View /></el-icon> {{ job.viewCount || 0 }}</span>
                  <span><el-icon><Document /></el-icon> {{ job.applicationCount || 0 }}</span>
                </div>
              </div>
            </div>

            <el-empty v-else description="暂无在招职位" />

            <el-pagination
              v-if="total > pageSize"
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :total="total"
              :page-sizes="[6, 12, 24]"
              layout="total, sizes, prev, pager, next"
              class="jobs-pagination"
              @size-change="fetchJobList"
              @current-change="fetchJobList"
            />
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="24" :md="8" :lg="8">
          <el-card class="stats-card">
            <template #header>
              <h3 class="card-title">企业数据</h3>
            </template>
            <div class="stats-grid">
              <div class="stat-item">
                <div class="stat-icon jobs">
                  <el-icon><Briefcase /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ companyStats.activeJobs }}</div>
                  <div class="stat-label">在招职位</div>
                </div>
              </div>
              <div class="stat-item">
                <div class="stat-icon views">
                  <el-icon><View /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ companyStats.totalViews }}</div>
                  <div class="stat-label">总浏览</div>
                </div>
              </div>
              <div class="stat-item">
                <div class="stat-icon applications">
                  <el-icon><Document /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ companyStats.totalApplications }}</div>
                  <div class="stat-label">总投递</div>
                </div>
              </div>
              <div class="stat-item">
                <div class="stat-icon followers">
                  <el-icon><Star /></el-icon>
                </div>
                <div class="stat-info">
                  <div class="stat-value">{{ companyStats.followers }}</div>
                  <div class="stat-label">关注数</div>
                </div>
              </div>
            </div>
          </el-card>


          <el-card class="info-card">
            <template #header>
              <h3 class="card-title">企业信息</h3>
            </template>
            
            <div class="info-list">
              <div class="info-item" v-if="companyInfo.phone">
                <div class="info-icon">
                  <el-icon><Phone /></el-icon>
                </div>
                <div class="info-content">
                  <div class="info-label">联系电话</div>
                  <div class="info-value">{{ companyInfo.phone }}</div>
                </div>
              </div>

              <div class="info-item" v-if="companyInfo.email">
                <div class="info-icon">
                  <el-icon><Message /></el-icon>
                </div>
                <div class="info-content">
                  <div class="info-label">联系邮箱</div>
                  <div class="info-value">{{ companyInfo.email }}</div>
                </div>
              </div>

              <div class="info-item" v-if="companyInfo.address">
                <div class="info-icon">
                  <el-icon><Location /></el-icon>
                </div>
                <div class="info-content">
                  <div class="info-label">企业地址</div>
                  <div class="info-value">{{ companyInfo.address }}</div>
                </div>
              </div>

              <div class="info-item" v-if="companyInfo.website">
                <div class="info-icon">
                  <el-icon><Link /></el-icon>
                </div>
                <div class="info-content">
                  <div class="info-label">企业官网</div>
                  <div class="info-value">
                    <a :href="companyInfo.website" target="_blank" class="website-link">
                      {{ companyInfo.website }}
                    </a>
                  </div>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-empty v-else-if="!loading" description="企业不存在或已被删除" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  CircleCheckFilled,
  Phone,
  Message,
  Location,
  Link,
  View,
  Document,
  Briefcase,
  Star,
  TrophyBase,
  OfficeBuilding,
  User,
  Reading,
  Clock
} from '@element-plus/icons-vue'
import { getCompanyByIdApi } from '@/api/company'
import { getJobPageApi } from '@/api/job'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const companyInfo = ref(null)
const jobList = ref([])
const currentPage = ref(1)
const pageSize = ref(6)
const total = ref(0)

const companyStats = ref({
  activeJobs: 28,
  totalViews: 15234,
  totalApplications: 892,
  followers: 1567
})

const companyCulture = ref([
  { title: '创新驱动', desc: '鼓励创新思维，推动技术发展' },
  { title: '开放包容', desc: '尊重多元化，倡导开放沛围' },
  { title: '客户至上', desc: '以客户为中心，提供优质服务' },
  { title: '团队协作', desc: '强调团队精神，共同成长' }
])

const companyTimeline = ref([
  { year: '2025', title: '业务拓展', desc: '开设多个新业务线，员工规模突破1000人' },
  { year: '2023', title: '上市上线', desc: '成功在主板上市，开启新的发展篇章' },
  { year: '2021', title: 'B轮融资', desc: '获得知名投资机构B轮投资' },
  { year: '2019', title: '公司成立', desc: '公司正式成立，开始创业之路' }
])

const fetchCompanyInfo = async () => {
  const companyId = route.params.id
  if (!companyId) {
    ElMessage.error('企业ID不能为空')
    return
  }

  loading.value = true
  try {
    const res = await getCompanyByIdApi(companyId)
    if ((res.code === '200' || res.code === 200 || res.success) && res.data) {
      companyInfo.value = res.data
      fetchJobList()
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

const fetchJobList = async () => {
  if (!companyInfo.value) return

  try {
    const res = await getJobPageApi({
      current: currentPage.value,
      size: pageSize.value,
      companyId: companyInfo.value.id,
      status: 'active'
    })
    
    if (res.code === '200' || res.code === 200 || res.success) {
      jobList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取职位列表失败:', error)
  }
}

const handleViewJob = (jobId) => {
  router.push(`/job/${jobId}`)
}

onMounted(() => {
  fetchCompanyInfo()
})
</script>

<style scoped>
.company-detail-wrapper {
  padding: 24px;
  min-height: calc(100vh - 60px);
  background: #f5f7fa;
}

.company-detail {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0;
}

  .detail-container {
    min-height: 100%;
  }

  .company-header-card {
    margin-bottom: 16px;
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    transition: all 0.3s ease;
  }

  .company-header-card:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  }

  .stats-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .stat-item {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 12px;
    background: #fafafa;
    border-radius: 8px;
    transition: all 0.3s ease;
  }

  .stat-icon {
    width: 40px;
    height: 40px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 18px;
    color: white;
    flex-shrink: 0;
  }

  .stat-icon.jobs {
    background: var(--primary-color);
  }

  .stat-icon.views {
    background: var(--primary-color);
  }

  .stat-icon.applications {
    background: #e6a23c;
  }

  .stat-icon.followers {
    background: #f56c6c;
  }

  .stat-item:hover {
    background: #f0f9ff;
    transform: translateY(-1px);
  }

  .stat-info {
    flex: 1;
  }

  .stat-value {
    font-size: 20px;
    font-weight: 700;
    color: #333;
    line-height: 1.2;
  }

  .stat-label {
    font-size: 12px;
    color: #999;
    margin-top: 2px;
  }

  .stats-card {
    margin-bottom: 16px;
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    position: sticky;
    top: 80px;
  }

  .company-header {
    display: flex;
    align-items: center;
    gap: 20px;
  }

  .company-logo {
    width: 90px;
    height: 90px;
    border-radius: 12px;
    object-fit: cover;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    flex-shrink: 0;
  }

  .company-main {
    flex: 1;
  }

  .company-name-row {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 12px;
  }

  .company-name {
    font-size: 22px;
    font-weight: 700;
    color: #333;
    margin: 0;
  }

  .cert-tag {
    flex-shrink: 0;
  }

  .company-meta {
    display: flex;
    gap: 16px;
    flex-wrap: wrap;
  }

  .meta-tag {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 13px;
    color: #666;
    padding: 6px 12px;
    background: #f5f7fa;
    border-radius: 6px;
  }

  .meta-tag .el-icon {
    color: var(--primary-color);
    font-size: 14px;
  }

  .section-card {
    margin-bottom: 16px;
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    transition: all 0.3s ease;
  }

  .section-card:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  }

  .card-title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin: 0;
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .card-title .el-icon {
    color: var(--primary-color);
    font-size: 18px;
  }

  .card-header-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .job-count {
    font-size: 14px;
    color: #999;
  }

  .intro-content {
    line-height: 1.8;
    color: #666;
    font-size: 14px;
  }

  .culture-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .culture-item {
    display: flex;
    gap: 12px;
    padding: 14px;
    background: #fafafa;
    border-radius: 8px;
    transition: all 0.3s ease;
    border: 1px solid #f0f0f0;
  }

  .culture-item:hover {
    background: #f0f9ff;
    border-color: #91caff;
    transform: translateX(2px);
  }

  .culture-icon {
    width: 36px;
    height: 36px;
    background: linear-gradient(135deg, var(--primary-color), var(--primary-hover));
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-size: 18px;
    flex-shrink: 0;
  }

  .culture-content {
    flex: 1;
  }

  .culture-title {
    font-size: 14px;
    font-weight: 600;
    color: #333;
    margin-bottom: 4px;
  }

  .culture-desc {
    font-size: 12px;
    color: #999;
    line-height: 1.5;
  }

  .timeline-content h4 {
    font-size: 15px;
    font-weight: 600;
    color: #333;
    margin: 0 0 8px 0;
  }

  .timeline-content p {
    font-size: 13px;
    color: #666;
    margin: 0;
    line-height: 1.6;
  }

  .jobs-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .job-card {
    padding: 14px;
    background: #fafafa;
    border-radius: 10px;
    cursor: pointer;
    transition: all 0.3s ease;
    margin-bottom: 0;
    border: 1px solid #f0f0f0;
  }

  .job-card:hover {
    background: #f0f9ff;
    border-color: #91caff;
    transform: translateX(4px);
  }

  .job-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 10px;
  }

  .job-title {
    font-size: 15px;
    font-weight: 600;
    color: #333;
    margin: 0;
    flex: 1;
  }

  .job-salary {
    font-size: 18px;
    font-weight: 700;
    color: var(--accent-color);
    flex-shrink: 0;
  }

  .job-tags {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
    margin-bottom: 10px;
  }

  .job-stats {
    display: flex;
    gap: 16px;
    font-size: 12px;
    color: #999;
  }

  .job-stats span {
    display: flex;
    align-items: center;
    gap: 4px;
  }

  .job-stats .el-icon {
    font-size: 14px;
  }

  .jobs-pagination {
    margin-top: 20px;
    display: flex;
    justify-content: center;
  }

  .info-card {
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
    transition: all 0.3s ease;
  }

  .info-card:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  }

.info-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.info-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: #fafafa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.info-item:hover {
  background: #f0f0f0;
}

.info-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background: var(--primary-color);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 20px;
  flex-shrink: 0;
}

.info-content {
  flex: 1;
  min-width: 0;
}

.info-label {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}

.info-value {
  font-size: 14px;
  color: #333;
  word-break: break-all;
}

.website-link {
  color: var(--primary-color);
  text-decoration: none;
  transition: all 0.3s ease;
}

.website-link:hover {
  color: var(--primary-hover);
  text-decoration: underline;
}

@media (max-width: 768px) {
  .company-detail-wrapper {
    padding: 16px;
  }
  
  .company-header {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .company-logo {
    width: 100px;
    height: 100px;
  }
  
  .company-name {
    font-size: 24px;
  }
  
  .company-name-row {
    flex-direction: column;
    align-items: center;
  }
  
  .company-tags {
    justify-content: center;
  }
  
  .job-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .job-salary {
    margin-left: 0;
  }
  
  .info-card {
    position: static;
  }
}
</style>
