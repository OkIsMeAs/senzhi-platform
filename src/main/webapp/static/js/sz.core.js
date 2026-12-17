/**
 * 森知前端核心脚本：统一 AJAX 封装与上下文路径。
 * 模块：公共层　作者：M1　日期：2026-12-08
 * 规则：所有异步请求必须走 sz.ajax，禁止各页自写 XMLHttpRequest。
 */
var sz = {
    ctx: window.SZ_CTX || '',

    // Canvas 图表不继承页面文字颜色，统一设置图例、坐标轴和提示框的配色。
    chartTheme: {
        color: ['#80dcb7', '#efc883', '#80c4d6', '#e79a83', '#c3ed98'],
        textStyle: {color: '#d1ded8'},
        legend: {textStyle: {color: '#d1ded8'}},
        tooltip: {backgroundColor: '#1b2926', borderColor: '#48625a', textStyle: {color: '#f2f7f4'}},
        categoryAxis: {axisLine: {lineStyle: {color: '#48625a'}}, axisLabel: {color: '#a4b7af'}},
        valueAxis: {
            axisLine: {lineStyle: {color: '#48625a'}}, axisLabel: {color: '#a4b7af'},
            splitLine: {lineStyle: {color: '#31443e'}}
        }
    },

    /**
     * 统一请求：自动带 X-Requested-With，统一处理业务码与登录失效。
     * options: {url, type, data, success(data, res), error(res)}
     */
    ajax: function (options) {
        var opts = options || {};
        layui.jquery.ajax({
            url: opts.url,
            type: opts.type || 'post',
            data: opts.data || {},
            dataType: 'json',
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            success: function (res) {
                if (res && res.code === 0) {
                    if (opts.success) {
                        opts.success(res.data, res);
                    }
                } else {
                    if (!opts.silent) {
                        layui.layer.msg((res && res.msg) || '操作失败');
                    }
                    if (opts.error) {
                        opts.error(res);
                    }
                }
            },
            error: function (xhr) {
                if (xhr.status === 401) {
                    layui.layer.msg('登录已失效，请重新登录');
                    setTimeout(function () {
                        location.href = sz.ctx + '/sys/auth/login';
                    }, 800);
                    return;
                }
                layui.layer.msg('请求失败：' + (xhr.status || '网络错误'));
            }
        });
    },

    /** 表格数据适配：把统一分页结构转成 layui table 需要的结构。 */
    tableData: function (res) {
        return {
            code: res.code,
            msg: res.msg,
            count: res.data ? res.data.total : 0,
            data: res.data ? res.data.list : []
        };
    }
};
