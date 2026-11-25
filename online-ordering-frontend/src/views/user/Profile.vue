<template>
  <div class="profile-page">
    <div class="profile-card dopa-card">
      <div class="profile-header">
        <div class="avatar-section">
          <AvatarUpload v-model="profileForm.avatar" :width="'90px'" :height="'90px'" @update:modelValue="handleAvatarChange" />
          <p class="avatar-tip">点击更换</p>
        </div>
        <div class="header-info">
          <h2 class="name">{{ profileForm.nickname || accountInfo.username }}</h2>
          <p class="meta">@{{ accountInfo.username }} · {{ userTypeLabel }}</p>
          <div class="meta-row">
            <span class="meta-pill">💰 余额 ¥{{ Number(balance || 0).toFixed(2) }}</span>
            <span class="meta-pill mint" v-if="hasPayPwd">🔒 已设支付密码</span>
            <span class="meta-pill yellow" v-else>⚠️ 未设支付密码</span>
          </div>
        </div>
      </div>

      <el-tabs v-model="activeTab" class="profile-tabs">
        <!-- 个人信息 -->
        <el-tab-pane label="👤 个人信息" name="info">
          <el-form ref="profileRef" :model="profileForm" :rules="profileRules" label-width="90px" class="form-narrow">
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="profileForm.gender">
                <el-radio :value="0">未知</el-radio>
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveProfile">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 钱包 -->
        <el-tab-pane label="💰 我的钱包" name="wallet">
          <div class="wallet-card">
            <div class="wallet-balance">
              <div class="wb-label">账户余额</div>
              <div class="wb-num">¥<span>{{ Number(balance || 0).toFixed(2) }}</span></div>
              <div class="wb-actions">
                <el-button type="warning" size="large" @click="rechargeVisible = true">+ 立即充值</el-button>
              </div>
            </div>
            <div class="wallet-tip">
              💡 余额可直接用于下单支付，安全便捷～
            </div>
          </div>

          <h3 class="sub-title">📊 余额流水</h3>
          <el-empty v-if="!logs.length" description="暂无流水" />
          <div v-else class="logs-list">
            <div v-for="log in logs" :key="log.id" class="log-item">
              <div class="log-icon" :class="`t${log.type}`">
                {{ logIconEmoji(log.type) }}
              </div>
              <div class="log-info">
                <div class="log-title">{{ log.typeName || logTypeLabel(log.type) }}</div>
                <div class="log-sub">
                  {{ log.remark || '-' }}
                  <span v-if="log.relatedOrderId">· 订单 #{{ log.relatedOrderId }}</span>
                </div>
                <div class="log-time">{{ formatDateTime(log.createTime) }}</div>
              </div>
              <div class="log-amount" :class="{ income: Number(log.amount) > 0 }">
                {{ Number(log.amount) > 0 ? '+' : '' }}¥{{ Number(log.amount).toFixed(2) }}
              </div>
            </div>
          </div>
        </el-tab-pane>

        <!-- 安全：登录密码 + 支付密码 -->
        <el-tab-pane label="🔒 账户与安全" name="security">
          <h3 class="sub-title">登录密码</h3>
          <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="110px" class="form-narrow">
            <el-form-item label="旧密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入旧密码" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSavePassword">保存</el-button>
            </el-form-item>
          </el-form>

          <el-divider />
          <h3 class="sub-title">支付密码 {{ hasPayPwd ? '（已设置）' : '（未设置）' }}</h3>
          <el-form ref="payPwdRef" :model="payPwdForm" :rules="payPwdRules" label-width="110px" class="form-narrow">
            <el-form-item label="登录密码" prop="loginPassword">
              <el-input v-model="payPwdForm.loginPassword" type="password" show-password placeholder="请输入登录密码用于身份确认" />
            </el-form-item>
            <el-form-item label="支付密码" prop="payPassword">
              <el-input v-model="payPwdForm.payPassword" type="password" show-password placeholder="6 位数字" maxlength="6" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSetPayPwd">{{ hasPayPwd ? '重置支付密码' : '立即设置' }}</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 账号信息 -->
        <el-tab-pane label="📑 账号信息" name="account">
          <el-descriptions :column="1" border class="form-narrow">
            <el-descriptions-item label="用户名">{{ accountInfo.username }}</el-descriptions-item>
            <el-descriptions-item label="用户类型">{{ userTypeLabel }}</el-descriptions-item>
            <el-descriptions-item label="角色">{{ accountInfo.roleName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ formatDateTime(accountInfo.createTime) }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 充值弹窗 -->
    <el-dialog
      v-model="rechargeVisible"
      title="💳 账户充值"
      width="460px"
      custom-class="user-theme-dialog"
      @close="resetRecharge"
    >
      <div class="recharge-pick">
        <div
          v-for="amt in [10, 50, 100, 200, 500, 1000]"
          :key="amt"
          class="amt-card"
          :class="{ active: rechargeForm.amount == amt }"
          @click="rechargeForm.amount = amt"
        >
          ¥{{ amt }}
        </div>
      </div>
      <el-input v-model.number="rechargeForm.amount" placeholder="或输入自定义金额" class="custom-amt">
        <template #prepend>¥</template>
      </el-input>
      <el-input
        v-model="rechargeForm.loginPassword"
        type="password"
        show-password
        placeholder="请输入登录密码确认"
        class="custom-amt"
      />
      <template #footer>
        <el-button @click="rechargeVisible = false">取消</el-button>
        <el-button type="primary" :loading="rechargeLoading" @click="startRecharge">
          🚀 模拟扫码支付 ¥{{ Number(rechargeForm.amount || 0).toFixed(2) }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 模拟"扫码"动画弹窗 -->
    <el-dialog
      v-model="qrVisible"
      width="380px"
      :show-close="false"
      :close-on-click-modal="false"
      custom-class="user-theme-dialog"
    >
      <template #header>
        <span style="color:#fff;font-weight:800;font-size:16px">📱 模拟扫码充值</span>
      </template>
      <div class="qr-wrap">
        <div class="qr-code">
          <div class="qr-grid">
            <div v-for="i in 81" :key="i" class="qr-cell" :class="{ on: qrPattern[i-1] }"></div>
          </div>
          <div class="qr-scanline"></div>
        </div>
        <p class="qr-tip">📱 请使用手机扫描二维码完成支付...</p>
        <p class="qr-amt">¥{{ Number(rechargeForm.amount || 0).toFixed(2) }}</p>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute } from 'vue-router'
import { auth, balance as balanceApi } from '@/api'
import { useUserStore } from '@/store'
import { formatDateTime } from '@/utils/date'
import AvatarUpload from '@/components/AvatarUpload.vue'

const store = useUserStore()
const route = useRoute()
const activeTab = ref('info')

watch(() => route.query.tab, (t) => { if (t) activeTab.value = String(t) }, { immediate: true })

/* ============ 个人信息 ============ */
const profileRef = ref(null)
const profileForm = reactive({ avatar: '', nickname: '', phone: '', email: '', gender: 0 })
const profileRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}
async function handleAvatarChange(avatarUrl) {
  await auth.updateProfile({ avatar: avatarUrl })
  store.setUserInfo({ ...store.userInfo, avatar: avatarUrl })
}
async function handleSaveProfile() {
  await profileRef.value.validate()
  await auth.updateProfile(profileForm)
  ElMessage.success('保存成功')
  store.setUserInfo({ ...store.userInfo, ...profileForm })
}

/* ============ 修改登录密码 ============ */
const pwdRef = ref(null)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const validateConfirm = (_r, v, cb) => v !== pwdForm.newPassword ? cb(new Error('两次输入的密码不一致')) : cb()
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不少于 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}
async function handleSavePassword() {
  await pwdRef.value.validate()
  await auth.updatePassword(pwdForm)
  ElMessage.success('密码修改成功')
  Object.assign(pwdForm, { oldPassword: '', newPassword: '', confirmPassword: '' })
}

/* ============ 支付密码 ============ */
const payPwdRef = ref(null)
const payPwdForm = reactive({ loginPassword: '', payPassword: '' })
const payPwdRules = {
  loginPassword: [{ required: true, message: '请输入登录密码', trigger: 'blur' }],
  payPassword: [
    { required: true, message: '请输入支付密码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '支付密码必须为 6 位数字', trigger: 'blur' }
  ]
}
async function handleSetPayPwd() {
  await payPwdRef.value.validate()
  await balanceApi.setPayPassword(payPwdForm)
  ElMessage.success('支付密码设置成功')
  Object.assign(payPwdForm, { loginPassword: '', payPassword: '' })
  fetchBalance()
}

/* ============ 钱包 ============ */
const balance = ref(0)
const hasPayPwd = ref(false)
const logs = ref([])
async function fetchBalance() {
  const res = await balanceApi.getBalance()
  balance.value = res.data?.balance ?? 0
  hasPayPwd.value = !!res.data?.hasPayPassword
}
async function fetchLogs() {
  const res = await balanceApi.getLogs()
  logs.value = res.data || []
}
function logTypeLabel(t) {
  return { 1: '充值', 2: '消费', 3: '退款', 4: '调整' }[t] || '其他'
}
function logIconEmoji(t) {
  return { 1: '💳', 2: '🛒', 3: '↩️', 4: '⚙️' }[t] || '💱'
}

/* ============ 充值弹窗 ============ */
const rechargeVisible = ref(false)
const rechargeForm = reactive({ amount: 100, loginPassword: '' })
const rechargeLoading = ref(false)
const qrVisible = ref(false)
const qrPattern = ref(Array.from({ length: 81 }, () => Math.random() > 0.5))

function resetRecharge() {
  rechargeForm.loginPassword = ''
}

async function startRecharge() {
  if (!rechargeForm.amount || rechargeForm.amount <= 0) {
    ElMessage.warning('请选择或输入充值金额')
    return
  }
  if (!rechargeForm.loginPassword) {
    ElMessage.warning('请输入登录密码确认')
    return
  }
  rechargeLoading.value = true
  // 1. 弹出扫码动画 1.5s
  qrVisible.value = true
  await new Promise(r => setTimeout(r, 1800))
  try {
    await balanceApi.recharge({
      amount: Number(rechargeForm.amount),
      loginPassword: rechargeForm.loginPassword
    })
    qrVisible.value = false
    rechargeVisible.value = false
    ElMessage.success(`充值成功 ¥${Number(rechargeForm.amount).toFixed(2)}`)
    await Promise.all([fetchBalance(), fetchLogs()])
  } catch (e) {
    qrVisible.value = false
    // 错误已被 axios 拦截器提示
  } finally {
    rechargeLoading.value = false
  }
}

/* ============ 账号信息 ============ */
const accountInfo = reactive({ username: '', userType: '', roleName: '', createTime: '' })
const userTypeMap = { 1: '普通用户', 2: '商家', 3: '管理员' }
const userTypeLabel = computed(() => userTypeMap[accountInfo.userType] || accountInfo.userType || '-')

onMounted(async () => {
  const res = await auth.getInfo()
  const info = res.data || {}
  Object.assign(profileForm, {
    avatar: info.avatar || '',
    nickname: info.nickname || '',
    phone: info.phone || '',
    email: info.email || '',
    gender: info.gender ?? 0
  })
  Object.assign(accountInfo, {
    username: info.username || '',
    userType: info.userType || '',
    roleName: info.roleName || '',
    createTime: info.createTime || ''
  })
  await fetchBalance()
  await fetchLogs()
})
</script>

<style scoped>
.profile-page { max-width: 880px; margin: 0 auto; }
.profile-card { padding: 24px !important; }

.profile-header {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 0 0 24px;
  border-bottom: 2px dashed #ffe4ee;
  margin-bottom: 18px;
}
.avatar-section { text-align: center; }
.avatar-tip { font-size: 12px; color: #b39bcb; margin-top: 6px; }
.header-info { flex: 1; }
.name {
  font-size: 22px;
  font-weight: 900;
  color: #2c1f3d;
  margin: 0 0 4px;
}
.meta { color: #6b5d7c; font-size: 13px; margin: 0 0 10px; font-weight: 600; }
.meta-row { display: flex; gap: 8px; flex-wrap: wrap; }
.meta-pill {
  padding: 4px 12px;
  border-radius: 999px;
  background: #ffe4ee;
  color: #ff4d8d;
  font-size: 12px;
  font-weight: 700;
}
.meta-pill.mint   { background: #d4faec; color: #00b88a; }
.meta-pill.yellow { background: #fff8d6; color: #b88600; }

.profile-tabs { margin-top: 8px; }
.form-narrow { max-width: 480px; margin: 0 auto; }
.sub-title {
  font-size: 16px;
  font-weight: 800;
  color: #2c1f3d;
  margin: 0 0 14px;
}

/* 钱包 */
.wallet-card {
  background: linear-gradient(135deg, #ff4d8d 0%, #ff6b9d 60%, #00d9a3 100%);
  border-radius: 22px;
  padding: 24px;
  color: #fff;
  margin-bottom: 22px;
  box-shadow: 0 14px 36px rgba(255, 77, 141, .35);
  position: relative;
  overflow: hidden;
}
.wallet-card::before {
  content: "💎";
  position: absolute;
  font-size: 200px;
  right: -40px; top: -40px;
  opacity: .12;
  transform: rotate(15deg);
}
.wallet-balance { position: relative; z-index: 1; }
.wb-label { font-size: 13px; opacity: .85; }
.wb-num {
  font-size: 14px;
  font-weight: 600;
  margin: 6px 0 18px;
}
.wb-num span {
  font-size: 42px;
  font-weight: 900;
  margin-left: 4px;
  letter-spacing: 1px;
}
.wallet-tip { margin-top: 12px; font-size: 12px; opacity: .85; }

/* 流水 */
.logs-list { display: flex; flex-direction: column; gap: 8px; }
.log-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px 16px;
  background: #fff7f3;
  border-radius: 14px;
  border: 2px dashed #ffe4ee;
}
.log-icon {
  width: 44px; height: 44px;
  border-radius: 14px;
  display: flex; align-items: center; justify-content: center;
  font-size: 20px;
  background: #ffe4ee;
  color: #ff4d8d;
}
.log-icon.t1 { background: #d4faec; color: #00b88a; }
.log-icon.t2 { background: #ffe4ee; color: #ff4d8d; }
.log-icon.t3 { background: #dcefff; color: #2c8fe6; }
.log-icon.t4 { background: #fff8d6; color: #b88600; }
.log-info { flex: 1; min-width: 0; }
.log-title { font-size: 14px; font-weight: 700; color: #2c1f3d; }
.log-sub { font-size: 12px; color: #6b5d7c; margin-top: 2px; }
.log-time { font-size: 11px; color: #b39bcb; margin-top: 4px; }
.log-amount {
  font-size: 16px;
  font-weight: 900;
  color: #ff5a7a;
  white-space: nowrap;
}
.log-amount.income { color: #00b88a; }

/* 充值 */
.recharge-pick {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-bottom: 14px;
}
.amt-card {
  background: #fff7f3;
  border: 2px solid #ffe4ee;
  border-radius: 14px;
  text-align: center;
  padding: 14px 0;
  font-size: 18px;
  font-weight: 800;
  color: #ff4d8d;
  cursor: pointer;
  transition: all .2s;
}
.amt-card:hover { transform: translateY(-2px); border-color: #ff4d8d; }
.amt-card.active {
  background: linear-gradient(135deg, #ff4d8d, #ff6b9d);
  color: #fff;
  border-color: #ff4d8d;
  box-shadow: 0 6px 16px rgba(255, 77, 141, .35);
}
.custom-amt { margin-bottom: 12px; }

/* 模拟二维码 */
.qr-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 14px 0;
}
.qr-code {
  width: 200px; height: 200px;
  background: #fff;
  border: 8px solid #2c1f3d;
  border-radius: 12px;
  position: relative;
  overflow: hidden;
  padding: 10px;
}
.qr-grid {
  display: grid;
  grid-template-columns: repeat(9, 1fr);
  width: 100%; height: 100%;
}
.qr-cell { background: #fff; }
.qr-cell.on { background: #2c1f3d; }
.qr-scanline {
  position: absolute;
  left: 0; right: 0; top: 0;
  height: 4px;
  background: linear-gradient(90deg, transparent, #00d9a3, transparent);
  box-shadow: 0 0 14px #00d9a3;
  animation: scan 1.5s ease-in-out infinite alternate;
}
@keyframes scan { to { top: calc(100% - 4px); } }
.qr-tip { font-size: 13px; color: #6b5d7c; margin: 14px 0 4px; font-weight: 700; }
.qr-amt { font-size: 22px; color: #ff4d8d; font-weight: 900; margin: 0; }
</style>
