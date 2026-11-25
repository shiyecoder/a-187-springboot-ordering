<template>
  <!-- 角色管理页面 -->
  <div class="roles-page">
    <!-- 搜索栏 -->
    <el-card class="search-card" shadow="never">
      <el-form :model="queryParams" inline>
        <el-form-item label="角色名称">
          <el-input v-model="queryParams.roleName" placeholder="请输入角色名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable style="width: 180px">
            <el-option label="全部" value="" />
            <el-option label="启用" value="1" />
            <el-option label="禁用" value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作栏与表格 -->
    <el-card class="table-card" shadow="never">
      <div class="table-toolbar">
        <el-button type="primary" @click="handleAdd">新增角色</el-button>
      </div>

      <el-table :data="roleList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="roleName" label="角色名称" />
        <el-table-column prop="roleKey" label="角色标识" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column label="创建时间">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="handleAssignMenu(row)">分配菜单</el-button>
            <el-popconfirm title="确定删除该角色吗？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadList"
          @current-change="loadList"
        />
      </div>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑角色' : '新增角色'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="90px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="formData.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="formData.roleKey" placeholder="请输入角色标识" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" placeholder="请选择状态" style="width: 180px">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分配菜单对话框 -->
    <el-dialog
      v-model="menuDialogVisible"
      :title="`分配菜单${currentRoleName ? ' - ' + currentRoleName : ''}`"
      width="720px"
      destroy-on-close
      class="assign-menu-dialog"
    >
      <div class="menu-dialog-toolbar">
        <el-button size="small" @click="handleExpandAll(true)">展开全部</el-button>
        <el-button size="small" @click="handleExpandAll(false)">折叠全部</el-button>
        <el-button size="small" @click="handleCheckAll(true)">全选</el-button>
        <el-button size="small" @click="handleCheckAll(false)">取消全选</el-button>
        <span class="menu-dialog-tip">已选 {{ checkedCount }} / {{ totalMenuCount }} 项</span>
      </div>
      <el-tabs v-model="activeMenuTab" class="menu-tabs">
        <el-tab-pane
          v-for="grp in groupedMenuTree"
          :key="grp.key"
          :label="`${grp.label} (${grp.count})`"
          :name="grp.key"
        >
          <el-tree
            :ref="el => setTreeRef(grp.key, el)"
            :data="grp.menus"
            show-checkbox
            node-key="id"
            :default-checked-keys="checkedMenuIds"
            :props="{ label: 'menuName', children: 'children' }"
            :default-expand-all="true"
            class="menu-tree"
            @check="handleTreeCheck"
          />
        </el-tab-pane>
      </el-tabs>
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveMenus">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, nextTick, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { role, menu } from '@/api'
import { formatDateTime } from '@/utils/date'

/* ============ 查询参数 ============ */
const queryParams = reactive({
  roleName: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})
const total = ref(0)
const loading = ref(false)
const roleList = ref([])

/* ============ 加载角色列表 ============ */
async function loadList() {
  loading.value = true
  try {
    const res = await role.getList(queryParams)
    roleList.value = res.data.records || res.data.list || res.data
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  queryParams.pageNum = 1
  loadList()
}

function handleReset() {
  queryParams.roleName = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  loadList()
}

/* ============ 新增 / 编辑 ============ */
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const formData = reactive({
  id: null,
  roleName: '',
  roleKey: '',
  status: 1,
  remark: ''
})

const formRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

function handleAdd() {
  isEdit.value = false
  Object.assign(formData, { id: null, roleName: '', roleKey: '', status: 1, remark: '' })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(formData, { id: row.id, roleName: row.roleName, roleKey: row.roleKey, status: row.status, remark: row.remark })
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  if (isEdit.value) {
    await role.update(formData.id, formData)
    ElMessage.success('修改成功')
  } else {
    await role.create(formData)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadList()
}

/* ============ 删除 ============ */
async function handleDelete(id) {
  await role.deleteById(id)
  ElMessage.success('删除成功')
  loadList()
}

/* ============ 分配菜单 ============ */
const menuDialogVisible = ref(false)
const menuTree = ref([])
const checkedMenuIds = ref([])
const currentRoleId = ref(null)
const currentRoleName = ref('')
const activeMenuTab = ref('admin')
const treeRefs = ref({})
const checkedCount = ref(0)

function setTreeRef(key, el) {
  if (el) treeRefs.value[key] = el
}

/** 按 path 前缀对菜单分组：管理后台/商家端/用户端/其他 */
const groupedMenuTree = computed(() => {
  const groups = {
    admin: { key: 'admin', label: '管理后台', menus: [], count: 0 },
    merchant: { key: 'merchant', label: '商家端', menus: [], count: 0 },
    user: { key: 'user', label: '用户端', menus: [], count: 0 },
    other: { key: 'other', label: '其他', menus: [], count: 0 }
  }

  function classify(node) {
    const p = node.path || ''
    if (p.startsWith('/admin')) return 'admin'
    if (p.startsWith('/merchant')) return 'merchant'
    if (p.startsWith('/user')) return 'user'
    if (node.children && node.children.length) {
      const childKeys = node.children.map(classify)
      if (childKeys.every(k => k === childKeys[0])) return childKeys[0]
    }
    return 'other'
  }

  function countNodes(nodes) {
    let n = 0
    for (const item of nodes) {
      n += 1
      if (item.children && item.children.length) n += countNodes(item.children)
    }
    return n
  }

  for (const node of menuTree.value) {
    const k = classify(node)
    groups[k].menus.push(node)
  }
  for (const k of Object.keys(groups)) {
    groups[k].count = countNodes(groups[k].menus)
  }
  return Object.values(groups).filter(g => g.menus.length > 0)
})

const totalMenuCount = computed(() =>
  groupedMenuTree.value.reduce((s, g) => s + g.count, 0)
)

function collectIds(nodes, arr = []) {
  for (const n of nodes) {
    arr.push(n.id)
    if (n.children && n.children.length) collectIds(n.children, arr)
  }
  return arr
}

function handleTreeCheck() {
  let total = 0
  for (const ref of Object.values(treeRefs.value)) {
    if (ref) total += ref.getCheckedKeys().length
  }
  checkedCount.value = total
}

function handleExpandAll(expand) {
  for (const ref of Object.values(treeRefs.value)) {
    if (!ref) continue
    const nodes = ref.store.nodesMap
    Object.values(nodes).forEach(n => { n.expanded = expand })
  }
}

function handleCheckAll(check) {
  const ref = treeRefs.value[activeMenuTab.value]
  if (!ref) return
  const grp = groupedMenuTree.value.find(g => g.key === activeMenuTab.value)
  if (!grp) return
  const ids = collectIds(grp.menus)
  if (check) {
    ref.setCheckedKeys(ids)
  } else {
    ref.setCheckedKeys([])
  }
  handleTreeCheck()
}

async function handleAssignMenu(row) {
  currentRoleId.value = row.id
  currentRoleName.value = row.roleName
  treeRefs.value = {}
  const [treeRes, idsRes] = await Promise.all([
    menu.getTree(),
    role.getMenuIds(row.id)
  ])
  menuTree.value = treeRes.data || []
  checkedMenuIds.value = idsRes.data || []
  // 默认 Tab：根据角色 key 自动定位
  const key = (row.roleKey || '').toLowerCase()
  if (key.includes('merchant')) activeMenuTab.value = 'merchant'
  else if (key.includes('user')) activeMenuTab.value = 'user'
  else activeMenuTab.value = 'admin'
  menuDialogVisible.value = true
  await nextTick()
  handleTreeCheck()
}

async function handleSaveMenus() {
  const allChecked = []
  const allHalfChecked = []
  for (const ref of Object.values(treeRefs.value)) {
    if (!ref) continue
    allChecked.push(...ref.getCheckedKeys())
    allHalfChecked.push(...ref.getHalfCheckedKeys())
  }
  const menuIds = [...new Set([...allChecked, ...allHalfChecked])]
  await role.assignMenus(currentRoleId.value, menuIds)
  ElMessage.success('菜单分配成功')
  menuDialogVisible.value = false
}

onMounted(() => {
  loadList()
})
</script>

<style scoped>
.roles-page {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.search-card :deep(.el-card__body) {
  padding-bottom: 2px;
}

.table-toolbar {
  margin-bottom: 12px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* 主题色覆盖 */
.roles-page :deep(.el-button--primary) {
  --el-button-bg-color: #2d8cf0;
  --el-button-border-color: #2d8cf0;
  --el-button-hover-bg-color: #4da3f5;
  --el-button-hover-border-color: #4da3f5;
}

/* ============ 分配菜单弹框样式 ============ */
.menu-dialog-toolbar {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 4px 12px;
  border-bottom: 1px solid #f0f2f5;
  margin-bottom: 8px;
}

.menu-dialog-tip {
  margin-left: auto;
  color: #2d8cf0;
  font-size: 13px;
  font-weight: 500;
}

.assign-menu-dialog :deep(.el-dialog__body) {
  padding: 16px 20px 0;
}

.menu-tabs :deep(.el-tabs__header) {
  margin-bottom: 8px;
}

.menu-tabs :deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background: #ebeef5;
}

.menu-tabs :deep(.el-tabs__item) {
  font-size: 14px;
  font-weight: 500;
}

.menu-tree {
  max-height: 420px;
  overflow-y: auto;
  padding: 6px 4px 12px;
  background: #fafbfc;
  border-radius: 6px;
}

.menu-tree :deep(.el-tree-node__content) {
  height: 32px;
  padding-left: 6px !important;
}

.menu-tree :deep(.el-tree-node__content:hover) {
  background-color: #e6f1fe;
}

.menu-tree :deep(.el-tree-node__label) {
  font-size: 13.5px;
}
</style>
