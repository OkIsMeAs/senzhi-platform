/**
 * 森知 field 模块公共脚本（P6）：统一请求封装与状态字典。
 * 命名空间 window.sz.field；请求走 jQuery，与 P1 的 common.js 约定保持一致（
 * 登录失效 401 跳登录页由 P1 拦截器/公共脚本处理，此处仅透传业务码）。
 */
window.sz = window.sz || {};
window.sz.field = window.sz.field || {};

sz.field = (function () {

    var ctx = window.SZ_CTX || '';

    /** 统一请求：自动带 X-Requested-With，业务码非 0 时提示并回调 error */
    function req(options) {
        var opts = options || {};
        var $ = window.jQuery || (window.layui && window.layui.jquery);
        $.ajax({
            url: opts.url.indexOf(ctx) === 0 ? opts.url : ctx + opts.url,
            type: opts.type || 'post',
            data: opts.data,
            contentType: opts.contentType,
            dataType: 'json',
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            success: function (res) {
                if (res && res.code === 0) {
                    if (opts.success) { opts.success(res.data, res); }
                } else {
                    if (window.layui && layui.layer) {
                        layui.layer.msg((res && res.msg) || '操作失败');
                    } else {
                        window.alert((res && res.msg) || '操作失败');
                    }
                    if (opts.error) { opts.error(res); }
                }
            },
            error: function (xhr) {
                if (xhr.status === 401) {
                    window.location.href = ctx + '/login';
                    return;
                }
                var msg = '请求失败：' + (xhr.status || '网络错误');
                if (window.layui && layui.layer) { layui.layer.msg(msg); } else { window.alert(msg); }
            }
        });
    }

    /** 状态/枚举显示字典 */
    var dict = {
        areaStatus: {DRAFT: '草稿', ACTIVE: '启用', DISABLED: '停用'},
        areaType: {RECTANGLE: '矩形', CIRCLE: '圆形', POLYGON: '多边形'},
        zoneStatus: {ACTIVE: '启用', DISABLED: '停用'},
        taskStatus: {
            DRAFT: '草稿', PUBLISHED: '已发布', RUNNING: '进行中',
            WAIT_CHECK: '待验收', COMPLETED: '已完成', CANCELLED: '已取消'
        },
        execMode: {GROUND: '地面走查', UAV: '无人机巡查'},
        siteType: {LINE: '样线', POINT: '样点'},
        granularity: {EXACT: '精确公开', ROUNDED: '模糊公开', HIDDEN: '不公开'}
    };

    function label(map, key) {
        return (map && map[key]) ? map[key] : (key || '');
    }

    /** HTML 转义：用户内容一律经此函数后再拼 HTML */
    function escapeHtml(text) {
        if (text === null || text === undefined) { return ''; }
        return String(text)
            .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
    }

    /** 时间戳格式化（毫秒值） */
    function fmtTime(ms) {
        if (!ms) { return ''; }
        var d = new Date(ms);
        var pad = function (n) { return n < 10 ? '0' + n : n; };
        return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate())
            + ' ' + pad(d.getHours()) + ':' + pad(d.getMinutes()) + ':' + pad(d.getSeconds());
    }

    return {
        ctx: ctx,
        req: req,
        dict: dict,
        label: label,
        escapeHtml: escapeHtml,
        fmtTime: fmtTime
    };
})();
