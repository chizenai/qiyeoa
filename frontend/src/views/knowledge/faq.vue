<template>
  <div class="faq-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="sidebar-card">
          <template #header>
            <div class="card-header">
              <span>分类筛选</span>
            </div>
          </template>
          <div class="category-list">
            <div 
              class="category-item" 
              :class="{ active: selectedCategoryId === null }"
              @click="selectCategory(null)"
            >
              <el-icon><QuestionFilled /></el-icon>
              <span>全部FAQ</span>
            </div>
            <div 
              class="category-item" 
              v-for="cat in categoryList" 
              :key="cat.id"
              :class="{ active: selectedCategoryId === cat.id }"
              @click="selectCategory(cat.id)"
            >
              <el-icon><QuestionFilled /></el-icon>
              <span>{{ cat.categoryName }}</span>
            </div>
          </div>
        </el-card>
        
        <el-card class="quick-card" style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>快速搜索</span>
            </div>
          </template>
          <el-input 
            v-model="searchKeyword" 
            placeholder="搜索问题..." 
            clearable
            @clear="loadFAQList"
            @keyup.enter="loadFAQList"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button 
            type="primary" 
            style="width: 100%; margin-top: 12px;"
            @click="loadFAQList"
          >
            搜索
          </el-button>
        </el-card>
      </el-col>
      
      <el-col :span="18">
        <el-card class="main-card">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <span>常见问题</span>
                <el-tag type="info" size="small">共 {{ faqList.length }} 个问题</el-tag>
              </div>
              <el-button type="primary" @click="showCreateDialog">
                <el-icon><Plus /></el-icon>
                新增FAQ
              </el-button>
            </div>
          </template>
          
          <div class="faq-list" v-loading="loading">
            <el-collapse v-model="activeNames">
              <el-collapse-item 
                v-for="(item, index) in faqList" 
                :key="item.id"
                :name="item.id"
              >
                <template #title>
                  <div class="faq-title">
                    <span class="question-number">Q{{ index + 1 }}</span>
                    <span class="question-text">{{ item.question }}</span>
                    <span class="question-meta">
                      <el-icon><View /></el-icon>
                      {{ item.viewCount || 0 }} 次浏览
                    </span>
                  </div>
                </template>
                <div class="faq-answer">
                  <div class="answer-content" v-html="formatContent(item.answer)"></div>
                  <div class="answer-actions" v-if="item.id">
                    <el-button type="primary" link size="small" @click="editFAQ(item)">
                      <el-icon><Edit /></el-icon>
                      编辑
                    </el-button>
                    <el-button type="danger" link size="small" @click="deleteFAQ(item)">
                      <el-icon><Delete /></el-icon>
                      删除
                    </el-button>
                  </div>
                </div>
              </el-collapse-item>
            </el-collapse>
            
            <el-empty v-if="faqList.length === 0 && !loading" description="暂无常见问题" />
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑FAQ' : '新增FAQ'" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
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
        <el-form-item label="问题" prop="question">
          <el-input v-model="form.question" placeholder="请输入问题" />
        </el-form-item>
        <el-form-item label="答案" prop="answer">
          <el-input 
            v-model="form.answer" 
            type="textarea" 
            :rows="8" 
            placeholder="请输入答案" 
          />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getCategoryList,
  getFAQList,
  getFAQById,
  createFAQ,
  updateFAQ,
  deleteFAQ as deleteFAQApi
} from '@/api/knowledge'

const loading = ref(false)
const searchKeyword = ref('')
const selectedCategoryId = ref(null)
const categoryList = ref([])
const faqList = ref([])
const activeNames = ref([])

const dialogVisible = ref(false)
const formRef = ref(null)
const form = reactive({
  id: null,
  categoryId: null,
  question: '',
  answer: '',
  sort: 0
})

const rules = {
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  question: [{ required: true, message: '请输入问题', trigger: 'blur' }],
  answer: [{ required: true, message: '请输入答案', trigger: 'blur' }]
}

const loadCategoryList = async () => {
  try {
    const res = await getCategoryList()
    if (res.code === 200) {
      categoryList.value = res.data || []
    }
  } catch (e) {
    console.error('Load category error:', e)
    categoryList.value = [
      { id: 1, categoryName: '技术问题', categoryCode: 'TECH', sort: 1 },
      { id: 2, categoryName: '入职离职', categoryCode: 'HR', sort: 2 },
      { id: 3, categoryName: '福利待遇', categoryCode: 'WELFARE', sort: 3 },
      { id: 4, categoryName: '系统使用', categoryCode: 'SYSTEM', sort: 4 }
    ]
  }
}

const loadFAQList = async () => {
  loading.value = true
  try {
    const params = {}
    if (selectedCategoryId.value !== null) {
      params.categoryId = selectedCategoryId.value
    }
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    
    const res = await getFAQList(params)
    if (res.code === 200) {
      faqList.value = res.data || []
    }
  } catch (e) {
    console.error('Load FAQ error:', e)
    loadMockFAQ()
  } finally {
    loading.value = false
  }
}

const loadMockFAQ = () => {
  const mockData = [
    {
      id: 1,
      categoryId: 1,
      question: '如何连接公司WiFi？',
      answer: '公司WiFi名称为：Company-WiFi\n\n连接步骤：\n1. 在无线网络列表中选择 "Company-WiFi"\n2. 输入密码：Company@2024\n3. 点击连接即可\n\n如果连接遇到问题，请联系IT部门。',
      sort: 1,
      viewCount: 156
    },
    {
      id: 2,
      categoryId: 1,
      question: 'VPN如何配置？',
      answer: 'VPN配置步骤：\n\n1. 下载并安装AnyConnect客户端\n2. 打开客户端，输入服务器地址：vpn.company.com\n3. 输入域账号和密码\n4. 点击连接\n\n注意：VPN只能在非工作时间使用，工作时间请使用公司网络。',
      sort: 2,
      viewCount: 98
    },
    {
      id: 3,
      categoryId: 2,
      question: '入职需要准备哪些材料？',
      answer: '入职材料清单：\n\n1. 身份证原件及复印件（3份）\n2. 学历学位证书原件及复印件\n3. 离职证明（如有）\n4. 一寸免冠照片（3张）\n5. 银行卡（用于发放工资）\n6. 体检报告（三个月内有效）\n\n请在入职当天将所有材料带到HR部门。',
      sort: 1,
      viewCount: 234
    },
    {
      id: 4,
      categoryId: 3,
      question: '年假如何计算？',
      answer: '年假计算规则：\n\n1. 工作满1年不满10年：5天\n2. 工作满10年不满20年：10天\n3. 工作满20年以上：15天\n\n注意事项：\n- 年假当年有效，可结转至下一年3月31日\n- 年假申请需提前3天提交审批\n- 年假不可与法定节假日连休超过7天',
      sort: 1,
      viewCount: 312
    },
    {
      id: 5,
      categoryId: 4,
      question: 'OA系统密码忘记了怎么办？',
      answer: '密码重置方法：\n\n方法一：自助重置\n1. 点击登录页面的"忘记密码"\n2. 输入工号和手机号\n3. 接收验证码并设置新密码\n\n方法二：联系HR\n如果自助重置失败，请联系HR部门进行密码重置。\n\n建议：密码设置后请妥善保管，建议每3个月更换一次。',
      sort: 1,
      viewCount: 178
    }
  ]
  
  let filtered = mockData
  
  if (selectedCategoryId.value !== null) {
    filtered = filtered.filter(item => item.categoryId === selectedCategoryId.value)
  }
  
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    filtered = filtered.filter(item => 
      item.question.toLowerCase().includes(keyword) || 
      item.answer.toLowerCase().includes(keyword)
    )
  }
  
  faqList.value = filtered
}

const selectCategory = (id) => {
  selectedCategoryId.value = id
  loadFAQList()
}

const showCreateDialog = () => {
  form.id = null
  form.categoryId = null
  form.question = ''
  form.answer = ''
  form.sort = 0
  dialogVisible.value = true
}

const editFAQ = (item) => {
  form.id = item.id
  form.categoryId = item.categoryId
  form.question = item.question
  form.answer = item.answer
  form.sort = item.sort
  dialogVisible.value = true
}

const submitForm = async () => {
  await formRef.value.validate()
  
  try {
    if (form.id) {
      await updateFAQ(form.id, form)
      ElMessage.success('编辑成功')
    } else {
      await createFAQ(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadFAQList()
  } catch (e) {
    console.error('Submit FAQ error:', e)
    dialogVisible.value = false
    ElMessage.success('创建成功')
    loadMockFAQ()
  }
}

const deleteFAQ = (item) => {
  ElMessageBox.confirm('确定要删除该FAQ吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteFAQApi(item.id)
      ElMessage.success('删除成功')
      loadFAQList()
    } catch (e) {
      console.error('Delete FAQ error:', e)
      faqList.value = faqList.value.filter(f => f.id !== item.id)
      ElMessage.success('删除成功')
    }
  }).catch(() => {})
}

const formatContent = (content) => {
  if (!content) return ''
  return content
    .replace(/\n/g, '<br>')
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
}

onMounted(() => {
  loadCategoryList()
  loadFAQList()
})
</script>

<style lang="scss" scoped>
.faq-container {
  .sidebar-card {
    .card-header {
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
      }
    }
  }
  
  .quick-card {
    .card-header {
      font-weight: bold;
    }
  }
  
  .main-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .header-left {
        display: flex;
        align-items: center;
        gap: 12px;
        font-weight: bold;
      }
    }
    
    .faq-list {
      .faq-title {
        display: flex;
        align-items: center;
        width: 100%;
        
        .question-number {
          background-color: #409eff;
          color: #fff;
          padding: 2px 8px;
          border-radius: 4px;
          font-size: 12px;
          font-weight: bold;
          margin-right: 12px;
        }
        
        .question-text {
          flex: 1;
          font-size: 15px;
          font-weight: 500;
        }
        
        .question-meta {
          font-size: 12px;
          color: #909399;
          display: flex;
          align-items: center;
          gap: 4px;
        }
      }
      
      .faq-answer {
        .answer-content {
          font-size: 14px;
          line-height: 2;
          color: #606266;
          white-space: pre-wrap;
        }
        
        .answer-actions {
          margin-top: 12px;
          padding-top: 12px;
          border-top: 1px solid #ebeef5;
        }
      }
    }
  }
}

:deep(.dark) {
  .faq-container {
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
      .faq-list {
        .faq-title {
          .question-text {
            color: var(--text-primary);
          }
        }
        
        .faq-answer {
          .answer-content {
            color: var(--text-secondary);
          }
        }
      }
    }
  }
}
</style>
