import { defineStore } from 'pinia'
import { ref } from 'vue'
import { addCart } from '@/api/cart'
import {
  cancelOrder,
  createOrder,
  getOrderDetail,
  getOrderPage,
  payOrder,
  previewOrder
} from '@/api/order'

/**
 * 订单状态：结算流程 + 订单列表/详情/操作
 */
export const useOrderStore = defineStore('order', () => {
  // 结算状态
  const cartIds = ref([])
  const addressId = ref(null)
  const userCouponId = ref(null)
  const preview = ref(null)
  const previewLoading = ref(false)
  const submitting = ref(false)
  const createdOrder = ref(null)

  // 订单列表/详情
  const orders = ref([])
  const total = ref(0)
  const orderLoading = ref(false)
  const detail = ref(null)

  function setCheckoutCartIds(ids) {
    cartIds.value = ids
  }

  async function loadPreview() {
    if (!cartIds.value.length || !addressId.value) {
      preview.value = null
      return
    }
    previewLoading.value = true
    try {
      const res = await previewOrder({
        cartIds: cartIds.value,
        userCouponId: userCouponId.value || undefined
      })
      preview.value = res.data
    } catch {
      preview.value = null
    } finally {
      previewLoading.value = false
    }
  }

  async function submitOrder() {
    submitting.value = true
    try {
      const res = await createOrder({
        addressId: addressId.value,
        cartIds: cartIds.value,
        userCouponId: userCouponId.value || undefined
      })
      createdOrder.value = res.data
      return res.data
    } finally {
      submitting.value = false
    }
  }

  async function pay(orderNo) {
    await payOrder(orderNo)
  }

  async function cancel(orderNo) {
    await cancelOrder(orderNo)
  }

  async function fetchOrders(params) {
    orderLoading.value = true
    try {
      const res = await getOrderPage(params)
      orders.value = res.data?.records || []
      total.value = res.data?.total || 0
    } catch {
      orders.value = []
      total.value = 0
    } finally {
      orderLoading.value = false
    }
  }

  async function fetchDetail(orderNo) {
    const res = await getOrderDetail(orderNo)
    detail.value = res.data
    return res.data
  }

  /**
   * 再次购买：将订单商品重新加入购物车
   */
  async function buyAgain(orderNo) {
    const res = await getOrderDetail(orderNo)
    const items = res.data?.items || []
    for (const item of items) {
      await addCart({ skuId: item.skuId, quantity: item.quantity })
    }
  }

  function resetCheckout() {
    cartIds.value = []
    addressId.value = null
    userCouponId.value = null
    preview.value = null
    createdOrder.value = null
  }

  return {
    cartIds,
    addressId,
    userCouponId,
    preview,
    previewLoading,
    submitting,
    createdOrder,
    orders,
    total,
    orderLoading,
    detail,
    setCheckoutCartIds,
    loadPreview,
    submitOrder,
    pay,
    cancel,
    fetchOrders,
    fetchDetail,
    buyAgain,
    resetCheckout
  }
})
