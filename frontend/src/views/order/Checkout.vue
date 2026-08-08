<template>
  <div class="checkout container">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item :to="{ path: '/cart' }">购物车</el-breadcrumb-item>
      <el-breadcrumb-item>订单确认</el-breadcrumb-item>
    </el-breadcrumb>

    <Empty v-if="!items.length" description="没有待结算的商品">
      <el-button type="primary" @click="router.push('/product')">去购物</el-button>
    </Empty>

    <div v-else class="checkout-grid">
      <div class="checkout-main">
        <section class="panel">
          <h3 class="panel-title">收货地址</h3>
          <Loading v-if="addressLoading" :rows="2" :min-height="120" />
          <div v-else-if="addresses.length" class="address-grid">
            <AddressCard
              v-for="address in addresses"
              :key="address.id"
              :address="address"
              :selected="orderStore.addressId === address.id"
              @select="onSelectAddress"
            />
          </div>
          <Empty v-else description="请先在个人中心添加收货地址" />
        </section>

        <section class="panel">
          <h3 class="panel-title">商品清单</h3>
          <div v-for="item in items" :key="item.id" class="checkout-item">
            <img v-img :src="item.productImage" :alt="item.productName" class="checkout-image" />
            <div class="checkout-item-info">
              <p class="checkout-item-name ellipsis">{{ item.productName }}</p>
              <p class="checkout-item-sku">{{ item.skuName }}</p>
            </div>
            <span class="checkout-item-price">¥{{ Number(item.price).toFixed(2) }} × {{ item.quantity }}</span>
          </div>
        </section>

        <section class="panel">
          <h3 class="panel-title">优惠券</h3>
          <el-button type="primary" plain @click="couponVisible = true">
            {{ selectedCouponName }}
          </el-button>
          <CouponDialog
            v-model="couponVisible"
            :coupons="coupons"
            :selected-id="orderStore.userCouponId"
            @select="onSelectCoupon"
          />
        </section>
      </div>

      <OrderSummary
        :summary="orderStore.preview"
        :submitting="orderStore.submitting"
        :can-submit="canSubmit"
        @submit="onSubmit"
      />
    </div>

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
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import { useCartStore } from '@/stores/cart'
import { useOrderStore } from '@/stores/order'
import { usePaymentStore } from '@/stores/payment'
import { getAddressList } from '@/api/user'
import { getUsableCoupons } from '@/api/order'
import AddressCard from '@/components/order/AddressCard.vue'
import CouponDialog from '@/components/order/CouponDialog.vue'
import OrderSummary from '@/components/order/OrderSummary.vue'
import PaymentDialog from '@/components/order/PaymentDialog.vue'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'

const router = useRouter()
const cartStore = useCartStore()
const orderStore = useOrderStore()
const paymentStore = usePaymentStore()

const addresses = ref([])
const addressLoading = ref(false)
const coupons = ref([])
const couponVisible = ref(false)
let paid = false

const items = computed(() =>
  cartStore.items.filter((item) => orderStore.cartIds.includes(item.id))
)

const selectedCouponName = computed(() => {
  const coupon = coupons.value.find((item) => item.id === orderStore.userCouponId)
  return coupon ? coupon.name : '选择优惠券'
})

const canSubmit = computed(
  () => Boolean(orderStore.addressId) && Boolean(orderStore.preview) && !orderStore.previewLoading
)

onMounted(async () => {
  if (!orderStore.cartIds.length) {
    return
  }
  cartStore.fetchCart()
  await loadAddresses()
  loadCoupons()
})

async function loadAddresses() {
  addressLoading.value = true
  try {
    const res = await getAddressList()
    addresses.value = res.data || []
    const defaultAddress =
      addresses.value.find((address) => address.isDefault === 1) || addresses.value[0]
    if (defaultAddress) {
      orderStore.addressId = defaultAddress.id
      orderStore.loadPreview()
    }
  } catch {
    addresses.value = []
  } finally {
    addressLoading.value = false
  }
}

async function loadCoupons() {
  try {
    const res = await getUsableCoupons()
    coupons.value = res.data || []
  } catch {
    coupons.value = []
  }
}

function onSelectAddress(address) {
  orderStore.addressId = address.id
  orderStore.loadPreview()
}

function onSelectCoupon(id) {
  orderStore.userCouponId = id
  orderStore.loadPreview()
}

async function onSubmit() {
  if (!canSubmit.value) {
    ElMessage.warning('请先选择收货地址')
    return
  }
  const order = await orderStore.submitOrder()
  if (order) {
    paymentStore.open(order)
  }
}

async function onPayConfirm() {
  const success = await paymentStore.pay()
  if (success) {
    paid = true
    ElMessage.success('支付成功')
    const orderNo = paymentStore.orderNo
    orderStore.resetCheckout()
    router.push({ path: '/pay/success', query: { orderNo } })
  }
}

// 关闭支付弹窗且未支付时，进入待支付订单详情
watch(
  () => paymentStore.visible,
  (visible) => {
    if (!visible && orderStore.createdOrder && !paid) {
      router.push(`/order/${orderStore.createdOrder.orderNo}`)
    }
  }
)
</script>

<style scoped>
.checkout {
  padding-top: 16px;
}

.breadcrumb {
  margin-bottom: 14px;
}

.checkout-grid {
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

.panel-title {
  font-size: 16px;
  margin-bottom: 14px;
}

.address-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.checkout-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
}

.checkout-item + .checkout-item {
  border-top: 1px dashed var(--color-border);
}

.checkout-image {
  width: 64px;
  height: 64px;
  border-radius: 6px;
  object-fit: cover;
  background: var(--color-bg);
}

.checkout-item-info {
  flex: 1;
  min-width: 0;
}

.checkout-item-name {
  font-size: 14px;
}

.checkout-item-sku {
  margin-top: 4px;
  font-size: 12px;
  color: var(--color-text-muted);
}

.checkout-item-price {
  color: var(--color-text-secondary);
  font-size: 13px;
}

@media (max-width: 992px) {
  .checkout-grid {
    grid-template-columns: 1fr;
  }

  .address-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .address-grid {
    grid-template-columns: 1fr;
  }
}
</style>
