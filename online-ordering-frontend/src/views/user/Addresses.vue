<template>
  <div class="addresses-page">
    <div class="page-header">
      <div>
        <h2 class="page-title">📍 我的收货地址</h2>
        <p class="page-sub">妥妥送达，地址要填好哦～</p>
      </div>
      <button class="add-btn" @click="openDialog()">
        <span>+</span> 新增地址
      </button>
    </div>

    <div v-loading="loading" class="address-list">
      <el-empty v-if="!loading && !addresses.length" description="还没有地址，快来添加一个吧 ✨" />

      <div v-for="item in addresses" :key="item.id" class="address-card dopa-card">
        <div class="card-left">
          <div class="addr-icon">📍</div>
          <div class="addr-info">
            <div class="contact-row">
              <span class="contact-name">{{ item.contactName }}</span>
              <span class="contact-phone">{{ item.contactPhone }}</span>
              <span v-if="item.isDefault === 1" class="default-tag">⭐ 默认</span>
            </div>
            <div class="address-text">
              {{ item.address }}{{ item.detailAddress ? ' · ' + item.detailAddress : '' }}
            </div>
          </div>
        </div>
        <div class="card-right">
          <button class="op-btn edit" @click="openDialog(item)">编辑</button>
          <button
            v-if="item.isDefault !== 1"
            class="op-btn default"
            @click="handleSetDefault(item)"
          >设为默认</button>
          <button class="op-btn del" @click="handleDelete(item)">删除</button>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '✏️ 编辑地址' : '✨ 新增地址'"
      width="500px"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="form.contactName" placeholder="请输入联系人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入省市区街道地址" />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="form.detailAddress" placeholder="门牌号、楼层等（选填）" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { address } from '@/api'

const loading = ref(false)
const addresses = ref([])

async function fetchList() {
  loading.value = true
  try {
    const res = await address.getList()
    addresses.value = res.data || []
  } finally {
    loading.value = false
  }
}

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const submitting = ref(false)
const editId = ref(null)

const form = reactive({
  contactName: '',
  contactPhone: '',
  address: '',
  detailAddress: '',
  isDefault: 0
})

const rules = {
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }]
}

function openDialog(item) {
  if (item) {
    isEdit.value = true
    editId.value = item.id
    Object.assign(form, {
      contactName: item.contactName || '',
      contactPhone: item.contactPhone || '',
      address: item.address || '',
      detailAddress: item.detailAddress || '',
      isDefault: item.isDefault || 0
    })
  } else {
    isEdit.value = false
    editId.value = null
    resetForm()
  }
  dialogVisible.value = true
}

function resetForm() {
  Object.assign(form, { contactName: '', contactPhone: '', address: '', detailAddress: '', isDefault: 0 })
  formRef.value?.resetFields()
}

async function handleSubmit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await address.update(editId.value, { ...form })
    } else {
      await address.create({ ...form })
    }
    ElMessage.success(isEdit.value ? '修改成功 ✨' : '新增成功 🎉')
    dialogVisible.value = false
    fetchList()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(item) {
  await ElMessageBox.confirm('确定删除该地址吗？', '提示', { type: 'warning' })
  await address.deleteById(item.id)
  ElMessage.success('已删除')
  fetchList()
}

async function handleSetDefault(item) {
  await address.setDefault(item.id)
  ElMessage.success('已设为默认地址 ⭐')
  fetchList()
}

onMounted(fetchList)
</script>

<style scoped>
.addresses-page { padding: 4px; }

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 22px;
  background: linear-gradient(135deg, #fff 0%, #ffe4ee 100%);
  padding: 22px 26px;
  border-radius: 22px;
  box-shadow: 0 8px 22px rgba(255, 77, 141, .12);
}
.page-title {
  font-size: 22px;
  font-weight: 900;
  color: #2c1f3d;
  margin: 0 0 4px;
  letter-spacing: 1px;
}
.page-sub { margin: 0; font-size: 13px; color: #b39bcb; }

.add-btn {
  background: linear-gradient(135deg, #ff4d8d, #ff6b9d);
  color: #fff;
  border: none;
  padding: 12px 24px;
  border-radius: 999px;
  font-weight: 800;
  font-size: 14px;
  cursor: pointer;
  letter-spacing: 1px;
  box-shadow: 0 6px 14px rgba(255, 77, 141, .3);
  transition: transform .2s;
  display: flex; align-items: center; gap: 6px;
}
.add-btn span { font-size: 18px; line-height: 1; }
.add-btn:hover { transform: translateY(-2px); }

.address-list { display: flex; flex-direction: column; gap: 14px; }
.address-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 22px !important;
  transition: all .2s;
}
.address-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 28px rgba(255, 77, 141, .16);
}

.card-left { display: flex; gap: 16px; align-items: center; flex: 1; min-width: 0; }
.addr-icon {
  font-size: 28px;
  width: 56px; height: 56px;
  border-radius: 18px;
  background: linear-gradient(135deg, #ffe4ee, #fff5f9);
  display: flex; align-items: center; justify-content: center;
  flex-shrink: 0;
}
.addr-info { flex: 1; min-width: 0; }
.contact-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
  flex-wrap: wrap;
}
.contact-name {
  font-size: 16px;
  font-weight: 800;
  color: #2c1f3d;
}
.contact-phone {
  font-size: 13px;
  color: #6b5d7c;
  font-weight: 600;
}
.default-tag {
  background: linear-gradient(135deg, #ffd93d, #ffb800);
  color: #fff;
  font-size: 11px;
  font-weight: 800;
  padding: 3px 10px;
  border-radius: 999px;
}
.address-text {
  font-size: 13px;
  color: #6b5d7c;
  line-height: 1.5;
}

.card-right { display: flex; gap: 8px; flex-shrink: 0; flex-wrap: wrap; justify-content: flex-end; }
.op-btn {
  border: 2px solid;
  background: #fff;
  padding: 6px 14px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
  transition: all .15s;
}
.op-btn.edit { color: #00d9a3; border-color: #00d9a3; }
.op-btn.edit:hover { background: #00d9a3; color: #fff; }
.op-btn.default { color: #4dabff; border-color: #4dabff; }
.op-btn.default:hover { background: #4dabff; color: #fff; }
.op-btn.del { color: #ff4d8d; border-color: #ff4d8d; }
.op-btn.del:hover { background: #ff4d8d; color: #fff; }
</style>
