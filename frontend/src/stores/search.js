import { defineStore } from 'pinia'
import { ref } from 'vue'
import { searchProducts } from '@/api/search'

const CACHE_TTL = 5 * 60 * 1000
const HISTORY_KEY = 'search-history'
const HISTORY_LIMIT = 10

/**
 * 商品搜索状态：筛选条件、排序、分页、结果缓存与搜索历史
 */
export const useSearchStore = defineStore('search', () => {
  const keyword = ref('')
  const categoryId = ref(null)
  const brandId = ref(null)
  const minPrice = ref(null)
  const maxPrice = ref(null)
  const sort = ref('newest')
  const tags = ref({ hot: false, new: false, recommend: false })
  const pageNum = ref(1)
  const pageSize = ref(10)
  const records = ref([])
  const total = ref(0)
  const loading = ref(false)
  const error = ref('')
  const history = ref(JSON.parse(localStorage.getItem(HISTORY_KEY) || '[]'))

  const cache = new Map()

  function buildParams() {
    const params = {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      sort: sort.value
    }
    if (keyword.value) params.keyword = keyword.value
    if (categoryId.value) params.categoryId = categoryId.value
    if (brandId.value) params.brandId = brandId.value
    if (minPrice.value != null && minPrice.value !== '') params.minPrice = minPrice.value
    if (maxPrice.value != null && maxPrice.value !== '') params.maxPrice = maxPrice.value
    if (tags.value.hot) params.isHot = 1
    if (tags.value.new) params.isNew = 1
    if (tags.value.recommend) params.isRecommend = 1
    return params
  }

  async function load() {
    loading.value = true
    error.value = ''
    const params = buildParams()
    const key = JSON.stringify(params)
    try {
      let data
      const cached = cache.get(key)
      if (cached && Date.now() - cached.time < CACHE_TTL) {
        data = cached.data
      } else {
        const res = await searchProducts(params)
        data = res.data
        cache.set(key, { time: Date.now(), data })
      }
      records.value = data.records || []
      total.value = data.total || 0
    } catch (e) {
      error.value = e.message || '商品加载失败'
      records.value = []
    } finally {
      loading.value = false
    }
  }

  /**
   * 合并筛选条件并回到第一页加载
   */
  function applyFilter(patch) {
    if ('keyword' in patch) keyword.value = patch.keyword
    if ('categoryId' in patch) categoryId.value = patch.categoryId
    if ('brandId' in patch) brandId.value = patch.brandId
    if ('minPrice' in patch) minPrice.value = patch.minPrice
    if ('maxPrice' in patch) maxPrice.value = patch.maxPrice
    if ('sort' in patch) sort.value = patch.sort
    pageNum.value = 1
    load()
  }

  function toggleTag(tag) {
    tags.value[tag] = !tags.value[tag]
    pageNum.value = 1
    load()
  }

  function changeSort(value) {
    sort.value = value
    pageNum.value = 1
    load()
  }

  function setPage(page) {
    pageNum.value = page
    load()
  }

  function setPageSize(size) {
    pageSize.value = size
    pageNum.value = 1
    load()
  }

  function reset() {
    keyword.value = ''
    categoryId.value = null
    brandId.value = null
    minPrice.value = null
    maxPrice.value = null
    sort.value = 'newest'
    tags.value = { hot: false, new: false, recommend: false }
    pageNum.value = 1
    load()
  }

  function addHistory(word) {
    const text = String(word || '').trim()
    if (!text) return
    history.value = [text, ...history.value.filter((item) => item !== text)].slice(0, HISTORY_LIMIT)
    localStorage.setItem(HISTORY_KEY, JSON.stringify(history.value))
  }

  function removeHistory(word) {
    history.value = history.value.filter((item) => item !== word)
    localStorage.setItem(HISTORY_KEY, JSON.stringify(history.value))
  }

  function clearHistory() {
    history.value = []
    localStorage.removeItem(HISTORY_KEY)
  }

  return {
    keyword,
    categoryId,
    brandId,
    minPrice,
    maxPrice,
    sort,
    tags,
    pageNum,
    pageSize,
    records,
    total,
    loading,
    error,
    history,
    applyFilter,
    toggleTag,
    changeSort,
    setPage,
    setPageSize,
    reset,
    addHistory,
    removeHistory,
    clearHistory
  }
})
