import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useThemeStore } from '@/store/theme'

export function useKeyboardShortcuts() {
  const router = useRouter()
  const themeStore = useThemeStore()
  
  const shortcuts = ref([
    {
      keys: ['ctrl', 'k'],
      description: '打开全局搜索',
      action: () => {
        const searchDialog = document.querySelector('.search-dialog')
        if (searchDialog) {
          const dialog = searchDialog.__vueParent
          if (dialog && dialog.setupState) {
            dialog.setupState.visible = true
          }
        }
      }
    },
    {
      keys: ['ctrl', 'shift', 't'],
      description: '切换主题',
      action: () => {
        themeStore.toggleTheme()
        ElMessage.success(`已切换到${themeStore.isDark ? '深色' : '浅色'}主题`)
      }
    },
    {
      keys: ['alt', '1'],
      description: '跳转到首页',
      action: () => router.push('/dashboard')
    },
    {
      keys: ['alt', '2'],
      description: '跳转到打卡页面',
      action: () => router.push('/attendance/punch')
    },
    {
      keys: ['alt', '3'],
      description: '跳转到审批页面',
      action: () => router.push('/approval/my-approval')
    },
    {
      keys: ['alt', '4'],
      description: '跳转到消息页面',
      action: () => router.push('/notice/message')
    },
    {
      keys: ['alt', '5'],
      description: '跳转到日报页面',
      action: () => router.push('/report/daily')
    },
    {
      keys: ['alt', 'm'],
      description: '跳转到会议预约页面',
      action: () => router.push('/meeting/reservation')
    },
    {
      keys: ['ctrl', 'shift', 'm'],
      description: '查看未读消息',
      action: () => router.push('/notice/message')
    },
    {
      keys: ['f5'],
      description: '刷新页面',
      action: (e) => {
        e.preventDefault()
        router.go(0)
      }
    },
    {
      keys: ['ctrl', 'shift', 'd'],
      description: '打开仪表盘自定义布局',
      action: () => {
        if (router.currentRoute.value.path === '/dashboard') {
          const event = new CustomEvent('toggle-edit-mode')
          window.dispatchEvent(event)
        } else {
          router.push('/dashboard')
        }
      }
    }
  ])
  
  const shortcutsVisible = ref(false)
  
  const isInputFocused = () => {
    const activeElement = document.activeElement
    if (!activeElement) return false
    const tagName = activeElement.tagName.toLowerCase()
    return tagName === 'input' || tagName === 'textarea' || activeElement.isContentEditable
  }
  
  const matchShortcut = (shortcut, e) => {
    const hasCtrl = shortcut.keys.includes('ctrl')
    const hasShift = shortcut.keys.includes('shift')
    const hasAlt = shortcut.keys.includes('alt')
    
    if (hasCtrl !== e.ctrlKey) return false
    if (hasShift !== e.shiftKey) return false
    if (hasAlt !== e.altKey) return false
    
    const mainKeys = shortcut.keys.filter(k => k !== 'ctrl' && k !== 'shift' && k !== 'alt')
    const keyPressed = e.key.toLowerCase()
    
    return mainKeys.length === 1 && mainKeys[0] === keyPressed
  }
  
  const handleKeyDown = (e) => {
    const key = e.key.toLowerCase()
    
    if (key === '?' && !e.ctrlKey && !e.altKey && !e.shiftKey) {
      if (isInputFocused()) return
      
      e.preventDefault()
      shortcutsVisible.value = !shortcutsVisible.value
      if (shortcutsVisible.value) {
        showShortcutsHelp()
      }
      return
    }
    
    if (key === 'escape') {
      shortcutsVisible.value = false
      return
    }
    
    for (const shortcut of shortcuts.value) {
      if (matchShortcut(shortcut, e)) {
        if (isInputFocused() && shortcut.keys.length === 1) {
          continue
        }
        
        e.preventDefault()
        e.stopPropagation()
        shortcut.action(e)
        return
      }
    }
  }
  
  const showShortcutsHelp = () => {
    const shortcutsList = shortcuts.value.map(s => 
      `<div style="display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px solid var(--el-border-color);">
        <span style="color: var(--el-text-color-primary);">${s.description}</span>
        <span style="font-family: monospace; background: var(--el-fill-color-light); padding: 2px 8px; border-radius: 4px; color: var(--el-color-primary);">
          ${s.keys.map(k => k.toUpperCase()).join(' + ')}
        </span>
      </div>`
    ).join('')
    
    ElMessageBox({
      title: '键盘快捷键',
      message: `<div style="max-height: 400px; overflow-y: auto;">${shortcutsList}</div>
        <div style="margin-top: 16px; padding-top: 16px; border-top: 1px solid var(--el-border-color); color: var(--el-text-color-secondary); font-size: 12px;">
          提示：按 <kbd style="background: var(--el-fill-color-light); padding: 2px 6px; border-radius: 4px; margin: 0 2px;">?</kbd> 键可随时打开此帮助
        </div>`,
      confirmButtonText: '知道了',
      showCancelButton: false,
      dangerouslyUseHTMLString: true,
      customClass: 'shortcuts-help-dialog'
    })
  }
  
  const registerShortcut = (keys, description, action) => {
    shortcuts.value.push({
      keys: keys.map(k => k.toLowerCase()),
      description,
      action
    })
  }
  
  const unregisterShortcut = (keys) => {
    const keySet = new Set(keys.map(k => k.toLowerCase()))
    shortcuts.value = shortcuts.value.filter(s => {
      const sKeySet = new Set(s.keys)
      return keySet.size !== sKeySet.size || ![...keySet].every(k => sKeySet.has(k))
    })
  }
  
  onMounted(() => {
    window.addEventListener('keydown', handleKeyDown, true)
  })
  
  onUnmounted(() => {
    window.removeEventListener('keydown', handleKeyDown, true)
  })
  
  return {
    shortcuts,
    shortcutsVisible,
    registerShortcut,
    unregisterShortcut,
    showShortcutsHelp
  }
}
