var api = require('../../utils/request');
var config = require('../../utils/config');
var app = getApp();

Page({
  data: {
    user: null,
    roleText: '',
    guest: false,
    baseUrl: config.BASE_URL
  },

  onShow: function () {
    var user = app.getUser();
    if (!user && !app.isGuest()) {
      wx.reLaunch({ url: '/pages/login/login' });
      return;
    }
    if (user) {
      this.setData({ user: user, guest: false, roleText: this.roleText(user.roleCodes || []) });
    } else {
      this.setData({ user: null, guest: true, roleText: '' });
    }
  },

  roleText: function (roles) {
    var map = {
      ROLE_SUPER_ADMIN: '超级管理员',
      ROLE_ADMIN: '系统管理员',
      ROLE_ORG_MANAGER: '单位管理员',
      ROLE_EXPERT: '专家',
      ROLE_WORKER: '野外队员',
      ROLE_USER: '普通用户'
    };
    var list = [];
    for (var i = 0; i < roles.length; i++) {
      if (map[roles[i]]) {
        list.push(map[roles[i]]);
      }
    }
    return list.join(' / ') || '普通用户';
  },

  onLogin: function () {
    app.exitGuest();
    wx.reLaunch({ url: '/pages/login/login' });
  },

  onRefreshMe: function () {
    var that = this;
    api.get('/api/auth/me', {}).then(function (user) {
      app.setUser(user);
      that.setData({ user: user, roleText: that.roleText(user.roleCodes || []) });
      wx.showToast({ title: '身份已刷新', icon: 'success' });
    }).catch(function () {});
  },

  onLogout: function () {
    var that = this;
    wx.showModal({
      title: '退出登录',
      content: '确认退出当前账号？',
      success: function (res) {
        if (!res.confirm) {
          return;
        }
        api.post('/api/auth/logout', {}).catch(function () {}).then(function () {
          app.clearUser();
          wx.reLaunch({ url: '/pages/login/login' });
        });
      }
    });
  }
});