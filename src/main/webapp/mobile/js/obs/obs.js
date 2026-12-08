/**
 * 移动端观察记录脚本：列表与新增。
 * 模块：obs　作者：M9　日期：2026-12-08
 */
var obsMobile = (function () {
    var ctx = window.SZ_CTX || '';

    function request(options) {
        var xhr = new XMLHttpRequest();
        xhr.open((options.type || 'post').toUpperCase(), options.url, true);
        xhr.setRequestHeader('X-Requested-With', 'XMLHttpRequest');
        xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded;charset=UTF-8');
        xhr.onreadystatechange = function () {
            if (xhr.readyState !== 4) {
                return;
            }
            if (xhr.status === 401) {
                location.href = ctx + '/sys/auth/login';
                return;
            }
            var res;
            try {
                res = JSON.parse(xhr.responseText);
            } catch (e) {
                msg('请求失败');
                return;
            }
            if (res.code === 0) {
                if (options.success) {
                    options.success(res.data, res);
                }
            } else {
                msg(res.msg || '操作失败');
            }
        };
        var parts = [];
        var data = options.data || {};
        for (var key in data) {
            if (Object.prototype.hasOwnProperty.call(data, key) && data[key] !== null && data[key] !== undefined) {
                parts.push(encodeURIComponent(key) + '=' + encodeURIComponent(data[key]));
            }
        }
        xhr.send(parts.join('&'));
    }

    function msg(text) {
        var box = document.getElementById('wkMsg');
        if (!box) {
            alert(text);
            return;
        }
        box.textContent = text;
        box.style.display = 'block';
        setTimeout(function () {
            box.style.display = 'none';
        }, 1800);
    }

    function escapeHtml(text) {
        if (text === null || text === undefined) {
            return '';
        }
        return String(text).replace(/&/g, '&amp;').replace(/</g, '&lt;')
            .replace(/>/g, '&gt;').replace(/"/g, '&quot;');
    }

    function loadList() {
        request({
            url: ctx + '/obs/observation/page', type: 'get', data: {pageNum: 1, pageSize: 20},
            success: function (page) {
                var box = document.getElementById('obsList');
                var list = page && page.list ? page.list : [];
                if (!list.length) {
                    box.innerHTML = '<div class="wk-empty">暂无观察记录</div>';
                    return;
                }
                var html = '';
                list.forEach(function (item) {
                    html += '<div class="wk-card"><h4>' + escapeHtml(item.obsNo) + '</h4>'
                        + '<div class="wk-row"><span>物种</span><b>'
                        + escapeHtml(item.speciesCnName || item.speciesName || '待鉴定') + '</b></div>'
                        + '<div class="wk-row"><span>观察时间</span><b>' + escapeHtml(item.observeTime) + '</b></div>'
                        + '<div class="wk-row"><span>坐标</span><b>' + item.longitude + ', ' + item.latitude + '</b></div>'
                        + '<div class="wk-row"><span>数量</span><b>' + item.quantity + '</b></div>'
                        + '<div class="wk-row"><span>状态</span><b><span class="wk-tag">'
                        + escapeHtml(item.statusText) + '</span></b></div></div>';
                });
                box.innerHTML = html;
            }
        });
    }

    function save() {
        var observeTime = document.getElementById('observeTime').value;
        var longitude = document.getElementById('longitude').value;
        var latitude = document.getElementById('latitude').value;
        if (!observeTime || !longitude || !latitude) {
            msg('观察时间与坐标必填');
            return;
        }
        request({
            url: ctx + '/obs/observation/save',
            data: {
                observeTime: observeTime, longitude: longitude, latitude: latitude,
                speciesName: document.getElementById('speciesName').value,
                quantity: document.getElementById('quantity').value,
                habitat: document.getElementById('habitat').value,
                remark: document.getElementById('remark').value
            },
            success: function () {
                msg('已保存草稿');
                loadList();
            }
        });
    }

    function locate() {
        if (!navigator.geolocation) {
            msg('当前设备不支持定位');
            return;
        }
        navigator.geolocation.getCurrentPosition(function (position) {
            document.getElementById('longitude').value = position.coords.longitude.toFixed(6);
            document.getElementById('latitude').value = position.coords.latitude.toFixed(6);
            msg('取点成功');
        }, function () {
            msg('定位失败，请检查权限');
        }, {enableHighAccuracy: true, timeout: 10000});
    }

    return {loadList: loadList, save: save, locate: locate, msg: msg};
})();
