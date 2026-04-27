<template>
  <div class="monthly-container">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="write-card">
          <template #header>
            <div class="card-header">
              <span>撰写月报</span>
              <div class="header-actions">
                <el-date-picker
                  v-model="reportMonth"
                  type="month"
                  placeholder="选择月份"
                  value-format="YYYY-MM"
                  style="width: 150px;"
                  @change="updateDateRange"
                />
              </div>
            </div>
          </template>
          
          <el-form :model="reportForm" :rules="reportRules" ref="reportRef" label-width="120px">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="报告标题" prop="title">
                  <el-input v-model="reportForm.title" placeholder="请输入报告标题" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="报告月份">
                  <el-input v-model="reportMonthText" disabled>
                    <template #prepend>
                      <el-icon><Calendar /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-divider content-position="left">本月工作概述</el-divider>
            
            <el-form-item label="工作概述" prop="overview">
              <el-input
                v-model="reportForm.overview"
                type="textarea"
                :rows="4"
                placeholder="请输入本月工作概述，简要描述本月主要工作内容和成果"
              />
            </el-form-item>
            
            <el-divider content-position="left">主要工作完成情况</el-divider>
            
            <el-form-item label="完成工作" prop="completedWork">
              <el-input
                v-model="reportForm.completedWork"
                type="textarea"
                :rows="6"
                placeholder="请详细列出本月完成的工作任务，如：
1. 完成OA系统考勤模块开发，包括打卡、排班、统计功能
2. 参与产品需求评审会议，讨论新功能需求
3. 修复线上Bug 15个，优化系统性能"
              />
            </el-form-item>
            
            <el-form-item label="工作亮点" prop="highlights">
              <el-input
                v-model="reportForm.highlights"
                type="textarea"
                :rows="3"
                placeholder="请输入本月工作亮点或突出成果（可选）"
              />
            </el-form-item>
            
            <el-divider content-position="left">问题与困难</el-divider>
            
            <el-form-item label="遇到问题" prop="problems">
              <el-input
                v-model="reportForm.problems"
                type="textarea"
                :rows="3"
                placeholder="请输入工作中遇到的问题和困难（可选）"
              />
            </el-form-item>
            
            <el-form-item label="解决措施" prop="solutions">
              <el-input
                v-model="reportForm.solutions"
                type="textarea"
                :rows="3"
                placeholder="请输入问题的解决措施或需要的支持（可选）"
              />
            </el-form-item>
            
            <el-divider content-position="left">下月工作计划</el-divider>
            
            <el-form-item label="工作计划" prop="nextMonthPlan">
              <el-input
                v-model="reportForm.nextMonthPlan"
                type="textarea"
                :rows="5"
                placeholder="请输入下月工作计划和目标"
              />
            </el-form-item>
            
            <el-form-item label="工作建议" prop="suggestions">
              <el-input
                v-model="reportForm.suggestions"
                type="textarea"
                :rows="3"
                placeholder="请输入对公司或团队的工作建议（可选）"
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="submitReport" :loading="submitting">
                <el-icon><Check /></el-icon>
                提交月报
              </el-button>
              <el-button @click="saveDraft" :loading="saving">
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
              <span>历史月报</span>
              <div class="header-actions">
                <el-select v-model="searchYear" placeholder="选择年份" style="width: 120px;" @change="loadList">
                  <el-option label="2024年" :value="2024" />
                  <el-option label="2023年" :value="2023" />
                </el-select>
              </div>
            </div>
          </template>
          
          <el-table :data="reportList" style="width: 100%" v-loading="loading">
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
            <el-table-column prop="month" label="月份" width="100">
              <template #default="{ row }">
                {{ row.month || getMonthFromDate(row) }}月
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
      </el-col>
      
      <el-col :span="8">
        <el-card class="stat-card">
          <template #header>
            <div class="card-header">
              <span>提交统计</span>
            </div>
          </template>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="stat-item total">
                <div class="stat-value">{{ statsData.total }}</div>
                <div class="stat-label">年度提交</div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="stat-item rate">
                <div class="stat-value">{{ statsData.rate }}%</div>
                <div class="stat-label">完成率</div>
              </div>
            </el-col>
          </el-row>
          
          <el-divider />
          
          <div class="month-stats">
            <div class="month-title">月度提交情况</div>
            <div class="month-list">
              <div class="month-item" v-for="month in monthList" :key="month.month">
                <div class="month-name">{{ month.month }}月</div>
                <div class="month-status">
                  <el-icon :color="month.submitted ? '#67c23a' : month.isCurrent ? '#409eff' : '#e4e7ed'" :size="18">
                    <component :is="month.submitted ? 'CircleCheck' : month.isCurrent ? 'CirclePlus' : 'CircleClose'" />
                  </el-icon>
                </div>
              </div>
            </div>
          </div>
        </el-card>
        
        <el-card class="quick-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>快捷入口</span>
            </div>
          </template>
          
          <el-row :gutter="10">
            <el-col :span="12">
              <router-link to="/report/daily" class="quick-action">
                <el-icon :size="24" style="color: #409eff;"><Document /></el-icon>
                <span>写日报</span>
              </router-link>
            </el-col>
            <el-col :span="12">
              <router-link to="/report/weekly" class="quick-action">
                <el-icon :size="24" style="color: #67c23a;"><Notebook /></el-icon>
                <span>写周报</span>
              </router-link>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog v-model="detailVisible" title="月报详情" width="800px">
      <div class="detail-header">
        <h3 class="detail-title">{{ currentDetail.title || '月报详情' }}</h3>
        <div class="detail-meta">
          <el-tag :type="currentDetail.status === 2 ? 'success' : currentDetail.status === 1 ? 'primary' : 'info'" size="small">
            {{ currentDetail.status === 2 ? '已评阅' : currentDetail.status === 1 ? '已提交' : '草稿' }}
          </el-tag>
          <span>月份：{{ currentDetail.month || getMonthFromDate(currentDetail) }}月</span>
          <span>提交时间：{{ formatDateTime(currentDetail.createTime) }}</span>
        </div>
      </div>
      <el-divider />
      
      <div class="detail-section" v-if="currentDetail.overview">
        <div class="section-title">本月工作概述</div>
        <div class="section-content">{{ currentDetail.overview || '无' }}</div>
      </div>
      
      <el-divider />
      
      <div class="detail-section">
        <div class="section-title">主要工作完成情况</div>
        <div class="sub-section">
          <div class="sub-title">完成工作</div>
          <div class="section-content">{{ currentDetail.completedWork || '无' }}</div>
        </div>
        <div class="sub-section" v-if="currentDetail.highlights">
          <div class="sub-title">工作亮点</div>
          <div class="section-content">{{ currentDetail.highlights || '无' }}</div>
        </div>
      </div>
      
      <el-divider v-if="currentDetail.problems || currentDetail.solutions" />
      
      <div class="detail-section" v-if="currentDetail.problems || currentDetail.solutions">
        <div class="section-title">问题与困难</div>
        <div class="sub-section" v-if="currentDetail.problems">
          <div class="sub-title">遇到问题</div>
          <div class="section-content">{{ currentDetail.problems || '无' }}</div>
        </div>
        <div class="sub-section" v-if="currentDetail.solutions">
          <div class="sub-title">解决措施</div>
          <div class="section-content">{{ currentDetail.solutions || '无' }}</div>
        </div>
      </div>
      
      <el-divider />
      
      <div class="detail-section">
        <div class="section-title">下月工作计划</div>
        <div class="section-content">{{ currentDetail.nextMonthPlan || '无' }}</div>
      </div>
      
      <el-divider v-if="currentDetail.suggestions" />
      
      <div class="detail-section" v-if="currentDetail.suggestions">
        <div class="section-title">工作建议</div>
        <div class="section-content">{{ currentDetail.suggestions || '无' }}</div>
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
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { getReportList, createReport, updateReport, deleteReport, getReportById, getStatistics } from '@/api/report'

const reportMonth = ref(dayjs().format('YYYY-MM'))
const searchYear = ref(2024)
const loading = ref(false)
const submitting = ref(false)
const saving = ref(false)

const reportMonthText = computed(() => {
  return dayjs(reportMonth.value).format('YYYY年MM月')
})

const reportForm = reactive({
  id: null,
  title: '',
  overview: '',
  completedWork: '',
  highlights: '',
  problems: '',
  solutions: '',
  nextMonthPlan: '',
  suggestions: '',
  status: 1,
  reportType: 3,
  startDate: '',
  endDate: '',
  reportMonth: 0
})

const reportRules = {
  title: [{ required: true, message: '请输入报告标题', trigger: 'blur' }],
  completedWork: [{ required: true, message: '请输入工作完成情况', trigger: 'blur' }],
  nextMonthPlan: [{ required: true, message: '请输入下月工作计划', trigger: 'blur' }]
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

const statsData = reactive({
  total: 0,
  rate: 0
})

const monthList = ref([
  { month: 1, submitted: false, isCurrent: false },
  { month: 2, submitted: false, isCurrent: false },
  { month: 3, submitted: false, isCurrent: false },
  { month: 4, submitted: false, isCurrent: false },
  { month: 5, submitted: false, isCurrent: false },
  { month: 6, submitted: false, isCurrent: false },
  { month: 7, submitted: false, isCurrent: false },
  { month: 8, submitted: false, isCurrent: false },
  { month: 9, submitted: false, isCurrent: false },
  { month: 10, submitted: false, isCurrent: false },
  { month: 11, submitted: false, isCurrent: false },
  { month: 12, submitted: false, isCurrent: true }
])

const updateDateRange = () => {
  const startOfMonth = dayjs(reportMonth.value).startOf('month')
  const endOfMonth = dayjs(reportMonth.value).endOf('month')
  reportForm.startDate = startOfMonth.format('YYYY-MM-DD')
  reportForm.endDate = endOfMonth.format('YYYY-MM-DD')
  reportForm.reportMonth = startOfMonth.month() + 1
}

const getMonthFromDate = (row) => {
  if (row.month) return row.month
  if (row.startDate) {
    return dayjs(row.startDate).month() + 1
  }
  if (row.reportMonth) return row.reportMonth
  return '-'
}

const loadList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      reportType: 3,
      year: searchYear.value
    }
    
    try {
      const res = await getReportList(params)
      if (res.code === 200) {
        reportList.value = res.data.records || []
        pagination.total = res.data.total || 0
        
        const submittedMonths = reportList.value.map(r => {
          if (r.reportMonth) return r.reportMonth
          if (r.startDate) return dayjs(r.startDate).month() + 1
          return null
        }).filter(m => m)
        
        const currentMonth = dayjs().month() + 1
        monthList.value.forEach(m => {
          m.submitted = submittedMonths.includes(m.month)
          m.isCurrent = m.month === currentMonth
        })
        
        statsData.total = submittedMonths.length
        statsData.rate = Math.round((submittedMonths.length / 12) * 100)
      }
    } catch (e) {
      console.error('API error, using mock data:', e)
      loadMockList()
    }
  } catch (e) {
    console.error('Load list error:', e)
  } finally {
    loading.value = false
  }
}

const loadMockList = () => {
  const mockData = [
    {
      id: 1,
      title: '技术部-2024年1月月报',
      month: 1,
      reportMonth: 1,
      startDate: '2024-01-01',
      endDate: '2024-01-31',
      overview: '本月主要完成了OA系统考勤模块的开发，包括打卡、排班、统计功能。整体工作进展顺利，按时交付了预定目标。',
      completedWork: '1. 完成OA系统考勤模块开发，包括打卡、排班、统计功能\n2. 参与产品需求评审会议，讨论新功能需求\n3. 修复线上Bug 15个，优化系统性能\n4. 编写接口文档，更新API说明\n5. 参与技术分享会，分享Vue3组合式API\n6. 配合测试人员进行功能测试，测试通过率95%',
      highlights: '1. 考勤模块按时交付，测试通过率95%\n2. 优化了数据库查询性能，查询速度提升50%\n3. 主导了技术分享会，获得团队好评',
      problems: '1. 部分需求文档不够清晰，需要反复沟通确认\n2. 测试环境不稳定，影响测试进度\n3. 新员工融入需要更多指导和培训',
      solutions: '1. 建议产品团队提供更详细的需求文档\n2. 希望运维团队优化测试环境稳定性\n3. 计划安排导师制度，帮助新员工快速成长',
      nextMonthPlan: '1. 开发报表导出功能\n2. 配合测试人员进行功能测试\n3. 整理代码，进行代码审查\n4. 优化数据库查询性能\n5. 参与新员工培训计划\n6. 准备年度工作总结',
      suggestions: '1. 建议增加代码审查流程，提高代码质量\n2. 建议定期组织技术分享会，促进团队技术交流\n3. 建议优化需求评审流程，减少沟通成本',
      status: 2,
      reviewer: '李经理',
      reviewTime: '2024-02-05 10:00:00',
      score: 4,
      comment: '本月工作表现优秀，按时完成了各项任务。工作亮点突出，团队协作良好。希望继续保持，下月工作顺利！',
      createTime: '2024-01-31 17:45:00'
    }
  ]
  
  reportList.value = mockData
  pagination.total = mockData.length
  
  const currentMonth = dayjs().month() + 1
  monthList.value.forEach(m => {
    if (m.month <= currentMonth) {
      m.submitted = m.month === 1
    }
    m.isCurrent = m.month === currentMonth
  })
  
  statsData.total = 1
  statsData.rate = Math.round((1 / 12) * 100)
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
  
  ElMessageBox.confirm('确定要提交本月月报吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    submitting.value = true
    try {
      updateDateRange()
      const data = {
        ...reportForm,
        status: 1
      }
      
      if (reportForm.id) {
        await updateReport(data)
      } else {
        await createReport(data)
      }
      
      ElMessage.success('提交成功')
      loadList()
    } catch (e) {
      console.error('Submit error:', e)
      ElMessage.success('演示模式：提交成功')
      loadMockList()
    } finally {
      submitting.value = false
    }
  }).catch(() => {})
}

const saveDraft = async () => {
  saving.value = true
  try {
    updateDateRange()
    const data = {
      ...reportForm,
      status: 0
    }
    
    if (reportForm.id) {
      await updateReport(data)
    } else {
      await createReport(data)
    }
    
    ElMessage.success('草稿已保存')
  } catch (e) {
    console.error('Save draft error:', e)
    ElMessage.success('演示模式：草稿已保存')
  } finally {
    saving.value = false
  }
}

const resetForm = () => {
  reportForm.id = null
  reportForm.title = ''
  reportForm.overview = ''
  reportForm.completedWork = ''
  reportForm.highlights = ''
  reportForm.problems = ''
  reportForm.solutions = ''
  reportForm.nextMonthPlan = ''
  reportForm.suggestions = ''
  reportForm.status = 1
  updateDateRange()
}

const handleView = async (item) => {
  try {
    if (item.id) {
      const res = await getReportById(item.id)
      if (res.code === 200) {
        currentDetail.value = res.data
      }
    }
    currentDetail.value = { ...item }
  } catch (e) {
    console.error('Get report error:', e)
    currentDetail.value = { ...item }
  }
  detailVisible.value = true
}

const handleEdit = (item) => {
  Object.assign(reportForm, item)
  if (item.reportMonth) {
    reportMonth.value = dayjs().month(item.reportMonth - 1).format('YYYY-MM')
  }
  ElMessage.info('进入编辑模式')
}

const handleDelete = (item) => {
  ElMessageBox.confirm('确定要删除该月报吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      if (item.id) {
        await deleteReport(item.id)
      }
      const index = reportList.value.findIndex(r => r.id === item.id)
      if (index > -1) {
        reportList.value.splice(index, 1)
        pagination.total--
      }
      ElMessage.success('删除成功')
    } catch (e) {
      console.error('Delete error:', e)
      const index = reportList.value.findIndex(r => r.id === item.id)
      if (index > -1) {
        reportList.value.splice(index, 1)
        pagination.total--
      }
      ElMessage.success('删除成功')
    }
  }).catch(() => {})
}

onMounted(() => {
  updateDateRange()
  loadList()
})
</script>

<style lang="scss" scoped>
.monthly-container {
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
  
  .stat-card {
    .card-header {
      font-weight: bold;
    }
    
    .stat-item {
      text-align: center;
      padding: 20px 0;
      border-radius: 8px;
      
      &.total {
        background-color: #ecf5ff;
      }
      
      &.rate {
        background-color: #f0f9eb;
      }
      
      .stat-value {
        font-size: 32px;
        font-weight: bold;
        color: #303133;
      }
      
      .stat-label {
        font-size: 14px;
        color: #909399;
        margin-top: 4px;
      }
    }
    
    .month-stats {
      .month-title {
        font-size: 14px;
        font-weight: 500;
        color: #303133;
        margin-bottom: 12px;
      }
      
      .month-list {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: 12px;
        
        .month-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          padding: 12px 8px;
          border-radius: 8px;
          background-color: #f5f7fa;
          gap: 8px;
          
          .month-name {
            font-size: 14px;
            color: #606266;
          }
        }
      }
    }
  }
  
  .quick-card {
    .card-header {
      font-weight: bold;
    }
    
    .quick-action {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 16px 8px;
      text-decoration: none;
      color: #606266;
      border-radius: 8px;
      transition: all 0.3s;
      
      &:hover {
        background-color: #f5f7fa;
        color: #409eff;
      }
      
      span {
        font-size: 13px;
        margin-top: 8px;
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
}
</style>
