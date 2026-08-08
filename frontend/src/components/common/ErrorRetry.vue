<template>
  <div class="error-retry">
    <el-result icon="error" :title="title" :sub-title="message">
      <template #extra>
        <el-button type="primary" @click="emit('retry')">重新加载</el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    default: '加载失败'
  },
  message: {
    type: String,
    default: '接口请求异常，请稍后重试'
  }
})

const emit = defineEmits(['retry'])
</script>

<style scoped>
.error-retry {
  padding: 24px 0;
}
</style>
