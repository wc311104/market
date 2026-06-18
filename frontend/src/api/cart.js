import request from '../utils/request'

export const addToCart = (data) => {
  return request({
    url: '/cart/add',
    method: 'post',
    data
  })
}

export const getCartList = () => {
  return request({
    url: '/cart/list',
    method: 'get'
  })
}

export const updateCartItem = (data) => {
  return request({
    url: '/cart/update',
    method: 'put',
    data
  })
}

export const deleteCartItem = (ids) => {
  return request({
    url: '/cart/delete',
    method: 'delete',
    data: { ids }
  })
}

export const clearCart = () => {
  return request({
    url: '/cart/clear',
    method: 'delete'
  })
}

export const selectCart = (ids, selected) => {
  return request({
    url: '/cart/select',
    method: 'put',
    data: { ids, selected }
  })
}

export const selectAllCart = (selected) => {
  return request({
    url: '/cart/select-all',
    method: 'put',
    data: { selected }
  })
}
