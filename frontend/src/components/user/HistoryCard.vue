<template>
  <div class="history-card" @click="router.push(`/product/${item.productId}`)">
    <img v-img :src="item.productImage" :alt="item.productName" class="history-image" />
    <div class="history-info">
      <p class="history-name ellipsis">{{ item.productName }}</p>
      <p class="history-time">{{ formatTime(item.browseTime) }}</p>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

defineProps({
  item: {
    type: Object,
    required: true
  }
})

const router = useRouter()

function formatTime(value) {
  return value ? String(value).slice(0, 16).replace('T', ' ') : '-'
}
</script>

<style scoped>
.history-card {
  display: flex;
  align-items: center;
  gap: 12px;
  background: var(--color-card);
  border-radius: var(--radius);
  box-shadow: var(--shadow-card);
  padding: 12px;
  cursor: pointer;
  transition: transform 0.2s;
}

.history-card:hover {
  transform: translateY(-2px);
}

.history-image {
  width: 72px;
  height: 72px;
  border-radius: 6px;
  object-fit: cover;
  background: var(--color-bg);
  flex-shrink: 0;
}

.history-info {
  flex: 1;
  min-width: 0;
}

.history-name {
  font-size: 14px;
}

.history-time {
  margin-top: 6px;
  font-size: 12px;
  color: var(--color-text-muted);
}
</style>
