<template>
  <div class="home-notice-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="notice-stat-card important">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><WarningFilled /></el-icon>
            </div>
            <div class="stat-text">
              <div class="stat-value">{{ statsData.important }}</div>
              <div class="stat-label">重要公告</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="notice-stat-card normal">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><Document /></el-icon>
            </div>
            <div class="stat-text">
              <div class="stat-value">{{ statsData.normal }}</div>
              <div class="stat-label">普通公告</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="notice-stat-card active">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><Promotion /></el-icon>
            </div>
            <div class="stat-text">
              <div class="stat-value">{{ statsData.active }}</div>
              <div class="stat-label">进行中</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card class="list-card" style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <el-tabs v-model="activeTab" @tab-click="handleTabClick">
            <el-tab-pane label="全部公告" name="all" />
            <el-tab-pane label="重要公告" name="important" />
            <el-tab-pane label="普通公告" name="normal" />
          </el-tabs>
          <el-button type="primary" size="small" @click="showAddDialog" v-if="isAdmin">
            <el-icon><Plus /></el-icon>
            发布公告
          </el-button>
        </div>
      </template>
      
      <el-timeline>
        <el-timeline-item
          v-for="item in noticeList"
          :key="item.id"
          :type="item.level === 1 ? 'danger' : 'primary'"
          :timestamp="formatDateTime(item.createTime)"
          placement="top"
        >
          <el-card class="notice-card" :shadow="'hover'" @click="handleView(item)">
            <div class="notice-header">
              <div class="notice-title">
                <el-tag v-if="item.level === 1" type="danger" size="small" style="margin-right: 8px;">
                  <el-icon><WarningFilled /></el-icon>
                  重要
                </el-tag>
                <el-tag v-if="item.isTop" type="primary" size="small" style="margin-right: 8px;">置顶</el-tag>
                <span>{{ item.title }}</span>
              </div>
              <div class="notice-actions" @click.stop>
                <el-button type="primary" link size="small" @click="handleEdit(item)" v-if="isAdmin">
                  编辑
                </el-button>
                <el-button type="danger" link size="small" @click="handleDelete(item)" v-if="isAdmin">
                  删除
                </el-button>
              </div>
            </div>
            <div class="notice-content">
              {{ item.description || '暂无摘要' }}
            </div>
            <div class="notice-footer">
              <div class="notice-meta">
                <span class="meta-item">
                  <el-icon><User /></el-icon>
                  发布人：{{ item.creator }}
                </span>
                <span class="meta-item" v-if="item.effectiveTime">
                  <el-icon><Timer /></el-icon>
                  有效期：{{ formatDate(item.effectiveTime) }}
                </span>
                <span class="meta-item">
                  <el-icon><View /></el-icon>
                  浏览：{{ item.viewCount || 0 }}次
                </span>
              </div>
              <el-tag :type="item.status === 1 ? 'success' : 'info'" size="small">
                {{ item.status === 1 ? '已发布' : '草稿' }}
              </el-tag>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
      
      <el-empty v-if="noticeList.length === 0" description="暂无公告" style="padding: 40px 0;" />
      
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
          <el-input v-model="noticeForm.title" placeholder="请输入公告标题" />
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
            <el-form-item label="是否置顶" prop="isTop">
              <el-switch v-model="noticeForm.isTop" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="生效时间" prop="effectiveTime">
              <el-date-picker
                v-model="noticeForm.effectiveTime"
                type="date"
                placeholder="选择生效时间"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="失效时间" prop="expireTime">
              <el-date-picker
                v-model="noticeForm.expireTime"
                type="date"
                placeholder="选择失效时间"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="公告内容" prop="content">
          <el-input
            v-model="noticeForm.content"
            type="textarea"
            :rows="10"
            placeholder="请输入公告内容，支持富文本格式"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button @click="saveDraft">保存草稿</el-button>
        <el-button type="primary" @click="publishNotice">立即发布</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="detailVisible" title="公告详情" width="800px">
      <div class="detail-header">
        <h2 class="detail-title">
          <el-tag v-if="currentDetail.level === 1" type="danger" size="small" style="margin-right: 8px;">
            <el-icon><WarningFilled /></el-icon>
            重要
          </el-tag>
          <el-tag v-if="currentDetail.isTop" type="primary" size="small" style="margin-right: 8px;">置顶</el-tag>
          {{ currentDetail.title }}
        </h2>
        <div class="detail-meta">
          <span class="meta-item">
            <el-icon><User /></el-icon>
            发布人：{{ currentDetail.creator }}
          </span>
          <span class="meta-item">
            <el-icon><Clock /></el-icon>
            发布时间：{{ formatDateTime(currentDetail.createTime) }}
          </span>
          <span class="meta-item" v-if="currentDetail.effectiveTime">
            <el-icon><Timer /></el-icon>
            有效期：{{ formatDate(currentDetail.effectiveTime) }}
            <template v-if="currentDetail.expireTime">
              至 {{ formatDate(currentDetail.expireTime) }}
            </template>
          </span>
        </div>
      </div>
      <el-divider />
      <div class="detail-content">
        {{ currentDetail.content || '暂无内容' }}
      </div>
      <el-divider />
      <div class="detail-read">
        <el-text type="info">浏览量：{{ currentDetail.viewCount || 0 }}</el-text>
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
const activeTab = ref('all')

const statsData = reactive({
  important: 2,
  normal: 5,
  active: 4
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
  isTop: false,
  effectiveTime: null,
  expireTime: null,
  content: '',
  status: 1
})

const noticeRules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑公告' : '发布公告')

const loadList = () => {
  const mockData = [
    {
      id: 1,
      title: '关于2024年春节放假安排的重要通知',
      description: '春节将至，现将2024年春节放假安排通知如下，请各部门提前做好工作安排。放假时间为2024年2月10日至2月17日。',
      level: 1,
      isTop: true,
      status: 1,
      creator: '行政部',
      createTime: '2024-01-15 10:00:00',
      effectiveTime: '2024-01-15',
      expireTime: '2024-02-20',
      viewCount: 156,
      content: '春节将至，现将2024年春节放假安排通知如下：\n\n一、放假时间\n2024年2月10日至2月17日放假调休，共8天。2月18日（星期日）、2月19日（星期一）上班。\n\n二、注意事项\n1. 各部门要在节前做好安全检查，关闭不必要的电源设备。\n2. 值班人员要坚守岗位，做好值班记录。\n3. 放假期间如有紧急事务，请联系值班领导。\n\n祝大家春节快乐！'
    },
    {
      id: 2,
      title: '公司年度表彰大会通知',
      description: '公司将于2024年1月20日下午召开年度表彰大会，表彰年度优秀员工和先进集体。请全体员工准时参加。',
      level: 1,
      isTop: true,
      status: 1,
      creator: '人事部',
      createTime: '2024-01-14 16:00:00',
      effectiveTime: '2024-01-14',
      expireTime: '2024-01-20',
      viewCount: 98,
      content: '公司年度表彰大会通知\n\n一、会议时间\n2024年1月20日（周六）下午14:00-16:00\n\n二、会议地点\n公司一楼大会议室\n\n三、参会人员\n全体员工\n\n四、会议议程\n1. 总经理年度工作总结\n2. 表彰年度优秀员工\n3. 表彰年度先进集体\n4. 优秀员工代表发言\n5. 董事长总结讲话\n\n五、注意事项\n1. 请提前15分钟入场，签到就座\n2. 会议期间请关闭手机或调至静音模式\n3. 请遵守会场纪律，不要随意走动\n\n特此通知！'
    },
    {
      id: 3,
      title: '关于办公区域禁烟的通知',
      description: '为营造良好的办公环境，公司决定从即日起，办公区域内全面禁止吸烟。请各位员工自觉遵守。',
      level: 0,
      isTop: false,
      status: 1,
      creator: '行政部',
      createTime: '2024-01-12 10:00:00',
      effectiveTime: '2024-01-12',
      expireTime: null,
      viewCount: 76,
      content: '关于办公区域禁烟的通知\n\n为营造良好的办公环境，保障员工身体健康，根据公司相关规定，现对办公区域禁烟事宜通知如下：\n\n一、禁烟范围\n公司所有办公区域（包括办公室、会议室、走廊、楼梯间、卫生间等）全面禁止吸烟。\n\n二、吸烟区域\n如需吸烟，请前往公司指定的吸烟区（大楼外东侧指定区域）。\n\n三、违规处理\n1. 首次发现违规吸烟，给予口头警告\n2. 再次发现违规吸烟，给予罚款50元\n3. 屡教不改者，将按公司规章制度严肃处理\n\n请各位员工自觉遵守，共同维护良好的办公环境。\n\n特此通知！'
    },
    {
      id: 4,
      title: '新员工入职培训安排',
      description: '为帮助新员工尽快熟悉公司环境和工作流程，公司将组织新员工入职培训。培训时间为2024年1月18日至1月19日。',
      level: 0,
      isTop: false,
      status: 1,
      creator: '人事部',
      createTime: '2024-01-10 14:00:00',
      effectiveTime: '2024-01-10',
      expireTime: '2024-01-17',
      viewCount: 45,
      content: '新员工入职培训安排\n\n一、培训目的\n帮助新员工尽快熟悉公司环境、企业文化和工作流程。\n\n二、培训对象\n2024年1月新入职员工\n\n三、培训时间\n2024年1月18日-1月19日 （周四、周五）\n上午9:00-12:00，下午14:00-17:00\n\n四、培训地点\n三楼培训室\n\n五、培训内容\n1月18日（周四）\n- 公司介绍与企业文化\n- 组织架构与部门职能\n- 员工手册解读\n\n1月19日（周五）\n- OA系统操作培训\n- 考勤制度与请假流程\n- 安全知识培训\n\n六、注意事项\n请携带笔记本和笔，准时参加培训。'
    },
    {
      id: 5,
      title: '公司春节联欢晚会筹备通知',
      description: '公司计划举办2024年春节联欢晚会，现面向全体员工征集节目。欢迎大家积极报名参与！',
      level: 0,
      isTop: false,
      status: 0,
      creator: '工会',
      createTime: '2024-01-08 11:00:00',
      effectiveTime: null,
      expireTime: null,
      viewCount: 0,
      content: '公司春节联欢晚会筹备通知\n\n为丰富员工文化生活，增进员工交流，公司计划举办2024年春节联欢晚会，现面向全体员工征集节目。\n\n一、征集时间\n即日起至2024年1月20日\n\n二、节目形式\n1. 歌唱类（独唱、合唱、对唱等）\n2. 舞蹈类（民族舞、现代舞、街舞等）\n3. 语言类（小品、相声、朗诵等）\n4. 其他形式（魔术、杂技、乐器演奏等）\n\n三、报名方式\n请将节目名称、表演者姓名、节目时长报送至工会办公室（或OA系统留言）。\n\n四、奖励设置\n所有参演节目均可获得精美礼品一份，优秀节目还将获得额外奖励。\n\n欢迎大家积极报名参与，展示你的才艺！'
    }
  ]
  
  noticeList.value = mockData
  pagination.total = mockData.length
}

const handleTabClick = () => {
  loadList()
}

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD') : '-'
}

const showAddDialog = () => {
  isEdit.value = false
  noticeForm.id = null
  noticeForm.title = ''
  noticeForm.level = 0
  noticeForm.isTop = false
  noticeForm.effectiveTime = null
  noticeForm.expireTime = null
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
  ElMessageBox.confirm('确定要删除该公告吗？', '提示', {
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
  ElMessageBox.confirm('确定要发布该公告吗？', '提示', {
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
.home-notice-container {
  .notice-stat-card {
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }
    
    .stat-content {
      display: flex;
      align-items: center;
      
      .stat-icon {
        width: 56px;
        height: 56px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 28px;
        color: #fff;
      }
      
      .stat-text {
        margin-left: 16px;
        
        .stat-value {
          font-size: 28px;
          font-weight: bold;
          color: #303133;
        }
        
        .stat-label {
          font-size: 14px;
          color: #909399;
          margin-top: 4px;
        }
      }
    }
    
    &.important .stat-icon {
      background: linear-gradient(135deg, #f56c6c 0%, #e6a23c 100%);
    }
    
    &.normal .stat-icon {
      background: linear-gradient(135deg, #409eff 0%, #667eea 100%);
    }
    
    &.active .stat-icon {
      background: linear-gradient(135deg, #67c23a 0%, #409eff 100%);
    }
  }
  
  .list-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
    }
    
    .notice-card {
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        .notice-title span {
          color: #409eff;
        }
      }
      
      .notice-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 12px;
        
        .notice-title {
          font-size: 16px;
          font-weight: 500;
          color: #303133;
          
          span {
            transition: color 0.3s;
          }
        }
        
        .notice-actions {
          margin-left: 20px;
        }
      }
      
      .notice-content {
        font-size: 14px;
        color: #606266;
        line-height: 1.6;
        margin-bottom: 16px;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
      }
      
      .notice-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;
        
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
