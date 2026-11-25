<template>
  <!-- 个人中心页面（管理员/商家/用户通用） -->
  <div class="profile-page">
    <el-card shadow="never">
      <el-tabs v-model="activeTab">
        <!-- 个人信息 -->
        <el-tab-pane label="个人信息" name="info">
          <!-- 头像上传 -->
          <div style="text-align: center; margin-bottom: 20px;">
            <AvatarUpload v-model="profileForm.avatar" :width="'100px'" :height="'100px'" @update:modelValue="handleAvatarChange" />
            <p style="margin-top: 8px; color: #999; font-size: 13px;">点击上传头像</p>
          </div>

          <el-form ref="profileRef" :model="profileForm" :rules="profileRules" label-width="90px" style="max-width: 480px; margin: 0 auto;">
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="profileForm.gender">
                <el-radio :value="0">未知</el-radio>
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveProfile">保存</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 修改密码 -->
        <el-tab-pane label="修改密码" name="password">
          <el-form ref="pwdRef" :model="pwdForm" :rules="pwdRules" label-width="110px" style="max-width: 480px; margin: 0 auto;">
            <el-form-item label="旧密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入旧密码" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码" />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSavePassword">保存</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 账号信息（只读） -->
        <el-tab-pane label="账号信息" name="account">
          <el-descriptions :column="1" border style="max-width: 480px; margin: 0 auto;">
            <el-descriptions-item label="用户名">{{ accountInfo.username }}</el-descriptions-item>
            <el-descriptions-item label="用户类型">{{ userTypeLabel }}</el-descriptions-item>
            <el-descriptions-item label="角色">{{ accountInfo.roleName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ formatDateTime(accountInfo.createTime) }}</el-descriptions-item>
          </el-descriptions>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { auth } from '@/api'
import { useUserStore } from '@/store'
import { formatDateTime } from '@/utils/date'
import AvatarUpload from '@/components/AvatarUpload.vue'

const store = useUserStore()
const activeTab = ref('info')

/* ============ 个人信息 ============ */
const profileRef = ref(null)
const profileForm = reactive({
  avatar: '',
  nickname: '',
  phone: '',
  email: '',
  gender: 0
})

const profileRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }]
}

/** 头像上传成功后同步到服务端和 store */
async function handleAvatarChange(avatarUrl) {
  await auth.updateProfile({ avatar: avatarUrl })
  store.setUserInfo({ ...store.userInfo, avatar: avatarUrl })
}

async function handleSaveProfile() {
  await profileRef.value.validate()
  await auth.updateProfile(profileForm)
  ElMessage.success('保存成功')
  // 同步更新 store 中的用户信息
  store.setUserInfo({ ...store.userInfo, ...profileForm })
}

/* ============ 修改密码 ============ */
const pwdRef = ref(null)
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

/** 确认密码校验器 */
const validateConfirm = (_rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

async function handleSavePassword() {
  await pwdRef.value.validate()
  await auth.updatePassword(pwdForm)
  ElMessage.success('密码修改成功')
  // 清空表单
  Object.assign(pwdForm, { oldPassword: '', newPassword: '', confirmPassword: '' })
}

/* ============ 账号信息（只读） ============ */
const accountInfo = reactive({
  username: '',
  userType: '',
  roleName: '',
  createTime: ''
})

const userTypeMap = { 1: '普通用户', 2: '商家', 3: '管理员' }
const userTypeLabel = computed(() => userTypeMap[accountInfo.userType] || accountInfo.userType || '-')

/* ============ 初始化：拉取最新用户信息 ============ */
function fillInfo(info) {
  Object.assign(profileForm, {
    avatar: info.avatar || '',
    nickname: info.nickname || '',
    phone: info.phone || '',
    email: info.email || '',
    gender: info.gender ?? 0
  })
  Object.assign(accountInfo, {
    username: info.username || '',
    userType: info.userType || '',
    roleName: info.roleName || '',
    createTime: info.createTime || ''
  })
}

onMounted(async () => {
  try {
    const res = await auth.getInfo()
    const info = res.data || res || {}
    fillInfo(info)
  } catch {
    const info = store.userInfo || {}
    fillInfo(info)
  }
})
</script>

<style scoped>
.profile-page {
  max-width: 720px;
  margin: 0 auto;
}

/* 主题色覆盖 */
.profile-page :deep(.el-button--primary) {
  --el-button-bg-color: #2d8cf0;
  --el-button-border-color: #2d8cf0;
  --el-button-hover-bg-color: #4da3f5;
  --el-button-hover-border-color: #4da3f5;
}

.profile-page :deep(.el-tabs__item.is-active) {
  color: #2d8cf0;
}

.profile-page :deep(.el-tabs__active-bar) {
  background-color: #2d8cf0;
}
</style>
