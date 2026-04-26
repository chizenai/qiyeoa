<template>
  <div class="dept-notice-container">
    <el-card class="list-card">
      <template #header>
        <div class="card-header">
          <span>部门通知</span>
          <div class="header-actions">
            <el-select v-model="searchForm.deptId" placeholder="部门筛选" clearable style="width: 150px;">
              <el-option label="全部部门" :value="null" />
              <el-option
                v-for="dept in deptList"
                :key="dept.id"
                :label="dept.name"
                :value="dept.id"
              />
            </el-select>
            <el-button type="primary" size="small" style="margin-left: 10px;" @click="showAddDialog" v-if="isAdmin">
              <el-icon><Plus /></el-icon>
              发布通知
            </el-button>
          </div>
        </div>
      </template>
      
      <div class="notice-list">
        <div class="notice-item" v-for="item in noticeList" :key="item.id" @click="handleView(item)">
          <div class="notice-left">
            <div class="notice-icon" :class="{ important: item.level === 1 }">
              <el-icon :size="24"><component :is="item.level === 1 ? 'WarningFilled' : 'Document'" /></el-icon>
            </div>
          </div>
          <div class="notice-middle">
            <div class="notice-title">
              <el-tag v-if="item.level === 1" type="danger" size="small" style="margin-right: 8px;">重要</el-tag>
              <el-tag v-if="item.status === 1" type="success" size="small" style="margin-right: 8px;">已发布</el-tag>
              <el-tag v-else type="info" size="small" style="margin-right: 8px;">草稿</el-tag>
              <span>{{ item.title }}</span>
            </div>
            <div class="notice-desc">
              {{ item.description || '暂无摘要' }}
            </div>
            <div class="notice-meta">
              <span class="meta-item">
                <el-icon><User /></el-icon>
                发布人：{{ item.creator }}
              </span>
              <span class="meta-item">
                <el-icon><OfficeBuilding /></el-icon>
                发布部门：{{ item.deptName }}
              </span>
              <span class="meta-item">
                <el-icon><Clock /></el-icon>
                发布时间：{{ formatDateTime(item.createTime) }}
              </span>
              <span class="meta-item" v-if="item.viewCount">
                <el-icon><View /></el-icon>
                已读：{{ item.viewCount }}人
              </span>
            </div>
          </div>
          <div class="notice-right">
            <el-button type="primary" link size="small" @click.stop="handleEdit(item)" v-if="isAdmin">
              编辑
            </el-button>
            <el-button type="danger" link size="small" @click.stop="handleDelete(item)" v-if="isAdmin">
              删除
            </el-button>
          </div>
        </div>
        
        <el-empty v-if="noticeList.length === 0" description="暂无通知" />
      </div>
      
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
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <el-form :model="noticeForm" :rules="noticeRules" ref="noticeRef" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="noticeForm.title" placeholder="请输入通知标题" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="优先级" prop="level">
              <el-radio-group v-model="noticeForm.level">
                <el-radio :value="0">普通</el-radio>
                <el-radio :value="1">重要</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="发布部门" prop="deptId">
              <el-select v-model="noticeForm.deptId" placeholder="请选择发布部门" style="width: 100%;">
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
        <el-form-item label="接收部门" prop="receiveDeptIds">
          <el-select
            v-model="noticeForm.receiveDeptIds"
            multiple
            placeholder="请选择接收部门（不选则全部可见）"
            style="width: 100%;"
          >
            <el-option
              v-for="dept in deptList"
              :key="dept.id"
              :label="dept.name"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="通知内容" prop="content">
          <el-input
            v-model="noticeForm.content"
            type="textarea"
            :rows="8"
            placeholder="请输入通知内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button @click="saveDraft">保存草稿</el-button>
        <el-button type="primary" @click="publishNotice">立即发布</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="detailVisible" title="通知详情" width="700px">
      <div class="detail-header">
        <h2 class="detail-title">
          <el-tag v-if="currentDetail.level === 1" type="danger" size="small" style="margin-right: 8px;">重要</el-tag>
          {{ currentDetail.title }}
        </h2>
        <div class="detail-meta">
          <span class="meta-item">
            <el-icon><User /></el-icon>
            发布人：{{ currentDetail.creator }}
          </span>
          <span class="meta-item">
            <el-icon><OfficeBuilding /></el-icon>
            发布部门：{{ currentDetail.deptName }}
          </span>
          <span class="meta-item">
            <el-icon><Clock /></el-icon>
            发布时间：{{ formatDateTime(currentDetail.createTime) }}
          </span>
        </div>
      </div>
      <el-divider />
      <div class="detail-content">
        {{ currentDetail.content || '暂无内容' }}
      </div>
      <el-divider />
      <div class="detail-read">
        <el-text type="info">已读：{{ currentDetail.viewCount || 0 }}人</el-text>
      </div>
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

const isAdmin = ref(true)

const deptList = ref([
  { id: 1, name: '技术部' },
  { id: 2, name: '产品部' },
  { id: 3, name: '市场部' },
  { id: 4, name: '人事部' },
  { id: 5, name: '财务部' }
])

const searchForm = reactive({
  deptId: null
})

const noticeList = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const dialogVisible = ref(false)
const isEdit = ref(false)
const noticeRef = ref(null)

const detailVisible = ref(false)
const currentDetail = ref({})

const noticeForm = reactive({
  id: null,
  title: '',
  level: 0,
  deptId: null,
  receiveDeptIds: [],
  content: '',
  status: 1
})

const noticeRules = {
  title: [{ required: true, message: '请输入通知标题', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择发布部门', trigger: 'change' }],
  content: [{ required: true, message: '请输入通知内容', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑通知' : '发布通知')

const loadList = () => {
  const mockData = [
    {
      id: 1,
      title: '关于2024年春节放假安排的通知',
      description: '春节将至，现将2024年春节放假安排通知如下，请各部门提前做好工作安排。',
      level: 1,
      status: 1,
      creator: '人事部',
      deptName: '人事部',
      createTime: '2024-01-15 10:00:00',
      viewCount: 45,
      content: '春节将至，现将2024年春节放假安排通知如下：\n\n一、放假时间\n2024年2月10日至2月17日放假调休，共8天。2月18日（星期日）、2月19日（星期一）上班。\n\n二、注意事项\n1. 各部门要在节前做好安全检查，关闭不必要的电源设备。\n2. 值班人员要坚守岗位，做好值班记录。\n3. 放假期间如有紧急事务，请联系值班领导。\n\n祝大家春节快乐！'
    },
    {
      id: 2,
      title: '公司系统升级维护通知',
      description: '为提升系统性能，公司将于本周六凌晨进行系统升级维护，预计持续3小时。',
      level: 0,
      status: 1,
      creator: '技术部',
      deptName: '技术部',
      createTime: '2024-01-14 16:00:00',
      viewCount: 38,
      content: '为提升系统性能，公司将于2024年1月20日（周六）凌晨0:00至3:00进行系统升级维护。\n\n维护期间，以下系统将暂停服务：\n- OA办公系统\n- 考勤打卡系统\n- 审批系统\n\n请各位同事提前做好相关工作安排，避免影响正常办公。如有紧急事务，请联系技术部值班人员。'
    },
    {
      id: 3,
      title: '关于加强办公网络安全的通知',
      description: '近期发现有电脑感染病毒，请各部门注意网络安全，加强防护措施。',
      level: 0,
      status: 1,
      creator: '技术部',
      deptName: '技术部',
      createTime: '2024-01-13 14:00:00',
      viewCount: 32,
      content: '近期网络安全监测发现部分电脑存在安全隐患，为保障公司网络安全，现通知如下：\n\n一、安全要求\n1. 请勿在办公电脑上安装未经授权的软件\n2. 定期更新操作系统和杀毒软件\n3. 不要点击来历不明的邮件链接\n4. 重要文件请定期备份\n\n二、违规处理\n如发现违规行为，将按公司规定进行处理。\n\n请各部门重视网络安全，共同维护良好的办公环境。'
    },
    {
      id: 4,
      title: '2024年第一季度员工培训计划',
      description: '为提升员工专业技能，公司将组织一系列培训课程，详情请查看附件。',
      level: 0,
      status: 0,
      creator: '人事部',
      deptName: '人事部',
      createTime: '2024-01-12 11:00:00',
      viewCount: 0,
      content: '为提升员工专业技能，公司将在2024年第一季度组织以下培训课程：\n\n一、培训课程\n1. 职业素养培训 - 1月25日\n2. 沟通技巧培训 - 2月15日\n3. 项目管理培训 - 3月8日\n4. 技术分享会 - 每月最后一周\n\n二、报名方式\n请有兴趣参加培训的员工在培训前3天通过OA系统报名。\n\n培训机会难得，请各位员工积极参与！'
    }
  ]
  
  noticeList.value = mockData
  pagination.total = mockData.length
}

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const showAddDialog = () => {
  isEdit.value = false
  noticeForm.id = null
  noticeForm.title = ''
  noticeForm.level = 0
  noticeForm.deptId = null
  noticeForm.receiveDeptIds = []
  noticeForm.content = ''
  noticeForm.status = 1
  dialogVisible.value = true
}

const handleView = (item) => {
  currentDetail.value = { ...item }
  detailVisible.value = true
}

const handleEdit = (item) => {
  isEdit.value = true
  Object.assign(noticeForm, item)
  dialogVisible.value = true
}

const handleDelete = (item) => {
  ElMessageBox.confirm('确定要删除该通知吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('删除成功')
    loadList()
  }).catch(() => {})
}

const saveDraft = async () => {
  await noticeRef.value.validate()
  noticeForm.status = 0
  ElMessage.success('草稿已保存')
  dialogVisible.value = false
  loadList()
}

const publishNotice = async () => {
  await noticeRef.value.validate()
  ElMessageBox.confirm('确定要发布该通知吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    noticeForm.status = 1
    ElMessage.success('发布成功')
    dialogVisible.value = false
    loadList()
  }).catch(() => {})
}

loadList()
</script>

<style lang="scss" scoped>
.dept-notice-container {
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
    
    .notice-list {
      .notice-item {
        display: flex;
        padding: 20px;
        border-bottom: 1px solid #ebeef5;
        cursor: pointer;
        transition: background-color 0.3s;
        
        &:hover {
          background-color: #f5f7fa;
        }
        
        &:last-child {
          border-bottom: none;
        }
        
        .notice-left {
          margin-right: 16px;
          
          .notice-icon {
            width: 48px;
            height: 48px;
            border-radius: 50%;
            background-color: #ecf5ff;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #409eff;
            
            &.important {
              background-color: #fef0f0;
              color: #f56c6c;
            }
          }
        }
        
        .notice-middle {
          flex: 1;
          
          .notice-title {
            font-size: 16px;
            font-weight: 500;
            color: #303133;
            margin-bottom: 8px;
            
            span {
              cursor: pointer;
              
              &:hover {
                color: #409eff;
              }
            }
          }
          
          .notice-desc {
            font-size: 14px;
            color: #606266;
            margin-bottom: 12px;
            line-height: 1.6;
            overflow: hidden;
            text-overflow: ellipsis;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
          }
          
          .notice-meta {
            display: flex;
            flex-wrap: wrap;
            gap: 16px;
            font-size: 13px;
            color: #909399;
            
            .meta-item {
              display: flex;
              align-items: center;
              
              .el-icon {
                margin-right: 4px;
              }
            }
          }
        }
        
        .notice-right {
          display: flex;
          flex-direction: column;
          gap: 8px;
          margin-left: 20px;
        }
      }
    }
  }
  
  .detail-header {
    .detail-title {
      font-size: 20px;
      font-weight: bold;
      margin-bottom: 16px;
      color: #303133;
    }
    
    .detail-meta {
      display: flex;
      flex-wrap: wrap;
      gap: 20px;
      font-size: 14px;
      color: #909399;
      
      .meta-item {
        display: flex;
        align-items: center;
        
        .el-icon {
          margin-right: 4px;
        }
      }
    }
  }
  
  .detail-content {
    font-size: 15px;
    line-height: 2;
    color: #303133;
    white-space: pre-wrap;
  }
  
  .detail-read {
    text-align: right;
  }
}
</style>
