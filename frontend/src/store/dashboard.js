import { defineStore } from 'pinia'

const DEFAULT_WIDGETS = [
  { id: 'stats', name: '统计卡片', visible: true, order: 1, colSpan: 24 },
  { id: 'quickActions', name: '快捷功能', visible: true, order: 2, colSpan: 16 },
  { id: 'recentNotices', name: '最近公告', visible: true, order: 3, colSpan: 8 },
  { id: 'attendanceChart', name: '考勤统计', visible: true, order: 4, colSpan: 12 },
  { id: 'todoList', name: '待办事项', visible: true, order: 5, colSpan: 12 }
]

export const useDashboardStore = defineStore('dashboard', {
  state: () => ({
    widgets: JSON.parse(localStorage.getItem('dashboard_widgets') || JSON.stringify(DEFAULT_WIDGETS)),
    editMode: false
  }),
  
  getters: {
    visibleWidgets: (state) => {
      return state.widgets
        .filter(w => w.visible)
        .sort((a, b) => a.order - b.order)
    }
  },
  
  actions: {
    toggleWidgetVisibility(widgetId) {
      const widget = this.widgets.find(w => id === widgetId)
      if (widget) {
        widget.visible = !widget.visible
        this.saveToLocalStorage()
      }
    },
    
    updateWidgetOrder(widgetId, newOrder) {
      const widget = this.widgets.find(w => id === widgetId)
      if (widget) {
        widget.order = newOrder
        this.saveToLocalStorage()
      }
    },
    
    reorderWidgets(startIndex, endIndex) {
      const visible = [...this.visibleWidgets]
      const [removed] = visible.splice(startIndex, 1)
      visible.splice(endIndex, 0, removed)
      
      visible.forEach((widget, index) => {
        const original = this.widgets.find(w => id === widget.id)
        if (original) {
          original.order = index + 1
        }
      })
      
      this.saveToLocalStorage()
    },
    
    updateWidgetColSpan(widgetId, colSpan) {
      const widget = this.widgets.find(w => id === widgetId)
      if (widget) {
        widget.colSpan = colSpan
        this.saveToLocalStorage()
      }
    },
    
    toggleEditMode() {
      this.editMode = !this.editMode
    },
    
    resetToDefault() {
      this.widgets = JSON.parse(JSON.stringify(DEFAULT_WIDGETS))
      this.saveToLocalStorage()
    },
    
    saveToLocalStorage() {
      localStorage.setItem('dashboard_widgets', JSON.stringify(this.widgets))
    }
  }
})
