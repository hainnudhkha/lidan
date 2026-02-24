const app = getApp()

const request = (url, method = 'GET', data = {}) => {
  return new Promise((resolve, reject) => {
    // 确保 url 不重复拼接 baseUrl
    const fullUrl = url.startsWith('http') ? url : (app.globalData.baseUrl + url)
    
    wx.showLoading({ title: '加载中...', mask: true })
    
    wx.request({
      url: fullUrl,
      method: method,
      data: data,
      header: {
        'content-type': 'application/json' // 默认值
      },
      success(res) {
        wx.hideLoading()
        if (res.statusCode === 200) {
          const result = res.data
          if (result.code === 200) {
            resolve(result.data)
          } else {
            wx.showToast({
              title: result.message || '请求失败',
              icon: 'none'
            })
            reject(result)
          }
        } else {
          wx.showToast({
            title: '网络错误: ' + res.statusCode,
            icon: 'none'
          })
          reject(res)
        }
      },
      fail(err) {
        wx.hideLoading()
        wx.showToast({
          title: '网络连接失败',
          icon: 'none'
        })
        reject(err)
      }
    })
  })
}

module.exports = {
  get: (url, data) => request(url, 'GET', data),
  post: (url, data) => request(url, 'POST', data)
}
