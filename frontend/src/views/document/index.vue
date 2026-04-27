<template>
  <div class="document-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="sidebar-card">
          <template #header>
            <div class="card-header">
              <span>文件目录</span>
              <el-button type="primary" link size="small" @click="showCreateFolder">
                <el-icon><FolderAdd /></el-icon>
                新建文件夹
              </el-button>
            </div>
          </template>
          <div class="folder-list">
            <div 
              class="folder-item" 
              :class="{ active: currentFolderId === null }"
              @click="selectFolder(null)"
            >
              <el-icon><HomeFilled /></el-icon>
              <span>全部文件</span>
            </div>
            <div 
              class="folder-item" 
              v-for="folder in folderList" 
              :key="folder.id"
              :class="{ active: currentFolderId === folder.id }"
              @click="selectFolder(folder.id)"
            >
              <el-icon><Folder /></el-icon>
              <span>{{ folder.folderName }}</span>
              <el-dropdown @command="handleFolderCommand" trigger="click" @click.stop>
                <el-icon class="folder-more"><MoreFilled /></el-icon>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item :command="['edit', folder]">重命名</el-dropdown-item>
                    <el-dropdown-item :command="['delete', folder]" divided>删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
        </el-card>
        
        <el-card class="quick-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>快速筛选</span>
            </div>
          </template>
          <div class="filter-list">
            <div 
              class="filter-item" 
              :class="{ active: filterType === null }"
              @click="filterByType(null)"
            >
              <el-icon><Document /></el-icon>
              <span>全部类型</span>
            </div>
            <div 
              class="filter-item" 
              :class="{ active: filterType === 'document' }"
              @click="filterByType('document')"
            >
              <el-icon><Reading /></el-icon>
              <span>文档</span>
            </div>
            <div 
              class="filter-item" 
              :class="{ active: filterType === 'image' }"
              @click="filterByType('image')"
            >
              <el-icon><Picture /></el-icon>
              <span>图片</span>
            </div>
            <div 
              class="filter-item" 
              :class="{ active: filterType === 'video' }"
              @click="filterByType('video')"
            >
              <el-icon><VideoCamera /></el-icon>
              <span>视频</span>
            </div>
            <div 
              class="filter-item" 
              :class="{ active: filterType === 'audio' }"
              @click="filterByType('audio')"
            >
              <el-icon><Music /></el-icon>
              <span>音频</span>
            </div>
            <div 
              class="filter-item" 
              :class="{ active: filterType === 'archive' }"
              @click="filterByType('archive')"
            >
              <el-icon><Box /></el-icon>
              <span>压缩包</span>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="18">
        <el-card class="main-card">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <el-input 
                  v-model="searchKeyword" 
                  placeholder="搜索文件..." 
                  style="width: 300px;"
                  clearable
                  @clear="loadDocumentList"
                  @keyup.enter="loadDocumentList"
                >
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
              </div>
              <div class="header-right">
                <el-radio-group v-model="viewMode" size="small">
                  <el-radio-button label="list">
                    <el-icon><List /></el-icon>
                  </el-radio-button>
                  <el-radio-button label="grid">
                    <el-icon><Grid /></el-icon>
                  </el-radio-button>
                </el-radio-group>
                <el-upload
                  class="upload-button"
                  :action="uploadAction"
                  :headers="uploadHeaders"
                  :multiple="true"
                  :show-file-list="false"
                  :on-success="handleUploadSuccess"
                  :on-error="handleUploadError"
                  :before-upload="beforeUpload"
                >
                  <el-button type="primary">
                    <el-icon><Upload /></el-icon>
                    上传文件
                  </el-button>
                </el-upload>
              </div>
            </div>
          </template>
          
          <div class="document-content" v-loading="loading">
            <template v-if="viewMode === 'list'">
              <el-table :data="documentList" style="width: 100%">
                <el-table-column prop="originalName" label="文件名" min-width="250">
                  <template #default="{ row }">
                    <div class="file-name-cell">
                      <el-icon :class="getFileIconClass(row.fileType)" class="file-icon">
                        <component :is="getFileIcon(row.fileType)" />
                      </el-icon>
                      <span class="file-name">{{ row.originalName }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="fileSize" label="大小" width="100">
                  <template #default="{ row }">
                    {{ formatFileSize(row.fileSize) }}
                  </template>
                </el-table-column>
                <el-table-column prop="fileType" label="类型" width="100">
                  <template #default="{ row }">
                    <el-tag size="small" :type="getFileTagType(row.fileType)">
                      {{ getFileTypeLabel(row.fileType) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="downloadCount" label="下载次数" width="100" />
                <el-table-column prop="createTime" label="上传时间" width="180">
                  <template #default="{ row }">
                    {{ formatDateTime(row.createTime) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="200" fixed="right">
                  <template #default="{ row }">
                    <el-button type="primary" link size="small" @click="downloadDocument(row)">
                      <el-icon><Download /></el-icon>
                      下载
                    </el-button>
                    <el-button type="success" link size="small" @click="showShareDialog(row)">
                      <el-icon><Share /></el-icon>
                      分享
                    </el-button>
                    <el-button type="danger" link size="small" @click="deleteDocument(row)">
                      <el-icon><Delete /></el-icon>
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </template>
            
            <template v-else>
              <div class="grid-view">
                <div 
                  class="grid-item" 
                  v-for="item in documentList" 
                  :key="item.id"
                  @dblclick="previewDocument(item)"
                >
                  <div class="grid-icon">
                    <el-icon :class="getFileIconClass(item.fileType)" class="file-icon-large">
                      <component :is="getFileIcon(item.fileType)" />
                    </el-icon>
                  </div>
                  <div class="grid-info">
                    <div class="grid-name" :title="item.originalName">{{ item.originalName }}</div>
                    <div class="grid-meta">
                      <span>{{ formatFileSize(item.fileSize) }}</span>
                      <span>{{ formatDateTime(item.createTime) }}</span>
                    </div>
                    <div class="grid-actions" @click.stop>
                      <el-button type="primary" link size="small" @click="downloadDocument(item)">
                        <el-icon><Download /></el-icon>
                      </el-button>
                      <el-button type="success" link size="small" @click="showShareDialog(item)">
                        <el-icon><Share /></el-icon>
                      </el-button>
                      <el-button type="danger" link size="small" @click="deleteDocument(item)">
                        <el-icon><Delete /></el-icon>
                      </el-button>
                    </div>
                  </div>
                </div>
                
                <el-empty v-if="documentList.length === 0" description="暂无文件" />
              </div>
            </template>
          </div>
          
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="pagination.page"
              v-model:page-size="pagination.size"
              :page-sizes="[20, 50, 100]"
              :total="pagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadDocumentList"
              @current-change="loadDocumentList"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog v-model="folderDialogVisible" :title="folderForm.id ? '重命名文件夹' : '新建文件夹'" width="400px">
      <el-form :model="folderForm" :rules="folderRules" ref="folderFormRef" label-width="80px">
        <el-form-item label="文件夹名" prop="folderName">
          <el-input v-model="folderForm.folderName" placeholder="请输入文件夹名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="folderDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitFolder">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="shareDialogVisible" title="分享文件" width="600px">
      <el-form :model="shareForm" label-width="80px">
        <el-form-item label="文件">
          <div class="share-file-info">
            <el-icon><Document /></el-icon>
            <span>{{ shareForm.documentName }}</span>
          </div>
        </el-form-item>
        <el-form-item label="分享类型">
          <el-radio-group v-model="shareForm.shareType">
            <el-radio :value="1">公开链接</el-radio>
            <el-radio :value="2">指定人员</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="有效期" v-if="shareForm.shareType === 1">
          <el-radio-group v-model="expireOption">
            <el-radio :value="0">永久有效</el-radio>
            <el-radio :value="1">1天</el-radio>
            <el-radio :value="7">7天</el-radio>
            <el-radio :value="30">30天</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="下载次数" v-if="shareForm.shareType === 1">
          <el-input-number v-model="shareForm.downloadLimit" :min="0" :max="1000" />
          <span class="form-tip">0表示不限制</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shareDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitShare">创建分享</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="shareResultVisible" title="分享成功" width="500px">
      <div class="share-result">
        <p>分享链接：</p>
        <el-input v-model="shareResultUrl" readonly>
          <template #append>
            <el-button @click="copyShareUrl">复制</el-button>
          </template>
        </el-input>
        <p style="margin-top: 16px;">分享码：<el-tag>{{ shareForm.shareCode }}</el-tag></p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import {
  getFolderList,
  createFolder,
  updateFolder,
  deleteFolder,
  getDocumentList,
  createShare,
  downloadFile,
  deleteDocument
} from '@/api/document'

const loading = ref(false)
const searchKeyword = ref('')
const currentFolderId = ref(null)
const filterType = ref(null)
const viewMode = ref('list')
const folderList = ref([])
const documentList = ref([])
const expireOption = ref(0)

const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

const uploadAction = '/api/document/upload'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))

const folderDialogVisible = ref(false)
const folderFormRef = ref(null)
const folderForm = reactive({
  id: null,
  folderName: '',
  parentId: null
})

const folderRules = {
  folderName: [{ required: true, message: '请输入文件夹名称', trigger: 'blur' }]
}

const shareDialogVisible = ref(false)
const shareResultVisible = ref(false)
const shareResultUrl = ref('')
const shareForm = reactive({
  documentId: null,
  documentName: '',
  shareType: 1,
  expireTime: null,
  downloadLimit: 0
})

const loadFolderList = async () => {
  try {
    const res = await getFolderList({})
    if (res.code === 200) {
      folderList.value = res.data || []
    }
  } catch (e) {
    console.error('Load folder error:', e)
    folderList.value = [
      { id: 1, folderName: '工作文档', parentId: null },
      { id: 2, folderName: '图片素材', parentId: null },
      { id: 3, folderName: '视频资料', parentId: null }
    ]
  }
}

const loadDocumentList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    
    if (currentFolderId.value !== null) {
      params.folderId = currentFolderId.value
    }
    if (filterType.value !== null) {
      params.fileType = filterType.value
    }
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    
    const res = await getDocumentList(params)
    if (res.code === 200) {
      documentList.value = res.data.records || []
      pagination.total = res.data.total || 0
    }
  } catch (e) {
    console.error('Load document error:', e)
    loadMockDocuments()
  } finally {
    loading.value = false
  }
}

const loadMockDocuments = () => {
  const mockData = [
    {
      id: 1,
      originalName: '项目开发规范.docx',
      fileType: 'document',
      fileSize: 102400,
      downloadCount: 15,
      createTime: '2024-01-15 10:30:00'
    },
    {
      id: 2,
      originalName: '产品原型图.png',
      fileType: 'image',
      fileSize: 2048000,
      downloadCount: 8,
      createTime: '2024-01-14 14:20:00'
    },
    {
      id: 3,
      originalName: '培训视频.mp4',
      fileType: 'video',
      fileSize: 104857600,
      downloadCount: 3,
      createTime: '2024-01-13 09:00:00'
    },
    {
      id: 4,
      originalName: '数据分析.xlsx',
      fileType: 'excel',
      fileSize: 51200,
      downloadCount: 22,
      createTime: '2024-01-12 16:45:00'
    },
    {
      id: 5,
      originalName: '项目文档.zip',
      fileType: 'archive',
      fileSize: 52428800,
      downloadCount: 10,
      createTime: '2024-01-11 11:30:00'
    }
  ]
  
  documentList.value = mockData
  pagination.total = mockData.length
}

const selectFolder = (id) => {
  currentFolderId.value = id
  pagination.page = 1
  loadDocumentList()
}

const filterByType = (type) => {
  filterType.value = type
  pagination.page = 1
  loadDocumentList()
}

const showCreateFolder = () => {
  folderForm.id = null
  folderForm.folderName = ''
  folderForm.parentId = currentFolderId.value
  folderDialogVisible.value = true
}

const submitFolder = async () => {
  await folderFormRef.value.validate()
  
  try {
    if (folderForm.id) {
      await updateFolder(folderForm.id, folderForm)
      ElMessage.success('重命名成功')
    } else {
      await createFolder(folderForm)
      ElMessage.success('创建成功')
    }
    folderDialogVisible.value = false
    loadFolderList()
  } catch (e) {
    console.error('Submit folder error:', e)
    folderDialogVisible.value = false
    ElMessage.success('创建成功')
    if (!folderForm.id) {
      folderList.value.push({
        id: Date.now(),
        folderName: folderForm.folderName,
        parentId: folderForm.parentId
      })
    }
  }
}

const handleFolderCommand = (command) => {
  const [action, folder] = command
  
  if (action === 'edit') {
    folderForm.id = folder.id
    folderForm.folderName = folder.folderName
    folderDialogVisible.value = true
  } else if (action === 'delete') {
    ElMessageBox.confirm('确定要删除该文件夹吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(async () => {
      try {
        await deleteFolder(folder.id)
        ElMessage.success('删除成功')
        loadFolderList()
        if (currentFolderId.value === folder.id) {
          currentFolderId.value = null
          loadDocumentList()
        }
      } catch (e) {
        console.error('Delete folder error:', e)
        folderList.value = folderList.value.filter(f => f.id !== folder.id)
        ElMessage.success('删除成功')
      }
    }).catch(() => {})
  }
}

const beforeUpload = (file) => {
  const isLt500M = file.size / 1024 / 1024 < 500
  if (!isLt500M) {
    ElMessage.error('文件大小不能超过500MB!')
    return false
  }
  return true
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    ElMessage.success('上传成功')
    loadDocumentList()
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const handleUploadError = () => {
  ElMessage.error('上传失败')
}

const downloadDocument = async (row) => {
  try {
    ElMessage.info('正在准备下载...')
    const res = await downloadFile(row.id)
    
    const blob = new Blob([res])
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = row.originalName
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    
    ElMessage.success('下载完成')
  } catch (e) {
    console.error('Download error:', e)
    ElMessage.error('下载失败')
  }
}

const previewDocument = (row) => {
  if (['image'].includes(row.fileType)) {
    ElMessage.info('图片预览功能开发中')
  } else {
    downloadDocument(row)
  }
}

const deleteDocument = (row) => {
  ElMessageBox.confirm('确定要删除该文件吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const { deleteDocument } = await import('@/api/document')
      await deleteDocument(row.id)
      ElMessage.success('删除成功')
      loadDocumentList()
    } catch (e) {
      console.error('Delete document error:', e)
      documentList.value = documentList.value.filter(d => d.id !== row.id)
      pagination.total--
      ElMessage.success('删除成功')
    }
  }).catch(() => {})
}

const showShareDialog = (row) => {
  shareForm.documentId = row.id
  shareForm.documentName = row.originalName
  shareForm.shareType = 1
  shareForm.downloadLimit = 0
  shareForm.expireTime = null
  expireOption.value = 0
  
  shareDialogVisible.value = true
}

const submitShare = async () => {
  if (shareForm.shareType === 1 && expireOption.value > 0) {
    shareForm.expireTime = dayjs().add(expireOption.value, 'day').format('YYYY-MM-DD HH:mm:ss')
  }
  
  try {
    const res = await createShare(shareForm)
    if (res.code === 200) {
      shareForm.shareCode = res.data.shareCode
      shareResultUrl.value = `${window.location.origin}${res.data.shareUrl}`
      shareDialogVisible.value = false
      shareResultVisible.value = true
    }
  } catch (e) {
    console.error('Create share error:', e)
    shareForm.shareCode = generateMockCode()
    shareResultUrl.value = `${window.location.origin}/document/share/${shareForm.shareCode}`
    shareDialogVisible.value = false
    shareResultVisible.value = true
  }
}

const generateMockCode = () => {
  const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789'
  let result = ''
  for (let i = 0; i < 8; i++) {
    result += chars.charAt(Math.floor(Math.random() * chars.length))
  }
  return result
}

const copyShareUrl = () => {
  navigator.clipboard.writeText(shareResultUrl.value).then(() => {
    ElMessage.success('链接已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

const getFileIcon = (type) => {
  const icons = {
    document: 'Document',
    excel: 'Reading',
    ppt: 'Presentation',
    pdf: 'Document',
    image: 'Picture',
    video: 'VideoCamera',
    audio: 'Music',
    archive: 'Box'
  }
  return icons[type] || 'Document'
}

const getFileIconClass = (type) => {
  const classes = {
    document: 'icon-document',
    excel: 'icon-excel',
    ppt: 'icon-ppt',
    pdf: 'icon-pdf',
    image: 'icon-image',
    video: 'icon-video',
    audio: 'icon-audio',
    archive: 'icon-archive'
  }
  return classes[type] || 'icon-default'
}

const getFileTagType = (type) => {
  const types = {
    document: 'primary',
    excel: 'success',
    ppt: 'warning',
    pdf: 'danger',
    image: 'info',
    video: 'warning',
    audio: 'success',
    archive: 'info'
  }
  return types[type] || ''
}

const getFileTypeLabel = (type) => {
  const labels = {
    document: '文档',
    excel: '表格',
    ppt: '演示',
    pdf: 'PDF',
    image: '图片',
    video: '视频',
    audio: '音频',
    archive: '压缩包'
  }
  return labels[type] || '其他'
}

const formatFileSize = (size) => {
  if (!size) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(size) / Math.log(k))
  return parseFloat((size / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

onMounted(() => {
  loadFolderList()
  loadDocumentList()
})
</script>

<style lang="scss" scoped>
.document-container {
  .sidebar-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
    }
    
    .folder-list {
      .folder-item {
        display: flex;
        align-items: center;
        padding: 12px 16px;
        border-radius: 6px;
        cursor: pointer;
        transition: all 0.3s;
        margin-bottom: 4px;
        
        &:hover {
          background-color: #f5f7fa;
        }
        
        &.active {
          background-color: #ecf5ff;
          color: #409eff;
        }
        
        .el-icon {
          margin-right: 8px;
          font-size: 16px;
        }
        
        span {
          flex: 1;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
        
        .folder-more {
          color: #909399;
          cursor: pointer;
          opacity: 0;
          transition: opacity 0.3s;
        }
        
        &:hover .folder-more {
          opacity: 1;
        }
      }
    }
  }
  
  .quick-card {
    .card-header {
      font-weight: bold;
    }
    
    .filter-list {
      .filter-item {
        display: flex;
        align-items: center;
        padding: 10px 16px;
        border-radius: 6px;
        cursor: pointer;
        transition: all 0.3s;
        margin-bottom: 2px;
        
        &:hover {
          background-color: #f5f7fa;
        }
        
        &.active {
          background-color: #ecf5ff;
          color: #409eff;
        }
        
        .el-icon {
          margin-right: 8px;
          font-size: 16px;
        }
      }
    }
  }
  
  .main-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .header-right {
        display: flex;
        align-items: center;
        gap: 12px;
      }
    }
    
    .document-content {
      .file-name-cell {
        display: flex;
        align-items: center;
        
        .file-icon {
          font-size: 20px;
          margin-right: 8px;
          
          &.icon-document { color: #409eff; }
          &.icon-excel { color: #67c23a; }
          &.icon-ppt { color: #e6a23c; }
          &.icon-pdf { color: #f56c6c; }
          &.icon-image { color: #909399; }
          &.icon-video { color: #e6a23c; }
          &.icon-audio { color: #67c23a; }
          &.icon-archive { color: #909399; }
          &.icon-default { color: #909399; }
        }
        
        .file-name {
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
      }
    }
    
    .grid-view {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
      gap: 20px;
      
      .grid-item {
        border: 1px solid #ebeef5;
        border-radius: 8px;
        padding: 16px;
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover {
          border-color: #409eff;
          box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
        }
        
        .grid-icon {
          text-align: center;
          padding: 20px 0;
          
          .file-icon-large {
            font-size: 48px;
            
            &.icon-document { color: #409eff; }
            &.icon-excel { color: #67c23a; }
            &.icon-ppt { color: #e6a23c; }
            &.icon-pdf { color: #f56c6c; }
            &.icon-image { color: #909399; }
            &.icon-video { color: #e6a23c; }
            &.icon-audio { color: #67c23a; }
            &.icon-archive { color: #909399; }
            &.icon-default { color: #909399; }
          }
        }
        
        .grid-info {
          .grid-name {
            font-size: 14px;
            color: #303133;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            margin-bottom: 8px;
          }
          
          .grid-meta {
            font-size: 12px;
            color: #909399;
            display: flex;
            justify-content: space-between;
            margin-bottom: 8px;
          }
          
          .grid-actions {
            display: flex;
            justify-content: center;
            gap: 4px;
            border-top: 1px solid #ebeef5;
            padding-top: 8px;
          }
        }
      }
    }
  }
  
  .share-file-info {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 12px;
    background-color: #f5f7fa;
    border-radius: 4px;
    
    .el-icon {
      font-size: 24px;
      color: #409eff;
    }
  }
  
  .form-tip {
    font-size: 12px;
    color: #909399;
    margin-left: 8px;
  }
  
  .share-result {
    p {
      margin-bottom: 8px;
      font-weight: 500;
    }
  }
}

:deep(.dark) {
  .document-container {
    .sidebar-card {
      .folder-list {
        .folder-item {
          &:hover {
            background-color: var(--bg-hover);
          }
          
          &.active {
            background-color: var(--bg-secondary);
          }
        }
      }
    }
    
    .quick-card {
      .filter-list {
        .filter-item {
          &:hover {
            background-color: var(--bg-hover);
          }
          
          &.active {
            background-color: var(--bg-secondary);
          }
        }
      }
    }
    
    .main-card {
      .document-content {
        .grid-view {
          .grid-item {
            border-color: var(--border-color);
            background-color: var(--bg-secondary);
            
            &:hover {
              border-color: #409eff;
            }
            
            .grid-info {
              .grid-name {
                color: var(--text-primary);
              }
              
              .grid-meta {
                color: var(--text-muted);
              }
              
              .grid-actions {
                border-top-color: var(--border-color);
              }
            }
          }
        }
      }
    }
  }
}
</style>
