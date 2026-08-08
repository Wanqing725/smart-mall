<template>
  <div class="empty">
    <el-empty :description="description">
      <slot />
    </el-empty>
  </div>
</template>

<script setup>
defineProps({
  description: {
    type: String,
    default: '暂无数据'
  }
})
</script>

<style scoped>
.empty {
  padding: 32px 0;
}
</style>
