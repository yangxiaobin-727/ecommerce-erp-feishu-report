import request from './request'

export const getNotifyRecords = (params) => request.get('/api/notifies', { params })
export const testFeishuNotify = (data = {}) => request.post('/api/notifies/test-feishu', data)
