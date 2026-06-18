import request from '../utils/request'

export const applyAftersale = (data) => {
  return request({
    url: '/order/aftersale/apply',
    method: 'post',
    data
  })
}

export const getAfterSaleList = (params) => {
  return request({
    url: '/order/aftersale/list',
    method: 'get',
    params
  })
}

export const cancelAfterSale = (id) => {
  return request({
    url: `/order/aftersale/cancel/${id}`,
    method: 'post'
  })
}
