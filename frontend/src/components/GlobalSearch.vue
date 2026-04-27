<template>
  <div class="global-search">
    <div class="search-trigger" @click="openSearch">
      <el-icon><Search /></el-icon>
      <span class="search-hint">搜索功能 (Ctrl+K)</span>
    </div>
    
    <el-dialog 
      v-model="visible" 
      title="全局搜索" 
      width="600px"
      :show-close="false"
      :close-on-click-modal="true"
      :close-on-press-escape="true"
      class="search-dialog"
    >
      <div class="search-content">
        <div class="search-input-wrapper">
          <el-icon class="search-icon"><Search /></el-icon>
          <el-input 
            ref="searchInputRef"
            v-model="searchKeyword" 
            placeholder="搜索菜单、功能..." 
            size="large"
            @input="handleSearch"
            @keydown="handleKeydown"
          />
          <span class="search-shortcut">ESC</span>
        </div>
        
        <div class="search-results" v-if="searchKeyword">
          <div class="search-section" v-if="menuResults.length > 0">
            <div class="section-title">菜单</div>
            <div 
              class="search-item" 
              v-for="(item, index) in menuResults" 
              :key="item.path"
              :class="{ active: selectedIndex === index }"
              @click="selectItem(item)"
              @mouseenter="selectedIndex = index"
            >
              <div class="item-icon">
                <el-icon><component :is="item.icon" /></el-icon>
              </div>
              <div class="item-info">
                <div class="item-title" v-html="highlightText(item.title, searchKeyword)"></div>
                <div class="item-path">{{ item.path }}</div>
              </div>
            </div>
          </div>
          
          <div class="search-section" v-if="actionResults.length > 0">
            <div class="section-title">快捷操作</div>
            <div 
              class="search-item" 
              v-for="(item, index) in actionResults" 
              :key="item.action"
              :class="{ active: selectedIndex === menuResults.length + index }"
              @click="executeAction(item)"
              @mouseenter="selectedIndex = menuResults.length + index"
            >
              <div class="item-icon">
                <el-icon><component :is="item.icon" /></el-icon>
              </div>
              <div class="item-info">
                <div class="item-title" v-html="highlightText(item.title, searchKeyword)"></div>
                <div class="item-path">{{ item.description }}</div>
              </div>
            </div>
          </div>
          
          <div class="search-empty" v-if="menuResults.length === 0 && actionResults.length === 0">
            <el-empty description="未找到相关结果" :image-size="60" />
          </div>
        </div>
        
        <div class="search-history" v-else-if="searchHistory.length > 0">
          <div class="section-title">搜索历史</div>
          <div class="history-list">
            <el-tag 
              v-for="(item, index) in searchHistory" 
              :key="index"
              class="history-tag"
              @click="searchFromHistory(item)"
            >
              {{ item }}
            </el-tag>
          </div>
          <el-button 
            type="danger" 
            link 
            size="small" 
            class="clear-history"
            @click="clearHistory"
          >
            清空历史
          </el-button>
        </div>
        
        <div class="search-tips" v-else>
          <div class="tips-title">热门搜索</div>
          <div class="tips-list">
            <div class="tip-item" v-for="tip in hotTips" :key="tip" @click="searchFromHistory(tip)">
              <el-icon><TrendCharts /></el-icon>
              <span>{{ tip }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <div class="search-footer">
        <div class="footer-hints">
          <span class="hint-item"><kbd>↑</kbd><kbd>↓</kbd> 导航</span>
          <span class="hint-item"><kbd>Enter</kbd> 选择</span>
          <span class="hint-item"><kbd>ESC</kbd> 关闭</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useThemeStore } from '@/store/theme'
import { ElMessage } from 'element-plus'

const router = useRouter()
const themeStore = useThemeStore()

const visible = ref(false)
const searchKeyword = ref('')
const searchInputRef = ref(null)
const selectedIndex = ref(0)
const searchHistory = ref(JSON.parse(localStorage.getItem('search_history') || '[]'))

const hotTips = [
  '打卡', '请假', '审批', '公告', '日报', '会议', '员工'
]

const menuResults = computed(() => {
  if (!searchKeyword.value) return []
  
  const keyword = searchKeyword.value.toLowerCase()
  const results = []
  
  const allRoutes = router.options.routes
  
  const collectMenus = (routes, parentPath = '', parentTitle = '') => {
    routes.forEach(route => {
      if (route.meta?.hidden) return
      
      const fullPath = parentPath ? `${parentPath}/${route.path}` : route.path
      const fullTitle = parentTitle ? `${parentTitle} > ${route.meta?.title || route.name}` : (route.meta?.title || route.name)
      
      if (route.meta?.title) {
        const title = route.meta.title.toLowerCase()
        const name = (route.name || '').toLowerCase()
        
        if (title.includes(keyword) || name.includes(keyword) || fullPath.toLowerCase().includes(keyword)) {
          results.push({
            title: route.meta.title,
            path: fullPath,
            icon: route.meta.icon || 'Folder',
            parentTitle: parentTitle
          })
        }
      }
      
      if (route.children) {
        collectMenus(route.children, fullPath, fullTitle)
      }
    })
  }
  
  collectMenus(allRoutes)
  
  return results.slice(0, 10)
})

const quickActions = [
  { title: '切换主题', action: 'toggleTheme', icon: 'Moon', description: '在浅色和深色主题之间切换' },
  { title: '刷新页面', action: 'refresh', icon: 'Refresh', description: '刷新当前页面' },
  { title: '返回首页', action: 'goHome', icon: 'HomeFilled', description: '返回工作台首页' },
  { title: '查看消息', action: 'goMessage', icon: 'ChatDotRound', description: '查看消息通知' },
  { title: '写日报', action: 'goDaily', icon: 'Document', description: '快速进入写日报页面' }
]

const actionResults = computed(() => {
  if (!searchKeyword.value) return []
  
  const keyword = searchKeyword.value.toLowerCase()
  return quickActions.filter(item => 
    item.title.toLowerCase().includes(keyword) || 
    item.description.toLowerCase().includes(keyword)
  )
})

const allResults = computed(() => {
  return [...menuResults.value, ...actionResults.value]
})

watch(visible, (val) => {
  if (val) {
    nextTick(() => {
      searchInputRef.value?.focus()
      selectedIndex.value = 0
    })
  } else {
    searchKeyword.value = ''
    selectedIndex.value = 0
  }
})

watch(searchKeyword, () => {
  selectedIndex.value = 0
})

const openSearch = () => {
  visible.value = true
}

const handleSearch = () => {
  selectedIndex.value = 0
}

const handleKeydown = (e) => {
  const totalResults = allResults.value.length
  
  if (e.key === 'ArrowDown') {
    e.preventDefault()
    if (selectedIndex.value < totalResults - 1) {
      selectedIndex.value++
    }
  } else if (e.key === 'ArrowUp') {
    e.preventDefault()
    if (selectedIndex.value > 0) {
      selectedIndex.value--
    }
  } else if (e.key === 'Enter') {
    e.preventDefault()
    if (allResults.value.length > 0 && selectedIndex.value < allResults.value.length) {
      const item = allResults.value[selectedIndex.value]
      if (item.path) {
        selectItem(item)
      } else if (item.action) {
        executeAction(item)
      }
    }
  }
}

const selectItem = (item) => {
  addToHistory(searchKeyword.value)
  visible.value = false
  router.push(item.path)
}

const executeAction = (item) => {
  addToHistory(searchKeyword.value)
  visible.value = false
  
  switch (item.action) {
    case 'toggleTheme':
      themeStore.toggleTheme()
      ElMessage.success(`已切换到${themeStore.isDark ? '深色' : '浅色'}主题`)
      break
    case 'refresh':
      router.go(0)
      break
    case 'goHome':
      router.push('/dashboard')
      break
    case 'goMessage':
      router.push('/notice/message')
      break
    case 'goDaily':
      router.push('/report/daily')
      break
  }
}

const addToHistory = (keyword) => {
  if (!keyword.trim()) return
  
  const history = [...searchHistory.value]
  const index = history.indexOf(keyword)
  if (index > -1) {
    history.splice(index, 1)
  }
  history.unshift(keyword)
  
  if (history.length > 10) {
    history.pop()
  }
  
  searchHistory.value = history
  localStorage.setItem('search_history', JSON.stringify(history))
}

const searchFromHistory = (keyword) => {
  searchKeyword.value = keyword
}

const clearHistory = () => {
  searchHistory.value = []
  localStorage.removeItem('search_history')
  ElMessage.success('搜索历史已清空')
}

const highlightText = (text, keyword) => {
  if (!keyword) return text
  
  const regex = new RegExp(`(${keyword})`, 'gi')
  return text.replace(regex, '<span class="highlight">$1</span>')
}

const handleKeyDownGlobal = (e) => {
  if ((e.ctrlKey || e.metaKey) && e.key === 'k') {
    e.preventDefault()
    visible.value = !visible.value
  }
}

onMounted(() => {
  window.addEventListener('keydown', handleKeyDownGlobal)
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeyDownGlobal)
})
</script>

<style lang="scss" scoped>
.global-search {
  .search-trigger {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px 16px;
    background-color: #f5f7fa;
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.3s;
    color: #909399;
    font-size: 13px;
    
    &:hover {
      background-color: #e4e7ed;
      color: #606266;
    }
    
    .el-icon {
      font-size: 16px;
    }
  }
}

:deep(.search-dialog) {
  .el-dialog {
    margin-top: 15vh !important;
  }
  
  .el-dialog__header {
    display: none;
  }
  
  .el-dialog__body {
    padding: 0;
  }
}

.search-content {
  padding: 20px;
  
  .search-input-wrapper {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 0 16px;
    background-color: #f5f7fa;
    border-radius: 8px;
    margin-bottom: 16px;
    
    .search-icon {
      font-size: 20px;
      color: #909399;
    }
    
    .el-input {
      flex: 1;
      
      :deep(.el-input__wrapper) {
        background-color: transparent;
        box-shadow: none;
        padding: 12px 0;
        
        .el-input__inner {
          font-size: 16px;
        }
      }
    }
    
    .search-shortcut {
      font-size: 12px;
      color: #909399;
      background-color: #e4e7ed;
      padding: 2px 6px;
      border-radius: 4px;
    }
  }
  
  .search-results {
    max-height: 400px;
    overflow-y: auto;
    
    .search-section {
      margin-bottom: 16px;
      
      &:last-child {
        margin-bottom: 0;
      }
      
      .section-title {
        font-size: 12px;
        color: #909399;
        margin-bottom: 8px;
        padding: 0 8px;
      }
      
      .search-item {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 12px 16px;
        border-radius: 8px;
        cursor: pointer;
        transition: all 0.2s;
        
        &:hover,
        &.active {
          background-color: #ecf5ff;
        }
        
        .item-icon {
          width: 40px;
          height: 40px;
          display: flex;
          align-items: center;
          justify-content: center;
          background-color: #f5f7fa;
          border-radius: 8px;
          color: #409eff;
          font-size: 20px;
        }
        
        .item-info {
          flex: 1;
          
          .item-title {
            font-size: 14px;
            color: #303133;
            margin-bottom: 4px;
            
            .highlight {
              color: #409eff;
              font-weight: bold;
            }
          }
          
          .item-path {
            font-size: 12px;
            color: #909399;
          }
        }
      }
    }
    
    .search-empty {
      padding: 40px 0;
      text-align: center;
    }
  }
  
  .search-history {
    .section-title {
      font-size: 12px;
      color: #909399;
      margin-bottom: 12px;
    }
    
    .history-list {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      margin-bottom: 12px;
      
      .history-tag {
        cursor: pointer;
        transition: all 0.2s;
        
        &:hover {
          background-color: #ecf5ff;
          border-color: #409eff;
          color: #409eff;
        }
      }
    }
    
    .clear-history {
      margin-top: 8px;
    }
  }
  
  .search-tips {
    .tips-title {
      font-size: 12px;
      color: #909399;
      margin-bottom: 12px;
    }
    
    .tips-list {
      display: flex;
      flex-wrap: wrap;
      gap: 12px;
      
      .tip-item {
        display: flex;
        align-items: center;
        gap: 6px;
        padding: 8px 16px;
        background-color: #f5f7fa;
        border-radius: 6px;
        cursor: pointer;
        transition: all 0.2s;
        font-size: 14px;
        color: #606266;
        
        &:hover {
          background-color: #ecf5ff;
          color: #409eff;
        }
        
        .el-icon {
          color: #e6a23c;
        }
      }
    }
  }
}

.search-footer {
  padding: 12px 20px;
  border-top: 1px solid #ebeef5;
  
  .footer-hints {
    display: flex;
    gap: 16px;
    justify-content: flex-end;
    
    .hint-item {
      font-size: 12px;
      color: #909399;
      
      kbd {
        display: inline-block;
        padding: 2px 6px;
        background-color: #f5f7fa;
        border: 1px solid #dcdfe6;
        border-radius: 4px;
        font-family: monospace;
        font-size: 11px;
        color: #606266;
        margin: 0 2px;
      }
    }
  }
}

:deep(.dark) {
  .search-trigger {
    background-color: var(--bg-secondary);
    color: var(--text-muted);
    
    &:hover {
      background-color: var(--bg-hover);
      color: var(--text-secondary);
    }
  }
  
  .search-content {
    .search-input-wrapper {
      background-color: var(--bg-secondary);
      
      .search-icon {
        color: var(--text-muted);
      }
      
      :deep(.el-input__wrapper) {
        .el-input__inner {
          color: var(--text-primary);
        }
      }
      
      .search-shortcut {
        color: var(--text-muted);
        background-color: var(--bg-card);
      }
    }
    
    .search-results {
      .search-section {
        .section-title {
          color: var(--text-muted);
        }
        
        .search-item {
          &:hover,
          &.active {
            background-color: var(--bg-secondary);
          }
          
          .item-icon {
            background-color: var(--bg-secondary);
          }
          
          .item-info {
            .item-title {
              color: var(--text-primary);
              
              .highlight {
                color: #409eff;
              }
            }
            
            .item-path {
              color: var(--text-muted);
            }
          }
        }
      }
    }
    
    .search-history {
      .section-title {
        color: var(--text-muted);
      }
    }
    
    .search-tips {
      .tips-title {
        color: var(--text-muted);
      }
      
      .tips-list {
        .tip-item {
          background-color: var(--bg-secondary);
          color: var(--text-secondary);
          
          &:hover {
            background-color: var(--bg-hover);
            color: #409eff;
          }
        }
      }
    }
  }
  
  .search-footer {
    border-top-color: var(--border-color);
    
    .footer-hints {
      .hint-item {
        color: var(--text-muted);
        
        kbd {
          background-color: var(--bg-secondary);
          border-color: var(--border-color);
          color: var(--text-secondary);
        }
      }
    }
  }
}
</style>
