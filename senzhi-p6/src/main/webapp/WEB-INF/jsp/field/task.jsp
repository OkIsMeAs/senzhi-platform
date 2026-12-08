<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%-- 任务设计页（P6 field.task）：任务设计、发布（锁定计划快照）、状态流转 --%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <title>调查任务 - 森知平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/lib/layui/css/layui.css">
    <script>window.SZ_CTX = '${pageContext.request.contextPath}';</script>
</head>
<body style="padding:16px;">
<div class="layui-card">
    <div class="layui-card-body">
        <form class="layui-form" onsubmit="return false;">
            <div class="layui-inline"><input id="kw" placeholder="材料要求关键词" class="layui-input" style="width:170px;"></div>
            <div class="layui-inline">
                <select id="statusSel" style="width:130px;">
                    <option value="">全部状态</option>
                    <option value="DRAFT">草稿</option>
                    <option value="PUBLISHED">已发布</option>
                    <option value="RUNNING">进行中</option>
                    <option value="WAIT_CHECK">待验收</option>
                    <option value="COMPLETED">已完成</option>
                    <option value="CANCELLED">已取消</option>
                </select>
            </div>
            <div class="layui-inline">
                <select id="modeSel" style="width:130px;">
                    <option value="">全部方式</option>
                    <option value="GROUND">地面走查</option>
                    <option value="UAV">无人机巡查</option>
                </select>
            </div>
            <div class="layui-inline"><select id="areaSel" style="width:190px;"><option value="">全部作业区</option></select></div>
            <button class="layui-btn" id="btnSearch">查询</button>
            <button class="layui-btn layui-btn-normal" id="btnAdd">新增任务</button>
            <button class="layui-btn layui-btn-danger layui-btn-disabled" id="btnBatchDel">批量删除</button>
            <span class="layui-inline" id="selCount" style="color:#999;font-size:12px;">未选择</span>
        </form>
        <table id="taskTable" lay-filter="taskTable"></table>
    </div>
</div>

<script src="${pageContext.request.contextPath}/static/lib/layui/layui.js"></script>
<script src="${pageContext.request.contextPath}/static/js/field/field-core.js"></script>
<script>
layui.use(['table', 'layer', 'form', 'laydate'], function () {
    var table = layui.table, layer = layui.layer, $ = layui.jquery, laydate = layui.laydate;
    var f = sz.field;

    f.req({url: '/field/area/list', type: 'get', success: function (list) {
        var html = '<option value="">全部作业区</option>';
        (list || []).forEach(function (a) { html += '<option value="' + a.id + '">' + f.escapeHtml(a.name) + '</option>'; });
        $('#areaSel').append(html);
        layui.form.render('select');
    }});

    table.render({
        elem: '#taskTable', url: f.ctx + '/field/task/page', page: true, limit: 10, id: 'taskTable',
        headers: {'X-Requested-With': 'XMLHttpRequest'},
        parseData: function (res) {
            return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : []};
        },
        cols: [[
            {type: 'checkbox'},
            {field: 'id', title: 'ID', width: 70},
            {title: '作业区', minWidth: 140, templet: function (d) { return d.areaName + (d.subareaName ? ' / ' + d.subareaName : ''); }},
            {title: '项目', width: 150, templet: function (d) { return d.projectName || '（未关联）'; }},
            {title: '方式', width: 100, templet: function (d) { return f.label(f.dict.execMode, d.execMode); }},
            {title: '目标物种', width: 110, templet: function (d) {
                return d.targetSpeciesId ? ('ID ' + d.targetSpeciesId) : '待鉴定';
            }},
            {field: 'executorName', title: '执行人', width: 100},
            {title: '状态', width: 100, templet: function (d) {
                var cls = d.currentStatus === 'COMPLETED' ? 'layui-btn-normal'
                    : (d.currentStatus === 'CANCELLED' ? 'layui-btn-danger' : 'layui-btn-primary');
                return '<span class="layui-btn layui-btn-xs ' + cls + '">' + f.label(f.dict.taskStatus, d.currentStatus) + '</span>';
            }},
            {title: '计划时间', width: 190, templet: function (d) {
                return (d.startTime ? d.startTime.substring(0, 16) : '') + ' ~ ' + (d.endTime ? d.endTime.substring(0, 16) : '');
            }},
            {title: '操作', width: 300, templet: function (d) {
                var s = d.currentStatus;
                var html = '';
                if (s === 'DRAFT') {
                    html += '<a class="layui-btn layui-btn-xs" lay-event="edit">编辑</a>'
                        + '<a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="site">点位设计</a>'
                        + '<a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="publish">发布</a>'
                        + '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>';
                }
                if (s === 'PUBLISHED') {
                    html += '<a class="layui-btn layui-btn-xs" lay-event="start">开始</a>'
                        + '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="cancel">取消</a>';
                }
                if (s === 'DRAFT' || s === 'PUBLISHED') { /* 已含 */ }
                return html;
            }}
        ]]
    });

    function reload() {
        table.reload('taskTable', {where: {
            keyword: $('#kw').val(), status: $('#statusSel').val(),
            execMode: $('#modeSel').val(), areaId: $('#areaSel').val() || '', pageNum: 1
        }});
    }
    $('#btnSearch').on('click', reload);

    // 批量删除（仅草稿任务可删，非草稿逐条返回原因）
    table.on('checkbox(taskTable)', function () {
        var checked = table.checkStatus('taskTable').data;
        $('#selCount').text('已选 ' + checked.length + ' 项');
        var btn = $('#btnBatchDel');
        if (checked.length > 0) { btn.removeClass('layui-btn-disabled'); } else { btn.addClass('layui-btn-disabled'); }
    });
    $('#btnBatchDel').on('click', function () {
        var checked = table.checkStatus('taskTable').data;
        if (!checked.length) { layer.msg('请先勾选任务'); return; }
        var ids = checked.map(function (d) { return d.id; });
        layer.confirm('确定删除选中的 ' + ids.length + ' 项任务？仅草稿任务可删除。', function (index) {
            f.req({
                url: '/field/task/batchRemove', data: {ids: ids.join(',')},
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

    // ===== 表单弹窗 =====
    function openForm(row) {
        row = row || {};
        var html = '<div class="layui-form" style="padding:16px;">'
            + '<div class="layui-form-item"><label class="layui-form-label">所属项目</label>'
            + '<div class="layui-input-block"><select id="fProject"><option value="">不关联</option></select></div></div>'
            + '<div class="layui-form-item"><label class="layui-form-label">作业区</label>'
            + '<div class="layui-input-block"><select id="fArea" lay-filter="fArea"></select></div></div>'
            + '<div class="layui-form-item"><label class="layui-form-label">分区</label>'
            + '<div class="layui-input-block"><select id="fZone"><option value="">整区任务</option></select></div></div>'
            + '<div class="layui-form-item"><label class="layui-form-label">执行方式</label>'
            + '<div class="layui-input-block"><select id="fMode">'
            + '<option value="GROUND">地面走查</option><option value="UAV">无人机巡查</option></select></div></div>'
            + '<div class="layui-form-item"><label class="layui-form-label">目标物种</label>'
            + '<div class="layui-input-block"><input id="fSpecies" placeholder="物种ID，可空=待鉴定" class="layui-input"></div></div>'
            + '<div class="layui-form-item"><label class="layui-form-label">执行人</label>'
            + '<div class="layui-input-block"><input id="fExecutor" placeholder="用户ID，须属于作业区单位" class="layui-input"></div></div>'
            + '<div class="layui-form-item"><label class="layui-form-label">计划时间</label>'
            + '<div class="layui-input-block"><input id="fStart" placeholder="开始时间" class="layui-input" style="width:46%;display:inline-block;">'
            + '<input id="fEnd" placeholder="结束时间" class="layui-input" style="width:46%;display:inline-block;margin-left:4%;"></div></div>'
            + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">材料要求</label>'
            + '<div class="layui-input-block"><textarea id="fReq" class="layui-textarea" style="height:90px;"></textarea></div></div>'
            + '</div>';

        layer.open({
            type: 1, title: row.id ? '编辑任务' : '新增任务', area: ['640px', '620px'], content: html,
            success: function (layero) {
                laydate.render({elem: '#fStart', type: 'datetime'});
                laydate.render({elem: '#fEnd', type: 'datetime'});
                f.req({url: '/field/project/list', type: 'get', success: function (list) {
                    var html = '<option value="">不关联</option>';
                    (list || []).forEach(function (p) { html += '<option value="' + p.id + '">' + f.escapeHtml(p.name) + '</option>'; });
                    layero.find('#fProject').html(html);
                    if (row.projectId) { layero.find('#fProject').val(row.projectId); }
                    layui.form.render('select');
                }});
                f.req({url: '/field/area/list', type: 'get', success: function (list) {
                    var html = '';
                    (list || []).forEach(function (a) { html += '<option value="' + a.id + '">' + f.escapeHtml(a.name) + '</option>'; });
                    layero.find('#fArea').html(html);
                    if (row.areaId) {
                        layero.find('#fArea').val(row.areaId);
                        loadZones(layero, row.areaId, row.subareaId);
                    }
                    layui.form.render('select');
                }});
                layero.find('#fMode').val(row.execMode || 'GROUND');
                layero.find('#fSpecies').val(row.targetSpeciesId || '');
                layero.find('#fExecutor').val(row.executorId || '');
                layero.find('#fReq').val(row.requirement || '');
                if (row.startTime) { layero.find('#fStart').val(row.startTime.substring(0, 16).replace('T', ' ')); }
                if (row.endTime) { layero.find('#fEnd').val(row.endTime.substring(0, 16).replace('T', ' ')); }
                layui.form.render('select');
            },
            btn: ['保存', '取消'],
            yes: function (index, layero) {
                var data = {
                    id: row.id || '',
                    projectId: layero.find('#fProject').val() || '',
                    areaId: layero.find('#fArea').val(),
                    subareaId: layero.find('#fZone').val() || '',
                    execMode: layero.find('#fMode').val(),
                    targetSpeciesId: layero.find('#fSpecies').val() || '',
                    executorId: layero.find('#fExecutor').val(),
                    startTime: layero.find('#fStart').val() ? layero.find('#fStart').val() + ':00' : '',
                    endTime: layero.find('#fEnd').val() ? layero.find('#fEnd').val() + ':00' : '',
                    requirement: layero.find('#fReq').val()
                };
                if (!data.areaId) { layer.msg('请选择作业区'); return; }
                if (!data.executorId) { layer.msg('请填写执行人'); return; }
                f.req({url: '/field/task/save', data: data,
                    success: function () { layer.msg('保存成功'); layer.close(index); reload(); }});
            }
        });
    }

    function loadZones(layero, areaId, selected) {
        f.req({url: '/field/zone/list', type: 'get', data: {areaId: areaId}, success: function (list) {
            var html = '<option value="">整区任务</option>';
            (list || []).forEach(function (z) { html += '<option value="' + z.id + '">' + f.escapeHtml(z.name) + '</option>'; });
            layero.find('#fZone').html(html);
            if (selected) { layero.find('#fZone').val(selected); }
            layui.form.render('select');
        }});
    }

    $('#btnAdd').on('click', function () { openForm(null); });

    table.on('tool(taskTable)', function (obj) {
        var id = obj.data.id;
        if (obj.event === 'edit') {
            f.req({url: '/field/task/detail', type: 'get', data: {id: id},
                success: function (d) { openForm(d); }});
        }
        if (obj.event === 'site') {
            location.href = f.ctx + '/field/site?taskId=' + id;
        }
        if (obj.event === 'publish') {
            layer.confirm('发布后任务范围与点位将锁定为计划快照，确定发布？', function (index) {
                f.req({url: '/field/task/publish', data: {id: id},
                    success: function () { layer.close(index); layer.msg('已发布'); reload(); }});
            });
        }
        if (obj.event === 'start') {
            f.req({url: '/field/task/start', data: {id: id},
                success: function () { layer.msg('任务已开始'); reload(); }});
        }
        if (obj.event === 'cancel') {
            layer.confirm('确定取消该任务？', function (index) {
                f.req({url: '/field/task/cancel', data: {id: id},
                    success: function () { layer.close(index); layer.msg('已取消'); reload(); }});
            });
        }
        if (obj.event === 'del') {
            layer.confirm('确定删除该草稿任务？', function (index) {
                f.req({url: '/field/task/remove', data: {id: id},
                    success: function () { layer.close(index); layer.msg('已删除'); reload(); }});
            });
        }
    });
});
</script>
</body>
</html>
