var api = require('../../utils/request');
var config = require('../../utils/config');
var app = getApp();

Page({
  data: {
    username: 'admin',
    password: '123456',
    loading: false,
    baseUrl: config.BASE_URL,
    accounts: [
      { username: 'admin', label: '系统管理员' },
      { username: 'manager', label: '单位管理员' },
      { username: 'expert', label: '专家' },
      { username: 'worker', label: '野外队员' },
      { username: 'user', label: '普通用户' }
    ]
  },

  onLoad: function () {
    // 登录页出现时清掉游客标记，避免"游客"和"登录"两种状态叠加
    app.exitGuest();
  },

  onUsername: function (e) {
    this.setData({ username: e.detail.value });
  },

  onPassword: function (e) {
    this.setData({ password: e.detail.value });
  },

  pickAccount: function (e) {
    this.setData({ username: e.currentTarget.dataset.username, password: '123456' });
  },

  onLogin: function () {
    var that = this;
    if (that.data.loading) {
      return;
    }
    if (!that.data.username || !that.data.password) {
      wx.showToast({ title: '请输入账号与口令', icon: 'none' });
      return;
    }
    that.setData({ loading: true });
    api.post('/api/auth/login', {
      username: that.data.username,
      password: that.data.password
    }).then(function (data) {
      wx.setStorageSync('senzhi_token', data.token);
      app.setUser(data.user);
      wx.switchTab({ url: '/pages/home/home' });
    }).catch(function () {
      // 错误提示已在 request 内统一处理
    }).then(function () {
      that.setData({ loading: false });
    });
  },

  /** 游客浏览：不登录直接进工作台，只能看物种档案与公告 */
  onGuest: function () {
    app.setGuest();
    wx.switchTab({ url: '/pages/home/home' });
  }
});