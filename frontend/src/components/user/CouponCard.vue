<template>
  <div class="coupon-card">
    <div class="coupon-value">
      <template v-if="coupon.type === 2">{{ coupon.discount }}折</template>
      <template v-else>¥{{ Number(coupon.amount || 0).toFixed(2) }}</template>
    </div>
    <div class="coupon-info">
      <p class="coupon-name">{{ coupon.name }}</p>
      <p class="coupon-limit">
        满 {{ Number(coupon.minAmount || 0).toFixed(2) }} 可用
      </p>
      <p class="coupon-date">
        {{ formatDate(coupon.startTime) }} ~ {{ formatDate(coupon.endTime) }}
      </p>
    </div>
  </div>
</template>

<script setup>
defineProps({
  coupon: {
    type: Object,
    required: true
  }
})

function formatDate(value) {
  return value ? String(value).slice(0, 10) : '-'
}
</script>

<style scoped>
.coupon-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: linear-gradient(135deg, var(--color-primary-light), var(--color-card));
  border: 1px solid var(--color-border);
  border-radius: var(--radius);
  padding: 16px;
}

.coupon-value {
  min-width: 90px;
  text-align: center;
  color: var(--color-primary);
  font-size: 22px;
  font-weight: 700;
}

.coupon-name {
  font-size: 15px;
  font-weight: 600;
}

.coupon-limit {
  margin-top: 4px;
  font-size: 13px;
  color: var(--color-text-secondary);
}

.coupon-date {
  margin-top: 4px;
  font-size: 12px;
  color: var(--color-text-muted);
}
</style>
