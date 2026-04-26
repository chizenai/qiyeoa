import { defineStore } from 'pinia'
import { login, logout, getUserInfo } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: {
      id: null,
      username: '',
      name: '',
      avatar: '',
      roles: [],
      permissions: []
    }
  }),
  
  getters: {
    isAdmin: (state) => state.userInfo.roles?.includes('admin')
  },
  
  actions: {
    async login(userData) {
      const res = await login(userData)
      if (res.code === 200) {
        this.token = res.data.token
        localStorage.setItem('token', res.data.token)
        await this.getUserInfo()
        router.push('/')
      }
      return res
    },
    
    async getUserInfo() {
      const res = await getUserInfo()
      if (res.code === 200) {
        this.userInfo = res.data
      }
      return res
    },
    
    async logout() {
      try {
        await logout()
      } catch (e) {
        console.error('Logout error:', e)
      }
      this.token = ''
      this.userInfo = { id: null, username: '', name: '', avatar: '', roles: [], permissions: [] }
      localStorage.removeItem('token')
      router.push('/login')
    }
  }
})
