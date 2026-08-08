<template>
  <div class="product-info">
    <h1 class="name">{{ product.name }}</h1>
    <p v-if="product.subtitle" class="subtitle">{{ product.subtitle }}</p>

    <div class="tags" v-if="hasTags">
      <el-tag v-if="product.isNew === 1" type="danger" size="small" effect="dark">新品</el-tag>
      <el-tag v-if="product.isHot === 1" type="warning" size="small" effect="dark">热卖</el-tag>
      <el-tag v-if="product.isRecommend === 1" type="primary" size="small" effect="dark">推荐</el-tag>
      <el-tag v-if="product.sales" size="small">销量 {{ product.sales }}</el-tag>
    </div>

    <div class="price-box">
      <span class="price-label">价格</span>
      <span class="price">¥{{ price }}</span>
      <span class="price-hint">请选择规格确认最终价格</span>
    </div>

    <div class="stock-row">
      <span class="stock-label">库存</span>
      <span :class="['stock-value', { empty: !stock || stock <= 0 }]">
        {{ stock > 0 ? `现货 ${stock} 件` : '暂时无货' }}
      </span>
    </div>

    <div class="quantity-row">
      <span class="quantity-label">数量</span>
      <el-input-number v-model="quantity" :min="1" :max="maxQuantity" />
    </div>

    <div class="actions">
      <el-button type="primary" size="large" class="action-btn" :disabled="!canBuy" @click="emit('addToCart', quantity)">
        加入购物车
      </el-button>
      <el-button size="large" class="action-btn" :disabled="!canBuy" @click="emit('buyNow', quantity)">
        立即购买
      </el-button>
      <el-button size="large" :type="favorite ? 'danger' : 'default'" @click="emit('toggleFavorite')">
        {{ favorite ? '已收藏' : '收藏' }}
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'

const props = defineProps({
  product: {
    type: Object,
    required: true
  },
  price: {
    type: String,
    default: '--'
  },
  stock: {
    type: Number,
    default: 0
  },
  maxQuantity: {
    type: Number,
    default: 99
  },
  favorite: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['addToCart', 'buyNow', 'toggleFavorite'])

const quantity = ref(1)

const canBuy = computed(() => props.stock > 0)
const hasTags = computed(() => Boolean(props.product.isNew === 1 || props.product.isHot === 1 || props.product.isRecommend === 1))

watch(
  () => props.maxQuantity,
  (max) => {
    if (quantity.value > max) {
      quantity.value = max
    }
  }
)
</script>

<style scoped>
.name {
  font-size: 22px;
  line-height: 1.4;
}

.subtitle {
  margin-top: 8px;
  color: var(--color-text-secondary);
}

.tags {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.price-box {
  display: flex;
  align-items: baseline;
  gap: 12px;
  background: var(--color-primary-light);
  border-radius: var(--radius);
  padding: 14px 16px;
  margin-top: 16px;
}

.price-label {
  color: var(--color-text-muted);
}

.price {
  font-size: 30px;
  font-weight: 700;
  color: var(--color-primary);
}

.price-hint {
  font-size: 12px;
  color: var(--color-text-muted);
}

.stock-row,
.quantity-row {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 18px;
}

.stock-label,
.quantity-label {
  color: var(--color-text-muted);
  width: 40px;
}

.stock-value {
  color: var(--color-success);
}

.stock-value.empty {
  color: var(--color-danger);
}

.actions {
  display: flex;
  gap: 12px;
  margin-top: 24px;
  flex-wrap: wrap;
}

.action-btn {
  min-width: 140px;
}
</style>
