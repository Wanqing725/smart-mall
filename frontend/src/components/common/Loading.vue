<template>
  <div class="loading" :style="{ minHeight: minHeight + 'px' }">
    <el-skeleton animated :rows="rows" />
  </div>
</template>

<script setup>
defineProps({
  rows: {
    type: Number,
    default: 4
  },
  minHeight: {
    type: Number,
    default: 240
  }
})
</script>

<style scoped>
.loading {
  width: 100%;
  padding: 12px 0;
}
</style>
