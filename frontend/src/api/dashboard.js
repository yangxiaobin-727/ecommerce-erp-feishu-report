import request from './request'

export const getDashboardOverview = () => request.get('/api/dashboard/overview')
export const getSalesTrend = (days = 7) => request.get('/api/dashboard/sales-trend', { params: { days } })
export const getOrderTrend = (days = 7) => request.get('/api/dashboard/order-trend', { params: { days } })
export const getLowStockTop = () => request.get('/api/dashboard/low-stock-top')
export const getLatestAlerts = () => request.get('/api/dashboard/latest-alerts')
