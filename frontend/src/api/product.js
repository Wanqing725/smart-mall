import request from './request'

/**
 * 商品接口
 */
export function getProductDetail(id) {
  return request.get(`/product/${id}`)
}

export function addFavorite(productId) {
  return request.post('/user/favorite', { productId })
}

export function removeFavoriteByProduct(productId) {
  return request.delete(`/user/favorite/product/${productId}`)
}

export function checkFavorite(productId) {
  return request.get('/user/favorite/check', { params: { productId } })
}

export function getFavoritePage(params) {
  return request.get('/user/favorite/page', { params })
}

export function removeFavorite(id) {
  return request.delete(`/user/favorite/${id}`)
}
