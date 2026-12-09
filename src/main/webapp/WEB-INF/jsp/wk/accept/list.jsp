<%@ page pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="成果验收"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="野外作业 / 成果验收"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <input type="text" id="taskId" placeholder="任务主键" class="layui-input sz-input">
        <select id="resultSel" class="sz-input">
            <option value="">全部结论</option>
            <option value="PASS">通过</option>
            <option value="FAIL">不通过</option>
        </select>
        <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        <button class="layui-btn layui-btn-danger" id="btnBatch">批量删除</button>
        <span class="sz-tip">不通过必须填写原因；验收后任务自动转为已完成或需补正。</span>
    </div>
    <table id="acceptTable" lay-filter="acceptTable"></table>
</div>

<script type="text/html" id="acceptBar">
    <a class="layui-btn layui-btn-xs" lay-event="pass">通过</a>
    <a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="fail">不通过</a>
    <a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>
</script>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;

        function where() {
            return {taskId: $('#taskId').val(), checkResult: $('#resultSel').val(), pageNum: 1};
        }

        table.render({
            elem: '#acceptTable', url: sz.ctx + '/wk/accept/page', page: true, limit: 10,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            text: {none: '暂无验收记录'},
            parseData: sz.tableData,
            cols: [[
                {type: 'checkbox', fixed: 'left'},
                {field: 'taskNo', title: '任务编号', width: 140},
                {field: 'roundNo', title: '轮次', width: 80},
                {field: 'submitterName', title: '提交人', width: 110, templet: function (d) {
                    return d.submitterName || ('#' + d.submitterId);
                }},
                {field: 'submitTime', title: '提交时间', width: 170},
                {field: 'checkerName', title: '验收人', width: 110},
                {field: 'checkResultText', title: '结论', width: 100},
                {field: 'checkOpinion', title: '验收意见', width: 220},
                {field: 'pointDone', title: '完成点位', width: 100, templet: function (d) {
                    return d.pointDone + ' / ' + d.pointTotal;
                }},
                {field: 'photoTotal', title: '照片', width: 80},
                {field: 'exceptionDesc', title: '例外说明'},
                {title: '操作', width: 220, fixed: 'right', toolbar: '#acceptBar'}
            ]]
        });

        function reload() {
            table.reload('acceptTable', {where: where()});
        }

        $('#btnSearch').on('click', reload);

        $('#btnBatch').on('click', function () {
            var checked = table.checkStatus('acceptTable');
            if (!checked.data.length) {
                layer.msg('请先勾选要删除的记录');
                return;
            }
            var ids = checked.data.map(function (row) { return row.id; });
            layer.confirm('确定删除选中的 ' + ids.length + ' 项验收记录？', function (index) {
                sz.ajax({
                    url: sz.ctx + '/wk/accept/batchRemove', data: {ids: ids},
                    success: function (res) {
                        layer.msg('成功 ' + res.successCount + ' 项，失败 ' + res.failCount + ' 项');
                        layer.close(index);
                        reload();
                    }
                });
            });
        });

        table.on('tool(acceptTable)', function (obj) {
            var id = obj.data.id;
            if (obj.event === 'pass') {
                sz.ajax({
                    url: sz.ctx + '/wk/accept/check', data: {id: id, checkResult: 'PASS'},
                    success: function () { layer.msg('验收通过'); reload(); }
                });
            } else if (obj.event === 'fail') {
                layer.prompt({title: '请填写不通过原因'}, function (value, index) {
                    sz.ajax({
                        url: sz.ctx + '/wk/accept/check',
                        data: {id: id, checkResult: 'FAIL', checkOpinion: value},
                        success: function () { layer.msg('已退回补正'); layer.close(index); reload(); }
                    });
                });
            } else if (obj.event === 'del') {
                layer.confirm('确定删除该验收记录？', function (index) {
                    sz.ajax({
                        url: sz.ctx + '/wk/accept/remove', data: {id: id},
                        success: function () { layer.msg('已删除'); layer.close(index); reload(); }
                    });
                });
            }
        });
    });
</script>
<jsp:include page="../../common/footer.jsp"/>
