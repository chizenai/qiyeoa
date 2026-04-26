<template>
  <div class="punch-container">
    <el-card class="punch-card">
      <template #header>
        <div class="card-header">
          <span>今日打卡</span>
          <span class="date-text">{{ currentDate }}</span>
        </div>
      </template>
      
      <div class="punch-status">
        <div class="status-item" :class="{ active: morningPunched, late: isLate }">
          <div class="status-icon">
            <el-icon :size="40"><Sunrise /></el-icon>
          </div>
          <div class="status-text">
            <div class="type">上班打卡</div>
            <div class="time" v-if="morningPunch">
              {{ formatTime(morningPunch.punchTime) }}
            </div>
            <div class="time" v-else>--:--</div>
            <div class="status" v-if="morningPunch">
              <el-tag :type="morningPunch.status === 1 ? 'success' : 'warning'" size="small">
                {{ morningPunch.status === 1 ? '正常' : morningPunch.status === 2 ? '迟到' : '早退' }}
              </el-tag>
            </div>
            <div class="status" v-else>
              <el-tag type="info" size="small">未打卡</el-tag>
            </div>
          </div>
        </div>
        
        <div class="divider"></div>
        
        <div class="status-item" :class="{ active: eveningPunched, early: isEarly }">
          <div class="status-icon">
            <el-icon :size="40"><Sunset /></el-icon>
          </div>
          <div class="status-text">
            <div class="type">下班打卡</div>
            <div class="time" v-if="eveningPunch">
              {{ formatTime(eveningPunch.punchTime) }}
            </div>
            <div class="time" v-else>--:--</div>
            <div class="status" v-if="eveningPunch">
              <el-tag :type="eveningPunch.status === 1 ? 'success' : 'warning'" size="small">
                {{ eveningPunch.status === 1 ? '正常' : eveningPunch.status === 2 ? '迟到' : '早退' }}
              </el-tag>
            </div>
            <div class="status" v-else>
              <el-tag type="info" size="small">未打卡</el-tag>
            </div>
          </div>
        </div>
      </div>
      
      <div class="punch-buttons">
        <el-button 
          type="primary" 
          size="large" 
          :loading="punching"
          :disabled="morningPunched"
          @click="handlePunch(1)"
          style="width: 140px; height: 50px; font-size: 18px;"
        >
          上班打卡
        </el-button>
        <el-button 
          type="success" 
          size="large" 
          :loading="punching"
          :disabled="eveningPunched"
          @click="handlePunch(2)"
          style="width: 140px; height: 50px; font-size: 18px;"
        >
          下班打卡
        </el-button>
      </div>
      
      <div class="location-info" v-if="location">
        <el-icon><Location /></el-icon>
        <span>打卡位置：{{ location }}</span>
      </div>
    </el-card>
    
    <el-card class="record-card">
      <template #header>
        <div class="card-header">
          <span>打卡记录</span>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 280px;"
            @change="loadRecords"
          />
        </div>
      </template>
      
      <el-table :data="records" style="width: 100%">
        <el-table-column prop="punchDate" label="日期" width="120">
          <template #default="{ row }">
            {{ formatDate(row.punchDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="punchTime" label="打卡时间" width="120">
          <template #default="{ row }">
            {{ formatTime(row.punchTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="punchType" label="类型" width="100">
          <template #default="{ row }">
            {{ row.punchType === 1 ? '上班' : '下班' }}
          </template>
        </el-table-column>
        <el-table-column prop="locationType" label="打卡方式" width="100">
          <template #default="{ row }">
            {{ row.locationType === 1 ? '网页打卡' : '定位打卡' }}
          </template>
        </el-table-column>
        <el-table-column prop="address" label="打卡地址" min-width="200">
          <template #default="{ row }">
            {{ row.address || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'warning' : 'danger'" size="small">
              {{ row.status === 1 ? '正常' : row.status === 2 ? '迟到' : '早退' }}
            </el-tag>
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
          @size-change="loadRecords"
          @current-change="loadRecords"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { punch, getTodayStatus, getMyRecord } from '@/api/attendance'

const currentDate = ref(dayjs().format('YYYY年MM月DD日 dddd'))
const morningPunch = ref(null)
const eveningPunch = ref(null)
const morningPunched = ref(false)
const eveningPunched = ref(false)
const punching = ref(false)
const location = ref('')
const dateRange = ref([])
const records = ref([])
const isLate = ref(false)
const isEarly = ref(false)

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const loadTodayStatus = async () => {
  try {
    const res = await getTodayStatus()
    if (res.code === 200) {
      morningPunch.value = res.data.morningPunch
      eveningPunch.value = res.data.eveningPunch
      morningPunched.value = res.data.morningPunched
      eveningPunched.value = res.data.eveningPunched
      
      if (morningPunch.value && morningPunch.value.status === 2) {
        isLate.value = true
      }
      if (eveningPunch.value && eveningPunch.value.status === 3) {
        isEarly.value = true
      }
    }
  } catch (e) {
    console.error('Load status error:', e)
  }
}

const loadRecords = async () => {
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dayjs(dateRange.value[0]).format('YYYY-MM-DD')
      params.endDate = dayjs(dateRange.value[1]).format('YYYY-MM-DD')
    }
    
    const res = await getMyRecord(params)
    if (res.code === 200) {
      records.value = res.data.records
      pagination.total = res.data.total
    }
  } catch (e) {
    console.error('Load records error:', e)
  }
}

const handlePunch = async (type) => {
  punching.value = true
  try {
    const data = {
      punchType: type,
      locationType: 1
    }
    
    if (navigator.geolocation) {
      try {
        const position = await new Promise((resolve, reject) => {
          navigator.geolocation.getCurrentPosition(resolve, reject, { timeout: 5000 })
        })
        data.longitude = position.coords.longitude
        data.latitude = position.coords.latitude
        data.locationType = 2
        location.value = `经度: ${position.coords.longitude.toFixed(6)}, 纬度: ${position.coords.latitude.toFixed(6)}`
      } catch (e) {
        console.log('获取定位失败，使用网页打卡')
      }
    }
    
    const res = await punch(data)
    if (res.code === 200) {
      ElMessage.success(type === 1 ? '上班打卡成功' : '下班打卡成功')
      await loadTodayStatus()
      await loadRecords()
    }
  } catch (e) {
    console.error('Punch error:', e)
  } finally {
    punching.value = false
  }
}

const formatDate = (date) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD')
}

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).format('HH:mm:ss')
}

onMounted(() => {
  loadTodayStatus()
  loadRecords()
})
</script>

<style lang="scss" scoped>
.punch-container {
  .punch-card {
    margin-bottom: 20px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
      
      .date-text {
        font-weight: normal;
        color: #909399;
        font-size: 14px;
      }
    }
  }
  
  .punch-status {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 40px 0;
    
    .status-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 20px 40px;
      border-radius: 8px;
      transition: all 0.3s;
      
      &.active {
        background-color: #f0f9eb;
      }
      
      &.late .status-icon {
        color: #e6a23c;
      }
      
      &.early .status-icon {
        color: #f56c6c;
      }
      
      .status-icon {
        color: #409eff;
        margin-bottom: 16px;
      }
      
      .status-text {
        text-align: center;
        
        .type {
          font-size: 16px;
          font-weight: bold;
          color: #303133;
          margin-bottom: 8px;
        }
        
        .time {
          font-size: 28px;
          font-weight: bold;
          color: #409eff;
          margin-bottom: 8px;
        }
      }
    }
    
    .divider {
      width: 1px;
      height: 120px;
      background-color: #ebeef5;
      margin: 0 40px;
    }
  }
  
  .punch-buttons {
    display: flex;
    justify-content: center;
    gap: 40px;
    margin-top: 20px;
  }
  
  .location-info {
    text-align: center;
    margin-top: 20px;
    padding: 10px;
    background-color: #f4f4f5;
    border-radius: 4px;
    font-size: 13px;
    color: #909399;
    
    .el-icon {
      margin-right: 4px;
    }
  }
  
  .record-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
    }
  }
}
</style>
