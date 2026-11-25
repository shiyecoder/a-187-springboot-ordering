<template>
  <div class="login-page">
    <div class="login-card">
      <div class="card-left">
        <div class="overlay">
          <h1>网上订餐系统</h1>
          <p>基于B/S模式的智能订餐平台</p>
        </div>
      </div>
      <div class="card-right">
        <h2>欢迎登录</h2>
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="用户名"
              size="large"
              :prefix-icon="User"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              size="large"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          <el-form-item>
            <el-checkbox v-model="rememberMe">记住密码</el-checkbox>
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              :loading="loading"
              class="submit-btn"
              @click="handleLogin"
            >登 录</el-button>
          </el-form-item>
        </el-form>
        <p class="to-register">没有账号？<router-link to="/register">立即注册</router-link></p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { auth } from '@/api'
import { useUserStore } from '@/store'

const router = useRouter()
const store = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await auth.login({ username: form.username, password: form.password })
      const { token, user, menus } = res.data
      store.setToken(token)
      store.setUserInfo(user)
      store.setMenus(menus)
      ElMessage.success('登录成功')
      if (user.userType === 3) router.push('/admin/dashboard')
      else if (user.userType === 2) router.push('/merchant/dashboard')
      else router.push('/user/home')
    } catch (err) {
      ElMessage.error(err.response?.data?.message || '登录失败，请检查用户名和密码')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f2f5;
}

.login-card {
  display: flex;
  width: 820px;
  min-height: 460px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 6px 30px rgba(0, 0, 0, 0.12);
}

.card-left {
  width: 380px;
  flex-shrink: 0;
  background: url('/login-bg.jpg') center / cover no-repeat;
  position: relative;
}

.card-left .overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(15, 35, 62, 0.82), rgba(26, 60, 110, 0.72));
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  padding: 40px 32px;
}

.card-left h1 {
  margin: 0 0 6px;
  font-size: 26px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 2px;
}

.card-left p {
  margin: 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
}

.card-right {
  flex: 1;
  background: #fff;
  padding: 56px 44px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.card-right h2 {
  margin: 0 0 30px;
  font-size: 22px;
  font-weight: 600;
  color: #1a3c6e;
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

.to-register {
  margin: 18px 0 0;
  text-align: center;
  font-size: 13px;
  color: #999;
}

.to-register a {
  color: #1a3c6e;
  text-decoration: none;
  font-weight: 500;
}

.to-register a:hover {
  text-decoration: underline;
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

:deep(.el-checkbox__input.is-checked .el-checkbox__inner) {
  background-color: #1a3c6e;
  border-color: #1a3c6e;
}

:deep(.el-checkbox__label) {
  color: #999;
  font-size: 13px;
}

@media (max-width: 860px) {
  .login-card {
    flex-direction: column;
    width: 92%;
    max-width: 400px;
  }
  .card-left {
    width: 100%;
    height: 160px;
  }
  .card-right {
    padding: 32px 28px;
  }
}
</style>
