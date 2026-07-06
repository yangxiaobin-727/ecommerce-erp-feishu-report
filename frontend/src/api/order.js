import request from './request'

export const getOrders = (params) => request.get('/api/orders', { params })
export const getOrderDetail = (id) => request.get(`/api/orders/${id}`)
