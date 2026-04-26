<template>
  <div class="history-container">
    <el-card class="search-card">
      <template #header>
        <div class="card-header">
          <span>搜索条件</span>
        </div>
      </template>
      
      <el-form :model="searchForm" :inline="true" label-width="100px">
        <el-form-item label="审批类型">
          <el-select v-model="searchForm.type" placeholder="全部类型" clearable style="width: 140px;">
            <el-option label="请假申请" :value="1" />
            <el-option label="加班申请" :value="2" />
            <el-option label="出差申请" :value="3" />
            <el-option label="报销申请" :value="4" />
            <el-option label="物资申领" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="审批状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 140px;">
            <el-option label="已通过" :value="2" />
            <el-option label="已驳回" :value="3" />
            <el-option label="已撤销" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="申请时间">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 280px;"
          />
        </el-form-item>
        <el-form-item label="关键字">
          <el-input v-model="searchForm.keyword" placeholder="标题/申请人" clearable style="width: 180px;" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadList">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="list-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>审批历史</span>
          <el-text type="info">共 {{ pagination.total }} 条记录</el-text>
        </div>
      </template>
      
      <el-table :data="historyList" style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <div class="title-cell">
              <el-tag :type="getTypeColor(row.type)" size="small" style="margin-right: 8px;">
                {{ getTypeText(row.type) }}
              </el-tag>
              <span class="title-text">{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="applicant" label="申请人" width="100" />
        <el-table-column prop="createTime" label="申请时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="completeTime" label="完成时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.completeTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="days" label="时长/金额" width="120">
          <template #default="{ row }">
            <template v-if="row.type === 1 || row.type === 2 || row.type === 3">
              {{ row.days }}天
            </template>
            <template v-else-if="row.type === 4">
              ￥{{ row.amount }}
            </template>
            <template v-else>
              -
            </template>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusColor(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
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
          @size-change="loadList"
          @current-change="loadList"
        />
      </div>
    </el-card>
    
    <el-dialog v-model="detailVisible" title="审批详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="审批类型">{{ getTypeText(currentDetail.type) }}</el-descriptions-item>
        <el-descriptions-item label="审批状态">
          <el-tag :type="getStatusColor(currentDetail.status)" size="small">
            {{ getStatusText(currentDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="标题" :span="2">{{ currentDetail.title }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ currentDetail.applicant }}</el-descriptions-item>
        <el-descriptions-item label="申请部门">{{ currentDetail.deptName }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatDateTime(currentDetail.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ formatDateTime(currentDetail.completeTime) }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ currentDetail.startTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ currentDetail.endTime || '-' }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider content-position="left">申请原因</el-divider>
      <div class="reason-content">
        {{ currentDetail.reason || '无' }}
      </div>
      
      <el-divider content-position="left">审批流程</el-divider>
      <el-timeline>
        <el-timeline-item
          v-for="(item, index) in currentDetail.processList"
          :key="index"
          :type="item.status === 2 ? 'success' : item.status === 3 ? 'danger' : 'warning'"
          :timestamp="item.time"
          placement="top"
        >
          <el-card :shadow="never" class="process-card">
            <div class="process-header">
              <span class="process-name">{{ item.name }}</span>
              <el-tag :type="item.status === 2 ? 'success' : item.status === 3 ? 'danger' : 'info'" size="small">
                {{ item.status === 2 ? '已通过' : item.status === 3 ? '已驳回' : '未处理' }}
              </el-tag>
            </div>
            <div class="process-content">
              <div v-if="item.operator">审批人：{{ item.operator }}</div>
              <div v-if="item.remark">意见：{{ item.remark }}</div>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import dayjs from 'dayjs'

const searchForm = reactive({
  type: null,
  status: null,
  dateRange: [],
  keyword: ''
})

const historyList = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const detailVisible = ref(false)
const currentDetail = ref({})

const loadList = () => {
  const mockData = [
    {
      id: 1,
      type: 1,
      title: '2023年年假申请',
      applicant: '张三',
      deptName: '技术部',
      createTime: '2023-12-20 10:30:00',
      completeTime: '2023-12-20 14:00:00',
      startTime: '2023-12-25 00:00:00',
      endTime: '2023-12-29 23:59:59',
      days: 5,
      status: 2,
      reason: '回家过圣诞节，看望父母。'
    },
    {
      id: 2,
      type: 2,
      title: '双11活动加班申请',
      applicant: '张三',
      deptName: '技术部',
      createTime: '2023-11-10 18:00:00',
      completeTime: '2023-11-10 18:30:00',
      startTime: '2023-11-10 18:00:00',
      endTime: '2023-11-11 02:00:00',
      days: 1,
      status: 2,
      reason: '双11活动需要保障系统稳定运行。'
    },
    {
      id: 3,
      type: 4,
      title: '差旅费报销申请',
      applicant: '张三',
      deptName: '技术部',
      createTime: '2023-11-05 14:00:00',
      completeTime: '2023-11-06 10:00:00',
      amount: 3580,
      status: 2,
      reason: '北京出差交通费和住宿费。'
    },
    {
      id: 4,
      type: 1,
      title: '事假申请',
      applicant: '张三',
      deptName: '技术部',
      createTime: '2023-10-15 10:00:00',
      completeTime: '2023-10-15 10:30:00',
      startTime: '2023-10-16 00:00:00',
      endTime: '2023-10-16 23:59:59',
      days: 1,
      status: 3,
      reason: '家里有事需要处理。'
    },
    {
      id: 5,
      type: 3,
      title: '深圳出差申请',
      applicant: '张三',
      deptName: '技术部',
      createTime: '2023-09-20 09:00:00',
      completeTime: '2023-09-20 11:00:00',
      startTime: '2023-09-25 08:00:00',
      endTime: '2023-09-27 18:00:00',
      days: 3,
      status: 4,
      reason: '参加技术分享会议。'
    }
  ]
  
  historyList.value = mockData
  pagination.total = mockData.length
}

const handleReset = () => {
  searchForm.type = null
  searchForm.status = null
  searchForm.dateRange = []
  searchForm.keyword = ''
  loadList()
}

const getTypeText = (type) => {
  const typeMap = {
    1: '请假申请',
    2: '加班申请',
    3: '出差申请',
    4: '报销申请',
    5: '物资申领'
  }
  return typeMap[type] || '未知'
}

const getTypeColor = (type) => {
  const colorMap = {
    1: 'primary',
    2: 'success',
    3: 'warning',
    4: 'danger',
    5: 'info'
  }
  return colorMap[type] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    2: '已通过',
    3: '已驳回',
    4: '已撤销'
  }
  return statusMap[status] || '未知'
}

const getStatusColor = (status) => {
  const colorMap = {
    2: 'success',
    3: 'danger',
    4: 'info'
  }
  return colorMap[status] || 'info'
}

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const handleView = (row) => {
  currentDetail.value = {
    ...row,
    processList: row.status === 2 ? [
      { name: '发起申请', status: 2, operator: row.applicant, time: row.createTime, remark: '' },
      { name: '部门经理审批', status: 2, operator: '李经理', time: '2023-12-20 11:00:00', remark: '同意' },
      { name: '人事确认', status: 2, operator: '王人事', time: row.completeTime, remark: '已备案' }
    ] : row.status === 3 ? [
      { name: '发起申请', status: 2, operator: row.applicant, time: row.createTime, remark: '' },
      { name: '部门经理审批', status: 3, operator: '李经理', time: row.completeTime, remark: '工作任务繁重，建议延后请假' }
    ] : [
      { name: '发起申请', status: 2, operator: row.applicant, time: row.createTime, remark: '' },
      { name: '撤销申请', status: 3, operator: row.applicant, time: row.completeTime, remark: '行程有变，取消出差' }
    ]
  }
  detailVisible.value = true
}

loadList()
</script>

<style lang="scss" scoped>
.history-container {
  .search-card {
    .card-header {
      font-weight: bold;
    }
  }
  
  .list-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
    }
    
    .title-cell {
      display: flex;
      align-items: center;
      
      .title-text {
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        max-width: 200px;
      }
    }
  }
  
  .reason-content {
    padding: 12px;
    background-color: #f5f7fa;
    border-radius: 4px;
    line-height: 1.6;
    color: #303133;
  }
  
  .process-card {
    .process-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 8px;
      
      .process-name {
        font-weight: bold;
        font-size: 14px;
      }
    }
    
    .process-content {
      font-size: 13px;
      color: #606266;
      line-height: 1.6;
    }
  }
}
</style>
