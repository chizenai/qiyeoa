<template>
  <div class="schedule-container">
    <el-card class="schedule-card">
      <template #header>
        <div class="card-header">
          <span>考勤排班</span>
          <div class="header-actions">
            <el-select v-model="currentMonth" type="primary" size="small" @change="loadSchedule">
              <el-option
                v-for="month in monthOptions"
                :key="month.value"
                :label="month.label"
                :value="month.value"
              />
            </el-select>
            <el-button type="primary" size="small" @click="showAddDialog">
              <el-icon><Plus /></el-icon>
              新增排班
            </el-button>
          </div>
        </div>
      </template>
      
      <el-table :data="scheduleList" style="width: 100%">
        <el-table-column prop="date" label="日期" width="120">
          <template #default="{ row }">
            <div class="date-cell">
              <div class="date-main">{{ formatDate(row.date, 'MM-DD') }}</div>
              <div class="date-week">{{ getWeekDay(row.date) }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="shiftName" label="班次" width="150">
          <template #default="{ row }">
            <el-tag :type="getShiftType(row.shiftType)" size="small">
              {{ row.shiftName }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="上班时间" width="120">
          <template #default="{ row }">
            <span>{{ row.startTime || '--:--' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="下班时间" width="120">
          <template #default="{ row }">
            <span>{{ row.endTime || '--:--' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="restStart" label="休息开始" width="120">
          <template #default="{ row }">
            <span>{{ row.restStart || '--:--' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="restEnd" label="休息结束" width="120">
          <template #default="{ row }">
            <span>{{ row.restEnd || '--:--' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '已生效' : '待生效' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadSchedule"
          @current-change="loadSchedule"
        />
      </div>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="scheduleForm" :rules="scheduleRules" ref="scheduleRef" label-width="100px">
        <el-form-item label="日期" prop="date">
          <el-date-picker
            v-model="scheduleForm.date"
            type="date"
            placeholder="选择日期"
            style="width: 100%"
            :disabled-date="disabledDate"
          />
        </el-form-item>
        <el-form-item label="班次类型" prop="shiftType">
          <el-select v-model="scheduleForm.shiftType" placeholder="请选择班次类型" style="width: 100%" @change="handleShiftChange">
            <el-option label="早班" :value="1" />
            <el-option label="中班" :value="2" />
            <el-option label="晚班" :value="3" />
            <el-option label="自定义" :value="4" />
            <el-option label="休息" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="班次名称" prop="shiftName">
          <el-input v-model="scheduleForm.shiftName" placeholder="请输入班次名称" :disabled="scheduleForm.shiftType === 5" />
        </el-form-item>
        <el-form-item label="上班时间" prop="startTime" v-if="scheduleForm.shiftType !== 5">
          <el-time-picker
            v-model="scheduleForm.startTime"
            placeholder="选择上班时间"
            format="HH:mm"
            value-format="HH:mm"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="下班时间" prop="endTime" v-if="scheduleForm.shiftType !== 5">
          <el-time-picker
            v-model="scheduleForm.endTime"
            placeholder="选择下班时间"
            format="HH:mm"
            value-format="HH:mm"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="休息开始" prop="restStart" v-if="scheduleForm.shiftType !== 5">
          <el-time-picker
            v-model="scheduleForm.restStart"
            placeholder="选择休息开始时间"
            format="HH:mm"
            value-format="HH:mm"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="休息结束" prop="restEnd" v-if="scheduleForm.shiftType !== 5">
          <el-time-picker
            v-model="scheduleForm.restEnd"
            placeholder="选择休息结束时间"
            format="HH:mm"
            value-format="HH:mm"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="scheduleForm.remark" type="textarea" :rows="3" placeholder="请输入备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitSchedule">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const currentMonth = ref(dayjs().format('YYYY-MM'))
const scheduleList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const scheduleRef = ref(null)
const editingRowIndex = ref(-1)

const monthOptions = computed(() => {
  const options = []
  const today = dayjs()
  for (let i = -6; i <= 6; i++) {
    const month = today.add(i, 'month')
    options.push({
      label: month.format('YYYY年MM月'),
      value: month.format('YYYY-MM')
    })
  }
  return options
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const scheduleForm = reactive({
  id: null,
  date: null,
  shiftType: 1,
  shiftName: '早班',
  startTime: '09:00',
  endTime: '18:00',
  restStart: '12:00',
  restEnd: '13:30',
  remark: '',
  status: 1
})

const scheduleRules = {
  date: [{ required: true, message: '请选择日期', trigger: 'change' }],
  shiftType: [{ required: true, message: '请选择班次类型', trigger: 'change' }],
  shiftName: [{ required: true, message: '请输入班次名称', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择上班时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择下班时间', trigger: 'change' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑排班' : '新增排班')

const loadSchedule = () => {
  const mockData = []
  const startDate = dayjs(currentMonth.value).startOf('month')
  const daysInMonth = startDate.daysInMonth()
  
  for (let i = 0; i < daysInMonth; i++) {
    const date = startDate.add(i, 'day')
    const dayOfWeek = date.day()
    let shiftType, shiftName, startTime, endTime, restStart, restEnd
    
    if (dayOfWeek === 0 || dayOfWeek === 6) {
      shiftType = 5
      shiftName = '休息'
      startTime = null
      endTime = null
      restStart = null
      restEnd = null
    } else if (dayOfWeek === 5) {
      shiftType = 2
      shiftName = '中班'
      startTime = '10:00'
      endTime = '19:00'
      restStart = '12:30'
      restEnd = '14:00'
    } else {
      shiftType = 1
      shiftName = '早班'
      startTime = '09:00'
      endTime = '18:00'
      restStart = '12:00'
      restEnd = '13:30'
    }
    
    mockData.push({
      id: i + 1,
      date: date.format('YYYY-MM-DD'),
      shiftType,
      shiftName,
      startTime,
      endTime,
      restStart,
      restEnd,
      status: date.isBefore(dayjs()) ? 1 : 0
    })
  }
  
  scheduleList.value = mockData
  pagination.total = mockData.length
}

const getShiftType = (type) => {
  const typeMap = {
    1: 'primary',
    2: 'success',
    3: 'warning',
    4: 'info',
    5: 'danger'
  }
  return typeMap[type] || 'info'
}

const getWeekDay = (date) => {
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return weekdays[dayjs(date).day()]
}

const formatDate = (date, format) => {
  return dayjs(date).format(format)
}

const disabledDate = (time) => {
  return time.getTime() < dayjs().startOf('day').valueOf()
}

const showAddDialog = () => {
  isEdit.value = false
  Object.assign(scheduleForm, {
    id: null,
    date: null,
    shiftType: 1,
    shiftName: '早班',
    startTime: '09:00',
    endTime: '18:00',
    restStart: '12:00',
    restEnd: '13:30',
    remark: '',
    status: 1
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  editingRowIndex.value = scheduleList.value.findIndex(item => item.id === row.id)
  Object.assign(scheduleForm, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该排班记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = scheduleList.value.findIndex(item => item.id === row.id)
    if (index > -1) {
      scheduleList.value.splice(index, 1)
      pagination.total = scheduleList.value.length
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

const handleShiftChange = (val) => {
  const shiftMap = {
    1: { name: '早班', start: '09:00', end: '18:00', restStart: '12:00', restEnd: '13:30' },
    2: { name: '中班', start: '10:00', end: '19:00', restStart: '12:30', restEnd: '14:00' },
    3: { name: '晚班', start: '14:00', end: '22:00', restStart: '18:00', restEnd: '19:00' },
    4: { name: '自定义', start: '', end: '', restStart: '', restEnd: '' },
    5: { name: '休息', start: '', end: '', restStart: '', restEnd: '' }
  }
  
  const shift = shiftMap[val]
  scheduleForm.shiftName = shift.name
  scheduleForm.startTime = shift.start
  scheduleForm.endTime = shift.end
  scheduleForm.restStart = shift.restStart
  scheduleForm.restEnd = shift.restEnd
}

const submitSchedule = async () => {
  await scheduleRef.value.validate()
  
  if (isEdit.value && editingRowIndex.value > -1) {
    const updatedRow = {
      ...scheduleList.value[editingRowIndex.value],
      ...scheduleForm,
      date: scheduleForm.date ? dayjs(scheduleForm.date).format('YYYY-MM-DD') : scheduleList.value[editingRowIndex.value].date
    }
    scheduleList.value.splice(editingRowIndex.value, 1, updatedRow)
    ElMessage.success('修改成功')
    editingRowIndex.value = -1
  } else {
    const newId = Math.max(...scheduleList.value.map(item => item.id), 0) + 1
    const newRow = {
      id: newId,
      date: scheduleForm.date ? dayjs(scheduleForm.date).format('YYYY-MM-DD') : dayjs().format('YYYY-MM-DD'),
      shiftType: scheduleForm.shiftType,
      shiftName: scheduleForm.shiftName,
      startTime: scheduleForm.startTime,
      endTime: scheduleForm.endTime,
      restStart: scheduleForm.restStart,
      restEnd: scheduleForm.restEnd,
      remark: scheduleForm.remark,
      status: scheduleForm.status
    }
    scheduleList.value.push(newRow)
    pagination.total = scheduleList.value.length
    ElMessage.success('添加成功')
  }
  
  dialogVisible.value = false
}

onMounted(() => {
  loadSchedule()
})
</script>

<style lang="scss" scoped>
.schedule-container {
  .schedule-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
      
      .header-actions {
        display: flex;
        gap: 10px;
        align-items: center;
      }
    }
    
    .date-cell {
      text-align: center;
      
      .date-main {
        font-size: 16px;
        font-weight: bold;
        color: #303133;
      }
      
      .date-week {
        font-size: 12px;
        color: #909399;
        margin-top: 4px;
      }
    }
  }
}
</style>
