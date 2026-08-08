import { defineStore } from 'pinia'
import { ref } from 'vue'
import { payOrder } from '@/api/order'

/**
 * 支付状态（模拟支付弹窗）
 */
export const usePaymentStore = defineStore('payment', () => {
  const visible = ref(false)
  const paying = ref(false)
  const orderNo = ref('')
  const amount = ref(null)

  function open(order) {
    orderNo.value = order.orderNo
    amount.value = order.payAmount
    visible.value = true
  }

  function close() {
    visible.value = false
  }

  async function pay() {
    paying.value = true
    try {
      await payOrder(orderNo.value)
      close()
      return true
    } finally {
      paying.value = false
    }
  }

  return { visible, paying, orderNo, amount, open, close, pay }
})
