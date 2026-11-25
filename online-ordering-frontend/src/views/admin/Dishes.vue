<template>
  <!-- 菜品管理页面（管理员，完整 CRUD） -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="菜品名称">
          <el-input v-model="queryParams.dishName" placeholder="请输入菜品名称" clearable />
        </el-form-item>
        <el-form-item label="商家">
          <el-select v-model="queryParams.merchantId" placeholder="全部" clearable filterable style="width: 200px">
            <el-option v-for="m in merchantList" :key="m.id" :label="m.storeName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 160px">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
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
      <div class="toolbar">
        <el-button type="primary" @click="openDialog()">新增菜品</el-button>
      </div>
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="dishName" label="菜品名称" min-width="120" />
        <el-table-column label="菜品图片" width="90">
          <template #default="{ row }">
            <el-image
              :src="row.image"
              :preview-src-list="row.image ? [row.image] : []"
              fit="cover"
              class="table-thumb"
            >
              <template #error>
                <div class="thumb-fallback">暂无图片</div>
              </template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="merchantName" label="商家" min-width="100" />
        <el-table-column prop="categoryName" label="分类" min-width="90" />
        <el-table-column label="价格" width="90">
          <template #default="{ row }">¥{{ Number(row.price || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="原价" width="90">
          <template #default="{ row }">
            <span v-if="row.originalPrice">¥{{ Number(row.originalPrice).toFixed(2) }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sales" label="销量" width="70" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">上架</el-tag>
            <el-tag v-else type="info">下架</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160" :formatter="row => formatDateTime(row.createTime)" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDetail(row)">详情</el-button>
            <el-button type="primary" link @click="openDialog(row)">编辑</el-button>
            <el-button link @click="handleToggleStatus(row)">{{ row.status === 1 ? '下架' : '上架' }}</el-button>
            <el-popconfirm title="确定删除该菜品吗？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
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

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="菜品详情" width="600px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="菜品名称">{{ detailData.dishName }}</el-descriptions-item>
        <el-descriptions-item label="商家">{{ detailData.merchantName }}</el-descriptions-item>
        <el-descriptions-item label="分类">{{ detailData.categoryName }}</el-descriptions-item>
        <el-descriptions-item label="价格">¥{{ Number(detailData.price || 0).toFixed(2) }}</el-descriptions-item>
        <el-descriptions-item label="原价">
          {{ detailData.originalPrice ? '¥' + Number(detailData.originalPrice).toFixed(2) : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="销量">{{ detailData.sales }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag v-if="detailData.status === 1" type="success">上架</el-tag>
          <el-tag v-else type="info">下架</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(detailData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ detailData.description || '-' }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="detailData.image" style="margin-top: 12px; text-align: center;">
        <el-image :src="detailData.image" fit="contain" style="max-height: 200px;" />
      </div>
    </el-dialog>

    <!-- 新增 / 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑菜品' : '新增菜品'" width="620px" destroy-on-close>
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="90px">
        <el-form-item label="菜品名称" prop="dishName">
          <el-input v-model="dialogForm.dishName" placeholder="请输入菜品名称" />
        </el-form-item>
        <el-form-item label="所属商家" prop="merchantId">
          <el-select
            v-model="dialogForm.merchantId"
            placeholder="请选择商家"
            filterable
            style="width: 100%"
            @change="onMerchantChange"
          >
            <el-option v-for="m in merchantList" :key="m.id" :label="m.storeName" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="dialogForm.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in dialogCategories" :key="c.id" :label="c.categoryName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="dialogForm.price" :min="0" :precision="2" :step="1" controls-position="right" />
        </el-form-item>
        <el-form-item label="原价">
          <el-input-number v-model="dialogForm.originalPrice" :min="0" :precision="2" :step="1" controls-position="right" />
        </el-form-item>
        <el-form-item label="菜品图片">
          <ImageUpload v-model="dialogForm.image" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="dialogForm.description" type="textarea" :rows="3" placeholder="请输入菜品描述" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="dialogForm.status" style="width: 200px">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { dish, merchant, category } from '@/api'
import { formatDateTime } from '@/utils/date'
import ImageUpload from '@/components/ImageUpload.vue'

/* ---- 商家与分类下拉 ---- */
const merchantList = ref([])
const dialogCategories = ref([])

async function loadMerchants() {
  try {
    const res = await merchant.getList({ pageNum: 1, pageSize: 999 })
    const d = res.data || res
    merchantList.value = d.records || d.list || []
  } catch {
    /* ignore */
  }
}

async function loadCategoriesByMerchant(merchantId) {
  if (!merchantId) {
    dialogCategories.value = []
    return
  }
  try {
    const res = await category.getByMerchantId(merchantId)
    dialogCategories.value = res.data || res || []
  } catch {
    dialogCategories.value = []
  }
}

/* ---- 查询参数 ---- */
const queryParams = reactive({ dishName: '', merchantId: undefined, status: undefined, pageNum: 1, pageSize: 10 })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

async function fetchData() {
  loading.value = true
  try {
    const res = await dish.getList(queryParams)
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
  Object.assign(queryParams, { dishName: '', merchantId: undefined, status: undefined, pageNum: 1 })
  fetchData()
}

/* ---- 详情 ---- */
const detailVisible = ref(false)
const detailData = ref({})

async function openDetail(row) {
  try {
    const res = await dish.getById(row.id)
    detailData.value = res.data || res
    detailVisible.value = true
  } catch {
    ElMessage.error('获取菜品详情失败')
  }
}

/* ---- 新增 / 编辑 ---- */
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const dialogFormRef = ref(null)
const editingId = ref(null)

const dialogForm = reactive({
  dishName: '',
  merchantId: undefined,
  categoryId: undefined,
  price: 0,
  originalPrice: 0,
  image: '',
  description: '',
  status: 1
})

const dialogRules = {
  dishName: [{ required: true, message: '请输入菜品名称', trigger: 'blur' }],
  merchantId: [{ required: true, message: '请选择所属商家', trigger: 'change' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

async function onMerchantChange(val) {
  dialogForm.categoryId = undefined
  await loadCategoriesByMerchant(val)
}

async function openDialog(row) {
  isEdit.value = !!row
  editingId.value = row?.id || null
  Object.assign(dialogForm, {
    dishName: row?.dishName || '',
    merchantId: row?.merchantId || undefined,
    categoryId: row?.categoryId || undefined,
    price: row?.price ?? 0,
    originalPrice: row?.originalPrice ?? 0,
    image: row?.image || '',
    description: row?.description || '',
    status: row?.status ?? 1
  })
  if (row?.merchantId) {
    await loadCategoriesByMerchant(row.merchantId)
  } else {
    dialogCategories.value = []
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  try { await dialogFormRef.value.validate() } catch { return }
  submitting.value = true
  try {
    if (isEdit.value) {
      await dish.update(editingId.value, dialogForm)
      ElMessage.success('更新成功')
    } else {
      await dish.create(dialogForm)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch {
    ElMessage.error(isEdit.value ? '更新失败' : '新增失败')
  } finally {
    submitting.value = false
  }
}

async function handleToggleStatus(row) {
  try {
    await dish.toggleStatus(row.id)
    ElMessage.success(row.status === 1 ? '已下架' : '已上架')
    fetchData()
  } catch {
    ElMessage.error('操作失败')
  }
}

async function handleDelete(id) {
  try {
    await dish.deleteById(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    ElMessage.error('删除失败')
  }
}

onMounted(() => {
  loadMerchants()
  fetchData()
})
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 16px; }
.search-card { border-radius: 6px; }
.search-form { display: flex; flex-wrap: wrap; align-items: center; }
.table-card { border-radius: 6px; }
.toolbar { display: flex; justify-content: flex-end; margin-bottom: 14px; }
.table-thumb { width: 60px; height: 60px; border-radius: 4px; }
.thumb-fallback {
  display: flex; align-items: center; justify-content: center;
  width: 60px; height: 60px; background: #f5f7fa;
  color: #909399; font-size: 12px; border-radius: 4px;
}
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }

.page-container :deep(.el-button--primary) {
  --el-button-bg-color: #2d8cf0;
  --el-button-border-color: #2d8cf0;
  --el-button-hover-bg-color: #4da3f5;
  --el-button-hover-border-color: #4da3f5;
}
</style>
