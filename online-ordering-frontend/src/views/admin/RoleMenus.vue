<template>
  <!-- 角色菜单分配页面：左侧角色列表 + 右侧分组菜单树 -->
  <div class="role-menus-page">
    <el-row :gutter="16">
      <!-- 左侧：角色列表 -->
      <el-col :span="9">
        <el-card shadow="never">
          <template #header>
            <span class="card-title">角色列表</span>
          </template>
          <el-table
            :data="roleList"
            v-loading="roleLoading"
            stripe
            highlight-current-row
            @current-change="handleRoleSelect"
          >
            <el-table-column prop="roleName" label="角色名称" />
            <el-table-column prop="roleKey" label="角色标识" />
            <el-table-column label="操作" width="80">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleRoleSelect(row)">选择</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>

      <!-- 右侧：分组菜单树 -->
      <el-col :span="15">
        <el-card shadow="never">
          <template #header>
            <div class="card-header-row">
              <span class="card-title">
                菜单分配
                <template v-if="selectedRole">
                  —— {{ selectedRole.roleName }}
                  <el-tag size="small" type="info" effect="plain" style="margin-left:8px">
                    已选 {{ checkedCount }} / {{ totalMenuCount }}
                  </el-tag>
                </template>
              </span>
              <div>
                <el-button size="small" :disabled="!selectedRole" @click="handleCheckAll(true)">全选</el-button>
                <el-button size="small" :disabled="!selectedRole" @click="handleCheckAll(false)">取消</el-button>
                <el-button type="primary" :disabled="!selectedRole" @click="handleSave">保存</el-button>
              </div>
            </div>
          </template>

          <!-- 未选择角色时的提示 -->
          <el-empty v-if="!selectedRole" description="请在左侧选择一个角色" />

          <!-- 分组的菜单 Tabs -->
          <el-tabs v-else v-model="activeTab" class="menu-tabs">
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
                @check="updateCheckedCount"
              />
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, nextTick, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { role, menu } from '@/api'

/* ============ 角色列表 ============ */
const roleLoading = ref(false)
const roleList = ref([])
const selectedRole = ref(null)

async function loadRoles() {
  roleLoading.value = true
  try {
    const res = await role.getList({ pageSize: 999 })
    roleList.value = res.data.records || res.data.list || res.data
  } finally {
    roleLoading.value = false
  }
}

/* ============ 菜单树 ============ */
const menuTree = ref([])
const checkedMenuIds = ref([])
const activeTab = ref('admin')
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

function updateCheckedCount() {
  let total = 0
  for (const ref of Object.values(treeRefs.value)) {
    if (ref) total += ref.getCheckedKeys().length
  }
  checkedCount.value = total
}

function handleCheckAll(check) {
  const ref = treeRefs.value[activeTab.value]
  if (!ref) return
  const grp = groupedMenuTree.value.find(g => g.key === activeTab.value)
  if (!grp) return
  if (check) {
    ref.setCheckedKeys(collectIds(grp.menus))
  } else {
    ref.setCheckedKeys([])
  }
  updateCheckedCount()
}

async function loadMenuTree() {
  const res = await menu.getTree()
  menuTree.value = res.data || []
}

/* ============ 选择角色后加载已分配菜单 ============ */
async function handleRoleSelect(row) {
  if (!row) return
  selectedRole.value = row
  treeRefs.value = {}
  const res = await role.getMenuIds(row.id)
  checkedMenuIds.value = res.data || []
  // 默认 Tab：根据角色 key 自动定位
  const key = (row.roleKey || '').toLowerCase()
  if (key.includes('merchant')) activeTab.value = 'merchant'
  else if (key.includes('user')) activeTab.value = 'user'
  else activeTab.value = 'admin'
  await nextTick()
  updateCheckedCount()
}

/* ============ 保存分配 ============ */
async function handleSave() {
  if (!selectedRole.value) return
  const allChecked = []
  const allHalfChecked = []
  for (const ref of Object.values(treeRefs.value)) {
    if (!ref) continue
    allChecked.push(...ref.getCheckedKeys())
    allHalfChecked.push(...ref.getHalfCheckedKeys())
  }
  const menuIds = [...new Set([...allChecked, ...allHalfChecked])]
  await role.assignMenus(selectedRole.value.id, menuIds)
  ElMessage.success('菜单分配成功')
}

onMounted(() => {
  loadRoles()
  loadMenuTree()
})
</script>

<style scoped>
.role-menus-page {
  display: flex;
  flex-direction: column;
}

.card-title {
  font-weight: 600;
  font-size: 15px;
  color: #1a3c6e;
}

.card-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
}

.menu-tabs :deep(.el-tabs__header) {
  margin-bottom: 8px;
}

.menu-tabs :deep(.el-tabs__item) {
  font-size: 14px;
  font-weight: 500;
}

.menu-tree {
  max-height: 540px;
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

/* 主题色覆盖 */
.role-menus-page :deep(.el-button--primary) {
  --el-button-bg-color: #2d8cf0;
  --el-button-border-color: #2d8cf0;
  --el-button-hover-bg-color: #4da3f5;
  --el-button-hover-border-color: #4da3f5;
}
</style>
