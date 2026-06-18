import request from '../utils/request'

export const getRoleList = () => {
  return request({
    url: '/admin/role/list',
    method: 'get'
  })
}

export const addRole = (data) => {
  return request({
    url: '/admin/role/add',
    method: 'post',
    data
  })
}

export const updateRole = (data) => {
  return request({
    url: '/admin/role/update',
    method: 'put',
    data
  })
}

export const deleteRole = (id) => {
  return request({
    url: `/admin/role/delete/${id}`,
    method: 'delete'
  })
}

export const getPermissionTree = () => {
  return request({
    url: '/admin/role/permission-tree',
    method: 'get'
  })
}

export const saveRolePermissions = (roleId, permissionIds) => {
  return request({
    url: `/admin/role/permissions/${roleId}`,
    method: 'put',
    data: { permissionIds }
  })
}

export const getRoleUsers = (roleId) => {
  return request({
    url: `/admin/role/users/${roleId}`,
    method: 'get'
  })
}

export const assignRoleUsers = (roleId, userIds) => {
  return request({
    url: `/admin/role/assign-users/${roleId}`,
    method: 'post',
    data: { userIds }
  })
}
