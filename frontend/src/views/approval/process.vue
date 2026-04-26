<template>
  <div class="process-container">
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>流程管理</span>
          <el-button type="primary" size="small" @click="showAddDialog">
            <el-icon><Plus /></el-icon>
            新建流程
          </el-button>
        </div>
      </template>
      
      <el-table :data="processList" style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="name" label="流程名称" min-width="150">
          <template #default="{ row }">
            <div class="name-cell">
              <div class="name-icon" :style="{ background: getTypeColor(row.type) }">
              </div>
              <span class="name-text">{{ row.name }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="流程类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.type)" size="small">
              {{ getTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="stepCount" label="审批节点" width="100">
          <template #default="{ row }">
            {{ row.stepCount }}个
          </template>
        </el-table-column>
        <el-table-column prop="creator" label="创建人" width="100" />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              详情
            </el-button>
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
          @size-change="loadList"
          @current-change="loadList"
        />
      </div>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form :model="processForm" :rules="processRules" ref="processRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="流程名称" prop="name">
              <el-input v-model="processForm.name" placeholder="请输入流程名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="流程类型" prop="type">
              <el-select v-model="processForm.type" placeholder="请选择流程类型" style="width: 100%;">
                <el-option label="请假申请" :value="1" />
                <el-option label="加班申请" :value="2" />
                <el-option label="出差申请" :value="3" />
                <el-option label="报销申请" :value="4" />
                <el-option label="物资申领" :value="5" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="流程描述" prop="description">
          <el-input v-model="processForm.description" type="textarea" :rows="2" placeholder="请输入流程描述" />
        </el-form-item>
        
        <el-divider content-position="left">审批节点</el-divider>
        
        <div class="step-list">
          <div class="step-item" v-for="(step, index) in processForm.steps" :key="step.id || index">
            <div class="step-header">
              <span class="step-order">第{{ index + 1 }}级</span>
              <el-button type="danger" link size="small" @click="removeStep(index)">
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
            <el-row :gutter="20">
              <el-col :span="8">
                <el-form-item :label="`节点名称`">
                  <el-input v-model="step.name" placeholder="如：部门经理审批" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item :label="`审批人`">
                  <el-select v-model="step.approverType" placeholder="请选择类型" style="width: 100%;">
                    <el-option label="指定人员" :value="1" />
                    <el-option label="部门经理" :value="2" />
                    <el-option label="角色" :value="3" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item :label="`审批方式`">
                  <el-select v-model="step.approveType" placeholder="请选择方式" style="width: 100%;">
                    <el-option label="或签(一人通过即可)" :value="1" />
                    <el-option label="会签(需全部通过)" :value="2" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
          </div>
          
          <el-divider v-if="index < processForm.steps.length - 1">
            <el-icon><ArrowDown /></el-icon>
          </el-divider>
        </div>
        
        <el-button type="primary" plain @click="addStep" style="width: 100%;">
          <el-icon><Plus /></el-icon>
          添加审批节点
        </el-button>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitProcess">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="detailVisible" title="流程详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="流程名称">{{ currentDetail.name }}</el-descriptions-item>
        <el-descriptions-item label="流程类型">
          <el-tag :type="getTypeColor(currentDetail.type)" size="small">
            {{ getTypeText(currentDetail.type) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建人">{{ currentDetail.creator }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(currentDetail.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="流程描述" :span="2">{{ currentDetail.description || '-' }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider content-position="left">审批流程</el-divider>
      <el-steps :active="999" align-center>
        <el-step
          v-for="(step, index) in currentDetail.steps"
          :key="index"
          :title="step.name"
          :description="getStepDesc(step)"
        />
      </el-steps>
      
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const processList = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const dialogVisible = ref(false)
const isEdit = ref(false)
const processRef = ref(null)

const detailVisible = ref(false)
const currentDetail = ref({})

const processForm = reactive({
  id: null,
  name: '',
  type: 1,
  description: '',
  status: 1,
  steps: [
    { name: '部门经理审批', approverType: 2, approveType: 1 },
    { name: '人事确认', approverType: 3, approveType: 1 }
  ]
})

const processRules = {
  name: [{ required: true, message: '请输入流程名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择流程类型', trigger: 'change' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑流程' : '新建流程')

const loadList = () => {
  const mockData = [
    {
      id: 1,
      name: '请假审批流程',
      type: 1,
      stepCount: 3,
      creator: '管理员',
      createTime: '2024-01-01 10:00:00',
      status: 1,
      description: '员工请假申请审批流程',
      steps: [
        { name: '部门经理审批', approverType: 2, approveType: 1 },
        { name: '人事确认', approverType: 3, approveType: 1 },
        { name: '总经理审批', approverType: 1, approveType: 1 }
      ]
    },
    {
      id: 2,
      name: '加班审批流程',
      type: 2,
      stepCount: 2,
      creator: '管理员',
      createTime: '2024-01-01 10:00:00',
      status: 1,
      description: '员工加班申请审批流程',
      steps: [
        { name: '部门经理审批', approverType: 2, approveType: 1 },
        { name: '人事备案', approverType: 3, approveType: 1 }
      ]
    },
    {
      id: 3,
      name: '出差审批流程',
      type: 3,
      stepCount: 3,
      creator: '管理员',
      createTime: '2024-01-01 10:00:00',
      status: 1,
      description: '员工出差申请审批流程',
      steps: [
        { name: '部门经理审批', approverType: 2, approveType: 1 },
        { name: '总经理审批', approverType: 1, approveType: 1 },
        { name: '人事备案', approverType: 3, approveType: 1 }
      ]
    },
    {
      id: 4,
      name: '报销审批流程',
      type: 4,
      stepCount: 4,
      creator: '管理员',
      createTime: '2024-01-01 10:00:00',
      status: 1,
      description: '员工报销申请审批流程',
      steps: [
        { name: '部门经理审批', approverType: 2, approveType: 1 },
        { name: '财务审核', approverType: 3, approveType: 1 },
        { name: '总经理审批', approverType: 1, approveType: 1 },
        { name: '财务付款', approverType: 3, approveType: 1 }
      ]
    },
    {
      id: 5,
      name: '物资申领流程',
      type: 5,
      stepCount: 2,
      creator: '管理员',
      createTime: '2024-01-01 10:00:00',
      status: 0,
      description: '员工物资申领审批流程',
      steps: [
        { name: '部门经理审批', approverType: 2, approveType: 1 },
        { name: '行政确认', approverType: 3, approveType: 1 }
      ]
    }
  ]
  
  processList.value = mockData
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

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const getStepDesc = (step) => {
  const typeMap = {
    1: '指定人员',
    2: '部门经理',
    3: '角色'
  }
  const approveMap = {
    1: '或签',
    2: '会签'
  }
  return `${typeMap[step.approverType] || '未知'} · ${approveMap[step.approveType] || '未知'}`
}

const showAddDialog = () => {
  isEdit.value = false
  processForm.id = null
  processForm.name = ''
  processForm.type = 1
  processForm.description = ''
  processForm.status = 1
  processForm.steps = [
    { name: '部门经理审批', approverType: 2, approveType: 1 },
    { name: '人事确认', approverType: 3, approveType: 1 }
  ]
  dialogVisible.value = true
}

const handleView = (row) => {
  currentDetail.value = { ...row }
  detailVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(processForm, row)
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该流程吗？删除后已发起的审批将无法继续。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
    loadList()
  }).catch(() => {})
}

const handleStatusChange = (row) => {
  const statusText = row.status === 1 ? '启用' : '禁用'
  ElMessage.success(`已${statusText}`)
}

const addStep = () => {
  processForm.steps.push({
    name: '',
    approverType: 1,
    approveType: 1
  })
}

const removeStep = (index) => {
  if (processForm.steps.length <= 1) {
    ElMessage.warning('至少需要保留一个审批节点')
    return
  }
  processForm.steps.splice(index, 1)
}

const submitProcess = async () => {
  await processRef.value.validate()
  
  if (isEdit.value) {
    ElMessage.success('修改成功')
  } else {
    ElMessage.success('创建成功')
  }
  
  dialogVisible.value = false
  loadList()
}

loadList()
</script>

<style lang="scss" scoped>
.process-container {
  .list-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
    }
    
    .name-cell {
      display: flex;
      align-items: center;
      
      .name-icon {
        width: 32px;
        height: 32px;
        border-radius: 50%;
        margin-right: 10px;
      }
      
      .name-text {
        font-weight: 500;
      }
    }
  }
  
  .step-list {
    background-color: #f5f7fa;
    padding: 20px;
    border-radius: 8px;
    
    .step-item {
      background-color: #fff;
      padding: 16px;
      border-radius: 8px;
      border: 1px solid #ebeef5;
      
      .step-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 12px;
        
        .step-order {
          font-weight: bold;
          color: #409eff;
        }
      }
    }
  }
}
</style>
