<template>
  <div class="dashboard-container">
    <div class="dashboard-header">
      <div class="header-title">工作台</div>
      <div class="header-actions">
        <el-button 
          :type="dashboardStore.editMode ? 'primary' : 'default'" 
          size="small"
          @click="toggleEditMode"
        >
          <el-icon><component :is="dashboardStore.editMode ? 'Check' : 'Edit'" /></el-icon>
          {{ dashboardStore.editMode ? '完成编辑' : '自定义布局' }}
        </el-button>
        <el-button 
          v-if="dashboardStore.editMode" 
          size="small"
          @click="resetLayout"
        >
          <el-icon><Refresh /></el-icon>
          重置布局
        </el-button>
      </div>
    </div>
    
    <el-dialog 
      v-model="widgetSettingsVisible" 
      title="小部件设置" 
      width="400px"
    >
      <div class="widget-settings">
        <div 
          class="widget-item" 
          v-for="widget in dashboardStore.widgets" 
          :key="widget.id"
        >
          <div class="widget-info">
            <span>{{ widget.name }}</span>
          </div>
          <el-switch 
            v-model="widget.visible" 
            @change="handleWidgetToggle(widget.id)"
          />
        </div>
      </div>
      <template #footer>
        <el-button @click="widgetSettingsVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <div 
      v-if="dashboardStore.editMode" 
      class="edit-mode-tip"
    >
      <el-alert 
        title="编辑模式已开启" 
        type="info" 
        :closable="false"
      >
        <template #default>
          拖拽小部件可以调整顺序，点击右上角设置按钮可以显示/隐藏小部件。
          <el-button type="primary" link size="small" @click="widgetSettingsVisible = true">
            打开小部件设置
          </el-button>
        </template>
      </el-alert>
    </div>
    
    <draggable 
      v-model="dashboardWidgets" 
      item-key="id"
      :disabled="!dashboardStore.editMode"
      handle=".widget-handle"
      class="widgets-container"
    >
      <template #item="{ element, index }">
        <div 
          class="widget-wrapper"
          :class="{ 'edit-mode': dashboardStore.editMode }"
          :style="{ gridColumn: `span ${element.colSpan}` }"
        >
          <div 
            v-if="element.id === 'stats' && element.visible"
            class="widget-card"
          >
            <div v-if="dashboardStore.editMode" class="widget-handle">
              <el-icon><Rank /></el-icon>
              <span>统计卡片</span>
            </div>
            <el-row :gutter="20" class="stat-row">
              <el-col :span="6">
                <div class="stat-card today-punch" :class="{ 'not-punched': !hasPunched }">
                  <div class="stat-content">
                    <div class="stat-title">今日打卡</div>
                    <div class="stat-value">{{ todayPunchStatus }}</div>
                    <el-button 
                      v-if="!hasPunched" 
                      type="success" 
                      size="small" 
                      class="punch-btn"
                      @click="goToPunch"
                    >
                      去打卡
                    </el-button>
                  </div>
                  <div class="stat-icon">
                    <el-icon><Clock /></el-icon>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-card pending-approval">
                  <div class="stat-content">
                    <div class="stat-title">待办审批</div>
                    <div class="stat-value">{{ pendingCount }}</div>
                  </div>
                  <div class="stat-icon">
                    <el-icon><Document /></el-icon>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-card notices">
                  <div class="stat-content">
                    <div class="stat-title">未读公告</div>
                    <div class="stat-value">{{ noticeCount }}</div>
                  </div>
                  <div class="stat-icon">
                    <el-icon><Bell /></el-icon>
                  </div>
                </div>
              </el-col>
              <el-col :span="6">
                <div class="stat-card meetings">
                  <div class="stat-content">
                    <div class="stat-title">今日会议</div>
                    <div class="stat-value">{{ meetingCount }}</div>
                  </div>
                  <div class="stat-icon">
                    <el-icon><OfficeBuilding /></el-icon>
                  </div>
                </div>
              </el-col>
            </el-row>
          </div>
          
          <div 
            v-else-if="element.id === 'quickActions' && element.visible"
            class="widget-card"
          >
            <div v-if="dashboardStore.editMode" class="widget-handle">
              <el-icon><Rank /></el-icon>
              <span>快捷功能</span>
            </div>
            <el-card class="box-card">
              <template #header>
                <div class="card-header">
                  <span>快捷功能</span>
                </div>
              </template>
              <el-row :gutter="20">
                <el-col :span="4" v-for="item in quickActions" :key="item.path">
                  <router-link :to="item.path" class="quick-action">
                    <div class="type-icon" :style="{ background: item.color }">
                      <el-icon :size="32"><component :is="item.icon" /></el-icon>
                    </div>
                    <span>{{ item.name }}</span>
                  </router-link>
                </el-col>
              </el-row>
            </el-card>
          </div>
          
          <div 
            v-else-if="element.id === 'recentNotices' && element.visible"
            class="widget-card"
          >
            <div v-if="dashboardStore.editMode" class="widget-handle">
              <el-icon><Rank /></el-icon>
              <span>最近公告</span>
            </div>
            <el-card class="box-card">
              <template #header>
                <div class="card-header">
                  <span>最近公告</span>
                  <el-link type="primary" :underline="false" @click="$router.push('/notice/home-notice')">
                    更多
                  </el-link>
                </div>
              </template>
              <div class="notice-list" v-loading="noticeLoading">
                <div class="notice-item" v-for="item in recentNotices" :key="item.id" @click="viewNotice(item)">
                  <div class="notice-title" :title="item.title">
                    <el-tag v-if="item.level === 1" type="danger" size="small">重要</el-tag>
                    <el-tag v-else type="info" size="small">普通</el-tag>
                    <span class="title-text">{{ item.title }}</span>
                  </div>
                  <div class="notice-time">{{ formatDate(item.publishTime) }}</div>
                </div>
                <el-empty v-if="recentNotices.length === 0" description="暂无公告" />
              </div>
            </el-card>
          </div>
          
          <div 
            v-else-if="element.id === 'attendanceChart' && element.visible"
            class="widget-card"
          >
            <div v-if="dashboardStore.editMode" class="widget-handle">
              <el-icon><Rank /></el-icon>
              <span>考勤统计</span>
            </div>
            <el-card class="box-card">
              <template #header>
                <div class="card-header">
                  <span>本月考勤统计</span>
                </div>
              </template>
              <div ref="attendanceChart" class="chart-container" v-loading="chartLoading"></div>
            </el-card>
          </div>
          
          <div 
            v-else-if="element.id === 'todoList' && element.visible"
            class="widget-card"
          >
            <div v-if="dashboardStore.editMode" class="widget-handle">
              <el-icon><Rank /></el-icon>
              <span>待办事项</span>
            </div>
            <el-card class="box-card">
              <template #header>
                <div class="card-header">
                  <span>待办事项</span>
                </div>
              </template>
              <el-timeline>
                <el-timeline-item
                  v-for="(item, index) in todoList"
                  :key="index"
                  :type="item.status === 'done' ? 'primary' : 'warning'"
                  :timestamp="item.time"
                  placement="top"
                >
                  <el-card :shadow="item.status === 'done' ? 'never' : 'hover'" class="process-card">
                    <h4>{{ item.title }}</h4>
                    <p style="margin: 0; color: #909399; font-size: 13px;">
                      {{ item.description }}
                    </p>
                  </el-card>
                </el-timeline-item>
              </el-timeline>
            </el-card>
          </div>
        </div>
      </template>
    </draggable>
    
    <el-dialog v-model="noticeDetailVisible" title="公告详情" width="600px">
      <el-descriptions :column="2" border v-if="currentNotice">
        <el-descriptions-item label="发布人">{{ currentNotice.publisherName }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ formatDateTime(currentNotice.publishTime) }}</el-descriptions-item>
        <el-descriptions-item label="标题" :span="2">{{ currentNotice.title }}</el-descriptions-item>
      </el-descriptions>
      <el-divider content-position="left">公告内容</el-divider>
      <div class="notice-content" v-html="currentNotice?.content"></div>
      <template #footer>
        <el-button @click="noticeDetailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, reactive, watch } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import draggable from 'vuedraggable'
import { useDashboardStore } from '@/store/dashboard'
import { getTodayStatus, getStatistics, getStatisticsDetail } from '@/api/attendance'
import { getNoticeList } from '@/api/notice'
import { getUnreadCount } from '@/api/notice'
import { getStats } from '@/api/approval'

const router = useRouter()
const dashboardStore = useDashboardStore()

const todayPunchStatus = ref('未打卡')
const hasPunched = ref(false)
const morningPunched = ref(false)
const eveningPunched = ref(false)
const pendingCount = ref(0)
const noticeCount = ref(0)
const meetingCount = ref(0)
const attendanceChart = ref(null)
const chartLoading = ref(false)
const noticeLoading = ref(false)
const noticeDetailVisible = ref(false)
const currentNotice = ref(null)
const widgetSettingsVisible = ref(false)
let refreshTimer = null
let punchReminderTimer = null

const dashboardWidgets = computed({
  get: () => dashboardStore.visibleWidgets,
  set: (val) => {
    val.forEach((widget, index) => {
      const original = dashboardStore.widgets.find(w => w.id === widget.id)
      if (original) {
        original.order = index + 1
      }
    })
    dashboardStore.saveToLocalStorage()
  }
})

const quickActions = [
  { name: '打卡', icon: 'Clock', color: '#667eea', path: '/attendance/punch' },
  { name: '请假申请', icon: 'Calendar', color: '#409eff', path: '/approval/my-approval' },
  { name: '写日报', icon: 'EditPen', color: '#67c23a', path: '/report/daily' },
  { name: '会议室预约', icon: 'OfficeBuilding', color: '#e6a23c', path: '/meeting/reservation' },
  { name: '加班申请', icon: 'Timer', color: '#67c23a', path: '/approval/my-approval' },
  { name: '报销申请', icon: 'Money', color: '#f56c6c', path: '/approval/my-approval' }
]

const recentNotices = ref([])

const todoList = ref([])

const loadPunchStatus = async () => {
  try {
    const res = await getTodayStatus()
    if (res.code === 200) {
      morningPunched.value = res.data.morningPunched
      eveningPunched.value = res.data.eveningPunched
      hasPunched.value = morningPunched.value && eveningPunched.value
      
      if (morningPunched.value && eveningPunched.value) {
        todayPunchStatus.value = '已完成'
      } else if (morningPunched.value) {
        todayPunchStatus.value = '已上班'
      } else if (eveningPunched.value) {
        todayPunchStatus.value = '已下班'
      } else {
        todayPunchStatus.value = '未打卡'
      }
    }
  } catch (e) {
    console.error('Load punch status error:', e)
    hasPunched.value = false
    todayPunchStatus.value = '未打卡'
  }
}

const loadApprovalStats = async () => {
  try {
    const res = await getStats()
    if (res.code === 200) {
      pendingCount.value = res.data.pending || 0
    }
  } catch (e) {
    console.error('Load approval stats error:', e)
  }
}

const loadUnreadCount = async () => {
  try {
    const res = await getUnreadCount()
    if (res.code === 200) {
      noticeCount.value = res.data.total || 0
    }
  } catch (e) {
    console.error('Load unread count error:', e)
  }
}

const loadNotices = async () => {
  noticeLoading.value = true
  try {
    const res = await getNoticeList({ page: 1, size: 5, type: 2 })
    if (res.code === 200) {
      recentNotices.value = res.data.records || []
    }
  } catch (e) {
    console.error('Load notices error:', e)
  } finally {
    noticeLoading.value = false
  }
}

const viewNotice = (item) => {
  currentNotice.value = item
  noticeDetailVisible.value = true
}

const goToPunch = () => {
  router.push('/attendance/punch')
}

const startMidnightRefresh = () => {
  const checkMidnight = () => {
    const now = new Date()
    const hours = now.getHours()
    const minutes = now.getMinutes()
    const seconds = now.getSeconds()
    
    if (hours === 0 && minutes === 0 && seconds < 5) {
      loadPunchStatus()
    }
  }
  
  refreshTimer = setInterval(checkMidnight, 1000)
}

const setupPunchReminder = () => {
  const checkTime = () => {
    const now = new Date()
    const hours = now.getHours()
    const minutes = now.getMinutes()
    
    if (hours === 8 && minutes === 45 && !morningPunched.value) {
      showReminder('上班打卡提醒', '距离上班打卡还有15分钟，请记得打卡！')
    }
    
    if (hours === 17 && minutes === 45 && !eveningPunched.value) {
      showReminder('下班打卡提醒', '距离下班打卡还有15分钟，请记得打卡！')
    }
  }
  
  punchReminderTimer = setInterval(checkTime, 60000)
}

const showReminder = (title, message) => {
  ElMessage({
    message: message,
    type: 'warning',
    duration: 0,
    showClose: true
  })
  
  if ('Notification' in window) {
    if (Notification.permission === 'granted') {
      new Notification(title, { body: message })
    } else if (Notification.permission !== 'denied') {
      Notification.requestPermission()
    }
  }
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD') : '-'
}

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const initAttendanceChart = async () => {
  chartLoading.value = true
  try {
    const statsRes = await getStatistics({})
    const detailRes = await getStatisticsDetail({})
    
    const statsData = statsRes.code === 200 ? statsRes.data : {}
    const detailData = detailRes.code === 200 ? detailRes.data : []
    
    const chart = echarts.init(attendanceChart.value)
    
    const dates = []
    const normalData = []
    const lateData = []
    const earlyData = []
    
    const today = dayjs()
    const daysInMonth = today.daysInMonth()
    
    for (let i = 1; i <= daysInMonth; i++) {
      dates.push(i + '号')
      const dayDate = today.date(i)
      const dayOfWeek = dayDate.day()
      
      if (dayOfWeek === 0 || dayOfWeek === 6) {
        normalData.push(0)
        lateData.push(0)
        earlyData.push(0)
      } else {
        const record = detailData.find(d => dayjs(d.date).date() === i)
        if (record) {
          normalData.push(record.status === 1 ? 1 : 0)
          lateData.push(record.status === 2 ? 1 : 0)
          earlyData.push(record.status === 3 ? 1 : 0)
        } else {
          normalData.push(1)
          lateData.push(0)
          earlyData.push(0)
        }
      }
    }
    
    chart.setOption({
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        }
      },
      legend: {
        data: ['出勤', '迟到', '早退', '旷工']
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: dates
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          name: '出勤',
          type: 'bar',
          stack: 'total',
          data: normalData,
          itemStyle: { color: '#67c23a' }
        },
        {
          name: '迟到',
          type: 'bar',
          stack: 'total',
          data: lateData,
          itemStyle: { color: '#e6a23c' }
        },
        {
          name: '早退',
          type: 'bar',
          stack: 'total',
          data: earlyData,
          itemStyle: { color: '#f56c6c' }
        },
        {
          name: '旷工',
          type: 'bar',
          stack: 'total',
          data: [],
          itemStyle: { color: '#909399' }
        }
      ]
    })
    
    window.addEventListener('resize', () => chart.resize())
  } catch (e) {
    console.error('Init chart error:', e)
  } finally {
    chartLoading.value = false
  }
}

const loadTodoList = () => {
  todoList.value = [
    { title: '提交日报', description: '今日工作内容汇报', time: '今天 18:00', status: 'pending' },
    { title: '审批请假申请', description: '待处理的审批申请', time: '今天 17:00', status: 'pending' },
    { title: '参加部门会议', description: '季度工作总结会议', time: '明天 09:00', status: 'pending' }
  ]
}

const toggleEditMode = () => {
  dashboardStore.toggleEditMode()
}

const resetLayout = () => {
  ElMessageBox.confirm('确定要重置为默认布局吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    dashboardStore.resetToDefault()
    ElMessage.success('布局已重置')
  }).catch(() => {})
}

const handleWidgetToggle = (widgetId) => {
  dashboardStore.toggleWidgetVisibility(widgetId)
}

onMounted(() => {
  loadPunchStatus()
  loadApprovalStats()
  loadUnreadCount()
  loadNotices()
  initAttendanceChart()
  loadTodoList()
  startMidnightRefresh()
  setupPunchReminder()
})

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
  if (punchReminderTimer) {
    clearInterval(punchReminderTimer)
    punchReminderTimer = null
  }
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  .dashboard-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    .header-title {
      font-size: 20px;
      font-weight: bold;
      color: #303133;
    }
    
    .header-actions {
      display: flex;
      gap: 10px;
    }
  }
  
  .edit-mode-tip {
    margin-bottom: 20px;
  }
  
  .widget-settings {
    .widget-item {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px 0;
      border-bottom: 1px solid #ebeef5;
      
      &:last-child {
        border-bottom: none;
      }
      
      .widget-info {
        font-size: 14px;
        color: #303133;
      }
    }
  }
  
  .widgets-container {
    display: grid;
    grid-template-columns: repeat(24, 1fr);
    gap: 20px;
    
    .widget-wrapper {
      position: relative;
      grid-column: span 24;
      
      &.edit-mode {
        border: 2px dashed #dcdfe6;
        border-radius: 8px;
        padding: 8px;
        
        &:hover {
          border-color: #409eff;
        }
      }
      
      .widget-handle {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 8px 12px;
        margin-bottom: 8px;
        background-color: #f5f7fa;
        border-radius: 4px;
        cursor: move;
        font-size: 13px;
        color: #606266;
        
        .el-icon {
          font-size: 16px;
        }
      }
      
      .widget-card {
        width: 100%;
      }
    }
  }
  
  .stat-row {
    margin-bottom: 20px;
    
    .stat-card {
      border-radius: 8px;
      padding: 20px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      color: #fff;
      
      .stat-content {
        .stat-title {
          font-size: 14px;
          opacity: 0.9;
        }
        .stat-value {
          font-size: 32px;
          font-weight: bold;
          margin-top: 8px;
        }
        .punch-btn {
          margin-top: 10px;
          background-color: #67c23a;
          border-color: #67c23a;
          
          &:hover {
            background-color: #85ce61;
            border-color: #85ce61;
          }
        }
      }
      
      .stat-icon {
        font-size: 48px;
        opacity: 0.5;
      }
      
      &.today-punch {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }
      
      &.pending-approval {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      }
      
      &.notices {
        background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      }
      
      &.meetings {
        background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
      }
    }
  }
  
  .box-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
    }
    
    .quick-action {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 20px;
      text-decoration: none;
      border: 1px solid #ebeef5;
      border-radius: 8px;
      transition: all 0.3s;
      color: #606266;
      
      &:hover {
        border-color: #409eff;
        box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
      }
      
      .type-icon {
        width: 64px;
        height: 64px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        margin-bottom: 12px;
      }
    }
    
    .notice-list {
      .notice-item {
        padding: 12px 0;
        border-bottom: 1px solid #ebeef5;
        cursor: pointer;
        transition: background-color 0.3s;
        
        &:last-child {
          border-bottom: none;
        }
        
        &:hover {
          background-color: #f5f7fa;
        }
        
        .notice-title {
          display: flex;
          align-items: center;
          margin-bottom: 8px;
          
          .el-tag {
            margin-right: 8px;
          }
          
          .title-text {
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            color: #303133;
          }
        }
        
        .notice-time {
          font-size: 12px;
          color: #909399;
        }
      }
    }
    
    .chart-container {
      height: 300px;
    }
  }
  
  .process-card {
    margin: 0;
  }
  
  .notice-content {
    line-height: 1.8;
    color: #303133;
    white-space: pre-wrap;
  }
}

.sortable-ghost {
  opacity: 0.5;
  background-color: #f5f7fa;
}

.sortable-chosen {
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
}
</style>
