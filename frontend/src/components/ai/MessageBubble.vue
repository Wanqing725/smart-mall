<template>
  <div class="message-row" :class="message.role">
    <div v-if="message.role === 'assistant'" class="avatar">
      <el-icon :size="18"><MagicStick /></el-icon>
    </div>
    <div class="bubble">
      <template v-if="message.role === 'user'">
        <p class="user-text">{{ message.content }}</p>
      </template>
      <template v-else>
        <div v-if="message.error" class="error-text">{{ message.error }}</div>
        <MarkdownRenderer v-else-if="message.content" :content="message.content" />
        <TypingIndicator v-if="message.streaming" class="typing-indicator" />
        <div v-if="message.role === 'assistant' && message.usage" class="usage">
          共 {{ message.usage.total }} tokens
        </div>
        <div v-if="!message.streaming && !message.error" class="bubble-tools">
          <el-tooltip content="复制回答">
            <el-button text size="small" :icon="CopyDocument" @click="copy" />
          </el-tooltip>
          <el-tooltip content="重新回答">
            <el-button text size="small" :icon="RefreshRight" @click="aiStore.regenerate()" />
          </el-tooltip>
          <el-tooltip content="点赞">
            <el-button
              text
              size="small"
              :icon="Pointer"
              :type="message.feedback === 'up' ? 'success' : 'default'"
              @click="aiStore.setFeedback(message.id, 'up')"
            />
          </el-tooltip>
          <el-tooltip content="点踩">
            <el-button
              text
              size="small"
              :icon="Pointer"
              :type="message.feedback === 'down' ? 'danger' : 'default'"
              class="down-icon"
              @click="aiStore.setFeedback(message.id, 'down')"
            />
          </el-tooltip>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import { CopyDocument, MagicStick, Pointer, RefreshRight } from '@element-plus/icons-vue'
import { useAiStore } from '@/stores/ai'
import MarkdownRenderer from './MarkdownRenderer.vue'
import TypingIndicator from './TypingIndicator.vue'

const props = defineProps({
  message: {
    type: Object,
    required: true
  }
})

const aiStore = useAiStore()

async function copy() {
  try {
    await navigator.clipboard.writeText(props.message.content)
    ElMessage.success('已复制')
  } catch {
    ElMessage.warning('复制失败')
  }
}
</script>

<style scoped>
.message-row {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}

.message-row.user {
  flex-direction: row-reverse;
}

.avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--color-primary), #ff7a3d);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.bubble {
  max-width: 76%;
  padding: 10px 14px;
  border-radius: 10px;
  background: var(--color-card);
  border: 1px solid var(--color-border);
  min-width: 0;
}

.message-row.user .bubble {
  background: var(--color-primary);
  border-color: var(--color-primary);
  color: #fff;
}

.user-text {
  white-space: pre-wrap;
  word-break: break-word;
}

.error-text {
  color: var(--color-danger);
}

.typing-indicator {
  display: block;
  padding: 4px 0;
}

.usage {
  margin-top: 8px;
  font-size: 12px;
  color: var(--color-text-muted);
}

.bubble-tools {
  display: flex;
  gap: 4px;
  margin-top: 8px;
  opacity: 0;
  transition: opacity 0.2s;
}

.bubble:hover .bubble-tools {
  opacity: 1;
}

.down-icon {
  transform: rotate(180deg);
}
</style>
