<template>
  <div class="sort-bar">
    <div class="sort-options">
      <span
        v-for="option in options"
        :key="option.value"
        class="sort-option"
        :class="{ active: searchStore.sort === option.value }"
        @click="searchStore.changeSort(option.value)"
      >
        {{ option.label }}
      </span>
    </div>
    <span class="sort-total">共 {{ searchStore.total }} 件商品</span>
  </div>
</template>

<script setup>
import { useSearchStore } from '@/stores/search'

const searchStore = useSearchStore()

const options = [
  { label: '最新', value: 'newest' },
  { label: '销量', value: 'sales_desc' },
  { label: '价格 ↑', value: 'price_asc' },
  { label: '价格 ↓', value: 'price_desc' },
  { label: '推荐', value: 'recommend' }
]
</script>

<style scoped>
.sort-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--color-card);
  border-radius: var(--radius);
  box-shadow: var(--shadow-card);
  padding: 8px 20px;
  margin-bottom: 16px;
}

.sort-options {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

.sort-option {
  padding: 6px 14px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  color: var(--color-text-secondary);
}

.sort-option:hover {
  color: var(--color-primary);
}

.sort-option.active {
  color: var(--color-primary);
  background: var(--color-primary-light);
  font-weight: 600;
}

.sort-total {
  color: var(--color-text-muted);
  font-size: 13px;
}
</style>
