var api = require('../../utils/request');
var app = getApp();

Page({
  data: {
    user: null,
    displayName: '',
    roleText: '',
    guest: false,
    notices: []
  },

  onShow: function () {
    var user = app.getUser();
    if (!user && !app.isGuest()) {
      wx.reLaunch({ url: '/pages/login/login' });
      return;
    }
    if (user) {
      this.setData({
        user: user,
        guest: false,
        displayName: user.displayName,
        roleText: this.roleText(user.roleCodes || [])
      });
    } else {
      this.setData({
        user: null,
        guest: true,
        displayName: '游客',
        roleText: '未登录 · 仅可浏览公开内容'
      });
    }
    this.loadHome();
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

  loadHome: function () {
    var that = this;
    api.get('/api/kn/home', {}).then(function (data) {
      that.setData({ notices: (data.notices || []).slice(0, 3) });
    }).catch(function () {});
  },

  goLogin: function () {
    app.exitGuest();
    wx.reLaunch({ url: '/pages/login/login' });
  },

  goSpecies: function () {
    wx.switchTab({ url: '/pages/species/list' });
  },

  goTask: function () {
    if (!app.getUser()) {
      wx.showModal({
        title: '需要登录',
        content: '登录后可查看并处理分派给你的野外任务。',
        confirmText: '去登录',
        success: function (res) {
          if (res.confirm) {
            app.exitGuest();
            wx.reLaunch({ url: '/pages/login/login' });
          }
        }
      });
      return;
    }
    wx.navigateTo({ url: '/pages/task/list' });
  },

  goNotice: function () {
    wx.navigateTo({ url: '/pages/notice/list' });
  },

  openNotice: function (e) {
    wx.navigateTo({ url: '/pages/notice/detail?id=' + e.currentTarget.dataset.id });
  }
});