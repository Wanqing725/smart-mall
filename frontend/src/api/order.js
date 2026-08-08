import request from './request'

/**
 * 订单与优惠券接口
 */
export function previewOrder(data) {
  return request.post('/order/preview', data)
}

export function createOrder(data) {
  return request.post('/order', data)
}

export function getOrderPage(params) {
  return request.get('/order/page', { params })
}

export function getOrderDetail(orderNo) {
  return request.get(`/order/${orderNo}`)
}

export function payOrder(orderNo) {
  return request.post(`/order/${orderNo}/pay`)
}

export function cancelOrder(orderNo) {
  return request.post(`/order/${orderNo}/cancel`)
}

export function getUsableCoupons() {
  return request.get('/user/coupon/list')
}
