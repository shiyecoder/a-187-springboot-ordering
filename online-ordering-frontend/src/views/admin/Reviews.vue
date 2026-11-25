<template>
  <!-- 评价管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="评分">
          <el-select v-model="queryParams.rating" placeholder="全部" clearable style="width: 180px">
            <el-option label="1星" :value="1" />
            <el-option label="2星" :value="2" />
            <el-option label="3星" :value="3" />
            <el-option label="4星" :value="4" />
            <el-option label="5星" :value="5" />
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
        <el-table-column label="评分">
          <template #default="{ row }">
            <el-rate :model-value="row.rating" disabled />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" show-overflow-tooltip />
        <el-table-column prop="reply" label="回复" show-overflow-tooltip />
        <el-table-column label="创建时间" :formatter="row => formatDateTime(row.createTime)" />
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDetail(row)">查看详情</el-button>
            <el-popconfirm title="确定删除该评价吗？" @confirm="handleDelete(row.id)">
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

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="评价详情" width="600px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户">{{ detailData.username }}</el-descriptions-item>
        <el-descriptions-item label="商家">{{ detailData.merchantName }}</el-descriptions-item>
        <el-descriptions-item label="评分" :span="2">
          <el-rate :model-value="detailData.rating" disabled />
        </el-descriptions-item>
        <el-descriptions-item label="评价内容" :span="2">{{ detailData.content }}</el-descriptions-item>
        <el-descriptions-item label="回复" :span="2">{{ detailData.reply || '暂无回复' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
      </el-descriptions>
      <!-- 评价图片 -->
      <div v-if="detailData.images && detailData.images.length" class="review-images">
        <div class="images-title">评价图片</div>
        <div class="images-wrap">
          <el-image
            v-for="(img, idx) in detailData.images"
            :key="idx"
            :src="img"
            :preview-src-list="detailData.images"
            :initial-index="idx"
            fit="cover"
            class="review-img"
          />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { review } from '@/api'
import { formatDateTime } from '@/utils/date'

/* ---- 查询参数 ---- */
const queryParams = reactive({ rating: undefined, pageNum: 1, pageSize: 10 })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

async function fetchData() {
  loading.value = true
  try {
    const params = { pageNum: queryParams.pageNum, pageSize: queryParams.pageSize }
    if (queryParams.rating !== undefined && queryParams.rating !== null && queryParams.rating !== '') params.rating = queryParams.rating
    const res = await review.getList(params)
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
  Object.assign(queryParams, { rating: undefined, pageNum: 1 })
  fetchData()
}

/* ---- 删除 ---- */
async function handleDelete(id) {
  try {
    await review.deleteById(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    ElMessage.error('删除失败')
  }
}

/* ---- 详情 ---- */
const detailVisible = ref(false)
const detailData = ref({})

async function openDetail(row) {
  try {
    const res = await review.getById(row.id)
    detailData.value = res.data || res
    detailVisible.value = true
  } catch {
    ElMessage.error('获取评价详情失败')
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
.review-images { margin-top: 16px; }
.images-title { font-weight: 600; margin-bottom: 8px; color: #303133; }
.images-wrap { display: flex; gap: 8px; flex-wrap: wrap; }
.review-img { width: 100px; height: 100px; border-radius: 4px; }
</style>
