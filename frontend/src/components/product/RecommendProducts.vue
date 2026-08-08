<template>
  <div v-if="products.length" class="recommend">
    <h2 class="recommend-title">相关推荐</h2>
    <div class="product-grid">
      <ProductCard v-for="product in products" :key="product.id" :product="product" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { searchProducts } from '@/api/search'
import ProductCard from '@/components/home/ProductCard.vue'

const props = defineProps({
  categoryId: {
    type: Number,
    default: null
  },
  productId: {
    type: [Number, String],
    default: null
  }
})

const products = ref([])

onMounted(load)

watch(
  () => props.categoryId,
  () => {
    products.value = []
    load()
  }
)

async function load() {
  if (!props.categoryId) {
    return
  }
  try {
    const res = await searchProducts({
      categoryId: props.categoryId,
      pageNum: 1,
      pageSize: 8
    })
    products.value = (res.data?.records || []).filter(
      (product) => String(product.id) !== String(props.productId)
    )
  } catch {
    products.value = []
  }
}
</script>

<style scoped>
.recommend {
  margin-top: 24px;
}

.recommend-title {
  font-size: 18px;
  margin-bottom: 14px;
  position: relative;
  padding-left: 12px;
}

.recommend-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 18px;
  border-radius: 2px;
  background: var(--color-primary);
}
</style>
