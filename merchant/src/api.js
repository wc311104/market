import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from './router'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('merchant_token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

request.interceptors.response.use((response) => {
  const res = response.data
  if (res.code === 200) return res.data
  ElMessage.error(res.message || '请求失败')
  if (res.code === 401) {
    localStorage.removeItem('merchant_token')
    router.push('/login')
  }
  return Promise.reject(new Error(res.message || '请求失败'))
}, (error) => {
  ElMessage.error(error.response?.data?.message || '网络连接失败')
  return Promise.reject(error)
})

export const merchantApi = {
  login: (data) => request.post('/merchant/login', data),
  register: (data) => request.post('/merchant/register', data),
  info: () => request.get('/merchant/info'),
  updateInfo: (data) => request.put('/merchant/info', data),
  products: (params) => request.get('/merchant/product/list', { params }),
  addProduct: (data) => request.post('/merchant/product', data),
  updateProduct: (id, data) => request.put(`/merchant/product/${id}`, data),
  updateProductStatus: (id, status) => request.put(`/merchant/product/${id}/status`, { status }),
  deleteProduct: (id) => request.delete(`/merchant/product/${id}`),
  orders: (params) => request.get('/merchant/order/list', { params }),
  orderDetail: (id) => request.get(`/merchant/order/${id}`),
  ship: (id, data) => request.put(`/merchant/order/${id}/ship`, data),
  complete: (id) => request.put(`/merchant/order/${id}/complete`),
  aftersales: (params) => request.get('/merchant/aftersale/list', { params }),
  handleAftersale: (id, data) => request.put(`/merchant/aftersale/${id}/handle`, data),
  reviews: () => request.get('/merchant/review/list'),
  replyReview: (id, reply) => request.put(`/merchant/review/${id}/reply`, { reply }),
  conversations: () => request.get('/cs/conversations'),
  messages: (id) => request.get(`/cs/messages/${id}`),
  sendMessage: (data) => request.post('/cs/send', data)
}

export default request
