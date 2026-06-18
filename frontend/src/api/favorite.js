import request from '../utils/request'

export const getFavoriteList = (params) => {
  return request({
    url: '/favorite/list',
    method: 'get',
    params
  })
}

export const addFavorite = (productId) => {
  return request({
    url: '/favorite/add',
    method: 'post',
    data: { productId }
  })
}

export const deleteFavorite = (productId) => {
  return request({
    url: `/favorite/delete/${productId}`,
    method: 'delete'
  })
}

export const checkFavorite = (productId) => {
  return request({
    url: `/favorite/check/${productId}`,
    method: 'get'
  })
}
