<template>
  <!-- 菜品分类管理页面 -->
  <div class="page-container">
    <el-card shadow="never" class="table-card">
      <!-- 顶部操作栏 -->
      <div class="toolbar">
        <el-button type="primary" @click="openDialog()">新增分类</el-button>
      </div>

      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="categoryName" label="分类名称" />
        <el-table-column prop="sortOrder" label="排序" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">启用</el-tag>
            <el-tag v-else type="info">禁用</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" :formatter="row => formatDateTime(row.createTime)" />
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDialog(row)">编辑</el-button>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑分类' : '新增分类'" width="450px" destroy-on-close>
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="dialogRules" label-width="80px">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="dialogForm.categoryName" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="dialogForm.sortOrder" :min="0" controls-position="right" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="dialogForm.status" style="width: 180px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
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
import { merchant, category } from '@/api'
import { formatDateTime } from '@/utils/date'

/* ---- 商家ID ---- */
const merchantId = ref(null)

/* ---- 查询参数 ---- */
const queryParams = reactive({ pageNum: 1, pageSize: 10 })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

/** 获取分类列表 */
async function fetchData() {
  loading.value = true
  try {
    const res = await category.getList({ merchantId: merchantId.value, ...queryParams })
    const d = res.data || res
    tableData.value = d.records || d.list || []
    total.value = d.total || 0
  } finally {
    loading.value = false
  }
}

/* ---- 新增 / 编辑弹窗 ---- */
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const dialogFormRef = ref(null)
const editingId = ref(null)

const dialogForm = reactive({
  categoryName: '',
  sortOrder: 0,
  status: 1
})

const dialogRules = {
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

/** 打开弹窗（新增或编辑） */
function openDialog(row) {
  isEdit.value = !!row
  editingId.value = row?.id || null
  Object.assign(dialogForm, {
    categoryName: row?.categoryName || '',
    sortOrder: row?.sortOrder ?? 0,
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
      await category.update(editingId.value, payload)
      ElMessage.success('更新成功')
    } else {
      await category.create(payload)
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

/** 删除分类 */
async function handleDelete(row) {
  await ElMessageBox.confirm('确定要删除该分类吗？', '提示', { type: 'warning' })
  try {
    await category.deleteById(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    ElMessage.error('删除失败')
  }
}

/* ---- 初始化：先获取商家ID，再加载分类 ---- */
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
.toolbar { display: flex; justify-content: flex-end; margin-bottom: 14px; }
.pagination-wrap { display: flex; justify-content: flex-end; margin-top: 16px; }

/* 主题色覆盖 */
.table-card :deep(.el-button--primary) {
  --el-button-bg-color: #2d8cf0;
  --el-button-border-color: #2d8cf0;
  --el-button-hover-bg-color: #4da3f5;
  --el-button-hover-border-color: #4da3f5;
}
</style>
