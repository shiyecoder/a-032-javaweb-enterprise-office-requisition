import request from '../utils/request'

/**
 * 认证相关API
 */
// 登录
export function login(data) {
  return request.post('/api/auth/login', data)
}

// 注册
export function register(data) {
  return request.post('/api/auth/register', data)
}

// 退出登录
export function logout() {
  return request.post('/api/auth/logout')
}

// 获取当前用户信息
export function getInfo() {
  return request.get('/api/auth/info')
}

/**
 * 用户管理API
 */
export function getUserList(params) {
  return request.get('/api/user/list', { params })
}
export function getUserById(id) {
  return request.get(`/api/user/${id}`)
}
export function addUser(data) {
  return request.post('/api/user', data)
}
export function updateUser(data) {
  return request.put('/api/user', data)
}
export function deleteUser(id) {
  return request.delete(`/api/user/${id}`)
}
export function resetPassword(id) {
  return request.put(`/api/user/resetPwd/${id}`)
}
export function assignRoles(data) {
  return request.post('/api/user/assignRoles', data)
}

/**
 * 角色管理API
 */
export function getRoleList(params) {
  return request.get('/api/role/list', { params })
}
export function getRoleById(id) {
  return request.get(`/api/role/${id}`)
}
export function addRole(data) {
  return request.post('/api/role', data)
}
export function updateRole(data) {
  return request.put('/api/role', data)
}
export function deleteRole(id) {
  return request.delete(`/api/role/${id}`)
}
export function getAllRoles() {
  return request.get('/api/role/all')
}
export function assignMenus(data) {
  return request.post('/api/role/assignMenus', data)
}
export function getRoleMenuIds(roleId) {
  return request.get(`/api/role/menuIds/${roleId}`)
}

/**
 * 菜单管理API
 */
export function getMenuList() {
  return request.get('/api/menu/list')
}
export function getMenuTree() {
  return request.get('/api/menu/tree')
}
export function getUserMenuTree() {
  return request.get('/api/menu/userTree')
}
export function getMenuById(id) {
  return request.get(`/api/menu/${id}`)
}
export function addMenu(data) {
  return request.post('/api/menu', data)
}
export function updateMenu(data) {
  return request.put('/api/menu', data)
}
export function deleteMenu(id) {
  return request.delete(`/api/menu/${id}`)
}

/**
 * 部门管理API
 */
export function getDeptList(params) {
  return request.get('/api/department/list', { params })
}
export function getDeptById(id) {
  return request.get(`/api/department/${id}`)
}
export function addDept(data) {
  return request.post('/api/department', data)
}
export function updateDept(data) {
  return request.put('/api/department', data)
}
export function deleteDept(id) {
  return request.delete(`/api/department/${id}`)
}
export function getAllDepts() {
  return request.get('/api/department/all')
}

/**
 * 用品分类API
 */
export function getCategoryList(params) {
  return request.get('/api/category/list', { params })
}
export function getCategoryById(id) {
  return request.get(`/api/category/${id}`)
}
export function addCategory(data) {
  return request.post('/api/category', data)
}
export function updateCategory(data) {
  return request.put('/api/category', data)
}
export function deleteCategory(id) {
  return request.delete(`/api/category/${id}`)
}
export function getAllCategories() {
  return request.get('/api/category/all')
}

/**
 * 办公用品API
 */
export function getSupplyList(params) {
  return request.get('/api/supply/list', { params })
}
export function getSupplyById(id) {
  return request.get(`/api/supply/${id}`)
}
export function addSupply(data) {
  return request.post('/api/supply', data)
}
export function updateSupply(data) {
  return request.put('/api/supply', data)
}
export function deleteSupply(id) {
  return request.delete(`/api/supply/${id}`)
}
export function getAllSupplies() {
  return request.get('/api/supply/all')
}

/**
 * 申领管理API
 */
export function getApplyList(params) {
  return request.get('/api/apply/list', { params })
}
export function getApplyById(id) {
  return request.get(`/api/apply/${id}`)
}
export function addApply(data) {
  return request.post('/api/apply', data)
}
export function approveApply(data) {
  return request.post('/api/apply/approve', data)
}
export function deliverApply(id) {
  return request.post(`/api/apply/deliver/${id}`)
}
export function cancelApply(id) {
  return request.post(`/api/apply/cancel/${id}`)
}
export function getDeliveredApplies(userId) {
  return request.get(`/api/apply/delivered/${userId}`)
}

/**
 * 采购管理API
 */
export function getPurchaseList(params) {
  return request.get('/api/purchase/list', { params })
}
export function getPurchaseById(id) {
  return request.get(`/api/purchase/${id}`)
}
export function addPurchase(data) {
  return request.post('/api/purchase', data)
}
export function updatePurchase(data) {
  return request.put('/api/purchase', data)
}
export function deletePurchase(id) {
  return request.delete(`/api/purchase/${id}`)
}
export function approvePurchase(data) {
  return request.post('/api/purchase/approve', data)
}
export function storagePurchase(id) {
  return request.post(`/api/purchase/storage/${id}`)
}

/**
 * 归还管理API
 */
export function getReturnList(params) {
  return request.get('/api/return/list', { params })
}
export function getReturnById(id) {
  return request.get(`/api/return/${id}`)
}
export function addReturn(data) {
  return request.post('/api/return', data)
}
export function confirmReturn(id) {
  return request.post(`/api/return/confirm/${id}`)
}

/**
 * 公告管理API
 */
export function getAnnouncementList(params) {
  return request.get('/api/announcement/list', { params })
}
export function getAnnouncementById(id) {
  return request.get(`/api/announcement/${id}`)
}
export function addAnnouncement(data) {
  return request.post('/api/announcement', data)
}
export function updateAnnouncement(data) {
  return request.put('/api/announcement', data)
}
export function deleteAnnouncement(id) {
  return request.delete(`/api/announcement/${id}`)
}
export function getLatestAnnouncements() {
  return request.get('/api/announcement/latest')
}

/**
 * 仪表盘API
 */
export function getDashboardStats() {
  return request.get('/api/dashboard/statistics')
}

/**
 * 修改密码
 */
export function changePwd(data) {
  return request.put('/api/auth/changePwd', data)
}

/**
 * 归还-删除
 */
export function deleteReturn(id) {
  return request.delete(`/api/return/${id}`)
}

/**
 * 归还-审批
 */
export function approveReturn(data) {
  return request.post('/api/return/approve', data)
}

/**
 * 别名导出（解决前端页面导入名与API函数名不一致的问题）
 */
export const getDeptPage = getDeptList
export const getCategoryPage = getCategoryList
export const getSupplyPage = getSupplyList
export const getAnnouncementPage = getAnnouncementList
export const getMyApplyPage = getApplyList
export const getApplyPage = getApplyList
export const deleteApply = cancelApply
export const getPurchasePage = getPurchaseList
export const getReturnPage = getReturnList
