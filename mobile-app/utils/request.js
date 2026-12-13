var config = require('./config');

/**
 * 统一请求封装：带 X-Token、统一错误提示、401 自动回登录页。
 * GET 用 query，POST 用 application/x-www-form-urlencoded（后端 @RequestParam 取值）。
 */
function request(options) {
  var token = wx.getStorageSync('senzhi_token') || '';
  return new Promise(function (resolve, reject) {
    wx.request({
      url: config.BASE_URL + options.url,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Accept': 'application/json',
        'Content-Type': 'application/x-www-form-urlencoded',
        'X-Token': token
      },
      success: function (res) {
        var body = res.data;
        // 令牌失效：清本地登录态，回登录页
        if (res.statusCode === 401 || (body && body.code === 10002)) {
          wx.removeStorageSync('senzhi_token');
          wx.removeStorageSync('senzhi_user');
          wx.reLaunch({ url: '/pages/login/login' });
          reject(body || { code: 10002, msg: '登录已失效' });
          return;
        }
        if (body && body.code === 0) {
          resolve(body.data);
          return;
        }
        wx.showToast({
          title: (body && body.msg) || '请求失败',
          icon: 'none',
          duration: 2000
        });
        reject(body || { code: -1, msg: '请求失败' });
      },
      fail: function (err) {
        wx.showToast({
          title: '网络不通，检查后端是否启动与 IP 是否正确',
          icon: 'none',
          duration: 2500
        });
        reject(err);
      }
    });
  });
}

module.exports = {
  request: request,
  get: function (url, data) {
    return request({ url: url, method: 'GET', data: data });
  },
  post: function (url, data) {
    return request({ url: url, method: 'POST', data: data });
  }
};