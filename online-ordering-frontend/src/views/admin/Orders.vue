<template>
  <!-- 订单管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="订单号">
          <el-input v-model="queryParams.orderNo" placeholder="请输入订单号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 180px">
            <el-option label="待支付" :value="0" />
            <el-option label="待接单" :value="1" />
            <el-option label="已接单" :value="2" />
            <el-option label="配送中" :value="3" />
            <el-option label="已完成" :value="4" />
            <el-option label="已取消" :value="5" />
            <el-option label="已退款" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" />
        <el-table-column prop="username" label="用户" />
        <el-table-column prop="merchantName" label="商家" />
        <el-table-column label="总金额">
          <template #default="{ row }">¥{{ Number(row.totalAmount || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="配送费">
          <template #default="{ row }">¥{{ Number(row.deliveryFee || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="实付金额">
          <template #default="{ row }">¥{{ Number(row.payAmount || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" :formatter="row => formatDateTime(row.createTime)" />
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDetail(row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="700px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ detailData.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ detailData.username }}</el-descriptions-item>
        <el-descriptions-item label="商家">{{ detailData.merchantName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType(detailData.status)">{{ statusText(detailData.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ Number(detailData.totalAmount || 0).toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="配送费">¥{{ Number(detailData.deliveryFee || 0).toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="实付金额">¥{{ Number(detailData.payAmount || 0).toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ detailData.address }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detailData.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ formatDateTime(detailData.payTime) }}</el-descriptions-item>
      </el-descriptions>

      <!-- 订单项列表 -->
      <div class="detail-items-title">订单商品</div>
      <el-table :data="detailData.items || []" border size="small">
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { order } from '@/api'
import { formatDateTime } from '@/utils/date'

/* ---- 订单状态映射 ---- */
const statusMap = { 0: '待支付', 1: '待接单', 2: '已接单', 3: '配送中', 4: '已完成', 5: '已取消', 6: '已退款' }
const statusTypeMap = { 0: 'info', 1: 'warning', 2: 'primary', 3: '', 4: 'success', 5: 'info', 6: 'danger' }

function statusText(s) { return statusMap[s] || '未知' }
function statusTagType(s) { return statusTypeMap[s] || 'info' }

/* ---- 查询参数 ---- */
const queryParams = reactive({ orderNo: '', status: undefined, pageNum: 1, pageSize: 10 })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

async function fetchData() {
  loading.value = true
  try {
    const params = { pageNum: queryParams.pageNum, pageSize: queryParams.pageSize }
    if (queryParams.orderNo) params.orderNo = queryParams.orderNo
    if (queryParams.status !== undefined && queryParams.status !== null && queryParams.status !== '') params.status = queryParams.status
    const res = await order.getList(params)
    const d = res.data || res
    tableData.value = d.records || d.list || d.rows || []
    total.value = d.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  queryParams.pageNum = 1
  fetchData()
}

function handleReset() {
  Object.assign(queryParams, { orderNo: '', status: undefined, pageNum: 1 })
  fetchData()
}

/* ---- 详情 ---- */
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

onMounted(() => fetchData())
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 16px; }
.search-card { border-radius: 6px; }
.search-form { display: flex; flex-wrap: wrap; align-items: center; }
.table-card { border-radius: 6px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
.detail-items-title { font-weight: 600; margin: 16px 0 8px; color: #303133; }
</style>
