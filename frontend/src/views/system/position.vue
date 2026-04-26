<template>
  <div class="position-container">
    <el-card class="search-card">
      <template #header>
        <div class="card-header">
          <span>搜索条件</span>
        </div>
      </template>
      
      <el-form :model="searchForm" :inline="true" label-width="80px">
        <el-form-item label="岗位名称">
          <el-input v-model="searchForm.name" placeholder="请输入岗位名称" clearable style="width: 150px;" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px;">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadList">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="resetForm">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="list-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>岗位列表</span>
          <el-button type="primary" size="small" @click="showAddDialog">
            <el-icon><Plus /></el-icon>
            新增岗位
          </el-button>
        </div>
      </template>
      
      <el-table :data="positionList" style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="name" label="岗位名称" width="150" />
        <el-table-column prop="code" label="岗位编码" width="150" />
        <el-table-column prop="level" label="岗位级别" width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelType(row.level)" size="small">
              {{ getLevelText(row.level) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deptName" label="所属部门" width="120" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="userCount" label="关联人数" width="100">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleViewUsers(row)">
              {{ row.userCount || 0 }}人
            </el-button>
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
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="primary" link size="small" @click="handleView(row)">
              详情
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
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="550px">
      <el-form :model="positionForm" :rules="positionRules" ref="positionRef" label-width="100px">
        <el-form-item label="岗位名称" prop="name">
          <el-input v-model="positionForm.name" placeholder="请输入岗位名称" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="岗位编码" prop="code">
              <el-input v-model="positionForm.code" placeholder="请输入岗位编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="岗位级别" prop="level">
              <el-select v-model="positionForm.level" placeholder="请选择岗位级别" style="width: 100%;">
                <el-option label="高级" :value="1" />
                <el-option label="中级" :value="2" />
                <el-option label="初级" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属部门" prop="deptId">
              <el-tree-select
                v-model="positionForm.deptId"
                :data="deptTree"
                :props="{ label: 'name', value: 'id', children: 'children' }"
                placeholder="请选择所属部门"
                style="width: 100%;"
                check-strictly
                clearable
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序" prop="sort">
              <el-input-number v-model="positionForm.sort" :min="0" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="positionForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="岗位职责" prop="responsibility">
          <el-input
            v-model="positionForm.responsibility"
            type="textarea"
            :rows="3"
            placeholder="请输入岗位职责（可选）"
          />
        </el-form-item>
        <el-form-item label="任职要求" prop="requirements">
          <el-input
            v-model="positionForm.requirements"
            type="textarea"
            :rows="3"
            placeholder="请输入任职要求（可选）"
          />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="positionForm.remark"
            type="textarea"
            :rows="2"
            placeholder="请输入备注（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="detailVisible" title="岗位详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="岗位名称">{{ currentPosition.name }}</el-descriptions-item>
        <el-descriptions-item label="岗位编码">{{ currentPosition.code || '-' }}</el-descriptions-item>
        <el-descriptions-item label="岗位级别">
          <el-tag :type="getLevelType(currentPosition.level)" size="small">
            {{ getLevelText(currentPosition.level) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="所属部门">{{ currentPosition.deptName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="排序">{{ currentPosition.sort || 0 }}</el-descriptions-item>
        <el-descriptions-item label="关联人数">{{ currentPosition.userCount || 0 }}人</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentPosition.status === 1 ? 'success' : 'danger'" size="small">
            {{ currentPosition.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(currentPosition.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="岗位职责" :span="2">
          {{ currentPosition.responsibility || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="任职要求" :span="2">
          {{ currentPosition.requirements || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">
          {{ currentPosition.remark || '无' }}
        </el-descriptions-item>
      </el-descriptions>
      
      <el-divider />
      
      <div class="section-header">
        <span class="section-title">关联员工</span>
      </div>
      <el-table :data="positionUsers" style="width: 100%" v-if="positionUsers.length > 0">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="employeeNo" label="工号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="deptName" label="部门" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '在职' : '离职' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无关联员工" :image-size="60" />
      
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const isEdit = ref(false)
const positionRef = ref(null)
const currentPosition = ref({})
const positionUsers = ref([])

const searchForm = reactive({
  name: '',
  status: null
})

const positionList = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const deptTree = ref([
  {
    id: 1,
    name: '公司总部',
    children: [
      { id: 2, name: '技术部' },
      { id: 3, name: '产品部' },
      { id: 4, name: '市场部' },
      { id: 5, name: '人事部' }
    ]
  }
])

const positionForm = reactive({
  id: null,
  name: '',
  code: '',
  level: 2,
  deptId: null,
  sort: 0,
  status: 1,
  responsibility: '',
  requirements: '',
  remark: ''
})

const positionRules = {
  name: [{ required: true, message: '请输入岗位名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入岗位编码', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑岗位' : '新增岗位')

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const getLevelType = (level) => {
  const types = { 1: 'danger', 2: 'warning', 3: 'info' }
  return types[level] || 'info'
}

const getLevelText = (level) => {
  const texts = { 1: '高级', 2: '中级', 3: '初级' }
  return texts[level] || '-'
}

const loadList = () => {
  loading.value = true
  
  setTimeout(() => {
    const mockData = [
      {
        id: 1,
        name: '高级工程师',
        code: 'SENIOR_DEV',
        level: 1,
        deptName: '技术部',
        deptId: 2,
        sort: 1,
        userCount: 3,
        status: 1,
        createTime: '2020-01-01 00:00:00',
        responsibility: '负责核心功能模块的设计和开发，参与技术架构决策',
        requirements: '5年以上开发经验，精通至少一门编程语言',
        remark: ''
      },
      {
        id: 2,
        name: '中级工程师',
        code: 'MIDDLE_DEV',
        level: 2,
        deptName: '技术部',
        deptId: 2,
        sort: 2,
        userCount: 8,
        status: 1,
        createTime: '2020-01-01 00:00:00',
        responsibility: '完成分配的开发任务，参与代码评审',
        requirements: '2-5年开发经验，熟练掌握开发技能',
        remark: ''
      },
      {
        id: 3,
        name: '初级工程师',
        code: 'JUNIOR_DEV',
        level: 3,
        deptName: '技术部',
        deptId: 2,
        sort: 3,
        userCount: 5,
        status: 1,
        createTime: '2020-01-01 00:00:00',
        responsibility: '协助完成开发任务，学习成长',
        requirements: '1-2年开发经验，有学习热情',
        remark: ''
      },
      {
        id: 4,
        name: '产品经理',
        code: 'PRODUCT_MANAGER',
        level: 1,
        deptName: '产品部',
        deptId: 3,
        sort: 1,
        userCount: 2,
        status: 1,
        createTime: '2020-01-01 00:00:00',
        responsibility: '负责产品规划和需求管理',
        requirements: '3年以上产品经验，有良好的沟通能力',
        remark: ''
      },
      {
        id: 5,
        name: '人事专员',
        code: 'HR_STAFF',
        level: 3,
        deptName: '人事部',
        deptId: 5,
        sort: 1,
        userCount: 3,
        status: 0,
        createTime: '2020-01-01 00:00:00',
        responsibility: '负责人事相关工作',
        requirements: '人力资源相关专业，熟悉人事流程',
        remark: ''
      }
    ]
    
    positionList.value = mockData
    pagination.total = mockData.length
    loading.value = false
  }, 500)
}

const resetForm = () => {
  searchForm.name = ''
  searchForm.status = null
  loadList()
}

const showAddDialog = () => {
  isEdit.value = false
  positionForm.id = null
  positionForm.name = ''
  positionForm.code = ''
  positionForm.level = 2
  positionForm.deptId = null
  positionForm.sort = 0
  positionForm.status = 1
  positionForm.responsibility = ''
  positionForm.requirements = ''
  positionForm.remark = ''
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(positionForm, row)
  dialogVisible.value = true
}

const handleView = (row) => {
  currentPosition.value = { ...row }
  
  const mockUsers = [
    {
      id: 1,
      employeeNo: 'EMP001',
      name: '张三',
      deptName: '技术部',
      phone: '13800138001',
      status: 1
    },
    {
      id: 2,
      employeeNo: 'EMP002',
      name: '李四',
      deptName: '技术部',
      phone: '13800138002',
      status: 1
    }
  ]
  
  positionUsers.value = mockUsers
  detailVisible.value = true
}

const handleViewUsers = (row) => {
  handleView(row)
}

const handleStatusChange = (row) => {
  const statusText = row.status === 1 ? '启用' : '禁用'
  ElMessage.success(`已${statusText}`)
}

const handleDelete = (row) => {
  if (row.userCount > 0) {
    ElMessage.warning('该岗位存在关联员工，不能删除')
    return
  }
  
  ElMessageBox.confirm(`确定要删除岗位"${row.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = positionList.value.findIndex(p => p.id === row.id)
    if (index > -1) {
      positionList.value.splice(index, 1)
      pagination.total--
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

const submitForm = async () => {
  await positionRef.value.validate()
  
  if (isEdit.value) {
    ElMessage.success('修改成功')
  } else {
    ElMessage.success('添加成功')
  }
  
  dialogVisible.value = false
  loadList()
}

onMounted(() => {
  loadList()
})
</script>

<style lang="scss" scoped>
.position-container {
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
    
    .section-header {
      margin-bottom: 16px;
      
      .section-title {
        font-size: 15px;
        font-weight: 500;
        color: #303133;
      }
    }
  }
}
</style>
