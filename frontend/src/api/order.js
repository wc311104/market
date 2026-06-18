import request from '../utils/request'

export const createOrder = (data) => {
  return request({
    url: '/order/create',
    method: 'post',
    data
  })
}

export const getOrderList = (params) => {
  return request({
    url: '/order/list',
    method: 'get',
    params
  })
}

export const getOrderDetail = (id) => {
  return request({
    url: `/order/detail/${id}`,
    method: 'get'
  })
}

export const cancelOrder = (id, cancelReason) => {
  return request({
    url: `/order/cancel/${id}`,
    method: 'post',
    data: { cancelReason }
  })
}

export const payOrder = (id) => {
  return request({
    url: `/payment/pay/${id}`,
    method: 'post',
    data: { method: 'mock' }
  })
}

export const confirmReceive = (id) => {
  return request({
    url: `/order/confirm/${id}`,
    method: 'post'
  })
}

export const getAdminOrderList = (params) => {
  return request({
    url: '/admin/order/list',
    method: 'get',
    params
  })
}

export const getAdminOrderDetail = (id) => {
  return request({
    url: `/admin/order/detail/${id}`,
    method: 'get'
  })
}

export const updateOrderStatus = (id, status, extra = {}) => {
  if (status === 2 && extra) {
    return deliveryOrder(id, extra.logisticsCompany || extra.company || extra.expressCompany, extra.trackingNo || extra.expressNo)
  }
  return request({
    url: `/admin/order/status/${id}`,
    method: 'put',
    params: { status }
  })
}

export const deliveryOrder = (id, expressCompany, expressNo) => {
  return request({
    url: `/admin/order/delivery/${id}`,
    method: 'post',
    data: { expressCompany, expressNo }
  })
}

export const handleAftersale = (id, status, handleRemark) => {
  return request({
    url: `/admin/order/aftersale/handle/${id}`,
    method: 'put',
    params: { status },
    data: { handleRemark }
  })
}

export const exportOrders = (params) => {
  return request({
    url: '/admin/order/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}
