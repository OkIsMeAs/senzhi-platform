var api = require('../../utils/request');
var app = getApp();

Page({
  data: {
    user: null,
    roleText: '',
    notices: []
  },

  onShow: function () {
    var user = app.getUser();
    if (!user) {
      wx.reLaunch({ url: '/pages/login/login' });
      return;
    }
    this.setData({ user: user, roleText: this.roleText(user.roleCodes || []) });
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

  goSpecies: function () {
    wx.switchTab({ url: '/pages/species/list' });
  },

  goTask: function () {
    wx.navigateTo({ url: '/pages/task/list' });
  },

  goNotice: function () {
    wx.showToast({ title: '公告详情请在电脑端查看', icon: 'none' });
  }
});