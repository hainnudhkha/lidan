App({
  onLaunch() {
    // 自动登录
    this.login()
  },
  
  login() {
    const that = this;
    wx.login({
      success: res => {
        if (res.code) {
          wx.request({
            url: `${this.globalData.baseUrl}/user/login`,
            method: 'POST',
            data: { code: res.code },
            success: (loginRes) => {
              if (loginRes.data.code === 200) {
                const userData = loginRes.data.data
                that.globalData.userInfo = userData.userInfo
                wx.setStorageSync('userId', userData.userId)
                console.log('登录成功', userData)
              }
            }
          })
        }
      }
    })
  },
  
  globalData: {
    userInfo: null,
    // 开发环境 (记得在详情-本地设置中勾选"不校验合法域名")
    baseUrl: 'http://localhost:8080/api', 
    // 生产环境 (上线时请切换为您的HTTPS域名)
    // baseUrl: 'https://your-domain.com/api'
  }
})
