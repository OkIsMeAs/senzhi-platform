var api = require('../../utils/request');

Page({
  data: {
    list: [],
    loading: true
  },

  onLoad: function () {
    this.load();
  },

  load: function () {
    var that = this;
    that.setData({ loading: true });
    api.get('/api/notice/latest', { limit: 20 }).then(function (list) {
      that.setData({ list: list || [], loading: false });
    }).catch(function () {
      that.setData({ loading: false });
    });
  },

  openDetail: function (e) {
    wx.navigateTo({ url: '/pages/notice/detail?id=' + e.currentTarget.dataset.id });
  },

  onPullDownRefresh: function () {
    this.load();
    wx.stopPullDownRefresh();
  }
});