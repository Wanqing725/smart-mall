import request from './request'

/**
 * 品牌接口
 */
export function getBrandList() {
  return request.get('/product/brand/list')
}
