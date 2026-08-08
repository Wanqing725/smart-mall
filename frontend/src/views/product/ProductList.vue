<template>
  <div class="product-list container">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item>{{ breadcrumbName }}</el-breadcrumb-item>
    </el-breadcrumb>

    <FilterPanel />
    <SortBar />

    <Loading v-if="searchStore.loading" :rows="3" :min-height="300" />
    <ErrorRetry v-else-if="searchStore.error" :message="searchStore.error" @retry="searchStore.load()" />
    <Empty v-else-if="!searchStore.records.length" description="没有找到相关商品" />
    <template v-else>
      <div class="product-grid">
        <ProductCard v-for="product in searchStore.records" :key="product.id" :product="product" />
      </div>
      <Pagination
        :current-page="searchStore.pageNum"
        :page-size="searchStore.pageSize"
        :total="searchStore.total"
        @change="onPageChange"
      />
    </template>
  </div>
</template>

<script setup>
import { computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useSearchStore } from '@/stores/search'
import { useCategoryStore } from '@/stores/category'
import ProductCard from '@/components/home/ProductCard.vue'
import FilterPanel from '@/components/product/FilterPanel.vue'
import SortBar from '@/components/product/SortBar.vue'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'
import ErrorRetry from '@/components/common/ErrorRetry.vue'
import Pagination from '@/components/common/Pagination.vue'

defineOptions({ name: 'ProductList' })

const route = useRoute()
const router = useRouter()
const searchStore = useSearchStore()
const categoryStore = useCategoryStore()
let syncing = false

const breadcrumbName = computed(() => {
  if (searchStore.categoryId) {
    const category = categoryStore.tree.find((item) => item.id === searchStore.categoryId)
    if (category) return category.name
  }
  return searchStore.keyword ? `搜索：${searchStore.keyword}` : '全部商品'
})

function syncFromRoute() {
  const categoryId = route.params.id
    ? Number(route.params.id)
    : route.query.categoryId
      ? Number(route.query.categoryId)
      : null
  searchStore.keyword = route.query.keyword || ''
  searchStore.categoryId = categoryId
  searchStore.brandId = route.query.brandId ? Number(route.query.brandId) : null
  searchStore.minPrice = route.query.minPrice != null ? Number(route.query.minPrice) : null
  searchStore.maxPrice = route.query.maxPrice != null ? Number(route.query.maxPrice) : null
  searchStore.sort = route.query.sort || 'newest'
  searchStore.pageNum = route.query.pageNum ? Number(route.query.pageNum) : 1
  searchStore.pageSize = route.query.pageSize ? Number(route.query.pageSize) : 10
}

function buildQuery() {
  const query = {}
  if (searchStore.keyword) query.keyword = searchStore.keyword
  if (searchStore.categoryId) query.categoryId = searchStore.categoryId
  if (searchStore.brandId) query.brandId = searchStore.brandId
  if (searchStore.minPrice != null) query.minPrice = searchStore.minPrice
  if (searchStore.maxPrice != null) query.maxPrice = searchStore.maxPrice
  if (searchStore.sort !== 'newest') query.sort = searchStore.sort
  if (searchStore.pageNum > 1) query.pageNum = searchStore.pageNum
  if (searchStore.pageSize !== 10) query.pageSize = searchStore.pageSize
  return query
}

// 路由 → 搜索状态（Header 搜索、外部跳转、刷新恢复）
watch(
  () => route.fullPath,
  () => {
    syncFromRoute()
    searchStore.load()
  },
  { immediate: true }
)

// 搜索状态 → 路由（筛选/排序/分页变化时同步 URL，可分享可刷新）
watch(
  () => [
    searchStore.keyword,
    searchStore.categoryId,
    searchStore.brandId,
    searchStore.minPrice,
    searchStore.maxPrice,
    searchStore.sort,
    searchStore.pageNum,
    searchStore.pageSize
  ],
  () => {
    if (syncing) return
    const query = buildQuery()
    const path = searchStore.categoryId ? `/category/${searchStore.categoryId}` : '/product'
    const current = router.currentRoute.value
    if (current.path !== path || JSON.stringify(current.query) !== JSON.stringify(query)) {
      syncing = true
      router.replace({ path, query }).finally(() => {
        syncing = false
      })
    }
  }
)

function onPageChange({ page, size }) {
  searchStore.setPage(page)
  if (size !== searchStore.pageSize) {
    searchStore.setPageSize(size)
  }
}
</script>

<style scoped>
.product-list {
  padding-top: 16px;
}

.breadcrumb {
  margin-bottom: 14px;
}
</style>
