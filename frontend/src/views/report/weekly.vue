<template>
  <div class="weekly-container">
    <el-card class="write-card">
      <template #header>
        <div class="card-header">
          <span>撰写周报</span>
          <div class="header-actions">
            <el-date-picker
              v-model="weekRange"
              type="week"
              format="YYYY年 第WW周"
              placeholder="选择周"
              style="width: 180px;"
            />
            <el-button type="primary" size="small" style="margin-left: 10px;" @click="showTemplates">
              <el-icon><Document /></el-icon>
              模板
            </el-button>
          </div>
        </div>
      </template>
      
      <el-form :model="reportForm" :rules="reportRules" ref="reportRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="报告标题" prop="title">
              <el-input v-model="reportForm.title" placeholder="请输入报告标题，如：技术部-第2周周报" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="报告周期">
              <el-input v-model="dateRangeText" disabled>
                <template #prepend>
                  <el-icon><Calendar /></el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-divider content-position="left">本周工作总结</el-divider>
        
        <el-form-item label="完成工作" prop="completedWork">
          <el-input
            v-model="reportForm.completedWork"
            type="textarea"
            :rows="5"
            placeholder="请输入本周完成的工作内容，如：
1. 完成OA系统考勤模块开发
2. 参与产品需求评审会议
3. 修复线上Bug 5个"
          />
        </el-form-item>
        
        <el-form-item label="工作成果" prop="achievements">
          <el-input
            v-model="reportForm.achievements"
            type="textarea"
            :rows="3"
            placeholder="请输入本周主要工作成果（可选）"
          />
        </el-form-item>
        
        <el-divider content-position="left">下周工作计划</el-divider>
        
        <el-form-item label="工作计划" prop="nextWeekPlan">
          <el-input
            v-model="reportForm.nextWeekPlan"
            type="textarea"
            :rows="5"
            placeholder="请输入下周工作计划"
          />
        </el-form-item>
        
        <el-divider content-position="left">问题与建议</el-divider>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="遇到问题" prop="problems">
              <el-input
                v-model="reportForm.problems"
                type="textarea"
                :rows="3"
                placeholder="请输入工作中遇到的问题（可选）"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工作建议" prop="suggestions">
              <el-input
                v-model="reportForm.suggestions"
                type="textarea"
                :rows="3"
                placeholder="请输入工作建议（可选）"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item>
          <el-button type="primary" @click="submitReport">
            <el-icon><Check /></el-icon>
            提交周报
          </el-button>
          <el-button @click="saveDraft">
            <el-icon><Document /></el-icon>
            保存草稿
          </el-button>
          <el-button type="warning" @click="resetForm">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="list-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>历史周报</span>
          <div class="header-actions">
            <el-select v-model="searchYear" placeholder="选择年份" style="width: 120px;" @change="loadList">
              <el-option label="2024年" :value="2024" />
              <el-option label="2023年" :value="2023" />
            </el-select>
          </div>
        </div>
      </template>
      
      <el-table :data="reportList" style="width: 100%">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="{ row }">
            <div class="title-cell">
              <el-tag :type="row.status === 2 ? 'success' : row.status === 1 ? 'primary' : 'info'" size="small" style="margin-right: 8px;">
                {{ row.status === 2 ? '已评阅' : row.status === 1 ? '已提交' : '草稿' }}
              </el-tag>
              <span>{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="weekNum" label="周数" width="100">
          <template #default="{ row }">
            第{{ row.weekNum }}周
          </template>
        </el-table-column>
        <el-table-column prop="dateRange" label="周期" width="200">
          <template #default="{ row }">
            {{ row.startDate }} ~ {{ row.endDate }}
          </template>
        </el-table-column>
        <el-table-column prop="reviewer" label="评阅人" width="100">
          <template #default="{ row }">
            {{ row.reviewer || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              详情
            </el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)" v-if="row.status === 0">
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
    
    <el-dialog v-model="detailVisible" title="周报详情" width="800px">
      <div class="detail-header">
        <h3 class="detail-title">{{ currentDetail.title || '周报详情' }}</h3>
        <div class="detail-meta">
          <el-tag :type="currentDetail.status === 2 ? 'success' : currentDetail.status === 1 ? 'primary' : 'info'" size="small">
            {{ currentDetail.status === 2 ? '已评阅' : currentDetail.status === 1 ? '已提交' : '草稿' }}
          </el-tag>
          <span>周期：{{ currentDetail.startDate }} ~ {{ currentDetail.endDate }}</span>
          <span>提交时间：{{ formatDateTime(currentDetail.createTime) }}</span>
        </div>
      </div>
      <el-divider />
      
      <div class="detail-section">
        <div class="section-title">本周工作总结</div>
        <div class="sub-section">
          <div class="sub-title">完成工作</div>
          <div class="section-content">{{ currentDetail.completedWork || '无' }}</div>
        </div>
        <div class="sub-section" v-if="currentDetail.achievements">
          <div class="sub-title">工作成果</div>
          <div class="section-content">{{ currentDetail.achievements || '无' }}</div>
        </div>
      </div>
      
      <el-divider />
      
      <div class="detail-section">
        <div class="section-title">下周工作计划</div>
        <div class="section-content">{{ currentDetail.nextWeekPlan || '无' }}</div>
      </div>
      
      <el-divider v-if="currentDetail.problems || currentDetail.suggestions" />
      
      <div class="detail-section" v-if="currentDetail.problems || currentDetail.suggestions">
        <div class="section-title">问题与建议</div>
        <div class="sub-section" v-if="currentDetail.problems">
          <div class="sub-title">遇到问题</div>
          <div class="section-content">{{ currentDetail.problems || '无' }}</div>
        </div>
        <div class="sub-section" v-if="currentDetail.suggestions">
          <div class="sub-title">工作建议</div>
          <div class="section-content">{{ currentDetail.suggestions || '无' }}</div>
        </div>
      </div>
      
      <el-divider v-if="currentDetail.reviewer" />
      
      <div class="detail-section" v-if="currentDetail.reviewer">
        <div class="section-title">评阅意见</div>
        <div class="review-info">
          <div class="reviewer-info">
            <span>评阅人：{{ currentDetail.reviewer }}</span>
            <span>评阅时间：{{ formatDateTime(currentDetail.reviewTime) }}</span>
            <el-tag v-if="currentDetail.score >= 4" type="success" size="small">
              {{ getScoreText(currentDetail.score) }}
            </el-tag>
            <el-tag v-else-if="currentDetail.score >= 3" type="warning" size="small">
              {{ getScoreText(currentDetail.score) }}
            </el-tag>
            <el-tag v-else type="danger" size="small">
              {{ getScoreText(currentDetail.score) }}
            </el-tag>
          </div>
          <div class="review-comment" v-if="currentDetail.comment">
            {{ currentDetail.comment }}
          </div>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="templateVisible" title="选择模板" width="500px">
      <div class="template-list">
        <div class="template-item" v-for="template in templates" :key="template.id" @click="useTemplate(template)">
          <div class="template-icon">
            <el-icon :size="32"><component :is="template.icon" /></el-icon>
          </div>
          <div class="template-info">
            <div class="template-name">{{ template.name }}</div>
            <div class="template-desc">{{ template.description }}</div>
          </div>
          <div class="template-action">
            <el-button type="primary" size="small">使用</el-button>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const weekRange = ref(dayjs().toDate())
const searchYear = ref(2024)

const dateRangeText = computed(() => {
  const startOfWeek = dayjs(weekRange.value).startOf('week')
  const endOfWeek = dayjs(weekRange.value).endOf('week')
  return `${startOfWeek.format('YYYY-MM-DD')} ~ ${endOfWeek.format('YYYY-MM-DD')}`
})

const reportForm = reactive({
  id: null,
  title: '',
  completedWork: '',
  achievements: '',
  nextWeekPlan: '',
  problems: '',
  suggestions: '',
  status: 1
})

const reportRules = {
  title: [{ required: true, message: '请输入报告标题', trigger: 'blur' }],
  completedWork: [{ required: true, message: '请输入本周工作内容', trigger: 'blur' }],
  nextWeekPlan: [{ required: true, message: '请输入下周工作计划', trigger: 'blur' }]
}

const reportRef = ref(null)
const reportList = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const detailVisible = ref(false)
const currentDetail = ref({})
const templateVisible = ref(false)

const templates = ref([
  {
    id: 1,
    name: '开发人员周报模板',
    description: '适合技术开发人员使用，包含功能开发、Bug修复、代码审查等模块',
    icon: 'Code'
  },
  {
    id: 2,
    name: '产品人员周报模板',
    description: '适合产品经理使用，包含需求分析、用户反馈、项目进度等模块',
    icon: 'Box'
  },
  {
    id: 3,
    name: '管理人员周报模板',
    description: '适合管理人员使用，包含团队管理、项目推进、问题协调等模块',
    icon: 'UserFilled'
  }
])

const loadList = () => {
  const mockData = [
    {
      id: 1,
      title: '技术部-第2周周报',
      weekNum: 2,
      startDate: '2024-01-08',
      endDate: '2024-01-14',
      completedWork: '1. 完成OA系统考勤模块开发，包括打卡、排班、统计功能\n2. 参与产品需求评审会议，讨论新功能需求\n3. 修复线上Bug 5个，优化系统性能\n4. 编写接口文档，更新API说明\n5. 参与技术分享会，分享Vue3组合式API',
      achievements: '考勤模块按时交付，测试通过率95%',
      nextWeekPlan: '1. 开发报表导出功能\n2. 配合测试人员进行功能测试\n3. 整理代码，进行代码审查\n4. 优化数据库查询性能',
      problems: '数据库查询较慢，需要优化索引',
      suggestions: '',
      status: 2,
      reviewer: '李经理',
      reviewTime: '2024-01-14 18:30:00',
      score: 4,
      comment: '工作内容充实，计划合理，继续保持！',
      createTime: '2024-01-14 17:45:00'
    },
    {
      id: 2,
      title: '技术部-第1周周报',
      weekNum: 1,
      startDate: '2024-01-01',
      endDate: '2024-01-07',
      completedWork: '1. 开发打卡页面，实现网页打卡功能\n2. 优化页面样式，提升用户体验\n3. 完成前后端接口对接\n4. 编写技术文档',
      achievements: '打卡功能按时交付',
      nextWeekPlan: '1. 开发排班功能\n2. 进行代码审查',
      problems: '',
      suggestions: '',
      status: 1,
      reviewer: null,
      createTime: '2024-01-07 18:00:00'
    }
  ]
  
  reportList.value = mockData
  pagination.total = mockData.length
}

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const getScoreText = (score) => {
  const textMap = {
    5: '优秀',
    4: '良好',
    3: '一般',
    2: '较差',
    1: '差'
  }
  return textMap[score] || '未知'
}

const submitReport = async () => {
  await reportRef.value.validate()
  ElMessageBox.confirm('确定要提交本周周报吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    reportForm.status = 1
    ElMessage.success('提交成功')
    loadList()
  }).catch(() => {})
}

const saveDraft = () => {
  reportForm.status = 0
  ElMessage.success('草稿已保存')
}

const resetForm = () => {
  reportForm.title = ''
  reportForm.completedWork = ''
  reportForm.achievements = ''
  reportForm.nextWeekPlan = ''
  reportForm.problems = ''
  reportForm.suggestions = ''
}

const handleView = (item) => {
  currentDetail.value = { ...item }
  detailVisible.value = true
}

const handleEdit = (item) => {
  Object.assign(reportForm, item)
  ElMessage.info('进入编辑模式')
}

const handleDelete = (item) => {
  ElMessageBox.confirm('确定要删除该周报吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = reportList.value.findIndex(r => r.id === item.id)
    if (index > -1) {
      reportList.value.splice(index, 1)
      pagination.total--
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

const showTemplates = () => {
  templateVisible.value = true
}

const useTemplate = (template) => {
  templateVisible.value = false
  ElMessage.success(`已应用模板：${template.name}`)
}

onMounted(() => {
  loadList()
})
</script>

<style lang="scss" scoped>
.weekly-container {
  .write-card {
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
      
      span {
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        max-width: 200px;
      }
    }
  }
  
  .detail-header {
    .detail-title {
      font-size: 18px;
      font-weight: bold;
      color: #303133;
      margin-bottom: 12px;
    }
    
    .detail-meta {
      display: flex;
      flex-wrap: wrap;
      gap: 16px;
      font-size: 14px;
      color: #909399;
    }
  }
  
  .detail-section {
    margin-bottom: 16px;
    
    .section-title {
      font-size: 15px;
      font-weight: 500;
      color: #303133;
      margin-bottom: 12px;
      padding-bottom: 8px;
      border-bottom: 2px solid #409eff;
      display: inline-block;
    }
    
    .sub-section {
      margin-bottom: 12px;
      
      .sub-title {
        font-size: 14px;
        font-weight: 500;
        color: #606266;
        margin-bottom: 8px;
      }
    }
    
    .section-content {
      font-size: 14px;
      line-height: 2;
      color: #606266;
      padding: 12px;
      background-color: #f5f7fa;
      border-radius: 4px;
      white-space: pre-wrap;
    }
    
    .review-info {
      .reviewer-info {
        display: flex;
        flex-wrap: wrap;
        gap: 16px;
        font-size: 14px;
        color: #606266;
        margin-bottom: 8px;
      }
      
      .review-comment {
        font-size: 14px;
        line-height: 1.8;
        color: #303133;
        padding: 12px;
        background-color: #fafafa;
        border-radius: 4px;
        border-left: 3px solid #409eff;
      }
    }
  }
  
  .template-list {
    .template-item {
      display: flex;
      align-items: center;
      padding: 16px;
      border: 1px solid #ebeef5;
      border-radius: 8px;
      margin-bottom: 12px;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        border-color: #409eff;
        box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
      }
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .template-icon {
        width: 48px;
        height: 48px;
        border-radius: 50%;
        background-color: #ecf5ff;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #409eff;
        margin-right: 16px;
      }
      
      .template-info {
        flex: 1;
        
        .template-name {
          font-size: 15px;
          font-weight: 500;
          color: #303133;
          margin-bottom: 4px;
        }
        
        .template-desc {
          font-size: 13px;
          color: #909399;
        }
      }
    }
  }
}
</style>
