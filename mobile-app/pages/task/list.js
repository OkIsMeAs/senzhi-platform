var api = require('../../utils/request');
var app = getApp();

Page({
  data: {
    list: [],
    loading: true,
    user: null
  },

  onShow: function () {
    var user = app.getUser();
    if (!user) {
      wx.reLaunch({ url: '/pages/login/login' });
      return;
    }
    this.setData({ user: user });
    this.load();
  },

  load: function () {
    var that = this;
    that.setData({ loading: true });
    api.get('/api/wk/task/mine', { limit: 50 }).then(function (list) {
      that.setData({ list: list || [], loading: false });
    }).catch(function () {
      that.setData({ loading: false });
    });
  },

  act: function (e, action, tip) {
    var that = this;
    var id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '操作确认',
      content: '确认' + tip + '？',
      success: function (res) {
        if (!res.confirm) {
          return;
        }
        api.post('/api/wk/task/' + action, { id: id }).then(function () {
          wx.showToast({ title: tip + '成功', icon: 'success' });
          that.load();
        }).catch(function () {});
      }
    });
  },

  onAccept: function (e) {
    this.act(e, 'accept', '接收');
  },

  onReject: function (e) {
    this.act(e, 'reject', '拒收');
  },

  onStart: function (e) {
    this.act(e, 'start', '开始作业');
  },

  onSubmit: function (e) {
    this.act(e, 'submit', '提交验收');
  },

  showDetail: function (e) {
    var id = e.currentTarget.dataset.id;
    var list = this.data.list;
    for (var i = 0; i < list.length; i++) {
      if (String(list[i].id) === String(id)) {
        var t = list[i];
        wx.showModal({
          title: t.taskName,
          content: '编号：' + (t.taskNo || '-')
            + '\n状态：' + (t.statusText || '-')
            + '\n作业区：' + (t.workareaName || '-')
            + '\n计划点：' + (t.pointDone || 0) + ' / ' + (t.pointTotal || 0)
            + '\n开始：' + (t.startTime || '-')
            + '\n截止：' + (t.endTime || '-'),
          showCancel: false
        });
        return;
      }
    }
  }
});