// 后端地址：电脑端的 Tomcat 上下文，端口 2026
// 真机预览必须用电脑的局域网 IP（不能用 localhost），且手机与电脑在同一 WiFi
// 查 IP：cmd 里执行 ipconfig，看 WLAN/以太网 的 IPv4 地址
var BASE_URL = 'http://192.168.34.217:2026/senzhi';

module.exports = {
  BASE_URL: BASE_URL
};