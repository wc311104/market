import request from '../utils/request'

export const getCategoryList = () => {
  return request({
    url: '/category/list',
    method: 'get'
  })
}

export const getCategoryTree = () => {
  return request({
    url: '/category/tree',
    method: 'get'
  })
}

export const addCategory = (data) => {
  return request({
    url: '/category/add',
    method: 'post',
    data
  })
}

export const updateCategory = (data) => {
  return request({
    url: '/category/update',
    method: 'put',
    data
  })
}

export const deleteCategory = (id) => {
  return request({
    url: `/category/delete/${id}`,
    method: 'delete'
  })
}

export const updateCategorySort = (data) => {
  return request({
    url: '/category/sort',
    method: 'put',
    data
  })
}

export const updateCategoryStatus = (id, status) => {
  return request({
    url: `/category/status/${id}`,
    method: 'put',
    params: { status }
  })
}
