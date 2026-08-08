<template>
  <div class="ai-toolbar">
    <el-button :icon="Plus" @click="emit('newChat')">新建聊天</el-button>
    <div class="toolbar-status">
      <template v-if="aiStore.sending">
        <el-button size="small" type="danger" :icon="VideoPause" @click="aiStore.stop()">
          停止生成
        </el-button>
      </template>
      <span v-else-if="aiStore.currentSessionId" class="session-id">
        {{ shortSessionId }}
      </span>
      <span v-else class="session-id">新会话</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Plus, VideoPause } from '@element-plus/icons-vue'
import { useAiStore } from '@/stores/ai'

const emit = defineEmits(['newChat'])
const aiStore = useAiStore()

const shortSessionId = computed(() =>
  aiStore.currentSessionId ? aiStore.currentSessionId.slice(-8) : ''
)
</script>

<style scoped>
.ai-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 16px;
  border-bottom: 1px solid var(--color-border);
  background: var(--color-card);
}

.session-id {
  font-size: 12px;
  color: var(--color-text-muted);
}
</style>
