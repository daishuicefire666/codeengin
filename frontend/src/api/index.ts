import axios from 'axios'
import { ElMessage } from 'element-plus'

const api = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    // 获取错误信息
    let errorMessage = '请求失败'
    
    if (error.response) {
      // 服务器返回了错误状态码和错误信息
      if (error.response.data && error.response.data.message) {
        errorMessage = error.response.data.message
        
        // 如果有详细错误信息，添加到消息中
        if (error.response.data.error) {
          errorMessage += ': ' + error.response.data.error
        }
      } else {
        errorMessage = `请求失败 (${error.response.status})`
      }
    } else if (error.request) {
      // 请求已发送但没有收到响应
      errorMessage = '服务器无响应，请检查网络连接'
    } else {
      // 请求配置出错
      errorMessage = error.message || '请求配置错误'
    }
    
    // 显示错误消息
    ElMessage.error(errorMessage)
    
    // 将错误信息添加到错误对象中，方便上层组件处理
    error.displayMessage = errorMessage
    
    return Promise.reject(error)
  }
)

export default api 