<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%-- 点位编辑页（P6 field.site）：样线/样点设计，仅草稿任务可编辑；整批保存 --%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <title>点位编辑 - 森知平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/lib/layui/css/layui.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/lib/leaflet/leaflet.css">
    <script>window.SZ_CTX = '${pageContext.request.contextPath}';</script>
    <style>
        .field-map {height: 340px; border: 1px solid #e6e6e6; border-radius: 4px;}
        .field-hint {color: #999; font-size: 12px; margin-top: 6px;}
    </style>
</head>
<body style="padding:16px;">
<div class="layui-card">
    <div class="layui-card-body">
        <form class="layui-form" onsubmit="return false;">
            <div class="layui-inline"><label class="layui-form-label" style="width:60px;">任务</label></div>
            <div class="layui-inline"><select id="taskSel" lay-filter="taskSel" style="width:280px;"></select></div>
            <button class="layui-btn layui-btn-normal" id="btnAddLine">新增样线</button>
            <button class="layui-btn" id="btnAddPoint">新增样点</button>
            <button class="layui-btn layui-btn-warm" id="btnSaveAll">保存全部点位</button>
            <span class="field-hint layui-inline" id="taskHint"></span>
        </form>
        <table id="siteTable" lay-filter="siteTable"></table>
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
    var draftTasks = [];
    var sites = [];          // 内存中的点位数组（样线在前）
    var currentTask = null;
    var urlTaskId = f.ctx && location.search.match(/taskId=(\d+)/);
    urlTaskId = urlTaskId ? urlTaskId[1] : null;

    f.req({url: '/field/task/page', type: 'get', data: {status: 'DRAFT', pageNum: 1, pageSize: 100},
        success: function (page) {
            draftTasks = (page && page.list) || [];
            var html = '<option value="">请选择草稿任务</option>';
            draftTasks.forEach(function (t) {
                html += '<option value="' + t.id + '">' + f.escapeHtml(t.areaName + (t.subareaName ? ' / ' + t.subareaName : ''))
                    + ' · ' + f.label(f.dict.execMode, t.execMode) + '</option>';
            });
            $('#taskSel').html(html);
            layui.form.render('select');
            if (urlTaskId) { $('#taskSel').val(urlTaskId); loadTask(urlTaskId); layui.form.render('select'); }
        }});

    function taskOf(id) {
        for (var i = 0; i < draftTasks.length; i++) {
            if (String(draftTasks[i].id) === String(id)) { return draftTasks[i]; }
        }
        return null;
    }

    function loadTask(taskId) {
        currentTask = taskOf(taskId);
        $('#taskHint').text(currentTask ? '作业区：' + currentTask.areaName : '');
        if (!currentTask) { sites = []; renderSites(); return; }
        f.req({url: '/field/site/list', type: 'get', data: {taskId: taskId}, success: function (list) {
            sites = normalize(list || []);
            renderSites();
        }});
    }

    layui.form.on('select(taskSel)', function (data) { loadTask(data.value); });

    /** 服务端结构 → 编辑结构：样线的 parentId 保持 0；样点的 parentId 转成样线在数组中的下标 */
    function normalize(list) {
        var lines = [], points = [];
        list.forEach(function (s) {
            if (s.type === 'LINE') { lines.push(s); } else { points.push(s); }
        });
        var result = lines.concat(points);
        result.forEach(function (s) {
            if (s.type === 'POINT') {
                var idx = -1;
                for (var i = 0; i < lines.length; i++) {
                    if (String(lines[i].id) === String(s.parentId)) { idx = i; break; }
                }
                s.parentId = idx;   // 样线下标
            } else {
                s.parentId = 0;
            }
        });
        return result;
    }

    function renderSites() {
        var rows = [];
        sites.forEach(function (s, idx) {
            rows.push({
                idx: idx,
                id: s.id,
                name: s.name,
                type: s.type,
                parentId: s.parentId,
                lng: s.lng, lat: s.lat,
                radius: s.radius,
                photoRequired: s.photoRequired,
                note: s.note,
                publicGranularity: s.publicGranularity
            });
        });
        table.reload('siteTable', {data: rows});
    }

    table.render({
        elem: '#siteTable', data: [], page: false, id: 'siteTable',
        cols: [[
            {title: '类型', width: 90, templet: function (d) {
                var cls = d.type === 'LINE' ? 'layui-btn-normal' : '';
                return '<span class="layui-btn layui-btn-xs ' + cls + '">' + f.label(f.dict.siteType, d.type) + '</span>';
            }},
            {field: 'name', title: '名称', minWidth: 120},
            {title: '所属样线', width: 120, templet: function (d) {
                if (d.type === 'LINE') { return '—'; }
                var parent = sites[d.parentId];
                return parent ? parent.name : '（未挂样线）';
            }},
            {title: '坐标', width: 200, templet: function (d) { return d.lng + ', ' + d.lat; }},
            {title: '到达半径', width: 100, templet: function (d) { return d.type === 'POINT' ? (d.radius + ' 米') : '—'; }},
            {title: '照片数', width: 80, templet: function (d) { return d.type === 'POINT' ? d.photoRequired : '—'; }},
            {title: '公开粒度', width: 100, templet: function (d) { return f.label(f.dict.granularity, d.publicGranularity); }},
            {title: '操作', width: 140, templet: function () {
                return '<a class="layui-btn layui-btn-xs" lay-event="edit">编辑</a>'
                    + '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">移除</a>';
            }}
        ]]
    });

    // ===== 编辑弹窗（含地图取点） =====
    function openForm(row, isLine, idx) {
        row = row || {};
        if (!currentTask) { layer.msg('请先选择草稿任务'); return; }
        var html = '<div class="layui-form" style="padding:16px;">'
            + '<div class="layui-form-item"><label class="layui-form-label">名称</label>'
            + '<div class="layui-input-block"><input id="fName" value="' + f.escapeHtml(row.name || '') + '" class="layui-input"></div></div>';
        if (!isLine) {
            html += '<div class="layui-form-item"><label class="layui-form-label">所属样线</label>'
                + '<div class="layui-input-block"><select id="fParent"></select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">到达半径</label>'
                + '<div class="layui-input-block"><input id="fRadius" value="' + (row.radius || 50) + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">照片数</label>'
                + '<div class="layui-input-block"><input id="fPhotos" value="' + (row.photoRequired !== undefined && row.photoRequired !== null ? row.photoRequired : 2) + '" class="layui-input"></div></div>';
        }
        html += '<div class="layui-form-item"><label class="layui-form-label">坐标</label>'
            + '<div class="layui-input-block">'
            + '<input id="fLng" value="' + (row.lng || '') + '" placeholder="经度" class="layui-input" style="width:30%;display:inline-block;">'
            + '<input id="fLat" value="' + (row.lat || '') + '" placeholder="纬度" class="layui-input" style="width:30%;display:inline-block;margin-left:2%;">'
            + '<button type="button" class="layui-btn layui-btn-xs" id="btnLocate">定位</button>'
            + '</div></div>'
            + '<div class="layui-form-item"><label class="layui-form-label">地图取点</label>'
            + '<div class="layui-input-block">'
            + '<button type="button" class="layui-btn layui-btn-xs layui-btn-primary" id="btnPick">点击地图取点</button>'
            + '<span class="field-hint">' + (isLine ? '样线取中心点坐标' : '样点取所在位置坐标') + '</span>'
            + '<div id="pickMap" class="field-map"></div></div></div>'
            + '<div class="layui-form-item"><label class="layui-form-label">公开粒度</label>'
            + '<div class="layui-input-block"><select id="fGran">'
            + '<option value="EXACT">精确公开</option><option value="ROUNDED" selected>模糊公开</option><option value="HIDDEN">不公开</option>'
            + '</select></div></div>'
            + '<div class="layui-form-item"><label class="layui-form-label">备注</label>'
            + '<div class="layui-input-block"><input id="fNote" value="' + f.escapeHtml(row.note || '') + '" class="layui-input"></div></div>'
            + '</div>';

        layer.open({
            type: 1, title: (isLine ? '样线' : '样点'), area: ['760px', '640px'], content: html,
            success: function (layero) {
                var geo = sz.field.geoMap.init('pickMap', {});
                // 展示任务所属作业区底图
                f.req({url: '/field/map/areaGeom', type: 'get', data: {id: currentTask.areaId}, success: function (area) {
                    try {
                        var data = JSON.parse(area.boundaryJson);
                        if (area.areaType === 'CIRCLE') {
                            L.circle([area.centerLat, area.centerLng], {radius: data.radius, color: '#999',
                                fillColor: '#999', fillOpacity: 0.1}).addTo(geo.map);
                            geo.map.setView([area.centerLat, area.centerLng], 12);
                        } else {
                            var latlngs = data.map(function (p) { return [p.lat, p.lng]; });
                            L.polygon(latlngs, {color: '#999', fillColor: '#999', fillOpacity: 0.1}).addTo(geo.map);
                            geo.map.fitBounds(L.latLngBounds(latlngs).pad(0.2));
                        }
                    } catch (e) { /* 忽略 */ }
                }});
                if (row.lng && row.lat) { geo.map.setView([row.lat, row.lng], 14); }
                layero.find('#btnPick').on('click', function () {
                    geo.setMode('point').onDone(function (pos) {
                        layero.find('#fLng').val(pos.lng);
                        layero.find('#fLat').val(pos.lat);
                    });
                });
                layero.find('#btnLocate').on('click', function () {
                    sz.field.geoLocation.locate(function (pos) {
                        layero.find('#fLng').val(pos.lng);
                        layero.find('#fLat').val(pos.lat);
                        geo.map.setView([pos.lat, pos.lng], 15);
                    }, function (msg) { layer.msg(msg); });
                });
                if (!isLine) {
                    var parentHtml = '';
                    sites.forEach(function (s, idx) {
                        if (s.type === 'LINE') {
                            parentHtml += '<option value="' + idx + '"' + (row.parentId === idx ? ' selected' : '') + '>'
                                + f.escapeHtml(s.name) + '</option>';
                        }
                    });
                    layero.find('#fParent').html(parentHtml);
                }
                if (row.publicGranularity) { layero.find('#fGran').val(row.publicGranularity); }
                layui.form.render('select');
            },
            btn: ['确定', '取消'],
            yes: function (index, layero) {
                var lng = parseFloat(layero.find('#fLng').val());
                var lat = parseFloat(layero.find('#fLat').val());
                if (isNaN(lng) || isNaN(lat)) { layer.msg('请填写或在地图上选取坐标'); return; }
                var item = {
                    id: row.id || null,
                    name: layero.find('#fName').val() || (isLine ? '样线' : '样点'),
                    type: isLine ? 'LINE' : 'POINT',
                    parentId: isLine ? 0 : parseInt(layero.find('#fParent').val(), 10),
                    lng: +lng.toFixed(6), lat: +lat.toFixed(6),
                    radius: isLine ? null : parseInt(layero.find('#fRadius').val(), 10),
                    photoRequired: isLine ? 0 : parseInt(layero.find('#fPhotos').val(), 10),
                    publicGranularity: layero.find('#fGran').val(),
                    note: layero.find('#fNote').val()
                };
                if (!isLine && (isNaN(item.parentId) || item.parentId < 0)) {
                    layer.msg('请先新增样线，再为样点选择所属样线'); return;
                }
                if (idx >= 0) { sites[idx] = item; } else { sites.push(item); }
                layer.close(index);
                renderSites();
            }
        });
    }

    $('#btnAddLine').on('click', function () { openForm({}, true, -1); });
    $('#btnAddPoint').on('click', function () {
        var hasLine = sites.some(function (s) { return s.type === 'LINE'; });
        if (!hasLine) { layer.msg('请先新增样线，样点必须挂在样线下'); return; }
        openForm({}, false, -1);
    });

    $('#btnSaveAll').on('click', function () {
        if (!currentTask) { layer.msg('请先选择草稿任务'); return; }
        if (sites.length === 0) { layer.msg('请至少新增一条样线或样点'); return; }
        var payload = {taskId: currentTask.id, sites: sites.map(function (s) {
            return {
                name: s.name, type: s.type, parentId: s.parentId,
                lng: s.lng, lat: s.lat, radius: s.radius,
                photoRequired: s.photoRequired, note: s.note,
                publicGranularity: s.publicGranularity || 'ROUNDED'
            };
        })};
        f.req({
            url: '/field/site/saveBatch', data: JSON.stringify(payload),
            contentType: 'application/json;charset=UTF-8',
            success: function () {
                layer.msg('点位已保存'); loadTask(currentTask.id);
            }
        });
    });

    table.on('tool(siteTable)', function (obj) {
        var row = obj.data;
        if (obj.event === 'edit') {
            openForm(sites[row.idx], row.type === 'LINE', row.idx);
        }
        if (obj.event === 'del') {
            sites.splice(row.idx, 1);
            // 样点下标前移修正
            sites.forEach(function (s) {
                if (s.type === 'POINT' && s.parentId > row.idx) { s.parentId -= 1; }
            });
            renderSites();
        }
    });
});
</script>
</body>
</html>
