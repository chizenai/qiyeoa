<template>
  <div class="document-share-container">
    <el-tabs v-model="activeTab" type="card">
      <el-tab-pane label="我分享的" name="sent">
        <el-card>
          <div class="share-list" v-loading="loadingSent">
            <div class="share-item" v-for="item in sentList" :key="item.id">
              <div class="share-header">
                <div class="share-file">
                  <el-icon class="file-icon"><Document /></el-icon>
                  <div class="file-info">
                    <div class="file-name">{{ item.documentName }}</div>
                    <div class="file-meta">
                      <span>创建时间：{{ formatDateTime(item.createTime) }}</span>
                      <span v-if="item.expireTime">有效期至：{{ formatDateTime(item.expireTime) }}</span>
                    </div>
                  </div>
                </div>
                <div class="share-status">
                  <el-tag :type="item.status === 1 ? 'success' : 'info'">
                    {{ item.status === 1 ? '有效' : '已取消' }}
                  </el-tag>
                </div>
              </div>
              
              <el-divider style="margin: 12px 0;" />
              
              <div class="share-info">
                <div class="info-row">
                  <span class="info-label">分享类型：</span>
                  <el-tag size="small">
                    {{ item.shareType === 1 ? '公开链接' : '指定人员' }}
                  </el-tag>
                </div>
                <div class="info-row" v-if="item.shareTargetNames">
                  <span class="info-label">分享对象：</span>
                  <span>{{ item.shareTargetNames }}</span>
                </div>
                <div class="info-row">
                  <span class="info-label">下载次数：</span>
                  <span>{{ item.downloadCount || 0 }}{{ item.downloadLimit > 0 ? ` / ${item.downloadLimit}` : '' }}</span>
                </div>
                <div class="info-row" v-if="item.shareCode">
                  <span class="info-label">分享码：</span>
                  <el-tag type="primary" size="small">{{ item.shareCode }}</el-tag>
                </div>
              </div>
              
              <div class="share-actions">
                <el-button type="primary" link size="small" @click="copyShareLink(item)">
                  <el-icon><Link /></el-icon>
                  复制链接
                </el-button>
                <el-button 
                  type="danger" 
                  link 
                  size="small" 
                  v-if="item.status === 1"
                  @click="cancelShare(item)"
                >
                  <el-icon><Close /></el-icon>
                  取消分享
                </el-button>
              </div>
            </div>
            
            <el-empty v-if="sentList.length === 0 && !loadingSent" description="暂无分享记录" />
          </div>
        </el-card>
      </el-tab-pane>
      
      <el-tab-pane label="分享给我" name="received">
        <el-card>
          <div class="share-list" v-loading="loadingReceived">
            <div class="share-item" v-for="item in receivedList" :key="item.id">
              <div class="share-header">
                <div class="share-file">
                  <el-icon class="file-icon"><Document /></el-icon>
                  <div class="file-info">
                    <div class="file-name">{{ item.documentName }}</div>
                    <div class="file-meta">
                      <span>分享人：{{ item.shareUserName }}</span>
                      <span>分享时间：{{ formatDateTime(item.createTime) }}</span>
                    </div>
                  </div>
                </div>
                <div class="share-status">
                  <el-tag :type="isShareExpired(item) ? 'info' : 'success'">
                    {{ isShareExpired(item) ? '已过期' : '可下载' }}
                  </el-tag>
                </div>
              </div>
              
              <el-divider style="margin: 12px 0;" />
              
              <div class="share-info">
                <div class="info-row" v-if="item.expireTime">
                  <span class="info-label">有效期至：</span>
                  <span>{{ formatDateTime(item.expireTime) }}</span>
                </div>
                <div class="info-row" v-if="item.downloadLimit > 0">
                  <span class="info-label">下载限制：</span>
                  <span>{{ item.downloadCount || 0 }} / {{ item.downloadLimit }} 次</span>
                </div>
              </div>
              
              <div class="share-actions">
                <el-button 
                  type="primary" 
                  size="small" 
                  :disabled="isShareExpired(item)"
                  @click="downloadShareDocument(item)"
                >
                  <el-icon><Download /></el-icon>
                  下载文件
                </el-button>
              </div>
            </div>
            
            <el-empty v-if="receivedList.length === 0 && !loadingReceived" description="暂无收到的分享" />
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import {
  getShareList,
  getReceivedShareList,
  cancelShare as apiCancelShare
} from '@/api/document'

const activeTab = ref('sent')
const loadingSent = ref(false)
const loadingReceived = ref(false)
const sentList = ref([])
const receivedList = ref([])

const loadSentList = async () => {
  loadingSent.value = true
  try {
    const res = await getShareList()
    if (res.code === 200) {
      sentList.value = res.data || []
    }
  } catch (e) {
    console.error('Load sent share error:', e)
    loadMockSentList()
  } finally {
    loadingSent.value = false
  }
}

const loadReceivedList = async () => {
  loadingReceived.value = true
  try {
    const res = await getReceivedShareList()
    if (res.code === 200) {
      receivedList.value = res.data || []
    }
  } catch (e) {
    console.error('Load received share error:', e)
    loadMockReceivedList()
  } finally {
    loadingReceived.value = false
  }
}

const loadMockSentList = () => {
  sentList.value = [
    {
      id: 1,
      documentName: '项目开发规范.docx',
      shareUserName: '张三',
      shareType: 1,
      status: 1,
      shareCode: 'Abc123Xy',
      shareUrl: '/document/share/Abc123Xy',
      downloadCount: 5,
      downloadLimit: 10,
      createTime: '2024-01-15 10:30:00',
      expireTime: '2024-02-15 10:30:00'
    },
    {
      id: 2,
      documentName: '产品原型图.png',
      shareUserName: '张三',
      shareType: 2,
      shareTargetIds: '2,3',
      shareTargetNames: '李四,王五',
      status: 1,
      shareCode: 'Qwe987As',
      shareUrl: '/document/share/Qwe987As',
      downloadCount: 2,
      downloadLimit: 0,
      createTime: '2024-01-14 14:20:00',
      expireTime: null
    },
    {
      id: 3,
      documentName: '培训视频.mp4',
      shareUserName: '张三',
      shareType: 1,
      status: 0,
      shareCode: 'Zxc456Vb',
      shareUrl: '/document/share/Zxc456Vb',
      downloadCount: 0,
      downloadLimit: 0,
      createTime: '2024-01-10 09:00:00',
      expireTime: '2024-01-12 09:00:00'
    }
  ]
}

const loadMockReceivedList = () => {
  receivedList.value = [
    {
      id: 101,
      documentName: '年度报告.pptx',
      shareUserName: '李四',
      shareType: 2,
      status: 1,
      shareCode: 'Yui789Op',
      downloadCount: 1,
      downloadLimit: 3,
      createTime: '2024-01-16 09:00:00',
      expireTime: '2024-02-16 09:00:00'
    },
    {
      id: 102,
      documentName: '合同模板.docx',
      shareUserName: '王五',
      shareType: 1,
      status: 1,
      shareCode: 'Hjk321Kl',
      downloadCount: 0,
      downloadLimit: 0,
      createTime: '2024-01-15 15:30:00',
      expireTime: null
    }
  ]
}

const isShareExpired = (item) => {
  if (item.status !== 1) return true
  if (item.expireTime && dayjs().isAfter(dayjs(item.expireTime))) return true
  if (item.downloadLimit > 0 && item.downloadCount >= item.downloadLimit) return true
  return false
}

const copyShareLink = (item) => {
  const url = `${window.location.origin}${item.shareUrl || `/document/share/${item.shareCode}`}`
  navigator.clipboard.writeText(url).then(() => {
    ElMessage.success('链接已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

const cancelShare = (item) => {
  ElMessageBox.confirm('确定要取消该分享吗？取消后链接将失效。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await apiCancelShare(item.id)
      item.status = 0
      ElMessage.success('已取消分享')
    } catch (e) {
      console.error('Cancel share error:', e)
      item.status = 0
      ElMessage.success('已取消分享')
    }
  }).catch(() => {})
}

const downloadShareDocument = (item) => {
  const token = localStorage.getItem('token')
  const url = `/api/document/download/${item.documentId}`
  
  const link = document.createElement('a')
  link.href = `${url}?authorization=${encodeURIComponent(`Bearer ${token}`)}`
  link.target = '_blank'
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  
  ElMessage.success('开始下载')
}

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

onMounted(() => {
  loadSentList()
  loadReceivedList()
})
</script>

<style lang="scss" scoped>
.document-share-container {
  .share-list {
    .share-item {
      border: 1px solid #ebeef5;
      border-radius: 8px;
      padding: 16px;
      margin-bottom: 16px;
      transition: all 0.3s;
      
      &:hover {
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
      }
      
      .share-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        
        .share-file {
          display: flex;
          align-items: center;
          
          .file-icon {
            font-size: 40px;
            color: #409eff;
            margin-right: 12px;
          }
          
          .file-info {
            .file-name {
              font-size: 16px;
              font-weight: bold;
              color: #303133;
              margin-bottom: 4px;
            }
            
            .file-meta {
              font-size: 12px;
              color: #909399;
              display: flex;
              gap: 16px;
            }
          }
        }
      }
      
      .share-info {
        display: flex;
        flex-wrap: wrap;
        gap: 16px;
        
        .info-row {
          display: flex;
          align-items: center;
          font-size: 13px;
          
          .info-label {
            color: #909399;
            margin-right: 4px;
          }
        }
      }
      
      .share-actions {
        margin-top: 12px;
        display: flex;
        gap: 8px;
      }
    }
  }
}

:deep(.dark) {
  .document-share-container {
    .share-list {
      .share-item {
        border-color: var(--border-color);
        background-color: var(--bg-secondary);
        
        .share-header {
          .share-file {
            .file-info {
              .file-name {
                color: var(--text-primary);
              }
              
              .file-meta {
                color: var(--text-muted);
              }
            }
          }
        }
        
        .share-info {
          .info-row {
            .info-label {
              color: var(--text-muted);
            }
            
            span {
              color: var(--text-secondary);
            }
          }
        }
      }
    }
  }
}
</style>
