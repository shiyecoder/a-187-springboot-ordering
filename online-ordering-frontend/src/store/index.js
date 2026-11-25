import { defineStore } from 'pinia'
import router from '../router'

function loadJSON(key, fallback) {
  try {
    const raw = localStorage.getItem(key)
    return raw ? JSON.parse(raw) : fallback
  } catch {
    return fallback
  }
}

const defaultUserInfo = { id: null, username: '', nickname: '', avatar: '', userType: '', roleId: null }

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: loadJSON('userInfo', { ...defaultUserInfo }),
    menus: loadJSON('menus', [])
  }),

  getters: {
    isLoggedIn: state => !!state.token,
    isAdmin: state => state.userInfo?.userType === 3,
    isMerchant: state => state.userInfo?.userType === 2,
    isUser: state => state.userInfo?.userType === 1
  },

  actions: {
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    },

    setUserInfo(info) {
      this.userInfo = info
      localStorage.setItem('userInfo', JSON.stringify(info))
    },

    setMenus(menus) {
      this.menus = menus
      localStorage.setItem('menus', JSON.stringify(menus))
    },

    logout() {
      this.token = ''
      this.userInfo = { id: null, username: '', nickname: '', avatar: '', userType: '', roleId: null }
      this.menus = []
      localStorage.clear()
      router.push('/login')
    },

    loadFromStorage() {
      const token = localStorage.getItem('token')
      const userInfo = localStorage.getItem('userInfo')
      const menus = localStorage.getItem('menus')
      if (token) this.token = token
      if (userInfo) this.userInfo = JSON.parse(userInfo)
      if (menus) this.menus = JSON.parse(menus)
    }
  }
})
