<template>
  <div class="filter-panel">
    <div class="filter-row">
      <span class="filter-label">分类</span>
      <div class="filter-options">
        <span
          class="filter-option"
          :class="{ active: searchStore.categoryId === null }"
          @click="selectCategory(null)"
        >
          全部
        </span>
        <span
          v-for="category in categories"
          :key="category.id"
          class="filter-option"
          :class="{ active: searchStore.categoryId === category.id }"
          @click="selectCategory(category)"
        >
          {{ category.name }}
        </span>
      </div>
    </div>

    <div class="filter-row">
      <span class="filter-label">品牌</span>
      <el-select
        v-model="searchStore.brandId"
        placeholder="全部品牌"
        clearable
        class="filter-select"
        @change="onChange"
      >
        <el-option v-for="brand in brands" :key="brand.id" :label="brand.name" :value="brand.id" />
      </el-select>

      <span class="filter-label">价格</span>
      <el-input-number v-model="minPrice" :min="0" :controls="false" placeholder="最低" class="price-input" />
      <span class="price-sep">-</span>
      <el-input-number v-model="maxPrice" :min="0" :controls="false" placeholder="最高" class="price-input" />
    </div>

    <div class="filter-row">
      <span class="filter-label">标签</span>
      <div class="filter-options">
        <span
          v-for="tag in tagList"
          :key="tag.key"
          class="filter-option"
          :class="{ active: searchStore.tags[tag.key] }"
          @click="searchStore.toggleTag(tag.key)"
        >
          {{ tag.label }}
        </span>
      </div>

      <span class="filter-label">关键词</span>
      <el-input
        v-model="keyword"
        placeholder="输入关键词"
        clearable
        class="keyword-input"
        @keyup.enter="onChange"
      />
      <el-button type="primary" @click="onChange">筛选</el-button>
      <el-button @click="searchStore.reset()">重置</el-button>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useSearchStore } from '@/stores/search'
import { useCategoryStore } from '@/stores/category'
import { getBrandList } from '@/api/brand'

const searchStore = useSearchStore()
const categoryStore = useCategoryStore()
const brands = ref([])
const keyword = ref('')
const minPrice = ref(null)
const maxPrice = ref(null)

const categories = computed(() => categoryStore.tree)

const tagList = [
  { key: 'hot', label: '热卖' },
  { key: 'new', label: '新品' },
  { key: 'recommend', label: '推荐' }
]

onMounted(async () => {
  categoryStore.fetchTree()
  try {
    const res = await getBrandList()
    brands.value = res.data || []
  } catch {
    brands.value = []
  }
})

watch(
  () => searchStore.keyword,
  (value) => {
    keyword.value = value
  }
)

watch(
  () => searchStore.minPrice,
  (value) => {
    minPrice.value = value
  }
)

watch(
  () => searchStore.maxPrice,
  (value) => {
    maxPrice.value = value
  }
)

function selectCategory(category) {
  searchStore.categoryId = category ? category.id : null
  onChange()
}

function onChange() {
  searchStore.applyFilter({
    keyword: keyword.value,
    minPrice: minPrice.value,
    maxPrice: maxPrice.value
  })
}
</script>

<style scoped>
.filter-panel {
  background: var(--color-card);
  border-radius: var(--radius);
  box-shadow: var(--shadow-card);
  padding: 8px 20px;
  margin-bottom: 16px;
}

.filter-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  flex-wrap: wrap;
}

.filter-row + .filter-row {
  border-top: 1px dashed var(--color-border);
}

.filter-label {
  color: var(--color-text-muted);
  font-size: 13px;
  flex-shrink: 0;
}

.filter-options {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.filter-option {
  padding: 4px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  color: var(--color-text-secondary);
  border: 1px solid transparent;
}

.filter-option:hover {
  color: var(--color-primary);
}

.filter-option.active {
  color: var(--color-primary);
  background: var(--color-primary-light);
  border-color: var(--color-primary);
}

.filter-select {
  width: 140px;
}

.price-input {
  width: 110px;
}

.price-sep {
  color: var(--color-text-muted);
}

.keyword-input {
  width: 220px;
}

@media (max-width: 768px) {
  .keyword-input {
    width: 100%;
  }
}
</style>
