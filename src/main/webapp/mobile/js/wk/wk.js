/**
 * 移动端野外作业脚本：任务列表与现场执行。
 * 请求统一走 window.sz.ajax（M1 公共脚本），未接入时退化为本文件的同名实现。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
var wkMobile = (function () {
    var ctx = window.SZ_CTX || '';

    function ajax(options) {
        if (window.sz && window.sz.ajax) {
            window.sz.ajax(options);
            return;
        }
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
                if (options.error) {
                    options.error(res);
                }
            }
        };
        xhr.send(serialize(options.data || {}));
    }

    function serialize(data) {
        var parts = [];
        for (var key in data) {
            if (Object.prototype.hasOwnProperty.call(data, key)) {
                var value = data[key];
                if (Object.prototype.toString.call(value) === '[object Array]') {
                    for (var i = 0; i < value.length; i++) {
                        parts.push(encodeURIComponent(key) + '=' + encodeURIComponent(value[i]));
                    }
                } else if (value !== undefined && value !== null) {
                    parts.push(encodeURIComponent(key) + '=' + encodeURIComponent(value));
                }
            }
        }
        return parts.join('&');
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

    function query(name) {
        var match = new RegExp('[?&]' + name + '=([^&]*)').exec(location.search);
        return match ? decodeURIComponent(match[1]) : '';
    }

    function escapeHtml(text) {
        if (text === null || text === undefined) {
            return '';
        }
        return String(text).replace(/&/g, '&amp;').replace(/</g, '&lt;')
            .replace(/>/g, '&gt;').replace(/"/g, '&quot;');
    }

    /** 任务列表 */
    function renderTasks(list) {
        var box = document.getElementById('taskList');
        if (!list || !list.length) {
            box.innerHTML = '<div class="wk-empty">暂无任务</div>';
            return;
        }
        var html = '';
        list.forEach(function (task) {
            html += '<div class="wk-card"><h4>' + escapeHtml(task.taskName) + '</h4>'
                + '<div class="wk-row"><span>编号</span><b>' + escapeHtml(task.taskNo) + '</b></div>'
                + '<div class="wk-row"><span>状态</span><b><span class="wk-tag">'
                + escapeHtml(task.statusText) + '</span></b></div>'
                + '<div class="wk-row"><span>方式</span><b>' + escapeHtml(task.execTypeText) + '</b></div>'
                + '<div class="wk-row"><span>点位</span><b>' + (task.pointDone || 0) + ' / '
                + (task.pointTotal || 0) + '</b></div>'
                + '<div class="wk-row"><span>计划开始</span><b>' + escapeHtml(task.startTime) + '</b></div>'
                + '<button class="wk-btn" data-id="' + task.id + '" data-status="' + escapeHtml(task.status)
                + '" onclick="wkMobile.openTask(this)">进入执行</button></div>';
        });
        box.innerHTML = html;
    }

    function loadTasks() {
        ajax({
            url: ctx + '/wk/task/mine', type: 'get',
            success: function (list) { renderTasks(list); }
        });
    }

    function openTask(button) {
        var id = button.getAttribute('data-id');
        var status = button.getAttribute('data-status');
        if (status === 'PENDING_ACCEPT') {
            ajax({
                url: ctx + '/wk/task/accept', data: {id: id},
                success: function () { msg('已接收任务'); loadTasks(); }
            });
            return;
        }
        if (status === 'WAIT_START') {
            ajax({
                url: ctx + '/wk/task/start', data: {id: id},
                success: function () { msg('任务已开始'); loadTasks(); }
            });
            return;
        }
        location.href = ctx + '/mobile/wk/exec.html?taskId=' + id;
    }

    /** 现场执行页 */
    function loadExec() {
        var taskId = query('taskId');
        if (!taskId) {
            msg('缺少任务主键');
            return;
        }
        ajax({
            url: ctx + '/wk/task/detail', type: 'get', data: {id: taskId},
            success: function (task) {
                document.getElementById('taskTitle').textContent = task.taskNo + ' ' + task.taskName;
                document.getElementById('taskMeta').textContent = '状态：' + task.statusText
                    + '　点位：' + (task.pointDone || 0) + ' / ' + (task.pointTotal || 0);
            }
        });
        ajax({
            url: ctx + '/wk/point/list', type: 'get', data: {taskId: taskId},
            success: function (points) {
                var select = document.getElementById('pointId');
                select.innerHTML = '';
                (points || []).forEach(function (p) {
                    var option = document.createElement('option');
                    option.value = p.id;
                    option.textContent = p.pointNo + '（' + (p.statusText || p.status) + '，半径 ' + p.radiusM + ' 米）';
                    option.setAttribute('data-radius', p.radiusM);
                    option.setAttribute('data-lon', p.longitude);
                    option.setAttribute('data-lat', p.latitude);
                    select.appendChild(option);
                });
            }
        });
    }

    /** 取点：优先用 M8 的 geo-location.js，未接入时退回浏览器定位 */
    function locate() {
        var ok = function (lon, lat, accuracy) {
            document.getElementById('longitude').value = Number(lon).toFixed(6);
            document.getElementById('latitude').value = Number(lat).toFixed(6);
            document.getElementById('deviceInfo').value = '浏览器定位，精度约 ' + Math.round(accuracy || 0) + ' 米';
            msg('取点成功');
        };
        if (window.GeoLocation && window.GeoLocation.current) {
            window.GeoLocation.current(function (pos) {
                ok(pos.longitude, pos.latitude, pos.accuracy);
            });
            return;
        }
        if (!navigator.geolocation) {
            msg('当前设备不支持定位');
            return;
        }
        navigator.geolocation.getCurrentPosition(function (position) {
            ok(position.coords.longitude, position.coords.latitude, position.coords.accuracy);
        }, function () {
            msg('定位失败，请检查定位权限');
        }, {enableHighAccuracy: true, timeout: 10000});
    }

    function submitRecord() {
        var taskId = query('taskId');
        var pointId = document.getElementById('pointId').value;
        var recordType = document.getElementById('recordType').value;
        var longitude = document.getElementById('longitude').value;
        var latitude = document.getElementById('latitude').value;
        var photoCount = document.getElementById('photoCount').value;
        var manualReason = document.getElementById('manualReason').value;
        var deviceInfo = document.getElementById('deviceInfo').value;
        if (!pointId || !longitude || !latitude) {
            msg('请先选择计划点并取点');
            return;
        }
        ajax({
            url: ctx + '/wk/record/record',
            data: {
                taskId: taskId, pointId: pointId, recordType: recordType,
                longitude: longitude, latitude: latitude, photoCount: photoCount,
                manualReason: manualReason, deviceInfo: deviceInfo
            },
            success: function () {
                msg('现场记录已提交');
                loadExec();
            }
        });
    }

    function toggleManual() {
        var type = document.getElementById('recordType').value;
        document.getElementById('manualBox').style.display = type === 'MANUAL' ? 'block' : 'none';
    }

    return {
        ajax: ajax, msg: msg, query: query, escapeHtml: escapeHtml,
        loadTasks: loadTasks, openTask: openTask,
        loadExec: loadExec, locate: locate, submitRecord: submitRecord, toggleManual: toggleManual
    };
})();
