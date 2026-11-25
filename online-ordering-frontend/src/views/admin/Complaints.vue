<template>
  <!-- 投诉管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="投诉类型">
          <el-select v-model="queryParams.type" placeholder="全部" clearable style="width: 180px">
            <el-option label="商家投诉" :value="0" />
            <el-option label="配送投诉" :value="1" />
            <el-option label="其他" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 180px">
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已解决" :value="2" />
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
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="username" label="用户" />
        <el-table-column prop="merchantName" label="商家" />
        <el-table-column prop="orderNo" label="订单号" />
        <el-table-column label="投诉类型">
          <template #default="{ row }">
            <el-tag v-if="row.type === 0">商家投诉</el-tag>
            <el-tag v-else-if="row.type === 1" type="warning">配送投诉</el-tag>
            <el-tag v-else type="info">其他</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="投诉内容" show-overflow-tooltip />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 0" type="danger">待处理</el-tag>
            <el-tag v-else-if="row.status === 1" type="warning">处理中</el-tag>
            <el-tag v-else type="success">已解决</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" :formatter="row => formatDateTime(row.createTime)" />
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button v-if="row.status !== 2" type="warning" link @click="openHandle(row)">处理</el-button>
            <el-button type="primary" link @click="openDetail(row)">查看详情</el-button>
            <el-popconfirm title="确定删除该投诉吗？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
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

    <!-- 处理弹窗 -->
    <el-dialog v-model="handleVisible" title="处理投诉" width="500px" destroy-on-close>
      <el-form :model="handleForm" label-width="80px">
        <el-form-item label="回复内容">
          <el-input
            v-model="handleForm.reply"
            type="textarea"
            :rows="4"
            placeholder="请输入处理回复内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandle">提交</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="投诉详情" width="600px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户">{{ detailData.username }}</el-descriptions-item>
        <el-descriptions-item label="商家">{{ detailData.merchantName }}</el-descriptions-item>
        <el-descriptions-item label="订单号">{{ detailData.orderNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="投诉类型">
          <el-tag v-if="detailData.type === 0">商家投诉</el-tag>
          <el-tag v-else-if="detailData.type === 1" type="warning">配送投诉</el-tag>
          <el-tag v-else type="info">其他</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag v-if="detailData.status === 0" type="danger">待处理</el-tag>
          <el-tag v-else-if="detailData.status === 1" type="warning">处理中</el-tag>
          <el-tag v-else type="success">已解决</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="投诉内容" :span="2">{{ detailData.content }}</el-descriptions-item>
        <el-descriptions-item label="处理回复" :span="2">{{ detailData.reply || '暂未处理' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { complaint } from '@/api'
import { formatDateTime } from '@/utils/date'

/* ---- 查询参数 ---- */
const queryParams = reactive({ type: undefined, status: undefined, pageNum: 1, pageSize: 10 })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

async function fetchData() {
  loading.value = true
  try {
    const res = await complaint.getList(queryParams)
    const d = res.data || res
    tableData.value = d.records || d.list || []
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
  Object.assign(queryParams, { type: undefined, status: undefined, pageNum: 1 })
  fetchData()
}

/* ---- 删除 ---- */
async function handleDelete(id) {
  try {
    await complaint.deleteById(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    ElMessage.error('删除失败')
  }
}

/* ---- 处理投诉 ---- */
const handleVisible = ref(false)
const handleForm = reactive({ id: null, reply: '' })

function openHandle(row) {
  handleForm.id = row.id
  handleForm.reply = ''
  handleVisible.value = true
}

async function submitHandle() {
  if (!handleForm.reply.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  try {
    await complaint.handle(handleForm.id, handleForm.reply)
    ElMessage.success('处理成功')
    handleVisible.value = false
    fetchData()
  } catch {
    ElMessage.error('处理失败')
  }
}

/* ---- 详情 ---- */
const detailVisible = ref(false)
const detailData = ref({})

async function openDetail(row) {
  try {
    const res = await complaint.getById(row.id)
    detailData.value = res.data || res
    detailVisible.value = true
  } catch {
    ElMessage.error('获取投诉详情失败')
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
</style>
