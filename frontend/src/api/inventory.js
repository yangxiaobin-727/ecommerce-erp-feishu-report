import request from './request'

export const getInventories = (params) => request.get('/api/inventories', { params })
export const getLowStockInventories = () => request.get('/api/inventories/low-stock')
export const recalculateInventories = () => request.post('/api/inventories/recalculate')
