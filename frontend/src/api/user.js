import request from './request'

/**
 * 用户中心接口
 */
export function getProfile() {
  return request.get('/user/profile')
}

export function getAddressList() {
  return request.get('/user/address/list')
}

export function updateNickname(data) {
  return request.put('/user/nickname', data)
}

export function updatePassword(data) {
  return request.put('/user/password', data)
}

export function uploadAvatar(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/user/avatar', formData)
}

export function addAddress(data) {
  return request.post('/user/address', data)
}

export function updateAddress(data) {
  return request.put('/user/address', data)
}

export function deleteAddress(id) {
  return request.delete(`/user/address/${id}`)
}

export function setDefaultAddress(id) {
  return request.put(`/user/address/${id}/default`)
}

export function getBrowseHistoryPage(params) {
  return request.get('/user/browse/page', { params })
}
