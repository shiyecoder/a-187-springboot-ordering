<template>
  <!-- 公告管理页面 -->
  <div class="page-container">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="标题">
          <el-input v-model="queryParams.title" placeholder="请输入标题" clearable />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="queryParams.type" placeholder="全部" clearable style="width: 180px">
            <el-option label="系统公告" :value="0" />
            <el-option label="活动公告" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 180px">
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="primary" @click="openAdd">新增公告</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never" class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="标题" show-overflow-tooltip />
        <el-table-column label="封面图" width="100">
          <template #default="{ row }">
            <el-image
              v-if="row.image"
              :src="row.image"
              fit="cover"
              style="width:60px;height:40px;border-radius:4px"
              :preview-src-list="[row.image]"
            />
            <span v-else style="color:#c0c4cc">无</span>
          </template>
        </el-table-column>
        <el-table-column label="类型">
          <template #default="{ row }">
            <el-tag v-if="row.type === 0" type="primary">系统公告</el-tag>
            <el-tag v-else type="success">活动公告</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">已发布</el-tag>
            <el-tag v-else type="info">草稿</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" :formatter="row => formatDateTime(row.createTime)" />
        <el-table-column label="更新时间" :formatter="row => formatDateTime(row.updateTime)" />
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-popconfirm title="确定删除该公告吗？" @confirm="handleDelete(row.id)">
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="formVisible" :title="isEdit ? '编辑公告' : '新增公告'" width="600px" destroy-on-close>
      <el-form :model="formData" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="formData.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="formData.type" placeholder="请选择类型" style="width: 180px">
            <el-option label="系统公告" :value="0" />
            <el-option label="活动公告" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="formData.status" placeholder="请选择状态" style="width: 180px">
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="封面图">
          <ImageUpload v-model="formData.image" />
          <div style="font-size:12px;color:#909399;margin-top:4px">
            上传封面图后将在用户首页轮播展示，建议比例 16:9
          </div>
        </el-form-item>
        <el-form-item label="内容">
          <el-input
            v-model="formData.content"
            type="textarea"
            :rows="5"
            placeholder="请输入公告内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { announcement } from '@/api'
import { formatDateTime } from '@/utils/date'
import ImageUpload from '@/components/ImageUpload.vue'

/* ---- 查询参数 ---- */
const queryParams = reactive({ title: '', type: undefined, status: undefined, pageNum: 1, pageSize: 10 })
const tableData = ref([])
const total = ref(0)
const loading = ref(false)

async function fetchData() {
  loading.value = true
  try {
    const res = await announcement.getList(queryParams)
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
  Object.assign(queryParams, { title: '', type: undefined, status: undefined, pageNum: 1 })
  fetchData()
}

/* ---- 删除 ---- */
async function handleDelete(id) {
  try {
    await announcement.deleteById(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch {
    ElMessage.error('删除失败')
  }
}

/* ---- 新增/编辑 ---- */
const formVisible = ref(false)
const isEdit = ref(false)
const formData = reactive({ id: null, title: '', type: 0, status: 0, content: '', image: '' })

function openAdd() {
  isEdit.value = false
  Object.assign(formData, { id: null, title: '', type: 0, status: 0, content: '', image: '' })
  formVisible.value = true
}

function openEdit(row) {
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    title: row.title || '',
    type: row.type ?? 0,
    status: row.status ?? 0,
    content: row.content || '',
    image: row.image || ''
  })
  formVisible.value = true
}

async function submitForm() {
  if (!formData.title.trim()) {
    ElMessage.warning('请输入公告标题')
    return
  }
  try {
    if (isEdit.value) {
      await announcement.update(formData.id, formData)
      ElMessage.success('更新成功')
    } else {
      await announcement.create(formData)
      ElMessage.success('创建成功')
    }
    formVisible.value = false
    fetchData()
  } catch {
    ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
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
