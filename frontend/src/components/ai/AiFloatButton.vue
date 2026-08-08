<template>
  <div class="ai-float">
    <el-button
      class="float-btn"
      circle
      size="large"
      :icon="ChatDotRound"
      @click="visible = true"
    />
    <el-drawer
      v-model="visible"
      title="AI 智能客服"
      size="720px"
      :with-header="false"
      destroy-on-close
    >
      <ChatWindow />
    </el-drawer>
  </div>
</template>

<script setup>
import { defineAsyncComponent, ref } from 'vue'
import { ChatDotRound } from '@element-plus/icons-vue'

const ChatWindow = defineAsyncComponent(() => import('./ChatWindow.vue'))

const visible = ref(false)
</script>

<style scoped>
.ai-float {
  position: fixed;
  right: 24px;
  bottom: 80px;
  z-index: 90;
}

.float-btn {
  width: 52px;
  height: 52px;
  font-size: 24px;
  box-shadow: 0 4px 16px rgba(255, 77, 0, 0.35);
}
</style>
