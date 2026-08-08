import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getCategoryTree } from '@/api/category'

/**
 * 分类状态（树形缓存，会话内只加载一次）
 */
export const useCategoryStore = defineStore('category', () => {
  const tree = ref([])
  const loading = ref(false)
  const error = ref('')
  const loaded = ref(false)

  async function fetchTree(force = false) {
    if (loaded.value && !force) {
      return tree.value
    }
    loading.value = true
    error.value = ''
    try {
      const res = await getCategoryTree()
      tree.value = res.data || []
      loaded.value = true
      return tree.value
    } catch (e) {
      error.value = e.message || '分类加载失败'
      return []
    } finally {
      loading.value = false
    }
  }

  return { tree, loading, error, loaded, fetchTree }
})
