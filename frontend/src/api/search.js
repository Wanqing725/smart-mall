import request from './request'

/**
 * 商品搜索接口
 */
export function searchProducts(params) {
  return request.get('/product/search', { params })
}
