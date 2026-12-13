<%@ page pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="无人机架次"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="野外作业 / 无人机架次"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <input type="text" id="kw" placeholder="架次号或无人机编号" class="layui-input sz-input">
        <input type="text" id="taskId" placeholder="任务主键" class="layui-input sz-input">
        <select id="statusSel" class="sz-input">
            <option value="">全部状态</option>
            <option value="PLANNED">已计划</option>
            <option value="DONE">已完成</option>
            <option value="CANCELLED">已取消</option>
        </select>
        <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        <button class="layui-btn layui-btn-danger" id="btnBatch">批量删除</button>
        <span class="sz-tip">架次登记在任务详情页完成；已完成任务的架次不可删除。</span>
    </div>
    <table id="sortieTable" lay-filter="sortieTable"></table>
</div>

<script type="text/html" id="sortieBar">
    <a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="done">标记完成</a>
    <a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>
</script>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;

        function where() {
            return {keyword: $('#kw').val(), taskId: $('#taskId').val(), status: $('#statusSel').val(), pageNum: 1};
        }

        table.render({
            elem: '#sortieTable', url: sz.ctx + '/wk/sortie/page', page: true, limit: 10,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            text: {none: '暂无架次数据'},
            parseData: sz.tableData,
            cols: [[
                {type: 'checkbox', fixed: 'left'},
                {field: 'taskNo', title: '任务编号', width: 140},
                {field: 'sortieNo', title: '架次号', width: 110},
                {field: 'droneNo', title: '无人机', width: 130},
                {field: 'pilotName', title: '飞手', width: 100, templet: function (d) {
                    return d.pilotName || ('#' + d.pilotId);
                }},
                {field: 'takeoffTime', title: '起飞', width: 170},
                {field: 'landingTime', title: '降落', width: 170},
                {field: 'durationMin', title: '时长(分)', width: 100},
                {field: 'photoCount', title: '照片', width: 80},
                {field: 'statusText', title: '状态', width: 100},
                {field: 'coverageDesc', title: '覆盖说明'},
                {title: '操作', width: 180, fixed: 'right', toolbar: '#sortieBar'}
            ]]
        });

        function reload() {
            table.reload('sortieTable', {where: where()});
        }

        $('#btnSearch').on('click', reload);

        $('#btnBatch').on('click', function () {
            var checked = table.checkStatus('sortieTable');
            if (!checked.data.length) {
                layer.msg('请先勾选要删除的架次');
                return;
            }
            var ids = checked.data.map(function (row) { return row.id; });
            layer.confirm('确定删除选中的 ' + ids.length + ' 项架次？', function (index) {
                sz.ajax({
                    url: sz.ctx + '/wk/sortie/batchRemove', data: {ids: ids},
                    success: function (res) {
                        layer.msg('成功 ' + res.successCount + ' 项，失败 ' + res.failCount + ' 项');
                        layer.close(index);
                        reload();
                    }
                });
            });
        });

        table.on('tool(sortieTable)', function (obj) {
            var id = obj.data.id;
            if (obj.event === 'done') {
                sz.ajax({
                    url: sz.ctx + '/wk/sortie/updateStatus', data: {id: id, status: 'DONE'},
                    success: function () { layer.msg('已标记完成'); reload(); }
                });
            } else if (obj.event === 'del') {
                layer.confirm('确定删除该架次？', function (index) {
                    sz.ajax({
                        url: sz.ctx + '/wk/sortie/remove', data: {id: id},
                        success: function () { layer.msg('已删除'); layer.close(index); reload(); }
                    });
                });
            }
        });
    });
</script>
<jsp:include page="../../common/footer.jsp"/>
