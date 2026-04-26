import request from '@/utils/request'

export function getUserList(params) {
  return request({
    url: '/system/user/page',
    method: 'get',
    params
  })
}

export function getUserById(id) {
  return request({
    url: `/system/user/${id}`,
    method: 'get'
  })
}

export function createUser(data) {
  return request({
    url: '/system/user',
    method: 'post',
    data
  })
}

export function updateUser(data) {
  return request({
    url: '/system/user',
    method: 'put',
    data
  })
}

export function deleteUser(id) {
  return request({
    url: `/system/user/${id}`,
    method: 'delete'
  })
}

export function resetPassword(userId, password) {
  return request({
    url: '/system/user/reset-password',
    method: 'put',
    params: { userId, password }
  })
}

export function updateUserStatus(id, status) {
  return request({
    url: '/system/user/status',
    method: 'put',
    params: { id, status }
  })
}

export function getUserRoles(userId) {
  return request({
    url: `/system/user/role-ids/${userId}`,
    method: 'get'
  })
}

export function assignRoles(userId, roleIds) {
  return request({
    url: '/system/user/assign-roles',
    method: 'put',
    params: { userId, roleIds }
  })
}

export function getDeptList(params) {
  return request({
    url: '/system/dept/list',
    method: 'get',
    params
  })
}

export function getDeptTree() {
  return request({
    url: '/system/dept/tree',
    method: 'get'
  })
}

export function createDept(data) {
  return request({
    url: '/system/dept',
    method: 'post',
    data
  })
}

export function updateDept(data) {
  return request({
    url: '/system/dept',
    method: 'put',
    data
  })
}

export function deleteDept(id) {
  return request({
    url: `/system/dept/${id}`,
    method: 'delete'
  })
}

export function getRoleList(params) {
  return request({
    url: '/system/role/list',
    method: 'get',
    params
  })
}

export function getRoleById(id) {
  return request({
    url: `/system/role/${id}`,
    method: 'get'
  })
}

export function createRole(data) {
  return request({
    url: '/system/role',
    method: 'post',
    data
  })
}

export function updateRole(data) {
  return request({
    url: '/system/role',
    method: 'put',
    data
  })
}

export function deleteRole(id) {
  return request({
    url: `/system/role/${id}`,
    method: 'delete'
  })
}

export function getPositionList(params) {
  return request({
    url: '/system/position/list',
    method: 'get',
    params
  })
}

export function createPosition(data) {
  return request({
    url: '/system/position',
    method: 'post',
    data
  })
}

export function updatePosition(data) {
  return request({
    url: '/system/position',
    method: 'put',
    data
  })
}

export function deletePosition(id) {
  return request({
    url: `/system/position/${id}`,
    method: 'delete'
  })
}
