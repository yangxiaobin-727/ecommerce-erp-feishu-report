import request from './request'

export const getAlerts = (params) => request.get('/api/alerts', { params })
export const generateAlerts = () => request.post('/api/alerts/generate')
export const handleAlert = (id) => request.post(`/api/alerts/${id}/handle`)
