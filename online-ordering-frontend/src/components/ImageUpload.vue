<template>
  <el-upload
    class="image-uploader"
    action="/api/file/upload"
    :headers="uploadHeaders"
    :show-file-list="false"
    :on-success="handleSuccess"
    :before-upload="beforeUpload"
    accept="image/*"
  >
    <el-image v-if="imageUrl" :src="imageUrl" class="uploaded-image" fit="cover">
      <template #error>
        <div class="image-error-slot">
          <el-icon :size="28"><Plus /></el-icon>
        </div>
      </template>
    </el-image>
    <el-icon v-else class="image-uploader-icon"><Plus /></el-icon>
  </el-upload>
</template>

<script setup>
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: { type: String, default: '' },
  width: { type: String, default: '120px' },
  height: { type: String, default: '120px' }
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
.image-uploader :deep(.el-upload) {
  width: v-bind(width);
  height: v-bind(height);
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.2s;
}

.image-uploader :deep(.el-upload:hover) {
  border-color: #2d8cf0;
}

.uploaded-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}

.image-error-slot {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #8c939d;
}
</style>
