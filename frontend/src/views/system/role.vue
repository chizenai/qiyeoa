<template>
  <div class="role-container">
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>角色列表</span>
          <el-button type="primary" size="small" @click="showAddDialog">
            <el-icon><Plus /></el-icon>
            新增角色
          </el-button>
        </div>
      </template>
      
      <el-table :data="roleList" style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="name" label="角色名称" width="150" />
        <el-table-column prop="code" label="角色编码" width="150" />
        <el-table-column prop="description" label="角色描述" min-width="200" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="userCount" label="关联用户" width="100">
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
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handlePermission(row)">
              权限配置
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
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="roleForm" :rules="roleRules" ref="roleRef" label-width="100px">
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="roleForm.name" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色编码" prop="code">
          <el-input v-model="roleForm.code" placeholder="请输入角色编码" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="roleForm.sort" :min="0" style="width: 100%;" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="roleForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="角色描述" prop="description">
          <el-input
            v-model="roleForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入角色描述（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="permissionVisible" title="权限配置" width="700px">
      <el-form :model="permissionForm" label-width="80px">
        <el-form-item label="角色名称">
          <el-input v-model="currentRole.name" disabled />
        </el-form-item>
        <el-form-item label="菜单权限">
          <el-tree
            ref="menuTreeRef"
            :data="menuTree"
            :props="treeProps"
            show-checkbox
            node-key="id"
            default-expand-all
            :check-strictly="false"
            :default-checked-keys="permissionForm.menuIds"
          />
        </el-form-item>
        <el-form-item label="数据权限">
          <el-radio-group v-model="permissionForm.dataScope">
            <el-radio :value="1">全部数据权限</el-radio>
            <el-radio :value="2">自定义数据权限</el-radio>
            <el-radio :value="3">本部门数据权限</el-radio>
            <el-radio :value="4">本部门及以下数据权限</el-radio>
            <el-radio :value="5">仅本人数据权限</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="permissionVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPermission">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="userDialogVisible" title="关联用户" width="600px">
      <div class="user-list-header">
        <el-input
          v-model="userSearchForm.name"
          placeholder="搜索员工姓名"
          style="width: 200px;"
          clearable
        />
        <el-select
          v-model="userSearchForm.deptId"
          placeholder="选择部门"
          style="width: 150px; margin-left: 10px;"
          clearable
        >
          <el-option
            v-for="dept in deptList"
            :key="dept.id"
            :label="dept.name"
            :value="dept.id"
          />
        </el-select>
        <el-button type="primary" size="small" style="margin-left: 10px;">
          搜索
        </el-button>
      </div>
      
      <el-table :data="userList" style="width: 100%; margin-top: 16px;">
        <el-table-column type="selection" width="55" />
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="employeeNo" label="工号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="deptName" label="部门" width="120" />
        <el-table-column prop="positionName" label="岗位" width="120" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '在职' : '离职' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="userPagination.page"
          v-model:page-size="userPagination.size"
          :page-sizes="[10, 20, 50]"
          :total="userPagination.total"
          layout="total, sizes, prev, pager, next, jumper"
        />
      </div>
      
      <template #footer>
        <el-button @click="userDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitUser">确定</el-button>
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
const permissionVisible = ref(false)
const userDialogVisible = ref(false)
const isEdit = ref(false)
const roleRef = ref(null)
const menuTreeRef = ref(null)
const currentRole = ref({})

const treeProps = {
  children: 'children',
  label: 'name'
}

const roleList = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const userList = ref([])
const userSearchForm = reactive({
  name: '',
  deptId: null
})
const userPagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const deptList = ref([
  { id: 1, name: '技术部' },
  { id: 2, name: '产品部' },
  { id: 3, name: '市场部' },
  { id: 4, name: '人事部' }
])

const menuTree = ref([
  {
    id: 1,
    name: '首页',
    path: '/dashboard',
    children: []
  },
  {
    id: 2,
    name: '考勤管理',
    path: '/attendance',
    children: [
      { id: 21, name: '打卡', path: '/attendance/punch' },
      { id: 22, name: '考勤排班', path: '/attendance/schedule' },
      { id: 23, name: '考勤统计', path: '/attendance/statistics' },
      { id: 24, name: '报表导出', path: '/attendance/report' }
    ]
  },
  {
    id: 3,
    name: '审批管理',
    path: '/approval',
    children: [
      { id: 31, name: '我的审批', path: '/approval/my-approval' },
      { id: 32, name: '待办审批', path: '/approval/pending' },
      { id: 33, name: '历史记录', path: '/approval/history' },
      { id: 34, name: '流程管理', path: '/approval/process' }
    ]
  },
  {
    id: 4,
    name: '公告通知',
    path: '/notice',
    children: [
      { id: 41, name: '部门通知', path: '/notice/dept-notice' },
      { id: 42, name: '首页公告', path: '/notice/home-notice' },
      { id: 43, name: '消息提醒', path: '/notice/message' }
    ]
  },
  {
    id: 5,
    name: '工作报告',
    path: '/report',
    children: [
      { id: 51, name: '日报', path: '/report/daily' },
      { id: 52, name: '周报', path: '/report/weekly' },
      { id: 53, name: '月报', path: '/report/monthly' }
    ]
  },
  {
    id: 6,
    name: '会议室管理',
    path: '/meeting',
    children: [
      { id: 61, name: '会议室预约', path: '/meeting/reservation' },
      { id: 62, name: '我的预约', path: '/meeting/my-reservation' },
      { id: 63, name: '使用统计', path: '/meeting/statistics' }
    ]
  },
  {
    id: 7,
    name: '系统管理',
    path: '/system',
    children: [
      { id: 71, name: '员工管理', path: '/system/user' },
      { id: 72, name: '部门架构', path: '/system/dept' },
      { id: 73, name: '角色管理', path: '/system/role' },
      { id: 74, name: '岗位设置', path: '/system/position' },
      { id: 75, name: '人员档案', path: '/system/archive' }
    ]
  }
])

const roleForm = reactive({
  id: null,
  name: '',
  code: '',
  sort: 0,
  status: 1,
  description: ''
})

const permissionForm = reactive({
  menuIds: [],
  dataScope: 1
})

const roleRules = {
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入角色编码', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑角色' : '新增角色')

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const loadList = () => {
  loading.value = true
  
  setTimeout(() => {
    const mockData = [
      {
        id: 1,
        name: '超级管理员',
        code: 'SUPER_ADMIN',
        description: '系统超级管理员，拥有所有权限',
        sort: 1,
        userCount: 2,
        status: 1,
        createTime: '2020-01-01 00:00:00'
      },
      {
        id: 2,
        name: '部门经理',
        code: 'DEPT_MANAGER',
        description: '部门经理角色，拥有部门管理权限',
        sort: 2,
        userCount: 5,
        status: 1,
        createTime: '2020-01-01 00:00:00'
      },
      {
        id: 3,
        name: '普通员工',
        code: 'NORMAL_STAFF',
        description: '普通员工角色，拥有基础操作权限',
        sort: 3,
        userCount: 50,
        status: 1,
        createTime: '2020-01-01 00:00:00'
      },
      {
        id: 4,
        name: '财务人员',
        code: 'FINANCE_STAFF',
        description: '财务人员角色，拥有财务相关权限',
        sort: 4,
        userCount: 3,
        status: 1,
        createTime: '2020-01-01 00:00:00'
      },
      {
        id: 5,
        name: '人事专员',
        code: 'HR_STAFF',
        description: '人事专员角色，拥有人事相关权限',
        sort: 5,
        userCount: 2,
        status: 0,
        createTime: '2020-01-01 00:00:00'
      }
    ]
    
    roleList.value = mockData
    pagination.total = mockData.length
    loading.value = false
  }, 500)
}

const showAddDialog = () => {
  isEdit.value = false
  roleForm.id = null
  roleForm.name = ''
  roleForm.code = ''
  roleForm.sort = 0
  roleForm.status = 1
  roleForm.description = ''
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(roleForm, row)
  dialogVisible.value = true
}

const handlePermission = (row) => {
  currentRole.value = { ...row }
  permissionForm.menuIds = [1, 2, 21, 22, 23, 24, 3, 31, 32, 33, 34]
  permissionForm.dataScope = 1
  permissionVisible.value = true
}

const handleViewUsers = (row) => {
  currentRole.value = { ...row }
  
  const mockData = [
    {
      id: 1,
      employeeNo: 'EMP001',
      name: '张三',
      deptName: '技术部',
      positionName: '高级工程师',
      status: 1
    },
    {
      id: 2,
      employeeNo: 'EMP002',
      name: '李四',
      deptName: '技术部',
      positionName: '中级工程师',
      status: 1
    }
  ]
  
  userList.value = mockData
  userPagination.total = mockData.length
  userDialogVisible.value = true
}

const handleStatusChange = (row) => {
  const statusText = row.status === 1 ? '启用' : '禁用'
  ElMessage.success(`已${statusText}`)
}

const handleDelete = (row) => {
  if (row.userCount > 0) {
    ElMessage.warning('该角色存在关联用户，不能删除')
    return
  }
  
  ElMessageBox.confirm(`确定要删除角色"${row.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = roleList.value.findIndex(r => r.id === row.id)
    if (index > -1) {
      roleList.value.splice(index, 1)
      pagination.total--
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

const submitForm = async () => {
  await roleRef.value.validate()
  
  if (isEdit.value) {
    ElMessage.success('修改成功')
  } else {
    ElMessage.success('添加成功')
  }
  
  dialogVisible.value = false
  loadList()
}

const submitPermission = () => {
  const checkedKeys = menuTreeRef.value?.getCheckedKeys() || []
  console.log('Selected menu IDs:', checkedKeys)
  ElMessage.success('权限配置成功')
  permissionVisible.value = false
}

const submitUser = () => {
  ElMessage.success('关联成功')
  userDialogVisible.value = false
}

onMounted(() => {
  loadList()
})
</script>

<style lang="scss" scoped>
.role-container {
  .list-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
    }
  }
  
  .user-list-header {
    display: flex;
    align-items: center;
  }
}
</style>
