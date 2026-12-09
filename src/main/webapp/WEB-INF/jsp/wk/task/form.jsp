<%@ page pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="任务编辑"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="野外作业 / 任务管理 / 编辑"/></jsp:include>

<div class="sz-panel">
    <h3 id="formTitle">新建任务</h3>
    <form class="layui-form" id="taskForm" onsubmit="return false;">
        <input type="hidden" id="id">
        <div class="layui-form-item">
            <label class="layui-form-label">任务编号</label>
            <div class="layui-input-block"><input id="taskNo" class="layui-input" maxlength="32" placeholder="如 WK-2026-0001"></div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">任务名称</label>
            <div class="layui-input-block"><input id="taskName" class="layui-input" maxlength="100"></div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">作业区</label>
            <div class="layui-input-block">
                <select id="workareaId" lay-ignore class="layui-input" style="width:200px"></select>
                <span class="sz-tip">由 M8 作业区名录提供，未接入时可直接填写主键</span>
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">分区</label>
            <div class="layui-input-block"><input id="partitionId" class="layui-input" style="width:200px" placeholder="可空"></div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">执行方式</label>
            <div class="layui-input-block">
                <select id="execType" lay-ignore class="layui-input" style="width:200px">
                    <option value="GROUND">地面走查</option>
                    <option value="UAV">无人机巡查</option>
                </select>
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">目标物种</label>
            <div class="layui-input-block"><input id="targetSpeciesId" class="layui-input" style="width:200px" placeholder="物种主键，可空"></div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">优先级</label>
            <div class="layui-input-block">
                <select id="priority" lay-ignore class="layui-input" style="width:200px">
                    <option value="HIGH">高</option>
                    <option value="MEDIUM" selected>中</option>
                    <option value="LOW">低</option>
                </select>
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">计划起止</label>
            <div class="layui-input-block">
                <input id="startTime" class="layui-input" style="width:200px;display:inline-block" placeholder="2026-12-10 08:00">
                <input id="endTime" class="layui-input" style="width:200px;display:inline-block" placeholder="2026-12-12 18:00">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">负责人</label>
            <div class="layui-input-block"><input id="leaderId" class="layui-input" style="width:200px" placeholder="用户主键"></div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">执行人</label>
            <div class="layui-input-block"><input id="executorId" class="layui-input" style="width:200px" placeholder="发布前必填"></div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">成果要求</label>
            <div class="layui-input-block"><input id="materialRequire" class="layui-input" maxlength="500"></div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">任务范围</label>
            <div class="layui-input-block">
                <select id="scopeType" lay-ignore class="layui-input" style="width:200px">
                    <option value="WORKAREA">引用作业区边界</option>
                    <option value="PARTITION">引用分区边界</option>
                    <option value="POLYGON">自定义多边形</option>
                    <option value="CIRCLE">自定义圆</option>
                </select>
                <span class="sz-tip">发布时写入范围快照，发布后不再改写</span>
            </div>
        </div>
        <div class="layui-form-item" id="polygonBox" style="display:none">
            <label class="layui-form-label">多边形顶点</label>
            <div class="layui-input-block">
                <textarea id="vertices" class="layui-textarea" style="height:90px"
                          placeholder="每行一个顶点，格式：经度,纬度"></textarea>
            </div>
        </div>
        <div class="layui-form-item" id="circleBox" style="display:none">
            <label class="layui-form-label">圆心与半径</label>
            <div class="layui-input-block">
                <input id="centerLon" class="layui-input" style="width:150px;display:inline-block" placeholder="圆心经度">
                <input id="centerLat" class="layui-input" style="width:150px;display:inline-block" placeholder="圆心纬度">
                <input id="radiusM" class="layui-input" style="width:120px;display:inline-block" placeholder="半径(米)">
            </div>
        </div>
        <div class="layui-form-item">
            <button class="layui-btn sz-btn-primary" id="btnSave">保存任务</button>
            <button class="layui-btn layui-btn-primary" id="btnBack">返回列表</button>
        </div>
    </form>
</div>

<div class="sz-panel" style="margin-top:16px">
    <h3>计划点设计（当前版本）</h3>
    <div class="sz-toolbar">
        <button class="layui-btn layui-btn-normal" id="btnAddPoint">添加计划点</button>
        <button class="layui-btn sz-btn-primary" id="btnSavePoints">保存计划点</button>
        <span class="sz-tip">到达半径 30—300 米；照片数 0—20；仅草稿任务可直接编辑，发布后请用“调整计划”。</span>
    </div>
    <table class="layui-table" id="pointTable">
        <thead>
        <tr><th>点位编号</th><th>名称</th><th>经度</th><th>纬度</th><th>到达半径</th><th>最少照片</th><th>最多照片</th><th>操作</th></tr>
        </thead>
        <tbody></tbody>
    </table>
</div>

<script>
    layui.use(['layer'], function () {
        var layer = layui.layer, $ = layui.jquery;
        var taskId = null;

        function argOf(name) {
            var match = new RegExp('[?&]' + name + '=([^&]*)').exec(location.search);
            return match ? decodeURIComponent(match[1]) : '';
        }

        taskId = argOf('id');

        function loadWorkareas() {
            $.ajax({
                url: sz.ctx + '/geo/workarea/page', type: 'get', dataType: 'json',
                headers: {'X-Requested-With': 'XMLHttpRequest'}
            }).done(function (res) {
                if (res && res.code === 0 && res.data && res.data.list) {
                    var html = '<option value="">请选择作业区</option>';
                    res.data.list.forEach(function (item) {
                        html += '<option value="' + item.id + '">' + (item.workareaName || item.id) + '</option>';
                    });
                    $('#workareaId').html(html);
                } else {
                    fallbackWorkarea();
                }
            }).fail(fallbackWorkarea);
        }

        function fallbackWorkarea() {
            $('#workareaId').replaceWith('<input id="workareaId" class="layui-input" style="width:200px" placeholder="作业区主键">');
        }

        function scopeJson() {
            var type = $('#scopeType').val();
            var scope = {
                scopeType: type,
                workareaId: Number($('#workareaId').val()) || null,
                partitionId: Number($('#partitionId').val()) || null
            };
            if (type === 'POLYGON') {
                scope.vertices = [];
                $('#vertices').val().split('\n').forEach(function (line) {
                    var parts = line.split(',');
                    if (parts.length >= 2 && parts[0].trim() !== '' && parts[1].trim() !== '') {
                        scope.vertices.push({longitude: Number(parts[0]), latitude: Number(parts[1])});
                    }
                });
            } else if (type === 'CIRCLE') {
                scope.centerLongitude = Number($('#centerLon').val());
                scope.centerLatitude = Number($('#centerLat').val());
                scope.radiusM = Number($('#radiusM').val());
            }
            return JSON.stringify(scope);
        }

        $('#scopeType').on('change', function () {
            $('#polygonBox').toggle($(this).val() === 'POLYGON');
            $('#circleBox').toggle($(this).val() === 'CIRCLE');
        });

        function addPointRow(point) {
            point = point || {};
            var tr = $('<tr>'
                + '<td><input class="layui-input p-no" value="' + (point.pointNo || '') + '"></td>'
                + '<td><input class="layui-input p-name" value="' + (point.pointName || '') + '"></td>'
                + '<td><input class="layui-input p-lon" value="' + (point.longitude || '') + '"></td>'
                + '<td><input class="layui-input p-lat" value="' + (point.latitude || '') + '"></td>'
                + '<td><input class="layui-input p-radius" value="' + (point.radiusM || 50) + '"></td>'
                + '<td><input class="layui-input p-min" value="' + (point.photoMin || 0) + '"></td>'
                + '<td><input class="layui-input p-max" value="' + (point.photoMax || 20) + '"></td>'
                + '<td><a class="layui-btn layui-btn-xs layui-btn-danger p-del">删除</a></td></tr>');
            $('#pointTable tbody').append(tr);
        }

        $('#pointTable').on('click', '.p-del', function () {
            $(this).closest('tr').remove();
        });
        $('#btnAddPoint').on('click', function () { addPointRow(null); });

        function collectPoints() {
            var points = [];
            $('#pointTable tbody tr').each(function (index) {
                var row = $(this);
                points.push({
                    pointNo: row.find('.p-no').val(),
                    pointName: row.find('.p-name').val(),
                    longitude: Number(row.find('.p-lon').val()),
                    latitude: Number(row.find('.p-lat').val()),
                    radiusM: Number(row.find('.p-radius').val()),
                    photoMin: Number(row.find('.p-min').val()),
                    photoMax: Number(row.find('.p-max').val()),
                    sortNo: index + 1
                });
            });
            return points;
        }

        function loadTask() {
            if (!taskId) {
                return;
            }
            sz.ajax({
                url: sz.ctx + '/wk/task/detail', type: 'get', data: {id: taskId},
                success: function (task) {
                    $('#formTitle').text('编辑任务：' + task.taskNo);
                    $('#id').val(task.id);
                    $('#taskNo').val(task.taskNo);
                    $('#taskName').val(task.taskName);
                    $('#workareaId').val(task.workareaId);
                    $('#partitionId').val(task.partitionId || '');
                    $('#execType').val(task.execType);
                    $('#targetSpeciesId').val(task.targetSpeciesId || '');
                    $('#priority').val(task.priority);
                    $('#startTime').val(task.startTime);
                    $('#endTime').val(task.endTime);
                    $('#leaderId').val(task.leaderId);
                    $('#executorId').val(task.executorId || '');
                    $('#materialRequire').val(task.materialRequire || '');
                    if (task.scope) {
                        $('#scopeType').val(task.scope.scopeType).trigger('change');
                        if (task.scope.vertices) {
                            $('#vertices').val(task.scope.vertices.map(function (v) {
                                return v.longitude + ',' + v.latitude;
                            }).join('\n'));
                        }
                        if (task.scope.centerLongitude) {
                            $('#centerLon').val(task.scope.centerLongitude);
                            $('#centerLat').val(task.scope.centerLatitude);
                            $('#radiusM').val(task.scope.radiusM);
                        }
                    }
                }
            });
            loadPoints();
        }

        function loadPoints() {
            sz.ajax({
                url: sz.ctx + '/wk/point/list', type: 'get', data: {taskId: taskId},
                success: function (list) {
                    $('#pointTable tbody').empty();
                    (list || []).forEach(addPointRow);
                }
            });
        }

        $('#btnSave').on('click', function () {
            var data = {
                id: $('#id').val() || undefined,
                taskNo: $('#taskNo').val(), taskName: $('#taskName').val(),
                workareaId: $('#workareaId').val(), partitionId: $('#partitionId').val(),
                execType: $('#execType').val(), targetSpeciesId: $('#targetSpeciesId').val(),
                priority: $('#priority').val(), startTime: $('#startTime').val(), endTime: $('#endTime').val(),
                leaderId: $('#leaderId').val(), executorId: $('#executorId').val(),
                materialRequire: $('#materialRequire').val(), scopeJson: scopeJson()
            };
            sz.ajax({
                url: sz.ctx + '/wk/task/save', data: data,
                success: function (id) {
                    layer.msg('保存成功');
                    taskId = id;
                    $('#id').val(id);
                }
            });
        });

        $('#btnSavePoints').on('click', function () {
            if (!taskId) {
                layer.msg('请先保存任务');
                return;
            }
            sz.ajax({
                url: sz.ctx + '/wk/point/saveBatch',
                data: {taskId: taskId, pointsJson: JSON.stringify(collectPoints())},
                success: function () { layer.msg('计划点已保存'); loadPoints(); }
            });
        });

        $('#btnBack').on('click', function () {
            location.href = sz.ctx + '/wk/task';
        });

        loadWorkareas();
        loadTask();
    });
</script>
<jsp:include page="../../common/footer.jsp"/>
