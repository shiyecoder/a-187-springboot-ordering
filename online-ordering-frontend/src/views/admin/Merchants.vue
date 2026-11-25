<template>
  <!-- 商家管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="店铺名称">
          <el-input v-model="queryParams.storeName" placeholder="请输入店铺名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 180px">
            <el-option label="休息中" :value="0" />
            <el-option label="营业中" :value="1" />
            <el-option label="审核中" :value="2" />
            <el-option label="已关闭" :value="3" />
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
        <el-table-column prop="storeName" label="店铺名称" />
        <el-table-column label="店铺Logo" width="90">
          <template #default="{ row }">
            <el-image
              v-if="row.storeLogo"
              :src="row.storeLogo"
              :preview-src-list="[row.storeLogo]"
              fit="cover"
              class="table-thumb"
            >
              <template #error>
                <div class="thumb-fallback">暂无</div>
              </template>
            </el-image>
            <span v-else class="thumb-fallback">暂无</span>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column prop="rating" label="评分" />
        <el-table-column prop="monthlySales" label="月销量" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">营业中</el-tag>
            <el-tag v-else-if="row.status === 2" type="warning">审核中</el-tag>
            <el-tag v-else-if="row.status === 0" type="info">休息中</el-tag>
            <el-tag v-else type="danger">已关闭</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" :formatter="row => formatDateTime(row.createTime)" />
        <el-table-column label="操作" width="240">
          <template #default="{ row }">
            <el-button v-if="row.status === 2" type="warning" link @click="openAudit(row)">审核</el-button>
            <el-button type="primary" link @click="openDetail(row)">详情</el-button>
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-popconfirm title="确定删除该商家吗？" @confirm="handleDelete(row.id)">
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
    <el-dialog v-model="detailVisible" title="商家详情" width="600px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="店铺名称">{{ detailData.storeName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ detailData.phone }}</el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ detailData.address }}</el-descriptions-item>
        <el-descriptions-item label="评分">{{ detailData.rating }}</el-descriptions-item>
        <el-descriptions-item label="月销量">{{ detailData.monthlySales }}</el-descriptions-item>
        <el-descriptions-item label="营业时间">{{ detailData.businessHours }}</el-descriptions-item>
        <el-descriptions-item label="配送费">¥{{ detailData.deliveryFee }}</el-descriptions-item>
        <el-descriptions-item label="起送价">¥{{ detailData.minPrice }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag v-if="detailData.status === 1" type="success">营业中</el-tag>
          <el-tag v-else-if="detailData.status === 2" type="warning">审核中</el-tag>
          <el-tag v-else-if="detailData.status === 0" type="info">休息中</el-tag>
          <el-tag v-else type="danger">已关闭</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="店铺简介" :span="2">{{ detailData.description || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 审核弹窗 -->
    <el-dialog v-model="auditVisible" title="商家审核" width="420px" destroy-on-close>
      <p>店铺名称：<strong>{{ auditData.storeName }}</strong></p>
      <p>确认对该商家进行审核操作：</p>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button type="danger" @click="handleAudit(3)">拒绝</el-button>
        <el-button type="primary" @click="handleAudit(1)">通过</el-button>
      </template>
    </el-dialog>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="editVisible" title="编辑商家" width="640px" destroy-on-close>
      <el-form ref="editFormRef" :model="editForm" :rules="editRules" label-width="100px">
        <el-form-item label="店铺名称" prop="storeName">
          <el-input v-model="editForm.storeName" placeholder="请输入店铺名称" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="editForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="店铺地址">
          <el-input v-model="editForm.address" placeholder="请输入店铺地址" />
        </el-form-item>
        <el-form-item label="营业时间">
          <el-input v-model="editForm.businessHours" placeholder="如 09:00-22:00" />
        </el-form-item>
        <el-form-item label="起送价(元)">
          <el-input-number v-model="editForm.minPrice" :min="0" :precision="2" :step="1" />
        </el-form-item>
        <el-form-item label="配送费(元)">
          <el-input-number v-model="editForm.deliveryFee" :min="0" :precision="2" :step="1" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editForm.status" style="width: 240px">
            <el-option label="休息中" :value="0" />
            <el-option label="营业中" :value="1" />
            <el-option label="审核中" :value="2" />
            <el-option label="已关闭" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="店铺简介">
          <el-input v-model="editForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { merchant } from '@/api'
import { formatDateTime } from '@/utils/date'

/* ---- 查询参数 ---- */
const queryParams = reactive({ storeName: '', status: undefined, pageNum: 1, pageSize: 10 })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

async function fetchData() {
  loading.value = true
  try {
    const res = await merchant.getList(queryParams)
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
  Object.assign(queryParams, { storeName: '', status: undefined, pageNum: 1 })
  fetchData()
}

/* ---- 删除 ---- */
async function handleDelete(id) {
  try {
    await merchant.deleteById(id)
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
    const res = await merchant.getById(row.id)
    detailData.value = res.data || res
    detailVisible.value = true
  } catch {
    ElMessage.error('获取详情失败')
  }
}

/* ---- 审核 ---- */
const auditVisible = ref(false)
const auditData = ref({})

function openAudit(row) {
  auditData.value = { ...row }
  auditVisible.value = true
}

async function handleAudit(status) {
  try {
    await merchant.audit(auditData.value.id, status)
    ElMessage.success(status === 1 ? '已通过' : '已拒绝')
    auditVisible.value = false
    fetchData()
  } catch {
    ElMessage.error('审核操作失败')
  }
}

/* ---- 编辑 ---- */
const editVisible = ref(false)
const editFormRef = ref(null)
const editForm = reactive({
  id: null,
  storeName: '',
  phone: '',
  address: '',
  businessHours: '',
  minPrice: 0,
  deliveryFee: 0,
  status: 1,
  description: ''
})
const editRules = {
  storeName: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }]
}

async function openEdit(row) {
  try {
    const res = await merchant.getById(row.id)
    const d = res.data || res
    Object.assign(editForm, {
      id: d.id,
      storeName: d.storeName || '',
      phone: d.phone || '',
      address: d.address || '',
      businessHours: d.businessHours || '',
      minPrice: d.minPrice ?? 0,
      deliveryFee: d.deliveryFee ?? 0,
      status: d.status ?? 1,
      description: d.description || ''
    })
    editVisible.value = true
  } catch {
    ElMessage.error('加载失败')
  }
}

async function submitEdit() {
  if (editFormRef.value) {
    try { await editFormRef.value.validate() } catch { return }
  }
  try {
    await merchant.update(editForm.id, editForm)
    ElMessage.success('更新成功')
    editVisible.value = false
    fetchData()
  } catch {
    ElMessage.error('更新失败')
  }
}

onMounted(() => fetchData())
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 16px; }
.search-card { border-radius: 6px; }
.search-form { display: flex; flex-wrap: wrap; align-items: center; }
.table-card { border-radius: 6px; }
.table-thumb { width: 48px; height: 48px; border-radius: 4px; }
.thumb-fallback {
  display: inline-flex; align-items: center; justify-content: center;
  width: 48px; height: 48px; background: #f5f7fa;
  color: #909399; font-size: 12px; border-radius: 4px;
}
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
