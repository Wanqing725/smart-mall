<template>
  <div class="chat-window">
    <AiToolbar @new-chat="aiStore.newChat()" />
    <div class="chat-body">
      <aside class="chat-sidebar">
        <SessionList />
      </aside>
      <div class="chat-main">
        <div ref="scrollRef" class="message-list" @scroll="onScroll">
          <Loading v-if="aiStore.loadingMessages" :rows="3" :min-height="200" />
          <Empty
            v-else-if="!aiStore.messages.length"
            description="你好，我是 smart-mall 智能客服，有什么可以帮你？"
          />
          <template v-else>
            <MessageBubble
              v-for="message in aiStore.messages"
              :key="message.id"
              :message="message"
            />
          </template>
        </div>
        <ChatInput :sending="aiStore.sending" @send="onSend" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onMounted, ref, watch } from 'vue'
import { useAiStore } from '@/stores/ai'
import AiToolbar from './AiToolbar.vue'
import SessionList from './SessionList.vue'
import MessageBubble from './MessageBubble.vue'
import ChatInput from './ChatInput.vue'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'

const aiStore = useAiStore()
const scrollRef = ref()
let stickToBottom = true

onMounted(() => {
  aiStore.fetchSessions()
})

watch(
  () => aiStore.messages.map((message) => message.content).join('|'),
  async () => {
    if (stickToBottom) {
      await nextTick()
      scrollToBottom()
    }
  }
)

function onScroll() {
  const el = scrollRef.value
  if (!el) return
  stickToBottom = el.scrollHeight - el.scrollTop - el.clientHeight < 60
}

function scrollToBottom() {
  const el = scrollRef.value
  if (el) {
    el.scrollTop = el.scrollHeight
  }
}

function onSend(text) {
  aiStore.send(text)
}
</script>

<style scoped>
.chat-window {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: var(--color-bg);
  border-radius: var(--radius);
  overflow: hidden;
}

.chat-body {
  display: flex;
  flex: 1;
  min-height: 0;
}

.chat-sidebar {
  width: 240px;
  flex-shrink: 0;
  border-right: 1px solid var(--color-border);
  background: var(--color-card);
  overflow-y: auto;
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

@media (max-width: 768px) {
  .chat-sidebar {
    display: none;
  }
}
</style>
