<template>
  <div class="cart-page">
    <h2 class="dopa-section-title">🛒 我的购物车</h2>

    <!-- 空状态 -->
    <div v-if="!loading && !cartItems.length" class="empty-card dopa-card">
      <div class="empty-emoji">🥡</div>
      <p>购物车空空如也，先去挑点好吃的吧～</p>
      <el-button type="primary" @click="$router.push('/user/home')">去逛逛</el-button>
    </div>

    <!-- 商家分组 -->
    <div v-loading="loading" v-if="cartItems.length">
      <div
        v-for="g in groupList"
        :key="g.merchantId"
        class="dopa-card group-card"
      >
        <div class="group-header">
          <span class="shop-emoji">🏪</span>
          <span class="group-name">{{ g.merchantName }}</span>
          <span class="group-count">{{ g.items.length }} 件商品</span>
        </div>

        <div v-for="item in g.items" :key="item.id" class="cart-item">
          <div class="item-img">
            <img v-if="item.dishImage" :src="item.dishImage" :alt="item.dishName"/>
            <div v-else class="img-fallback">🍱</div>
          </div>
          <div class="item-info">
            <div class="item-name">{{ item.dishName }}</div>
            <div class="item-price">¥{{ Number(item.dishPrice || 0).toFixed(2) }}</div>
          </div>
          <el-input-number
            v-model="item.quantity"
            :min="1"
            :max="99"
            size="small"
            @change="(val) => handleQuantityChange(item, val)"
          />
          <div class="item-subtotal">¥{{ (item.dishPrice * item.quantity).toFixed(2) }}</div>
          <el-button type="danger" text :icon="Delete" @click="handleDelete(item)" />
        </div>

        <!-- 商家费率信息 -->
        <div class="merchant-fee">
          <div class="fee-row">
            <span>🍽️ 商品小计</span>
            <span class="fee-value">¥{{ g.subtotal.toFixed(2) }}</span>
          </div>
          <div class="fee-row">
            <span>🚴 配送费</span>
            <span class="fee-value">¥{{ Number(g.deliveryFee).toFixed(2) }}</span>
          </div>
          <div class="fee-row">
            <span>💰 起送价</span>
            <span class="fee-value">¥{{ Number(g.minPrice).toFixed(2) }}</span>
          </div>
          <div v-if="g.subtotal < g.minPrice" class="fee-warn">
            ⚠️ 还差 <b>¥{{ (g.minPrice - g.subtotal).toFixed(2) }}</b> 即可起送
          </div>
          <div v-else class="fee-ok">
            ✅ 已达起送，合计 <b>¥{{ (g.subtotal + Number(g.deliveryFee)).toFixed(2) }}</b>
          </div>
        </div>

        <!-- 该商家的提交按钮 -->
        <div class="group-action">
          <el-button
            type="primary"
            size="large"
            class="submit-btn"
            :disabled="g.subtotal < g.minPrice"
            @click="handleSubmitGroup(g)"
          >
            🚀 结算该商家 (¥{{ (g.subtotal + Number(g.deliveryFee)).toFixed(2) }})
          </el-button>
        </div>
      </div>
    </div>

    <!-- 底部地址 / 备注栏 -->
    <div v-if="cartItems.length" class="settle-bar">
      <div class="settle-grid">
        <div class="settle-block address-block">
          <div class="block-label">📍 收货地址</div>
          <el-select
            v-model="selectedAddressId"
            placeholder="请选择收货地址"
            class="addr-select"
            popper-class="addr-popper"
          >
            <el-option
              v-for="addr in addresses"
              :key="addr.id"
              :label="addrLabel(addr)"
              :value="addr.id"
            />
            <template #empty>
              <div class="addr-empty">
                还没有收货地址，
                <el-link type="primary" @click="$router.push('/user/addresses')">去添加</el-link>
              </div>
            </template>
          </el-select>
        </div>
        <div class="settle-block remark-block">
          <div class="block-label">💬 备注</div>
          <el-input v-model="remark" placeholder="不要葱、少冰..." />
        </div>
        <div class="settle-block balance-block">
          <div class="block-label">💳 当前余额</div>
          <div class="balance-num">¥{{ Number(userBalance).toFixed(2) }}</div>
        </div>
      </div>
      <p class="settle-tip">
        💡 多商家请分别结算，确保每家都达到起送价
      </p>
    </div>

    <!-- 拟真支付弹窗 -->
    <PaymentDialog
      v-model="payDialogVisible"
      title="余额支付"
      amount-label="订单金额"
      :amount="payAmount"
      :balance="userBalance"
      :merchant-name="currentMerchantName"
      :on-pay="onPay"
      @cancel="payDialogVisible = false"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import { cart, address, order, balance as balanceApi, merchant as merchantApi } from '@/api'
import PaymentDialog from '@/components/PaymentDialog.vue'

const router = useRouter()

const loading = ref(false)
const cartItems = ref([])
const addresses = ref([])
const selectedAddressId = ref(null)
const remark = ref('')
const userBalance = ref(0)
const hasPayPwd = ref(true)

const payDialogVisible = ref(false)
const currentOrderId = ref(null)
const currentMerchantName = ref('')
const payAmount = ref(0)

/** 商家维度信息缓存 { merchantId: { storeName, minPrice, deliveryFee } } */
const merchantMap = ref({})

/** 分组后的购物车数据 */
const groupList = computed(() => {
  const map = {}
  for (const item of cartItems.value) {
    const mid = item.merchantId
    if (!map[mid]) {
      const info = merchantMap.value[mid] || {}
      map[mid] = {
        merchantId: mid,
        merchantName: item.merchantName || info.storeName || '未知商家',
        minPrice: info.minPrice ?? 0,
        deliveryFee: info.deliveryFee ?? 0,
        items: [],
        subtotal: 0
      }
    }
    map[mid].items.push(item)
    map[mid].subtotal += Number(item.dishPrice || 0) * Number(item.quantity || 0)
  }
  return Object.values(map)
})

function addrLabel(a) {
  return `${a.contactName} ${a.contactPhone} | ${a.address}${a.detailAddress || ''}` +
    (a.isDefault === 1 ? '  ⭐默认' : '')
}

async function fetchCart() {
  loading.value = true
  try {
    const res = await cart.getList()
    cartItems.value = res.data || []
    await loadMerchants()
  } finally {
    loading.value = false
  }
}

/** 拉取购物车涉及到的商家信息 */
async function loadMerchants() {
  const ids = [...new Set(cartItems.value.map(i => i.merchantId))]
  const missing = ids.filter(id => !merchantMap.value[id])
  if (!missing.length) return
  await Promise.all(missing.map(async id => {
    try {
      const res = await merchantApi.getById(id)
      const d = res.data || {}
      merchantMap.value[id] = {
        storeName: d.storeName || d.name || '',
        minPrice: d.minPrice ?? 0,
        deliveryFee: d.deliveryFee ?? 0
      }
    } catch {
      merchantMap.value[id] = { storeName: '', minPrice: 0, deliveryFee: 0 }
    }
  }))
}

async function fetchAddresses() {
  try {
    const res = await address.getList()
    const list = res.data || []
    addresses.value = list
    const def = list.find(a => a.isDefault === 1)
    if (def) selectedAddressId.value = def.id
    else if (list.length) selectedAddressId.value = list[0].id
  } catch { /* 忽略 */ }
}

async function fetchBalance() {
  try {
    const res = await balanceApi.getBalance()
    userBalance.value = res.data?.balance ?? 0
    hasPayPwd.value = !!res.data?.hasPayPassword
  } catch { /* 忽略 */ }
}

async function handleQuantityChange(item, val) {
  try { await cart.updateQuantity(item.id, val) } catch { fetchCart() }
}

async function handleDelete(item) {
  await ElMessageBox.confirm(`确定从购物车删除 "${item.dishName}" 吗？`, '提示', { type: 'warning' })
  await cart.deleteById(item.id)
  ElMessage.success('已删除')
  fetchCart()
}

async function handleSubmitGroup(g) {
  if (!selectedAddressId.value) {
    ElMessage.warning('请先选择收货地址')
    return
  }
  if (g.subtotal < g.minPrice) {
    ElMessage.warning(`未达起送价 ¥${Number(g.minPrice).toFixed(2)}`)
    return
  }
  if (!hasPayPwd.value) {
    await ElMessageBox.confirm(
      '您还没有设置支付密码，无法完成支付，是否前往设置？',
      '需要支付密码',
      { confirmButtonText: '去设置', cancelButtonText: '取消', type: 'warning' }
    )
    router.push('/user/profile?tab=security')
    return
  }
  const total = g.subtotal + Number(g.deliveryFee)
  if (Number(userBalance.value) < total) {
    await ElMessageBox.confirm(
      `当前余额 ¥${Number(userBalance.value).toFixed(2)} 不足以支付 ¥${total.toFixed(2)}，是否前往充值？`,
      '余额不足',
      { confirmButtonText: '去充值', cancelButtonText: '取消', type: 'warning' }
    )
    router.push('/user/profile?tab=wallet')
    return
  }

  let orderRes
  try {
    orderRes = await order.create({
      merchantId: g.merchantId,
      addressId: selectedAddressId.value,
      remark: remark.value || undefined
    })
  } catch (e) {
    return
  }
  currentOrderId.value = orderRes.data?.id
  currentMerchantName.value = g.merchantName
  payAmount.value = Number(orderRes.data?.payAmount ?? total)
  payDialogVisible.value = true
}

async function onPay(payPassword) {
  if (!currentOrderId.value) throw new Error('订单异常')
  try {
    await order.pay(currentOrderId.value, payPassword)
  } catch (e) {
    const msg = e?.response?.data?.message || e?.message || '支付失败'
    throw new Error(msg)
  }
  await fetchBalance()
  ElMessage.success('支付成功，订单已提交')
  setTimeout(() => router.push('/user/orders'), 1000)
}

onMounted(() => {
  fetchCart()
  fetchAddresses()
  fetchBalance()
})
</script>

<style scoped>
.cart-page { padding-bottom: 160px; }

.empty-card {
  text-align: center;
  padding: 60px 24px;
}
.empty-emoji { font-size: 80px; margin-bottom: 12px; }
.empty-card p { color: #6b5d7c; margin-bottom: 18px; font-weight: 600; }

/* 商家分组 */
.group-card { padding: 0 !important; margin-bottom: 18px; overflow: hidden; }
.group-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 20px;
  background: linear-gradient(135deg, #ffe4ee 0%, #fff8d6 100%);
  border-bottom: 2px dashed #ffd1e1;
}
.shop-emoji { font-size: 22px; }
.group-name { font-size: 16px; font-weight: 800; color: #2c1f3d; flex: 1; }
.group-count { font-size: 12px; color: #ff4d8d; font-weight: 700; }

/* 商品行 */
.cart-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 20px;
  border-bottom: 1px dashed #ffe4ee;
}
.cart-item:last-child { border-bottom: none; }
.item-img {
  width: 64px; height: 64px;
  border-radius: 14px;
  overflow: hidden;
  flex-shrink: 0;
  background: #ffe4ee;
  display: flex; align-items: center; justify-content: center;
}
.item-img img { width: 100%; height: 100%; object-fit: cover; }
.img-fallback { font-size: 32px; }
.item-info { flex: 1; min-width: 0; }
.item-name {
  font-size: 14px;
  font-weight: 700;
  color: #2c1f3d;
  margin-bottom: 4px;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.item-price { font-size: 14px; font-weight: 800; color: #ff4d8d; }
.item-subtotal {
  min-width: 90px;
  text-align: right;
  font-size: 16px;
  font-weight: 800;
  color: #ff4d8d;
}

/* 商家费率信息 */
.merchant-fee {
  background: linear-gradient(135deg, #fff5fa 0%, #f0fff8 100%);
  padding: 14px 20px;
  border-top: 2px dashed #ffe4ee;
}
.fee-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: #6b5d7c;
  margin-bottom: 6px;
  font-weight: 600;
}
.fee-value { color: #2c1f3d; font-weight: 800; }
.fee-warn {
  margin-top: 8px;
  padding: 8px 12px;
  background: #fff5e6;
  color: #d4a300;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 700;
  border-left: 3px solid #ffd93d;
}
.fee-warn b { color: #ff4d8d; padding: 0 2px; }
.fee-ok {
  margin-top: 8px;
  padding: 8px 12px;
  background: #e0fff5;
  color: #00b88a;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 700;
  border-left: 3px solid #00d9a3;
}
.fee-ok b { color: #00b88a; padding: 0 2px; }

.group-action {
  padding: 14px 20px 18px;
  background: #fff;
}
.submit-btn {
  width: 100%;
  height: 48px !important;
  font-size: 15px !important;
  letter-spacing: 1px !important;
}
.submit-btn:disabled {
  opacity: .55;
  cursor: not-allowed !important;
}

/* 底部信息栏（地址/备注/余额） */
.settle-bar {
  position: sticky;
  bottom: 16px;
  margin-top: 20px;
  z-index: 20;
}
.settle-grid {
  background: #fff;
  border-radius: 22px;
  padding: 16px 20px;
  box-shadow: 0 14px 36px rgba(255, 77, 141, .25);
  border: 3px solid #ffe4ee;
  display: grid;
  grid-template-columns: 2fr 1.6fr 1fr;
  align-items: end;
  gap: 16px;
}
.settle-block { display: flex; flex-direction: column; gap: 6px; }
.block-label { font-size: 12px; color: #6b5d7c; font-weight: 700; }
.balance-num { font-size: 22px; font-weight: 900; color: #00b88a; }
.addr-select { width: 100%; }
.addr-empty { padding: 12px; text-align: center; color: #909399; font-size: 13px; }
.settle-tip {
  margin: 8px 0 0;
  padding-left: 4px;
  font-size: 12px;
  color: #b39bcb;
  font-weight: 600;
}

@media (max-width: 760px) {
  .settle-grid { grid-template-columns: 1fr; }
}
</style>
