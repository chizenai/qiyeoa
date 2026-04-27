import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const Placeholder = () => import('@/views/placeholder/index.vue')

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    meta: { hidden: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      }
    ]
  },
  {
    path: '/attendance',
    component: () => import('@/layout/index.vue'),
    redirect: '/attendance/punch',
    meta: { title: '考勤管理', icon: 'Clock' },
    children: [
      {
        path: 'punch',
        name: 'Punch',
        component: () => import('@/views/attendance/punch.vue'),
        meta: { title: '打卡', icon: 'Promotion' }
      },
      {
        path: 'schedule',
        name: 'Schedule',
        component: () => import('@/views/attendance/schedule.vue'),
        meta: { title: '考勤排班', icon: 'Calendar' }
      },
      {
        path: 'statistics',
        name: 'AttendanceStatistics',
        component: () => import('@/views/attendance/statistics.vue'),
        meta: { title: '考勤统计', icon: 'DataLine' }
      },
      {
        path: 'report',
        name: 'AttendanceReport',
        component: () => import('@/views/attendance/report.vue'),
        meta: { title: '报表导出', icon: 'Download' }
      }
    ]
  },
  {
    path: '/approval',
    component: () => import('@/layout/index.vue'),
    redirect: '/approval/my-approval',
    meta: { title: '审批管理', icon: 'Document' },
    children: [
      {
        path: 'my-approval',
        name: 'MyApproval',
        component: () => import('@/views/approval/my-approval.vue'),
        meta: { title: '我的审批', icon: 'List' }
      },
      {
        path: 'pending',
        name: 'PendingApproval',
        component: () => import('@/views/approval/pending.vue'),
        meta: { title: '待办审批', icon: 'Warning' }
      },
      {
        path: 'history',
        name: 'ApprovalHistory',
        component: () => import('@/views/approval/history.vue'),
        meta: { title: '历史记录', icon: 'Timer' }
      },
      {
        path: 'process',
        name: 'ApprovalProcess',
        component: () => import('@/views/approval/process.vue'),
        meta: { title: '流程管理', icon: 'Operation' }
      }
    ]
  },
  {
    path: '/notice',
    component: () => import('@/layout/index.vue'),
    redirect: '/notice/dept-notice',
    meta: { title: '公告通知', icon: 'Bell' },
    children: [
      {
        path: 'dept-notice',
        name: 'DeptNotice',
        component: () => import('@/views/notice/dept-notice.vue'),
        meta: { title: '部门通知', icon: 'OfficeBuilding' }
      },
      {
        path: 'home-notice',
        name: 'HomeNotice',
        component: () => import('@/views/notice/home-notice.vue'),
        meta: { title: '首页公告', icon: 'Megaphone' }
      },
      {
        path: 'message',
        name: 'Message',
        component: () => import('@/views/notice/message.vue'),
        meta: { title: '消息提醒', icon: 'ChatDotRound' }
      }
    ]
  },
  {
    path: '/report',
    component: () => import('@/layout/index.vue'),
    redirect: '/report/daily',
    meta: { title: '工作报告', icon: 'EditPen' },
    children: [
      {
        path: 'daily',
        name: 'DailyReport',
        component: () => import('@/views/report/daily.vue'),
        meta: { title: '日报', icon: 'Document' }
      },
      {
        path: 'weekly',
        name: 'WeeklyReport',
        component: () => import('@/views/report/weekly.vue'),
        meta: { title: '周报', icon: 'Notebook' }
      },
      {
        path: 'monthly',
        name: 'MonthlyReport',
        component: () => import('@/views/report/monthly.vue'),
        meta: { title: '月报', icon: 'Reading' }
      }
    ]
  },
  {
    path: '/meeting',
    component: () => import('@/layout/index.vue'),
    redirect: '/meeting/reservation',
    meta: { title: '会议室管理', icon: 'OfficeBuilding' },
    children: [
      {
        path: 'reservation',
        name: 'MeetingReservation',
        component: () => import('@/views/meeting/reservation.vue'),
        meta: { title: '会议室预约', icon: 'Calendar' }
      },
      {
        path: 'my-reservation',
        name: 'MyMeetingReservation',
        component: () => import('@/views/meeting/my-reservation.vue'),
        meta: { title: '我的预约', icon: 'List' }
      },
      {
        path: 'statistics',
        name: 'MeetingStatistics',
        component: () => import('@/views/meeting/statistics.vue'),
        meta: { title: '使用统计', icon: 'DataLine' }
      }
    ]
  },
  {
    path: '/knowledge',
    component: () => import('@/layout/index.vue'),
    redirect: '/knowledge/index',
    meta: { title: '知识库', icon: 'Reading' },
    children: [
      {
        path: 'index',
        name: 'KnowledgeList',
        component: () => import('@/views/knowledge/index.vue'),
        meta: { title: '知识文章', icon: 'Document' }
      },
      {
        path: 'faq',
        name: 'KnowledgeFAQ',
        component: () => import('@/views/knowledge/faq.vue'),
        meta: { title: '常见问题', icon: 'QuestionFilled' }
      }
    ]
  },
  {
    path: '/document',
    component: () => import('@/layout/index.vue'),
    redirect: '/document/index',
    meta: { title: '文档管理', icon: 'FolderOpened' },
    children: [
      {
        path: 'index',
        name: 'DocumentList',
        component: () => import('@/views/document/index.vue'),
        meta: { title: '文档列表', icon: 'List' }
      },
      {
        path: 'share',
        name: 'DocumentShare',
        component: () => import('@/views/document/share.vue'),
        meta: { title: '共享文档', icon: 'Share' }
      }
    ]
  },
  {
    path: '/system',
    component: () => import('@/layout/index.vue'),
    redirect: '/system/user',
    meta: { title: '系统管理', icon: 'Setting' },
    children: [
      {
        path: 'user',
        name: 'UserManage',
        component: () => import('@/views/system/user.vue'),
        meta: { title: '员工管理', icon: 'User' }
      },
      {
        path: 'dept',
        name: 'DeptManage',
        component: () => import('@/views/system/dept.vue'),
        meta: { title: '部门架构', icon: 'OfficeBuilding' }
      },
      {
        path: 'role',
        name: 'RoleManage',
        component: () => import('@/views/system/role.vue'),
        meta: { title: '角色管理', icon: 'UserFilled' }
      },
      {
        path: 'position',
        name: 'PositionManage',
        component: () => import('@/views/system/position.vue'),
        meta: { title: '岗位设置', icon: 'Briefcase' }
      },
      {
        path: 'archive',
        name: 'ArchiveManage',
        component: () => import('@/views/system/archive.vue'),
        meta: { title: '人员档案', icon: 'Folder' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  const token = localStorage.getItem('token')
  
  if (to.path === '/login') {
    if (token) {
      next('/')
    } else {
      next()
    }
  } else {
    if (token) {
      if (!userStore.userInfo.id) {
        userStore.getUserInfo()
      }
      next()
    } else {
      next('/login')
    }
  }
})

export default router
