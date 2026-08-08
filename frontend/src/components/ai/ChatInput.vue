<template>
  <div class="chat-input">
    <el-input
      v-model="text"
      type="textarea"
      :rows="2"
      :autosize="{ minRows: 2, maxRows: 6 }"
      resize="none"
      placeholder="输入你的问题，Enter 发送，Shift+Enter 换行"
      @keydown.enter.exact.prevent="onSend"
    />
    <div class="input-actions">
      <span class="input-hint">AI 回答仅供参考</span>
      <el-button
        type="primary"
        :disabled="!canSend"
        @click="onSend"
      >
        发送
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'

const props = defineProps({
  sending: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['send'])
const text = ref('')

const canSend = computed(() => Boolean(text.value.trim()) && !props.sending)

function onSend() {
  if (!canSend.value) {
    return
  }
  emit('send', text.value.trim())
  text.value = ''
}
</script>

<style scoped>
.chat-input {
  padding: 12px 16px;
  border-top: 1px solid var(--color-border);
  background: var(--color-card);
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}

.input-hint {
  font-size: 12px;
  color: var(--color-text-muted);
}
</style>
