import request from './request'

export const getReports = (params) => request.get('/api/reports', { params })
export const getReportDetail = (id) => request.get(`/api/reports/${id}`)
export const generateReport = (date) => request.post('/api/reports/generate', null, { params: date ? { date } : {} })
export const pushReportToFeishu = (id) => request.post(`/api/reports/${id}/push-feishu`)
