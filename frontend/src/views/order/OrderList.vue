<template>
  <div class="order-list container">
    <h1 class="page-title">我的订单</h1>

    <el-tabs v-model="activeStatus" class="status-tabs" @tab-change="onTabChange">
      <el-tab-pane v-for="tab in tabs" :key="tab.value" :label="tab.label" :name="String(tab.value)" />
    </el-tabs>

    <Loading v-if="orderStore.orderLoading" :rows="4" :min-height="300" />
    <Empty v-else-if="!orderStore.orders.length" description="暂无订单" />
    <template v-else>
      <div v-for="order in orderStore.orders" :key="order.id" class="order-card">
        <div class="order-head">
          <span class="order-no">订单号：{{ order.orderNo }}</span>
          <span class="order-time">{{ order.createTime }}</span>
          <span class="order-status" :class="statusClass(order.status)">{{ order.statusDesc }}</span>
        </div>
        <div class="order-body" @click="router.push(`/order/${order.orderNo}`)">
          <img v-img :src="order.items[0]?.image" class="order-image" />
          <div class="order-goods">
            <p class="ellipsis">{{ order.items[0]?.productName }}</p>
            <p v-if="order.items.length > 1" class="order-more">等 {{ order.items.length }} 件商品</p>
          </div>
          <div class="order-amount">
            <span>实付</span>
            <b>¥{{ Number(order.payAmount).toFixed(2) }}</b>
          </div>
        </div>
        <div class="order-actions">
          <el-button @click="router.push(`/order/${order.orderNo}`)">订单详情</el-button>
          <el-button v-if="order.status === 0" type="primary" @click="goPay(order)">去支付</el-button>
          <el-button v-if="order.status === 0" @click="onCancel(order)">取消订单</el-button>
          <el-button v-if="[3, 4, 5].includes(order.status)" @click="onBuyAgain(order)">
            再次购买
          </el-button>
        </div>
      </div>
      <Pagination
        :current-page="pageNum"
        :page-size="pageSize"
        :total="orderStore.total"
        @change="onPageChange"
      />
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
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import { useOrderStore } from '@/stores/order'
import { usePaymentStore } from '@/stores/payment'
import { useCartStore } from '@/stores/cart'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'
import Pagination from '@/components/common/Pagination.vue'
import PaymentDialog from '@/components/order/PaymentDialog.vue'

const router = useRouter()
const orderStore = useOrderStore()
const paymentStore = usePaymentStore()
const cartStore = useCartStore()

const tabs = [
  { label: '全部', value: 'all' },
  { label: '待支付', value: 0 },
  { label: '待发货', value: 1 },
  { label: '已发货', value: 2 },
  { label: '已完成', value: 3 },
  { label: '已取消', value: 4 },
  { label: '已关闭', value: 5 }
]
const activeStatus = ref('all')
const pageNum = ref(1)
const pageSize = ref(10)
let paid = false

function load() {
  orderStore.fetchOrders({
    pageNum: pageNum.value,
    pageSize: pageSize.value,
    status: activeStatus.value === 'all' ? undefined : Number(activeStatus.value)
  })
}

watch(activeStatus, load)
load()

function onTabChange() {
  pageNum.value = 1
}

function onPageChange({ page, size }) {
  pageNum.value = page
  pageSize.value = size
  load()
}

function statusClass(status) {
  return {
    0: 'status-pending',
    1: 'status-shipping',
    2: 'status-shipped',
    3: 'status-done'
  }[status] || ''
}

function goPay(order) {
  paymentStore.open(order)
}

async function onPayConfirm() {
  const success = await paymentStore.pay()
  if (success) {
    paid = true
    ElMessage.success('支付成功')
    router.push({ path: '/pay/success', query: { orderNo: paymentStore.orderNo } })
  }
}

watch(
  () => paymentStore.visible,
  (visible) => {
    if (!visible && !paid) {
      load()
    }
  }
)

async function onCancel(order) {
  try {
    await ElMessageBox.confirm('确定取消该订单吗？', '取消订单', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '再想想'
    })
    await orderStore.cancel(order.orderNo)
    ElMessage.success('订单已取消')
    load()
  } catch {
    // 用户取消
  }
}

async function onBuyAgain(order) {
  await orderStore.buyAgain(order.orderNo)
  cartStore.fetchCart()
  ElMessage.success('商品已重新加入购物车')
  router.push('/cart')
}
</script>

<style scoped>
.order-list {
  padding-top: 16px;
}

.page-title {
  font-size: 20px;
  margin-bottom: 8px;
}

.order-card {
  background: var(--color-card);
  border-radius: var(--radius);
  box-shadow: var(--shadow-card);
  margin-bottom: 14px;
  overflow: hidden;
}

.order-head {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 10px 16px;
  background: var(--color-bg);
  font-size: 13px;
  color: var(--color-text-secondary);
}

.order-status {
  margin-left: auto;
  font-weight: 600;
}

.status-pending {
  color: var(--color-warning);
}

.status-shipping {
  color: var(--color-primary);
}

.status-shipped {
  color: var(--color-primary);
}

.status-done {
  color: var(--color-success);
}

.order-body {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  cursor: pointer;
}

.order-image {
  width: 72px;
  height: 72px;
  border-radius: 6px;
  object-fit: cover;
  background: var(--color-bg);
}

.order-goods {
  flex: 1;
  min-width: 0;
}

.order-more {
  margin-top: 4px;
  font-size: 12px;
  color: var(--color-text-muted);
}

.order-amount b {
  color: var(--color-primary);
  font-size: 18px;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  padding: 10px 16px;
  border-top: 1px dashed var(--color-border);
}
</style>
