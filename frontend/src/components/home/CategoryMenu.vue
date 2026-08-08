<template>
  <div class="category-menu">
    <Loading v-if="categoryStore.loading" :rows="6" :min-height="320" />
    <ErrorRetry v-else-if="categoryStore.error" :message="categoryStore.error" @retry="categoryStore.fetchTree(true)" />
    <Empty v-else-if="!categoryStore.tree.length" description="暂无分类" />
    <ul v-else class="category-list">
      <li
        v-for="category in categoryStore.tree"
        :key="category.id"
        class="category-item"
        @click="goCategory(category)"
      >
        <span class="category-name">{{ category.name }}</span>
        <span class="category-arrow">›</span>
      </li>
    </ul>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useCategoryStore } from '@/stores/category'
import Loading from '@/components/common/Loading.vue'
import Empty from '@/components/common/Empty.vue'
import ErrorRetry from '@/components/common/ErrorRetry.vue'

const router = useRouter()
const categoryStore = useCategoryStore()

onMounted(() => {
  categoryStore.fetchTree()
})

function goCategory(category) {
  router.push({ path: `/category/${category.id}`, query: { name: category.name } })
}
</script>

<style scoped>
.category-menu {
  width: 240px;
  flex-shrink: 0;
  background: var(--color-card);
  border-radius: var(--radius);
  box-shadow: var(--shadow-card);
  overflow: hidden;
}

.category-list {
  list-style: none;
  padding: 8px 0;
}

.category-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  cursor: pointer;
  color: var(--color-text-secondary);
  transition: all 0.2s;
}

.category-item:hover {
  background: var(--color-primary-light);
  color: var(--color-primary);
  padding-left: 20px;
}

.category-arrow {
  font-size: 16px;
  color: var(--color-text-muted);
}

@media (max-width: 992px) {
  .category-menu {
    display: none;
  }
}
</style>
