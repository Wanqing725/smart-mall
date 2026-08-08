import request from './request'

/**
 * 分类接口
 */
export function getCategoryTree() {
  return request.get('/product/category/tree')
}
