<template>
  <div class="cart container">
    <h1 class="page-title">
      购物车<span v-if="cartStore.count">（{{ cartStore.count }} 件）</span>
    </h1>

    <Loading v-if="cartStore.loading" :rows="4" :min-height="300" />
    <Empty v-else-if="!cartStore.items.length" description="购物车还是空的，去挑点喜欢的吧">
      <el-button type="primary" @click="router.push('/product')">去购物</el-button>
    </Empty>
    <template v-else>
      <CartItem
        v-for="item in cartStore.items"
        :key="item.id"
        :item="item"
        @check="(value) => cartStore.checkItems([item.id], value)"
        @quantity="(value) => cartStore.updateQuantity(item.id, value)"
        @remove="onRemove(item)"
      />

      <div class="cart-bar">
        <el-checkbox :model-value="allChecked" @change="cartStore.checkAll($event)">
          全选
        </el-checkbox>
        <div class="bar-right">
          <span class="bar-total">
            合计：<b>¥{{ formatPrice(checkedTotal) }}</b>
          </span>
          <el-button type="primary" size="large" :disabled="!checkedItems.length" @click="goCheckout">
            去结算
          </el-button>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import { useCartStore } from '@/stores/cart'
import { useOrderStore } from '@/stores/order'
import CartItem from '@/components/cart/CartItem.vue'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'

const router = useRouter()
const cartStore = useCartStore()
const orderStore = useOrderStore()

const allChecked = computed(
  () => cartStore.items.length > 0 && cartStore.items.every((item) => item.checked === 1)
)
const checkedItems = computed(() => cartStore.checkedItems)
const checkedTotal = computed(() =>
  checkedItems.value.reduce((sum, item) => sum + Number(item.price || 0) * item.quantity, 0)
)

onMounted(() => {
  cartStore.fetchCart()
})

async function onRemove(item) {
  try {
    await ElMessageBox.confirm(`确定删除「${item.productName}」吗？`, '删除购物车商品', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await cartStore.removeItem(item.id)
    ElMessage.success('已删除')
  } catch {
    // 用户取消或删除失败
  }
}

function goCheckout() {
  orderStore.setCheckoutCartIds(checkedItems.value.map((item) => item.id))
  router.push('/checkout')
}

function formatPrice(value) {
  return Number(value || 0).toFixed(2)
}
</script>

<style scoped>
.cart {
  padding-top: 16px;
}

.page-title {
  font-size: 20px;
  margin-bottom: 16px;
}

.cart-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--color-card);
  border-radius: var(--radius);
  box-shadow: var(--shadow-card);
  padding: 14px 20px;
  margin-top: 16px;
  position: sticky;
  bottom: 0;
  z-index: 10;
}

.bar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.bar-total b {
  color: var(--color-primary);
  font-size: 20px;
}
</style>
