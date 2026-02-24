// pages/index/index.js
const app = getApp()
const request = require('../../utils/request.js')

Page({
  data: {
    totalAmount: '0.00',
    ledgerCount: 0,
    ledgerList: []
  },

  onShow() {
    this.loadData()
  },

  onPullDownRefresh() {
    this.loadData(() => {
      wx.stopPullDownRefresh()
    })
  },

  loadData(cb) {
    const userId = wx.getStorageSync('userId')
    const url = userId ? `/ledger/list?userId=${userId}` : '/ledger/list'
    
    request.get(url).then(data => {
      // 计算总金额
      let total = 0
      data.forEach(item => {
        total += item.totalAmount
      })

      // 处理列表显示
      const list = data.map(item => {
        let typeClass = 'type-other'
        let typeText = '他'
        if (item.type.includes('婚')) { typeClass = 'type-wedding'; typeText = '婚' }
        else if (item.type.includes('白') || item.type.includes('丧')) { typeClass = 'type-funeral'; typeText = '白' }
        else if (item.type.includes('满') || item.type.includes('周')) { typeClass = 'type-baby'; typeText = '满' }
        
        return {
          ...item,
          typeClass,
          typeText,
          // 格式化金额
          amount: item.totalAmount.toLocaleString('zh-CN', {minimumFractionDigits: 2})
        }
      })

      this.setData({
        ledgerList: list,
        ledgerCount: list.length,
        totalAmount: total.toLocaleString('zh-CN', {minimumFractionDigits: 2})
      })
      if (cb) cb()
    }).catch(err => {
      console.error('加载列表失败', err)
      if (cb) cb()
    })
  },

  goToDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/detail/detail?id=${id}`
    })
  },

  goToCreate() {
    wx.switchTab({
      url: '/pages/create/create'
    })
  }
})
