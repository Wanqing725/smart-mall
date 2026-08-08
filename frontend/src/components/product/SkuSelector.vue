<template>
  <div class="sku-selector">
    <div class="sku-label-row">
      <span class="sku-label">规格</span>
      <span v-if="selectedSku" class="sku-selected">已选：{{ selectedSku.name }}</span>
    </div>
    <div class="sku-list">
      <div
        v-for="sku in skus"
        :key="sku.id"
        class="sku-item"
        :class="{ active: modelValue === sku.id, disabled: !isAvailable(sku) }"
        @click="selectSku(sku)"
      >
        <p class="sku-name">{{ sku.name }}</p>
        <p class="sku-price">¥{{ formatPrice(sku.price) }}</p>
        <p class="sku-stock">{{ isAvailable(sku) ? `库存 ${sku.stock}` : '无货' }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  skus: {
    type: Array,
    default: () => []
  },
  modelValue: {
    type: Number,
    default: null
  }
})

const emit = defineEmits(['update:modelValue'])

const selectedSku = computed(() => props.skus.find((sku) => sku.id === props.modelValue))

function isAvailable(sku) {
  return sku.stock > 0 && sku.status === 1
}

function selectSku(sku) {
  if (!isAvailable(sku)) {
    return
  }
  emit('update:modelValue', sku.id)
}

function formatPrice(price) {
  return price == null ? '--' : Number(price).toFixed(2)
}
</script>

<style scoped>
.sku-label-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.sku-label {
  color: var(--color-text-muted);
}

.sku-selected {
  color: var(--color-primary);
  font-size: 13px;
}

.sku-list {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.sku-item {
  padding: 10px 14px;
  border: 1px solid var(--color-border);
  border-radius: 6px;
  cursor: pointer;
  min-width: 120px;
  transition: all 0.2s;
}

.sku-item.active {
  border-color: var(--color-primary);
  background: var(--color-primary-light);
}

.sku-item.disabled {
  opacity: 0.45;
  cursor: not-allowed;
}

.sku-name {
  font-size: 14px;
  font-weight: 500;
}

.sku-price {
  margin-top: 4px;
  color: var(--color-primary);
  font-weight: 600;
}

.sku-stock {
  margin-top: 2px;
  font-size: 12px;
  color: var(--color-text-muted);
}
</style>
