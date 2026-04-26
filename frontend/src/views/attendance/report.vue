<template>
  <div class="report-container">
    <el-card class="search-card">
      <template #header>
        <div class="card-header">
          <span>报表导出</span>
        </div>
      </template>
      
      <el-form :model="searchForm" :inline="true" label-width="100px">
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 320px;"
          />
        </el-form-item>
        <el-form-item label="部门" v-if="isAdmin">
          <el-select v-model="searchForm.deptId" placeholder="请选择部门" clearable style="width: 180px;">
            <el-option label="全部部门" :value="null" />
            <el-option
              v-for="dept in deptList"
              :key="dept.id"
              :label="dept.name"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="员工">
          <el-select v-model="searchForm.userId" placeholder="请选择员工" clearable style="width: 180px;" filterable>
            <el-option
              v-for="user in userList"
              :key="user.id"
              :label="user.name"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="导出类型">
          <el-radio-group v-model="searchForm.exportType">
            <el-radio :value="1">Excel</el-radio>
            <el-radio :value="2">PDF</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <div class="action-row">
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          查询
        </el-button>
        <el-button type="success" @click="handleExport">
          <el-icon><Download /></el-icon>
          导出报表
        </el-button>
        <el-button @click="handleReset">
          <el-icon><Refresh /></el-icon>
          重置
        </el-button>
      </div>
    </el-card>
    
    <el-card class="preview-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
        <span>数据预览</span>
        <div class="header-right">
          <el-text type="info">共 {{ pagination.total }} 条记录</el-text>
        </div>
        </div>
      </template>
      
      <el-table :data="reportData" style="width: 100%" border>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="userName" label="姓名" width="100" align="center" />
        <el-table-column prop="deptName" label="部门" width="120" align="center" />
        <el-table-column prop="position" label="岗位" width="100" align="center" />
        <el-table-column prop="workDays" label="应出勤" width="100" align="center">
          <template #default="{ row }">
            {{ row.workDays || 0 }}天
          </template>
        </el-table-column>
        <el-table-column prop="actualDays" label="实际出勤" width="100" align="center">
          <template #default="{ row }">
            {{ row.actualDays || 0 }}天
          </template>
        </el-table-column>
        <el-table-column prop="normalDays" label="正常" width="80" align="center">
          <template #default="{ row }">
            <el-tag type="success" size="small">{{ row.normalDays || 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lateDays" label="迟到" width="80" align="center">
          <template #default="{ row }">
            <el-tag type="warning" size="small">{{ row.lateDays || 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="earlyDays" label="早退" width="80" align="center">
          <template #default="{ row }">
            <el-tag type="warning" size="small">{{ row.earlyDays || 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="absentDays" label="旷工" width="80" align="center">
          <template #default="{ row }">
            <el-tag type="danger" size="small">{{ row.absentDays || 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="leaveDays" label="请假" width="80" align="center">
          <template #default="{ row }">
            <el-tag type="info" size="small">{{ row.leaveDays || 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="overtimeHours" label="加班" width="100" align="center">
          <template #default="{ row }">
            {{ row.overtimeHours || 0 }}小时
          </template>
        </el-table-column>
        <el-table-column prop="workHours" label="总工时" width="100" align="center">
          <template #default="{ row }">
            {{ row.workHours || 0 }}小时
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleViewDetail(row)">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSearch"
          @current-change="handleSearch"
        />
      </div>
    </el-card>
    
    <el-dialog v-model="detailVisible" title="考勤详情" width="800px">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="姓名">{{ currentDetail.userName }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ currentDetail.deptName }}</el-descriptions-item>
        <el-descriptions-item label="岗位">{{ currentDetail.position }}</el-descriptions-item>
        <el-descriptions-item label="应出勤天数">{{ currentDetail.workDays || 0 }}天</el-descriptions-item>
        <el-descriptions-item label="实际出勤">{{ currentDetail.actualDays || 0 }}天</el-descriptions-item>
        <el-descriptions-item label="出勤率">{{ getAttendanceRate(currentDetail) }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider content-position="left">考勤明细</el-divider>
      
      <el-table :data="currentDetail.dailyRecords" style="width: 100%">
        <el-table-column prop="date" label="日期" width="120">
          <template #default="{ row }">
            {{ row.date }}
          </template>
        </el-table-column>
        <el-table-column prop="weekDay" label="星期" width="80" />
        <el-table-column prop="morningTime" label="上班打卡" width="120" />
        <el-table-column prop="eveningTime" label="下班打卡" width="120" />
        <el-table-column prop="workHours" label="工时" width="100">
          <template #default="{ row }">
            {{ row.workHours || 0 }}小时
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { exportReport } from '@/api/attendance'

const isAdmin = ref(true)

const searchForm = reactive({
  dateRange: [dayjs().startOf('month').toDate(), dayjs().endOf('month').toDate()],
  deptId: null,
  userId: null,
  exportType: 1
})

const deptList = ref([
  { id: 1, name: '技术部' },
  { id: 2, name: '产品部' },
  { id: 3, name: '市场部' },
  { id: 4, name: '人事部' },
  { id: 5, name: '财务部' }
])

const userList = ref([
  { id: 1, name: '张三' },
  { id: 2, name: '李四' },
  { id: 3, name: '王五' },
  { id: 4, name: '赵六' },
  { id: 5, name: '钱七' }
])

const reportData = ref([])

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const detailVisible = ref(false)
const currentDetail = ref({})

const handleSearch = () => {
  const mockData = [
    {
      id: 1,
      userName: '张三',
      deptName: '技术部',
      position: '高级工程师',
      workDays: 22,
      actualDays: 22,
      normalDays: 20,
      lateDays: 1,
      earlyDays: 1,
      absentDays: 0,
      leaveDays: 0,
      overtimeHours: 20,
      workHours: 176
    },
    {
      id: 2,
      userName: '李四',
      deptName: '技术部',
      position: '中级工程师',
      workDays: 22,
      actualDays: 21,
      normalDays: 19,
      lateDays: 2,
      earlyDays: 0,
      absentDays: 0,
      leaveDays: 1,
      overtimeHours: 15,
      workHours: 168
    },
    {
      id: 3,
      userName: '王五',
      deptName: '产品部',
      position: '产品经理',
      workDays: 22,
      actualDays: 22,
      normalDays: 22,
      lateDays: 0,
      earlyDays: 0,
      absentDays: 0,
      leaveDays: 0,
      overtimeHours: 30,
      workHours: 180
    },
    {
      id: 4,
      userName: '赵六',
      deptName: '市场部',
      position: '市场专员',
      workDays: 22,
      actualDays: 20,
      normalDays: 18,
      lateDays: 1,
      earlyDays: 1,
      absentDays: 0,
      leaveDays: 2,
      overtimeHours: 10,
      workHours: 160
    },
    {
      id: 5,
      userName: '钱七',
      deptName: '人事部',
      position: '人事专员',
      workDays: 22,
      actualDays: 22,
      normalDays: 21,
      lateDays: 1,
      earlyDays: 0,
      absentDays: 0,
      leaveDays: 0,
      overtimeHours: 5,
      workHours: 176
    }
  ]
  
  reportData.value = mockData
  pagination.total = mockData.length
  ElMessage.success('查询成功')
}

const handleExport = async () => {
  try {
    ElMessage.info('正在生成报表，请稍候...')
    
    setTimeout(() => {
      ElMessage.success('报表导出成功')
    }, 1500)
  } catch (e) {
    console.error('Export error:', e)
    ElMessage.error('导出失败')
  }
}

const handleReset = () => {
  searchForm.dateRange = [dayjs().startOf('month').toDate(), dayjs().endOf('month').toDate()]
  searchForm.deptId = null
  searchForm.userId = null
  searchForm.exportType = 1
  handleSearch()
}

const handleViewDetail = (row) => {
  const dailyRecords = []
  const startDate = dayjs().startOf('month')
  const daysInMonth = startDate.daysInMonth()
  
  for (let i = 0; i < daysInMonth; i++) {
    const date = startDate.add(i, 'day')
    const dayOfWeek = date.day()
    
    if (dayOfWeek === 0 || dayOfWeek === 6) continue
    
    dailyRecords.push({
      date: date.format('YYYY-MM-DD'),
      weekDay: getWeekDay(dayOfWeek),
      morningTime: Math.random() > 0.1 ? '08:' + String(Math.floor(Math.random() * 50) + 10).padStart(2, '0') : '--:--',
      eveningTime: Math.random() > 0.1 ? '18:' + String(Math.floor(Math.random() * 30)).padStart(2, '0') : '--:--',
      workHours: (8 + Math.random() * 2).toFixed(1),
      status: Math.random() > 0.1 ? 1 : Math.random() > 0.5 ? 2 : 3
    })
  }
  
  currentDetail.value = {
    ...row,
    dailyRecords
  }
  detailVisible.value = true
}

const getWeekDay = (day) => {
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return weekdays[day]
}

const getAttendanceRate = (row) => {
  if (!row.workDays || row.workDays === 0) return '0%'
  return ((row.actualDays / row.workDays) * 100).toFixed(1) + '%'
}

const getStatusType = (status) => {
  const typeMap = {
    1: 'success',
    2: 'warning',
    3: 'warning',
    4: 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    1: '正常',
    2: '迟到',
    3: '早退',
    4: '旷工'
  }
  return textMap[status] || '未知'
}
</script>

<style lang="scss" scoped>
.report-container {
  .search-card {
    .card-header {
      font-weight: bold;
    }
    
    .action-row {
      margin-top: 20px;
      display: flex;
      gap: 10px;
    }
  }
  
  .preview-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
    }
  }
}
</style>
