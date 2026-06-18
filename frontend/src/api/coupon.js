import request from '../utils/request'

export const getMyCoupons = () => {
  return request({
    url: '/coupon/my',
    method: 'get'
  })
}

export const getAvailableCoupons = (orderAmount) => {
  return request({
    url: '/coupon/available',
    method: 'get',
    params: { orderAmount }
  })
}

export const useCoupon = (id) => {
  return request({
    url: `/coupon/use/${id}`,
    method: 'post'
  })
}

export const getCouponList = (params) => {
  return request({
    url: '/admin/coupon/list',
    method: 'get',
    params
  })
}

export const addCoupon = (data) => {
  return request({
    url: '/admin/coupon',
    method: 'post',
    data
  })
}

export const updateCoupon = (data) => {
  return request({
    url: '/admin/coupon',
    method: 'put',
    data
  })
}

export const deleteCoupon = (id) => {
  return request({
    url: `/admin/coupon/${id}`,
    method: 'delete'
  })
}
