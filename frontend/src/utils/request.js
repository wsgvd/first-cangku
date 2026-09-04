import axios from 'axios'
import { showToast } from 'vant'

const instance = axios.create({
  baseURL: '/api',
  timeout: 5000
})

instance.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

instance.interceptors.response.use(
  response => response.data,
  error => {
    const data = error.response?.data
    const message =
      data?.message ||
      data?.msg ||
      (error.code === 'ERR_NETWORK'
        ? '后端服务未启动或网络异常，请检查 http://localhost:8080 是否可用'
        : '请求失败')

    showToast(message)
    return Promise.reject(error)
  }
)

export default instance