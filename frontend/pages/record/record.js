// pages/record/record.js
const request = require('../../utils/request.js')

Page({
  data: {
    ledgerId: null,
    recordId: null,
    guestName: '',
    amount: '',
    capitalAmount: '',
    remark: ''
  },

  onLoad(options) {
    if (options.ledgerId) {
      this.setData({ ledgerId: options.ledgerId })
    }
    if (options.id) {
      this.setData({ recordId: options.id })
      this.loadRecord(options.id)
      wx.setNavigationBarTitle({ title: '编辑礼金' })
    }
  },

  loadRecord(id) {
    request.get(`/record/detail?id=${id}`).then(data => {
      this.setData({
        guestName: data.guestName,
        amount: data.amount,
        remark: data.remark,
        capitalAmount: this.convertCurrency(data.amount)
      })
    })
  },

  onNameInput(e) {
    this.setData({ guestName: e.detail.value })
  },

  onAmountInput(e) {
    const val = e.detail.value
    this.setData({
      amount: val,
      capitalAmount: this.convertCurrency(val)
    })
  },

  onRemarkInput(e) {
    this.setData({ remark: e.detail.value })
  },

  onSelectTag(e) {
    this.setData({ remark: e.currentTarget.dataset.tag })
  },

  convertCurrency(money) {
    if (!money || isNaN(money)) return ''
    const cnNums = ['零', '壹', '贰', '叁', '肆', '伍', '陆', '柒', '捌', '玖']
    const cnIntRadice = ['', '拾', '佰', '仟']
    const cnIntUnits = ['', '万', '亿', '兆']
    const cnDecUnits = ['角', '分', '毫', '厘']
    const cnInteger = '整', cnIntLast = '元'
    let integerNum, decimalNum, capitalStr = ''
    money = parseFloat(money)
    if (money >= 999999999999) return ''
    const parts = money.toString().split('.')
    if (parts.length > 1) { integerNum = parts[0]; decimalNum = parts[1].substr(0, 4) }
    else { integerNum = parts[0]; decimalNum = '' }
    if (parseInt(integerNum, 10) > 0) {
      let zeroCount = 0, IntLen = integerNum.length
      for (let i = 0; i < IntLen; i++) {
        const n = integerNum.substr(i, 1), p = IntLen - i - 1, q = p / 4, m = p % 4
        if (n == '0') zeroCount++
        else {
          if (zeroCount > 0) capitalStr += cnNums[0]
          zeroCount = 0; capitalStr += cnNums[parseInt(n)] + cnIntRadice[m]
        }
        if (m == 0 && zeroCount < 4) capitalStr += cnIntUnits[q]
      }
      capitalStr += cnIntLast
    }
    if (decimalNum !== '') {
      const decLen = decimalNum.length
      for (let i = 0; i < decLen; i++) {
        const n = decimalNum.substr(i, 1)
        if (n !== '0') capitalStr += cnNums[Number(n)] + cnDecUnits[i]
      }
    }
    if (capitalStr === '') capitalStr = cnNums[0] + cnIntLast + cnInteger
    else if (decimalNum === '') capitalStr += cnInteger
    return capitalStr
  },

  onSave() {
    if (!this.data.guestName || !this.data.amount) {
      wx.showToast({ title: '请填写完整', icon: 'none' })
      return
    }
    
    if (!this.data.ledgerId) {
      wx.showToast({ title: '参数错误: 缺少礼单ID', icon: 'none' })
      return
    }

    const data = {
      ledgerId: this.data.ledgerId,
      guestName: this.data.guestName,
      amount: parseFloat(this.data.amount),
      remark: this.data.remark
    }

    if (this.data.recordId) {
      data.id = this.data.recordId
      request.post('/record/update', data).then(res => {
        wx.showToast({ title: '修改成功' })
        setTimeout(() => {
          wx.navigateBack()
        }, 1500)
      })
    } else {
      request.post('/record/add', data).then(res => {
        wx.showToast({ title: '记账成功' })
        // 清空表单
        this.setData({
          guestName: '',
          amount: '',
          capitalAmount: '',
          remark: ''
        })
      })
    }
  },

  onDelete() {
    if (!this.data.recordId) return
    
    wx.showModal({
      title: '确认删除',
      content: '确定要删除这条记录吗？',
      success: (res) => {
        if (res.confirm) {
          request.get(`/record/delete?id=${this.data.recordId}`).then(() => {
            wx.showToast({ title: '删除成功' })
            setTimeout(() => {
              wx.navigateBack()
            }, 1500)
          })
        }
      }
    })
  }
        capitalAmount: '',
        remark: ''
      })
      
      // 可选：返回上一页
      // wx.navigateBack()
    })
  },
  
  onCancel() {
    wx.navigateBack()
  }
})
