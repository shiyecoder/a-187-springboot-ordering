<template>
  <div class="complaints-page">
    <div class="page-header">
      <h2 class="dopa-section-title">📣 投诉反馈</h2>
      <el-button type="primary" :icon="Plus" @click="openDialog">提交新投诉</el-button>
    </div>

    <div v-loading="loading" class="complaint-list">
      <div v-if="!loading && !complaints.length" class="empty-card dopa-card">
        <div class="empty-emoji">📭</div>
        <p>还没有任何投诉反馈～</p>
      </div>

      <div v-for="item in complaints" :key="item.id" class="complaint-card dopa-card">
        <div class="complaint-header">
          <span class="type-tag" :class="`type-${item.type || 4}`">
            {{ typeIcon(item.type) }} {{ typeLabel(item.type) }}
          </span>
          <span class="status-tag" :class="`s${item.status}`">
            {{ statusLabel(item.status) }}
          </span>
          <span class="merchant" v-if="item.merchantName">🏪 {{ item.merchantName }}</span>
          <span class="complaint-time">⏰ {{ formatDateTime(item.createTime) }}</span>
        </div>
        <div class="complaint-body">
          <p class="complaint-content">{{ item.content }}</p>
          <div v-if="item.images" class="complaint-images">
            <el-image
              v-for="(img, idx) in parseImages(item.images)"
              :key="idx"
              :src="img"
              :preview-src-list="parseImages(item.images)"
              :initial-index="idx"
              fit="cover"
              class="complaint-img"
            />
          </div>
        </div>
        <div v-if="item.reply" class="complaint-reply">
          <div class="reply-label">💬 平台回复 <span class="reply-time" v-if="item.replyTime">· {{ formatDateTime(item.replyTime) }}</span></div>
          <div class="reply-text">{{ item.reply }}</div>
        </div>
      </div>
    </div>

    <div v-if="total > 0" class="pagination-wrap">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[5, 10, 20]"
        layout="total, sizes, prev, pager, next"
        background
        @size-change="fetchList"
        @current-change="fetchList"
      />
    </div>

    <el-dialog
      v-model="dialogVisible"
      title="📝 提交投诉"
      width="560px"
      custom-class="user-theme-dialog"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="投诉类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择投诉类型" style="width: 100%;">
            <el-option label="🍔 食品质量" :value="1" />
            <el-option label="🛵 配送问题" :value="2" />
            <el-option label="🤝 服务态度" :value="3" />
            <el-option label="📦 其他问题" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="相关商家">
          <el-select v-model="form.merchantId" placeholder="选择商家（选填）" clearable filterable style="width: 100%;">
            <el-option v-for="m in merchantList" :key="m.id" :label="m.storeName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="订单号">
          <el-input v-model="form.orderNo" placeholder="相关订单号（选填）" />
        </el-form-item>
        <el-form-item label="投诉内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="请详细描述您的问题..." />
        </el-form-item>
        <el-form-item label="上传图片">
          <ImageUpload v-model="form.images" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { complaint, merchant } from '@/api'
import { formatDateTime } from '@/utils/date'
import ImageUpload from '@/components/ImageUpload.vue'

// 与后端 SQL 注释保持一致
const typeMap = { 1: '食品质量', 2: '配送问题', 3: '服务态度', 4: '其他' }
const statusMap = { 0: '待处理', 1: '处理中', 2: '已处理', 3: '已驳回' }

function typeLabel(t) { return typeMap[t] || '其他' }
function typeIcon(t) {
  return { 1: '🍔', 2: '🛵', 3: '🤝', 4: '📦' }[t] || '📝'
}
function statusLabel(s) { return statusMap[s] ?? '待处理' }
function parseImages(str) { return str ? str.split(',').filter(Boolean) : [] }

const loading = ref(false)
const complaints = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

async function fetchList() {
  loading.value = true
  try {
    const res = await complaint.getList({ pageNum: pageNum.value, pageSize: pageSize.value })
    const d = res.data || res
    complaints.value = d.records || d.list || []
    total.value = d.total || 0
  } finally {
    loading.value = false
  }
}

const merchantList = ref([])
async function fetchMerchants() {
  try {
    const res = await merchant.getList({ status: 1, pageSize: 200 })
    const d = res.data || res
    merchantList.value = d.records || d.list || []
  } catch { /* 忽略 */ }
}

const dialogVisible = ref(false)
const formRef = ref(null)
const submitting = ref(false)
const form = reactive({ type: null, merchantId: null, orderNo: '', content: '', images: '' })
const rules = {
  type: [{ required: true, message: '请选择投诉类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入投诉内容', trigger: 'blur' }]
}

function openDialog() { resetForm(); dialogVisible.value = true }
function resetForm() {
  Object.assign(form, { type: null, merchantId: null, orderNo: '', content: '', images: '' })
  formRef.value?.resetFields()
}
async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    await complaint.create({ ...form })
    ElMessage.success('投诉提交成功，平台会尽快处理～')
    dialogVisible.value = false
    fetchList()
  } finally {
    submitting.value = false
  }
}

onMounted(() => { fetchList(); fetchMerchants() })
</script>

<style scoped>
.complaints-page { padding-bottom: 32px; }
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 18px;
  flex-wrap: wrap;
  gap: 12px;
}

.empty-card {
  text-align: center;
  padding: 60px 24px;
}
.empty-emoji { font-size: 72px; margin-bottom: 12px; }
.empty-card p { color: #6b5d7c; margin-bottom: 8px; font-weight: 600; }

.complaint-card { padding: 18px 22px !important; margin-bottom: 16px; }

.complaint-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 12px;
  border-bottom: 2px dashed #ffe4ee;
  flex-wrap: wrap;
}

.type-tag, .status-tag {
  padding: 4px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 800;
  background: #ffe4ee;
  color: #ff4d8d;
}
.type-tag.type-1 { background: #ffe4ee; color: #ff4d8d; }
.type-tag.type-2 { background: #dcefff; color: #2c8fe6; }
.type-tag.type-3 { background: #fff8d6; color: #b88600; }
.type-tag.type-4 { background: #d4faec; color: #00b88a; }

.status-tag.s0 { background: #fff8d6; color: #b88600; }
.status-tag.s1 { background: #dcefff; color: #2c8fe6; }
.status-tag.s2 { background: #d4faec; color: #00b88a; }
.status-tag.s3 { background: #ffe4e8; color: #ff5a7a; }

.merchant { font-size: 13px; color: #6b5d7c; font-weight: 700; }
.complaint-time { font-size: 12px; color: #b39bcb; margin-left: auto; font-weight: 600; }

.complaint-body { padding: 12px 0; }
.complaint-content {
  font-size: 14px;
  color: #2c1f3d;
  line-height: 1.7;
  margin: 0;
  font-weight: 500;
}
.complaint-images {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 12px;
}
.complaint-img {
  width: 90px;
  height: 90px;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid #ffe4ee;
}

.complaint-reply {
  background: linear-gradient(135deg, #fff8d6 0%, #ffe4ee 100%);
  padding: 14px 16px;
  border-radius: 14px;
  font-size: 14px;
  border: 2px dashed #ffd1e1;
}
.reply-label { color: #ff4d8d; font-weight: 800; margin-bottom: 6px; }
.reply-time { color: #b39bcb; font-weight: 500; font-size: 11px; margin-left: 4px; }
.reply-text { color: #2c1f3d; line-height: 1.6; }

.pagination-wrap {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}
</style>
