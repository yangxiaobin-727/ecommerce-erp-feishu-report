import request from './request'

export const syncMockAll = () => request.post('/api/sync/mock-all')
export const getSyncLogs = (params) => request.get('/api/sync/logs', { params })
