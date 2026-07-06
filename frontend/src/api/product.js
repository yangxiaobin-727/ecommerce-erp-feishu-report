import request from './request'

export const getProducts = (params) => request.get('/api/products', { params })
