import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import {
  addCart,
  checkCartItems,
  getCartList,
  removeCartItem,
  updateCartQuantity
} from '@/api/cart'

/**
 * 购物车状态（数量与 Header 角标同步）
 */
export const useCartStore = defineStore('cart', () => {
  const items = ref([])
  const loading = ref(false)

  const count = computed(() => items.value.reduce((sum, item) => sum + (item.quantity || 0), 0))
  const checkedItems = computed(() => items.value.filter((item) => item.checked === 1))

  async function fetchCart() {
    loading.value = true
    try {
      const res = await getCartList()
      items.value = res.data || []
    } catch {
      items.value = []
    } finally {
      loading.value = false
    }
  }

  async function addItem(skuId, quantity) {
    await addCart({ skuId, quantity })
    await fetchCart()
  }

  async function updateQuantity(id, quantity) {
    await updateCartQuantity(id, { quantity })
    await fetchCart()
  }

  async function checkItems(ids, checked) {
    await checkCartItems({ ids, checked: checked ? 1 : 0 })
    await fetchCart()
  }

  async function checkAll(checked) {
    await checkItems(items.value.map((item) => item.id), checked)
  }

  async function removeItem(id) {
    await removeCartItem(id)
    await fetchCart()
  }

  function clearLocal() {
    items.value = []
  }

  return {
    items,
    count,
    checkedItems,
    loading,
    fetchCart,
    addItem,
    updateQuantity,
    checkItems,
    checkAll,
    removeItem,
    clearLocal
  }
})
