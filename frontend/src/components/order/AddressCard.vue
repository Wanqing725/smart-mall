<template>
  <div
    class="address-card"
    :class="{ selected }"
    @click="emit('select', address)"
  >
    <div class="address-head">
      <span class="address-name">{{ address.receiverName }}</span>
      <span class="address-phone">{{ address.receiverPhone }}</span>
      <el-tag v-if="address.isDefault === 1" size="small" type="primary" effect="plain">
        默认
      </el-tag>
      <el-icon v-if="selected" class="check-icon"><SuccessFilled /></el-icon>
    </div>
    <p class="address-detail">
      {{ address.province }}{{ address.city }}{{ address.district }}{{ address.detailAddress }}
    </p>
    <p v-if="address.tag" class="address-tag">{{ address.tag }}</p>
  </div>
</template>

<script setup>
import { SuccessFilled } from '@element-plus/icons-vue'

defineProps({
  address: {
    type: Object,
    required: true
  },
  selected: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['select'])
</script>

<style scoped>
.address-card {
  position: relative;
  border: 1px solid var(--color-border);
  border-radius: var(--radius);
  padding: 14px 16px;
  cursor: pointer;
  transition: all 0.2s;
}

.address-card:hover {
  border-color: var(--color-primary);
}

.address-card.selected {
  border-color: var(--color-primary);
  background: var(--color-primary-light);
}

.address-head {
  display: flex;
  align-items: center;
  gap: 10px;
}

.address-name {
  font-weight: 600;
}

.address-phone {
  color: var(--color-text-secondary);
}

.check-icon {
  margin-left: auto;
  color: var(--color-primary);
  font-size: 18px;
}

.address-detail {
  margin-top: 8px;
  font-size: 13px;
  color: var(--color-text-secondary);
  line-height: 1.5;
}

.address-tag {
  margin-top: 6px;
  font-size: 12px;
  color: var(--color-text-muted);
}
</style>
