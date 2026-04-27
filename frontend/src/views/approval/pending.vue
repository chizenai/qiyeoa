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
          <el-tabs v-model="activeTab" @tab-click="handleTabClick">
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
              <el-tag :type="getTypeColor(row.type)" size="small" style="margin-right: 8px;">
                {{ getTypeText(row.type) }}
              </el-tag>
              <span class="title-text" @click="handleView(row)">
                {{ row.title }}
                <el-tag v-if="row.isUrgent" type="danger" size="small" style="margin-left: 8px;">
                  紧急
                </el-tag>
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="applicant" label="申请人" width="100" />
        <el-table-column prop="deptName" label="所属部门" width="120" />
        <el-table-column prop="createTime" label="申请时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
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
        <el-table-column prop="currentStep" label="当前节点" width="120">
          <template #default="{ row }">
            <el-tag type="warning" size="small">{{ row.currentStep }}</el-tag>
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
            <el-button type="primary" link size="small" @click="handleTransfer(row)">
              转交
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
    
    <el-dialog v-model="detailVisible" title="审批详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="审批类型">{{ getTypeText(currentDetail.type) }}</el-descriptions-item>
        <el-descriptions-item label="当前节点">
          <el-tag type="warning" size="small">{{ currentDetail.currentStep }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="标题" :span="2">{{ currentDetail.title }}</el-descriptions-item>
        <el-descriptions-item label="申请人">{{ currentDetail.applicant }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ formatDateTime(currentDetail.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ currentDetail.startTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ currentDetail.endTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="时长" v-if="currentDetail.days">{{ currentDetail.days }}天</el-descriptions-item>
        <el-descriptions-item label="金额" v-if="currentDetail.amount">￥{{ currentDetail.amount }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider content-position="left">申请原因</el-divider>
      <div class="reason-content">
        {{ currentDetail.reason || '无' }}
      </div>
      
      <el-divider content-position="left">审批流程</el-divider>
      <el-steps :active="currentStepIndex" align-center>
        <el-step
          v-for="(item, index) in currentDetail.processList"
          :key="index"
          :title="item.name"
          :description="item.status === 2 ? '已通过' : item.status === 3 ? '已驳回' : item.status === 1 ? '审批中' : '待审批'"
        />
      </el-steps>
      
      <el-divider content-position="left">处理意见</el-divider>
      <el-form :model="approvalForm" label-width="80px">
        <el-form-item label="意见">
          <el-radio-group v-model="approvalForm.action">
            <el-radio :value="1">通过</el-radio>
            <el-radio :value="0">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="approvalForm.remark" type="textarea" :rows="3" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="detailVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApproval">提交</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="transferVisible" title="转交审批" width="500px">
      <el-form :model="transferForm" :rules="transferRules" ref="transferRef" label-width="80px">
        <el-form-item label="转交人" prop="transferUserId">
          <el-select v-model="transferForm.transferUserId" placeholder="请选择转交人" filterable style="width: 100%;">
            <el-option
              v-for="user in userList"
              :key="user.id"
              :label="user.name"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="transferForm.remark" type="textarea" :rows="3" placeholder="请输入转交原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="transferVisible = false">取消</el-button>
        <el-button type="primary" @click="submitTransfer">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const activeTab = ref('all')

const pendingStats = reactive({
  pending: 5,
  urgent: 1,
  todayDone: 3,
  weekDone: 12
})

const pendingList = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const detailVisible = ref(false)
const currentDetail = ref({})
const approvalForm = reactive({
  action: 1,
  remark: ''
})

const transferVisible = ref(false)
const transferRef = ref(null)
const transferForm = reactive({
  transferUserId: null,
  remark: ''
})

const transferRules = {
  transferUserId: [{ required: true, message: '请选择转交人', trigger: 'change' }]
}

const userList = ref([
  { id: 1, name: '李经理' },
  { id: 2, name: '王总监' },
  { id: 3, name: '赵副总' }
])

const currentStepIndex = computed(() => {
  if (!currentDetail.value.processList) return 0
  const index = currentDetail.value.processList.findIndex(item => item.status === 1)
  return index >= 0 ? index : currentDetail.value.processList.length - 1
})

const loadList = () => {
  loading.value = true
  
  setTimeout(() => {
    const mockData = [
      {
        id: 1,
        type: 1,
        title: '2024年春节年假申请',
        applicant: '张三',
        deptName: '技术部',
        createTime: '2024-01-15 10:30:00',
        startTime: '2024-02-10 00:00:00',
        endTime: '2024-02-17 23:59:59',
        days: 8,
        currentStep: '部门经理审批',
        isUrgent: false,
        reason: '回家过春节，看望父母。'
      },
      {
        id: 2,
        type: 2,
        title: '项目上线紧急加班申请',
        applicant: '李四',
        deptName: '技术部',
        createTime: '2024-01-15 09:00:00',
        startTime: '2024-01-15 18:00:00',
        endTime: '2024-01-16 02:00:00',
        days: 1,
        currentStep: '部门经理审批',
        isUrgent: true,
        reason: '项目需要在16号凌晨上线，需要加班处理最后问题。'
      },
      {
        id: 3,
        type: 4,
        title: '客户招待报销申请',
        applicant: '王五',
        deptName: '市场部',
        createTime: '2024-01-14 16:00:00',
        amount: 2580,
        currentStep: '财务审批',
        isUrgent: false,
        reason: '招待重要客户，餐饮费用。'
      },
      {
        id: 4,
        type: 3,
        title: '上海出差申请',
        applicant: '赵六',
        deptName: '产品部',
        createTime: '2024-01-14 11:00:00',
        startTime: '2024-01-20 08:00:00',
        endTime: '2024-01-21 18:00:00',
        days: 2,
        currentStep: '部门经理审批',
        isUrgent: false,
        reason: '参加上海产品展会。'
      },
      {
        id: 5,
        type: 5,
        title: '新员工电脑设备申领',
        applicant: '钱七',
        deptName: '人事部',
        createTime: '2024-01-13 14:00:00',
        currentStep: '部门经理审批',
        isUrgent: false,
        reason: '新员工入职，需要申领办公电脑和显示器。'
      }
    ]
    
    pendingList.value = mockData
    pagination.total = mockData.length
    loading.value = false
  }, 500)
}

const handleTabClick = () => {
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

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const handleView = (row) => {
  currentDetail.value = {
    ...row,
    processList: [
      { name: '发起申请', status: 2, operator: row.applicant },
      { name: '部门经理审批', status: 1, operator: null },
      { name: '人事确认', status: 0, operator: null }
    ]
  }
  approvalForm.action = 1
  approvalForm.remark = ''
  detailVisible.value = true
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
  }).then(() => {
    ElMessage.success('审批通过')
    removeFromList(row.id)
  }).catch(() => {})
}

const handleReject = (row) => {
  ElMessageBox.prompt('请输入驳回原因', '驳回申请', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '请输入驳回原因'
  }).then(({ value }) => {
    ElMessage.success('已驳回')
    removeFromList(row.id)
  }).catch(() => {})
}

const handleTransfer = (row) => {
  transferForm.transferUserId = null
  transferForm.remark = ''
  transferVisible.value = true
}

const submitApproval = () => {
  const actionText = approvalForm.action === 1 ? '通过' : '驳回'
  ElMessageBox.confirm(`确定要${actionText}该申请吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: approvalForm.action === 1 ? 'success' : 'warning'
  }).then(() => {
    detailVisible.value = false
    ElMessage.success(`已${actionText}`)
    removeFromList(currentDetail.value.id)
  }).catch(() => {})
}

const submitTransfer = async () => {
  await transferRef.value.validate()
  ElMessageBox.confirm('确定要转交该审批吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    transferVisible.value = false
    ElMessage.success('已转交')
    removeFromList(currentDetail.value.id)
  }).catch(() => {})
}

loadList()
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
}
</style>
