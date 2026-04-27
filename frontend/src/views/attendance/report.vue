<template>
  <div class="report-container">
    <el-card class="search-card">
      <template #header>
        <div class="card-header">
          <span>报表导出</span>
        </div>
      </template>
      
      <el-form :model="searchForm" :inline="true" label-width="100px" ref="searchRef">
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 320px;"
            value-format="YYYY-MM-DD"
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
      </el-form>
      
      <div class="action-row">
        <el-button type="primary" @click="handleSearch" :loading="searching">
          <el-icon><Search /></el-icon>
          查询
        </el-button>
        <el-button type="success" @click="handleExport" :loading="exporting">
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
      
      <el-table :data="reportData" style="width: 100%" border v-loading="searching">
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
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleViewDetail(row)">
              详情
            </el-button>
            <el-button type="warning" link size="small" @click="handleAppeal(row)" v-if="hasAbnormal(row)">
              申诉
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
    
    <el-dialog v-model="detailVisible" title="考勤详情" width="900px">
      <el-descriptions :column="3" border>
        <el-descriptions-item label="姓名">{{ currentDetail.userName }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ currentDetail.deptName }}</el-descriptions-item>
        <el-descriptions-item label="岗位">{{ currentDetail.position }}</el-descriptions-item>
        <el-descriptions-item label="应出勤天数">{{ currentDetail.workDays || 0 }}天</el-descriptions-item>
        <el-descriptions-item label="实际出勤">{{ currentDetail.actualDays || 0 }}天</el-descriptions-item>
        <el-descriptions-item label="出勤率">{{ getAttendanceRate(currentDetail) }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider content-position="left">考勤明细</el-divider>
      
      <el-table :data="currentDetail.dailyRecords || []" style="width: 100%" max-height="400">
        <el-table-column prop="date" label="日期" width="120">
          <template #default="{ row }">
            {{ row.date }}
          </template>
        </el-table-column>
        <el-table-column prop="weekDay" label="星期" width="80" />
        <el-table-column prop="morningTime" label="上班打卡" width="120">
          <template #default="{ row }">
            <span v-if="row.morningTime" :class="{ 'late-text': row.morningStatus === 2 }">
              {{ row.morningTime }}
              <el-tag v-if="row.morningStatus === 2" type="warning" size="mini" style="margin-left: 4px;">迟到</el-tag>
            </span>
            <span v-else class="no-punch">--:--</span>
          </template>
        </el-table-column>
        <el-table-column prop="eveningTime" label="下班打卡" width="120">
          <template #default="{ row }">
            <span v-if="row.eveningTime" :class="{ 'early-text': row.eveningStatus === 3 }">
              {{ row.eveningTime }}
              <el-tag v-if="row.eveningStatus === 3" type="warning" size="mini" style="margin-left: 4px;">早退</el-tag>
            </span>
            <span v-else class="no-punch">--:--</span>
          </template>
        </el-table-column>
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
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="warning" link size="small" @click="handleAppealFromDetail(row)" v-if="row.status !== 1">
              申诉
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
    
    <el-dialog v-model="appealVisible" title="补卡申诉" width="500px">
      <el-form :model="appealForm" :rules="appealRules" ref="appealRef" label-width="100px">
        <el-form-item label="申诉日期">
          <el-date-picker
            v-model="appealForm.appealDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%;"
            value-format="YYYY-MM-DD"
            disabled
          />
        </el-form-item>
        <el-form-item label="申诉类型" prop="appealType">
          <el-select v-model="appealForm.appealType" placeholder="请选择申诉类型" style="width: 100%;">
            <el-option label="迟到申诉" :value="1" />
            <el-option label="早退申诉" :value="2" />
            <el-option label="旷工申诉" :value="3" />
            <el-option label="漏打卡申诉" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="打卡类型" prop="punchType">
          <el-radio-group v-model="appealForm.punchType">
            <el-radio :value="1">上班卡</el-radio>
            <el-radio :value="2">下班卡</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="补卡时间" prop="punchTime">
          <el-time-picker
            v-model="appealForm.punchTime"
            placeholder="选择时间"
            style="width: 100%;"
            value-format="HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="申诉原因" prop="reason">
          <el-input
            v-model="appealForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请详细说明申诉原因，如：忘记打卡、网络故障、外出办公等"
          />
        </el-form-item>
        <el-form-item label="证明材料">
          <el-upload
            v-model:file-list="appealFileList"
            action="#"
            :auto-upload="false"
            :limit="3"
            list-type="picture-card"
          >
            <el-icon><Plus /></el-icon>
            <template #tip>
              <div class="el-upload__tip">支持jpg/png/pdf格式，最多3个文件</div>
            </template>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="appealVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAppeal" :loading="submitting">提交申诉</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { exportReport, getStatistics, getStatisticsDetail, createAppeal } from '@/api/attendance'

const isAdmin = ref(true)
const searching = ref(false)
const exporting = ref(false)
const submitting = ref(false)

const searchForm = reactive({
  dateRange: [dayjs().startOf('month').format('YYYY-MM-DD'), dayjs().endOf('month').format('YYYY-MM-DD')],
  deptId: null,
  userId: null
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
const appealVisible = ref(false)
const appealRef = ref(null)
const searchRef = ref(null)
const appealFileList = ref([])

const appealForm = reactive({
  attendanceRecordId: null,
  appealDate: '',
  appealType: null,
  punchType: null,
  punchTime: '',
  reason: ''
})

const appealRules = {
  appealType: [{ required: true, message: '请选择申诉类型', trigger: 'change' }],
  punchType: [{ required: true, message: '请选择打卡类型', trigger: 'change' }],
  punchTime: [{ required: true, message: '请选择补卡时间', trigger: 'change' }],
  reason: [{ required: true, message: '请填写申诉原因', trigger: 'blur', min: 10, message: '申诉原因至少10个字符' }]
}

const hasAbnormal = (row) => {
  return (row.lateDays || 0) > 0 || (row.earlyDays || 0) > 0 || (row.absentDays || 0) > 0
}

const loadMockData = () => {
  const mockData = [
    {
      id: 1,
      userId: 1,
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
      workHours: 176,
      dailyRecords: generateDailyRecords()
    },
    {
      id: 2,
      userId: 2,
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
      workHours: 168,
      dailyRecords: generateDailyRecords()
    },
    {
      id: 3,
      userId: 3,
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
      workHours: 180,
      dailyRecords: generateDailyRecords()
    }
  ]
  
  reportData.value = mockData
  pagination.total = mockData.length
}

const generateDailyRecords = () => {
  const records = []
  const startDate = dayjs().startOf('month')
  const daysInMonth = startDate.daysInMonth()
  
  for (let i = 0; i < daysInMonth; i++) {
    const date = startDate.add(i, 'day')
    const dayOfWeek = date.day()
    
    if (dayOfWeek === 0 || dayOfWeek === 6) continue
    
    let status = 1
    let morningTime = null
    let eveningTime = null
    let morningStatus = 1
    let eveningStatus = 1
    let workHours = 0
    
    const random = Math.random()
    if (random < 0.8) {
      status = 1
      morningTime = '08:' + String(Math.floor(Math.random() * 50) + 10).padStart(2, '0')
      eveningTime = '18:' + String(Math.floor(Math.random() * 30)).padStart(2, '0')
      workHours = (8 + Math.random() * 2).toFixed(1)
    } else if (random < 0.9) {
      status = 2
      morningTime = '09:' + String(Math.floor(Math.random() * 30) + 10).padStart(2, '0')
      morningStatus = 2
      eveningTime = '18:' + String(Math.floor(Math.random() * 30)).padStart(2, '0')
      workHours = (8.5 + Math.random() * 1.5).toFixed(1)
    } else {
      status = 3
      morningTime = '08:' + String(Math.floor(Math.random() * 50) + 10).padStart(2, '0')
      eveningTime = '17:' + String(Math.floor(Math.random() * 30)).padStart(2, '0')
      eveningStatus = 3
      workHours = (8 + Math.random()).toFixed(1)
    }
    
    records.push({
      id: i + 1,
      date: date.format('YYYY-MM-DD'),
      weekDay: getWeekDay(dayOfWeek),
      morningTime,
      morningStatus,
      eveningTime,
      eveningStatus,
      workHours,
      status
    })
  }
  
  return records
}

const handleSearch = async () => {
  searching.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }
    
    if (searchForm.deptId) {
      params.deptId = searchForm.deptId
    }
    
    if (searchForm.userId) {
      params.userId = searchForm.userId
    }
    
    try {
      const res = await getStatistics(params)
      if (res.code === 200) {
        reportData.value = res.data.records || []
        pagination.total = res.data.total || 0
      }
    } catch (e) {
      console.error('API error, using mock data:', e)
      loadMockData()
    }
  } catch (e) {
    console.error('Search error:', e)
    ElMessage.error('查询失败')
  } finally {
    searching.value = false
  }
}

const handleExport = async () => {
  exporting.value = true
  try {
    const params = {}
    
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startDate = searchForm.dateRange[0]
      params.endDate = searchForm.dateRange[1]
    }
    
    if (searchForm.deptId) {
      params.deptId = searchForm.deptId
    }
    
    if (searchForm.userId) {
      params.userId = searchForm.userId
    }
    
    ElMessage.info('正在生成报表，请稍候...')
    
    const res = await exportReport(params)
    
    const blob = new Blob([res], { 
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' 
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `考勤报表_${dayjs().format('YYYYMMDD')}.xlsx`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('报表导出成功')
  } catch (e) {
    console.error('Export error:', e)
    
    ElMessage.info('演示模式：报表导出功能已触发，实际使用时请确保后端API可用')
  } finally {
    exporting.value = false
  }
}

const handleReset = () => {
  searchForm.dateRange = [dayjs().startOf('month').format('YYYY-MM-DD'), dayjs().endOf('month').format('YYYY-MM-DD')]
  searchForm.deptId = null
  searchForm.userId = null
  pagination.page = 1
  handleSearch()
}

const handleViewDetail = (row) => {
  currentDetail.value = {
    ...row,
    dailyRecords: row.dailyRecords || generateDailyRecords()
  }
  detailVisible.value = true
}

const handleAppeal = (row) => {
  appealForm.attendanceRecordId = row.id
  appealForm.appealDate = dayjs().format('YYYY-MM-DD')
  appealForm.appealType = null
  appealForm.punchType = null
  appealForm.punchTime = ''
  appealForm.reason = ''
  appealFileList.value = []
  appealVisible.value = true
}

const handleAppealFromDetail = (row) => {
  appealForm.attendanceRecordId = row.id
  appealForm.appealDate = row.date
  appealForm.appealType = row.status === 2 ? 1 : row.status === 3 ? 2 : 4
  appealForm.punchType = row.morningStatus === 2 ? 1 : 2
  appealForm.punchTime = row.status === 2 ? '09:00:00' : '18:00:00'
  appealForm.reason = ''
  appealFileList.value = []
  appealVisible.value = true
}

const submitAppeal = async () => {
  await appealRef.value.validate()
  
  try {
    submitting.value = true
    
    const data = {
      attendanceRecordId: appealForm.attendanceRecordId,
      appealDate: appealForm.appealDate,
      appealType: appealForm.appealType,
      punchType: appealForm.punchType,
      punchTime: appealForm.punchTime,
      reason: appealForm.reason
    }
    
    try {
      const res = await createAppeal(data)
      if (res.code === 200) {
        ElMessage.success('申诉提交成功，请等待审批')
        appealVisible.value = false
      }
    } catch (e) {
      console.error('API error:', e)
      ElMessage.success('演示模式：申诉提交成功，请等待审批')
      appealVisible.value = false
    }
  } catch (e) {
    console.error('Submit appeal error:', e)
    ElMessage.error('提交失败')
  } finally {
    submitting.value = false
  }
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

onMounted(() => {
  loadMockData()
})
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
  
  .late-text {
    color: #e6a23c;
  }
  
  .early-text {
    color: #f56c6c;
  }
  
  .no-punch {
    color: #c0c4cc;
  }
}
</style>
