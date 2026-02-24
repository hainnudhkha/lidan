// pages/create/create.js
const request = require('../../utils/request.js')
const util = require('../../utils/util.js')

Page({
  data: {
    title: '',
    date: '2026-05-01',
    types: ['婚礼', '白事', '满月', '乔迁', '寿宴', '升学', '其他'],
    typeIndex: 0,
    remark: ''
  },

  onLoad() {
    // 设置默认日期为今天
    const today = new Date()
    const year = today.getFullYear()
    const month = (today.getMonth() + 1).toString().padStart(2, '0')
    const day = today.getDate().toString().padStart(2, '0')
    this.setData({
      date: `${year}-${month}-${day}`
    })
  },

  onTitleInput(e) {
    this.setData({ title: e.detail.value })
  },

  onDateChange(e) {
    this.setData({ date: e.detail.value })
  },

  onTypeChange(e) {
    this.setData({ typeIndex: e.detail.value })
  },

  onRemarkInput(e) {
    this.setData({ remark: e.detail.value })
  },

  onSubmit() {
    if (!this.data.title) {
      wx.showToast({ title: '请输入礼单名称', icon: 'none' })
      return
    }

    const userId = wx.getStorageSync('userId')
    if (!userId) {
      wx.showToast({ title: '未登录，请稍后重试', icon: 'none' })
      // 尝试重新登录
      getApp().login()
      return
    }

    const postData = {
      userId: userId,
      title: this.data.title,
      eventDate: this.data.date,
      type: this.data.types[this.data.typeIndex],
      status: '0'
    }

    request.post('/ledger/create', postData).then(res => {
      wx.showToast({ title: '创建成功' })
      setTimeout(() => {
        // 重置表单
        this.setData({
          title: '',
          remark: '',
          typeIndex: 0
        })
        // 创建成功后跳转到首页
        wx.switchTab({
          url: '/pages/index/index'
        })
      }, 1500)
    })
  }
})
