import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getBannerList } from '@/api/banner'

/**
 * 轮播图状态（缓存）
 */
export const useBannerStore = defineStore('banner', () => {
  const list = ref([])
  const loading = ref(false)
  const error = ref('')
  const loaded = ref(false)

  async function fetchBanners(force = false) {
    if (loaded.value && !force) {
      return list.value
    }
    loading.value = true
    error.value = ''
    try {
      const res = await getBannerList()
      list.value = res.data || []
      loaded.value = true
      return list.value
    } catch (e) {
      error.value = e.message || '轮播图加载失败'
      return []
    } finally {
      loading.value = false
    }
  }

  return { list, loading, error, loaded, fetchBanners }
})
