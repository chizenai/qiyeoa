<template>
  <div class="reservation-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="room-card">
          <template #header>
            <div class="card-header">
              <span>会议室列表</span>
              <el-button type="primary" size="small" @click="showAddRoomDialog" v-if="isAdmin">
                <el-icon><Plus /></el-icon>
                新增
              </el-button>
            </div>
          </template>
          
          <div class="room-list">
            <div 
              class="room-item" 
              v-for="room in roomList" 
              :key="room.id"
              :class="{ active: selectedRoom?.id === room.id }"
              @click="selectRoom(room)"
            >
              <div class="room-info">
                <div class="room-name">
                  <el-icon><OfficeBuilding /></el-icon>
                  {{ room.name }}
                </div>
                <div class="room-meta">
                  <span class="meta-item">
                    <el-icon><UserFilled /></el-icon>
                    {{ room.capacity }}人
                  </span>
                  <span class="meta-item">
                    <el-icon><Location /></el-icon>
                    {{ room.location }}
                  </span>
                </div>
                <div class="room-equipment">
                  <el-tag v-for="eq in room.equipment" :key="eq" size="small" type="info">
                    {{ eq }}
                  </el-tag>
                </div>
              </div>
              <div class="room-status">
                <el-tag :type="room.status === 1 ? 'success' : 'danger'" size="small">
                  {{ room.status === 1 ? '可用' : '维护中' }}
                </el-tag>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="16">
        <el-card class="calendar-card">
          <template #header>
            <div class="card-header">
              <span>预约日历</span>
              <div class="header-actions">
                <el-date-picker
                  v-model="selectedDate"
                  type="date"
                  placeholder="选择日期"
                  style="width: 150px;"
                  @change="loadSchedule"
                />
                <el-button type="primary" size="small" style="margin-left: 10px;" @click="showReservationDialog" :disabled="!selectedRoom || selectedRoom?.status !== 1">
                  <el-icon><Calendar /></el-icon>
                  预约会议室
                </el-button>
              </div>
            </div>
          </template>
          
          <el-empty v-if="!selectedRoom" description="请选择会议室" style="padding: 60px 0;" />
          
          <div v-else class="calendar-container">
            <div class="time-header">
              <div class="date-display">
                <el-icon><Calendar /></el-icon>
                {{ formatDate(selectedDate, 'YYYY年MM月DD日') }}
                <el-tag v-if="isToday" type="primary" size="small">今天</el-tag>
              </div>
            </div>
            
            <div class="timeline-container">
              <div class="time-axis">
                <div class="time-slot" v-for="hour in timeSlots" :key="hour">
                  <div class="time-label">{{ hour }}:00</div>
                </div>
              </div>
              
              <div class="schedule-container">
                <div class="schedule-background">
                  <div class="time-grid" v-for="hour in timeSlots" :key="hour">
                    <div class="grid-cell"></div>
                  </div>
                </div>
                
                <div class="schedule-events">
                  <div 
                    class="schedule-event" 
                    v-for="event in scheduleEvents" 
                    :key="event.id"
                    :style="getEventStyle(event)"
                    :class="getEventClass(event)"
                    @click="handleEventClick(event)"
                  >
                    <div class="event-title">{{ event.title }}</div>
                    <div class="event-time">{{ event.startTime }} - {{ event.endTime }}</div>
                    <div class="event-organizer">{{ event.organizer }}</div>
                  </div>
                </div>
              </div>
            </div>
            
            <div class="legend">
              <div class="legend-item">
                <div class="legend-color available"></div>
                <span>可用</span>
              </div>
              <div class="legend-item">
                <div class="legend-color reserved"></div>
                <span>已预约</span>
              </div>
              <div class="legend-item">
                <div class="legend-color my-reservation"></div>
                <span>我的预约</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog v-model="reservationVisible" title="预约会议室" width="600px">
      <el-form :model="reservationForm" :rules="reservationRules" ref="reservationRef" label-width="100px">
        <el-form-item label="会议室">
          <el-input v-model="selectedRoom.name" disabled>
            <template #prepend>
              <el-icon><OfficeBuilding /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="预约日期" prop="date">
              <el-date-picker
                v-model="reservationForm.date"
                type="date"
                placeholder="选择日期"
                style="width: 100%;"
                :disabled-date="disabledDate"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="参会人数" prop="attendeeCount">
              <el-input-number v-model="reservationForm.attendeeCount" :min="1" :max="selectedRoom?.capacity || 100" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-time-picker
                v-model="reservationForm.startTime"
                placeholder="选择开始时间"
                format="HH:mm"
                value-format="HH:mm"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-time-picker
                v-model="reservationForm.endTime"
                placeholder="选择结束时间"
                format="HH:mm"
                value-format="HH:mm"
                style="width: 100%;"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="会议主题" prop="title">
          <el-input v-model="reservationForm.title" placeholder="请输入会议主题" />
        </el-form-item>
        <el-form-item label="参会人员" prop="attendees">
          <el-select
            v-model="reservationForm.attendees"
            multiple
            filterable
            placeholder="请选择参会人员"
            style="width: 100%;"
          >
            <el-option
              v-for="user in userList"
              :key="user.id"
              :label="user.name"
              :value="user.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="会议说明" prop="description">
          <el-input
            v-model="reservationForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入会议说明（可选）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reservationVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReservation">提交预约</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="detailVisible" title="预约详情" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="会议室">{{ currentReservation.roomName }}</el-descriptions-item>
        <el-descriptions-item label="会议主题">{{ currentReservation.title }}</el-descriptions-item>
        <el-descriptions-item label="预约日期">{{ formatDate(currentReservation.date, 'YYYY年MM月DD日') }}</el-descriptions-item>
        <el-descriptions-item label="预约时间">{{ currentReservation.startTime }} - {{ currentReservation.endTime }}</el-descriptions-item>
        <el-descriptions-item label="参会人数">{{ currentReservation.attendeeCount }}人</el-descriptions-item>
        <el-descriptions-item label="预约人">{{ currentReservation.organizer }}</el-descriptions-item>
        <el-descriptions-item label="预约状态">
          <el-tag :type="currentReservation.status === 1 ? 'success' : currentReservation.status === 2 ? 'warning' : 'danger'" size="small">
            {{ currentReservation.status === 1 ? '已通过' : currentReservation.status === 2 ? '待审核' : '已取消' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="会议说明" v-if="currentReservation.description">
          {{ currentReservation.description }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="danger" @click="cancelReservation" v-if="currentReservation.status !== 3 && !isPast">
          取消预约
        </el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="addRoomVisible" title="新增会议室" width="600px">
      <el-form :model="roomForm" :rules="roomRules" ref="roomRef" label-width="100px">
        <el-form-item label="会议室名称" prop="name">
          <el-input v-model="roomForm.name" placeholder="请输入会议室名称" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="位置" prop="location">
              <el-input v-model="roomForm.location" placeholder="请输入位置" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="容纳人数" prop="capacity">
              <el-input-number v-model="roomForm.capacity" :min="1" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="设备" prop="equipment">
          <el-select
            v-model="roomForm.equipment"
            multiple
            placeholder="请选择设备"
            style="width: 100%;"
          >
            <el-option label="投影仪" :value="'投影仪'" />
            <el-option label="白板" :value="'白板'" />
            <el-option label="视频会议" :value="'视频会议'" />
            <el-option label="音响系统" :value="'音响系统'" />
            <el-option label="电视" :value="'电视'" />
            <el-option label="电话会议" :value="'电话会议'" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="roomForm.status">
            <el-radio :value="1">可用</el-radio>
            <el-radio :value="0">维护中</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addRoomVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRoom">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'

const isAdmin = ref(true)
const selectedRoom = ref(null)
const selectedDate = ref(new Date())
const timeSlots = ref([8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20])

const reservationVisible = ref(false)
const detailVisible = ref(false)
const addRoomVisible = ref(false)
const currentReservation = ref({})

const reservationRef = ref(null)
const roomRef = ref(null)

const isToday = computed(() => {
  return dayjs(selectedDate.value).isSame(dayjs(), 'day')
})

const isPast = computed(() => {
  return dayjs(selectedDate.value).isBefore(dayjs(), 'day')
})

const roomList = ref([
  {
    id: 1,
    name: '第一会议室',
    location: '3楼东侧',
    capacity: 20,
    equipment: ['投影仪', '白板', '视频会议'],
    status: 1
  },
  {
    id: 2,
    name: '第二会议室',
    location: '3楼西侧',
    capacity: 10,
    equipment: ['投影仪', '白板'],
    status: 1
  },
  {
    id: 3,
    name: '大会议室',
    location: '2楼南侧',
    capacity: 50,
    equipment: ['投影仪', '白板', '视频会议', '音响系统', '电视'],
    status: 1
  },
  {
    id: 4,
    name: '培训室',
    location: '1楼东侧',
    capacity: 30,
    equipment: ['投影仪', '白板', '音响系统'],
    status: 0
  }
])

const userList = ref([
  { id: 1, name: '张三' },
  { id: 2, name: '李四' },
  { id: 3, name: '王五' },
  { id: 4, name: '赵六' },
  { id: 5, name: '钱七' }
])

const scheduleEvents = ref([])

const reservationForm = reactive({
  date: null,
  startTime: '09:00',
  endTime: '10:00',
  title: '',
  attendees: [],
  attendeeCount: 1,
  description: ''
})

const reservationRules = {
  date: [{ required: true, message: '请选择预约日期', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  title: [{ required: true, message: '请输入会议主题', trigger: 'blur' }],
  attendeeCount: [{ required: true, message: '请输入参会人数', trigger: 'blur' }]
}

const roomForm = reactive({
  name: '',
  location: '',
  capacity: 10,
  equipment: [],
  status: 1
})

const roomRules = {
  name: [{ required: true, message: '请输入会议室名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入位置', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入容纳人数', trigger: 'blur' }]
}

const loadSchedule = () => {
  if (!selectedRoom.value) return
  
  const mockEvents = [
    {
      id: 1,
      title: '产品需求评审会议',
      startTime: '09:00',
      endTime: '10:30',
      organizer: '产品部',
      status: 1,
      isMine: false
    },
    {
      id: 2,
      title: '技术架构讨论会',
      startTime: '11:00',
      endTime: '12:00',
      organizer: '技术部',
      status: 1,
      isMine: true
    },
    {
      id: 3,
      title: '季度工作总结会议',
      startTime: '14:00',
      endTime: '16:00',
      organizer: '行政部',
      status: 2,
      isMine: false
    }
  ]
  
  scheduleEvents.value = mockEvents
}

const formatDate = (date, format) => {
  return dayjs(date).format(format)
}

const disabledDate = (time) => {
  return time.getTime() < dayjs().startOf('day').valueOf()
}

const selectRoom = (room) => {
  selectedRoom.value = room
  loadSchedule()
}

const showReservationDialog = () => {
  reservationForm.date = selectedDate.value
  reservationForm.startTime = '09:00'
  reservationForm.endTime = '10:00'
  reservationForm.title = ''
  reservationForm.attendees = []
  reservationForm.attendeeCount = 1
  reservationForm.description = ''
  reservationVisible.value = true
}

const showAddRoomDialog = () => {
  roomForm.name = ''
  roomForm.location = ''
  roomForm.capacity = 10
  roomForm.equipment = []
  roomForm.status = 1
  addRoomVisible.value = true
}

const getEventStyle = (event) => {
  const startHour = parseInt(event.startTime.split(':')[0])
  const startMinute = parseInt(event.startTime.split(':')[1])
  const endHour = parseInt(event.endTime.split(':')[0])
  const endMinute = parseInt(event.endTime.split(':')[1])
  
  const top = (startHour - 8) * 60 + startMinute
  const height = (endHour - startHour) * 60 + (endMinute - startMinute)
  
  return {
    top: top + 'px',
    height: height + 'px'
  }
}

const getEventClass = (event) => {
  return {
    'is-mine': event.isMine,
    'is-pending': event.status === 2
  }
}

const handleEventClick = (event) => {
  currentDetail.value = {
    ...event,
    roomName: selectedRoom.value.name,
    date: selectedDate.value,
    attendeeCount: 10,
    organizer: event.organizer,
    description: '会议讨论相关事宜'
  }
  detailVisible.value = true
}

const submitReservation = async () => {
  await reservationRef.value.validate()
  
  if (reservationForm.startTime >= reservationForm.endTime) {
    ElMessage.error('结束时间必须晚于开始时间')
    return
  }
  
  ElMessageBox.confirm('确定要提交预约吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('预约成功，请等待审核')
    reservationVisible.value = false
    loadSchedule()
  }).catch(() => {})
}

const cancelReservation = () => {
  ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    currentReservation.value.status = 3
    ElMessage.success('已取消预约')
    detailVisible.value = false
    loadSchedule()
  }).catch(() => {})
}

const submitRoom = async () => {
  await roomRef.value.validate()
  ElMessage.success('创建成功')
  addRoomVisible.value = false
}

onMounted(() => {
  loadSchedule()
})
</script>

<style lang="scss" scoped>
.reservation-container {
  .room-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
    }
    
    .room-list {
      .room-item {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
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
        
        &.active {
          border-color: #409eff;
          background-color: #ecf5ff;
        }
        
        &:last-child {
          margin-bottom: 0;
        }
        
        .room-info {
          .room-name {
            font-size: 15px;
            font-weight: 500;
            color: #303133;
            display: flex;
            align-items: center;
            gap: 6px;
            margin-bottom: 8px;
          }
          
          .room-meta {
            display: flex;
            gap: 16px;
            font-size: 13px;
            color: #606266;
            margin-bottom: 8px;
            
            .meta-item {
              display: flex;
              align-items: center;
              gap: 4px;
            }
          }
          
          .room-equipment {
            display: flex;
            flex-wrap: wrap;
            gap: 4px;
          }
        }
      }
    }
  }
  
  .calendar-card {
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
    
    .calendar-container {
      .time-header {
        .date-display {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 15px;
          color: #303133;
          padding: 12px 0;
          border-bottom: 1px solid #ebeef5;
          margin-bottom: 16px;
        }
      }
      
      .timeline-container {
        display: flex;
        position: relative;
        height: 780px;
        
        .time-axis {
          width: 60px;
          flex-shrink: 0;
          border-right: 1px solid #ebeef5;
          
          .time-slot {
            height: 60px;
            display: flex;
            align-items: flex-start;
            justify-content: flex-end;
            padding-right: 8px;
            font-size: 12px;
            color: #909399;
          }
        }
        
        .schedule-container {
          flex: 1;
          position: relative;
          
          .schedule-background {
            .time-grid {
              height: 60px;
              border-bottom: 1px solid #ebeef5;
              
              .grid-cell {
                height: 100%;
                background-color: #fafafa;
              }
            }
          }
          
          .schedule-events {
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            padding: 0 8px;
            
            .schedule-event {
              position: absolute;
              left: 8px;
              right: 8px;
              padding: 8px;
              border-radius: 4px;
              background-color: #d9ecff;
              border-left: 4px solid #409eff;
              cursor: pointer;
              transition: all 0.3s;
              overflow: hidden;
              
              &:hover {
                box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
              }
              
              &.is-mine {
                background-color: #f0f9eb;
                border-left-color: #67c23a;
              }
              
              &.is-pending {
                background-color: #fdf6ec;
                border-left-color: #e6a23c;
              }
              
              .event-title {
                font-size: 13px;
                font-weight: 500;
                color: #303133;
                margin-bottom: 4px;
              }
              
              .event-time {
                font-size: 12px;
                color: #606266;
                margin-bottom: 4px;
              }
              
              .event-organizer {
                font-size: 11px;
                color: #909399;
              }
            }
          }
        }
      }
      
      .legend {
        display: flex;
        gap: 24px;
        margin-top: 16px;
        padding-top: 16px;
        border-top: 1px solid #ebeef5;
        
        .legend-item {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 13px;
          color: #606266;
          
          .legend-color {
            width: 16px;
            height: 16px;
            border-radius: 2px;
            
            &.available {
              background-color: #fafafa;
              border: 1px solid #ebeef5;
            }
            
            &.reserved {
              background-color: #d9ecff;
              border-left: 4px solid #409eff;
            }
            
            &.my-reservation {
              background-color: #f0f9eb;
              border-left: 4px solid #67c23a;
            }
          }
        }
      }
    }
  }
}
</style>
