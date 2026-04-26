<template>
  <div class="dept-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="tree-card">
          <template #header>
            <div class="card-header">
              <span>部门架构</span>
              <div class="header-actions">
                <el-button type="primary" size="small" @click="showAddDialog(null)">
                  <el-icon><Plus /></el-icon>
                  新增
                </el-button>
              </div>
            </div>
          </template>
          
          <el-tree
            ref="deptTreeRef"
            :data="deptTree"
            :props="defaultProps"
            default-expand-all
            node-key="id"
            highlight-current
            :expand-on-click-node="false"
            @node-click="handleNodeClick"
          >
            <template #default="{ node, data }">
              <div class="custom-tree-node">
                <span class="node-label">
                  <el-icon v-if="data.type === 1"><OfficeBuilding /></el-icon>
                  <el-icon v-else><Folder /></el-icon>
                  {{ data.name }}
                </span>
                <span class="node-actions">
                  <el-button type="primary" link size="small" @click.stop="showAddDialog(data)">
                    <el-icon><Plus /></el-icon>
                  </el-button>
                  <el-button type="primary" link size="small" @click.stop="handleEdit(data)">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button type="danger" link size="small" @click.stop="handleDelete(data)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </span>
              </div>
            </template>
          </el-tree>
        </el-card>
      </el-col>
      
      <el-col :span="16">
        <el-card class="detail-card">
          <template #header>
            <div class="card-header">
              <span>{{ currentDept.name || '部门详情' }}</span>
              <el-button type="primary" size="small" @click="showEditDialog" v-if="currentDept.id">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
            </div>
          </template>
          
          <el-empty v-if="!currentDept.id" description="请选择部门查看详情" />
          
          <template v-else>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="部门名称">{{ currentDept.name }}</el-descriptions-item>
              <el-descriptions-item label="部门编码">{{ currentDept.code || '-' }}</el-descriptions-item>
              <el-descriptions-item label="部门类型">
                <el-tag :type="currentDept.type === 1 ? 'primary' : 'info'" size="small">
                  {{ currentDept.type === 1 ? '公司' : '部门' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="排序">{{ currentDept.sort || 0 }}</el-descriptions-item>
              <el-descriptions-item label="负责人">{{ currentDept.leader || '-' }}</el-descriptions-item>
              <el-descriptions-item label="联系电话">{{ currentDept.phone || '-' }}</el-descriptions-item>
              <el-descriptions-item label="邮箱">{{ currentDept.email || '-' }}</el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="currentDept.status === 1 ? 'success' : 'danger'" size="small">
                  {{ currentDept.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="创建时间">{{ formatDateTime(currentDept.createTime) }}</el-descriptions-item>
              <el-descriptions-item label="备注" :span="2">{{ currentDept.remark || '无' }}</el-descriptions-item>
            </el-descriptions>
            
            <el-divider />
            
            <div class="section-header">
              <span class="section-title">下级部门</span>
            </div>
            <el-table :data="currentDept.children || []" style="width: 100%" v-if="currentDept.children?.length > 0">
              <el-table-column type="index" label="序号" width="60" />
              <el-table-column prop="name" label="部门名称" />
              <el-table-column prop="code" label="部门编码" width="120" />
              <el-table-column prop="leader" label="负责人" width="100" />
              <el-table-column prop="phone" label="联系电话" width="130" />
              <el-table-column prop="status" label="状态" width="80">
                <template #default="{ row }">
                  <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                    {{ row.status === 1 ? '启用' : '禁用' }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无下级部门" :image-size="60" />
            
            <el-divider />
            
            <div class="section-header">
              <span class="section-title">部门员工</span>
              <el-button type="primary" size="small">
                <el-icon><Plus /></el-icon>
                添加员工
              </el-button>
            </div>
            <el-table :data="deptUsers" style="width: 100%" v-if="deptUsers.length > 0">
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
              <el-table-column prop="positionName" label="岗位" width="120" />
              <el-table-column prop="status" label="状态" width="80">
                <template #default="{ row }">
                  <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                    {{ row.status === 1 ? '在职' : '离职' }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无部门员工" :image-size="60" />
          </template>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="deptForm" :rules="deptRules" ref="deptRef" label-width="100px">
        <el-form-item label="上级部门">
          <el-tree-select
            v-model="deptForm.parentId"
            :data="deptTree"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择上级部门"
            style="width: 100%;"
            check-strictly
            clearable
          />
        </el-form-item>
        <el-form-item label="部门名称" prop="name">
          <el-input v-model="deptForm.name" placeholder="请输入部门名称" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="部门编码" prop="code">
              <el-input v-model="deptForm.code" placeholder="请输入部门编码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="部门类型" prop="type">
              <el-radio-group v-model="deptForm.type">
                <el-radio :value="1">公司</el-radio>
                <el-radio :value="2">部门</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="负责人" prop="leader">
              <el-input v-model="deptForm.leader" placeholder="请输入负责人" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序" prop="sort">
              <el-input-number v-model="deptForm.sort" :min="0" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="deptForm.phone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="deptForm.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="deptForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="deptForm.remark"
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
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const deptTreeRef = ref(null)
const dialogVisible = ref(false)
const isEdit = ref(false)
const deptRef = ref(null)
const currentDept = ref({})
const deptUsers = ref([])

const defaultProps = {
  children: 'children',
  label: 'name'
}

const deptTree = ref([
  {
    id: 1,
    name: '公司总部',
    code: 'COMP001',
    type: 1,
    sort: 1,
    leader: '张总',
    phone: '010-88888888',
    email: 'admin@company.com',
    status: 1,
    createTime: '2020-01-01 00:00:00',
    remark: '',
    children: [
      {
        id: 2,
        name: '技术部',
        code: 'TECH001',
        type: 2,
        sort: 1,
        leader: '李经理',
        phone: '010-88888001',
        email: 'tech@company.com',
        status: 1,
        createTime: '2020-01-01 00:00:00',
        remark: '',
        children: [
          {
            id: 6,
            name: '前端组',
            code: 'TECH001-1',
            type: 2,
            sort: 1,
            leader: '王组长',
            phone: '',
            email: '',
            status: 1,
            createTime: '2020-01-01 00:00:00',
            remark: '',
            children: []
          },
          {
            id: 7,
            name: '后端组',
            code: 'TECH001-2',
            type: 2,
            sort: 2,
            leader: '赵组长',
            phone: '',
            email: '',
            status: 1,
            createTime: '2020-01-01 00:00:00',
            remark: '',
            children: []
          }
        ]
      },
      {
        id: 3,
        name: '产品部',
        code: 'PROD001',
        type: 2,
        sort: 2,
        leader: '王经理',
        phone: '010-88888002',
        email: 'product@company.com',
        status: 1,
        createTime: '2020-01-01 00:00:00',
        remark: '',
        children: []
      },
      {
        id: 4,
        name: '市场部',
        code: 'MARK001',
        type: 2,
        sort: 3,
        leader: '刘经理',
        phone: '010-88888003',
        email: 'market@company.com',
        status: 1,
        createTime: '2020-01-01 00:00:00',
        remark: '',
        children: []
      },
      {
        id: 5,
        name: '人事部',
        code: 'HR001',
        type: 2,
        sort: 4,
        leader: '陈经理',
        phone: '010-88888004',
        email: 'hr@company.com',
        status: 1,
        createTime: '2020-01-01 00:00:00',
        remark: '',
        children: []
      }
    ]
  }
])

const deptForm = reactive({
  id: null,
  parentId: null,
  name: '',
  code: '',
  type: 2,
  sort: 0,
  leader: '',
  phone: '',
  email: '',
  status: 1,
  remark: ''
})

const deptRules = {
  name: [{ required: true, message: '请输入部门名称', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑部门' : '新增部门')

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'
}

const handleNodeClick = (data) => {
  currentDept.value = { ...data }
  loadDeptUsers(data.id)
}

const loadDeptUsers = (deptId) => {
  const mockData = [
    {
      id: 1,
      employeeNo: 'EMP001',
      name: '张三',
      avatar: '',
      gender: 1,
      phone: '13800138001',
      positionName: '高级工程师',
      status: 1
    },
    {
      id: 2,
      employeeNo: 'EMP002',
      name: '李四',
      avatar: '',
      gender: 1,
      phone: '13800138002',
      positionName: '中级工程师',
      status: 1
    }
  ]
  
  deptUsers.value = mockData
}

const showAddDialog = (parent) => {
  isEdit.value = false
  deptForm.id = null
  deptForm.parentId = parent?.id || null
  deptForm.name = ''
  deptForm.code = ''
  deptForm.type = 2
  deptForm.sort = 0
  deptForm.leader = ''
  deptForm.phone = ''
  deptForm.email = ''
  deptForm.status = 1
  deptForm.remark = ''
  dialogVisible.value = true
}

const showEditDialog = () => {
  handleEdit(currentDept.value)
}

const handleEdit = (data) => {
  isEdit.value = true
  Object.assign(deptForm, data)
  deptForm.parentId = getParentId(deptTree.value, data.id)
  dialogVisible.value = true
}

const getParentId = (tree, targetId) => {
  for (const node of tree) {
    if (node.children?.some(child => child.id === targetId)) {
      return node.id
    }
    if (node.children) {
      const parentId = getParentId(node.children, targetId)
      if (parentId !== undefined) {
        return parentId
      }
    }
  }
  return null
}

const handleDelete = (data) => {
  if (data.children?.length > 0) {
    ElMessage.warning('该部门存在下级部门，不能删除')
    return
  }
  
  ElMessageBox.confirm(`确定要删除部门"${data.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
  }).catch(() => {})
}

const submitForm = async () => {
  await deptRef.value.validate()
  
  if (isEdit.value) {
    ElMessage.success('修改成功')
  } else {
    ElMessage.success('添加成功')
  }
  
  dialogVisible.value = false
}

onMounted(() => {
  currentDept.value = deptTree.value[0]
  loadDeptUsers(deptTree.value[0].id)
})
</script>

<style lang="scss" scoped>
.dept-container {
  .tree-card {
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
    
    .custom-tree-node {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: space-between;
      font-size: 14px;
      padding-right: 8px;
      
      .node-label {
        display: flex;
        align-items: center;
        gap: 6px;
        
        .el-icon {
          color: #409eff;
        }
      }
      
      .node-actions {
        display: none;
        
        .el-button {
          padding: 2px 4px;
          
          .el-icon {
            font-size: 12px;
          }
        }
      }
      
      &:hover .node-actions {
        display: flex;
      }
    }
  }
  
  .detail-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
    }
    
    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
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
