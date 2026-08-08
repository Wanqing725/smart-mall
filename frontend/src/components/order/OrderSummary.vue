<template>
  <div class="order-summary">
    <h3 class="summary-title">订单汇总</h3>
    <div class="summary-row">
      <span>商品总额</span>
      <span>¥{{ formatPrice(summary?.totalAmount) }}</span>
    </div>
    <div class="summary-row">
      <span>优惠金额</span>
      <span class="discount">-¥{{ formatPrice(summary?.discountAmount) }}</span>
    </div>
    <div class="summary-row">
      <span>运费</span>
      <span>{{ isFreeFreight ? '免运费' : `¥${formatPrice(summary?.freightAmount)}` }}</span>
    </div>
    <div class="summary-row total">
      <span>应付总额</span>
      <span class="total-price">¥{{ formatPrice(summary?.payAmount) }}</span>
    </div>
    <el-button
      type="primary"
      size="large"
      class="submit-btn"
      :loading="submitting"
      :disabled="!canSubmit"
      @click="emit('submit')"
    >
      提交订单
    </el-button>
    <p v-if="!canSubmit" class="summary-hint">请先选择收货地址</p>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  summary: {
    type: Object,
    default: null
  },
  submitting: {
    type: Boolean,
    default: false
  },
  canSubmit: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['submit'])

const isFreeFreight = computed(
  () => !props.summary?.freightAmount || Number(props.summary.freightAmount) <= 0
)

function formatPrice(value) {
  return value == null ? '--' : Number(value).toFixed(2)
}
</script>

<style scoped>
.order-summary {
  background: var(--color-card);
  border-radius: var(--radius);
  box-shadow: var(--shadow-card);
  padding: 20px;
  align-self: start;
  position: sticky;
  top: 84px;
}

.summary-title {
  font-size: 16px;
  margin-bottom: 14px;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  color: var(--color-text-secondary);
  font-size: 14px;
}

.summary-row.discount .discount {
  color: var(--color-danger);
}

.summary-row.total {
  border-top: 1px dashed var(--color-border);
  margin-top: 8px;
  padding-top: 14px;
  font-weight: 600;
  color: var(--color-text);
}

.total-price {
  color: var(--color-primary);
  font-size: 22px;
}

.submit-btn {
  width: 100%;
  margin-top: 14px;
}

.summary-hint {
  margin-top: 8px;
  text-align: center;
  font-size: 12px;
  color: var(--color-text-muted);
}
</style>
