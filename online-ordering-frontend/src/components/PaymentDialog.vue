<template>
  <el-dialog
    v-model="visible"
    width="420px"
    :show-close="false"
    :close-on-click-modal="false"
    :close-on-press-escape="!processing"
    custom-class="user-theme-dialog payment-dialog"
    align-center
  >
    <template #header>
      <div class="pay-header">
        <span class="pay-emoji">💳</span>
        <span>{{ title }}</span>
      </div>
    </template>

    <!-- 阶段 1: 输入支付密码 -->
    <div v-if="phase === 'input'" class="pay-body">
      <div class="amount-card">
        <div class="amount-label">{{ amountLabel }}</div>
        <div class="amount-num">¥<span>{{ Number(amount || 0).toFixed(2) }}</span></div>
        <div class="balance-line">💰 当前余额：¥{{ Number(balance || 0).toFixed(2) }}</div>
        <div v-if="merchantName" class="merchant-line">🏪 {{ merchantName }}</div>
      </div>

      <div class="pwd-section">
        <div class="pwd-label">请输入 6 位支付密码</div>
        <div class="pwd-boxes" @click="focusInput">
          <div
            v-for="i in 6"
            :key="i"
            class="pwd-box"
            :class="{ filled: payPwd.length >= i, focus: payPwd.length === i - 1 }"
          >
            <span v-if="payPwd.length >= i">●</span>
          </div>
        </div>
        <input
          ref="pwdInputRef"
          v-model="payPwd"
          type="password"
          inputmode="numeric"
          maxlength="6"
          class="hidden-input"
          @input="onInput"
        />
        <div v-if="errorMsg" class="error-msg">⚠️ {{ errorMsg }}</div>
      </div>

      <div class="pay-footer">
        <el-button @click="cancel">取消</el-button>
        <el-button type="primary" :disabled="payPwd.length < 6" @click="confirm">立即支付</el-button>
      </div>
    </div>

    <!-- 阶段 2: 支付中动画 -->
    <div v-else-if="phase === 'paying'" class="pay-body anim">
      <div class="loader-wrap">
        <div class="ring"></div>
        <div class="ring r2"></div>
        <div class="center-emoji">💸</div>
      </div>
      <div class="anim-tip">正在向收款方安全转账，请稍候...</div>
      <div class="anim-amount">¥{{ Number(amount || 0).toFixed(2) }}</div>
    </div>

    <!-- 阶段 3: 成功 -->
    <div v-else-if="phase === 'success'" class="pay-body anim">
      <div class="success-ring">
        <svg viewBox="0 0 52 52" class="success-svg">
          <circle cx="26" cy="26" r="24" fill="none" stroke="#00d9a3" stroke-width="3"/>
          <path fill="none" stroke="#00d9a3" stroke-width="4" stroke-linecap="round" d="M14 27l8 8 16-18"/>
        </svg>
      </div>
      <div class="success-tip">支付成功 🎉</div>
      <div class="success-amount">¥{{ Number(amount || 0).toFixed(2) }}</div>
      <div class="success-sub">2 秒后自动关闭</div>
    </div>

    <!-- 阶段 4: 失败 -->
    <div v-else-if="phase === 'fail'" class="pay-body anim">
      <div class="fail-ring">
        <span>✕</span>
      </div>
      <div class="fail-tip">{{ errorMsg || '支付失败' }}</div>
      <div class="pay-footer">
        <el-button @click="cancel">关闭</el-button>
        <el-button type="primary" @click="retry">重新输入</el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, watch, nextTick } from 'vue'

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  title: { type: String, default: '余额支付' },
  amountLabel: { type: String, default: '订单金额' },
  amount: { type: [Number, String], default: 0 },
  balance: { type: [Number, String], default: 0 },
  merchantName: { type: String, default: '' },
  // 当用户点击 "立即支付" 时调用，传入 (payPassword) => Promise
  // 抛出错误时本组件会显示失败状态
  onPay: { type: Function, required: true }
})
const emit = defineEmits(['update:modelValue', 'success', 'cancel'])

const visible = ref(props.modelValue)
const phase = ref('input') // input | paying | success | fail
const payPwd = ref('')
const errorMsg = ref('')
const processing = ref(false)
const pwdInputRef = ref(null)

watch(() => props.modelValue, async (v) => {
  visible.value = v
  if (v) {
    phase.value = 'input'
    payPwd.value = ''
    errorMsg.value = ''
    processing.value = false
    await nextTick()
    setTimeout(() => focusInput(), 300)
  }
})
watch(visible, (v) => emit('update:modelValue', v))

function focusInput() {
  pwdInputRef.value?.focus()
}
function onInput(e) {
  // 仅保留数字
  payPwd.value = (e.target.value || '').replace(/\D/g, '').slice(0, 6)
}

async function confirm() {
  if (payPwd.value.length < 6) return
  errorMsg.value = ''
  processing.value = true
  phase.value = 'paying'
  // 强制至少展示 1.5 秒动画，让支付看起来更"真实"
  const minDelay = new Promise((r) => setTimeout(r, 1500))
  try {
    await Promise.all([props.onPay(payPwd.value), minDelay])
    phase.value = 'success'
    emit('success')
    setTimeout(() => {
      visible.value = false
    }, 1800)
  } catch (e) {
    errorMsg.value = e?.message || e?.response?.data?.message || '支付失败'
    phase.value = 'fail'
  } finally {
    processing.value = false
  }
}
function retry() {
  payPwd.value = ''
  errorMsg.value = ''
  phase.value = 'input'
  nextTick(() => focusInput())
}
function cancel() {
  visible.value = false
  emit('cancel')
}
</script>

<style scoped>
.pay-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 17px;
  font-weight: 800;
}
.pay-emoji { font-size: 22px; }

.pay-body { padding: 4px 4px 0; }
.amount-card {
  background: linear-gradient(135deg, #ff4d8d 0%, #ff6b9d 100%);
  border-radius: 18px;
  padding: 18px 20px;
  color: #fff;
  text-align: center;
  box-shadow: 0 10px 24px rgba(255, 77, 141, .3);
  margin-bottom: 22px;
}
.amount-label { font-size: 12px; opacity: .85; }
.amount-num {
  font-size: 14px;
  margin-top: 4px;
  font-weight: 600;
}
.amount-num span {
  font-size: 38px;
  font-weight: 900;
  margin-left: 4px;
}
.balance-line, .merchant-line {
  margin-top: 8px;
  font-size: 13px;
  opacity: .9;
}

.pwd-section { padding: 0 4px; }
.pwd-label {
  font-size: 13px;
  color: #6b5d7c;
  margin-bottom: 10px;
  font-weight: 700;
  text-align: center;
}
.pwd-boxes {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 8px;
  cursor: pointer;
}
.pwd-box {
  height: 46px;
  border: 2px solid #ffd1e1;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: #ff4d8d;
  background: #fff;
  transition: all .15s;
}
.pwd-box.filled { border-color: #ff4d8d; background: #ffe4ee; }
.pwd-box.focus  { border-color: #ff4d8d; box-shadow: 0 0 0 2px #ffe4ee; }
.hidden-input {
  position: absolute;
  width: 1px; height: 1px;
  opacity: 0;
  pointer-events: none;
}

.error-msg {
  margin-top: 10px;
  color: #ff5a7a;
  font-size: 12px;
  text-align: center;
  font-weight: 700;
}

.pay-footer {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  margin-top: 24px;
}
.pay-footer .el-button { flex: 1; }

/* ===== 动画 ===== */
.anim {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px 0 10px;
}
.loader-wrap {
  position: relative;
  width: 110px;
  height: 110px;
  margin-bottom: 20px;
}
.ring, .ring.r2 {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  border: 4px solid transparent;
  border-top-color: #ff4d8d;
  border-right-color: #ff6b9d;
  animation: spin 1.1s linear infinite;
}
.ring.r2 {
  inset: 12px;
  border-top-color: #00d9a3;
  border-right-color: #4dabff;
  animation-duration: 1.5s;
  animation-direction: reverse;
}
.center-emoji {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
  animation: float 2s ease-in-out infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }
@keyframes float { 0%,100%{transform:translateY(0)} 50%{transform:translateY(-4px)} }

.anim-tip {
  font-size: 14px;
  color: #6b5d7c;
  font-weight: 700;
  margin-bottom: 8px;
}
.anim-amount {
  font-size: 24px;
  font-weight: 900;
  color: #ff4d8d;
}

/* 成功 */
.success-ring {
  width: 90px;
  height: 90px;
  margin-bottom: 16px;
  animation: pop .4s ease-out;
}
@keyframes pop { 0%{transform:scale(.4); opacity:0} 100%{transform:scale(1); opacity:1} }
.success-svg { width: 100%; height: 100%; }
.success-svg circle { stroke-dasharray: 160; stroke-dashoffset: 160; animation: draw .6s ease-out forwards; }
.success-svg path { stroke-dasharray: 60; stroke-dashoffset: 60; animation: draw .35s .55s ease-out forwards; }
@keyframes draw { to { stroke-dashoffset: 0; } }
.success-tip { font-size: 18px; font-weight: 800; color: #00d9a3; margin-bottom: 8px; }
.success-amount { font-size: 28px; font-weight: 900; color: #2c1f3d; margin-bottom: 6px; }
.success-sub { font-size: 12px; color: #b39bcb; }

/* 失败 */
.fail-ring {
  width: 84px;
  height: 84px;
  border-radius: 50%;
  background: #ffe4e8;
  color: #ff5a7a;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
  font-weight: 900;
  margin-bottom: 14px;
  animation: shake .5s ease-out;
}
@keyframes shake {
  0%,100% { transform: translateX(0); }
  20% { transform: translateX(-6px); }
  40% { transform: translateX(6px); }
  60% { transform: translateX(-4px); }
  80% { transform: translateX(4px); }
}
.fail-tip { font-size: 14px; color: #ff5a7a; font-weight: 700; margin-bottom: 8px; text-align: center; }
</style>
