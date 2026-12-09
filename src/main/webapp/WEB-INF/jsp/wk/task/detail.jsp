<%@ page pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="任务详情"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="野外作业 / 任务管理 / 详情"/></jsp:include>

<div class="sz-panel">
    <h3 id="title">任务详情</h3>
    <div id="baseInfo" class="sz-tip"></div>
    <div class="sz-toolbar" style="margin-top:12px" id="actions"></div>
</div>

<div class="sz-panel" style="margin-top:16px">
    <h3>计划点与到达核验</h3>
    <table class="layui-table" id="pointTable">
        <thead>
        <tr><th>编号</th><th>名称</th><th>经度</th><th>纬度</th><th>半径</th><th>照片下限</th>
            <th>状态</th><th>记录数</th><th>最近距离</th><th>最近记录</th></tr>
        </thead>
        <tbody></tbody>
    </table>
</div>

<div class="sz-panel" style="margin-top:16px">
    <h3>点位执行记录</h3>
    <table class="layui-table" id="recordTable">
        <thead>
        <tr><th>点位</th><th>类型</th><th>经度</th><th>纬度</th><th>距离(米)</th><th>照片</th>
            <th>是否到达</th><th>补位原因</th><th>记录时间</th><th>操作</th></tr>
        </thead>
        <tbody></tbody>
    </table>
</div>

<div class="sz-panel" style="margin-top:16px">
    <h3>无人机架次</h3>
    <div class="sz-toolbar">
        <button class="layui-btn layui-btn-normal" id="btnAddSortie">登记架次</button>
    </div>
    <table class="layui-table" id="sortieTable">
        <thead>
        <tr><th>架次号</th><th>无人机</th><th>飞手</th><th>起飞</th><th>降落</th><th>时长(分)</th>
            <th>照片</th><th>状态</th></tr>
        </thead>
        <tbody></tbody>
    </table>
</div>

<div class="sz-panel" style="margin-top:16px">
    <h3>验收记录</h3>
    <table class="layui-table" id="acceptTable">
        <thead>
        <tr><th>轮次</th><th>提交人</th><th>提交时间</th><th>验收人</th><th>结论</th><th>意见</th>
            <th>点位</th><th>照片</th><th>操作</th></tr>
        </thead>
        <tbody></tbody>
    </table>
</div>

<script>
    layui.use(['layer'], function () {
        var layer = layui.layer, $ = layui.jquery;

        function argOf(name) {
            var match = new RegExp('[?&]' + name + '=([^&]*)').exec(location.search);
            return match ? decodeURIComponent(match[1]) : '';
        }

        var taskId = argOf('id');
        if (!taskId) {
            layer.msg('缺少任务主键');
            return;
        }

        function btn(text, cls, handler) {
            return $('<button class="layui-btn ' + cls + '">' + text + '</button>').on('click', handler);
        }

        function post(url, data, msg) {
            sz.ajax({
                url: sz.ctx + url, data: data,
                success: function () { layer.msg(msg); loadAll(); }
            });
        }

        function renderActions(task) {
            var box = $('#actions').empty();
            box.append(btn('返回列表', 'layui-btn-primary', function () {
                location.href = sz.ctx + '/wk/task';
            }));
            if (task.status === 'DRAFT' || task.status === 'REJECTED') {
                box.append(btn('发布', 'sz-btn-primary', function () {
                    post('/wk/task/publish', {id: taskId}, '已发布');
                }));
                box.append(btn('编辑任务', 'layui-btn-normal', function () {
                    location.href = sz.ctx + '/wk/task/form?id=' + taskId;
                }));
            }
            if (task.status === 'DRAFT' || task.status === 'PENDING_ACCEPT' || task.status === 'REJECTED') {
                box.append(btn('分派执行人', 'layui-btn-warm', function () {
                    layer.prompt({title: '执行人用户主键'}, function (value, index) {
                        post('/wk/task/assign', {id: taskId, executorId: value}, '分派成功');
                        layer.close(index);
                    });
                }));
            }
            if (task.status === 'PENDING_ACCEPT') {
                box.append(btn('接收', 'sz-btn-primary', function () {
                    post('/wk/task/accept', {id: taskId}, '已接收');
                }));
                box.append(btn('拒收', 'layui-btn-danger', function () {
                    post('/wk/task/reject', {id: taskId}, '已拒收');
                }));
            }
            if (task.status === 'WAIT_START') {
                box.append(btn('开始执行', 'sz-btn-primary', function () {
                    post('/wk/task/start', {id: taskId}, '任务已开始');
                }));
            }
            if (task.status === 'RUNNING' || task.status === 'NEED_FIX') {
                box.append(btn('提交验收', 'sz-btn-primary', function () {
                    layer.prompt({title: '例外情况说明（可空）'}, function (value, index) {
                        post('/wk/task/submit', {id: taskId, exceptionDesc: value}, '已提交验收');
                        layer.close(index);
                    });
                }));
            }
            if (['DRAFT', 'PENDING_ACCEPT', 'WAIT_START', 'RUNNING', 'NEED_FIX'].indexOf(task.status) >= 0) {
                box.append(btn('调整计划', 'layui-btn-normal', replan));
                box.append(btn('取消任务', 'layui-btn-danger', function () {
                    post('/wk/task/cancel', {id: taskId}, '任务已取消');
                }));
            }
            box.append(btn('查看观察记录', 'layui-btn-primary', function () {
                location.href = sz.ctx + '/obs/observation?taskId=' + taskId;
            }));
        }

        function replan() {
            sz.ajax({
                url: sz.ctx + '/wk/point/list', type: 'get', data: {taskId: taskId},
                success: function (list) {
                    var rows = (list || []).map(function (p, i) {
                        return '<tr><td><input class="layui-input r-no" value="' + p.pointNo + '"></td>'
                            + '<td><input class="layui-input r-name" value="' + (p.pointName || '') + '"></td>'
                            + '<td><input class="layui-input r-lon" value="' + p.longitude + '"></td>'
                            + '<td><input class="layui-input r-lat" value="' + p.latitude + '"></td>'
                            + '<td><input class="layui-input r-radius" value="' + p.radiusM + '"></td></tr>';
                    }).join('');
                    var html = '<table class="layui-table"><thead><tr><th>编号</th><th>名称</th><th>经度</th>'
                        + '<th>纬度</th><th>半径</th></tr></thead><tbody>' + rows + '</tbody></table>'
                        + '<p class="sz-tip">保存后生成新版本计划点，旧版本保留可追溯。</p>';
                    layer.open({
                        type: 1, title: '调整计划', area: ['720px', '420px'], content: html,
                        btn: ['保存新版本', '取消'],
                        yes: function (index, layero) {
                            var points = [];
                            layero.find('tbody tr').each(function (i) {
                                var row = $(this);
                                points.push({
                                    pointNo: row.find('.r-no').val(),
                                    pointName: row.find('.r-name').val(),
                                    longitude: Number(row.find('.r-lon').val()),
                                    latitude: Number(row.find('.r-lat').val()),
                                    radiusM: Number(row.find('.r-radius').val()),
                                    photoMin: 0, photoMax: 20, sortNo: i + 1
                                });
                            });
                            sz.ajax({
                                url: sz.ctx + '/wk/task/replan',
                                data: {id: taskId, pointsJson: JSON.stringify(points)},
                                success: function () {
                                    layer.msg('计划已调整');
                                    layer.close(index);
                                    loadAll();
                                }
                            });
                        }
                    });
                }
            });
        }

        function renderPoints(list) {
            var body = $('#pointTable tbody').empty();
            (list || []).forEach(function (p) {
                body.append('<tr><td>' + p.pointNo + '</td><td>' + (p.pointName || '') + '</td>'
                    + '<td>' + p.longitude + '</td><td>' + p.latitude + '</td><td>' + p.radiusM + ' 米</td>'
                    + '<td>' + p.photoMin + '</td><td>' + (p.statusText || p.status) + '</td>'
                    + '<td>' + (p.recordCount || 0) + '</td>'
                    + '<td>' + (p.lastDistanceM == null ? '-' : p.lastDistanceM) + '</td>'
                    + '<td>' + (p.lastRecordTime || '-') + '</td></tr>');
            });
            if (!list || !list.length) {
                body.append('<tr><td colspan="10" class="sz-tip">暂无计划点</td></tr>');
            }
        }

        function renderRecords(list) {
            var body = $('#recordTable tbody').empty();
            (list || []).forEach(function (r) {
                var op = (r.recordType === 'MANUAL' && r.arriveFlag === 0)
                    ? '<a class="layui-btn layui-btn-xs" data-id="' + r.id + '" lay-event="audit">批准补位</a>' : '';
                body.append('<tr><td>' + (r.pointNo || '') + '</td><td>' + (r.recordTypeText || r.recordType) + '</td>'
                    + '<td>' + r.longitude + '</td><td>' + r.latitude + '</td>'
                    + '<td>' + (r.distanceM == null ? '-' : r.distanceM) + '</td>'
                    + '<td>' + r.photoCount + '</td>'
                    + '<td>' + (r.arriveFlag === 1 ? '是' : '否') + '</td>'
                    + '<td>' + (r.manualReason || '') + '</td>'
                    + '<td>' + r.recordTime + '</td><td>' + op + '</td></tr>');
            });
            if (!list || !list.length) {
                body.append('<tr><td colspan="10" class="sz-tip">暂无执行记录</td></tr>');
            }
        }

        $('#recordTable').on('click', 'a[lay-event=audit]', function () {
            post('/wk/record/audit', {id: $(this).data('id')}, '已批准补位');
        });

        function renderSorties(list) {
            var body = $('#sortieTable tbody').empty();
            (list || []).forEach(function (s) {
                body.append('<tr><td>' + s.sortieNo + '</td><td>' + s.droneNo + '</td>'
                    + '<td>' + (s.pilotName || s.pilotId) + '</td><td>' + s.takeoffTime + '</td>'
                    + '<td>' + (s.landingTime || '-') + '</td><td>' + (s.durationMin == null ? '-' : s.durationMin) + '</td>'
                    + '<td>' + s.photoCount + '</td><td>' + (s.statusText || s.status) + '</td></tr>');
            });
            if (!list || !list.length) {
                body.append('<tr><td colspan="8" class="sz-tip">暂无架次</td></tr>');
            }
        }

        $('#btnAddSortie').on('click', function () {
            var html = '<form class="layui-form sz-dialog">'
                + '<p>架次号 <input id="sNo" class="layui-input" value="S-01"></p>'
                + '<p>无人机编号 <input id="sDrone" class="layui-input" value="UAV-01"></p>'
                + '<p>飞手主键 <input id="sPilot" class="layui-input"></p>'
                + '<p>起飞时间 <input id="sTakeoff" class="layui-input" placeholder="2026-12-10 09:00"></p>'
                + '<p>降落时间 <input id="sLanding" class="layui-input" placeholder="2026-12-10 09:40"></p>'
                + '<p>照片数 <input id="sPhoto" class="layui-input" value="0"></p>'
                + '<p>覆盖说明 <input id="sDesc" class="layui-input"></p></form>';
            layer.open({
                type: 1, title: '登记架次', area: ['460px', '460px'], content: html,
                btn: ['保存', '取消'],
                yes: function (index) {
                    sz.ajax({
                        url: sz.ctx + '/wk/sortie/save',
                        data: {
                            taskId: taskId, sortieNo: $('#sNo').val(), droneNo: $('#sDrone').val(),
                            pilotId: $('#sPilot').val(), takeoffTime: $('#sTakeoff').val(),
                            landingTime: $('#sLanding').val(), photoCount: $('#sPhoto').val(),
                            coverageDesc: $('#sDesc').val(), status: 'DONE'
                        },
                        success: function () { layer.msg('已登记'); layer.close(index); loadAll(); }
                    });
                }
            });
        });

        function renderAccept(list) {
            var body = $('#acceptTable tbody').empty();
            (list || []).forEach(function (a) {
                var op = a.checkResult ? '' : '<a class="layui-btn layui-btn-xs" data-id="' + a.id
                    + '" lay-event="pass">通过</a> <a class="layui-btn layui-btn-xs layui-btn-danger" data-id="'
                    + a.id + '" lay-event="fail">不通过</a>';
                body.append('<tr><td>第 ' + a.roundNo + ' 轮</td><td>' + (a.submitterName || a.submitterId) + '</td>'
                    + '<td>' + a.submitTime + '</td><td>' + (a.checkerName || '-') + '</td>'
                    + '<td>' + (a.checkResultText || '待验收') + '</td><td>' + (a.checkOpinion || '') + '</td>'
                    + '<td>' + a.pointDone + ' / ' + a.pointTotal + '</td><td>' + a.photoTotal + '</td>'
                    + '<td>' + op + '</td></tr>');
            });
            if (!list || !list.length) {
                body.append('<tr><td colspan="9" class="sz-tip">暂无验收记录</td></tr>');
            }
        }

        $('#acceptTable').on('click', 'a[lay-event=pass]', function () {
            post('/wk/accept/check', {id: $(this).data('id'), checkResult: 'PASS'}, '验收通过');
        });
        $('#acceptTable').on('click', 'a[lay-event=fail]', function () {
            var id = $(this).data('id');
            layer.prompt({title: '请填写不通过原因'}, function (value, index) {
                post('/wk/accept/check', {id: id, checkResult: 'FAIL', checkOpinion: value}, '已退回补正');
                layer.close(index);
            });
        });

        function loadAll() {
            sz.ajax({
                url: sz.ctx + '/wk/task/detail', type: 'get', data: {id: taskId},
                success: function (task) {
                    $('#title').text(task.taskNo + '　' + task.taskName);
                    $('#baseInfo').html('状态：' + task.statusText + '　执行方式：' + task.execTypeText
                        + '　优先级：' + task.priorityText + '　作业区：' + (task.workareaName || ('#' + task.workareaId))
                        + '　负责人：' + (task.leaderName || '-') + '　执行人：' + (task.executorName || '未分派')
                        + '　计划版本：第 ' + task.version + ' 版　计划点：' + (task.pointDone || 0) + ' / '
                        + (task.pointTotal || 0) + '　照片：' + (task.photoTotal || 0)
                        + '　观察记录：' + (task.observationCount || 0));
                    renderActions(task);
                }
            });
            sz.ajax({
                url: sz.ctx + '/wk/point/list', type: 'get', data: {taskId: taskId},
                success: renderPoints
            });
            sz.ajax({
                url: sz.ctx + '/wk/record/list', type: 'get', data: {taskId: taskId},
                success: renderRecords
            });
            sz.ajax({
                url: sz.ctx + '/wk/sortie/list', type: 'get', data: {taskId: taskId},
                success: renderSorties
            });
            sz.ajax({
                url: sz.ctx + '/wk/accept/list', type: 'get', data: {taskId: taskId},
                success: renderAccept
            });
        }

        loadAll();
    });
</script>
<jsp:include page="../../common/footer.jsp"/>
