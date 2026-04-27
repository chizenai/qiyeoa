<template>
  <div class="dashboard-container">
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
    
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <span>快捷功能</span>
            </div>
          </template>
          <el-row :gutter="20">
            <el-col :span="4" v-for="item in quickActions" :key="item.path">
              <router-link :to="item.path" class="quick-action">
                <el-icon class="action-icon"><component :is="item.icon" /></el-icon>
                <span>{{ item.name }}</span>
              </router-link>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <span>最近公告</span>
              <el-link type="primary" :underline="false" @click="$router.push('/notice/home-notice')">
                更多
              </el-link>
            </div>
          </template>
          <div class="notice-list">
            <div class="notice-item" v-for="item in recentNotices" :key="item.id">
              <div class="notice-title" :title="item.title">
                <el-tag v-if="item.level === 1" type="danger" size="small">重要</el-tag>
                <el-tag v-else type="info" size="small">普通</el-tag>
                <span class="title-text">{{ item.title }}</span>
              </div>
              <div class="notice-time">{{ item.createTime }}</div>
            </div>
            <el-empty v-if="recentNotices.length === 0" description="暂无公告" />
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <span>本月考勤统计</span>
            </div>
          </template>
          <div ref="attendanceChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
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
              <el-card :shadow="item.status === 'done' ? 'never' : 'hover'">
                <h4>{{ item.title }}</h4>
                <p style="margin: 0; color: #909399; font-size: 13px;">
                  {{ item.description }}
                </p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { getTodayStatus } from '@/api/attendance'

const router = useRouter()
const todayPunchStatus = ref('未打卡')
const hasPunched = ref(false)
const morningPunched = ref(false)
const eveningPunched = ref(false)
const pendingCount = ref(5)
const noticeCount = ref(3)
const meetingCount = ref(2)
const attendanceChart = ref(null)
let refreshTimer = null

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

const quickActions = [
  { name: '打卡', icon: 'Clock', path: '/attendance/punch' },
  { name: '请假申请', icon: 'Calendar', path: '/approval/my-approval' },
  { name: '写日报', icon: 'EditPen', path: '/report/daily' },
  { name: '会议室预约', icon: 'OfficeBuilding', path: '/meeting/reservation' },
  { name: '加班申请', icon: 'Timer', path: '/approval/my-approval' },
  { name: '报销申请', icon: 'Money', path: '/approval/my-approval' }
]

const recentNotices = [
  { id: 1, title: '关于2024年春节放假安排的通知', level: 1, createTime: '2024-01-15' },
  { id: 2, title: '公司系统升级维护通知', level: 0, createTime: '2024-01-14' },
  { id: 3, title: '关于加强办公网络安全的通知', level: 0, createTime: '2024-01-13' }
]

const todoList = [
  { title: '提交日报', description: '今日工作内容汇报', time: '今天 18:00', status: 'pending' },
  { title: '审批请假申请', description: '张三的年假申请', time: '今天 17:00', status: 'pending' },
  { title: '参加部门会议', description: '季度工作总结会议', time: '明天 09:00', status: 'pending' }
]

onMounted(() => {
  loadPunchStatus()
  initAttendanceChart()
  startMidnightRefresh()
})

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
})

const initAttendanceChart = () => {
  const chart = echarts.init(attendanceChart.value)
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
      data: ['第1周', '第2周', '第3周', '第4周']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '出勤',
        type: 'bar',
        stack: 'total',
        data: [5, 5, 5, 5],
        itemStyle: { color: '#67c23a' }
      },
      {
        name: '迟到',
        type: 'bar',
        stack: 'total',
        data: [0, 1, 0, 0],
        itemStyle: { color: '#e6a23c' }
      },
      {
        name: '早退',
        type: 'bar',
        stack: 'total',
        data: [0, 0, 0, 1],
        itemStyle: { color: '#f56c6c' }
      },
      {
        name: '旷工',
        type: 'bar',
        stack: 'total',
        data: [0, 0, 0, 0],
        itemStyle: { color: '#909399' }
      }
    ]
  })
  
  window.addEventListener('resize', () => chart.resize())
}
</script>

<style lang="scss" scoped>
.dashboard-container {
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
      color: #606266;
      border-radius: 8px;
      transition: all 0.3s;
      
      &:hover {
        background-color: #f5f7fa;
        color: #409eff;
      }
      
      .action-icon {
        font-size: 32px;
        margin-bottom: 8px;
      }
    }
    
    .notice-list {
      .notice-item {
        padding: 12px 0;
        border-bottom: 1px solid #ebeef5;
        
        &:last-child {
          border-bottom: none;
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
            cursor: pointer;
            color: #303133;
            
            &:hover {
              color: #409eff;
            }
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
}
</style>
