import axios from 'axios'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 15000,
})

request.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && typeof body.code !== 'undefined') {
      if (body.code === 0) return body.data
      return Promise.reject(new Error(body.message || '接口调用失败'))
    }
    return body
  },
  (error) => {
    if (error.code === 'ECONNABORTED') return Promise.reject(new Error('请求超时，请稍后重试'))
    if (!error.response) return Promise.reject(new Error('无法连接后端服务，请确认 backend 已启动'))
    return Promise.reject(new Error(error.response.data?.message || `请求失败（${error.response.status}）`))
  },
)

export default request
