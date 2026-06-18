import request from '../utils/request'

export const getAddressList = () => {
  return request({
    url: '/address/list',
    method: 'get'
  })
}

export const getAddressDetail = (id) => {
  return request({
    url: `/address/detail/${id}`,
    method: 'get'
  })
}

export const addAddress = (data) => {
  return request({
    url: '/address/add',
    method: 'post',
    data
  })
}

export const updateAddress = (data) => {
  return request({
    url: '/address/update',
    method: 'put',
    data
  })
}

export const deleteAddress = (id) => {
  return request({
    url: `/address/delete/${id}`,
    method: 'delete'
  })
}

export const setDefaultAddress = (id) => {
  return request({
    url: `/address/default/${id}`,
    method: 'post'
  })
}
