var api = require('../../utils/request');

Page({
  data: {
    id: null,
    detail: null,
    loading: true
  },

  onLoad: function (options) {
    var that = this;
    var id = options.id;
    that.setData({ id: id });
    api.get('/api/kn/species/detail', { id: id }).then(function (data) {
      that.setData({ detail: data, loading: false });
      wx.setNavigationBarTitle({ title: data.cnName || '物种详情' });
    }).catch(function () {
      that.setData({ loading: false });
    });
  }
});