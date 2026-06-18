import request from '../utils/request'

export const getDashboardStatistics = () => {
  return request({
    url: '/admin/dashboard/statistics',
    method: 'get'
  })
}

export const getSalesStatistics = (params) => {
  return request({
    url: '/admin/statistics/sales',
    method: 'get',
    params
  })
}

export const getUserGrowthStatistics = (params) => {
  return request({
    url: '/admin/statistics/user-growth',
    method: 'get',
    params
  })
}

export const getProductRankStatistics = (params) => {
  return request({
    url: '/admin/statistics/product-rank',
    method: 'get',
    params
  })
}

export const getOrderStatusStatistics = () => {
  return request({
    url: '/admin/statistics/order-status',
    method: 'get'
  })
}

export const getSalesChart = (params) => {
  return request({
    url: '/admin/statistics/sales-chart',
    method: 'get',
    params
  })
}

export const getCategoryChart = () => {
  return request({
    url: '/admin/statistics/category-chart',
    method: 'get'
  })
}

export const getUserStatistics = () => {
  return request({
    url: '/admin/statistics/user',
    method: 'get'
  })
}

export const getProductStatistics = () => {
  return request({
    url: '/admin/statistics/product',
    method: 'get'
  })
}

export const getLogList = (params) => {
  return request({
    url: '/admin/log/list',
    method: 'get',
    params
  })
}

export const getLogDetail = (id) => {
  return request({
    url: `/admin/log/detail/${id}`,
    method: 'get'
  })
}

export const cleanLog = () => {
  return request({
    url: '/admin/log/clean',
    method: 'delete'
  })
}

export const getAdminMerchants = (params) => {
  return request({
    url: '/admin/merchant/list',
    method: 'get',
    params
  })
}

export const updateAdminMerchantStatus = (id, data) => {
  return request({
    url: `/admin/merchant/${id}/status`,
    method: 'put',
    data
  })
}

export const deleteAdminMerchant = (id) => {
  return request({
    url: `/admin/merchant/${id}`,
    method: 'delete'
  })
}

export const getAdminAftersales = (params) => {
  return request({
    url: '/admin/aftersale/list',
    method: 'get',
    params
  })
}

export const getAdminAftersaleDetail = (id) => {
  return request({
    url: `/admin/aftersale/${id}`,
    method: 'get'
  })
}

export const handleAdminAftersale = (id, data) => {
  return request({
    url: `/admin/aftersale/${id}/handle`,
    method: 'put',
    data
  })
}

export const getAdminReviews = (params) => {
  return request({
    url: '/admin/review/list',
    method: 'get',
    params
  })
}

export const replyAdminReview = (id, reply) => {
  return request({
    url: `/admin/review/${id}/reply`,
    method: 'put',
    data: { reply }
  })
}

export const getAdminSettings = () => {
  return request({
    url: '/admin/settings/list',
    method: 'get'
  })
}

export const saveAdminSetting = (data) => {
  return request({
    url: '/admin/settings',
    method: 'post',
    data
  })
}
