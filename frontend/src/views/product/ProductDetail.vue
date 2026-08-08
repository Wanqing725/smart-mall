<template>
  <div class="detail container">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item :to="{ path: '/product' }">商品</el-breadcrumb-item>
      <el-breadcrumb-item>{{ detail?.name || '商品详情' }}</el-breadcrumb-item>
    </el-breadcrumb>

    <Loading v-if="loading" :rows="4" :min-height="400" />
    <ErrorRetry v-else-if="error" :message="error" @retry="load" />
    <template v-else-if="detail">
      <div class="detail-main">
        <ProductGallery :images="detail.images" :main-image="detail.mainImage" :name="detail.name" />
        <div class="info-col">
          <ProductInfo
            :product="detail"
            :price="price"
            :stock="stock"
            :max-quantity="maxQuantity"
            :favorite="favorite"
            @add-to-cart="onAddToCart"
            @buy-now="onBuyNow"
            @toggle-favorite="toggleFavorite"
          />
          <SkuSelector v-model="selectedSkuId" :skus="detail.skus" />
        </div>
      </div>

      <ProductSpecification :product="detail" :selected-sku="selectedSku" />

      <div class="detail-desc">
        <h2 class="desc-title">商品详情</h2>
        <!-- eslint-disable-next-line vue/no-v-html -- 内容已通过 DOMPurify 消毒 -->
        <div class="desc-content" v-html="safeDetail || '暂无详情'" />
      </div>

      <RecommendProducts :category-id="detail.categoryId" :product-id="detail.id" />
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import DOMPurify from 'dompurify'
import { useProductStore } from '@/stores/product'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import { addFavorite, checkFavorite, removeFavoriteByProduct } from '@/api/product'
import ProductGallery from '@/components/product/ProductGallery.vue'
import SkuSelector from '@/components/product/SkuSelector.vue'
import ProductInfo from '@/components/product/ProductInfo.vue'
import ProductSpecification from '@/components/product/ProductSpecification.vue'
import RecommendProducts from '@/components/product/RecommendProducts.vue'
import Loading from '@/components/common/Loading.vue'
import ErrorRetry from '@/components/common/ErrorRetry.vue'

const route = useRoute()
const router = useRouter()
const productStore = useProductStore()
const userStore = useUserStore()
const cartStore = useCartStore()

const detail = ref(null)
const loading = ref(false)
const error = ref('')
const selectedSkuId = ref(null)
const favorite = ref(false)

const skus = computed(() => detail.value?.skus || [])
const selectedSku = computed(() => skus.value.find((sku) => sku.id === selectedSkuId.value))

const safeDetail = computed(() =>
  detail.value?.detail ? DOMPurify.sanitize(detail.value.detail) : ''
)

const price = computed(() => {
  if (selectedSku.value) {
    return formatPrice(selectedSku.value.price)
  }
  const prices = skus.value.map((sku) => Number(sku.price)).filter((price) => !Number.isNaN(price))
  return prices.length ? formatPrice(Math.min(...prices)) : '--'
})

const stock = computed(() => {
  if (selectedSku.value) {
    return selectedSku.value.stock || 0
  }
  return skus.value.reduce((max, sku) => Math.max(max, sku.stock || 0), 0)
})

const maxQuantity = computed(() => Math.max(1, Math.min(stock.value || 1, 99)))

onMounted(() => {
  load()
  if (userStore.isLoggedIn) {
    loadFavorite()
  }
})

async function load() {
  loading.value = true
  error.value = ''
  try {
    detail.value = await productStore.getDetail(route.params.id)
    const firstAvailable = skus.value.find((sku) => sku.stock > 0 && sku.status === 1)
    selectedSkuId.value = firstAvailable ? firstAvailable.id : skus.value[0]?.id || null
  } catch {
    error.value = '商品加载失败'
  } finally {
    loading.value = false
  }
}

async function loadFavorite() {
  try {
    const res = await checkFavorite(detail.value.id)
    favorite.value = res.data === true
  } catch {
    favorite.value = false
  }
}

function formatPrice(value) {
  return value == null ? '--' : Number(value).toFixed(2)
}

function requireLogin() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return false
  }
  return true
}

async function onAddToCart(quantity) {
  if (!requireLogin() || !selectedSku.value) {
    return
  }
  await cartStore.addItem(selectedSku.value.id, quantity)
  ElMessage.success('已加入购物车')
}

async function onBuyNow(quantity) {
  if (!requireLogin() || !selectedSku.value) {
    return
  }
  await cartStore.addItem(selectedSku.value.id, quantity)
  ElMessage.success('已加入购物车，请到购物车结算')
  router.push('/cart')
}

async function toggleFavorite() {
  if (!requireLogin()) {
    return
  }
  try {
    if (favorite.value) {
      await removeFavoriteByProduct(detail.value.id)
      favorite.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(detail.value.id)
      favorite.value = true
      ElMessage.success('收藏成功')
    }
  } catch {
    // 错误提示已统一处理
  }
}
</script>

<style scoped>
.detail {
  padding-top: 16px;
}

.breadcrumb {
  margin-bottom: 14px;
}

.detail-main {
  display: grid;
  grid-template-columns: 440px 1fr;
  gap: 32px;
  background: var(--color-card);
  border-radius: var(--radius);
  padding: 24px;
  box-shadow: var(--shadow-card);
}

.info-col {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.detail-desc {
  margin-top: 24px;
  background: var(--color-card);
  border-radius: var(--radius);
  padding: 24px;
  box-shadow: var(--shadow-card);
}

.desc-title {
  font-size: 18px;
  margin-bottom: 16px;
}

.desc-content {
  line-height: 1.8;
  color: var(--color-text-secondary);
}

@media (max-width: 992px) {
  .detail-main {
    grid-template-columns: 1fr;
  }
}
</style>
