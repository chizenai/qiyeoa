<template>
  <div class="my-approval-container">
    <el-card class="action-card">
      <template #header>
        <div class="card-header">
          <span>发起审批</span>
        </div>
      </template>
      
      <el-row :gutter="20">
        <el-col :span="3" v-for="type in approvalTypes" :key="type.value">
          <router-link :to="type.path" class="approval-type-card">
            <div class="type-icon" :style="{ background: type.color }">
              <el-icon :size="32"><component :is="type.icon" /></el-icon>
            </div>
            <div class="type-name">{{ type.label }}</div>
          </router-link>
        </el-col>
      </el-row>
    </el-card>
    
    <el-card class="list-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>我的审批记录</span>
          <div class="header-actions">
            <el-select v-model="searchForm.type" placeholder="审批类型" clearable style="width: 120px;">
              <el-option label="请假" :value="1" />
              <el-option label="加班" :value="2" />
              <el-option label="出差" :value="3" />
              <el-option label="报销" :value="4" />
              <el-option label="物资申领" :value="5" />
            </el-select>
            <el-select v-model="searchForm.status" placeholder="审批状态" clearable style="width: 120px; margin-left: 10px;">
              <el-option label="待提交" :value="0" />
              <el-option label="审批中" :value="1" />
              <el-option label="已通过" :value="2" />
              <el-option label="已驳回" :value="3" />
              <el-option label="已撤销" :value="4" />
            </el-select>
            <el-button type="primary" size="small" style="margin-left: 10px;" @click="loadList">
              查询
            </el-button>
          </div>
        </div>
      </template>
      
      <el-table :data="approvalList" style="width: 100%">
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
        <el-table-column prop="createTime" label="发起时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="currentApprover" label="当前审批人" width="120">
          <template #default="{ row }">
            {{ row.currentApprover || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusColor(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              查看
            </el-button>
            <el-button type="primary" link size="small" v-if="row.status === 0" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="success" link size="small" v-if="row.status === 0" @click="handleSubmit(row)">
              提交
            </el-button>
            <el-button type="warning" link size="small" v-if="row.status === 1" @click="handleCancel(row)">
              撤销
            </el-button>
            <el-button type="primary" link size="small" v-if="row.status === 3" @click="handleResubmit(row)">
              重新提交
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
        <el-descriptions-item label="审批状态">
          <el-tag :type="getStatusColor(currentDetail.status)" size="small">
            {{ getStatusText(currentDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="标题" :span="2">{{ currentDetail.title }}</el-descriptions-item>
        <el-descriptions-item label="发起人">{{ currentDetail.creator }}</el-descriptions-item>
        <el-descriptions-item label="发起时间">{{ formatDateTime(currentDetail.createTime) }}</el-descriptions-item>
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
      <el-timeline>
        <el-timeline-item
          v-for="(item, index) in currentDetail.processList"
          :key="index"
          :type="item.status === 1 ? 'primary' : item.status === 2 ? 'success' : item.status === 3 ? 'danger' : 'warning'"
          :timestamp="item.time"
          placement="top"
        >
          <el-card :shadow="item.status === 0 ? 'hover' : 'never'" class="process-card">
            <div class="process-header">
              <span class="process-name">{{ item.name }}</span>
              <el-tag :type="item.status === 2 ? 'success' : item.status === 3 ? 'danger' : 'info'" size="small">
                {{ item.status === 0 ? '待审批' : item.status === 1 ? '审批中' : item.status === 2 ? '已通过' : '已驳回' }}
              </el-tag>
            </div>
            <div class="process-content">
              <div v-if="item.operator">审批人：{{ item.operator }}</div>
              <div v-if="item.remark">备注：{{ item.remark }}</div>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="submitFormVisible" title="填写申请" width="600px">
      <el-form :model="submitForm" :rules="submitRules" ref="submitRef" label-width="100px">
        <el-form-item label="审批类型" prop="type">
          <el-select v-model="submitForm.type" placeholder="请选择审批类型" style="width: 100%;">
            <el-option label="请假申请" :value="1" />
            <el-option label="加班申请" :value="2" />
            <el-option label="出差申请" :value="3" />
            <el-option label="报销申请" :value="4" />
            <el-option label="物资申领" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="submitForm.title" placeholder="请输入申请标题" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="submitForm.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="submitForm.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="金额" prop="amount" v-if="submitForm.type === 4">
          <el-input-number v-model="submitForm.amount" :precision="2" :min="0" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="申请原因" prop="reason">
          <el-input v-model="submitForm.reason" type="textarea" :rows="4" placeholder="请输入申请原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="submitFormVisible = false">取消</el-button>
        <el-button @click="saveDraft">保存草稿</el-button>
        <el-button type="primary" @click="submitApproval">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const approvalTypes = [
  { value: 1, label: '请假申请', icon: 'Calendar', color: '#409eff', path: '/approval/my-approval' },
  { value: 2, label: '加班申请', icon: 'Timer', color: '#67c23a', path: '/approval/my-approval' },
  { value: 3, label: '出差申请', icon: 'Location', color: '#e6a23c', path: '/approval/my-approval' },
  { value: 4, label: '报销申请', icon: 'Money', color: '#f56c6c', path: '/approval/my-approval' },
  { value: 5, label: '物资申领', icon: 'Box', color: '#909399', path: '/approval/my-approval' }
]

const searchForm = reactive({
  type: null,
  status: null
})

const approvalList = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const detailVisible = ref(false)
const currentDetail = ref({})

const submitFormVisible = ref(false)
const submitRef = ref(null)
const submitForm = reactive({
  type: null,
  title: '',
  startTime: null,
  endTime: null,
  amount: 0,
  reason: ''
})

const submitRules = {
  type: [{ required: true, message: '请选择审批类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入申请标题', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  reason: [{ required: true, message: '请输入申请原因', trigger: 'blur' }]
}

const loadList = () => {
  const mockData = [
    {
      id: 1,
      type: 1,
      title: '2024年春节年假申请',
      creator: '张三',
      createTime: '2024-01-15 10:30:00',
      startTime: '2024-02-10 00:00:00',
      endTime: '2024-02-17 23:59:59',
      days: 8,
      currentApprover: '李经理',
      status: 1,
      reason: '回家过春节，看望父母。'
    },
    {
      id: 2,
      type: 2,
      title: '项目上线加班申请',
      creator: '张三',
      createTime: '2024-01-12 18:00:00',
      startTime: '2024-01-12 18:00:00',
      endTime: '2024-01-13 02:00:00',
      currentApprover: null,
      status: 2,
      reason: '项目需要在13号上线，需要加班处理最后问题。'
    },
    {
      id: 3,
      type: 4,
      title: '客户招待报销申请',
      creator: '张三',
      createTime: '2024-01-10 14:00:00',
      amount: 2580,
      currentApprover: '王总监',
      status: 1,
      reason: '招待重要客户，餐饮费用。'
    },
    {
      id: 4,
      type: 3,
      title: '上海出差申请',
      creator: '张三',
      createTime: '2024-01-08 09:00:00',
      startTime: '2024-01-15 08:00:00',
      endTime: '2024-01-16 18:00:00',
      days: 2,
      currentApprover: null,
      status: 0,
      reason: '参加上海产品展会。'
    },
    {
      id: 5,
      type: 1,
      title: '事假申请',
      creator: '张三',
      createTime: '2024-01-05 10:00:00',
      startTime: '2024-01-06 00:00:00',
      endTime: '2024-01-06 23:59:59',
      days: 1,
      currentApprover: null,
      status: 3,
      reason: '家里有事需要处理。'
    }
  ]
  
  approvalList.value = mockData
  pagination.total = mockData.length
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
    0: '待提交',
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

const handleView = (row) => {
  currentDetail.value = {
    ...row,
    processList: [
      { name: '发起申请', status: 2, operator: '张三', time: '2024-01-15 10:30:00', remark: '' },
      { name: '部门经理审批', status: 1, operator: '李经理', time: '2024-01-15 14:00:00', remark: '' },
      { name: '人事确认', status: 0, operator: null, time: '', remark: '' }
    ]
  }
  detailVisible.value = true
}

const handleEdit = (row) => {
  ElMessage.info('进入编辑页面')
}

const handleSubmit = (row) => {
  ElMessageBox.confirm('确定要提交该申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = 1
    ElMessage.success('提交成功')
    loadList()
  }).catch(() => {})
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确定要撤销该申请吗？撤销后需要重新提交。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.status = 4
    ElMessage.success('已撤销')
    loadList()
  }).catch(() => {})
}

const handleResubmit = (row) => {
  ElMessage.info('重新提交申请')
}

const saveDraft = async () => {
  await submitRef.value.validate()
  ElMessage.success('草稿已保存')
  submitFormVisible.value = false
}

const submitApproval = async () => {
  await submitRef.value.validate()
  ElMessageBox.confirm('确定要提交该申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('申请已提交')
    submitFormVisible.value = false
    loadList()
  }).catch(() => {})
}

loadList()
</script>

<style lang="scss" scoped>
.my-approval-container {
  .action-card {
    .card-header {
      font-weight: bold;
    }
    
    .approval-type-card {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 20px;
      text-decoration: none;
      border: 1px solid #ebeef5;
      border-radius: 8px;
      transition: all 0.3s;
      
      &:hover {
        border-color: #409eff;
        box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
        
        .type-name {
          color: #409eff;
        }
      }
      
      .type-icon {
        width: 64px;
        height: 64px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        margin-bottom: 12px;
      }
      
      .type-name {
        font-size: 14px;
        color: #303133;
        transition: color 0.3s;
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
  
  .reason-content {
    padding: 12px;
    background-color: #f5f7fa;
    border-radius: 4px;
    line-height: 1.6;
    color: #303133;
  }
}
</style>
