<template>
  <div class="home">
    <div class="container">
      <div class="hero">
        <CategoryMenu />
        <Banner />
      </div>

      <ProductSection
        title="热门商品"
        :products="productStore.hot"
        :loading="productStore.loading"
        :error="productStore.error"
        :section-query="{ isHot: 1 }"
        @retry="reload"
      />
      <ProductSection
        title="新品上市"
        :products="productStore.fresh"
        :loading="productStore.loading"
        :error="productStore.error"
        :section-query="{ isNew: 1 }"
        @retry="reload"
      />
      <ProductSection
        title="为你推荐"
        :products="productStore.recommend"
        :loading="productStore.loading"
        :error="productStore.error"
        :section-query="{ isRecommend: 1 }"
        @retry="reload"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useProductStore } from '@/stores/product'
import CategoryMenu from '@/components/home/CategoryMenu.vue'
import Banner from '@/components/home/Banner.vue'
import ProductSection from '@/components/home/ProductSection.vue'

const productStore = useProductStore()

onMounted(() => {
  productStore.fetchHomeSections()
})

function reload() {
  productStore.fetchHomeSections(true)
}
</script>

<style scoped>
.home {
  padding-top: 16px;
}

.hero {
  display: flex;
  gap: 16px;
}

.hero > :deep(*) {
  flex: 1;
}

@media (max-width: 992px) {
  .hero {
    flex-direction: column;
  }
}
</style>
