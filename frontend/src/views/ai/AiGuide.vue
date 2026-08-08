<template>
  <div class="ai-page container">
    <div class="ai-page-body">
      <ChatWindow />
    </div>
  </div>
</template>

<script setup>
import ChatWindow from '@/components/ai/ChatWindow.vue'
</script>

<style scoped>
.ai-page {
  padding-top: 16px;
}

.ai-page-body {
  height: calc(100vh - 120px);
  min-height: 480px;
}
</style>
