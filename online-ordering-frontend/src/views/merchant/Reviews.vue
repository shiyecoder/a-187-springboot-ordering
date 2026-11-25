<template>
  <!-- 商家评价管理页面 -->
  <div class="page-container">
    <el-card shadow="never" class="table-card">
      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="用户" prop="username" />
        <el-table-column label="用户头像" width="80">
          <template #default="{ row }">
            <el-avatar v-if="row.avatar" :src="row.avatar" :size="36" />
            <el-avatar v-else :size="36">{{ (row.username || '?')[0] }}</el-avatar>
          </template>
        </el-table-column>
        <el-table-column label="评分">
          <template #default="{ row }">
            <el-rate v-model="row.rating" disabled :colors="['#2d8cf0', '#2d8cf0', '#1a3c6e']" />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" show-overflow-tooltip />
        <el-table-column label="回复内容" show-overflow-tooltip>
          <template #default="{ row }">{{ row.reply || '-' }}</template>
        </el-table-column>
        <el-table-column label="创建时间" :formatter="row => formatDateTime(row.createTime)" />
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button v-if="!row.reply" type="primary" link @click="openReplyDialog(row)">回复</el-button>
            <span v-else class="replied-text">已回复</span>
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

    <!-- 回复弹窗 -->
    <el-dialog v-model="replyVisible" title="回复评价" width="480px" destroy-on-close>
      <el-form ref="replyFormRef" :model="replyForm" :rules="replyRules">
        <el-form-item prop="replyText">
          <el-input v-model="replyForm.replyText" type="textarea" :rows="4" placeholder="请输入回复内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" @click="handleReply" :loading="replying">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { merchant, review } from '@/api'
import { formatDateTime } from '@/utils/date'

/* ---- 商家ID ---- */
const merchantId = ref(null)

/* ---- 查询参数 ---- */
const queryParams = reactive({ pageNum: 1, pageSize: 10 })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

/** 获取评价列表 */
async function fetchData() {
  loading.value = true
  try {
    const res = await review.getList({ merchantId: merchantId.value, ...queryParams })
    const d = res.data || res
    tableData.value = d.records || d.list || []
    total.value = d.total || 0
  } finally {
    loading.value = false
  }
}

/* ---- 回复弹窗 ---- */
const replyVisible = ref(false)
const replying = ref(false)
const replyFormRef = ref(null)
const replyingId = ref(null)
const replyForm = reactive({ replyText: '' })
const replyRules = { replyText: [{ required: true, message: '请输入回复内容', trigger: 'blur' }] }

function openReplyDialog(row) {
  replyingId.value = row.id
  replyForm.replyText = ''
  replyVisible.value = true
}

async function handleReply() {
  await replyFormRef.value.validate()
  replying.value = true
  try {
    await review.reply(replyingId.value, replyForm.replyText)
    ElMessage.success('回复成功')
    replyVisible.value = false
    fetchData()
  } catch {
    ElMessage.error('回复失败')
  } finally {
    replying.value = false
  }
}

/* ---- 初始化 ---- */
onMounted(async () => {
  try {
    const res = await merchant.getMine()
    merchantId.value = (res.data || res).id
    fetchData()
  } catch {
    ElMessage.error('获取商家信息失败')
  }
})
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 16px; }
.table-card { border-radius: 6px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
.replied-text { color: #909399; font-size: 13px; }

/* 主题色覆盖 */
.table-card :deep(.el-button--primary) {
  --el-button-bg-color: #2d8cf0;
  --el-button-border-color: #2d8cf0;
  --el-button-hover-bg-color: #4da3f5;
  --el-button-hover-border-color: #4da3f5;
}
</style>
