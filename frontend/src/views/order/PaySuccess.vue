<template>
  <div class="pay-success container">
    <div class="success-card">
      <el-icon class="success-icon" :size="64"><CircleCheckFilled /></el-icon>
      <h1 class="success-title">支付成功</h1>
      <p class="success-order">订单号：{{ orderNo }}</p>
      <p v-if="detail" class="success-amount">实付金额：¥{{ Number(detail.payAmount).toFixed(2) }}</p>
      <div class="success-actions">
        <el-button type="primary" @click="router.push(`/order/${orderNo}`)">查看订单</el-button>
        <el-button @click="router.push('/product')">继续购物</el-button>
        <el-button @click="router.push('/')">返回首页</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { CircleCheckFilled } from '@element-plus/icons-vue'
import { useOrderStore } from '@/stores/order'

const route = useRoute()
const router = useRouter()
const orderStore = useOrderStore()
const orderNo = ref(route.query.orderNo || '')
const detail = ref(null)

onMounted(async () => {
  if (!orderNo.value) {
    return
  }
  try {
    detail.value = await orderStore.fetchDetail(orderNo.value)
  } catch {
    detail.value = null
  }
})
</script>

<style scoped>
.pay-success {
  display: flex;
  justify-content: center;
  padding-top: 80px;
}

.success-card {
  background: var(--color-card);
  border-radius: 12px;
  box-shadow: var(--shadow-card);
  padding: 48px 64px;
  text-align: center;
}

.success-icon {
  color: var(--color-success);
}

.success-title {
  font-size: 24px;
  margin-top: 16px;
}

.success-order,
.success-amount {
  margin-top: 10px;
  color: var(--color-text-secondary);
}

.success-amount {
  font-size: 16px;
}

.success-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 24px;
}
</style>
