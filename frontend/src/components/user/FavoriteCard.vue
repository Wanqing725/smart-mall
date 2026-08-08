<template>
  <div class="favorite-card" @click="router.push(`/product/${item.productId}`)">
    <img v-img :src="item.productImage" :alt="item.productName" class="favorite-image" />
    <div class="favorite-info">
      <p class="favorite-name ellipsis-2">{{ item.productName }}</p>
      <p class="favorite-time">收藏于 {{ formatTime(item.createTime) }}</p>
    </div>
    <el-button text type="danger" size="small" class="remove-btn" @click.stop="emit('remove', item)">
      取消收藏
    </el-button>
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

const emit = defineEmits(['remove'])
const router = useRouter()

function formatTime(value) {
  return value ? String(value).slice(0, 16).replace('T', ' ') : '-'
}
</script>

<style scoped>
.favorite-card {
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

.favorite-card:hover {
  transform: translateY(-2px);
}

.favorite-image {
  width: 72px;
  height: 72px;
  border-radius: 6px;
  object-fit: cover;
  background: var(--color-bg);
  flex-shrink: 0;
}

.favorite-info {
  flex: 1;
  min-width: 0;
}

.favorite-name {
  font-size: 14px;
}

.favorite-time {
  margin-top: 6px;
  font-size: 12px;
  color: var(--color-text-muted);
}
</style>
