<template>
  <!-- 店铺管理页面 -->
  <div class="page-container">
    <el-card shadow="never" class="store-card">
      <template #header>
        <span class="card-header-title">店铺信息</span>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
        v-loading="loading"
        style="max-width: 600px;"
      >
        <el-form-item label="店铺名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入店铺名称" />
        </el-form-item>

        <el-form-item label="店铺Logo" prop="logo">
          <ImageUpload v-model="form.logo" />
        </el-form-item>

        <el-form-item label="店铺图片" prop="image">
          <ImageUpload v-model="form.image" width="200px" height="120px" />
        </el-form-item>

        <el-form-item label="店铺描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入店铺描述" />
        </el-form-item>

        <el-form-item label="店铺地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入店铺地址" />
        </el-form-item>

        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>

        <el-form-item label="营业时间" prop="businessHours">
          <el-input v-model="form.businessHours" placeholder="例：09:00-21:00" />
        </el-form-item>

        <el-form-item label="起送价" prop="minPrice">
          <el-input-number v-model="form.minPrice" :min="0" :precision="2" :step="1" controls-position="right" />
        </el-form-item>

        <el-form-item label="配送费" prop="deliveryFee">
          <el-input-number v-model="form.deliveryFee" :min="0" :precision="2" :step="0.5" controls-position="right" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { merchant } from '@/api'
import ImageUpload from '@/components/ImageUpload.vue'

const formRef = ref(null)
const loading = ref(false)
const saving = ref(false)
const storeId = ref(null)

/* ---- 表单数据 ---- */
const form = reactive({
  name: '',
  logo: '',
  image: '',
  description: '',
  address: '',
  phone: '',
  businessHours: '',
  minPrice: 0,
  deliveryFee: 0
})

const rules = {
  name: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  address: [{ required: true, message: '请输入店铺地址', trigger: 'blur' }]
}

/** 加载店铺信息 */
async function loadStore() {
  loading.value = true
  try {
    const res = await merchant.getMine()
    const d = res.data || res
    storeId.value = d.id
    Object.assign(form, {
      name: d.storeName || d.name || '',
      logo: d.storeLogo || d.logo || '',
      image: d.storeImage || d.image || '',
      description: d.description || '',
      address: d.address || '',
      phone: d.phone || '',
      businessHours: d.businessHours || '',
      minPrice: d.minPrice ?? 0,
      deliveryFee: d.deliveryFee ?? 0
    })
  } catch {
    ElMessage.error('获取店铺信息失败')
  } finally {
    loading.value = false
  }
}

/** 保存店铺信息 */
async function handleSave() {
  await formRef.value.validate()
  saving.value = true
  try {
    await merchant.update(storeId.value, {
      storeName: form.name,
      storeLogo: form.logo,
      storeImage: form.image,
      description: form.description,
      address: form.address,
      phone: form.phone,
      businessHours: form.businessHours,
      minPrice: form.minPrice,
      deliveryFee: form.deliveryFee
    })
    ElMessage.success('保存成功')
  } catch {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(() => loadStore())
</script>

<style scoped>
.page-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.store-card { border-radius: 6px; }
.card-header-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a3c6e;
}

/* 主题色覆盖 */
.store-card :deep(.el-button--primary) {
  --el-button-bg-color: #2d8cf0;
  --el-button-border-color: #2d8cf0;
  --el-button-hover-bg-color: #4da3f5;
  --el-button-hover-border-color: #4da3f5;
}
</style>
