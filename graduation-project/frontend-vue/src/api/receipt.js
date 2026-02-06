import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 300000,  // 增加到300秒（5分钟），匹配后端超时设置
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.request.use(
  config => {
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    console.error('API Error:', error)
    return Promise.reject(error)
  }
)

export const receiptApi = {
  /**
   * 上传单张回单图片
   * @param {File} file - 图片文件
   * @param {boolean} usePreprocessing - 是否使用图像预处理
   * @returns {Promise} - 返回 { receiptId, fileName, status, uploadTime }
   */
  uploadReceipt(file, usePreprocessing = false) {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('usePreprocessing', usePreprocessing)
    
    return api.post('/receipts/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  /**
   * 批量上传回单图片
   * @param {File[]} files - 图片文件数组
   * @param {boolean} usePreprocessing - 是否使用图像预处理
   * @returns {Promise} - 返回上传结果数组
   */
  async uploadBatch(files, usePreprocessing = false) {
    const results = []
    for (const file of files) {
      try {
        const response = await this.uploadReceipt(file, usePreprocessing)
        results.push({
          success: true,
          data: response,
          fileName: file.name
        })
      } catch (error) {
        results.push({
          success: false,
          error: error.message || '上传失败',
          fileName: file.name
        })
      }
    }
    return results
  },

  /**
   * 获取回单完整详情（包含 OCR、LLM、校验结果）
   * @param {string} receiptId - 回单ID
   * @returns {Promise} - 返回完整回单信息
   */
  getReceipt(receiptId) {
    return api.get(`/receipts/${receiptId}`)
  },

  /**
   * 获取回单处理状态
   * @param {string} receiptId - 回单ID
   * @returns {Promise} - 返回 { status: 'PENDING' | 'SUCCESS' | 'FAILED' }
   */
  getReceiptStatus(receiptId) {
    return api.get(`/receipts/${receiptId}/status`)
  },

  /**
   * 获取今日统计数据
   * @returns {Promise} - 返回统计数据
   */
  getTodayStatistics() {
    return api.get('/statistics/today')
  },

  /**
   * 获取指定日期的统计数据
   * @param {string} date - 日期字符串 (YYYY-MM-DD)
   * @returns {Promise} - 返回统计数据
   */
  getStatisticsByDate(date) {
    return api.get(`/statistics/${date}`)
  }
}

export default api
