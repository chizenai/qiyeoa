<template>
  <div class="pending-container">
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card pending">
          <div class="stat-content">
            <div class="stat-title">待我审批</div>
            <div class="stat-value">{{ pendingStats.pending }}</div>
          </div>
          <div class="stat-icon">
            <el-icon><Warning /></el-icon>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card urgent">
          <div class="stat-content">
            <div class="stat-title">紧急审批</div>
            <div class="stat-value">{{ pendingStats.urgent }}</div>
          </div>
          <div class="stat-icon">
            <el-icon><BellFilled /></el-icon>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card done">
          <div class="stat-content">
            <div class="stat-title">今日已办</div>
            <div class="stat-value">{{ pendingStats.todayDone }}</div>
          </div>
          <div class="stat-icon">
            <el-icon><CircleCheck /></el-icon>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card total">
          <div class="stat-content">
            <div class="stat-title">本周已办</div>
            <div class="stat-value">{{ pendingStats.weekDone }}</div>
          </div>
          <div class="stat-icon">
            <el-icon><DataLine /></el-icon>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <el-tabs v-model="activeTab" @tab-change="handleTabClick">
            <el-tab-pane label="全部待办" name="all" />
            <el-tab-pane label="请假申请" name="leave" />
            <el-tab-pane label="加班申请" name="overtime" />
            <el-tab-pane label="出差申请" name="business" />
            <el-tab-pane label="报销申请" name="reimburse" />
            <el-tab-pane label="物资申领" name="supplies" />
          </el-tabs>
        </div>
      </template>
      
      <el-table :data="pendingList" style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <div class="title-cell">
              <el-tag :type="getTypeColor(row.processType)" size="small" style="margin-right: 8px;">
                {{ getTypeText(row.processType) }}
              </el-tag>
              <span class="title-text" @click="handleView(row)">
                {{ row.title }}
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="申请人" width="100" />
        <el-table-column prop="createTime" label="申请时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="days" label="时长/金额" width="120">
          <template #default="{ row }">
            <template v-if="row.processType === 1 || row.processType === 2 || row.processType === 3">
              {{ row.days }}天
            </template>
            <template v-else-if="row.processType === 4">
              ￥{{ row.amount }}
            </template>
            <template v-else>
              -
            </template>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              详情
            </el-button>
            <el-button type="success" link size="small" @click="handleApprove(row)">
              通过
            </el-button>
            <el-button type="danger" link size="small" @click="handleReject(row)">
              驳回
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
    
    <el-dialog v-model="detailVisible" title="审批详情" width="700px" :close-on-click-modal="false">
      <el-descriptions :column="2" border v-loading="detailLoading">
        <el-descriptions-item label="审批类型">{{ getTypeText(currentDetail.processType) }}</el-descriptions-item>
        <el-descriptions-item label="审批状态">
          <el-tag :type="getStatusColor(currentDetail.status)" size="small">
            {{ getStatusText(currentDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="标题" :span="2">{{ currentDetail.title }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ currentDetail.userName }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatDateTime(currentDetail.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="开始时间" v-if="currentDetail.startTime">{{ formatDateTime(currentDetail.startTime) }}</el-descriptions-item>
        <el-descriptions-item label="结束时间" v-if="currentDetail.endTime">{{ formatDateTime(currentDetail.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="时长" v-if="currentDetail.days">{{ currentDetail.days }}天</el-descriptions-item>
        <el-descriptions-item label="金额" v-if="currentDetail.amount">￥{{ currentDetail.amount }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider content-position="left">申请原因</el-divider>
      <div class="reason-content">
        {{ currentDetail.reason || '无' }}
      </div>
      
      <el-divider content-position="left">审批流程</el-divider>
      <el-steps :active="currentStepIndex" align-center finish-status="success">
        <el-step
          v-for="(item, index) in currentDetail.processList"
          :key="index"
          :title="item.nodeName"
          :description="getProcessStepDescription(item)"
        />
      </el-steps>
      
      <el-timeline style="margin-top: 20px;">
        <el-timeline-item
          v-for="(item, index) in currentDetail.processList"
          :key="index"
          :type="item.approveResult === 1 ? 'success' : item.approveResult === 2 ? 'danger' : 'warning'"
          :timestamp="formatDateTime(item.approveTime)"
          placement="top"
        >
          <el-card :shadow="never" class="process-card">
            <div class="process-header">
              <span class="process-name">{{ item.nodeName }}</span>
              <el-tag :type="item.approveResult === 1 ? 'success' : item.approveResult === 2 ? 'danger' : 'info'" size="small">
                {{ item.approveResult === 1 ? '已通过' : item.approveResult === 2 ? '已驳回' : '待审批' }}
              </el-tag>
            </div>
            <div class="process-content">
              <div v-if="item.approverName">审批人：{{ item.approverName }}</div>
              <div v-if="item.comment">意见：{{ item.comment }}</div>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      
      <el-divider content-position="left" v-if="currentDetail.status === 1">处理意见</el-divider>
      <el-form :model="approvalForm" label-width="80px" v-if="currentDetail.status === 1">
        <el-form-item label="意见">
          <el-radio-group v-model="approvalForm.action">
            <el-radio :value="1">通过</el-radio>
            <el-radio :value="0">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="approvalForm.comment" type="textarea" :rows="3" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="submitApproval" v-if="currentDetail.status === 1">
          {{ approvalForm.action === 1 ? '通过' : '驳回' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { getPendingList, approveApproval, rejectApproval, getApprovalById, getStats } from '@/api/approval'

const loading = ref(false)
const detailLoading = ref(false)
const activeTab = ref('all')

const pendingStats = reactive({
  pending: 0,
  urgent: 0,
  todayDone: 0,
  weekDone: 0
})

const pendingList = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const detailVisible = ref(false)
const currentDetail = ref({
  processList: []
})
const approvalForm = reactive({
  action: 1,
  comment: ''
})

const currentStepIndex = computed(() => {
  if (!currentDetail.value.processList || currentDetail.value.processList.length === 0) return 0
  const index = currentDetail.value.processList.findIndex(item => item.approveResult == null || item.approveResult === 0)
  return index >= 0 ? index : currentDetail.value.processList.length
})

const getProcessStepDescription = (item) => {
  if (item.approveResult === 1) return '已通过'
  if (item.approveResult === 2) return '已驳回'
  return '待审批'
}

const loadStats = async () => {
  try {
    const res = await getStats()
    if (res.code === 200) {
      pendingStats.pending = res.data.pending || 0
      pendingStats.todayDone = res.data.todayDone || 0
      pendingStats.weekDone = res.data.weekDone || 0
    }
  } catch (e) {
    console.error('Load stats error:', e)
  }
}

const getTabType = () => {
  const typeMap = {
    'all': null,
    'leave': 1,
    'overtime': 2,
    'business': 3,
    'reimburse': 4,
    'supplies': 5
  }
  return typeMap[activeTab.value]
}

const loadList = async () => {
  loading.value = true
  try {
    const res = await getPendingList({
      page: pagination.page,
      size: pagination.size,
      type: getTabType()
    })
    if (res.code === 200) {
      pendingList.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (e) {
    console.error('Load list error:', e)
  } finally {
    loading.value = false
  }
}

const handleTabClick = () => {
  pagination.page = 1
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
    0: '草稿',
    1: '审批中',
    2: '已通过',
    3: '已驳回',
    4: '已撤销'
  }
  return statusMap[status] || '未知'
}

const getStatusColor = (status) => {
  const colorMap = {
    0: 'info',
    1: 'warning',
    2: 'success',
    3: 'danger',
    4: 'info'
  }
  return colorMap[status] || 'info'
}

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const handleView = async (row) => {
  detailLoading.value = true
  try {
    const res = await getApprovalById(row.id)
    if (res.code === 200) {
      currentDetail.value = res.data
      approvalForm.action = 1
      approvalForm.comment = ''
      detailVisible.value = true
    }
  } catch (e) {
    console.error('Get detail error:', e)
  } finally {
    detailLoading.value = false
  }
}

const removeFromList = (id) => {
  const index = pendingList.value.findIndex(item => item.id === id)
  if (index > -1) {
    pendingList.value.splice(index, 1)
    pagination.total = pendingList.value.length
    pendingStats.pending = Math.max(0, pendingStats.pending - 1)
  }
}

const handleApprove = (row) => {
  ElMessageBox.confirm('确定要通过该申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      const res = await approveApproval({
        applicationId: row.id,
        comment: '同意'
      })
      if (res.code === 200) {
        ElMessage.success('审批通过')
        removeFromList(row.id)
      }
    } catch (e) {
      console.error('Approve error:', e)
    }
  }).catch(() => {})
}

const handleReject = (row) => {
  ElMessageBox.prompt('请输入驳回原因', '驳回申请', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '请输入驳回原因'
  }).then(async ({ value }) => {
    try {
      const res = await rejectApproval({
        applicationId: row.id,
        comment: value || '驳回'
      })
      if (res.code === 200) {
        ElMessage.success('已驳回')
        removeFromList(row.id)
      }
    } catch (e) {
      console.error('Reject error:', e)
    }
  }).catch(() => {})
}

const submitApproval = async () => {
  const actionText = approvalForm.action === 1 ? '通过' : '驳回'
  ElMessageBox.confirm(`确定要${actionText}该申请吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: approvalForm.action === 1 ? 'success' : 'warning'
  }).then(async () => {
    try {
      let res
      if (approvalForm.action === 1) {
        res = await approveApproval({
          applicationId: currentDetail.value.id,
          comment: approvalForm.comment
        })
      } else {
        res = await rejectApproval({
          applicationId: currentDetail.value.id,
          comment: approvalForm.comment
        })
      }
      
      if (res.code === 200) {
        detailVisible.value = false
        ElMessage.success(`已${actionText}`)
        removeFromList(currentDetail.value.id)
      }
    } catch (e) {
      console.error('Submit error:', e)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadStats()
  loadList()
})
</script>

<style lang="scss" scoped>
.pending-container {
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
      
      &.pending {
        background: linear-gradient(135deg, #409eff 0%, #667eea 100%);
      }
      
      &.urgent {
        background: linear-gradient(135deg, #f56c6c 0%, #e6a23c 100%);
      }
      
      &.done {
        background: linear-gradient(135deg, #67c23a 0%, #409eff 100%);
      }
      
      &.total {
        background: linear-gradient(135deg, #909399 0%, #606266 100%);
      }
    }
  }
  
  .list-card {
    .card-header {
      font-weight: bold;
    }
    
    .title-cell {
      display: flex;
      align-items: center;
      
      .title-text {
        cursor: pointer;
        color: #303133;
        
        &:hover {
          color: #409eff;
        }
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
