<template>
  <div class="user-container">
    <el-card class="search-card">
      <template #header>
        <div class="card-header">
          <span>搜索条件</span>
        </div>
      </template>
      
      <el-form :model="searchForm" :inline="true" label-width="80px">
        <el-form-item label="员工姓名">
          <el-input v-model="searchForm.name" placeholder="请输入员工姓名" clearable style="width: 150px;" />
        </el-form-item>
        <el-form-item label="工号">
          <el-input v-model="searchForm.employeeNo" placeholder="请输入工号" clearable style="width: 150px;" />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="searchForm.deptId" placeholder="请选择部门" clearable style="width: 150px;">
            <el-option
              v-for="dept in deptList"
              :key="dept.id"
              :label="dept.name"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px;">
            <el-option label="在职" :value="1" />
            <el-option label="离职" :value="0" />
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
          <span>员工列表</span>
          <div class="header-actions">
            <el-button type="primary" size="small" @click="showAddDialog">
              <el-icon><Plus /></el-icon>
              新增员工
            </el-button>
            <el-button type="success" size="small" @click="handleImport">
              <el-icon><Upload /></el-icon>
              导入
            </el-button>
            <el-button type="warning" size="small" @click="handleExport">
              <el-icon><Download /></el-icon>
              导出
            </el-button>
          </div>
        </div>
      </template>
      
      <el-table :data="userList" style="width: 100%" v-loading="loading">
        <el-table-column type="selection" width="55" />
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="employeeNo" label="工号" width="120" />
        <el-table-column prop="name" label="姓名" width="100">
          <template #default="{ row }">
            <el-avatar :size="32" :src="row.avatar" style="margin-right: 8px;" />
            {{ row.name }}
          </template>
        </el-table-column>
        <el-table-column prop="gender" label="性别" width="80">
          <template #default="{ row }">
            <el-tag :type="row.gender === 1 ? 'primary' : 'danger'" size="small">
              {{ row.gender === 1 ? '男' : '女' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column prop="deptName" label="部门" width="120" />
        <el-table-column prop="positionName" label="岗位" width="120" />
        <el-table-column prop="roleName" label="角色" width="100">
          <template #default="{ row }">
            <el-tag v-for="role in row.roleName?.split(',')" :key="role" size="small" style="margin: 2px;">
              {{ role }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="entryDate" label="入职日期" width="120">
          <template #default="{ row }">
            {{ row.entryDate || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '在职' : '离职' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              详情
            </el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="warning" link size="small" @click="handleAssignRole(row)">
              分配角色
            </el-button>
            <el-button type="info" link size="small" @click="handleResetPwd(row)">
              重置密码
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
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadList"
          @current-change="loadList"
        />
      </div>
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form :model="userForm" :rules="userRules" ref="userRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工号" prop="employeeNo">
              <el-input v-model="userForm.employeeNo" placeholder="请输入工号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="userForm.name" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="userForm.gender">
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="userForm.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="userForm.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="部门" prop="deptId">
              <el-select v-model="userForm.deptId" placeholder="请选择部门" style="width: 100%;">
                <el-option
                  v-for="dept in deptList"
                  :key="dept.id"
                  :label="dept.name"
                  :value="dept.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="岗位" prop="positionId">
              <el-select v-model="userForm.positionId" placeholder="请选择岗位" style="width: 100%;">
                <el-option
                  v-for="pos in positionList"
                  :key="pos.id"
                  :label="pos.name"
                  :value="pos.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入职日期" prop="entryDate">
              <el-date-picker
                v-model="userForm.entryDate"
                type="date"
                placeholder="选择入职日期"
                style="width: 100%;"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="userForm.status">
            <el-radio :value="1">在职</el-radio>
            <el-radio :value="0">离职</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="userForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="roleDialogVisible" title="分配角色" width="500px">
      <el-form :model="roleForm" label-width="80px">
        <el-form-item label="员工">
          <el-input v-model="currentUser.name" disabled />
        </el-form-item>
        <el-form-item label="角色">
          <el-checkbox-group v-model="roleForm.roleIds">
            <el-checkbox
              v-for="role in roleList"
              :key="role.id"
              :label="role.id"
              :value="role.id"
            >
              {{ role.name }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRole">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="detailVisible" title="员工详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="工号">{{ currentUser.employeeNo }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ currentUser.name }}</el-descriptions-item>
        <el-descriptions-item label="性别">
          <el-tag :type="currentUser.gender === 1 ? 'primary' : 'danger'" size="small">
            {{ currentUser.gender === 1 ? '男' : '女' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="手机号">{{ currentUser.phone }}</el-descriptions-item>
        <el-descriptions-item label="邮箱" :span="2">{{ currentUser.email }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ currentUser.deptName }}</el-descriptions-item>
        <el-descriptions-item label="岗位">{{ currentUser.positionName }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag v-for="role in currentUser.roleName?.split(',')" :key="role" size="small" style="margin: 2px;">
            {{ role }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="入职日期">{{ currentUser.entryDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentUser.status === 1 ? 'success' : 'danger'" size="small">
            {{ currentUser.status === 1 ? '在职' : '离职' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(currentUser.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentUser.remark || '无' }}</el-descriptions-item>
      </el-descriptions>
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
const roleDialogVisible = ref(false)
const detailVisible = ref(false)
const isEdit = ref(false)
const userRef = ref(null)
const currentUser = ref({})

const searchForm = reactive({
  name: '',
  employeeNo: '',
  deptId: null,
  status: null
})

const userList = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const deptList = ref([
  { id: 1, name: '技术部' },
  { id: 2, name: '产品部' },
  { id: 3, name: '市场部' },
  { id: 4, name: '人事部' },
  { id: 5, name: '财务部' }
])

const positionList = ref([
  { id: 1, name: '高级工程师' },
  { id: 2, name: '中级工程师' },
  { id: 3, name: '初级工程师' },
  { id: 4, name: '产品经理' },
  { id: 5, name: '人事专员' }
])

const roleList = ref([
  { id: 1, name: '超级管理员' },
  { id: 2, name: '部门经理' },
  { id: 3, name: '普通员工' }
])

const userForm = reactive({
  id: null,
  employeeNo: '',
  name: '',
  gender: 1,
  phone: '',
  email: '',
  deptId: null,
  positionId: null,
  entryDate: '',
  status: 1,
  remark: ''
})

const roleForm = reactive({
  roleIds: []
})

const userRules = {
  employeeNo: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  deptId: [{ required: true, message: '请选择部门', trigger: 'change' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑员工' : '新增员工')

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const loadList = () => {
  loading.value = true
  
  setTimeout(() => {
    const mockData = [
      {
        id: 1,
        employeeNo: 'EMP001',
        name: '张三',
        avatar: '',
        gender: 1,
        phone: '13800138001',
        email: 'zhangsan@company.com',
        deptName: '技术部',
        deptId: 1,
        positionName: '高级工程师',
        positionId: 1,
        roleName: '超级管理员,普通员工',
        roleIds: [1, 3],
        entryDate: '2020-03-15',
        status: 1,
        createTime: '2020-03-15 10:00:00',
        remark: '资深员工'
      },
      {
        id: 2,
        employeeNo: 'EMP002',
        name: '李四',
        avatar: '',
        gender: 1,
        phone: '13800138002',
        email: 'lisi@company.com',
        deptName: '技术部',
        deptId: 1,
        positionName: '中级工程师',
        positionId: 2,
        roleName: '普通员工',
        roleIds: [3],
        entryDate: '2021-06-20',
        status: 1,
        createTime: '2021-06-20 10:00:00',
        remark: ''
      },
      {
        id: 3,
        employeeNo: 'EMP003',
        name: '王五',
        avatar: '',
        gender: 2,
        phone: '13800138003',
        email: 'wangwu@company.com',
        deptName: '产品部',
        deptId: 2,
        positionName: '产品经理',
        positionId: 4,
        roleName: '部门经理,普通员工',
        roleIds: [2, 3],
        entryDate: '2019-09-10',
        status: 1,
        createTime: '2019-09-10 10:00:00',
        remark: '产品部负责人'
      },
      {
        id: 4,
        employeeNo: 'EMP004',
        name: '赵六',
        avatar: '',
        gender: 1,
        phone: '13800138004',
        email: 'zhaoliu@company.com',
        deptName: '人事部',
        deptId: 4,
        positionName: '人事专员',
        positionId: 5,
        roleName: '普通员工',
        roleIds: [3],
        entryDate: '2022-02-15',
        status: 1,
        createTime: '2022-02-15 10:00:00',
        remark: ''
      },
      {
        id: 5,
        employeeNo: 'EMP005',
        name: '钱七',
        avatar: '',
        gender: 2,
        phone: '13800138005',
        email: 'qianqi@company.com',
        deptName: '市场部',
        deptId: 3,
        positionName: '市场专员',
        positionId: 6,
        roleName: '普通员工',
        roleIds: [3],
        entryDate: '2023-05-20',
        status: 0,
        createTime: '2023-05-20 10:00:00',
        remark: '已离职'
      }
    ]
    
    userList.value = mockData
    pagination.total = mockData.length
    loading.value = false
  }, 500)
}

const resetForm = () => {
  searchForm.name = ''
  searchForm.employeeNo = ''
  searchForm.deptId = null
  searchForm.status = null
  loadList()
}

const showAddDialog = () => {
  isEdit.value = false
  userForm.id = null
  userForm.employeeNo = ''
  userForm.name = ''
  userForm.gender = 1
  userForm.phone = ''
  userForm.email = ''
  userForm.deptId = null
  userForm.positionId = null
  userForm.entryDate = ''
  userForm.status = 1
  userForm.remark = ''
  dialogVisible.value = true
}

const handleView = (row) => {
  currentUser.value = { ...row }
  detailVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(userForm, row)
  dialogVisible.value = true
}

const handleAssignRole = (row) => {
  currentUser.value = { ...row }
  roleForm.roleIds = row.roleIds || []
  roleDialogVisible.value = true
}

const handleResetPwd = (row) => {
  ElMessageBox.confirm(`确定要重置用户"${row.name}"的密码吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('密码已重置为：123456')
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除员工"${row.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = userList.value.findIndex(u => u.id === row.id)
    if (index > -1) {
      userList.value.splice(index, 1)
      pagination.total--
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

const handleImport = () => {
  ElMessage.info('导入功能')
}

const handleExport = () => {
  ElMessage.info('导出功能')
}

const submitForm = async () => {
  await userRef.value.validate()
  
  if (isEdit.value) {
    ElMessage.success('修改成功')
  } else {
    ElMessage.success('添加成功')
  }
  
  dialogVisible.value = false
  loadList()
}

const submitRole = () => {
  ElMessage.success('角色分配成功')
  roleDialogVisible.value = false
}

onMounted(() => {
  loadList()
})
</script>

<style lang="scss" scoped>
.user-container {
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
      
      .header-actions {
        display: flex;
        gap: 10px;
      }
    }
  }
}
</style>
