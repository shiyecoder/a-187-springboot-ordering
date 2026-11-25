<template>
  <!-- 菜单管理页面（树形表格） -->
  <div class="menus-page">
    <el-card shadow="never">
      <div class="table-toolbar">
        <el-button type="primary" @click="handleAdd(null)">新增菜单</el-button>
      </div>

      <!-- 树形表格，展示所有菜单 -->
      <el-table
        :data="menuList"
        v-loading="loading"
        row-key="id"
        :tree-props="{ children: 'children' }"
        default-expand-all
        stripe
      >
        <el-table-column prop="menuName" label="菜单名称" />
        <el-table-column prop="path" label="路径" show-overflow-tooltip />
        <el-table-column prop="component" label="组件" show-overflow-tooltip />
        <el-table-column label="类型">
          <template #default="{ row }">
            <el-tag v-if="row.menuType === 'M'" type="primary">目录</el-tag>
            <el-tag v-else-if="row.menuType === 'C'" type="success">菜单</el-tag>
            <el-tag v-else-if="row.menuType === 'F'" type="warning">按钮</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="orderNum" label="排序" />
        <el-table-column prop="icon" label="图标" />
        <el-table-column label="可见">
          <template #default="{ row }">
            <el-tag :type="row.visible === 1 ? 'success' : 'info'">
              {{ row.visible === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="handleAdd(row)">新增子菜单</el-button>
            <el-popconfirm title="确定删除该菜单吗？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑菜单' : '新增菜单'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="formData.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="上级菜单">
          <el-input v-model="formData.parentId" placeholder="请输入上级菜单ID（0为顶级）" />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-select v-model="formData.menuType" placeholder="请选择类型" style="width: 180px">
            <el-option label="目录" value="M" />
            <el-option label="菜单" value="C" />
            <el-option label="按钮" value="F" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="orderNum">
          <el-input v-model.number="formData.orderNum" placeholder="请输入排序号" />
        </el-form-item>
        <el-form-item label="路径">
          <el-input v-model="formData.path" placeholder="请输入路由路径" />
        </el-form-item>
        <el-form-item label="组件">
          <el-input v-model="formData.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="formData.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="可见">
          <el-select v-model="formData.visible" style="width: 180px">
            <el-option label="是" :value="1" />
            <el-option label="否" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="formData.status" style="width: 180px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { menu } from '@/api'

const loading = ref(false)
const menuList = ref([])

/* ============ 加载菜单树 ============ */
async function loadTree() {
  loading.value = true
  try {
    const res = await menu.getTree()
    const d = res.data || res
    menuList.value = Array.isArray(d) ? d : (d.list || d.records || [])
  } finally {
    loading.value = false
  }
}

/* ============ 新增 / 编辑 ============ */
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const formData = reactive({
  id: null,
  menuName: '',
  parentId: 0,
  menuType: 'C',
  orderNum: 0,
  path: '',
  component: '',
  icon: '',
  visible: 1,
  status: 1
})

const formRules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }],
  orderNum: [{ required: true, message: '请输入排序号', trigger: 'blur' }]
}

/** 新增菜单，parentRow 为 null 时表示顶级 */
function handleAdd(parentRow) {
  isEdit.value = false
  Object.assign(formData, {
    id: null,
    menuName: '',
    parentId: parentRow ? parentRow.id : 0,
    menuType: 'C',
    orderNum: 0,
    path: '',
    component: '',
    icon: '',
    visible: 1,
    status: 1
  })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    menuName: row.menuName,
    parentId: row.parentId,
    menuType: row.menuType,
    orderNum: row.orderNum,
    path: row.path,
    component: row.component,
    icon: row.icon,
    visible: row.visible,
    status: row.status
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  if (isEdit.value) {
    await menu.update(formData.id, formData)
    ElMessage.success('修改成功')
  } else {
    await menu.create(formData)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadTree()
}

/* ============ 删除 ============ */
async function handleDelete(id) {
  await menu.deleteById(id)
  ElMessage.success('删除成功')
  loadTree()
}

onMounted(() => {
  loadTree()
})
</script>

<style scoped>
.menus-page {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.table-toolbar {
  margin-bottom: 12px;
}

/* 主题色覆盖 */
.menus-page :deep(.el-button--primary) {
  --el-button-bg-color: #2d8cf0;
  --el-button-border-color: #2d8cf0;
  --el-button-hover-bg-color: #4da3f5;
  --el-button-hover-border-color: #4da3f5;
}
</style>
