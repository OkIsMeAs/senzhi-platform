<%@ page pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="野外任务"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="野外作业 / 任务管理"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <input type="text" id="kw" placeholder="任务编号或名称" class="layui-input sz-input">
        <select id="statusSel" class="sz-input">
            <option value="">全部状态</option>
            <option value="DRAFT">草稿</option>
            <option value="PENDING_ACCEPT">待接收</option>
            <option value="WAIT_START">待开始</option>
            <option value="RUNNING">进行中</option>
            <option value="WAIT_CHECK">待验收</option>
            <option value="NEED_FIX">需补正</option>
            <option value="COMPLETED">已完成</option>
            <option value="CANCELLED">已取消</option>
            <option value="REJECTED">已拒收</option>
        </select>
        <select id="execSel" class="sz-input">
            <option value="">全部方式</option>
            <option value="GROUND">地面走查</option>
            <option value="UAV">无人机巡查</option>
        </select>
        <select id="prioritySel" class="sz-input">
            <option value="">全部优先级</option>
            <option value="HIGH">高</option>
            <option value="MEDIUM">中</option>
            <option value="LOW">低</option>
        </select>
        <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        <button class="layui-btn layui-btn-normal" id="btnAdd">新建任务</button>
        <button class="layui-btn layui-btn-danger" id="btnBatch">批量删除</button>
        <button class="layui-btn layui-btn-primary" id="btnExport">导出 CSV</button>
        <span class="sz-tip">勾选后批量删除；进行中的任务需先取消。</span>
    </div>
    <table id="taskTable" lay-filter="taskTable"></table>
</div>

<script type="text/html" id="taskBar">
    <a class="layui-btn layui-btn-xs" lay-event="detail">详情</a>
    <a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="edit">编辑</a>
    <a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="publish">发布</a>
    <a class="layui-btn layui-btn-xs layui-btn-primary" lay-event="assign">分派</a>
    <a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>
</script>

<script>
    layui.use(['table', 'layer', 'form'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;

        function where() {
            return {
                keyword: $('#kw').val(), status: $('#statusSel').val(), execType: $('#execSel').val(),
                priority: $('#prioritySel').val(), pageNum: 1
            };
        }

        table.render({
            elem: '#taskTable', url: sz.ctx + '/wk/task/page', page: true, limit: 10,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            text: {none: '暂无任务数据'},
            parseData: sz.tableData,
            cols: [[
                {type: 'checkbox', fixed: 'left'},
                {field: 'taskNo', title: '任务编号', width: 130},
                {field: 'taskName', title: '任务名称', width: 200},
                {field: 'workareaName', title: '作业区', width: 150, templet: function (d) {
                    return d.workareaName || ('#' + d.workareaId);
                }},
                {field: 'execTypeText', title: '方式', width: 110},
                {field: 'priorityText', title: '优先级', width: 80},
                {field: 'executorName', title: '执行人', width: 100, templet: function (d) {
                    return d.executorName || '未分派';
                }},
                {field: 'statusText', title: '状态', width: 100},
                {field: 'pointDone', title: '点位进度', width: 110, templet: function (d) {
                    return (d.pointDone || 0) + ' / ' + (d.pointTotal || 0);
                }},
                {field: 'photoTotal', title: '照片', width: 80},
                {field: 'startTime', title: '计划开始', width: 170},
                {field: 'endTime', title: '计划结束', width: 170},
                {title: '操作', width: 300, fixed: 'right', toolbar: '#taskBar'}
            ]]
        });

        function reload() {
            table.reload('taskTable', {where: where()});
        }

        $('#btnSearch').on('click', reload);
        $('#btnAdd').on('click', function () {
            location.href = sz.ctx + '/wk/task/form';
        });
        $('#btnExport').on('click', function () {
            var q = $.param(where());
            location.href = sz.ctx + '/wk/task/export?' + q;
        });

        $('#btnBatch').on('click', function () {
            var checked = table.checkStatus('taskTable');
            if (!checked.data.length) {
                layer.msg('请先勾选要删除的任务');
                return;
            }
            var ids = checked.data.map(function (row) { return row.id; });
            layer.confirm('确定删除选中的 ' + ids.length + ' 项任务？', function (index) {
                sz.ajax({
                    url: sz.ctx + '/wk/task/batchRemove', data: {ids: ids},
                    success: function (res) {
                        layer.msg('成功 ' + res.successCount + ' 项，失败 ' + res.failCount + ' 项');
                        layer.close(index);
                        reload();
                    }
                });
            });
        });

        function assignDialog(id) {
            layer.prompt({title: '输入执行人用户主键', formType: 0}, function (value, index) {
                sz.ajax({
                    url: sz.ctx + '/wk/task/assign', data: {id: id, executorId: value},
                    success: function () { layer.msg('分派成功'); layer.close(index); reload(); }
                });
            });
        }

        table.on('tool(taskTable)', function (obj) {
            var id = obj.data.id;
            if (obj.event === 'detail') {
                location.href = sz.ctx + '/wk/task/detailView?id=' + id;
            } else if (obj.event === 'edit') {
                location.href = sz.ctx + '/wk/task/form?id=' + id;
            } else if (obj.event === 'assign') {
                assignDialog(id);
            } else if (obj.event === 'publish') {
                sz.ajax({
                    url: sz.ctx + '/wk/task/publish', data: {id: id},
                    success: function () { layer.msg('已发布'); reload(); }
                });
            } else if (obj.event === 'del') {
                layer.confirm('确定删除该任务？', function (index) {
                    sz.ajax({
                        url: sz.ctx + '/wk/task/remove', data: {id: id},
                        success: function () { layer.msg('已删除'); layer.close(index); reload(); }
                    });
                });
            }
        });
    });
</script>
<jsp:include page="../../common/footer.jsp"/>
