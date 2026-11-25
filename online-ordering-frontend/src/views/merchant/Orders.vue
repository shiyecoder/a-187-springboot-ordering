<template>
  <div class="page-container">
    <!-- 催单总览 -->
    <el-alert
      v-if="urgeCount > 0"
      type="error"
      effect="dark"
      show-icon
      :closable="false"
      class="urge-alert"
    >
      <template #title>
        <span class="urge-alert-text">
          🔔 当前有 <b>{{ urgeCount }}</b> 个订单被用户催单，请尽快处理！
        </span>
      </template>
    </el-alert>

    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="订单号">
          <el-input v-model="queryParams.orderNo" placeholder="请输入订单号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 180px">
            <el-option label="待接单" :value="1" />
            <el-option label="已接单" :value="2" />
            <el-option label="配送中" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="5" />
          </el-select>
        </el-form-item>
        <el-form-item label="只看催单">
          <el-switch v-model="onlyUrge" @change="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button :icon="Refresh" @click="fetchData" :loading="loading">刷新</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never" class="table-card">
      <el-table
        :data="displayedData"
        v-loading="loading"
        stripe
        :row-class-name="rowClassName"
      >
        <el-table-column label="订单号" min-width="180">
          <template #default="{ row }">
            <div class="order-no-cell">
              <span>{{ row.orderNo }}</span>
              <el-tooltip
                v-if="row.urgeCount > 0"
                :content="`用户已催单 ${row.urgeCount} 次，最近 ${formatDateTime(row.lastUrgeTime)}`"
                placement="top"
              >
                <span class="urge-badge">
                  🔔 催单 ×{{ row.urgeCount }}
                </span>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="用户" />
        <el-table-column label="总金额">
          <template #default="{ row }">¥{{ Number(row.totalAmount || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="实付金额">
          <template #default="{ row }">¥{{ Number(row.payAmount || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip>
          <template #default="{ row }">{{ row.remark || '-' }}</template>
        </el-table-column>
        <el-table-column label="创建时间" :formatter="row => formatDateTime(row.createTime)" />
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <template v-if="row.status === 1">
              <el-button type="success" link @click="handleAccept(row)">接单</el-button>
              <el-button type="danger" link @click="openRejectDialog(row)">拒单</el-button>
            </template>
            <el-button v-if="row.status === 2" type="warning" link @click="handleDeliver(row)">出餐完成</el-button>
            <el-button type="primary" link @click="openDetail(row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="fetchData"
          @size-change="fetchData"
        />
      </div>
    </el-card>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="720px" destroy-on-close>
      <el-alert
        v-if="detailData.urgeCount > 0"
        type="error"
        effect="dark"
        show-icon
        :closable="false"
        class="urge-detail-alert"
      >
        <template #title>
          🔔 用户已催单 <b>{{ detailData.urgeCount }}</b> 次，最近一次：
          {{ formatDateTime(detailData.lastUrgeTime) }}
        </template>
      </el-alert>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ detailData.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ detailData.username }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(detailData.status)">{{ statusText(detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="催单次数">
          <span :style="{ color: detailData.urgeCount > 0 ? '#f56c6c' : '#909399', fontWeight: 600 }">
            {{ detailData.urgeCount || 0 }} 次
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="商品总额">¥{{ Number(detailData.totalAmount || 0).toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="配送费">¥{{ Number(detailData.deliveryFee || 0).toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">¥{{ Number(detailData.payAmount || 0).toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="是否退款">
          <el-tag :type="detailData.refunded === 1 ? 'danger' : 'info'" size="small">
            {{ detailData.refunded === 1 ? '已退款' : '未退款' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="收货人">{{ detailData.contactName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="收货电话">{{ detailData.contactPhone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ detailData.deliveryAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ formatDateTime(detailData.payTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="detailData.deliveryTime" label="配送时间">{{ formatDateTime(detailData.deliveryTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="detailData.completeTime" label="完成时间">{{ formatDateTime(detailData.completeTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="detailData.cancelTime" label="取消时间">{{ formatDateTime(detailData.cancelTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="detailData.cancelReason" label="取消原因" :span="2">{{ detailData.cancelReason }}</el-descriptions-item>
      </el-descriptions>

      <div class="detail-items-title">订单商品</div>
      <el-table :data="detailData.orderItems || []" border size="small">
        <el-table-column prop="dishName" label="菜品名称" />
        <el-table-column label="单价">
          <template #default="{ row }">¥{{ Number(row.price || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" />
        <el-table-column label="小计">
          <template #default="{ row }">¥{{ (Number(row.price || 0) * Number(row.quantity || 0)).toFixed(2) }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 拒单弹窗 -->
    <el-dialog v-model="rejectVisible" title="拒单原因" width="450px" destroy-on-close>
      <el-form ref="rejectFormRef" :model="rejectForm" :rules="rejectRules">
        <el-form-item prop="reason">
          <el-input v-model="rejectForm.reason" type="textarea" :rows="4" placeholder="请输入拒单原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="primary" @click="handleReject" :loading="rejecting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage, ElNotification } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { merchant, order } from '@/api'
import { formatDateTime } from '@/utils/date'

/* ---- 订单状态映射 ---- */
const statusMap = { 0: '待支付', 1: '待接单', 2: '已接单', 3: '配送中', 4: '已完成', 5: '已取消', 6: '已退款' }
const statusTypeMap = { 0: 'info', 1: 'warning', 2: 'primary', 3: '', 4: 'success', 5: 'info', 6: 'danger' }
function statusText(s) { return statusMap[s] || '未知' }
function statusTagType(s) { return statusTypeMap[s] || 'info' }

const merchantId = ref(null)
const onlyUrge = ref(false)

const queryParams = reactive({ orderNo: '', status: undefined, pageNum: 1, pageSize: 10 })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

/** 已知催单订单ID集合（用于检测新增催单并弹通知） */
const knownUrges = new Map() // orderId -> urgeCount

const urgeCount = computed(() =>
  tableData.value.filter(o => (o.urgeCount || 0) > 0 && o.status >= 1 && o.status <= 3).length
)

/** 显示数据：有催单的置顶 + 可选过滤 */
const displayedData = computed(() => {
  let arr = [...tableData.value]
  if (onlyUrge.value) {
    arr = arr.filter(o => (o.urgeCount || 0) > 0)
  }
  arr.sort((a, b) => {
    const ua = (a.urgeCount || 0) > 0 ? 1 : 0
    const ub = (b.urgeCount || 0) > 0 ? 1 : 0
    if (ua !== ub) return ub - ua
    return 0
  })
  return arr
})

function rowClassName({ row }) {
  return (row.urgeCount || 0) > 0 ? 'urge-row' : ''
}

async function fetchData() {
  loading.value = true
  try {
    const res = await order.getList({ merchantId: merchantId.value, ...queryParams })
    const d = res.data || res
    const list = d.records || d.list || []
    detectNewUrges(list)
    tableData.value = list
    total.value = d.total || 0
  } finally {
    loading.value = false
  }
}

/** 比对前后数据，发现新催单时弹出提醒 */
function detectNewUrges(newList) {
  for (const o of newList) {
    const newCnt = o.urgeCount || 0
    if (newCnt <= 0) continue
    const old = knownUrges.get(o.id)
    if (old === undefined) {
      knownUrges.set(o.id, newCnt)
    } else if (newCnt > old) {
      // 出现新催单
      ElNotification({
        title: '🔔 用户催单提醒',
        message: `订单 ${o.orderNo} 已被用户催单 ${newCnt} 次，请尽快处理！`,
        type: 'warning',
        duration: 6000,
        position: 'top-right'
      })
      knownUrges.set(o.id, newCnt)
    }
  }
}

function handleSearch() {
  queryParams.pageNum = 1
  fetchData()
}

function handleReset() {
  Object.assign(queryParams, { orderNo: '', status: undefined, pageNum: 1 })
  onlyUrge.value = false
  fetchData()
}

async function handleAccept(row) {
  try {
    await order.accept(row.id)
    ElMessage.success('接单成功')
    fetchData()
  } catch {
    ElMessage.error('接单失败')
  }
}

async function handleDeliver(row) {
  try {
    await order.deliver(row.id)
    ElMessage.success('已标记为配送中')
    fetchData()
  } catch {
    ElMessage.error('操作失败')
  }
}

const rejectVisible = ref(false)
const rejecting = ref(false)
const rejectFormRef = ref(null)
const rejectingOrderId = ref(null)
const rejectForm = reactive({ reason: '' })
const rejectRules = { reason: [{ required: true, message: '请输入拒单原因', trigger: 'blur' }] }

function openRejectDialog(row) {
  rejectingOrderId.value = row.id
  rejectForm.reason = ''
  rejectVisible.value = true
}

async function handleReject() {
  await rejectFormRef.value.validate()
  rejecting.value = true
  try {
    await order.reject(rejectingOrderId.value, rejectForm.reason)
    ElMessage.success('已拒单')
    rejectVisible.value = false
    fetchData()
  } catch {
    ElMessage.error('拒单失败')
  } finally {
    rejecting.value = false
  }
}

const detailVisible = ref(false)
const detailData = ref({})

async function openDetail(row) {
  try {
    const res = await order.getById(row.id)
    detailData.value = res.data || res
    detailVisible.value = true
  } catch {
    ElMessage.error('获取订单详情失败')
  }
}

/* ---- 自动轮询：每 30s 拉一次，检测新催单 ---- */
let pollTimer = null
function startPolling() {
  stopPolling()
  pollTimer = setInterval(() => { fetchData() }, 30_000)
}
function stopPolling() {
  if (pollTimer) { clearInterval(pollTimer); pollTimer = null }
}

onMounted(async () => {
  try {
    const res = await merchant.getMine()
    merchantId.value = (res.data || res).id
    await fetchData()
    startPolling()
  } catch {
    ElMessage.error('获取商家信息失败')
  }
})

onBeforeUnmount(() => {
  stopPolling()
})
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 16px; }
.search-card { border-radius: 6px; }
.search-form { display: flex; flex-wrap: wrap; align-items: center; }
.table-card { border-radius: 6px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
.detail-items-title { font-weight: 600; margin: 16px 0 8px; color: #303133; }

/* 催单顶部提醒 */
.urge-alert {
  border-radius: 8px;
  background: linear-gradient(135deg, #f56c6c, #e6a23c) !important;
}
.urge-alert-text { font-size: 14px; }
.urge-alert-text b { font-size: 16px; padding: 0 4px; }
.urge-detail-alert {
  margin-bottom: 16px;
  border-radius: 6px;
}

/* 表格中的催单徽章 */
.order-no-cell { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.urge-badge {
  display: inline-block;
  background: linear-gradient(135deg, #f56c6c, #e6a23c);
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  padding: 2px 8px;
  border-radius: 999px;
  animation: urge-pulse 1.5s infinite;
}
@keyframes urge-pulse {
  0%, 100% { box-shadow: 0 0 0 0 rgba(245, 108, 108, .55); }
  50%      { box-shadow: 0 0 0 6px rgba(245, 108, 108, 0); }
}

/* 催单行高亮 */
.page-container :deep(.urge-row) { background: #fef0f0 !important; }
.page-container :deep(.urge-row td) { background: transparent !important; }

/* 主题色覆盖 */
.page-container :deep(.el-button--primary) {
  --el-button-bg-color: #2d8cf0;
  --el-button-border-color: #2d8cf0;
  --el-button-hover-bg-color: #4da3f5;
  --el-button-hover-border-color: #4da3f5;
}
</style>
