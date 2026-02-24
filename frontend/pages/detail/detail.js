// pages/detail/detail.js
const request = require('../../utils/request.js')

Page({
  data: {
    ledgerId: null,
    ledger: {},
    records: [],
    allRecords: [] // 存储所有记录，用于搜索过滤
  },

  onLoad(options) {
    if (options.id) {
      this.setData({ ledgerId: options.id })
    }
  },

  onShow() {
    if (this.data.ledgerId) {
      this.loadDetail(this.data.ledgerId)
      this.loadRecords(this.data.ledgerId)
    }
  },

  loadDetail(id) {
    request.get(`/ledger/${id}`).then(data => {
      this.setData({
        ledger: {
          ...data,
          totalAmount: data.totalAmount.toLocaleString('zh-CN', {minimumFractionDigits: 2})
        }
      })
    })
  },
  
  onSearch(e) {
    const keyword = e.detail.value.trim()
    this.loadRecords(this.data.ledgerId, keyword)
  },
  
  loadRecords(ledgerId, keyword = '') {
    const url = keyword 
      ? `/record/list?ledgerId=${ledgerId}&keyword=${keyword}`
      : `/record/list?ledgerId=${ledgerId}`
      
    request.get(url).then(data => {
      const formattedList = data.map(item => ({
        ...item,
        amount: item.amount.toLocaleString('zh-CN', {minimumFractionDigits: 2})
      }))
      
      this.setData({
        records: formattedList,
        allRecords: formattedList // 仍然保存一份，虽然服务端搜索更准，但保留结构
      })
    })
  },

  onExport() {
    const app = getApp()
    const baseUrl = app.globalData.baseUrl
    
    wx.showLoading({ title: '导出中...' })
    
    wx.downloadFile({
      url: `${baseUrl}/export/ledger?ledgerId=${this.data.ledgerId}`,
      success: (res) => {
        wx.hideLoading()
        if (res.statusCode === 200) {
          const filePath = res.tempFilePath
          wx.openDocument({
            filePath: filePath,
            fileType: 'xlsx',
            showMenu: true,
            success: function () {
              console.log('打开文档成功')
            },
            fail: function(err) {
              console.error('打开文档失败', err)
              wx.showToast({ title: '无法打开文件', icon: 'none' })
            }
          })
        } else {
          wx.showToast({ title: '导出失败', icon: 'none' })
        }
      },
      fail: (err) => {
        wx.hideLoading()
        wx.showToast({ title: '下载失败', icon: 'none' })
        console.error(err)
      }
    })
  },

  onDeleteLedger() {
    wx.showModal({
      title: '确认删除',
      content: '删除后无法恢复，确定要删除吗？',
      success: (res) => {
        if (res.confirm) {
          request.get(`/ledger/delete?id=${this.data.ledgerId}`).then(() => {
            wx.showToast({ title: '删除成功' })
            setTimeout(() => {
              wx.switchTab({
                url: '/pages/index/index'
              })
            }, 1500)
          })
        }
      }
    })
  },

  onAddRecord() {
    wx.navigateTo({
      url: `/pages/record/record?ledgerId=${this.data.ledgerId}`
    })
  },

  onEditRecord(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/record/record?ledgerId=${this.data.ledgerId}&id=${id}`
    })
  }
})
