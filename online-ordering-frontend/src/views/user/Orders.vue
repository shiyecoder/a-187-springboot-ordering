<template>
  <div class="orders-page">
    <h2 class="dopa-section-title">📋 我的订单</h2>

    <div class="dopa-card filter-card">
      <el-input
        v-model="queryParams.orderNo"
        placeholder="🔍 搜索订单号"
        clearable
        class="filter-input"
        @keyup.enter="handleSearch"
      />
      <div class="status-tabs">
        <button
          v-for="tab in statusTabs"
          :key="String(tab.value)"
          class="tab-btn"
          :class="{ active: queryParams.status === tab.value }"
          @click="selectTab(tab.value)"
        >
          <span class="tab-emoji">{{ tab.emoji }}</span>{{ tab.label }}
        </button>
      </div>
    </div>

    <div v-loading="loading" class="order-list">
      <div v-if="!loading && !orders.length" class="empty-card dopa-card">
        <div class="empty-emoji">📭</div>
        <p>暂无订单，去下单吧～</p>
        <el-button type="primary" @click="$router.push('/user/home')">去逛逛</el-button>
      </div>

      <div v-for="item in orders" :key="item.id" class="order-card dopa-card">
        <div class="order-top">
          <div class="merchant-info">
            <span class="shop-emoji">🏪</span>
            <span class="merchant-name">{{ item.merchantName || '商家' }}</span>
            <span class="order-no">#{{ item.orderNo }}</span>
          </div>
          <span class="status-tag" :class="`s${item.status}`">
            {{ statusLabel(item.status) }}
          </span>
        </div>

        <div class="dish-list">
          <div v-for="d in (item.orderItems || [])" :key="d.id" class="dish-row">
            <div class="dish-thumb">
              <img v-if="d.dishImage" :src="d.dishImage" :alt="d.dishName"/>
              <span v-else>🍽️</span>
            </div>
            <span class="dish-name">{{ d.dishName }}</span>
            <span class="dish-qty">x{{ d.quantity }}</span>
            <span class="dish-price">¥{{ Number(d.price || 0).toFixed(2) }}</span>
          </div>
          <div v-if="!(item.orderItems && item.orderItems.length)" class="no-items">
            （无明细）
          </div>
        </div>

        <div class="order-bottom">
          <div class="order-amount">
            实付 <b>¥{{ Number(item.payAmount || item.totalAmount || 0).toFixed(2) }}</b>
            <span class="time-line">⏰ {{ formatDateTime(item.createTime) }}</span>
          </div>
          <div class="order-actions">
            <el-button size="small" @click="showDetail(item)">详情</el-button>
            <template v-if="item.status === 0">
              <el-button type="primary" size="small" @click="showPayDialog(item)">立即支付</el-button>
              <el-button type="danger" size="small" plain @click="showCancelDialog(item)">取消</el-button>
            </template>
            <template v-if="item.status === 1">
              <el-button type="warning" size="small" plain @click="handleUrge(item)">催单</el-button>
              <el-button type="danger" size="small" plain @click="showCancelDialog(item)">取消</el-button>
            </template>
            <template v-if="item.status === 2">
              <el-button type="warning" size="small" plain @click="handleUrge(item)">催单</el-button>
            </template>
            <template v-if="item.status === 3">
              <el-button type="success" size="small" @click="handleComplete(item)">确认收货</el-button>
            </template>
            <template v-if="item.status === 4 && !item.reviewed">
              <el-button class="review-btn" size="small" @click="showReviewDialog(item)">✍️ 去评价</el-button>
            </template>
            <template v-if="item.status === 4 && item.reviewed">
              <span class="reviewed-tag">✓ 已评价</span>
            </template>
          </div>
        </div>
      </div>
    </div>

    <div v-if="total > 0" class="pagination-wrap">
      <el-pagination
        v-model:current-page="queryParams.pageNum"
        v-model:page-size="queryParams.pageSize"
        :total="total"
        :page-sizes="[5, 10, 20]"
        layout="total, sizes, prev, pager, next"
        background
        @size-change="fetchOrders"
        @current-change="fetchOrders"
      />
    </div>

    <!-- 订单详情 -->
    <el-dialog
      v-model="detailVisible"
      title="📦 订单详情"
      width="640px"
      custom-class="user-theme-dialog"
    >
      <div class="detail-status">
        <span class="status-tag" :class="`s${currentOrder.status}`">
          {{ statusLabel(currentOrder.status) }}
        </span>
        <span v-if="currentOrder.refunded === 1" class="status-tag s6">已退款</span>
      </div>
      <el-descriptions :column="2" border size="small" class="detail-desc">
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="商家">{{ currentOrder.merchantName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ currentOrder.contactName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentOrder.contactPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">
          {{ currentOrder.deliveryAddress || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="商品总额">¥{{ Number(currentOrder.totalAmount || 0).toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="配送费">¥{{ Number(currentOrder.deliveryFee || 0).toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">
          <b style="color:#ff4d8d">¥{{ Number(currentOrder.payAmount || 0).toFixed(2) }}</b>
        </el-descriptions-item>
        <el-descriptions-item label="备注">{{ currentOrder.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ formatDateTime(currentOrder.createTime) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ formatDateTime(currentOrder.payTime) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="配送时间">{{ formatDateTime(currentOrder.deliveryTime) || '-' }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ formatDateTime(currentOrder.completeTime) || '-' }}</el-descriptions-item>
        <el-descriptions-item v-if="currentOrder.cancelTime" label="取消时间">
          {{ formatDateTime(currentOrder.cancelTime) }}
        </el-descriptions-item>
        <el-descriptions-item v-if="currentOrder.cancelReason" label="取消原因" :span="2">
          {{ currentOrder.cancelReason }}
        </el-descriptions-item>
      </el-descriptions>

      <h4 class="detail-h4">🍱 商品明细</h4>
      <el-table :data="currentOrder.orderItems || []" border size="small">
        <el-table-column label="菜品" min-width="160">
          <template #default="{ row }">
            <div class="dish-cell">
              <img v-if="row.dishImage" :src="row.dishImage" />
              <span>{{ row.dishName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="80" align="center" />
        <el-table-column label="单价" width="100" align="right">
          <template #default="{ row }">¥{{ Number(row.price || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="小计" width="100" align="right">
          <template #default="{ row }">
            ¥{{ (Number(row.price || 0) * Number(row.quantity || 0)).toFixed(2) }}
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 拟真支付弹窗 -->
    <PaymentDialog
      v-model="payVisible"
      :amount="payOrder.payAmount || payOrder.totalAmount"
      :balance="userBalance"
      :merchant-name="payOrder.merchantName"
      :on-pay="onPay"
    />

    <!-- 取消弹窗 -->
    <el-dialog
      v-model="cancelVisible"
      title="❌ 取消订单"
      width="460px"
      custom-class="user-theme-dialog"
    >
      <el-input
        v-model="cancelReason"
        type="textarea"
        :rows="3"
        placeholder="请输入取消原因"
      />
      <p class="hint" v-if="cancelOrder.status >= 1">
        💡 已支付订单取消后，余额将自动退回
      </p>
      <template #footer>
        <el-button @click="cancelVisible = false">返回</el-button>
        <el-button type="danger" :loading="cancelLoading" @click="handleCancel">确认取消</el-button>
      </template>
    </el-dialog>

    <!-- 评价弹窗 -->
    <el-dialog
      v-model="reviewVisible"
      title="⭐ 评价订单"
      width="520px"
      custom-class="user-theme-dialog"
    >
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" :colors="['#ff4d8d','#ff4d8d','#ff4d8d']" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="reviewForm.content" type="textarea" :rows="4" placeholder="说说你的感受..." />
        </el-form-item>
        <el-form-item label="上传图片">
          <ImageUpload v-model="reviewForm.images" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" :loading="reviewLoading" @click="handleReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { order, review, balance as balanceApi } from '@/api'
import { formatDateTime } from '@/utils/date'
import ImageUpload from '@/components/ImageUpload.vue'
import PaymentDialog from '@/components/PaymentDialog.vue'

const statusTabs = [
  { label: '全部', value: undefined, emoji: '📂' },
  { label: '待支付', value: 0, emoji: '💰' },
  { label: '待接单', value: 1, emoji: '⏳' },
  { label: '已接单', value: 2, emoji: '👨‍🍳' },
  { label: '配送中', value: 3, emoji: '🛵' },
  { label: '已完成', value: 4, emoji: '✅' },
  { label: '已取消', value: 5, emoji: '🚫' },
  { label: '已退款', value: 6, emoji: '💸' }
]
const statusMap = { 0: '待支付', 1: '待接单', 2: '已接单', 3: '配送中', 4: '已完成', 5: '已取消', 6: '已退款' }
function statusLabel(s) { return statusMap[s] || '未知' }

const queryParams = reactive({ pageNum: 1, pageSize: 10, orderNo: '', status: undefined })
const loading = ref(false)
const orders = ref([])
const total = ref(0)
const userBalance = ref(0)

async function fetchOrders() {
  loading.value = true
  try {
    const res = await order.getList(queryParams)
    const d = res.data || res
    orders.value = d.records || d.list || []
    total.value = d.total || 0
  } finally {
    loading.value = false
  }
}

async function fetchBalance() {
  try {
    const res = await balanceApi.getBalance()
    userBalance.value = res.data?.balance ?? 0
  } catch { /* 忽略 */ }
}

function handleSearch() {
  queryParams.pageNum = 1
  fetchOrders()
}
function selectTab(v) {
  queryParams.status = v
  queryParams.pageNum = 1
  fetchOrders()
}

/* ====== 详情 ====== */
const detailVisible = ref(false)
const currentOrder = ref({})
async function showDetail(item) {
  try {
    const res = await order.getById(item.id)
    currentOrder.value = res.data || item
  } catch {
    currentOrder.value = item
  }
  detailVisible.value = true
}

/* ====== 支付 ====== */
const payVisible = ref(false)
const payOrder = ref({})
function showPayDialog(item) {
  payOrder.value = item
  payVisible.value = true
}
async function onPay(payPassword) {
  try {
    await order.pay(payOrder.value.id, payPassword)
  } catch (e) {
    throw new Error(e?.response?.data?.message || e?.message || '支付失败')
  }
  await Promise.all([fetchOrders(), fetchBalance()])
}

/* ====== 取消 ====== */
const cancelVisible = ref(false)
const cancelOrder = ref({})
const cancelReason = ref('')
const cancelLoading = ref(false)
function showCancelDialog(item) {
  cancelOrder.value = item
  cancelReason.value = ''
  cancelVisible.value = true
}
async function handleCancel() {
  if (!cancelReason.value) {
    ElMessage.warning('请输入取消原因')
    return
  }
  cancelLoading.value = true
  try {
    await order.cancel(cancelOrder.value.id, cancelReason.value)
    ElMessage.success(cancelOrder.value.status >= 1 ? '订单已取消，余额已退回' : '订单已取消')
    cancelVisible.value = false
    await Promise.all([fetchOrders(), fetchBalance()])
  } finally {
    cancelLoading.value = false
  }
}

/* ====== 催单 / 收货 ====== */
async function handleUrge(item) {
  await order.urge(item.id)
  ElMessage.success('催单成功，已通知商家加快处理～')
}
async function handleComplete(item) {
  await order.complete(item.id)
  ElMessage.success('已确认收货，欢迎评价～')
  fetchOrders()
}

/* ====== 评价 ====== */
const reviewVisible = ref(false)
const reviewOrder = ref({})
const reviewForm = reactive({ rating: 5, content: '', images: '' })
const reviewLoading = ref(false)
function showReviewDialog(item) {
  reviewOrder.value = item
  Object.assign(reviewForm, { rating: 5, content: '', images: '' })
  reviewVisible.value = true
}
async function handleReview() {
  if (!reviewForm.content) {
    ElMessage.warning('请输入评价内容')
    return
  }
  reviewLoading.value = true
  try {
    await review.create({
      orderId: reviewOrder.value.id,
      merchantId: reviewOrder.value.merchantId,
      rating: reviewForm.rating,
      content: reviewForm.content,
      images: reviewForm.images || undefined
    })
    ElMessage.success('评价成功，感谢反馈！')
    reviewVisible.value = false
    fetchOrders()
  } finally {
    reviewLoading.value = false
  }
}

onMounted(() => {
  fetchOrders()
  fetchBalance()
})
</script>

<style scoped>
.orders-page { padding-bottom: 32px; }

/* 过滤区 */
.filter-card { padding: 16px 20px !important; margin-bottom: 18px; }
.filter-input { max-width: 320px; margin-bottom: 12px; }
.status-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.tab-btn {
  background: #fff;
  border: 2px solid #ffe4ee;
  color: #6b5d7c;
  padding: 6px 16px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  transition: all .2s;
}
.tab-btn:hover { border-color: #ff4d8d; color: #ff4d8d; }
.tab-btn.active {
  background: linear-gradient(135deg, #ff4d8d, #ff6b9d);
  border-color: #ff4d8d;
  color: #fff;
  box-shadow: 0 4px 12px rgba(255, 77, 141, .3);
}
.tab-emoji { font-size: 14px; }

/* 空状态 */
.empty-card {
  text-align: center;
  padding: 60px 24px;
}
.empty-emoji { font-size: 72px; margin-bottom: 12px; }
.empty-card p { color: #6b5d7c; margin-bottom: 18px; font-weight: 600; }

/* 订单卡 */
.order-card { padding: 18px 22px !important; margin-bottom: 16px; }
.order-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 2px dashed #ffe4ee;
}
.merchant-info { display: flex; align-items: center; gap: 8px; min-width: 0; flex: 1; }
.shop-emoji { font-size: 18px; }
.merchant-name { font-size: 16px; font-weight: 800; color: #2c1f3d; }
.order-no { font-size: 12px; color: #b39bcb; margin-left: 4px; overflow: hidden; text-overflow: ellipsis; }

.status-tag {
  padding: 4px 14px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 800;
  background: #ffe4ee;
  color: #ff4d8d;
  white-space: nowrap;
}
.status-tag.s0 { background: #fff8d6; color: #b88600; }
.status-tag.s1 { background: #dcefff; color: #2c8fe6; }
.status-tag.s2 { background: #d4faec; color: #00b88a; }
.status-tag.s3 { background: #d4faec; color: #00b88a; }
.status-tag.s4 { background: #d4faec; color: #00b88a; }
.status-tag.s5 { background: #ffe4e8; color: #ff5a7a; }
.status-tag.s6 { background: #ffe4e8; color: #ff5a7a; }

/* 菜品列表 */
.dish-list { padding: 4px 0 12px; }
.dish-row {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 0;
}
.dish-thumb {
  width: 36px; height: 36px;
  border-radius: 10px;
  background: #ffe4ee;
  display: flex; align-items: center; justify-content: center;
  overflow: hidden;
  font-size: 18px;
}
.dish-thumb img { width: 100%; height: 100%; object-fit: cover; }
.dish-name { flex: 1; font-size: 14px; color: #2c1f3d; font-weight: 600; }
.dish-qty { font-size: 13px; color: #909399; }
.dish-price { font-size: 13px; color: #6b5d7c; min-width: 70px; text-align: right; }
.no-items { color: #b39bcb; font-size: 13px; padding: 8px 0; }

/* 底部 */
.order-bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 12px;
  border-top: 2px dashed #ffe4ee;
  flex-wrap: wrap;
  gap: 10px;
}
.order-amount { font-size: 14px; color: #6b5d7c; font-weight: 600; }
.order-amount b { color: #ff4d8d; font-size: 20px; margin: 0 4px; }
.time-line { margin-left: 16px; color: #b39bcb; font-size: 12px; font-weight: 500; }
.order-actions { display: flex; gap: 6px; flex-wrap: wrap; }

.reviewed-tag {
  padding: 4px 14px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  background: #d4faec;
  color: #00b88a;
}

.pagination-wrap { display: flex; justify-content: center; padding: 20px 0; }

/* 详情弹窗 */
.detail-status { margin-bottom: 14px; display: flex; gap: 8px; }
.detail-desc :deep(.el-descriptions__label) { background: #fff7f3 !important; font-weight: 700; }
.detail-h4 {
  margin: 18px 0 10px;
  font-size: 15px;
  color: #2c1f3d;
  font-weight: 800;
}
.dish-cell { display: flex; align-items: center; gap: 8px; }
.dish-cell img { width: 32px; height: 32px; border-radius: 8px; object-fit: cover; }

.hint { color: #ff4d8d; font-size: 12px; font-weight: 700; margin-top: 8px; }
</style>
