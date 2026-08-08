<template>
  <div class="order-detail container">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item :to="{ path: '/order' }">我的订单</el-breadcrumb-item>
      <el-breadcrumb-item>订单详情</el-breadcrumb-item>
    </el-breadcrumb>

    <Loading v-if="loading" :rows="4" :min-height="300" />
    <ErrorRetry v-else-if="error" :message="error" @retry="load" />
    <template v-else-if="detail">
      <div class="status-banner" :class="bannerClass">
        <h2 class="status-title">{{ detail.statusDesc }}</h2>
        <p class="status-order-no">订单号：{{ detail.orderNo }}</p>
      </div>

      <div class="detail-grid">
        <div class="detail-main">
          <section class="panel">
            <h3>收货信息</h3>
            <p>{{ detail.receiverName }} {{ detail.receiverPhone }}</p>
            <p class="muted">{{ detail.receiverAddress }}</p>
          </section>

          <section class="panel">
            <h3>商品清单</h3>
            <div v-for="item in detail.items" :key="item.id" class="detail-item">
              <img v-img :src="item.image" class="item-image" />
              <div class="item-info">
                <p class="ellipsis">{{ item.productName }}</p>
                <p class="muted">{{ item.skuName }}</p>
              </div>
              <span class="item-price">¥{{ Number(item.price).toFixed(2) }} × {{ item.quantity }}</span>
            </div>
          </section>

          <section v-if="detail.payments.length" class="panel">
            <h3>支付记录</h3>
            <div v-for="payment in detail.payments" :key="payment.paymentNo" class="payment-row">
              <span>{{ payment.paymentNo }}</span>
              <span>¥{{ Number(payment.amount).toFixed(2) }}</span>
              <span class="muted">{{ payment.payTime }}</span>
            </div>
          </section>
        </div>

        <div class="detail-side">
          <section class="panel">
            <h3>金额明细</h3>
            <div class="amount-row"><span>商品总额</span><span>¥{{ Number(detail.totalAmount).toFixed(2) }}</span></div>
            <div class="amount-row"><span>优惠金额</span><span>-¥{{ Number(detail.discountAmount).toFixed(2) }}</span></div>
            <div class="amount-row"><span>运费</span><span>¥{{ Number(detail.freightAmount).toFixed(2) }}</span></div>
            <div class="amount-row total">
              <span>实付金额</span>
              <b>¥{{ Number(detail.payAmount).toFixed(2) }}</b>
            </div>
          </section>

          <div class="detail-actions">
            <el-button v-if="detail.status === 0" type="primary" size="large" @click="goPay">
              去支付
            </el-button>
            <el-button v-if="detail.status === 0" size="large" @click="onCancel">取消订单</el-button>
            <el-button v-if="[3, 4, 5].includes(detail.status)" size="large" @click="onBuyAgain">
              再次购买
            </el-button>
            <el-button size="large" @click="router.push('/order')">返回列表</el-button>
          </div>
        </div>
      </div>
    </template>

    <PaymentDialog
      v-model="paymentStore.visible"
      :order-no="paymentStore.orderNo"
      :amount="paymentStore.amount"
      :paying="paymentStore.paying"
      @confirm="onPayConfirm"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import { useOrderStore } from '@/stores/order'
import { usePaymentStore } from '@/stores/payment'
import { useCartStore } from '@/stores/cart'
import Loading from '@/components/common/Loading.vue'
import ErrorRetry from '@/components/common/ErrorRetry.vue'
import PaymentDialog from '@/components/order/PaymentDialog.vue'

const route = useRoute()
const router = useRouter()
const orderStore = useOrderStore()
const paymentStore = usePaymentStore()
const cartStore = useCartStore()

const loading = ref(false)
const error = ref('')
let paid = false

const detail = computed(() => orderStore.detail)

const bannerClass = computed(() => {
  if (detail.value?.status === 0) return 'banner-pending'
  if (detail.value?.status === 1 || detail.value?.status === 2) return 'banner-active'
  if (detail.value?.status === 3) return 'banner-done'
  return 'banner-closed'
})

onMounted(load)

async function load() {
  loading.value = true
  error.value = ''
  try {
    await orderStore.fetchDetail(route.params.orderNo)
  } catch {
    error.value = '订单加载失败'
  } finally {
    loading.value = false
  }
}

function goPay() {
  paymentStore.open(detail.value)
}

async function onPayConfirm() {
  const success = await paymentStore.pay()
  if (success) {
    paid = true
    ElMessage.success('支付成功')
    router.push({ path: '/pay/success', query: { orderNo: detail.value.orderNo } })
  }
}

watch(
  () => paymentStore.visible,
  (visible) => {
    if (!visible && detail.value?.status === 0 && !paid) {
      // 未支付关闭弹窗，刷新订单状态
      load()
    }
  }
)

async function onCancel() {
  try {
    await ElMessageBox.confirm('确定取消该订单吗？', '取消订单', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '再想想'
    })
    await orderStore.cancel(detail.value.orderNo)
    ElMessage.success('订单已取消')
    load()
  } catch {
    // 用户取消
  }
}

async function onBuyAgain() {
  await orderStore.buyAgain(detail.value.orderNo)
  cartStore.fetchCart()
  ElMessage.success('商品已重新加入购物车')
  router.push('/cart')
}
</script>

<style scoped>
.order-detail {
  padding-top: 16px;
}

.breadcrumb {
  margin-bottom: 14px;
}

.status-banner {
  border-radius: var(--radius);
  padding: 24px;
  color: #fff;
  margin-bottom: 16px;
}

.banner-pending {
  background: linear-gradient(135deg, #ff9d00, #ff6a00);
}

.banner-active {
  background: linear-gradient(135deg, var(--color-primary), #ff7a3d);
}

.banner-done {
  background: linear-gradient(135deg, #00b578, #00d68f);
}

.banner-closed {
  background: linear-gradient(135deg, #86909c, #a5adb8);
}

.status-title {
  font-size: 22px;
}

.status-order-no {
  margin-top: 8px;
  opacity: 0.9;
  font-size: 13px;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 16px;
  align-items: start;
}

.panel {
  background: var(--color-card);
  border-radius: var(--radius);
  box-shadow: var(--shadow-card);
  padding: 20px;
  margin-bottom: 16px;
}

.panel h3 {
  font-size: 15px;
  margin-bottom: 12px;
}

.muted {
  color: var(--color-text-muted);
  font-size: 13px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
}

.detail-item + .detail-item {
  border-top: 1px dashed var(--color-border);
}

.item-image {
  width: 64px;
  height: 64px;
  border-radius: 6px;
  object-fit: cover;
  background: var(--color-bg);
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-price {
  color: var(--color-text-secondary);
  font-size: 13px;
}

.payment-row {
  display: flex;
  gap: 16px;
  padding: 8px 0;
  font-size: 13px;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  color: var(--color-text-secondary);
}

.amount-row.total {
  border-top: 1px dashed var(--color-border);
  margin-top: 8px;
  padding-top: 12px;
  color: var(--color-text);
  font-weight: 600;
}

.amount-row.total b {
  color: var(--color-primary);
  font-size: 20px;
}

.detail-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

@media (max-width: 992px) {
  .detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>
