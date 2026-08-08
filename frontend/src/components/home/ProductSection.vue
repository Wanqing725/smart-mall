<template>
  <section class="product-section">
    <div class="section-header">
      <h2 class="section-title">{{ title }}</h2>
      <router-link :to="{ path: '/product', query: sectionQuery }" class="section-more">
        查看更多 ›
      </router-link>
    </div>
    <Loading v-if="loading" :rows="2" :min-height="220" />
    <ErrorRetry v-else-if="error" :message="error" @retry="emit('retry')" />
    <Empty v-else-if="!products.length" description="暂无相关商品" />
    <div v-else class="product-grid">
      <ProductCard v-for="product in products" :key="product.id" :product="product" />
    </div>
  </section>
</template>

<script setup>
import { computed } from 'vue'
import ProductCard from './ProductCard.vue'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'
import ErrorRetry from '@/components/common/ErrorRetry.vue'

const props = defineProps({
  title: {
    type: String,
    required: true
  },
  products: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  },
  error: {
    type: String,
    default: ''
  },
  sectionQuery: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['retry'])

const sectionQuery = computed(() => props.sectionQuery)
</script>

<style scoped>
.product-section {
  margin-top: 24px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  position: relative;
  padding-left: 12px;
}

.section-title::before {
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

.section-more {
  font-size: 13px;
  color: var(--color-text-muted);
}

.section-more:hover {
  color: var(--color-primary);
}
</style>
