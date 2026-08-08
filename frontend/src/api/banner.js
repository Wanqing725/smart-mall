import request from './request'

/**
 * 轮播图接口
 */
export function getBannerList() {
  return request.get('/banner/list')
}
