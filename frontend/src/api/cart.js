import request from './request'

/**
 * 购物车接口
 */
export function getCartList() {
  return request.get('/cart/list')
}

export function addCart(data) {
  return request.post('/cart', data)
}

export function updateCartQuantity(id, data) {
  return request.put(`/cart/${id}`, data)
}

export function checkCartItems(data) {
  return request.put('/cart/check', data)
}

export function removeCartItem(id) {
  return request.delete(`/cart/${id}`)
}
