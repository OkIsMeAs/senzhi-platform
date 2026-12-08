<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%-- 作业区绘制页（P6 field.area）。合并时接入 P1 公共头部/侧栏/页脚。 --%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <title>作业区管理 - 森知平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/lib/layui/css/layui.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/lib/leaflet/leaflet.css">
    <script>window.SZ_CTX = '${pageContext.request.contextPath}';</script>
    <style>
        .field-map {height: 380px; border: 1px solid #e6e6e6; border-radius: 4px;}
        .field-map-tools {margin: 8px 0;}
        .field-hint {color: #999; font-size: 12px; margin-top: 6px;}
    </style>
</head>
<body style="padding:16px;">
<div class="layui-card">
    <div class="layui-card-body">
        <form class="layui-form" lay-filter="filterForm" onsubmit="return false;">
            <div class="layui-inline"><input id="kw" placeholder="作业区名称" class="layui-input" style="width:180px;"></div>
            <div class="layui-inline">
                <select id="shapeSel" style="width:130px;">
                    <option value="">全部形状</option>
                    <option value="RECTANGLE">矩形</option>
                    <option value="CIRCLE">圆形</option>
                    <option value="POLYGON">多边形</option>
                </select>
            </div>
            <div class="layui-inline">
                <select id="statusSel" style="width:130px;">
                    <option value="">全部状态</option>
                    <option value="DRAFT">草稿</option>
                    <option value="ACTIVE">启用</option>
                    <option value="DISABLED">停用</option>
                </select>
            </div>
            <button class="layui-btn" id="btnSearch">查询</button>
            <button class="layui-btn layui-btn-primary" id="btnReset">重置</button>
            <button class="layui-btn layui-btn-normal" id="btnAdd">新增作业区</button>
            <button class="layui-btn layui-btn-danger layui-btn-disabled" id="btnBatchDel">批量删除</button>
            <span class="layui-inline field-hint" id="selCount">未选择</span>
        </form>
        <table id="areaTable" lay-filter="areaTable"></table>
    </div>
</div>

<script src="${pageContext.request.contextPath}/static/lib/layui/layui.js"></script>
<script src="${pageContext.request.contextPath}/static/lib/leaflet/leaflet.js"></script>
<script src="${pageContext.request.contextPath}/static/js/field/field-core.js"></script>
<script src="${pageContext.request.contextPath}/static/js/field/geo-map.js"></script>
<script src="${pageContext.request.contextPath}/static/js/field/geo-location.js"></script>
<script>
layui.use(['table', 'layer', 'form'], function () {
    var table = layui.table, layer = layui.layer, $ = layui.jquery;
    var f = sz.field;

    table.render({
        elem: '#areaTable', url: f.ctx + '/field/area/page', page: true, limit: 10, id: 'areaTable',
        headers: {'X-Requested-With': 'XMLHttpRequest'},
        parseData: function (res) {
            return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : []};
        },
        cols: [[
            {type: 'checkbox'},
            {field: 'id', title: 'ID', width: 70},
            {field: 'name', title: '作业区', minWidth: 160},
            {title: '形状', width: 90, templet: function (d) { return f.label(f.dict.areaType, d.areaType); }},
            {title: '中心坐标', width: 190, templet: function (d) {
                return d.centerLng + ', ' + d.centerLat;
            }},
            {field: 'zoneCount', title: '分区数', width: 80},
            {field: 'taskCount', title: '任务数', width: 80},
            {title: '状态', width: 90, templet: function (d) {
                var cls = d.status === 'ACTIVE' ? 'layui-btn-xs layui-btn-normal' : 'layui-btn-xs';
                return '<span class="layui-btn ' + cls + '">' + f.label(f.dict.areaStatus, d.status) + '</span>';
            }},
            {title: '操作', width: 260, templet: function () {
                return '<a class="layui-btn layui-btn-xs" lay-event="edit">编辑</a>'
                    + '<a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="toggle">启停</a>'
                    + '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>';
            }}
        ]]
    });

    function reload() {
        table.reload('areaTable', {where: {
            keyword: $('#kw').val(), shapeType: $('#shapeSel').val(), status: $('#statusSel').val(), pageNum: 1
        }});
    }
    $('#btnSearch').on('click', reload);
    $('#btnReset').on('click', function () {
        $('#kw').val(''); $('#shapeSel').val(''); $('#statusSel').val(''); reload();
    });

    // ===== 绘制/编辑弹窗 =====
    function openDraw(row) {
        row = row || {};
        var isCircle = row.areaType === 'CIRCLE';
        var html = '<div class="layui-form" style="padding:16px;">'
            + '<div class="layui-form-item"><label class="layui-form-label">名称</label>'
            + '<div class="layui-input-block"><input id="fName" value="' + f.escapeHtml(row.name || '') + '" class="layui-input"></div></div>'
            + '<div class="layui-form-item"><label class="layui-form-label">形状</label>'
            + '<div class="layui-input-block"><select id="fType" lay-filter="fType">'
            + '<option value="RECTANGLE"' + (row.areaType === 'RECTANGLE' ? ' selected' : '') + '>矩形</option>'
            + '<option value="CIRCLE"' + (isCircle ? ' selected' : '') + '>圆形</option>'
            + '<option value="POLYGON"' + (row.areaType === 'POLYGON' ? ' selected' : '') + '>多边形</option>'
            + '</select></div></div>'
            + '<div class="layui-form-item"><label class="layui-form-label">说明</label>'
            + '<div class="layui-input-block"><input id="fDesc" value="' + f.escapeHtml(row.description || '') + '" class="layui-input"></div></div>'
            + '<div class="layui-form-item"><label class="layui-form-label">边界</label>'
            + '<div class="layui-input-block">'
            + '<div class="field-map-tools">'
            + '<button type="button" class="layui-btn layui-btn-xs layui-btn-primary" data-mode="RECTANGLE">画矩形</button>'
            + '<button type="button" class="layui-btn layui-btn-xs layui-btn-primary" data-mode="CIRCLE">画圆形</button>'
            + '<button type="button" class="layui-btn layui-btn-xs layui-btn-primary" data-mode="POLYGON">画多边形</button>'
            + '<button type="button" class="layui-btn layui-btn-xs" id="btnUndo">撤销顶点</button>'
            + '<button type="button" class="layui-btn layui-btn-xs" id="btnFinishPoly">完成多边形</button>'
            + '<button type="button" class="layui-btn layui-btn-xs layui-btn-primary" id="btnLocate">定位</button>'
            + '<button type="button" class="layui-btn layui-btn-xs layui-btn-warm" id="btnClear">清空</button>'
            + '</div>'
            + '<div id="drawMap" class="field-map"></div>'
            + '<div class="field-hint">矩形：点击两个对角点；圆形：点击圆心后拖动再点击确定半径；'
            + '多边形：连续点击顶点，双击或按钮完成。顶点可拖拽，右键顶点可删除。</div>'
            + '<input type="hidden" id="fBoundary">'
            + '<input type="hidden" id="fCenterLng"><input type="hidden" id="fCenterLat">'
            + '</div></div></div>';

        layer.open({
            type: 1, title: row.id ? '编辑作业区' : '新增作业区', area: ['860px', '660px'], content: html,
            success: function (layero) {
                var $map = layero.find('#drawMap');
                var geo = sz.field.geoMap.init('drawMap', {});
                var areaType = function () { return layero.find('#fType').val(); };
                var syncHidden = function () {
                    layero.find('#fBoundary').val(geo.getBoundary(areaType()));
                    var c = geo.getCenter();
                    if (c) {
                        layero.find('#fCenterLng').val(c[0]);
                        layero.find('#fCenterLat').val(c[1]);
                    }
                };
                geo.onChange(syncHidden);
                geo.onDone(function () {
                    syncHidden();
                    layui.form.render('select');
                });
                layero.find('[data-mode]').on('click', function () {
                    var mode = $(this).data('mode');
                    geo.setMode(mode.toLowerCase());
                    layero.find('#fType').val(mode);
                    layui.form.render('select');
                });
                layero.find('#btnUndo').on('click', function () { geo.removeLastVertex(); });
                layero.find('#btnFinishPoly').on('click', function () { geo.finishPolygon(); });
                layero.find('#btnClear').on('click', function () {
                    geo.clearDraw(); syncHidden();
                });
                layero.find('#btnLocate').on('click', function () {
                    sz.field.geoLocation.locate(function (pos) {
                        geo.map.setView([pos.lat, pos.lng], 15);
                    }, function (msg) { layer.msg(msg); });
                });
                if (row.id) {
                    geo.loadBoundary(row.boundaryJson, row.areaType);
                    geo.fitBoundary(row.boundaryJson, row.areaType);
                    syncHidden();
                }
                // 圆形需要圆心回填
                layero.find('#fType').on('change', function () { geo.clearDraw(); syncHidden(); });
            },
            btn: ['保存', '取消'],
            yes: function (index, layero) {
                var boundary = layero.find('#fBoundary').val();
                var type = layero.find('#fType').val();
                if (!boundary || boundary === '[]' || boundary === '{"type":"circle","radius":0}') {
                    layer.msg('请先在地图上绘制边界'); return;
                }
                if (type === 'CIRCLE' && !layero.find('#fCenterLng').val()) {
                    layer.msg('请先绘制圆形（点击圆心并拖动半径）'); return;
                }
                f.req({
                    url: '/field/area/save',
                    data: {
                        id: row.id || '',
                        name: layero.find('#fName').val(),
                        areaType: type,
                        boundaryJson: boundary,
                        centerLng: layero.find('#fCenterLng').val(),
                        centerLat: layero.find('#fCenterLat').val(),
                        description: layero.find('#fDesc').val()
                    },
                    success: function () {
                        layer.msg('保存成功'); layer.close(index); reload();
                    }
                });
            }
        });
    }

    $('#btnAdd').on('click', function () { openDraw(null); });

    // 批量删除
    table.on('checkbox(areaTable)', function () {
        var checked = table.checkStatus('areaTable').data;
        $('#selCount').text('已选 ' + checked.length + ' 项');
        var btn = $('#btnBatchDel');
        if (checked.length > 0) { btn.removeClass('layui-btn-disabled'); } else { btn.addClass('layui-btn-disabled'); }
    });
    $('#btnBatchDel').on('click', function () {
        var checked = table.checkStatus('areaTable').data;
        if (!checked.length) { layer.msg('请先勾选要删除的作业区'); return; }
        var ids = checked.map(function (d) { return d.id; });
        layer.confirm('确定删除选中的 ' + ids.length + ' 个作业区？存在分区或任务历史的将删除失败。', function (index) {
            f.req({
                url: '/field/area/batchRemove',
                data: {ids: ids.join(',')},
                success: function (data) {
                    layer.close(index);
                    var msg = '删除成功 ' + data.successCount + ' 项';
                    if (data.failCount > 0) {
                        var reasons = data.failList.map(function (it) { return 'ID ' + it.id + '：' + it.reason; });
                        layer.alert(msg + '；失败 ' + data.failCount + ' 项：<br>' + f.escapeHtml(reasons.join('<br>')));
                    } else {
                        layer.msg(msg);
                    }
                    reload();
                }
            });
        });
    });

    table.on('tool(areaTable)', function (obj) {
        var id = obj.data.id;
        if (obj.event === 'edit') {
            f.req({url: '/field/area/detail', type: 'get', data: {id: id},
                success: function (detail) { openDraw(detail); }});
        }
        if (obj.event === 'toggle') {
            var next = obj.data.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE';
            f.req({url: '/field/area/updateStatus', data: {id: id, status: next},
                success: function () { layer.msg('已' + f.label(f.dict.areaStatus, next)); reload(); }});
        }
        if (obj.event === 'del') {
            layer.confirm('确定删除该作业区？存在分区或任务历史将无法删除。', function (index) {
                f.req({url: '/field/area/remove', data: {id: id},
                    success: function () { layer.close(index); layer.msg('已删除'); reload(); }});
            });
        }
    });
});
</script>
</body>
</html>
