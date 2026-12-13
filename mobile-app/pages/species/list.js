var api = require('../../utils/request');

Page({
  data: {
    keyword: '',
    list: [],
    pageNum: 1,
    pageSize: 10,
    total: 0,
    loading: false,
    finished: false
  },

  onShow: function () {
    if (this.data.list.length === 0) {
      this.reload();
    }
  },

  onKeyword: function (e) {
    this.setData({ keyword: e.detail.value });
  },

  onSearch: function () {
    this.reload();
  },

  reload: function () {
    this.setData({ pageNum: 1, finished: false, list: [], total: 0 });
    this.load();
  },

  load: function () {
    var that = this;
    if (that.data.loading || that.data.finished) {
      return;
    }
    that.setData({ loading: true });
    api.get('/api/kn/species/page', {
      keyword: that.data.keyword,
      pageNum: that.data.pageNum,
      pageSize: that.data.pageSize
    }).then(function (page) {
      var list = that.data.list.concat(page.list || []);
      that.setData({
        list: list,
        total: page.total,
        loading: false,
        finished: page.total === 0 || list.length >= page.total
      });
    }).catch(function () {
      that.setData({ loading: false });
    });
  },

  onReachBottom: function () {
    if (this.data.finished) {
      return;
    }
    this.setData({ pageNum: this.data.pageNum + 1 });
    this.load();
  },

  goDetail: function (e) {
    wx.navigateTo({ url: '/pages/species/detail?id=' + e.currentTarget.dataset.id });
  }
});