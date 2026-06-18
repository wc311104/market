import request from '../utils/request'

export const getPaymentStatus = () => {
  return request({
    url: '/payment/status',
    method: 'get'
  })
}

export const getPaymentInfo = (orderId) => {
  return request({
    url: `/payment/info/${orderId}`,
    method: 'get'
  })
}

export const mockPayOrder = (orderId, method = 'mock') => {
  return request({
    url: `/payment/pay/${orderId}`,
    method: 'post',
    data: { method }
  })
}

export const createAlipayOrder = (orderId) => {
  return request({
    url: `/payment/alipay/${orderId}`,
    method: 'post'
  })
}

export const queryPayment = (orderId) => {
  return request({
    url: `/payment/query/${orderId}`,
    method: 'get'
  })
}
