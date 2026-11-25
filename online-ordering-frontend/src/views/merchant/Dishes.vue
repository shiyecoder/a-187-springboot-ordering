<template>
  <!-- 菜品管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="菜品名称">
          <el-input v-model="queryParams.dishName" placeholder="请输入菜品名称" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="queryParams.categoryId" placeholder="全部" clearable style="width: 180px">
            <el-option v-for="c in categoryList" :key="c.id" :label="c.categoryName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 180px">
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
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="dishName" label="菜品名称" />
        <el-table-column label="菜品图片">
          <template #default="{ row }">
            <el-image
              :src="row.image"
              :preview-src-list="row.image ? [row.image] : []"
              fit="cover"
              class="table-thumb"
            >
              <template #error>
                <div style="display:flex;align-items:center;justify-content:center;width:100%;height:100%;background:#f5f7fa;color:#909399;font-size:12px">
                  暂无图片
                </div>
              </template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" />
        <el-table-column label="价格">
          <template #default="{ row }">¥{{ Number(row.price || 0).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="原价">
          <template #default="{ row }">
            <span v-if="row.originalPrice">¥{{ Number(row.originalPrice).toFixed(2) }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sales" label="销量" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">上架</el-tag>
            <el-tag v-else type="info">下架</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" :formatter="row => formatDateTime(row.createTime)" />
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDialog(row)">编辑</el-button>
            <el-button link @click="handleToggleStatus(row)">{{ row.status === 1 ? '下架' : '上架' }}</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 新增 / 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑菜品' : '新增菜品'" width="560px" destroy-on-close>
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="80px">
        <el-form-item label="菜品名称" prop="dishName">
          <el-input v-model="dialogForm.dishName" placeholder="请输入菜品名称" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="dialogForm.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in categoryList" :key="c.id" :label="c.categoryName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="dialogForm.price" :min="0" :precision="2" :step="1" controls-position="right" />
        </el-form-item>
        <el-form-item label="原价" prop="originalPrice">
          <el-input-number v-model="dialogForm.originalPrice" :min="0" :precision="2" :step="1" controls-position="right" />
        </el-form-item>
        <el-form-item label="菜品图片" prop="image">
          <ImageUpload v-model="dialogForm.image" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="dialogForm.description" type="textarea" :rows="3" placeholder="请输入菜品描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="dialogForm.status" style="width: 180px">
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { merchant, category, dish } from '@/api'
import { formatDateTime } from '@/utils/date'
import ImageUpload from '@/components/ImageUpload.vue'

/* ---- 商家ID & 分类列表 ---- */
const merchantId = ref(null)
const categoryList = ref([])

/* ---- 查询参数 ---- */
const queryParams = reactive({ dishName: '', categoryId: undefined, status: undefined, pageNum: 1, pageSize: 10 })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

/** 获取菜品列表 */
async function fetchData() {
  loading.value = true
  try {
    const res = await dish.getList({ merchantId: merchantId.value, ...queryParams })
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
  Object.assign(queryParams, { dishName: '', categoryId: undefined, status: undefined, pageNum: 1 })
  fetchData()
}

/* ---- 新增 / 编辑弹窗 ---- */
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const dialogFormRef = ref(null)
const editingId = ref(null)

const dialogForm = reactive({
  dishName: '',
  categoryId: undefined,
  price: 0,
  originalPrice: 0,
  image: '',
  description: '',
  status: 1
})

const dialogRules = {
  dishName: [{ required: true, message: '请输入菜品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

/** 打开弹窗 */
function openDialog(row) {
  isEdit.value = !!row
  editingId.value = row?.id || null
  Object.assign(dialogForm, {
    dishName: row?.dishName || '',
    categoryId: row?.categoryId || undefined,
    price: row?.price ?? 0,
    originalPrice: row?.originalPrice ?? 0,
    image: row?.image || '',
    description: row?.description || '',
    status: row?.status ?? 1
  })
  dialogVisible.value = true
}

/** 提交表单 */
async function handleSubmit() {
  await dialogFormRef.value.validate()
  submitting.value = true
  try {
    const payload = { ...dialogForm, merchantId: merchantId.value }
    if (isEdit.value) {
      await dish.update(editingId.value, payload)
      ElMessage.success('更新成功')
    } else {
      await dish.create(payload)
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

/** 上架 / 下架切换 */
async function handleToggleStatus(row) {
  try {
    await dish.toggleStatus(row.id)
    ElMessage.success(row.status === 1 ? '已下架' : '已上架')
    fetchData()
  } catch {
    ElMessage.error('操作失败')
  }
}

/** 删除菜品 */
async function handleDelete(row) {
  await ElMessageBox.confirm('确定要删除该菜品吗？', '提示', { type: 'warning' })
  try {
    await dish.deleteById(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    ElMessage.error('删除失败')
  }
}

/** 加载分类下拉数据 */
async function loadCategories() {
  try {
    const res = await category.getByMerchantId(merchantId.value)
    categoryList.value = res.data || res || []
  } catch {
    /* 分类加载失败时下拉列表为空 */
  }
}

/* ---- 初始化 ---- */
onMounted(async () => {
  try {
    const res = await merchant.getMine()
    merchantId.value = (res.data || res).id
    await loadCategories()
    fetchData()
  } catch {
    ElMessage.error('获取商家信息失败')
  }
})
</script>

<style scoped>
.page-container { display: flex; flex-direction: column; gap: 16px; }
.search-card { border-radius: 6px; }
.search-form { display: flex; flex-wrap: wrap; align-items: center; }
.table-card { border-radius: 6px; }
.toolbar { display: flex; justify-content: flex-end; margin-bottom: 14px; }
.table-thumb { width: 60px; height: 60px; border-radius: 4px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }

/* 主题色覆盖 */
.page-container :deep(.el-button--primary) {
  --el-button-bg-color: #2d8cf0;
  --el-button-border-color: #2d8cf0;
  --el-button-hover-bg-color: #4da3f5;
  --el-button-hover-border-color: #4da3f5;
}
</style>
