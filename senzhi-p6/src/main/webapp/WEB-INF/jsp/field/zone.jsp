<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%-- 作业分区页（P6 field.zone）：分区边界必须完全位于父作业区内 --%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <title>作业分区 - 森知平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/lib/layui/css/layui.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/lib/leaflet/leaflet.css">
    <script>window.SZ_CTX = '${pageContext.request.contextPath}';</script>
    <style>
        .field-map {height: 360px; border: 1px solid #e6e6e6; border-radius: 4px;}
        .field-hint {color: #999; font-size: 12px; margin-top: 6px;}
    </style>
</head>
<body style="padding:16px;">
<div class="layui-card">
    <div class="layui-card-body">
        <form class="layui-form" onsubmit="return false;">
            <div class="layui-inline"><label class="layui-form-label" style="width:80px;">所属作业区</label></div>
            <div class="layui-inline"><select id="areaSel" lay-filter="areaSel" style="width:240px;"></select></div>
            <button class="layui-btn layui-btn-normal" id="btnAdd">新增分区</button>
        </form>
        <table id="zoneTable" lay-filter="zoneTable"></table>
    </div>
</div>

<script src="${pageContext.request.contextPath}/static/lib/layui/layui.js"></script>
<script src="${pageContext.request.contextPath}/static/lib/leaflet/leaflet.js"></script>
<script src="${pageContext.request.contextPath}/static/js/field/field-core.js"></script>
<script src="${pageContext.request.contextPath}/static/js/field/geo-map.js"></script>
<script>
layui.use(['table', 'layer', 'form'], function () {
    var table = layui.table, layer = layui.layer, $ = layui.jquery;
    var f = sz.field;
    var areaCache = [];
    var currentArea = null;

    f.req({url: '/field/area/list', type: 'get', success: function (list) {
        areaCache = list || [];
        var html = '<option value="">请选择作业区</option>';
        areaCache.forEach(function (a) {
            html += '<option value="' + a.id + '">' + f.escapeHtml(a.name) + '</option>';
        });
        $('#areaSel').html(html);
        layui.form.render('select');
    }});

    function currentAreaObj() {
        var id = $('#areaSel').val();
        for (var i = 0; i < areaCache.length; i++) {
            if (String(areaCache[i].id) === String(id)) { return areaCache[i]; }
        }
        return null;
    }

    function renderZones(areaId) {
        currentArea = currentAreaObj();
        if (!currentArea) { return; }
        f.req({url: '/field/zone/list', type: 'get', data: {areaId: areaId}, success: function (list) {
            var rows = [];
            (list || []).forEach(function (z) {
                rows.push({
                    id: z.id, name: z.name, boundaryJson: z.boundaryJson,
                    leaderId: z.leaderId, status: z.status, updateTime: z.updateTime
                });
            });
            table.reload('zoneTable', {data: rows});
        }});
    }

    layui.form.on('select(areaSel)', function (data) {
        renderZones(data.value);
    });

    table.render({
        elem: '#zoneTable', data: [], page: false, id: 'zoneTable',
        cols: [[
            {field: 'id', title: 'ID', width: 70},
            {field: 'name', title: '分区名称', minWidth: 160},
            {field: 'leaderId', title: '负责人', width: 110, templet: function (d) { return d.leaderId ? d.leaderId : '（作业区代管）'; }},
            {title: '状态', width: 90, templet: function (d) {
                return '<span class="layui-btn layui-btn-xs">' + f.label(f.dict.zoneStatus, d.status) + '</span>';
            }},
            {title: '操作', width: 220, templet: function () {
                return '<a class="layui-btn layui-btn-xs" lay-event="edit">编辑</a>'
                    + '<a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="toggle">启停</a>'
                    + '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>';
            }}
        ]]
    });

    // ===== 分区绘制弹窗（多边形，父区边界作底图） =====
    function openDraw(row) {
        row = row || {};
        if (!currentArea) { layer.msg('请先选择所属作业区'); return; }
        var html = '<div class="layui-form" style="padding:16px;">'
            + '<div class="layui-form-item"><label class="layui-form-label">分区名称</label>'
            + '<div class="layui-input-block"><input id="fName" value="' + f.escapeHtml(row.name || '') + '" class="layui-input"></div></div>'
            + '<div class="layui-form-item"><label class="layui-form-label">负责人</label>'
            + '<div class="layui-input-block"><input id="fLeader" value="' + (row.leaderId || '') + '" placeholder="用户ID，可空" class="layui-input"></div></div>'
            + '<div class="layui-form-item"><label class="layui-form-label">分区边界</label>'
            + '<div class="layui-input-block">'
            + '<button type="button" class="layui-btn layui-btn-xs layui-btn-primary" id="btnDrawZone">开始绘制</button>'
            + '<button type="button" class="layui-btn layui-btn-xs" id="btnUndo">撤销顶点</button>'
            + '<button type="button" class="layui-btn layui-btn-xs" id="btnFinish">完成</button>'
            + '<button type="button" class="layui-btn layui-btn-xs layui-btn-warm" id="btnClear">清空</button>'
            + '<div id="zoneMap" class="field-map"></div>'
            + '<div class="field-hint">灰色底图为父作业区边界，分区边界必须完全位于父区内（服务端强制校验）；顶点可拖拽，右键顶点可删除。</div>'
            + '<input type="hidden" id="fBoundary">'
            + '</div></div></div>';

        layer.open({
            type: 1, title: row.id ? '编辑分区' : '新增分区', area: ['820px', '580px'], content: html,
            success: function (layero) {
                var geo = sz.field.geoMap.init('zoneMap', {});
                var parent = currentArea;
                // 父区底图
                try {
                    var parentData = JSON.parse(parent.boundaryJson);
                    var latlngs;
                    if (parent.areaType === 'CIRCLE') {
                        var c = [parent.centerLat, parent.centerLng];
                        L.circle(c, {radius: parentData.radius, color: '#999', weight: 1,
                            fillColor: '#999', fillOpacity: 0.12}).addTo(geo.map);
                        geo.map.setView(c, 12);
                    } else {
                        latlngs = parentData.map(function (p) { return [p.lat, p.lng]; });
                        L.polygon(latlngs, {color: '#999', weight: 1,
                            fillColor: '#999', fillOpacity: 0.12}).addTo(geo.map);
                        geo.map.fitBounds(L.latLngBounds(latlngs).pad(0.15));
                    }
                } catch (e) { /* 底图失败不阻断 */ }
                var syncHidden = function () { layero.find('#fBoundary').val(geo.getBoundary('POLYGON')); };
                geo.onChange(syncHidden);
                layero.find('#btnDrawZone').on('click', function () { geo.setMode('polygon'); });
                layero.find('#btnUndo').on('click', function () { geo.removeLastVertex(); });
                layero.find('#btnFinish').on('click', function () { geo.finishPolygon(); });
                layero.find('#btnClear').on('click', function () { geo.clearDraw(); syncHidden(); });
                if (row.id) {
                    geo.loadBoundary(row.boundaryJson, 'POLYGON');
                    geo.fitBoundary(row.boundaryJson, 'POLYGON');
                    syncHidden();
                }
            },
            btn: ['保存', '取消'],
            yes: function (index, layero) {
                var boundary = layero.find('#fBoundary').val();
                if (!boundary || boundary === '[]') { layer.msg('请先绘制分区边界'); return; }
                f.req({
                    url: '/field/zone/save',
                    data: {
                        id: row.id || '',
                        areaId: currentArea.id,
                        name: layero.find('#fName').val(),
                        boundaryJson: boundary,
                        leaderId: layero.find('#fLeader').val()
                    },
                    success: function () {
                        layer.msg('保存成功'); layer.close(index); renderZones(currentArea.id);
                    }
                });
            }
        });
    }

    $('#btnAdd').on('click', function () { openDraw(null); });

    table.on('tool(zoneTable)', function (obj) {
        var id = obj.data.id;
        if (obj.event === 'edit') { openDraw(obj.data); }
        if (obj.event === 'toggle') {
            var next = obj.data.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE';
            f.req({url: '/field/zone/updateStatus', data: {id: id, status: next},
                success: function () { layer.msg('已' + f.label(f.dict.zoneStatus, next)); renderZones(currentArea.id); }});
        }
        if (obj.event === 'del') {
            layer.confirm('确定删除该分区？存在任务历史将无法删除。', function (index) {
                f.req({url: '/field/zone/remove', data: {id: id},
                    success: function () { layer.close(index); layer.msg('已删除'); renderZones(currentArea.id); }});
            });
        }
    });
});
</script>
</body>
</html>
