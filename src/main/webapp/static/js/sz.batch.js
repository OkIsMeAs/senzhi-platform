/**
 * 批量选择组件（公共层，M1 统一维护）
 *
 * 约定：批量接口统一用 POST，参数 ids 为主键的逗号分隔串，返回 Result；
 *       下载类动作用 GET 拼 ids，由浏览器直接取文件。
 *       各页不得自写复选框收集逻辑，一律调用本组件。
 *
 * 用法：
 *   sz.batch.bind({
 *       tableId: 'userTable',            // layui table 的 id（必填）
 *       filter: 'userTable',             // lay-filter，缺省同 tableId
 *       getId: function (d) { return d.id; },   // 缺省取 d.id
 *       bar: '#userTableBar',            // 按钮容器，缺省自动插到表格上方
 *       buttons: [
 *           {label: '批量启用', url: '/sys/user/batchStatus', extra: {status: 'ENABLED'}},
 *           {label: '批量禁用', url: '/sys/user/batchStatus', extra: {status: 'DISABLED'},
 *            danger: true, confirm: '确定禁用所选账号？'},
 *           {label: '导出所选', download: '/sys/log/export'}
 *       ],
 *       onDone: function () { ... }      // 批量成功后的回调，缺省重载表格
 *   });
 *
 * 返回值：{reset(), selected()}。翻页或重载后建议调用 reset()。
 */
window.sz = window.sz || {};

sz.batch = (function () {

    var picked = [];

    /** 只保留当前表格数据里仍然存在的 id，避免翻页后误操作上一页的记录。 */
    function currentIds(tableId, getId) {
        var cache = (layui.table && layui.table.cache && layui.table.cache[tableId]) || [];
        var valid = {};
        var i;
        for (i = 0; i < cache.length; i++) {
            valid[String(getId(cache[i]))] = 1;
        }
        var out = [];
        for (i = 0; i < picked.length; i++) {
            if (valid[picked[i]]) {
                out.push(picked[i]);
            }
        }
        return out;
    }

    function bind(opt) {
        var o = opt || {};
        var $ = layui.jquery;
        var layer = layui.layer;
        var table = layui.table;
        var tableId = o.tableId;
        var filter = o.filter || tableId;
        var getId = o.getId || function (d) { return d.id; };

        var barSel = o.bar || ('#' + tableId + 'Bar');
        var $bar = $(barSel);
        if (!$bar.length) {
            $bar = $('<div class="sz-toolbar" style="border-top:none;margin-bottom:8px"></div>')
                .attr('id', barSel.replace('#', ''));
            $('#' + tableId).before($bar);
        }
        var $tip = $('<span style="line-height:32px;color:var(--muted);margin-right:10px;font-size:13px">未选择</span>');
        $bar.prepend($tip);

        var $buttons = [];
        var buttons = o.buttons || [];
        var i;

        function refresh() {
            var ids = currentIds(tableId, getId);
            $tip.text(ids.length ? ('已选 ' + ids.length + ' 项') : '未选择');
            for (var k = 0; k < $buttons.length; k++) {
                $buttons[k].prop('disabled', ids.length === 0);
            }
        }

        function reset() {
            picked = [];
            refresh();
        }

        function doBatch(b) {
            var ids = currentIds(tableId, getId);
            if (!ids.length) {
                layer.msg('请先勾选记录');
                return;
            }
            if (b.download) {
                window.location.href = sz.ctx + b.download + '?ids=' + ids.join(',');
                return;
            }
            var data = {ids: ids.join(',')};
            if (b.extra) {
                for (var key in b.extra) {
                    if (Object.prototype.hasOwnProperty.call(b.extra, key)) {
                        data[key] = b.extra[key];
                    }
                }
            }
            sz.ajax({
                url: sz.ctx + b.url, data: data,
                success: function (d, res) {
                    layer.msg((res && res.msg) || '操作成功');
                    reset();
                    if (typeof o.onDone === 'function') {
                        o.onDone();
                    } else {
                        table.reload(tableId);
                    }
                }
            });
        }

        for (i = 0; i < buttons.length; i++) {
            (function (b) {
                var cls = 'layui-btn layui-btn-sm ' + (b.danger ? 'layui-btn-danger' : 'layui-btn-normal');
                var $btn = $('<button class="' + cls + '" style="margin-right:6px">' + (b.label || '批量操作') + '</button>');
                $btn.on('click', function () {
                    if (b.confirm) {
                        layer.confirm(b.confirm, function (idx) {
                            layer.close(idx);
                            doBatch(b);
                        });
                    } else {
                        doBatch(b);
                    }
                });
                $bar.append($btn);
                $buttons.push($btn);
            })(buttons[i]);
        }

        table.on('checkbox(' + filter + ')', function (obj) {
            var id = String(getId(obj.data));
            var pos = picked.indexOf(id);
            if (obj.checked) {
                if (pos < 0) {
                    picked.push(id);
                }
            } else if (pos >= 0) {
                picked.splice(pos, 1);
            }
            refresh();
        });

        refresh();
        return {
            reset: reset,
            selected: function () { return currentIds(tableId, getId); }
        };
    }

    return {bind: bind};
})();