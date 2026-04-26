<template>
  <div class="my-reservation-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon all">
              <el-icon :size="28"><Document /></el-icon>
            </div>
            <div class="stat-text">
              <div class="stat-value">{{ statsData.total }}</div>
              <div class="stat-label">全部预约</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon pending">
              <el-icon :size="28"><Clock /></el-icon>
            </div>
            <div class="stat-text">
              <div class="stat-value">{{ statsData.pending }}</div>
              <div class="stat-label">待审核</div>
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
            <div class="stat-icon cancelled">
              <el-icon :size="28"><CircleClose /></el-icon>
            </div>
            <div class="stat-text">
              <div class="stat-value">{{ statsData.cancelled }}</div>
              <div class="stat-label">已取消</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card class="list-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <el-tabs v-model="activeTab" @tab-click="handleTabClick">
            <el-tab-pane label="全部" name="all" />
            <el-tab-pane label="待审核" name="pending" />
            <el-tab-pane label="已通过" name="approved" />
            <el-tab-pane label="已取消" name="cancelled" />
          </el-tabs>
          <div class="header-actions">
            <el-select v-model="searchForm.status" placeholder="状态筛选" clearable style="width: 120px;">
              <el-option label="待审核" :value="2" />
              <el-option label="已通过" :value="1" />
              <el-option label="已取消" :value="3" />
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
              搜索
            </el-button>
          </div>
        </div>
      </template>
      
      <el-table :data="reservationList" style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="roomName" label="会议室" width="120" />
        <el-table-column prop="title" label="会议主题" min-width="200">
          <template #default="{ row }">
            <div class="title-cell">
              <span>{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="date" label="日期" width="120">
          <template #default="{ row }">
            {{ formatDate(row.date, 'YYYY-MM-DD') }}
          </template>
        </el-table-column>
        <el-table-column prop="time" label="时间" width="180">
          <template #default="{ row }">
            {{ row.startTime }} - {{ row.endTime }}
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
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              详情
            </el-button>
            <el-button 
              type="danger" 
              link 
              size="small" 
              @click="handleCancel(row)"
              v-if="row.status !== 3 && !isPast(row.date, row.endTime)"
            >
              取消预约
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
          @size-change="loadList"
          @current-change="loadList"
        />
      </div>
    </el-card>
    
    <el-dialog v-model="detailVisible" title="预约详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="会议室">{{ currentReservation.roomName }}</el-descriptions-item>
        <el-descriptions-item label="会议主题">{{ currentReservation.title }}</el-descriptions-item>
        <el-descriptions-item label="预约日期">{{ formatDate(currentReservation.date, 'YYYY年MM月DD日') }}</el-descriptions-item>
        <el-descriptions-item label="预约时间">{{ currentReservation.startTime }} - {{ currentReservation.endTime }}</el-descriptions-item>
        <el-descriptions-item label="参会人数">{{ currentReservation.attendeeCount }}人</el-descriptions-item>
        <el-descriptions-item label="预约状态">
          <el-tag :type="getStatusType(currentReservation.status)" size="small">
            {{ getStatusText(currentReservation.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预约人">{{ currentReservation.organizer }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(currentReservation.createTime) }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider v-if="currentReservation.attendees && currentReservation.attendees.length > 0" />
      
      <div class="detail-section" v-if="currentReservation.attendees && currentReservation.attendees.length > 0">
        <div class="section-title">参会人员</div>
        <div class="attendee-list">
          <el-tag v-for="attendee in currentReservation.attendees" :key="attendee" style="margin: 4px;">
            {{ attendee }}
          </el-tag>
        </div>
      </div>
      
      <el-divider v-if="currentReservation.description" />
      
      <div class="detail-section" v-if="currentReservation.description">
        <div class="section-title">会议说明</div>
        <div class="section-content">{{ currentReservation.description }}</div>
      </div>
      
      <el-divider v-if="currentReservation.reviewComment" />
      
      <div class="detail-section" v-if="currentReservation.reviewComment">
        <div class="section-title">审核意见</div>
        <div class="review-info">
          <div class="reviewer-info">
            <span>审核人：{{ currentReservation.reviewer }}</span>
            <span>审核时间：{{ formatDateTime(currentReservation.reviewTime) }}</span>
          </div>
          <div class="review-comment">{{ currentReservation.reviewComment }}</div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button 
          type="danger" 
          @click="cancelReservation" 
          v-if="currentReservation.status !== 3 && !isPast(currentReservation.date, currentReservation.endTime)"
        >
          取消预约
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const activeTab = ref('all')
const detailVisible = ref(false)
const currentReservation = ref({})

const statsData = reactive({
  total: 12,
  pending: 2,
  approved: 8,
  cancelled: 2
})

const searchForm = reactive({
  status: null,
  dateRange: []
})

const reservationList = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const formatDate = (date, format) => {
  return dayjs(date).format(format)
}

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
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

const isPast = (date, time) => {
  if (!date) return false
  const reservationTime = dayjs(date + ' ' + (time || '23:59:59'))
  return reservationTime.isBefore(dayjs())
}

const loadList = () => {
  const mockData = [
    {
      id: 1,
      roomName: '第一会议室',
      title: '产品需求评审会议',
      date: '2024-01-16',
      startTime: '09:00',
      endTime: '10:30',
      attendeeCount: 8,
      attendees: ['张三', '李四', '王五', '赵六', '钱七', '孙八', '周九', '吴十'],
      status: 1,
      organizer: '张三',
      createTime: '2024-01-15 10:00:00',
      description: '讨论新功能需求，确认产品设计方案',
      reviewer: '李经理',
      reviewTime: '2024-01-15 11:00:00',
      reviewComment: '同意预约，请准时参加'
    },
    {
      id: 2,
      roomName: '第二会议室',
      title: '技术架构讨论会',
      date: '2024-01-16',
      startTime: '14:00',
      endTime: '16:00',
      attendeeCount: 5,
      attendees: ['张三', '李四', '王五', '赵六', '钱七'],
      status: 2,
      organizer: '张三',
      createTime: '2024-01-15 14:00:00',
      description: '讨论系统架构设计，确定技术方案',
      reviewer: null,
      reviewTime: null,
      reviewComment: null
    },
    {
      id: 3,
      roomName: '大会议室',
      title: '季度工作总结会议',
      date: '2024-01-19',
      startTime: '10:00',
      endTime: '12:00',
      attendeeCount: 30,
      attendees: ['全体员工'],
      status: 1,
      organizer: '张三',
      createTime: '2024-01-10 09:00:00',
      description: '总结Q4工作，规划Q1目标',
      reviewer: '王总监',
      reviewTime: '2024-01-10 10:00:00',
      reviewComment: '同意，请提前准备好PPT'
    },
    {
      id: 4,
      roomName: '第一会议室',
      title: '新员工培训',
      date: '2024-01-10',
      startTime: '14:00',
      endTime: '17:00',
      attendeeCount: 10,
      attendees: ['新入职员工'],
      status: 3,
      organizer: '张三',
      createTime: '2024-01-08 10:00:00',
      description: '新员工入职培训，介绍公司文化和规章制度',
      reviewer: '李经理',
      reviewTime: '2024-01-08 11:00:00',
      reviewComment: '已取消，原因：新员工入职时间调整'
    },
    {
      id: 5,
      roomName: '第二会议室',
      title: '项目进度汇报',
      date: '2024-01-08',
      startTime: '10:00',
      endTime: '11:00',
      attendeeCount: 6,
      attendees: ['张三', '李四', '王五', '赵六', '钱七', '孙八'],
      status: 1,
      organizer: '张三',
      createTime: '2024-01-07 16:00:00',
      description: '汇报OA系统开发进度，讨论后续计划',
      reviewer: '李经理',
      reviewTime: '2024-01-07 17:00:00',
      reviewComment: '同意，请准备好进度报告'
    }
  ]
  
  reservationList.value = mockData
  pagination.total = mockData.length
}

const handleTabClick = () => {
  loadList()
}

const handleView = (row) => {
  currentReservation.value = { ...row }
  detailVisible.value = true
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = 3
    statsData.cancelled++
    statsData.approved--
    ElMessage.success('已取消预约')
  }).catch(() => {})
}

const cancelReservation = () => {
  ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    currentReservation.value.status = 3
    statsData.cancelled++
    statsData.approved--
    ElMessage.success('已取消预约')
    detailVisible.value = false
    loadList()
  }).catch(() => {})
}

onMounted(() => {
  loadList()
})
</script>

<style lang="scss" scoped>
.my-reservation-container {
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
        
        &.all {
          background: linear-gradient(135deg, #409eff 0%, #667eea 100%);
        }
        
        &.pending {
          background: linear-gradient(135deg, #e6a23c 0%, #f56c6c 100%);
        }
        
        &.approved {
          background: linear-gradient(135deg, #67c23a 0%, #409eff 100%);
        }
        
        &.cancelled {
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
    
    .title-cell {
      span {
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        display: block;
      }
    }
  }
  
  .detail-section {
    margin-bottom: 16px;
    
    .section-title {
      font-size: 14px;
      font-weight: 500;
      color: #303133;
      margin-bottom: 12px;
    }
    
    .section-content {
      font-size: 14px;
      line-height: 2;
      color: #606266;
      padding: 12px;
      background-color: #f5f7fa;
      border-radius: 4px;
    }
    
    .attendee-list {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
    }
    
    .review-info {
      .reviewer-info {
        display: flex;
        flex-wrap: wrap;
        gap: 16px;
        font-size: 14px;
        color: #606266;
        margin-bottom: 8px;
      }
      
      .review-comment {
        font-size: 14px;
        line-height: 1.8;
        color: #303133;
        padding: 12px;
        background-color: #fafafa;
        border-radius: 4px;
        border-left: 3px solid #409eff;
      }
    }
  }
}
</style>
