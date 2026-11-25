<template>
  <el-upload
    class="avatar-uploader"
    action="/api/file/upload"
    :headers="uploadHeaders"
    :show-file-list="false"
    :on-success="handleSuccess"
    :before-upload="beforeUpload"
    accept="image/*"
  >
    <img v-if="imageUrl" :src="imageUrl" class="uploaded-avatar" />
    <el-icon v-else class="avatar-uploader-icon"><UserFilled /></el-icon>
  </el-upload>
</template>

<script setup>
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { UserFilled } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: { type: String, default: '' },
  width: { type: String, default: '100px' },
  height: { type: String, default: '100px' }
})

const emit = defineEmits(['update:modelValue'])

const uploadHeaders = computed(() => ({
  Authorization: localStorage.getItem('token') || ''
}))

const imageUrl = computed(() => {
  if (!props.modelValue) return ''
  if (props.modelValue.startsWith('http')) return props.modelValue
  return props.modelValue
})

function beforeUpload(file) {
  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('只支持 JPG/PNG/GIF/WEBP 格式的图片')
    return false
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

function handleSuccess(response) {
  if (response.code === 200) {
    emit('update:modelValue', response.data)
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}
</script>

<style scoped>
.avatar-uploader :deep(.el-upload) {
  width: v-bind(width);
  height: v-bind(height);
  border: 1px dashed #d9d9d9;
  border-radius: 50%;
  cursor: pointer;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.2s;
}

.avatar-uploader :deep(.el-upload:hover) {
  border-color: #2d8cf0;
}

.uploaded-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-uploader-icon {
  font-size: 32px;
  color: #8c939d;
}
</style>
