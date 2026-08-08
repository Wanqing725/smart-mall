<template>
  <div class="avatar-uploader">
    <div class="avatar-preview">
      <el-avatar :size="96" :src="modelValue || ''">
        {{ initial }}
      </el-avatar>
      <el-button size="small" class="change-btn" @click="fileInput.click()">
        更换头像
      </el-button>
    </div>
    <input
      ref="fileInput"
      type="file"
      accept="image/*"
      class="file-input"
      @change="onFileChange"
    />

    <el-dialog v-model="cropVisible" title="裁剪头像" width="480px" :close-on-click-modal="false">
      <div class="crop-box">
        <img ref="cropImg" :src="previewUrl" alt="avatar" />
      </div>
      <template #footer>
        <el-button :disabled="uploading" @click="closeCrop">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="confirmCrop">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, ref } from 'vue'
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import Cropper from 'cropperjs'
import 'cropperjs/dist/cropper.css'
import { uploadAvatar } from '@/api/user'
import { compressImage } from '@/utils/image'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  nickname: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

const fileInput = ref()
const cropImg = ref()
const cropVisible = ref(false)
const previewUrl = ref('')
const uploading = ref(false)
let cropper = null

const initial = computed(() => (props.nickname || 'U').slice(0, 1).toUpperCase())

function onFileChange(event) {
  const file = event.target.files?.[0]
  if (!file) return
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('图片不能超过 5MB')
    return
  }
  previewUrl.value = URL.createObjectURL(file)
  cropVisible.value = true
  nextTick(() => {
    cropper = new Cropper(cropImg.value, {
      aspectRatio: 1,
      viewMode: 1,
      autoCropArea: 1,
      background: false
    })
  })
  event.target.value = ''
}

function closeCrop() {
  destroyCropper()
  cropVisible.value = false
  URL.revokeObjectURL(previewUrl.value)
}

function destroyCropper() {
  if (cropper) {
    cropper.destroy()
    cropper = null
  }
}

async function confirmCrop() {
  if (!cropper) return
  const canvas = cropper.getCroppedCanvas({ width: 300, height: 300 })
  let blob = await new Promise((resolve) => canvas.toBlob(resolve, 'image/webp', 0.85))
  if (!blob) {
    blob = await new Promise((resolve) => canvas.toBlob(resolve, 'image/png'))
  }
  // 二次压缩兜底（WebP 输出）
  blob = await compressImage(blob, { maxSize: 300, quality: 0.85 })
  uploading.value = true
  try {
    const res = await uploadAvatar(new File([blob], 'avatar.webp', { type: blob.type }))
    emit('update:modelValue', res.data)
    ElMessage.success('头像更新成功')
    closeCrop()
  } catch {
    // 错误提示已统一处理
  } finally {
    uploading.value = false
  }
}
</script>

<style scoped>
.avatar-uploader {
  display: inline-block;
}

.avatar-preview {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.file-input {
  display: none;
}

.crop-box {
  height: 360px;
  overflow: hidden;
}

.crop-box img {
  max-width: 100%;
}
</style>
