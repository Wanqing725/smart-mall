<template>
  <el-dialog
    :model-value="modelValue"
    title="模拟支付"
    width="420px"
    :close-on-click-modal="false"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <div class="payment-body">
      <p class="payment-order">订单号：{{ orderNo }}</p>
      <p class="payment-amount">
        应付金额：<span>¥{{ formatPrice(amount) }}</span>
      </p>
      <p class="payment-tip">本次为模拟支付，点击确认即完成支付</p>
    </div>
    <template #footer>
      <el-button :disabled="paying" @click="emit('update:modelValue', false)">暂不支付</el-button>
      <el-button type="primary" :loading="paying" @click="emit('confirm')">
        确认支付
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  orderNo: {
    type: String,
    default: ''
  },
  amount: {
    type: [Number, String],
    default: null
  },
  paying: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'confirm'])

function formatPrice(value) {
  return value == null ? '--' : Number(value).toFixed(2)
}
</script>

<style scoped>
.payment-body {
  text-align: center;
  padding: 8px 0;
}

.payment-order {
  color: var(--color-text-muted);
  font-size: 13px;
}

.payment-amount {
  margin-top: 14px;
  font-size: 16px;
}

.payment-amount span {
  color: var(--color-primary);
  font-size: 26px;
  font-weight: 700;
}

.payment-tip {
  margin-top: 12px;
  font-size: 12px;
  color: var(--color-text-muted);
}
</style>
