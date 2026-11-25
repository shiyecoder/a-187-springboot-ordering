<template>
  <div class="register-page">
    <div class="register-card">
      <div class="card-banner">
        <div class="overlay">
          <h1>网上订餐系统</h1>
          <p>创建账号，开始点餐</p>
        </div>
      </div>

      <div class="card-body">
        <el-tabs v-model="activeTab" class="role-tabs">
          <el-tab-pane label="用户注册" name="user" />
          <el-tab-pane label="商家入驻" name="merchant" />
        </el-tabs>

        <el-form
          ref="formRef"
          :model="form"
          :rules="currentRules"
          label-position="top"
          @keyup.enter="handleRegister"
        >
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="用户名" prop="username">
                <el-input v-model="form.username" placeholder="3-20个字符" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="昵称">
                <el-input v-model="form.nickname" placeholder="选填" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="密码" prop="password">
                <el-input v-model="form.password" type="password" placeholder="至少6位" show-password />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="form.confirmPassword" type="password" placeholder="再次输入" show-password />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="手机号">
            <el-input v-model="form.phone" placeholder="选填" />
          </el-form-item>

          <template v-if="activeTab === 'merchant'">
            <div class="section-line"><span>店铺信息</span></div>

            <el-form-item label="店铺名称" prop="storeName">
              <el-input v-model="merchantForm.storeName" placeholder="请输入店铺名称" />
            </el-form-item>

            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="店铺地址">
                  <el-input v-model="merchantForm.storeAddress" placeholder="选填" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="店铺电话">
                  <el-input v-model="merchantForm.storePhone" placeholder="选填" />
                </el-form-item>
              </el-col>
            </el-row>
          </template>

          <el-form-item style="margin-top: 8px">
            <el-button
              type="primary"
              class="submit-btn"
              :loading="loading"
              @click="handleRegister"
            >注 册</el-button>
          </el-form-item>
        </el-form>

        <p class="to-login">已有账号？<router-link to="/login">返回登录</router-link></p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { auth } from '@/api'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const activeTab = ref('user')

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  phone: ''
})

const merchantForm = reactive({
  storeName: '',
  storeAddress: '',
  storePhone: ''
})

const validateConfirm = (_r, v, cb) => {
  v !== form.password ? cb(new Error('两次密码不一致')) : cb()
}

const baseRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const currentRules = computed(() =>
  activeTab.value === 'merchant'
    ? { ...baseRules, storeName: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }] }
    : baseRules
)

const handleRegister = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const roleType = activeTab.value === 'user' ? 1 : 2
      const data = {
        username: form.username,
        password: form.password,
        nickname: form.nickname,
        phone: form.phone,
        roleType
      }
      if (roleType === 2) {
        data.storeName = merchantForm.storeName
        data.storeAddress = merchantForm.storeAddress
        data.storePhone = merchantForm.storePhone
      }
      await auth.register(data)
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } catch (err) {
      ElMessage.error(err.response?.data?.message || '注册失败')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
  padding: 32px 16px;
  box-sizing: border-box;
}

.register-card {
  width: 520px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 6px 30px rgba(0, 0, 0, 0.12);
  background: #fff;
}

.card-banner {
  height: 130px;
  background: url('/login-bg.jpg') center / cover no-repeat;
  position: relative;
}

.card-banner .overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(15, 35, 62, 0.82), rgba(26, 60, 110, 0.72));
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.card-banner h1 {
  margin: 0 0 4px;
  font-size: 22px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 2px;
}

.card-banner p {
  margin: 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
}

.card-body {
  padding: 20px 36px 28px;
}

.section-line {
  display: flex;
  align-items: center;
  margin: 4px 0 18px;
  font-size: 12px;
  color: #999;
}

.section-line::before,
.section-line::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #e8e8e8;
}

.section-line span {
  padding: 0 10px;
}

.submit-btn {
  width: 100%;
  height: 42px;
  font-size: 15px;
  letter-spacing: 8px;
  background: #1a3c6e;
  border-color: #1a3c6e;
  border-radius: 6px;
}

.submit-btn:hover,
.submit-btn:focus {
  background: #254d87;
  border-color: #254d87;
}

.to-login {
  margin: 12px 0 0;
  text-align: center;
  font-size: 13px;
  color: #999;
}

.to-login a {
  color: #1a3c6e;
  text-decoration: none;
  font-weight: 500;
}

.to-login a:hover {
  text-decoration: underline;
}

:deep(.role-tabs .el-tabs__nav-wrap::after) {
  display: none;
}

:deep(.role-tabs .el-tabs__item) {
  font-size: 14px;
  font-weight: 500;
  color: #999;
}

:deep(.role-tabs .el-tabs__item.is-active) {
  color: #1a3c6e;
}

:deep(.role-tabs .el-tabs__active-bar) {
  background-color: #1a3c6e;
}

:deep(.el-form-item__label) {
  font-size: 13px;
  color: #666;
  padding-bottom: 2px;
}

:deep(.el-input__wrapper) {
  border-radius: 6px;
  box-shadow: 0 0 0 1px #dcdfe6 inset;
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #b0bec5 inset;
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #1a3c6e inset !important;
}

@media (max-width: 560px) {
  .register-card {
    width: 100%;
    max-width: 400px;
  }
  .card-body {
    padding: 20px 24px 24px;
  }
  :deep(.el-col-12) {
    max-width: 100%;
    flex: 0 0 100%;
  }
}
</style>
