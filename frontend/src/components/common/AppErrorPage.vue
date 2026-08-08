<template>
  <div class="error-page">
    <el-result :icon="icon" :title="title" :sub-title="description">
      <template #extra>
        <el-button type="primary" @click="router.push(home)">返回首页</el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

defineProps({
  icon: {
    type: String,
    default: 'warning'
  },
  title: {
    type: String,
    default: '404'
  },
  description: {
    type: String,
    default: '页面不存在'
  },
  home: {
    type: String,
    default: '/'
  }
})

const router = useRouter()
</script>

<style scoped>
.error-page {
  min-height: 60vh;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
