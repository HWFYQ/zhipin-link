import { createRouter, createWebHistory } from 'vue-router'
import { nextTick } from 'vue'
import { useUserStore } from '@/stores/user'

const Login = () => import('@/views/auth/Login.vue')
const Register = () => import('@/views/auth/Register.vue')
const NotFound = () => import('@/views/NotFound.vue')

const JobseekerLayout = () => import('@/layouts/JobseekerLayout.vue')
const JobseekerDashboard = () => import('@/views/jobseeker/Dashboard.vue')
const JobSearch = () => import('@/views/jobseeker/JobSearch.vue')
import JobDetail from '@/views/common/JobDetail.vue'
const MyApplications = () => import('@/views/jobseeker/MyApplications.vue')
const MyFavorites = () => import('@/views/jobseeker/MyFavorites.vue')
const MyResumes = () => import('@/views/jobseeker/MyResumes.vue')
const MyInterviews = () => import('@/views/jobseeker/MyInterviews.vue')
const Messages = () => import('@/views/jobseeker/Messages.vue')
const JobseekerProfile = () => import('@/views/jobseeker/Profile.vue')

const RecruiterLayout = () => import('@/layouts/RecruiterLayout.vue')
const RecruiterDashboard = () => import('@/views/recruiter/Dashboard.vue')
const MyCompany = () => import('@/views/recruiter/MyCompany.vue')
const JobManagement = () => import('@/views/recruiter/JobManagement.vue')
const ReceivedApplications = () => import('@/views/recruiter/ReceivedApplications.vue')
const InterviewManagement = () => import('@/views/recruiter/InterviewManagement.vue')
const RecruiterMessages = () => import('@/views/recruiter/Messages.vue')
const RecruiterProfile = () => import('@/views/recruiter/Profile.vue')

const AdminLayout = () => import('@/layouts/AdminLayout.vue')
const AdminDashboard = () => import('@/views/admin/Dashboard.vue')
const AdminUsers = () => import('@/views/admin/Users.vue')
const CompanyManagement = () => import('@/views/admin/CompanyManagement.vue')
const JobAudit = () => import('@/views/admin/JobAudit.vue')
const ApplicationStatistics = () => import('@/views/admin/ApplicationStatistics.vue')
const AdminSettings = () => import('@/views/admin/Settings.vue')
const AdminProfile = () => import('@/views/admin/Profile.vue')

const CompanyDetail = () => import('@/views/common/CompanyDetail.vue')
const InterviewDetail = () => import('@/views/common/InterviewDetail.vue')

const routes = [
  {
    path: '/',
    redirect: '/login',
    meta: {
      requiresAuth: false
    }
  },
  {
    path: '/login',
    name: 'login',
    component: Login,
    meta: {
      title: '登录',
      requiresAuth: false,
      hideForAuth: true
    }
  },
  {
    path: '/register',
    name: 'register',
    component: Register,
    meta: {
      title: '注册',
      requiresAuth: false,
      hideForAuth: true
    }
  },
  {
    path: '/job/:id',
    name: 'job-detail',
    component: JobDetail,
    meta: {
      title: '职位详情',
      requiresAuth: false
    }
  },
  {
    path: '/company/:id',
    name: 'company-detail',
    component: CompanyDetail,
    meta: {
      title: '企业详情',
      requiresAuth: false
    }
  },
  {
    path: '/jobseeker',
    component: JobseekerLayout,
    redirect: '/jobseeker/dashboard',
    meta: {
      requiresAuth: true,
      roles: ['jobseeker']
    },
    children: [
      {
        path: 'interview/:id',
        name: 'jobseeker-interview-detail',
        component: InterviewDetail,
        meta: {
          title: '面试详情',
          requiresAuth: true,
          roles: ['jobseeker']
        }
      },
      {
        path: 'dashboard',
        name: 'jobseeker-dashboard',
        component: JobseekerDashboard,
        meta: {
          title: '求职者首页',
          requiresAuth: true,
          roles: ['jobseeker']
        }
      },
      {
        path: 'job-search',
        name: 'job-search',
        component: JobSearch,
        meta: {
          title: '职位搜索',
          requiresAuth: true,
          roles: ['jobseeker']
        }
      },
      {
        path: 'my-applications',
        name: 'my-applications',
        component: MyApplications,
        meta: {
          title: '我的投递',
          requiresAuth: true,
          roles: ['jobseeker']
        }
      },
      {
        path: 'my-favorites',
        name: 'my-favorites',
        component: MyFavorites,
        meta: {
          title: '我的收藏',
          requiresAuth: true,
          roles: ['jobseeker']
        }
      },
      {
        path: 'my-resumes',
        name: 'my-resumes',
        component: MyResumes,
        meta: {
          title: '我的简历',
          requiresAuth: true,
          roles: ['jobseeker']
        }
      },
      {
        path: 'my-interviews',
        name: 'my-interviews',
        component: MyInterviews,
        meta: {
          title: '我的面试',
          requiresAuth: true,
          roles: ['jobseeker']
        }
      },
      {
        path: 'messages',
        name: 'jobseeker-messages',
        component: Messages,
        meta: {
          title: '消息中心',
          requiresAuth: true,
          roles: ['jobseeker']
        }
      },
      {
        path: 'profile',
        name: 'jobseeker-profile',
        component: JobseekerProfile,
        meta: {
          title: '个人资料',
          requiresAuth: true,
          roles: ['jobseeker']
        }
      }
    ]
  },
  {
    path: '/recruiter',
    component: RecruiterLayout,
    redirect: '/recruiter/dashboard',
    meta: {
      requiresAuth: true,
      roles: ['recruiter']
    },
    children: [
      {
        path: 'interview/:id',
        name: 'recruiter-interview-detail',
        component: InterviewDetail,
        meta: {
          title: '面试详情',
          requiresAuth: true,
          roles: ['recruiter']
        }
      },
      {
        path: 'dashboard',
        name: 'recruiter-dashboard',
        component: RecruiterDashboard,
        meta: {
          title: '招聘者首页',
          requiresAuth: true,
          roles: ['recruiter']
        }
      },
      {
        path: 'my-company',
        name: 'my-company',
        component: MyCompany,
        meta: {
          title: '我的企业',
          requiresAuth: true,
          roles: ['recruiter']
        }
      },
      {
        path: 'job-management',
        name: 'job-management',
        component: JobManagement,
        meta: {
          title: '职位管理',
          requiresAuth: true,
          roles: ['recruiter']
        }
      },
      {
        path: 'received-applications',
        name: 'received-applications',
        component: ReceivedApplications,
        meta: {
          title: '收到的投递',
          requiresAuth: true,
          roles: ['recruiter']
        }
      },
      {
        path: 'interview-management',
        name: 'interview-management',
        component: InterviewManagement,
        meta: {
          title: '面试安排',
          requiresAuth: true,
          roles: ['recruiter']
        }
      },
      {
        path: 'messages',
        name: 'recruiter-messages',
        component: RecruiterMessages,
        meta: {
          title: '消息中心',
          requiresAuth: true,
          roles: ['recruiter']
        }
      },
      {
        path: 'profile',
        name: 'recruiter-profile',
        component: RecruiterProfile,
        meta: {
          title: '个人资料',
          requiresAuth: true,
          roles: ['recruiter']
        }
      }
    ]
  },
  {
    path: '/admin',
    component: AdminLayout,
    redirect: '/admin/dashboard',
    meta: {
      requiresAuth: true,
      roles: ['admin']
    },
    children: [
      {
        path: 'dashboard',
        name: 'admin-dashboard',
        component: AdminDashboard,
        meta: {
          title: '管理员首页',
          requiresAuth: true,
          roles: ['admin']
        }
      },
      {
        path: 'users',
        name: 'admin-users',
        component: AdminUsers,
        meta: {
          title: '用户管理',
          requiresAuth: true,
          roles: ['admin']
        }
      },
      {
        path: 'companies',
        name: 'admin-companies',
        component: CompanyManagement,
        meta: {
          title: '企业管理',
          requiresAuth: true,
          roles: ['admin']
        }
      },
      {
        path: 'job-audit',
        name: 'admin-job-audit',
        component: JobAudit,
        meta: {
          title: '职位审核',
          requiresAuth: true,
          roles: ['admin']
        }
      },
      {
        path: 'application-statistics',
        name: 'admin-application-statistics',
        component: ApplicationStatistics,
        meta: {
          title: '投递统计',
          requiresAuth: true,
          roles: ['admin']
        }
      },
      {
        path: 'settings',
        name: 'admin-settings',
        component: AdminSettings,
        meta: {
          title: '系统设置',
          requiresAuth: true,
          roles: ['admin']
        }
      },
      {
        path: 'profile',
        name: 'admin-profile',
        component: AdminProfile,
        meta: {
          title: '个人资料',
          requiresAuth: true,
          roles: ['admin']
        }
      }
    ]
  },
  {
    path: '/interview/:id',
    redirect: to => {
      const userStore = useUserStore()
      const role = userStore.user?.role || 'jobseeker'
      return `/${role}/interview/${to.params.id}`
    }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: NotFound,
    meta: {
      title: '页面未找到',
      requiresAuth: false
    }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0, left: 0 }
  }
})

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()

  if (to.meta.title) {
    document.title = `${to.meta.title} - 智聘Link`
  }

  if (to.meta.requiresAuth) {
    if (userStore.token && !userStore.user) {
      try {
        await userStore.getUserInfo()
      } catch (error) {
        console.error('获取用户信息失败:', error)
        userStore.logout()
        next('/login')
        return
      }
    }

    if (!userStore.isLoggedIn) {
      next('/login')
      return
    }

    if (to.meta.roles && !to.meta.roles.includes(userStore.user?.role)) {
      const role = userStore.user?.role
      if (role === 'jobseeker') {
        next('/jobseeker/dashboard')
      } else if (role === 'recruiter') {
        next('/recruiter/dashboard')
      } else if (role === 'admin') {
        next('/admin/dashboard')
      } else {
        next('/login')
      }
      return
    }
  }

  if (to.meta.hideForAuth && userStore.isLoggedIn) {
    const role = userStore.user?.role
    if (role === 'jobseeker') {
      next('/jobseeker/dashboard')
    } else if (role === 'recruiter') {
      next('/recruiter/dashboard')
    } else if (role === 'admin') {
      next('/admin/dashboard')
    } else {
      next('/')
    }
    return
  }

  next()
})

router.afterEach((to, from) => {
  if (to.path !== from.path) {
    nextTick(() => {
      window.scrollTo({ top: 0, left: 0, behavior: 'instant' })
      const scrollEls = document.querySelectorAll('.el-main, .main-content')
      scrollEls.forEach(el => { el.scrollTop = 0 })
    })
  }
})

export default router
