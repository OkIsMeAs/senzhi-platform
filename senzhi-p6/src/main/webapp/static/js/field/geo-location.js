/**
 * 森知 地图公共组件：设备定位（P6 field.map 交付，全组复用）
 * 依赖浏览器 Geolocation API；命名空间 window.sz.field.geoLocation
 * 行为：超时 10 秒；精度超过 100 米仅提示不阻断；失败给出中文原因。
 */
window.sz = window.sz || {};
window.sz.field = window.sz.field || {};

sz.field.geoLocation = (function () {

    var TIMEOUT_MS = 10000;

    /**
     * 获取当前位置。
     * @param onOk    function({lng, lat, accuracyM})
     * @param onFail  function(message)  中文错误提示
     */
    function locate(onOk, onFail) {
        if (!navigator.geolocation) {
            if (onFail) { onFail('当前环境不支持定位，请手工输入坐标'); }
            return;
        }
        navigator.geolocation.getCurrentPosition(function (pos) {
            var lng = +pos.coords.longitude.toFixed(6);
            var lat = +pos.coords.latitude.toFixed(6);
            var accuracy = Math.round(pos.coords.accuracy || 0);
            if (onOk) { onOk({lng: lng, lat: lat, accuracyM: accuracy}); }
            if (accuracy > 100 && window.layui && layui.layer) {
                layui.layer.msg('定位精度较低（约 ' + accuracy + ' 米），请结合地图核对', {icon: 0});
            }
        }, function (err) {
            var msg = '定位失败，请手工输入坐标';
            if (err && err.code === 1) { msg = '未获得定位授权，请允许定位或手工输入坐标'; }
            if (err && err.code === 2) { msg = '暂时无法获取位置，请手工输入坐标'; }
            if (err && err.code === 3) { msg = '定位超时，请重试或手工输入坐标'; }
            if (onFail) { onFail(msg); }
        }, {
            enableHighAccuracy: true,
            timeout: TIMEOUT_MS,
            maximumAge: 30000
        });
    }

    return {locate: locate, TIMEOUT_MS: TIMEOUT_MS};
})();
