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

  /** 登录成功：写入身份，同时退出游客态 */
  setUser: function (user) {
    this.globalData.user = user;
    wx.setStorageSync('senzhi_user', user);
    wx.removeStorageSync('senzhi_guest');
  },

  clearUser: function () {
    this.globalData.user = null;
    wx.removeStorageSync('senzhi_user');
    wx.removeStorageSync('senzhi_token');
  },

  /**
   * 进入游客模式：不登录也能浏览首页、物种档案、公告。
   * 只清掉登录态，不写 senzhi_user，用 senzhi_guest 标记，避免与"登录失效"混淆。
   */
  setGuest: function () {
    this.globalData.user = null;
    wx.removeStorageSync('senzhi_user');
    wx.removeStorageSync('senzhi_token');
    wx.setStorageSync('senzhi_guest', 1);
  },

  isGuest: function () {
    return !this.getUser() && wx.getStorageSync('senzhi_guest') === 1;
  },

  /** 退出游客态，回登录页时调用 */
  exitGuest: function () {
    wx.removeStorageSync('senzhi_guest');
  },

  /** 浏览页准入：已登录或处于游客态都要放行，只有两者都不是才回登录页 */
  canBrowse: function () {
    return !!this.getUser() || this.isGuest();
  }
});