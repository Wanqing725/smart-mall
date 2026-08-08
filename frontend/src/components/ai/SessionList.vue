<template>
  <div class="session-list">
    <div
      v-for="session in aiStore.sessions"
      :key="session.sessionId"
      class="session-item"
      :class="{ active: aiStore.currentSessionId === session.sessionId }"
      @click="aiStore.openSession(session.sessionId)"
    >
      <div class="session-head">
        <span class="session-title">会话</span>
        <span class="session-time">{{ formatTime(session.lastTime) }}</span>
      </div>
      <p class="session-preview ellipsis">{{ session.lastMessage }}</p>
      <span class="session-count">{{ session.messageCount }} 条消息</span>
    </div>
    <Empty v-if="!aiStore.loadingSessions && !aiStore.sessions.length" description="暂无会话" />
  </div>
</template>

<script setup>
import { useAiStore } from '@/stores/ai'
import Empty from '@/components/common/Empty.vue'

const aiStore = useAiStore()

function formatTime(value) {
  return value ? String(value).slice(5, 16).replace('T', ' ') : '-'
}
</script>

<style scoped>
.session-list {
  padding: 8px;
  overflow-y: auto;
}

.session-item {
  padding: 10px 12px;
  border-radius: 8px;
  cursor: pointer;
  margin-bottom: 6px;
  transition: background 0.2s;
}

.session-item:hover {
  background: var(--color-bg);
}

.session-item.active {
  background: var(--color-primary-light);
}

.session-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.session-title {
  font-size: 13px;
  font-weight: 600;
}

.session-time {
  font-size: 11px;
  color: var(--color-text-muted);
}

.session-preview {
  margin-top: 4px;
  font-size: 12px;
  color: var(--color-text-secondary);
}

.session-count {
  font-size: 11px;
  color: var(--color-text-muted);
}
</style>
