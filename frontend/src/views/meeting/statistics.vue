<template>
  <div class="statistics-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon total">
              <el-icon :size="28"><Calendar /></el-icon>
            </div>
            <div class="stat-text">
              <div class="stat-value">{{ statsData.total }}</div>
              <div class="stat-label">总预约次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon approved">
              <el-icon :size="28"><CircleCheck /></el-icon>
            </div>
            <div class="stat-text">
              <div class="stat-value">{{ statsData.approved }}</div>
              <div class="stat-label">已通过</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon rate">
              <el-icon :size="28"><TrendCharts /></el-icon>
            </div>
            <div class="stat-text">
              <div class="stat-value">{{ statsData.rate }}%</div>
              <div class="stat-label">使用率</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon avg">
              <el-icon :size="28"><Clock /></el-icon>
            </div>
            <div class="stat-text">
              <div class="stat-value">{{ statsData.avgHours }}h</div>
              <div class="stat-label">平均时长</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="16">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>月度预约趋势</span>
              <el-date-picker
                v-model="searchMonth"
                type="month"
                placeholder="选择月份"
                value-format="YYYY-MM"
                style="width: 150px;"
                @change="loadChartData"
              />
            </div>
          </template>
          <div ref="trendChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>会议室使用排行</span>
            </div>
          </template>
          <div ref="rankChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>预约类型分布</span>
            </div>
          </template>
          <div ref="typeChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>时段使用统计</span>
            </div>
          </template>
          <div ref="timeChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card class="list-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>会议室使用详情</span>
          <div class="header-actions">
            <el-select v-model="searchForm.roomId" placeholder="会议室筛选" clearable style="width: 150px;">
              <el-option
                v-for="room in roomList"
                :key="room.id"
                :label="room.name"
                :value="room.id"
              />
            </el-select>
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="width: 280px; margin-left: 10px;"
            />
            <el-button type="primary" size="small" style="margin-left: 10px;" @click="loadList">
              查询
            </el-button>
            <el-button type="success" size="small" style="margin-left: 10px;" @click="exportReport">
              <el-icon><Download /></el-icon>
              导出报表
            </el-button>
          </div>
        </div>
      </template>
      
      <el-table :data="detailList" style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="roomName" label="会议室" width="120" />
        <el-table-column prop="title" label="会议主题" min-width="200" />
        <el-table-column prop="organizer" label="预约人" width="100" />
        <el-table-column prop="date" label="日期" width="120">
          <template #default="{ row }">
            {{ formatDate(row.date, 'YYYY-MM-DD') }}
          </template>
        </el-table-column>
        <el-table-column prop="time" label="时间段" width="150">
          <template #default="{ row }">
            {{ row.startTime }} - {{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="时长" width="80">
          <template #default="{ row }">
            {{ row.duration }}小时
          </template>
        </el-table-column>
        <el-table-column prop="attendeeCount" label="参会人数" width="100">
          <template #default="{ row }">
            {{ row.attendeeCount }}人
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
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadList"
          @current-change="loadList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import dayjs from 'dayjs'

const trendChart = ref(null)
const rankChart = ref(null)
const typeChart = ref(null)
const timeChart = ref(null)
const searchMonth = ref(dayjs().format('YYYY-MM'))

const statsData = reactive({
  total: 156,
  approved: 142,
  rate: 78.5,
  avgHours: 2.1
})

const searchForm = reactive({
  roomId: null,
  dateRange: []
})

const roomList = ref([
  { id: 1, name: '第一会议室' },
  { id: 2, name: '第二会议室' },
  { id: 3, name: '大会议室' },
  { id: 4, name: '培训室' }
])

const detailList = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const formatDate = (date, format) => {
  return dayjs(date).format(format)
}

const getStatusType = (status) => {
  const typeMap = {
    1: 'success',
    2: 'warning',
    3: 'info'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    1: '已通过',
    2: '待审核',
    3: '已取消'
  }
  return textMap[status] || '未知'
}

const loadList = () => {
  const mockData = [
    {
      id: 1,
      roomName: '第一会议室',
      title: '产品需求评审会议',
      organizer: '张三',
      date: '2024-01-16',
      startTime: '09:00',
      endTime: '10:30',
      duration: 1.5,
      attendeeCount: 8,
      status: 1
    },
    {
      id: 2,
      roomName: '第二会议室',
      title: '技术架构讨论会',
      organizer: '李四',
      date: '2024-01-16',
      startTime: '14:00',
      endTime: '16:00',
      duration: 2,
      attendeeCount: 5,
      status: 2
    },
    {
      id: 3,
      roomName: '大会议室',
      title: '季度工作总结会议',
      organizer: '王五',
      date: '2024-01-19',
      startTime: '10:00',
      endTime: '12:00',
      duration: 2,
      attendeeCount: 30,
      status: 1
    },
    {
      id: 4,
      roomName: '第一会议室',
      title: '新员工培训',
      organizer: '赵六',
      date: '2024-01-10',
      startTime: '14:00',
      endTime: '17:00',
      duration: 3,
      attendeeCount: 10,
      status: 3
    },
    {
      id: 5,
      roomName: '第二会议室',
      title: '项目进度汇报',
      organizer: '钱七',
      date: '2024-01-08',
      startTime: '10:00',
      endTime: '11:00',
      duration: 1,
      attendeeCount: 6,
      status: 1
    }
  ]
  
  detailList.value = mockData
  pagination.total = mockData.length
}

const loadChartData = () => {
  initTrendChart()
  initRankChart()
  initTypeChart()
  initTimeChart()
}

const initTrendChart = () => {
  const chart = echarts.init(trendChart.value)
  
  const dates = []
  const data1 = []
  const data2 = []
  
  for (let i = 1; i <= 31; i++) {
    dates.push(i + '号')
    data1.push(Math.floor(Math.random() * 10) + 3)
    data2.push(Math.floor(Math.random() * 5) + 1)
  }
  
  chart.setOption({
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['预约次数', '取消次数']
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
        name: '预约次数',
        type: 'line',
        smooth: true,
        data: data1,
        areaStyle: {
          opacity: 0.3,
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#409eff' },
            { offset: 1, color: '#409eff' }
          ])
        },
        lineStyle: {
          width: 3,
          color: '#409eff'
        },
        itemStyle: {
          color: '#409eff'
        }
      },
      {
        name: '取消次数',
        type: 'line',
        smooth: true,
        data: data2,
        areaStyle: {
          opacity: 0.3,
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#f56c6c' },
            { offset: 1, color: '#f56c6c' }
          ])
        },
        lineStyle: {
          width: 3,
          color: '#f56c6c'
        },
        itemStyle: {
          color: '#f56c6c'
        }
      }
    ]
  })
  
  window.addEventListener('resize', () => chart.resize())
}

const initRankChart = () => {
  const chart = echarts.init(rankChart.value)
  
  chart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value'
    },
    yAxis: {
      type: 'category',
      data: ['培训室', '大会议室', '第二会议室', '第一会议室'].reverse()
    },
    series: [
      {
        name: '预约次数',
        type: 'bar',
        data: [25, 45, 38, 48].reverse(),
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#667eea' },
            { offset: 1, color: '#409eff' }
          ]),
          borderRadius: [0, 4, 4, 0]
        }
      }
    ]
  })
  
  window.addEventListener('resize', () => chart.resize())
}

const initTypeChart = () => {
  const chart = echarts.init(typeChart.value)
  
  chart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c}次 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      top: 'center'
    },
    series: [
      {
        name: '预约类型',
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
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          { value: 45, name: '产品会议', itemStyle: { color: '#409eff' } },
          { value: 35, name: '技术会议', itemStyle: { color: '#67c23a' } },
          { value: 25, name: '培训会议', itemStyle: { color: '#e6a23c' } },
          { value: 20, name: '其他会议', itemStyle: { color: '#909399' } }
        ]
      }
    ]
  })
  
  window.addEventListener('resize', () => chart.resize())
}

const initTimeChart = () => {
  const chart = echarts.init(timeChart.value)
  
  chart.setOption({
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: ['8:00', '9:00', '10:00', '11:00', '14:00', '15:00', '16:00', '17:00']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '预约次数',
        type: 'bar',
        data: [5, 18, 22, 15, 20, 18, 12, 8],
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#409eff' },
            { offset: 1, color: '#667eea' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      }
    ]
  })
  
  window.addEventListener('resize', () => chart.resize())
}

const exportReport = () => {
  ElMessage.info('正在生成报表，请稍候...')
  setTimeout(() => {
    ElMessage.success('报表导出成功')
  }, 1500)
}

onMounted(() => {
  loadList()
  loadChartData()
})
</script>

<style lang="scss" scoped>
.statistics-container {
  .stat-card {
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }
    
    .stat-content {
      display: flex;
      align-items: center;
      
      .stat-icon {
        width: 56px;
        height: 56px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        
        &.total {
          background: linear-gradient(135deg, #409eff 0%, #667eea 100%);
        }
        
        &.approved {
          background: linear-gradient(135deg, #67c23a 0%, #409eff 100%);
        }
        
        &.rate {
          background: linear-gradient(135deg, #e6a23c 0%, #f56c6c 100%);
        }
        
        &.avg {
          background: linear-gradient(135deg, #909399 0%, #606266 100%);
        }
      }
      
      .stat-text {
        margin-left: 16px;
        
        .stat-value {
          font-size: 28px;
          font-weight: bold;
          color: #303133;
        }
        
        .stat-label {
          font-size: 14px;
          color: #909399;
          margin-top: 4px;
        }
      }
    }
  }
  
  .chart-card {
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
  
  .list-card {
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
  }
}
</style>
