<template>
  <el-container class="admin-layout">
    <el-aside :width="isCollapse ? '64px' : '210px'" class="sidebar">
      <div class="sidebar-header">
        <el-icon class="sidebar-logo" :size="isCollapse ? 24 : 20"><Food /></el-icon>
        <span v-show="!isCollapse" class="sidebar-title">订餐系统管理</span>
      </div>
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        background-color="#1a3c6e"
        text-color="#ffffffcc"
        active-text-color="#ffffff"
        class="sidebar-menu"
      >
        <template v-for="menu in visibleMenus" :key="menu.id">
          <el-sub-menu v-if="menu.children && menu.children.length" :index="menu.path">
            <template #title>
              <el-icon><component :is="getIcon(menu.icon)" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </template>
            <el-menu-item
              v-for="child in menu.children"
              :key="child.id"
              :index="child.path"
            >
              <el-icon><component :is="getIcon(child.icon)" /></el-icon>
              <span>{{ child.menuName }}</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item v-else :index="menu.path">
            <el-icon><component :is="getIcon(menu.icon)" /></el-icon>
            <span>{{ menu.menuName }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <el-container class="main-container">
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleCollapse" :size="20">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userAvatar">
                <el-icon :size="18"><UserFilled /></el-icon>
              </el-avatar>
              <span class="nickname">{{ userInfo.nickname || '管理员' }}</span>
              <el-icon :size="12"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人信息
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store'
import {
  Food, Fold, Expand, UserFilled, ArrowDown, User, SwitchButton,
  HomeFilled, Setting, Goods, List, Star, ChatDotRound, Bell,
  Document, Menu as MenuIcon, Grid, ShoppingCart, Location,
  DataAnalysis, Shop, Ticket, Warning, EditPen, Connection
} from '@element-plus/icons-vue'

const router = useRouter()
const store = useUserStore()
const isCollapse = ref(false)

const iconMap = {
  HomeFilled, Setting, Goods, List, Star, ChatDotRound, Bell,
  Document, Menu: MenuIcon, Grid, ShoppingCart, Location, User,
  DataAnalysis, Shop, Ticket, Warning, EditPen, UserFilled,
  Food, SwitchButton, Connection
}

const el2IconMap = {
  'el-icon-s-home': 'HomeFilled',
  'el-icon-setting': 'Setting',
  'el-icon-goods': 'Goods',
  'el-icon-s-order': 'List',
  'el-icon-star-on': 'Star',
  'el-icon-chat-dot-round': 'ChatDotRound',
  'el-icon-bell': 'Bell',
  'el-icon-document': 'Document',
  'el-icon-menu': 'Menu',
  'el-icon-s-grid': 'Grid',
  'el-icon-shopping-cart-2': 'ShoppingCart',
  'el-icon-location': 'Location',
  'el-icon-user': 'User',
  'el-icon-user-solid': 'UserFilled',
  'el-icon-s-data': 'DataAnalysis',
  'el-icon-s-shop': 'Shop',
  'el-icon-s-ticket': 'Ticket',
  'el-icon-warning': 'Warning',
  'el-icon-edit': 'EditPen',
  'el-icon-food': 'Food',
  'el-icon-switch-button': 'SwitchButton',
  'el-icon-connection': 'Connection'
}

const userInfo = computed(() => store.userInfo || {})
const visibleMenus = computed(() => {
  return (store.menus || []).filter(m => m.visible !== 0).map(m => ({
    ...m,
    children: (m.children || []).filter(c => c.visible !== 0)
  }))
})
const userAvatar = computed(() => {
  const avatar = userInfo.value.avatar
  return avatar || ''
})

function getIcon(name) {
  if (!name) return Document
  if (iconMap[name]) return iconMap[name]
  const mapped = el2IconMap[name]
  if (mapped && iconMap[mapped]) return iconMap[mapped]
  return Document
}

function toggleCollapse() {
  isCollapse.value = !isCollapse.value
}

function handleCommand(command) {
  if (command === 'profile') {
    router.push('/admin/profile')
  } else if (command === 'logout') {
    store.logout()
  }
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  background-color: #1a3c6e;
  transition: width 0.3s;
  overflow: hidden;
}

.sidebar-header {
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #ffffff;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.sidebar-logo {
  color: #ffffff;
  flex-shrink: 0;
}

.sidebar-title {
  font-size: 16px;
  font-weight: 600;
  white-space: nowrap;
}

.sidebar-menu {
  border-right: none;
  height: calc(100vh - 50px);
  overflow-y: auto;
}

.sidebar-menu::-webkit-scrollbar {
  width: 0;
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background-color: rgba(45, 140, 240, 0.3) !important;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background-color: rgba(255, 255, 255, 0.08) !important;
}

.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background-color: rgba(255, 255, 255, 0.08) !important;
}

.main-container {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.header {
  height: 50px;
  background-color: #ffffff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
}

.collapse-btn {
  cursor: pointer;
  color: #606266;
  transition: color 0.2s;
}

.collapse-btn:hover {
  color: #2d8cf0;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.user-info:hover {
  background-color: #f5f7fa;
}

.nickname {
  font-size: 14px;
  color: #333333;
}

.main-content {
  background-color: #f5f7fa;
  padding: 16px;
  overflow-y: auto;
}
</style>
