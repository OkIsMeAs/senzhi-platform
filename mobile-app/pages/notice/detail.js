var api = require('../../utils/request');

Page({
  data: {
    id: null,
    detail: null,
    loading: true
  },

  onLoad: function (options) {
    var that = this;
    that.setData({ id: options.id });
    api.get('/api/notice/detail', { id: options.id }).then(function (data) {
      that.setData({ detail: data, loading: false });
    }).catch(function () {
      that.setData({ detail: null, loading: false });
    });
  }
});