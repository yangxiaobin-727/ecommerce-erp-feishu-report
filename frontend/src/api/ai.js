import request from './request'

export const askBusinessQuestion = (question) => request.post('/api/ai/ask', { question })
