App({
  globalData: {
    user: null
  },

  onLaunch: function () {
    var user = wx.getStorageSync('senzhi_user');
    if (user) {
      this.globalData.user = user;
    }
  },

  /** 从本地存储恢复登录身份，未登录返回 null */
  getUser: function () {
    if (!this.globalData.user) {
      this.globalData.user = wx.getStorageSync('senzhi_user') || null;
    }
    return this.globalData.user;
  },

  setUser: function (user) {
    this.globalData.user = user;
    wx.setStorageSync('senzhi_user', user);
  },

  clearUser: function () {
    this.globalData.user = null;
    wx.removeStorageSync('senzhi_user');
    wx.removeStorageSync('senzhi_token');
  }
});