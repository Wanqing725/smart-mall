<template>
  <el-dialog
    :model-value="modelValue"
    title="选择优惠券"
    width="480px"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <div v-if="!coupons.length" class="coupon-empty">暂无可用优惠券</div>
    <div v-else class="coupon-list">
      <div
        v-for="coupon in coupons"
        :key="coupon.id"
        class="coupon-item"
        :class="{ selected: selectedId === coupon.id }"
        @click="selectCoupon(coupon.id)"
      >
        <div class="coupon-value">
          <template v-if="coupon.type === 2">{{ coupon.discount }}折</template>
          <template v-else>¥{{ coupon.amount }}</template>
        </div>
        <div class="coupon-info">
          <p class="coupon-name">{{ coupon.name }}</p>
          <p class="coupon-limit">
            满 {{ coupon.minAmount }} 可用 · {{ formatDate(coupon.startTime) }} 至
            {{ formatDate(coupon.endTime) }}
          </p>
        </div>
        <el-icon v-if="selectedId === coupon.id" class="coupon-check">
          <SuccessFilled />
        </el-icon>
      </div>
    </div>
    <template #footer>
      <el-button @click="emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" @click="emit('update:modelValue', false)">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { SuccessFilled } from '@element-plus/icons-vue'

defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  coupons: {
    type: Array,
    default: () => []
  },
  selectedId: {
    type: Number,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'select'])

function selectCoupon(id) {
  emit('select', id)
}

function formatDate(value) {
  return value ? String(value).slice(0, 10) : '-'
}
</script>

<style scoped>
.coupon-empty {
  text-align: center;
  color: var(--color-text-muted);
  padding: 24px 0;
}

.coupon-item {
  display: flex;
  align-items: center;
  gap: 14px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius);
  padding: 14px;
  margin-bottom: 10px;
  cursor: pointer;
  position: relative;
}

.coupon-item.selected {
  border-color: var(--color-primary);
  background: var(--color-primary-light);
}

.coupon-value {
  min-width: 84px;
  text-align: center;
  color: var(--color-primary);
  font-size: 20px;
  font-weight: 700;
}

.coupon-name {
  font-size: 14px;
  font-weight: 600;
}

.coupon-limit {
  margin-top: 4px;
  font-size: 12px;
  color: var(--color-text-muted);
}

.coupon-check {
  margin-left: auto;
  color: var(--color-primary);
  font-size: 20px;
}
</style>
