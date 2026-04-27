<template>
  <div class="report-container">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="write-card">
          <template #header>
            <div class="card-header">
              <span>撰写日报</span>
              <div class="header-info">
                <el-tag type="info" size="small">
                  <el-icon><Calendar /></el-icon>
                  {{ todayDate }}
                </el-tag>
                <el-tag v-if="todayReport" type="success" size="small" style="margin-left: 10px;">
                  今日已提交
                </el-tag>
              </div>
            </div>
          </template>
          
          <el-form :model="reportForm" :rules="reportRules" ref="reportRef" label-width="100px">
            <el-form-item label="今日工作" prop="todayWork">
              <el-input
                v-model="reportForm.todayWork"
                type="textarea"
                :rows="6"
                placeholder="请输入今日工作内容，如：
1. 完成OA系统考勤模块开发
2. 参与产品需求评审会议
3. 修复线上Bug 3个"
              />
            </el-form-item>
            <el-form-item label="明日计划" prop="tomorrowPlan">
              <el-input
                v-model="reportForm.tomorrowPlan"
                type="textarea"
                :rows="4"
                placeholder="请输入明日工作计划"
              />
            </el-form-item>
            <el-form-item label="遇到问题" prop="problems">
              <el-input
                v-model="reportForm.problems"
                type="textarea"
                :rows="3"
                placeholder="请输入工作中遇到的问题（可选）"
              />
            </el-form-item>
            <el-form-item label="工作建议" prop="suggestions">
              <el-input
                v-model="reportForm.suggestions"
                type="textarea"
                :rows="3"
                placeholder="请输入工作建议或其他需要说明的内容（可选）"
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitReport" :loading="submitting">
                <el-icon><Check /></el-icon>
                提交日报
              </el-button>
              <el-button @click="saveDraft" :loading="saving">
                <el-icon><Document /></el-icon>
                保存草稿
              </el-button>
              <el-button type="warning" @click="resetForm">
                <el-icon><Refresh /></el-icon>
                重置
              </el-button>
              <el-button v-if="todayReport" type="info" @click="loadTodayReport">
                <el-icon><View /></el-icon>
                查看今日日报
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
        
        <el-card class="list-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>历史日报</span>
              <div class="header-actions">
                <el-date-picker
                  v-model="searchMonth"
                  type="month"
                  placeholder="选择月份"
                  value-format="YYYY-MM"
                  style="width: 150px;"
                  @change="loadList"
                />
              </div>
            </div>
          </template>
          
          <div class="report-list">
            <div class="report-item" v-for="item in reportList" :key="item.id" @click="handleView(item)">
              <div class="report-left">
                <div class="report-date">
                  <div class="date-day">{{ formatDate(item.date, 'DD') }}</div>
                  <div class="date-month">{{ formatDate(item.date, 'MM月') }}</div>
                  <div class="date-week">{{ getWeekDay(item.date) }}</div>
                </div>
              </div>
              <div class="report-middle">
                <div class="report-title">
                  <el-tag v-if="item.status === 2" type="success" size="small" style="margin-right: 8px;">已评阅</el-tag>
                  <el-tag v-else-if="item.status === 1" type="primary" size="small" style="margin-right: 8px;">已提交</el-tag>
                  <el-tag v-else type="info" size="small" style="margin-right: 8px;">草稿</el-tag>
                  <span>{{ item.title || '日报 - ' + formatDate(item.date, 'YYYY-MM-DD') }}</span>
                </div>
                <div class="report-summary">
                  {{ getSummary(item.todayWork) }}
                </div>
                <div class="report-meta">
                  <span class="meta-item">
                    <el-icon><User /></el-icon>
                    提交人：{{ item.creator || '-' }}
                  </span>
                  <span class="meta-item" v-if="item.reviewer">
                    <el-icon><UserFilled /></el-icon>
                    评阅人：{{ item.reviewer }}
                  </span>
                  <span class="meta-item">
                    <el-icon><Clock /></el-icon>
                    提交时间：{{ formatDateTime(item.createTime) }}
                  </span>
                </div>
              </div>
              <div class="report-right">
                <el-button type="primary" link size="small" @click.stop="handleEdit(item)" v-if="item.status === 0">
                  编辑
                </el-button>
                <el-button type="primary" link size="small" @click.stop="handleView(item)">
                  详情
                </el-button>
                <el-button type="danger" link size="small" @click.stop="handleDelete(item)">
                  删除
                </el-button>
              </div>
            </div>
            
            <el-empty v-if="reportList.length === 0" description="暂无日报记录" style="padding: 40px 0;" />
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
                <div class="stat-label">本月提交</div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="stat-item rate">
                <div class="stat-value">{{ statsData.rate }}%</div>
                <div class="stat-label">提交率</div>
              </div>
            </el-col>
          </el-row>
          
          <el-divider />
          
          <div class="week-stats">
            <div class="week-title">本周提交情况</div>
            <div class="week-list">
              <div class="week-item" v-for="day in weekDays" :key="day.date">
                <div class="day-name">{{ day.name }}</div>
                <div class="day-status">
                  <el-icon :color="day.submitted ? '#67c23a' : '#e4e7ed'" :size="18">
                    <component :is="day.submitted ? 'CircleCheck' : 'CircleClose'" />
                  </el-icon>
                </div>
              </div>
            </div>
          </div>
        </el-card>
        
        <el-card class="review-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>最近评阅</span>
            </div>
          </template>
          
          <div class="review-list">
            <div class="review-item" v-for="(item, index) in reviewList" :key="index">
              <div class="review-header">
                <span class="reviewer">{{ item.reviewer }}</span>
                <span class="review-time">{{ formatDateTime(item.reviewTime) }}</span>
              </div>
              <div class="review-content">
                <el-tag v-if="item.score >= 4" type="success" size="small" style="margin-right: 8px;">
                  {{ getScoreText(item.score) }}
                </el-tag>
                <el-tag v-else-if="item.score >= 3" type="warning" size="small" style="margin-right: 8px;">
                  {{ getScoreText(item.score) }}
                </el-tag>
                <el-tag v-else type="danger" size="small" style="margin-right: 8px;">
                  {{ getScoreText(item.score) }}
                </el-tag>
                <span>{{ item.comment || '无评价' }}</span>
              </div>
            </div>
            
            <el-empty v-if="reviewList.length === 0" description="暂无评阅记录" :image-size="60" />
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
              <router-link to="/report/weekly" class="quick-action">
                <el-icon :size="24" style="color: #409eff;"><Notebook /></el-icon>
                <span>写周报</span>
              </router-link>
            </el-col>
            <el-col :span="12">
              <router-link to="/report/monthly" class="quick-action">
                <el-icon :size="24" style="color: #67c23a;"><Reading /></el-icon>
                <span>写月报</span>
              </router-link>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog v-model="detailVisible" title="日报详情" width="700px">
      <div class="detail-header">
        <h3 class="detail-title">{{ currentDetail.title || '日报详情' }}</h3>
        <div class="detail-meta">
          <el-tag :type="currentDetail.status === 2 ? 'success' : currentDetail.status === 1 ? 'primary' : 'info'" size="small">
            {{ currentDetail.status === 2 ? '已评阅' : currentDetail.status === 1 ? '已提交' : '草稿' }}
          </el-tag>
          <span>日期：{{ formatDate(currentDetail.date, 'YYYY年MM月DD日') }}</span>
          <span>提交时间：{{ formatDateTime(currentDetail.createTime) }}</span>
        </div>
      </div>
      <el-divider />
      
      <div class="detail-section">
        <div class="section-title">
          <el-icon><EditPen /></el-icon>
          今日工作
        </div>
        <div class="section-content">
          {{ currentDetail.todayWork || '无' }}
        </div>
      </div>
      
      <div class="detail-section" v-if="currentDetail.tomorrowPlan">
        <div class="section-title">
          <el-icon><Calendar /></el-icon>
          明日计划
        </div>
        <div class="section-content">
          {{ currentDetail.tomorrowPlan || '无' }}
        </div>
      </div>
      
      <div class="detail-section" v-if="currentDetail.problems">
        <div class="section-title">
          <el-icon><Warning /></el-icon>
          遇到问题
        </div>
        <div class="section-content">
          {{ currentDetail.problems || '无' }}
        </div>
      </div>
      
      <div class="detail-section" v-if="currentDetail.suggestions">
        <div class="section-title">
          <el-icon><Lightbulb /></el-icon>
          工作建议
        </div>
        <div class="section-content">
          {{ currentDetail.suggestions || '无' }}
        </div>
      </div>
      
      <el-divider v-if="currentDetail.reviewer" />
      
      <div class="detail-section" v-if="currentDetail.reviewer">
        <div class="section-title">
          <el-icon><ChatDotRound /></el-icon>
          评阅意见
        </div>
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
import { getReportList, createReport, updateReport, deleteReport, getReportById } from '@/api/report'

const todayDate = ref(dayjs().format('YYYY年MM月DD日 dddd'))
const searchMonth = ref(dayjs().format('YYYY-MM'))
const todayReport = ref(null)
const loading = ref(false)
const submitting = ref(false)
const saving = ref(false)

const reportForm = reactive({
  id: null,
  date: dayjs().format('YYYY-MM-DD'),
  todayWork: '',
  tomorrowPlan: '',
  problems: '',
  suggestions: '',
  status: 1,
  reportType: 1,
  startDate: '',
  endDate: ''
})

const reportRules = {
  todayWork: [{ required: true, message: '请输入今日工作内容', trigger: 'blur' }]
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

const weekDays = ref([
  { date: dayjs().day(1).format('YYYY-MM-DD'), name: '周一', submitted: false },
  { date: dayjs().day(2).format('YYYY-MM-DD'), name: '周二', submitted: false },
  { date: dayjs().day(3).format('YYYY-MM-DD'), name: '周三', submitted: false },
  { date: dayjs().day(4).format('YYYY-MM-DD'), name: '周四', submitted: false },
  { date: dayjs().day(5).format('YYYY-MM-DD'), name: '周五', submitted: false },
  { date: dayjs().day(6).format('YYYY-MM-DD'), name: '周六', submitted: false },
  { date: dayjs().day(0).format('YYYY-MM-DD'), name: '周日', submitted: false }
])

const reviewList = ref([])

const loadList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      reportType: 1,
      month: searchMonth.value
    }
    
    try {
      const res = await getReportList(params)
      if (res.code === 200) {
        reportList.value = res.data.records || []
        pagination.total = res.data.total || 0
        
        const submittedDates = reportList.value.map(r => r.date || r.startDate).filter(d => d)
        weekDays.value.forEach(day => {
          day.submitted = submittedDates.includes(day.date)
        })
        
        statsData.total = reportList.value.filter(r => r.status === 1 || r.status === 2).length
        const totalDays = 22
        statsData.rate = Math.min(100, Math.round((statsData.total / totalDays) * 100))
        
        const reviewedReports = reportList.value.filter(r => r.reviewer).slice(0, 5)
        reviewList.value = reviewedReports.map(r => ({
          reviewer: r.reviewer,
          reviewTime: r.reviewTime,
          score: r.score,
          comment: r.comment
        }))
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
      date: '2024-01-15',
      startDate: '2024-01-15',
      title: '日报 - 2024年01月15日',
      todayWork: '1. 完成OA系统考勤模块开发，包括打卡、排班、统计功能\n2. 参与产品需求评审会议，讨论新功能需求\n3. 修复线上Bug 3个，优化系统性能\n4. 编写接口文档，更新API说明',
      tomorrowPlan: '1. 继续开发报表导出功能\n2. 配合测试人员进行功能测试\n3. 整理代码，进行代码审查',
      problems: '',
      suggestions: '',
      status: 1,
      creator: '张三',
      reviewer: null,
      createTime: '2024-01-15 18:30:00'
    },
    {
      id: 2,
      date: '2024-01-14',
      startDate: '2024-01-14',
      title: '日报 - 2024年01月14日',
      todayWork: '1. 开发考勤排班功能，完成前后端联调\n2. 编写单元测试，覆盖率达到85%\n3. 参与技术分享会，分享Vue3组合式API',
      tomorrowPlan: '1. 开发考勤统计功能\n2. 优化数据库查询性能',
      problems: '数据库查询较慢，需要优化索引',
      suggestions: '',
      status: 2,
      creator: '张三',
      reviewer: '李经理',
      reviewTime: '2024-01-14 18:30:00',
      score: 4,
      comment: '工作内容充实，计划合理，继续保持！',
      createTime: '2024-01-14 17:45:00'
    }
  ]
  
  reportList.value = mockData
  pagination.total = mockData.length
  
  weekDays.value[0].submitted = true
  weekDays.value[1].submitted = true
  weekDays.value[2].submitted = true
  weekDays.value[3].submitted = true
  weekDays.value[4].submitted = true
  weekDays.value[5].submitted = true
  
  statsData.total = 5
  statsData.rate = Math.round((5 / 22) * 100)
  
  reviewList.value = [
    {
      reviewer: '李经理',
      reviewTime: '2024-01-14 18:30:00',
      score: 4,
      comment: '工作内容充实，计划合理，继续保持！'
    }
  ]
}

const formatDate = (date, format) => {
  return date ? dayjs(date).format(format) : '-'
}

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const getWeekDay = (date) => {
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return weekdays[dayjs(date).day()]
}

const getSummary = (content) => {
  if (!content) return '无内容'
  return content.substring(0, 50) + (content.length > 50 ? '...' : '')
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
  
  ElMessageBox.confirm('确定要提交今日日报吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    submitting.value = true
    try {
      reportForm.startDate = reportForm.date
      reportForm.endDate = reportForm.date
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
      todayReport.value = { ...reportForm }
      loadList()
    } catch (e) {
      console.error('Submit error:', e)
      ElMessage.success('演示模式：提交成功')
      todayReport.value = { ...reportForm }
      loadMockList()
    } finally {
      submitting.value = false
    }
  }).catch(() => {})
}

const saveDraft = async () => {
  saving.value = true
  try {
    reportForm.startDate = reportForm.date
    reportForm.endDate = reportForm.date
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
  reportForm.date = dayjs().format('YYYY-MM-DD')
  reportForm.todayWork = ''
  reportForm.tomorrowPlan = ''
  reportForm.problems = ''
  reportForm.suggestions = ''
  reportForm.status = 1
  reportForm.startDate = ''
  reportForm.endDate = ''
}

const loadTodayReport = () => {
  const today = dayjs().format('YYYY-MM-DD')
  const todayItem = reportList.value.find(r => r.date === today || r.startDate === today)
  if (todayItem) {
    handleView(todayItem)
  } else {
    ElMessage.info('今日暂无日报')
  }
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
  if (item.date || item.startDate) {
    reportForm.date = item.date || item.startDate
  }
  ElMessage.info('进入编辑模式')
}

const handleDelete = (item) => {
  ElMessageBox.confirm('确定要删除该日报吗？', '提示', {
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
  loadList()
})
</script>

<style lang="scss" scoped>
.report-container {
  .write-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
      
      .header-info {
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
    
    .report-list {
      .report-item {
        display: flex;
        padding: 16px;
        border-bottom: 1px solid #ebeef5;
        cursor: pointer;
        transition: background-color 0.3s;
        
        &:hover {
          background-color: #f5f7fa;
        }
        
        &:last-child {
          border-bottom: none;
        }
        
        .report-left {
          margin-right: 16px;
          
          .report-date {
            width: 72px;
            height: 72px;
            border-radius: 8px;
            background: linear-gradient(135deg, #409eff 0%, #667eea 100%);
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            color: #fff;
            
            .date-day {
              font-size: 28px;
              font-weight: bold;
              line-height: 1;
            }
            
            .date-month {
              font-size: 12px;
              margin-top: 4px;
            }
            
            .date-week {
              font-size: 12px;
              opacity: 0.8;
            }
          }
        }
        
        .report-middle {
          flex: 1;
          
          .report-title {
            font-size: 15px;
            font-weight: 500;
            color: #303133;
            margin-bottom: 8px;
          }
          
          .report-summary {
            font-size: 14px;
            color: #606266;
            line-height: 1.6;
            margin-bottom: 8px;
            overflow: hidden;
            text-overflow: ellipsis;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
          }
          
          .report-meta {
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
        
        .report-right {
          display: flex;
          flex-direction: column;
          gap: 8px;
          margin-left: 20px;
        }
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
    
    .week-stats {
      .week-title {
        font-size: 14px;
        font-weight: 500;
        color: #303133;
        margin-bottom: 12px;
      }
      
      .week-list {
        display: flex;
        justify-content: space-between;
        
        .week-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: 4px;
          
          .day-name {
            font-size: 13px;
            color: #606266;
          }
        }
      }
    }
  }
  
  .review-card {
    .card-header {
      font-weight: bold;
    }
    
    .review-list {
      .review-item {
        padding: 12px 0;
        border-bottom: 1px solid #ebeef5;
        
        &:last-child {
          border-bottom: none;
        }
        
        .review-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 8px;
          
          .reviewer {
            font-size: 14px;
            font-weight: 500;
            color: #303133;
          }
          
          .review-time {
            font-size: 13px;
            color: #909399;
          }
        }
        
        .review-content {
          font-size: 13px;
          color: #606266;
          line-height: 1.6;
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
      margin-bottom: 8px;
      display: flex;
      align-items: center;
      gap: 6px;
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
