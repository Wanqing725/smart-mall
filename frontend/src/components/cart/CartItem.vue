<template>
  <div class="cart-item">
    <el-checkbox
      :model-value="item.checked === 1"
      class="item-check"
      @change="emit('check', $event)"
    />
    <router-link :to="`/product/${item.productId}`" class="item-image">
      <img v-img :src="item.productImage" :alt="item.productName" />
    </router-link>
    <div class="item-info">
      <router-link :to="`/product/${item.productId}`" class="item-name ellipsis-2">
        {{ item.productName }}
      </router-link>
      <p class="item-sku">{{ item.skuName }}<span v-if="item.specs"> · {{ item.specs }}</span></p>
    </div>
    <div class="item-price">¥{{ formatPrice(item.price) }}</div>
    <el-input-number
      :model-value="item.quantity"
      :min="1"
      :max="99"
      size="small"
      class="item-quantity"
      @change="emit('quantity', $event)"
    />
    <div class="item-subtotal">¥{{ formatPrice(item.price * item.quantity) }}</div>
    <el-button text type="danger" class="item-remove" @click="emit('remove')">
      删除
    </el-button>
  </div>
</template>

<script setup>
defineProps({
  item: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['check', 'quantity', 'remove'])

function formatPrice(value) {
  return value == null ? '--' : Number(value).toFixed(2)
}
</script>

<style scoped>
.cart-item {
  display: grid;
  grid-template-columns: 40px 100px 1fr 120px 140px 120px 60px;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: var(--color-card);
  border-radius: var(--radius);
  box-shadow: var(--shadow-card);
}

.cart-item + .cart-item {
  margin-top: 10px;
}

.item-image {
  width: 100px;
  height: 100px;
  border-radius: 6px;
  overflow: hidden;
  background: var(--color-bg);
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-name {
  font-size: 14px;
  color: var(--color-text);
}

.item-name:hover {
  color: var(--color-primary);
}

.item-sku {
  margin-top: 6px;
  font-size: 12px;
  color: var(--color-text-muted);
}

.item-price,
.item-subtotal {
  color: var(--color-primary);
  font-weight: 600;
}

@media (max-width: 992px) {
  .cart-item {
    grid-template-columns: 32px 72px 1fr 90px;
  }

  .item-price,
  .item-quantity,
  .item-subtotal {
    display: none;
  }
}
</style>
