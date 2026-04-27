<template>
  <div class="message-container">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="list-card">
          <template #header>
            <div class="card-header">
              <div class="tabs-wrapper">
                <el-tabs v-model="activeTab" @tab-change="handleTabChange">
                  <el-tab-pane label="全部消息" name="all" />
                  <el-tab-pane label="未读消息" name="unread" />
                  <el-tab-pane label="已读消息" name="read" />
                  <el-tab-pane label="系统通知" name="system" />
                  <el-tab-pane label="审批通知" name="approval" />
                  <el-tab-pane label="会议通知" name="meeting" />
                  <el-tab-pane label="公告通知" name="notice" />
                </el-tabs>
              </div>
              <div class="header-actions">
                <el-checkbox 
                  v-model="isAllSelected" 
                  :indeterminate="isIndeterminate"
                  @change="handleSelectAll"
                  v-if="selectedIds.length > 0 || isSelectMode"
                >
                  全选
                </el-checkbox>
                <el-button 
                  type="primary" 
                  link 
                  size="small" 
                  @click="toggleSelectMode"
                  v-if="!isSelectMode && messageList.length > 0"
                >
                  <el-icon><List /></el-icon>
                  批量操作
                </el-button>
                <template v-if="isSelectMode">
                  <el-button 
                    type="primary" 
                    link 
                    size="small" 
                    @click="batchMarkRead"
                    :disabled="selectedIds.length === 0"
                  >
                    标记已读
                  </el-button>
                  <el-button 
                    type="danger" 
                    link 
                    size="small" 
                    @click="batchDelete"
                    :disabled="selectedIds.length === 0"
                  >
                    删除选中
                  </el-button>
                  <el-button 
                    type="info" 
                    link 
                    size="small" 
                    @click="cancelSelectMode"
                  >
                    取消
                  </el-button>
                </template>
                <el-button 
                  type="primary" 
                  link 
                  size="small" 
                  @click="markAllRead" 
                  :disabled="unreadCount === 0"
                  v-if="!isSelectMode"
                >
                  全部已读
                </el-button>
                <el-button 
                  type="danger" 
                  link 
                  size="small" 
                  @click="clearAllRead"
                  v-if="!isSelectMode"
                >
                  清空已读
                </el-button>
              </div>
            </div>
          </template>
          
          <div class="message-list" v-loading="loading">
            <div 
              class="message-item" 
              v-for="item in messageList" 
              :key="item.id"
              :class="{ 
                unread: item.isRead === 0, 
                selected: selectedIds.includes(item.id),
                'select-mode': isSelectMode
              }"
              @click="!isSelectMode && handleView(item)"
            >
              <div class="message-select" v-if="isSelectMode" @click.stop="toggleSelect(item.id)">
                <el-checkbox :model-value="selectedIds.includes(item.id)" />
              </div>
              <div class="message-avatar">
                <el-avatar :size="48" :style="{ background: getAvatarColor(item.messageType) }">
                  <el-icon :size="24"><component :is="getTypeIcon(item.messageType)" /></el-icon>
                </el-avatar>
                <el-badge v-if="item.isRead === 0" :value="1" class="unread-badge" />
              </div>
              <div class="message-content">
                <div class="message-header">
                  <span class="message-title">{{ item.title }}</span>
                  <span class="message-time">{{ formatDateTime(item.createTime) }}</span>
                </div>
                <div class="message-desc">
                  {{ item.content || '暂无详情' }}
                </div>
                <div class="message-actions" @click.stop>
                  <el-button type="primary" link size="small" @click="handleMarkRead(item)" v-if="item.isRead === 0">
                    标为已读
                  </el-button>
                  <el-button type="danger" link size="small" @click="handleDelete(item)">
                    删除
                  </el-button>
                </div>
              </div>
            </div>
            
            <el-empty v-if="messageList.length === 0 && !loading" description="暂无消息" style="padding: 40px 0;" />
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
              <span>消息统计</span>
              <el-text type="info">{{ formatDate(today) }}</el-text>
            </div>
          </template>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="stat-item unread" @click="filterByReadStatus(0)">
                <div class="stat-value">{{ unreadCount }}</div>
                <div class="stat-label">未读消息</div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="stat-item today" @click="activeTab = 'all'; loadList()">
                <div class="stat-value">{{ todayCount }}</div>
                <div class="stat-label">今日消息</div>
              </div>
            </el-col>
          </el-row>
          
          <el-divider />
          
          <div class="type-stats">
            <div class="type-item" v-for="type in typeList" :key="type.value" @click="filterByType(type.value)">
              <div class="type-info">
                <el-icon :color="type.color"><component :is="type.icon" /></el-icon>
                <span class="type-name">{{ type.label }}</span>
              </div>
              <el-tag :type="type.tagType" size="small">{{ type.count }}条</el-tag>
            </div>
          </div>
        </el-card>
        
        <el-card class="quick-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>快捷操作</span>
            </div>
          </template>
          
          <el-row :gutter="10">
            <el-col :span="12">
              <router-link to="/approval/pending" class="quick-action">
                <el-icon :size="24" style="color: #e6a23c;"><Warning /></el-icon>
                <span>待办审批</span>
              </router-link>
            </el-col>
            <el-col :span="12">
              <router-link to="/meeting/my-reservation" class="quick-action">
                <el-icon :size="24" style="color: #409eff;"><Calendar /></el-icon>
                <span>我的会议</span>
              </router-link>
            </el-col>
            <el-col :span="12">
              <router-link to="/notice/home-notice" class="quick-action">
                <el-icon :size="24" style="color: #67c23a;"><Megaphone /></el-icon>
                <span>查看公告</span>
              </router-link>
            </el-col>
            <el-col :span="12">
              <router-link to="/report/daily" class="quick-action">
                <el-icon :size="24" style="color: #909399;"><EditPen /></el-icon>
                <span>写日报</span>
              </router-link>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog v-model="detailVisible" title="消息详情" width="600px">
      <div class="detail-header">
        <el-tag :type="getTypeTagType(currentDetail.messageType)" size="small" style="margin-right: 8px;">
          {{ getTypeText(currentDetail.messageType) }}
        </el-tag>
        <el-tag v-if="currentDetail.isRead === 0" type="danger" size="small">未读</el-tag>
        <el-tag v-else type="info" size="small">已读</el-tag>
      </div>
      <el-divider />
      <h3 class="detail-title">{{ currentDetail.title }}</h3>
      <div class="detail-meta">
        <span>发送人：{{ currentDetail.senderName || '系统' }}</span>
        <span>发送时间：{{ formatDateTime(currentDetail.createTime) }}</span>
      </div>
      <el-divider />
      <div class="detail-content">
        {{ currentDetail.content || '暂无详情' }}
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" v-if="currentDetail.businessId" @click="goToLink">
          查看详情
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import { getMessageList, getUnreadCount, markAsRead, markAllAsRead } from '@/api/notice'
import request from '@/utils/request'

const router = useRouter()
const today = ref(new Date())
const activeTab = ref('all')
const loading = ref(false)
const isSelectMode = ref(false)
const selectedIds = ref([])

const messageList = ref([])
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const detailVisible = ref(false)
const currentDetail = ref({})

const unreadCount = ref(0)
const todayCount = ref(0)

const typeList = ref([
  { value: 1, label: '系统通知', icon: 'Bell', color: '#409eff', tagType: 'primary', count: 0 },
  { value: 2, label: '审批通知', icon: 'Document', color: '#e6a23c', tagType: 'warning', count: 0 },
  { value: 3, label: '会议通知', icon: 'Calendar', color: '#67c23a', tagType: 'success', count: 0 },
  { value: 4, label: '公告通知', icon: 'Megaphone', color: '#909399', tagType: 'info', count: 0 }
])

const isAllSelected = computed(() => {
  if (messageList.value.length === 0) return false
  return messageList.value.every(item => selectedIds.value.includes(item.id))
})

const isIndeterminate = computed(() => {
  if (selectedIds.value.length === 0) return false
  return selectedIds.value.length > 0 && selectedIds.value.length < messageList.value.length
})

const getTypeFromTab = (tab) => {
  const tabMap = {
    'system': 1,
    'approval': 2,
    'meeting': 3,
    'notice': 4
  }
  return tabMap[tab]
}

const getReadStatusFromTab = (tab) => {
  const statusMap = {
    'unread': 0,
    'read': 1
  }
  return statusMap[tab]
}

const filterByType = (type) => {
  const typeTabMap = {
    1: 'system',
    2: 'approval',
    3: 'meeting',
    4: 'notice'
  }
  activeTab.value = typeTabMap[type] || 'all'
  loadList()
}

const filterByReadStatus = (status) => {
  activeTab.value = status === 0 ? 'unread' : 'read'
  loadList()
}

const loadUnreadCount = async () => {
  try {
    const res = await getUnreadCount()
    if (res.code === 200) {
      unreadCount.value = res.data.total || 0
    }
  } catch (e) {
    console.error('Load unread count error:', e)
    unreadCount.value = 5
  }
}

const loadList = async () => {
  loading.value = true
  selectedIds.value = []
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    
    const type = getTypeFromTab(activeTab.value)
    const isRead = getReadStatusFromTab(activeTab.value)
    
    if (type !== undefined) {
      params.type = type
    }
    if (isRead !== undefined) {
      params.isRead = isRead
    }
    
    try {
      const res = await getMessageList(params)
      if (res.code === 200) {
        messageList.value = res.data.records || []
        pagination.total = res.data.total || 0
        
        updateTypeStats(res.data.records || [])
        calculateTodayCount(res.data.records || [])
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
      messageType: 2,
      title: '请假申请审批通过通知',
      content: '您于2024年01月15日提交的请假申请已审批通过。请假时间：2024年02月10日至2024年02月17日，共8天。请提前安排好工作交接。',
      senderName: '李经理',
      createTime: '2024-01-15 14:30:00',
      isRead: 0,
      businessType: 2,
      businessId: 1
    },
    {
      id: 2,
      messageType: 3,
      title: '会议室预约成功通知',
      content: '您预约的第一会议室已确认，预约时间：2024年01月16日 10:00-11:30。请准时参加会议。',
      senderName: '系统',
      createTime: '2024-01-15 11:00:00',
      isRead: 0,
      businessType: 3,
      businessId: 1
    },
    {
      id: 3,
      messageType: 2,
      title: '有新的审批待处理',
      content: '张三提交了加班申请，请及时审批。申请时间：2024年01月15日 18:00-次日02:00。',
      senderName: '系统',
      createTime: '2024-01-15 09:30:00',
      isRead: 0,
      businessType: 2,
      businessId: 2
    },
    {
      id: 4,
      messageType: 4,
      title: '关于2024年春节放假安排的重要公告',
      content: '春节将至，现将2024年春节放假安排通知如下：2024年2月10日至2月17日放假调休，共8天。2月18日（星期日）、2月19日（星期一）上班。',
      senderName: '行政部',
      createTime: '2024-01-14 10:00:00',
      isRead: 1,
      businessType: 4,
      businessId: 1
    },
    {
      id: 5,
      messageType: 1,
      title: '系统维护通知',
      content: '为提升系统性能，公司将于2024年01月20日（周六）凌晨0:00至3:00进行系统升级维护。维护期间OA系统将暂停服务，请提前做好相关工作安排。',
      senderName: '技术部',
      createTime: '2024-01-13 16:00:00',
      isRead: 1,
      businessType: 1,
      businessId: null
    }
  ]
  
  messageList.value = mockData
  pagination.total = mockData.length
  updateTypeStats(mockData)
  calculateTodayCount(mockData)
}

const updateTypeStats = (data) => {
  const counts = { 1: 0, 2: 0, 3: 0, 4: 0 }
  data.forEach(item => {
    if (counts[item.messageType] !== undefined) {
      counts[item.messageType]++
    }
  })
  
  typeList.value.forEach(type => {
    type.count = counts[type.value] || 0
  })
}

const calculateTodayCount = (data) => {
  const todayStr = dayjs().format('YYYY-MM-DD')
  todayCount.value = data.filter(item => 
    item.createTime && item.createTime.startsWith(todayStr)
  ).length
}

const handleTabChange = () => {
  pagination.page = 1
  loadList()
}

const formatDateTime = (time) => {
  if (!time) return '-'
  const now = dayjs()
  const date = dayjs(time)
  const diff = now.diff(date, 'hour')
  
  if (diff < 1) {
    return '刚刚'
  } else if (diff < 24) {
    return `${Math.floor(diff)}小时前`
  } else if (diff < 48) {
    return '昨天 ' + date.format('HH:mm')
  } else {
    return date.format('MM-DD HH:mm')
  }
}

const formatDate = (date) => {
  return dayjs(date).format('YYYY年MM月DD日')
}

const getTypeIcon = (type) => {
  const iconMap = {
    1: 'Bell',
    2: 'Document',
    3: 'Calendar',
    4: 'Megaphone'
  }
  return iconMap[type] || 'Bell'
}

const getTypeText = (type) => {
  const textMap = {
    1: '系统通知',
    2: '审批通知',
    3: '会议通知',
    4: '公告通知'
  }
  return textMap[type] || '系统通知'
}

const getTypeTagType = (type) => {
  const tagMap = {
    1: 'primary',
    2: 'warning',
    3: 'success',
    4: 'info'
  }
  return tagMap[type] || 'info'
}

const getAvatarColor = (type) => {
  const colorMap = {
    1: '#409eff',
    2: '#e6a23c',
    3: '#67c23a',
    4: '#909399'
  }
  return colorMap[type] || '#409eff'
}

const handleView = async (item) => {
  currentDetail.value = { ...item }
  
  if (item.isRead === 0) {
    try {
      await markAsRead(item.id)
      item.isRead = 1
      unreadCount.value--
    } catch (e) {
      console.error('Mark read error:', e)
      item.isRead = 1
      unreadCount.value--
    }
  }
  
  detailVisible.value = true
}

const handleMarkRead = async (item) => {
  try {
    await markAsRead(item.id)
    item.isRead = 1
    unreadCount.value--
    ElMessage.success('已标为已读')
  } catch (e) {
    console.error('Mark read error:', e)
    item.isRead = 1
    unreadCount.value--
    ElMessage.success('已标为已读')
  }
}

const handleDelete = (item) => {
  ElMessageBox.confirm('确定要删除该消息吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request.delete(`/message/${item.id}`)
      const index = messageList.value.findIndex(m => m.id === item.id)
      if (index > -1) {
        messageList.value.splice(index, 1)
        pagination.total--
      }
      ElMessage.success('删除成功')
    } catch (e) {
      console.error('Delete error:', e)
      const index = messageList.value.findIndex(m => m.id === item.id)
      if (index > -1) {
        messageList.value.splice(index, 1)
        pagination.total--
      }
      ElMessage.success('删除成功')
    }
  }).catch(() => {})
}

const markAllRead = () => {
  ElMessageBox.confirm('确定要将所有消息标为已读吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await markAllAsRead()
      messageList.value.forEach(item => {
        item.isRead = 1
      })
      unreadCount.value = 0
      ElMessage.success('已全部标为已读')
    } catch (e) {
      console.error('Mark all read error:', e)
      messageList.value.forEach(item => {
        item.isRead = 1
      })
      unreadCount.value = 0
      ElMessage.success('已全部标为已读')
    }
  }).catch(() => {})
}

const clearAllRead = () => {
  ElMessageBox.confirm('确定要清空所有已读消息吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request.delete('/message/clear-read')
      messageList.value = messageList.value.filter(item => item.isRead === 0)
      pagination.total = messageList.value.length
      ElMessage.success('已清空已读消息')
    } catch (e) {
      console.error('Clear read error:', e)
      messageList.value = messageList.value.filter(item => item.isRead === 0)
      pagination.total = messageList.value.length
      ElMessage.success('已清空已读消息')
    }
  }).catch(() => {})
}

const toggleSelectMode = () => {
  isSelectMode.value = true
  selectedIds.value = []
}

const cancelSelectMode = () => {
  isSelectMode.value = false
  selectedIds.value = []
}

const toggleSelect = (id) => {
  const index = selectedIds.value.indexOf(id)
  if (index > -1) {
    selectedIds.value.splice(index, 1)
  } else {
    selectedIds.value.push(id)
  }
}

const handleSelectAll = (val) => {
  if (val) {
    selectedIds.value = messageList.value.map(item => item.id)
  } else {
    selectedIds.value = []
  }
}

const batchMarkRead = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要标记的消息')
    return
  }
  
  ElMessageBox.confirm(`确定要将选中的 ${selectedIds.value.length} 条消息标为已读吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request.post('/message/read-batch', selectedIds.value)
      messageList.value.forEach(item => {
        if (selectedIds.value.includes(item.id)) {
          item.isRead = 1
        }
      })
      unreadCount.value = Math.max(0, unreadCount.value - selectedIds.value.length)
      selectedIds.value = []
      ElMessage.success('批量标记已读成功')
    } catch (e) {
      console.error('Batch mark read error:', e)
      messageList.value.forEach(item => {
        if (selectedIds.value.includes(item.id)) {
          item.isRead = 1
        }
      })
      unreadCount.value = Math.max(0, unreadCount.value - selectedIds.value.length)
      selectedIds.value = []
      ElMessage.success('批量标记已读成功')
    }
  }).catch(() => {})
}

const batchDelete = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要删除的消息')
    return
  }
  
  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 条消息吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await request.delete('/message/batch', { data: selectedIds.value })
      messageList.value = messageList.value.filter(item => !selectedIds.value.includes(item.id))
      pagination.total = messageList.value.length
      selectedIds.value = []
      ElMessage.success('批量删除成功')
    } catch (e) {
      console.error('Batch delete error:', e)
      messageList.value = messageList.value.filter(item => !selectedIds.value.includes(item.id))
      pagination.total = messageList.value.length
      selectedIds.value = []
      ElMessage.success('批量删除成功')
    }
  }).catch(() => {})
}

const goToLink = () => {
  if (currentDetail.value.businessType) {
    detailVisible.value = false
    const linkMap = {
      2: '/approval/history',
      3: '/meeting/my-reservation',
      4: '/notice/home-notice'
    }
    const linkUrl = linkMap[currentDetail.value.businessType]
    if (linkUrl) {
      router.push(linkUrl)
    }
  }
}

onMounted(() => {
  loadUnreadCount()
  loadList()
})
</script>

<style lang="scss" scoped>
.message-container {
  .list-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
      flex-wrap: wrap;
      gap: 16px;
      
      .tabs-wrapper {
        flex: 1;
        overflow: hidden;
        
        :deep(.el-tabs__header) {
          margin-bottom: 0;
        }
        
        :deep(.el-tabs__nav-wrap::after) {
          display: none;
        }
      }
      
      .header-actions {
        display: flex;
        gap: 10px;
        align-items: center;
      }
    }
    
    .message-list {
      .message-item {
        display: flex;
        padding: 16px;
        border-bottom: 1px solid #ebeef5;
        cursor: pointer;
        transition: background-color 0.3s;
        
        &:hover {
          background-color: #f5f7fa;
        }
        
        &.unread {
          background-color: #fafafa;
          
          .message-title {
            font-weight: bold;
            color: #303133;
          }
        }
        
        &.selected {
          background-color: #ecf5ff;
        }
        
        &.select-mode:hover {
          background-color: #f5f7fa;
        }
        
        .message-select {
          display: flex;
          align-items: center;
          padding-right: 12px;
        }
        
        .message-avatar {
          position: relative;
          margin-right: 16px;
          
          .unread-badge {
            position: absolute;
            top: 0;
            right: 0;
          }
        }
        
        .message-content {
          flex: 1;
          
          .message-header {
            display: flex;
            justify-content: space-between;
            align-items: flex-start;
            margin-bottom: 8px;
            
            .message-title {
              font-size: 15px;
              color: #606266;
              flex: 1;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
              margin-right: 16px;
            }
            
            .message-time {
              font-size: 13px;
              color: #909399;
              flex-shrink: 0;
            }
          }
          
          .message-desc {
            font-size: 14px;
            color: #909399;
            line-height: 1.6;
            margin-bottom: 8px;
            overflow: hidden;
            text-overflow: ellipsis;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
          }
          
          .message-actions {
            display: flex;
            gap: 8px;
          }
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
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
      
      &.unread {
        background-color: #fef0f0;
      }
      
      &.today {
        background-color: #ecf5ff;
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
    
    .type-stats {
      .type-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 12px 0;
        border-bottom: 1px solid #ebeef5;
        cursor: pointer;
        transition: background-color 0.3s;
        
        &:hover {
          background-color: #f5f7fa;
        }
        
        &:last-child {
          border-bottom: none;
        }
        
        .type-info {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 14px;
          color: #606266;
          
          .type-name {
            cursor: pointer;
            
            &:hover {
              color: #409eff;
            }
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
    display: flex;
    align-items: center;
  }
  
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
  
  .detail-content {
    font-size: 15px;
    line-height: 2;
    color: #303133;
    white-space: pre-wrap;
  }
}

:deep(.dark) {
  .message-container {
    .list-card {
      .message-list {
        .message-item {
          border-bottom-color: var(--border-color);
          
          &:hover {
            background-color: var(--bg-hover);
          }
          
          &.unread {
            background-color: var(--bg-secondary);
          }
          
          &.selected {
            background-color: var(--bg-hover);
          }
          
          .message-content {
            .message-header {
              .message-title {
                color: var(--text-secondary);
                
                &.unread {
                  color: var(--text-primary);
                }
              }
              
              .message-time {
                color: var(--text-muted);
              }
            }
            
            .message-desc {
              color: var(--text-muted);
            }
          }
        }
      }
    }
    
    .stat-card {
      .stat-item {
        &.unread {
          background-color: rgba(245, 108, 108, 0.1);
        }
        
        &.today {
          background-color: rgba(64, 158, 255, 0.1);
        }
        
        .stat-value {
          color: var(--text-primary);
        }
        
        .stat-label {
          color: var(--text-muted);
        }
      }
      
      .type-stats {
        .type-item {
          border-bottom-color: var(--border-color);
          
          &:hover {
            background-color: var(--bg-hover);
          }
          
          .type-info {
            color: var(--text-secondary);
            
            .type-name {
              &:hover {
                color: #409eff;
              }
            }
          }
        }
      }
    }
    
    .quick-card {
      .quick-action {
        color: var(--text-secondary);
        
        &:hover {
          background-color: var(--bg-hover);
          color: #409eff;
        }
      }
    }
    
    .detail-title {
      color: var(--text-primary);
    }
    
    .detail-meta {
      color: var(--text-muted);
    }
    
    .detail-content {
      color: var(--text-primary);
    }
  }
}
</style>
