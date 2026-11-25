<template>
  <div class="user-theme user-layout">
    <header class="top-nav">
      <div class="nav-inner">
        <div class="nav-left" @click="$router.push('/user/home')">
          <span class="brand-emoji">🍱</span>
          <span class="site-title">饱饱外卖<small>YumYum</small></span>
        </div>
        <nav class="nav-center">
          <router-link
            v-for="item in menuItems"
            :key="item.path"
            :to="item.path"
            class="nav-link"
            :class="{ active: isActive(item.path) }"
          >
            <span class="nav-emoji">{{ item.emoji }}</span>
            <span>{{ item.label }}</span>
          </router-link>
        </nav>
        <div class="nav-right">
          <div class="balance-chip" v-if="userInfo.id" @click="$router.push('/user/profile?tab=wallet')">
            💰 <span>¥{{ Number(balance || 0).toFixed(2) }}</span>
          </div>
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="36" :src="userAvatar">
                <el-icon :size="20"><UserFilled /></el-icon>
              </el-avatar>
              <span class="nickname">{{ userInfo.nickname || '吃货' }}</span>
              <el-icon :size="12"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="wallet">
                  <el-icon><Wallet /></el-icon>我的钱包
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>
    <main class="main-content">
      <div class="content-wrapper">
        <router-view />
      </div>
    </main>
    <footer class="page-footer">
      <span>🍓 饱饱外卖 · 让每一餐都甜甜的 · {{ new Date().getFullYear() }}</span>
    </footer>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store'
import { balance as balanceApi } from '@/api'
import {
  UserFilled, ArrowDown, User, SwitchButton, Wallet
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const balance = ref(0)

const menuItems = [
  { path: '/user/home', label: '首页', emoji: '🏠' },
  { path: '/user/cart', label: '购物车', emoji: '🛒' },
  { path: '/user/orders', label: '订单', emoji: '📋' },
  { path: '/user/addresses', label: '地址', emoji: '📍' },
  { path: '/user/favorites', label: '收藏', emoji: '⭐' },
  { path: '/user/reviews', label: '评价', emoji: '✍️' },
  { path: '/user/complaints', label: '反馈', emoji: '📣' }
]

const userInfo = computed(() => store.userInfo || {})
const userAvatar = computed(() => userInfo.value.avatar || '')

function isActive(path) {
  if (path === '/user/home' && route.path.startsWith('/user/merchant/')) return true
  return route.path === path
}

async function loadBalance() {
  try {
    const res = await balanceApi.getBalance()
    balance.value = res.data?.balance ?? 0
  } catch (e) {
    balance.value = 0
  }
}

function handleCommand(cmd) {
  if (cmd === 'profile') router.push('/user/profile')
  else if (cmd === 'wallet') router.push('/user/profile?tab=wallet')
  else if (cmd === 'logout') store.logout()
}

onMounted(() => {
  if (store.userInfo?.id) loadBalance()
})

router.afterEach(() => {
  if (store.userInfo?.id) loadBalance()
})
</script>

<style scoped>
.user-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.top-nav {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: saturate(180%) blur(20px);
  -webkit-backdrop-filter: saturate(180%) blur(20px);
  border-bottom: 2px solid #ffe4ee;
  box-shadow: 0 6px 20px rgba(255, 77, 141, 0.08);
}
.nav-inner {
  max-width: 1280px;
  margin: 0 auto;
  height: 72px;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 0 24px;
}
.nav-left {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  flex-shrink: 0;
}
.brand-emoji {
  font-size: 32px;
  filter: drop-shadow(0 4px 8px rgba(255, 77, 141, .35));
  animation: bounce 2.5s infinite ease-in-out;
}
@keyframes bounce {
  0%,100% { transform: translateY(0) rotate(-3deg); }
  50%     { transform: translateY(-4px) rotate(3deg); }
}
.site-title {
  font-size: 22px;
  font-weight: 900;
  background: linear-gradient(135deg, #ff4d8d, #ff6b9d 60%, #00d9a3);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  letter-spacing: .5px;
}
.site-title small {
  display: block;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 2px;
  color: #ff6b9d;
  margin-top: -4px;
}

.nav-center {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 4px;
  flex-wrap: wrap;
}
.nav-link {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 999px;
  font-size: 14px;
  font-weight: 700;
  color: #6b5d7c;
  text-decoration: none;
  transition: all .2s ease;
  position: relative;
}
.nav-link:hover {
  color: #ff4d8d;
  background: #ffe4ee;
  transform: translateY(-2px);
}
.nav-link.active {
  color: #fff;
  background: linear-gradient(135deg, #ff4d8d, #ff6b9d);
  box-shadow: 0 6px 16px rgba(255, 77, 141, .4);
}
.nav-emoji { font-size: 16px; }

.nav-right {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-shrink: 0;
}
.balance-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  border-radius: 999px;
  background: linear-gradient(135deg, #ffd93d, #ffae00);
  color: #5a3d00;
  font-weight: 800;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(255, 174, 0, .35);
  transition: transform .2s;
}
.balance-chip:hover { transform: translateY(-2px) scale(1.03); }

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 12px 4px 4px;
  border-radius: 999px;
  background: #ffe4ee;
  transition: all .2s;
}
.user-info:hover { background: #ffd1e1; }
.nickname { font-size: 14px; font-weight: 700; color: #2c1f3d; }

.main-content {
  flex: 1;
  padding: 28px 0 40px;
}
.content-wrapper {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 24px;
}

.page-footer {
  text-align: center;
  padding: 24px 12px 32px;
  font-size: 13px;
  color: #b39bcb;
  font-weight: 600;
}
</style>
