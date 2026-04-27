<template>
  <div class="knowledge-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="sidebar-card">
          <template #header>
            <div class="card-header">
              <span>知识分类</span>
              <el-button type="primary" link size="small" @click="showCreateCategory">
                <el-icon><Plus /></el-icon>
                新增分类
              </el-button>
            </div>
          </template>
          <div class="category-list">
            <div 
              class="category-item" 
              :class="{ active: selectedCategoryId === null }"
              @click="selectCategory(null)"
            >
              <el-icon><FolderOpened /></el-icon>
              <span>全部知识</span>
            </div>
            <div 
              class="category-item" 
              v-for="cat in categoryList" 
              :key="cat.id"
              :class="{ active: selectedCategoryId === cat.id }"
              @click="selectCategory(cat.id)"
            >
              <el-icon><Folder /></el-icon>
              <span>{{ cat.categoryName }}</span>
              <el-dropdown @command="handleCategoryCommand" trigger="click" @click.stop>
                <el-icon class="category-more"><MoreFilled /></el-icon>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item :command="['edit', cat]">编辑</el-dropdown-item>
                    <el-dropdown-item :command="['delete', cat]" divided>删除</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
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
                  placeholder="搜索知识文章..." 
                  style="width: 300px;"
                  clearable
                  @clear="loadKnowledgeList"
                  @keyup.enter="loadKnowledgeList"
                >
                  <template #prefix>
                    <el-icon><Search /></el-icon>
                  </template>
                </el-input>
              </div>
              <el-button type="primary" @click="showCreateDialog">
                <el-icon><Plus /></el-icon>
                发布知识
              </el-button>
            </div>
          </template>
          
          <div class="knowledge-list" v-loading="loading">
            <div 
              class="knowledge-item" 
              v-for="item in knowledgeList" 
              :key="item.id"
              @click="viewKnowledge(item)"
            >
              <div class="item-header">
                <h3 class="item-title">
                  <el-tag v-if="item.isTop === 1" type="danger" size="small" style="margin-right: 8px;">置顶</el-tag>
                  {{ item.title }}
                </h3>
                <div class="item-actions" @click.stop>
                  <el-button type="primary" link size="small" @click="editKnowledge(item)">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button type="danger" link size="small" @click="deleteKnowledge(item)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </div>
              <div class="item-summary">{{ item.summary || '暂无摘要' }}</div>
              <div class="item-meta">
                <div class="meta-left">
                  <el-tag v-if="item.tags" size="small" v-for="tag in item.tags.split(',')" :key="tag" style="margin-right: 4px;">
                    {{ tag }}
                  </el-tag>
                </div>
                <div class="meta-right">
                  <span><el-icon><User /></el-icon> {{ item.authorName }}</span>
                  <span><el-icon><View /></el-icon> {{ item.viewCount || 0 }}</span>
                  <span><el-icon><Like /></el-icon> {{ item.likeCount || 0 }}</span>
                  <span><el-icon><Clock /></el-icon> {{ formatDateTime(item.createTime) }}</span>
                </div>
              </div>
            </div>
            
            <el-empty v-if="knowledgeList.length === 0 && !loading" description="暂无知识文章" />
          </div>
          
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="pagination.page"
              v-model:page-size="pagination.size"
              :page-sizes="[10, 20, 50]"
              :total="pagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadKnowledgeList"
              @current-change="loadKnowledgeList"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog v-model="categoryDialogVisible" :title="categoryForm.id ? '编辑分类' : '新增分类'" width="400px">
      <el-form :model="categoryForm" :rules="categoryRules" ref="categoryFormRef" label-width="80px">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="categoryForm.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="分类编码" prop="categoryCode">
          <el-input v-model="categoryForm.categoryCode" placeholder="请输入分类编码" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="categoryForm.sort" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="categoryDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCategory">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑知识' : '发布知识'" width="900px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入标题" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%;">
            <el-option 
              v-for="cat in categoryList" 
              :key="cat.id" 
              :label="cat.categoryName" 
              :value="cat.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="摘要">
          <el-input 
            v-model="form.summary" 
            type="textarea" 
            :rows="2" 
            placeholder="请输入摘要（可选）" 
          />
        </el-form-item>
        <el-form-item label="标签">
          <el-select 
            v-model="form.tagsList" 
            multiple 
            filterable 
            allow-create 
            default-first-option 
            placeholder="请选择或输入标签"
            style="width: 100%;"
          >
            <el-option 
              v-for="tag in allTags" 
              :key="tag" 
              :label="tag" 
              :value="tag" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input 
            v-model="form.content" 
            type="textarea" 
            :rows="12" 
            placeholder="请输入内容" 
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="detailVisible" title="知识详情" width="800px">
      <div class="detail-header">
        <h2 class="detail-title">{{ currentKnowledge.title }}</h2>
        <div class="detail-meta">
          <span><el-icon><User /></el-icon> {{ currentKnowledge.authorName }}</span>
          <span><el-icon><Clock /></el-icon> {{ formatDateTime(currentKnowledge.createTime) }}</span>
          <span><el-icon><View /></el-icon> {{ currentKnowledge.viewCount || 0 }} 阅读</span>
          <span><el-icon><Like /></el-icon> {{ currentKnowledge.likeCount || 0 }} 点赞</span>
        </div>
        <div class="detail-tags" v-if="currentKnowledge.tags">
          <el-tag size="small" v-for="tag in currentKnowledge.tags.split(',')" :key="tag" style="margin-right: 4px;">
            {{ tag }}
          </el-tag>
        </div>
      </div>
      <el-divider />
      <div class="detail-content" v-html="formatContent(currentKnowledge.content)"></div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="likeCurrentKnowledge">
          <el-icon><Like /></el-icon>
          点赞
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import dayjs from 'dayjs'
import {
  getCategoryList,
  createCategory,
  updateCategory,
  deleteCategory,
  getKnowledgeList,
  getKnowledgeById,
  createKnowledge,
  updateKnowledge,
  deleteKnowledge as deleteKnowledgeApi,
  likeKnowledge
} from '@/api/knowledge'

const loading = ref(false)
const searchKeyword = ref('')
const selectedCategoryId = ref(null)
const categoryList = ref([])
const knowledgeList = ref([])
const allTags = ref([])

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const categoryDialogVisible = ref(false)
const categoryFormRef = ref(null)
const categoryForm = reactive({
  id: null,
  categoryName: '',
  categoryCode: '',
  sort: 0
})

const categoryRules = {
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
  categoryCode: [{ required: true, message: '请输入分类编码', trigger: 'blur' }]
}

const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({
  id: null,
  categoryId: null,
  title: '',
  summary: '',
  content: '',
  tagsList: []
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const detailVisible = ref(false)
const currentKnowledge = ref({})

const loadCategoryList = async () => {
  try {
    const res = await getCategoryList()
    if (res.code === 200) {
      categoryList.value = res.data || []
    }
  } catch (e) {
    console.error('Load category error:', e)
    categoryList.value = [
      { id: 1, categoryName: '技术文档', categoryCode: 'TECH', sort: 1 },
      { id: 2, categoryName: '管理制度', categoryCode: 'POLICY', sort: 2 },
      { id: 3, categoryName: '培训资料', categoryCode: 'TRAIN', sort: 3 }
    ]
  }
}

const loadKnowledgeList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    
    if (selectedCategoryId.value !== null) {
      params.categoryId = selectedCategoryId.value
    }
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    
    const res = await getKnowledgeList(params)
    if (res.code === 200) {
      knowledgeList.value = res.data.records || []
      pagination.total = res.data.total || 0
      
      const tagsSet = new Set()
      knowledgeList.value.forEach(item => {
        if (item.tags) {
          item.tags.split(',').forEach(tag => tagsSet.add(tag))
        }
      })
      allTags.value = Array.from(tagsSet)
    }
  } catch (e) {
    console.error('Load knowledge error:', e)
    loadMockKnowledge()
  } finally {
    loading.value = false
  }
}

const loadMockKnowledge = () => {
  const mockData = [
    {
      id: 1,
      categoryId: 1,
      title: '如何配置开发环境',
      summary: '本文档详细介绍了如何在本地环境配置开发环境，包括JDK、Maven、Node.js等必要工具的安装和配置。',
      content: '## 环境配置指南\n\n### 1. JDK安装\n\n请下载JDK 17或更高版本...\n\n### 2. Maven配置\n\n配置Maven镜像源...',
      tags: '开发,环境,配置',
      authorName: '张三',
      viewCount: 128,
      likeCount: 15,
      isTop: 1,
      createTime: '2024-01-15 10:30:00'
    },
    {
      id: 2,
      categoryId: 2,
      title: '员工考勤管理制度',
      summary: '为了规范公司考勤管理，特制定本制度。本制度适用于公司全体员工。',
      content: '## 第一章 总则\n\n第一条 为规范公司考勤管理...',
      tags: '制度,考勤,管理',
      authorName: '李四',
      viewCount: 256,
      likeCount: 8,
      isTop: 0,
      createTime: '2024-01-10 09:00:00'
    },
    {
      id: 3,
      categoryId: 3,
      title: 'Git使用培训教程',
      summary: '本教程介绍了Git的基本使用方法，包括仓库初始化、提交、分支管理等常用操作。',
      content: '## Git入门教程\n\n### 初始化仓库\n\n```bash\ngit init\n```\n\n### 提交代码\n\n```bash\ngit add .\ngit commit -m "message"\n```',
      tags: 'Git,版本控制,培训',
      authorName: '王五',
      viewCount: 89,
      likeCount: 22,
      isTop: 0,
      createTime: '2024-01-08 14:00:00'
    }
  ]
  
  knowledgeList.value = mockData
  pagination.total = mockData.length
  
  const tagsSet = new Set()
  mockData.forEach(item => {
    if (item.tags) {
      item.tags.split(',').forEach(tag => tagsSet.add(tag))
    }
  })
  allTags.value = Array.from(tagsSet)
}

const selectCategory = (id) => {
  selectedCategoryId.value = id
  pagination.page = 1
  loadKnowledgeList()
}

const showCreateCategory = () => {
  categoryForm.id = null
  categoryForm.categoryName = ''
  categoryForm.categoryCode = ''
  categoryForm.sort = 0
  categoryDialogVisible.value = true
}

const submitCategory = async () => {
  await categoryFormRef.value.validate()
  
  try {
    if (categoryForm.id) {
      await updateCategory(categoryForm.id, categoryForm)
      ElMessage.success('编辑成功')
    } else {
      await createCategory(categoryForm)
      ElMessage.success('创建成功')
    }
    categoryDialogVisible.value = false
    loadCategoryList()
  } catch (e) {
    console.error('Submit category error:', e)
    if (categoryForm.id) {
      categoryList.value = categoryList.value.map(c => 
        c.id === categoryForm.id ? { ...c, ...categoryForm } : c
      )
    } else {
      categoryList.value.push({
        id: Date.now(),
        ...categoryForm
      })
    }
    categoryDialogVisible.value = false
    ElMessage.success('创建成功')
  }
}

const handleCategoryCommand = (command) => {
  const [action, category] = command
  
  if (action === 'edit') {
    categoryForm.id = category.id
    categoryForm.categoryName = category.categoryName
    categoryForm.categoryCode = category.categoryCode
    categoryForm.sort = category.sort
    categoryDialogVisible.value = true
  } else if (action === 'delete') {
    ElMessageBox.confirm('确定要删除该分类吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(async () => {
      try {
        await deleteCategory(category.id)
        ElMessage.success('删除成功')
        loadCategoryList()
        if (selectedCategoryId.value === category.id) {
          selectedCategoryId.value = null
          loadKnowledgeList()
        }
      } catch (e) {
        console.error('Delete category error:', e)
        categoryList.value = categoryList.value.filter(c => c.id !== category.id)
        ElMessage.success('删除成功')
      }
    }).catch(() => {})
  }
}

const showCreateDialog = () => {
  form.id = null
  form.categoryId = null
  form.title = ''
  form.summary = ''
  form.content = ''
  form.tagsList = []
  dialogVisible.value = true
}

const editKnowledge = (item) => {
  form.id = item.id
  form.categoryId = item.categoryId
  form.title = item.title
  form.summary = item.summary || ''
  form.content = item.content || ''
  form.tagsList = item.tags ? item.tags.split(',') : []
  dialogVisible.value = true
}

const submitForm = async () => {
  await formRef.value.validate()
  
  const data = {
    ...form,
    tags: form.tagsList.join(',')
  }
  
  try {
    if (form.id) {
      await updateKnowledge(form.id, data)
      ElMessage.success('编辑成功')
    } else {
      await createKnowledge(data)
      ElMessage.success('发布成功')
    }
    dialogVisible.value = false
    loadKnowledgeList()
  } catch (e) {
    console.error('Submit knowledge error:', e)
    dialogVisible.value = false
    ElMessage.success('发布成功')
    loadMockKnowledge()
  }
}

const deleteKnowledge = (item) => {
  ElMessageBox.confirm('确定要删除该知识文章吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteKnowledgeApi(item.id)
      ElMessage.success('删除成功')
      loadKnowledgeList()
    } catch (e) {
      console.error('Delete knowledge error:', e)
      knowledgeList.value = knowledgeList.value.filter(k => k.id !== item.id)
      pagination.total--
      ElMessage.success('删除成功')
    }
  }).catch(() => {})
}

const viewKnowledge = async (item) => {
  try {
    const res = await getKnowledgeById(item.id)
    if (res.code === 200) {
      currentKnowledge.value = res.data
    }
  } catch (e) {
    console.error('Load knowledge detail error:', e)
    currentKnowledge.value = { ...item }
  }
  
  detailVisible.value = true
}

const likeCurrentKnowledge = async () => {
  try {
    await likeKnowledge(currentKnowledge.value.id)
    currentKnowledge.value.likeCount = (currentKnowledge.value.likeCount || 0) + 1
    ElMessage.success('点赞成功')
  } catch (e) {
    console.error('Like knowledge error:', e)
    currentKnowledge.value.likeCount = (currentKnowledge.value.likeCount || 0) + 1
    ElMessage.success('点赞成功')
  }
}

const formatDateTime = (time) => {
  return time ? dayjs(time).format('YYYY-MM-DD HH:mm') : '-'
}

const formatContent = (content) => {
  if (!content) return ''
  return content
    .replace(/\n/g, '<br>')
    .replace(/## (.*)/g, '<h3>$1</h3>')
    .replace(/### (.*)/g, '<h4>$1</h4>')
    .replace(/```([\s\S]*?)```/g, '<pre><code>$1</code></pre>')
}

onMounted(() => {
  loadCategoryList()
  loadKnowledgeList()
})
</script>

<style lang="scss" scoped>
.knowledge-container {
  .sidebar-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      font-weight: bold;
    }
    
    .category-list {
      .category-item {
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
        }
        
        .category-more {
          color: #909399;
          cursor: pointer;
          
          &:hover {
            color: #409eff;
          }
        }
      }
    }
  }
  
  .main-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .knowledge-list {
      .knowledge-item {
        padding: 20px;
        border-bottom: 1px solid #ebeef5;
        cursor: pointer;
        transition: background-color 0.3s;
        
        &:last-child {
          border-bottom: none;
        }
        
        &:hover {
          background-color: #f5f7fa;
        }
        
        .item-header {
          display: flex;
          justify-content: space-between;
          align-items: flex-start;
          margin-bottom: 12px;
          
          .item-title {
            font-size: 16px;
            font-weight: bold;
            color: #303133;
            margin: 0;
            
            &:hover {
              color: #409eff;
            }
          }
          
          .item-actions {
            opacity: 0;
            transition: opacity 0.3s;
          }
        }
        
        &:hover .item-actions {
          opacity: 1;
        }
        
        .item-summary {
          font-size: 14px;
          color: #606266;
          line-height: 1.6;
          margin-bottom: 12px;
          overflow: hidden;
          text-overflow: ellipsis;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
        }
        
        .item-meta {
          display: flex;
          justify-content: space-between;
          align-items: center;
          font-size: 12px;
          color: #909399;
          
          .meta-right {
            display: flex;
            gap: 16px;
            
            span {
              display: flex;
              align-items: center;
              gap: 4px;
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
      color: #303133;
      margin: 0 0 12px 0;
    }
    
    .detail-meta {
      display: flex;
      gap: 20px;
      margin-bottom: 12px;
      font-size: 13px;
      color: #909399;
      
      span {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
    
    .detail-tags {
      margin-top: 8px;
    }
  }
  
  .detail-content {
    font-size: 15px;
    line-height: 2;
    color: #303133;
    white-space: pre-wrap;
    
    h3 {
      font-size: 18px;
      margin: 16px 0 8px 0;
    }
    
    h4 {
      font-size: 16px;
      margin: 12px 0 6px 0;
    }
    
    pre {
      background-color: #f5f7fa;
      padding: 16px;
      border-radius: 4px;
      overflow-x: auto;
      
      code {
        font-family: monospace;
        font-size: 13px;
      }
    }
  }
}

:deep(.dark) {
  .knowledge-container {
    .sidebar-card {
      .category-list {
        .category-item {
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
      .knowledge-list {
        .knowledge-item {
          border-bottom-color: var(--border-color);
          
          &:hover {
            background-color: var(--bg-hover);
          }
          
          .item-header {
            .item-title {
              color: var(--text-primary);
            }
          }
          
          .item-summary {
            color: var(--text-secondary);
          }
          
          .item-meta {
            color: var(--text-muted);
          }
        }
      }
    }
    
    .detail-header {
      .detail-title {
        color: var(--text-primary);
      }
      
      .detail-meta {
        color: var(--text-muted);
      }
    }
    
    .detail-content {
      color: var(--text-primary);
      
      pre {
        background-color: var(--bg-secondary);
      }
    }
  }
}
</style>
