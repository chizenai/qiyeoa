<template>
  <div class="statistics-container">
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card normal">
          <div class="stat-content">
            <div class="stat-title">本月出勤</div>
            <div class="stat-value">{{ statsData.normalDays }}天</div>
          </div>
          <div class="stat-icon">
            <el-icon><CircleCheck /></el-icon>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card late">
          <div class="stat-content">
            <div class="stat-title">本月迟到</div>
            <div class="stat-value">{{ statsData.lateDays }}次</div>
          </div>
          <div class="stat-icon">
            <el-icon><Warning /></el-icon>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card early">
          <div class="stat-content">
            <div class="stat-title">本月早退</div>
            <div class="stat-value">{{ statsData.earlyDays }}次</div>
          </div>
          <div class="stat-icon">
            <el-icon><Timer /></el-icon>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card absent">
          <div class="stat-content">
            <div class="stat-title">本月旷工</div>
            <div class="stat-value">{{ statsData.absentDays }}天</div>
          </div>
          <div class="stat-icon">
            <el-icon><CircleClose /></el-icon>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <span>月度考勤趋势</span>
              <el-select v-model="chartMonth" size="small" style="width: 150px;">
                <el-option
                  v-for="month in monthOptions"
                  :key="month.value"
                  :label="month.label"
                  :value="month.value"
                />
              </el-select>
            </div>
          </template>
          <div ref="trendChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <span>考勤类型分布</span>
            </div>
          </template>
          <div ref="pieChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card class="table-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>考勤明细</span>
          <div class="header-actions">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="width: 280px;"
            />
            <el-select v-model="searchForm.status" placeholder="状态筛选" clearable style="width: 120px; margin-left: 10px;">
              <el-option label="正常" :value="1" />
              <el-option label="迟到" :value="2" />
              <el-option label="早退" :value="3" />
              <el-option label="旷工" :value="4" />
            </el-select>
            <el-button type="primary" size="small" style="margin-left: 10px;" @click="loadRecords">
              查询
            </el-button>
          </div>
        </div>
      </template>
      
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="date" label="日期" width="120">
          <template #default="{ row }">
            {{ formatDate(row.date, 'YYYY-MM-DD') }}
          </template>
        </el-table-column>
        <el-table-column prop="weekDay" label="星期" width="80" />
        <el-table-column prop="morningPunch" label="上班打卡" width="150">
          <template #default="{ row }">
            <div v-if="row.morningPunch">
              <span class="punch-time">{{ row.morningPunch.time }}</span>
              <el-tag :type="row.morningPunch.status === 1 ? 'success' : 'warning'" size="small" style="margin-left: 8px;">
                {{ row.morningPunch.status === 1 ? '正常' : '迟到' }}
              </el-tag>
            </div>
            <span v-else class="no-punch">--:--</span>
          </template>
        </el-table-column>
        <el-table-column prop="eveningPunch" label="下班打卡" width="150">
          <template #default="{ row }">
            <div v-if="row.eveningPunch">
              <span class="punch-time">{{ row.eveningPunch.time }}</span>
              <el-tag :type="row.eveningPunch.status === 1 ? 'success' : 'warning'" size="small" style="margin-left: 8px;">
                {{ row.eveningPunch.status === 1 ? '正常' : '早退' }}
              </el-tag>
            </div>
            <span v-else class="no-punch">--:--</span>
          </template>
        </el-table-column>
        <el-table-column prop="workHours" label="工时" width="100">
          <template #default="{ row }">
            <span v-if="row.workHours">{{ row.workHours }}小时</span>
            <span v-else>--</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150">
          <template #default="{ row }">
            {{ row.remark || '-' }}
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
          @size-change="loadRecords"
          @current-change="loadRecords"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'

const trendChart = ref(null)
const pieChart = ref(null)
const chartMonth = ref(dayjs().format('YYYY-MM'))
const dateRange = ref([])

const monthOptions = computed(() => {
  const options = []
  const today = dayjs()
  for (let i = -5; i <= 0; i++) {
    const month = today.add(i, 'month')
    options.push({
      label: month.format('YYYY年MM月'),
      value: month.format('YYYY-MM')
    })
  }
  return options
})

const statsData = reactive({
  normalDays: 20,
  lateDays: 2,
  earlyDays: 1,
  absentDays: 0
})

const searchForm = reactive({
  status: null
})

const records = ref([])

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const loadRecords = () => {
  const mockData = []
  const startDate = dayjs().startOf('month')
  const daysInMonth = startDate.daysInMonth()
  
  for (let i = 0; i < daysInMonth; i++) {
    const date = startDate.add(i, 'day')
    const dayOfWeek = date.day()
    
    if (dayOfWeek === 0 || dayOfWeek === 6) continue
    
    let status, morningPunch, eveningPunch, workHours
    const random = Math.random()
    
    if (random < 0.8) {
      status = 1
      morningPunch = { time: '08:' + String(Math.floor(Math.random() * 50) + 10).padStart(2, '0'), status: 1 }
      eveningPunch = { time: '18:' + String(Math.floor(Math.random() * 30)).padStart(2, '0'), status: 1 }
      workHours = (9 + Math.random() * 2).toFixed(1)
    } else if (random < 0.9) {
      status = 2
      morningPunch = { time: '09:' + String(Math.floor(Math.random() * 30) + 10).padStart(2, '0'), status: 2 }
      eveningPunch = { time: '18:' + String(Math.floor(Math.random() * 30)).padStart(2, '0'), status: 1 }
      workHours = (8.5 + Math.random() * 1.5).toFixed(1)
    } else {
      status = 3
      morningPunch = { time: '08:' + String(Math.floor(Math.random() * 50) + 10).padStart(2, '0'), status: 1 }
      eveningPunch = { time: '17:' + String(Math.floor(Math.random() * 30)).padStart(2, '0'), status: 3 }
      workHours = (8 + Math.random()).toFixed(1)
    }
    
    mockData.push({
      id: i + 1,
      date: date.format('YYYY-MM-DD'),
      weekDay: getWeekDay(dayOfWeek),
      morningPunch,
      eveningPunch,
      workHours,
      status,
      remark: ''
    })
  }
  
  records.value = mockData
  pagination.total = mockData.length
}

const getWeekDay = (day) => {
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return weekdays[day]
}

const formatDate = (date, format) => {
  return dayjs(date).format(format)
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

const initTrendChart = () => {
  const chart = echarts.init(trendChart.value)
  
  const dates = []
  const normalData = []
  const lateData = []
  const earlyData = []
  
  const startDate = dayjs(chartMonth.value).startOf('month')
  const daysInMonth = startDate.daysInMonth()
  
  for (let i = 1; i <= daysInMonth; i++) {
    dates.push(i + '号')
    const dayOfWeek = startDate.add(i - 1, 'day').day()
    
    if (dayOfWeek === 0 || dayOfWeek === 6) {
      normalData.push(0)
      lateData.push(0)
      earlyData.push(0)
    } else {
      normalData.push(Math.random() > 0.1 ? 1 : 0)
      lateData.push(Math.random() > 0.9 ? 1 : 0)
      earlyData.push(Math.random() > 0.95 ? 1 : 0)
    }
  }
  
  chart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['正常', '迟到', '早退']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '正常',
        type: 'line',
        stack: 'Total',
        smooth: true,
        lineStyle: {
          width: 3
        },
        showSymbol: false,
        areaStyle: {
          opacity: 0.3,
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#67c23a' },
            { offset: 1, color: '#67c23a' }
          ])
        },
        emphasis: {
          focus: 'series'
        },
        data: normalData
      },
      {
        name: '迟到',
        type: 'line',
        stack: 'Total',
        smooth: true,
        lineStyle: {
          width: 3
        },
        showSymbol: false,
        areaStyle: {
          opacity: 0.3,
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#e6a23c' },
            { offset: 1, color: '#e6a23c' }
          ])
        },
        emphasis: {
          focus: 'series'
        },
        data: lateData
      },
      {
        name: '早退',
        type: 'line',
        stack: 'Total',
        smooth: true,
        lineStyle: {
          width: 3
        },
        showSymbol: false,
        areaStyle: {
          opacity: 0.3,
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#f56c6c' },
            { offset: 1, color: '#f56c6c' }
          ])
        },
        emphasis: {
          focus: 'series'
        },
        data: earlyData
      }
    ]
  })
  
  window.addEventListener('resize', () => chart.resize())
}

const initPieChart = () => {
  const chart = echarts.init(pieChart.value)
  
  chart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c}天 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      top: 'center'
    },
    series: [
      {
        name: '考勤统计',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 20,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          { value: statsData.normalDays, name: '正常出勤', itemStyle: { color: '#67c23a' } },
          { value: statsData.lateDays, name: '迟到', itemStyle: { color: '#e6a23c' } },
          { value: statsData.earlyDays, name: '早退', itemStyle: { color: '#f56c6c' } },
          { value: statsData.absentDays, name: '旷工', itemStyle: { color: '#909399' } }
        ]
      }
    ]
  })
  
  window.addEventListener('resize', () => chart.resize())
}

watch(chartMonth, () => {
  initTrendChart()
})

onMounted(() => {
  loadRecords()
  initTrendChart()
  initPieChart()
})
</script>

<style lang="scss" scoped>
.statistics-container {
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
      }
      
      .stat-icon {
        font-size: 48px;
        opacity: 0.5;
      }
      
      &.normal {
        background: linear-gradient(135deg, #67c23a 0%, #409eff 100%);
      }
      
      &.late {
        background: linear-gradient(135deg, #e6a23c 0%, #f56c6c 100%);
      }
      
      &.early {
        background: linear-gradient(135deg, #f56c6c 0%, #909399 100%);
      }
      
      &.absent {
        background: linear-gradient(135deg, #909399 0%, #606266 100%);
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
    
    .chart-container {
      height: 300px;
    }
  }
  
  .table-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
      
      .header-actions {
        display: flex;
        align-items: center;
      }
    }
    
    .punch-time {
      font-weight: 500;
      color: #303133;
    }
    
    .no-punch {
      color: #c0c4cc;
    }
  }
}
</style>
