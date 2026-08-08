import request from './request'

/**
 * 后台管理接口
 */
export const adminLogin = (data) => request.post('/admin/auth/login', data)

export const getDashboard = () => request.get('/admin/stats/dashboard')
export const getStatsTrend = (days) => request.get('/admin/stats/trend', { params: { days } })

export const getAdminProductPage = (params) => request.get('/admin/product/page', { params })
export const createProduct = (data) => request.post('/admin/product', data)
export const updateProductStatus = (id, status) => request.put(`/admin/product/${id}/status`, { status })
export const deleteProduct = (id) => request.delete(`/admin/product/${id}`)

export const getCategoryTree = () => request.get('/admin/category/tree')
export const createCategory = (data) => request.post('/admin/category', data)
export const updateCategory = (data) => request.put('/admin/category', data)
export const deleteCategory = (id) => request.delete(`/admin/category/${id}`)

export const getBrandPage = (params) => request.get('/admin/brand/page', { params })
export const createBrand = (data) => request.post('/admin/brand', data)
export const updateBrand = (data) => request.put('/admin/brand', data)
export const deleteBrand = (id) => request.delete(`/admin/brand/${id}`)

export const getAdminOrderPage = (params) => request.get('/admin/order/page', { params })
export const getAdminOrderDetail = (orderNo) => request.get(`/admin/order/${orderNo}`)
export const shipOrder = (orderNo) => request.post(`/admin/order/${orderNo}/ship`)
export const completeOrder = (orderNo) => request.post(`/admin/order/${orderNo}/complete`)

export const getUserPage = (params) => request.get('/admin/user/page', { params })
export const updateUserStatus = (id, status) => request.put(`/admin/user/${id}/status?status=${status}`)

export const getPromptList = () => request.get('/admin/ai/prompt/list')
export const createPrompt = (data) => request.post('/admin/ai/prompt', data)
export const updatePrompt = (data) => request.put('/admin/ai/prompt', data)
export const deletePrompt = (id) => request.delete(`/admin/ai/prompt/${id}`)

export const getModelList = () => request.get('/admin/ai/model/list')
export const createModel = (data) => request.post('/admin/ai/model', data)
export const updateModel = (data) => request.put('/admin/ai/model', data)
export const deleteModel = (id) => request.delete(`/admin/ai/model/${id}`)
export const setDefaultModel = (id) => request.put(`/admin/ai/model/${id}/default`)

export const getNoticePage = (params) => request.get('/admin/notice/page', { params })
export const createNotice = (data) => request.post('/admin/notice', data)
export const updateNotice = (data) => request.put('/admin/notice', data)
export const deleteNotice = (id) => request.delete(`/admin/notice/${id}`)

export const getBannerPage = (params) => request.get('/admin/banner/page', { params })
export const createBanner = (data) => request.post('/admin/banner', data)
export const updateBanner = (data) => request.put('/admin/banner', data)
export const deleteBanner = (id) => request.delete(`/admin/banner/${id}`)

export const getRoleList = () => request.get('/admin/role/list')
export const createRole = (data) => request.post('/admin/role', data)
export const updateRole = (data) => request.put('/admin/role', data)
export const deleteRole = (id) => request.delete(`/admin/role/${id}`)

export const getPermissionTree = () => request.get('/admin/permission/tree')
export const createPermission = (data) => request.post('/admin/permission', data)
export const updatePermission = (data) => request.put('/admin/permission', data)
export const deletePermission = (id) => request.delete(`/admin/permission/${id}`)

export const assignAdminRoles = (data) => request.put('/admin/user/roles', data)

export const getAdminUserPage = (params) => request.get('/admin/manage/admin-user/page', { params })
export const createAdminUser = (data) => request.post('/admin/manage/admin-user', data)
export const updateAdminUserStatus = (id, status) =>
  request.put(`/admin/manage/admin-user/${id}/status?status=${status}`)

export const getLoginLogPage = (params) => request.get('/admin/log/login/page', { params })
