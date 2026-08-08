import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getProductDetail } from '@/api/product'
import { searchProducts } from '@/api/search'

const SEARCH_CACHE_TTL = 5 * 60 * 1000
const DETAIL_CACHE_TTL = 5 * 60 * 1000

/**
 * 商品状态（首页分区缓存 + 搜索/详情缓存）
 */
export const useProductStore = defineStore('product', () => {
  const hot = ref([])
  const fresh = ref([])
  const recommend = ref([])
  const loading = ref(false)
  const error = ref('')

  const searchCache = new Map()
  const detailCache = new Map()

  async function fetchHomeSections(force = false) {
    if (!force && (hot.value.length || fresh.value.length || recommend.value.length)) {
      return
    }
    loading.value = true
    error.value = ''
    try {
      const [hotRes, newRes, recRes] = await Promise.all([
        searchProducts({ isHot: 1, pageNum: 1, pageSize: 10 }),
        searchProducts({ isNew: 1, pageNum: 1, pageSize: 10 }),
        searchProducts({ isRecommend: 1, pageNum: 1, pageSize: 10 })
      ])
      hot.value = hotRes.data?.records || []
      fresh.value = newRes.data?.records || []
      recommend.value = recRes.data?.records || []
    } catch (e) {
      error.value = e.message || '商品加载失败'
    } finally {
      loading.value = false
    }
  }

  /**
   * 搜索商品（按查询串缓存，5 分钟有效）
   */
  async function search(params) {
    const key = JSON.stringify(params)
    const cached = searchCache.get(key)
    if (cached && Date.now() - cached.time < SEARCH_CACHE_TTL) {
      return cached.data
    }
    const res = await searchProducts(params)
    const data = res.data
    searchCache.set(key, { time: Date.now(), data })
    return data
  }

  /**
   * 商品详情（按 ID 缓存，5 分钟有效）
   */
  async function getDetail(id) {
    const cached = detailCache.get(id)
    if (cached && Date.now() - cached.time < DETAIL_CACHE_TTL) {
      return cached.data
    }
    const res = await getProductDetail(id)
    detailCache.set(id, { time: Date.now(), data: res.data })
    return res.data
  }

  return { hot, fresh, recommend, loading, error, fetchHomeSections, search, getDetail }
})
