<template>
  <el-container class="merchant-layout">
    <el-aside :width="isCollapse ? '64px' : '210px'" class="sidebar">
      <div class="sidebar-header">
        <el-icon class="sidebar-logo" :size="isCollapse ? 24 : 20"><Shop /></el-icon>
        <span v-show="!isCollapse" class="sidebar-title">商家管理中心</span>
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
              v-for="child in menu.children.filter(c => c.visible !== 0)"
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
          <!-- 待处理 / 催单 提醒铃铛 -->
          <el-tooltip
            :content="bellTip"
            placement="bottom"
            :disabled="bellTotal === 0"
          >
            <el-badge
              :value="bellTotal"
              :hidden="bellTotal === 0"
              class="bell-badge"
              :type="urgeOrderCount > 0 ? 'danger' : 'warning'"
            >
              <el-icon
                :size="20"
                :class="['bell-icon', { 'bell-shake': urgeOrderCount > 0 }]"
                @click="goOrders"
              >
                <Bell />
              </el-icon>
            </el-badge>
          </el-tooltip>

          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userAvatar">
                <el-icon :size="18"><UserFilled /></el-icon>
              </el-avatar>
              <span class="nickname">{{ userInfo.nickname || '商家' }}</span>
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
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { ElNotification } from 'element-plus'
import { useUserStore } from '@/store'
import { merchant as merchantApi, order as orderApi } from '@/api'
import {
  Shop, Fold, Expand, UserFilled, ArrowDown, User, SwitchButton,
  HomeFilled, Setting, Goods, List, Star, ChatDotRound, Bell,
  Document, Menu as MenuIcon, Grid, ShoppingCart, Location,
  DataAnalysis, Ticket, Warning, EditPen, Food, Connection
} from '@element-plus/icons-vue'

const router = useRouter()
const store = useUserStore()
const isCollapse = ref(false)

/* ==== 待处理 / 催单 提醒 ==== */
const merchantId = ref(null)
const pendingOrderCount = ref(0)
const urgeOrderCount = ref(0)
const bellTotal = computed(() => pendingOrderCount.value + urgeOrderCount.value)
const bellTip = computed(() => {
  const arr = []
  if (pendingOrderCount.value > 0) arr.push(`${pendingOrderCount.value} 个待接单`)
  if (urgeOrderCount.value > 0) arr.push(`${urgeOrderCount.value} 个催单`)
  return arr.join(' · ') || '暂无新提醒'
})
const knownUrgeMap = new Map() // orderId -> urgeCount

async function refreshBell() {
  if (!merchantId.value) return
  try {
    const res = await orderApi.getList({
      merchantId: merchantId.value,
      pageNum: 1,
      pageSize: 100
    })
    const d = res.data || res
    const list = d.records || d.list || []
    // 统计：status=1 待接单
    pendingOrderCount.value = list.filter(o => o.status === 1).length
    // 统计：所有处理中订单（1/2/3）的催单订单
    let urge = 0
    for (const o of list) {
      const cnt = o.urgeCount || 0
      if (cnt > 0 && o.status >= 1 && o.status <= 3) urge++
      // 检测新催单弹通知（仅当当前页面不是商家订单页时也提醒）
      if (cnt > 0) {
        const old = knownUrgeMap.get(o.id)
        if (old !== undefined && cnt > old && router.currentRoute.value.path !== '/merchant/orders') {
          ElNotification({
            title: '🔔 用户催单提醒',
            message: `订单 ${o.orderNo} 已被用户催单 ${cnt} 次，请尽快处理！`,
            type: 'warning',
            duration: 6000,
            position: 'top-right',
            onClick: () => router.push('/merchant/orders')
          })
        }
        knownUrgeMap.set(o.id, cnt)
      }
    }
    urgeOrderCount.value = urge
  } catch { /* 忽略 */ }
}

let pollTimer = null
function startPolling() {
  stopPolling()
  pollTimer = setInterval(refreshBell, 30_000)
}
function stopPolling() {
  if (pollTimer) { clearInterval(pollTimer); pollTimer = null }
}

function goOrders() { router.push('/merchant/orders') }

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
  'el-icon-star-off': 'Star',
  'el-icon-chat-dot-round': 'ChatDotRound',
  'el-icon-bell': 'Bell',
  'el-icon-document': 'Document',
  'el-icon-menu': 'Menu',
  'el-icon-s-grid': 'Grid',
  'el-icon-shopping-cart-2': 'ShoppingCart',
  'el-icon-location': 'Location',
  'el-icon-user': 'User',
  'el-icon-s-data': 'DataAnalysis',
  'el-icon-s-shop': 'Shop',
  'el-icon-s-ticket': 'Ticket',
  'el-icon-warning': 'Warning',
  'el-icon-edit': 'EditPen',
  'el-icon-user-solid': 'UserFilled',
  'el-icon-food': 'Food',
  'el-icon-s-tools': 'Setting',
  'el-icon-connection': 'Connection',
  'el-icon-s-cooperation': 'Connection'
}

const userInfo = computed(() => store.userInfo || {})
const menus = computed(() => store.menus || [])
const visibleMenus = computed(() => {
  return menus.value.filter(m => m.visible !== 0)
})
const userAvatar = computed(() => {
  const avatar = userInfo.value.avatar
  return avatar || ''
})

function getIcon(name) {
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
    router.push('/merchant/profile')
  } else if (command === 'logout') {
    store.logout()
  }
}

onMounted(async () => {
  if (!store.isMerchant) return
  try {
    const res = await merchantApi.getMine()
    merchantId.value = (res.data || res).id
    await refreshBell()
    startPolling()
  } catch { /* 忽略 */ }
})

onBeforeUnmount(() => {
  stopPolling()
})
</script>

<style scoped>
.merchant-layout {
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
  gap: 16px;
}

.bell-badge { display: inline-flex; align-items: center; }
.bell-icon {
  cursor: pointer;
  color: #606266;
  transition: color .2s, transform .2s;
}
.bell-icon:hover { color: #2d8cf0; transform: scale(1.1); }
.bell-shake {
  color: #f56c6c !important;
  animation: bell-shake 1.2s infinite;
  transform-origin: center top;
}
@keyframes bell-shake {
  0%, 100% { transform: rotate(0); }
  10%, 30% { transform: rotate(-15deg); }
  20%, 40% { transform: rotate(15deg); }
  50% { transform: rotate(0); }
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
