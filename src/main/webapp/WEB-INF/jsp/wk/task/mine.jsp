<%@ page pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="我的任务"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="野外作业 / 我的任务"/></jsp:include>

<%-- 野外队员专用：只列分派给本人的任务。管理端的任务管理页仍为 /wk/task，两者分开，互不影响权限口径 --%>
<div class="sz-panel">
    <div class="sz-toolbar">
        <span class="sz-tip">这里只显示分派给你的任务：接收后开始作业，成果提交后等待单位验收。</span>
        <button class="layui-btn sz-btn-primary" id="btnRefresh">刷新</button>
    </div>
    <table id="myTaskTable" lay-filter="myTaskTable"></table>
</div>

<script type="text/html" id="myBar">
    {{# if (d.status === 'PENDING_ACCEPT') { }}
    <a class="layui-btn layui-btn-xs" lay-event="accept">接收</a>
    <a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="reject">拒收</a>
    {{# } else if (d.status === 'WAIT_START' || d.status === 'NEED_FIX') { }}
    <a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="start">开始作业</a>
    {{# } else if (d.status === 'RUNNING') { }}
    <a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="submit">提交验收</a>
    {{# } }}
    <a class="layui-btn layui-btn-xs layui-btn-primary" lay-event="detail">详情</a>
</script>

<script>
    layui.use(['table', 'layer', 'jquery'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;

        function load() {
            sz.ajax({
                url: sz.ctx + '/wk/task/mine', type: 'get', data: {limit: 50},
                success: function (list) {
                    table.render({
                        elem: '#myTaskTable', data: list || [], page: false,
                        text: {none: '暂无分派给你的任务'},
                        cols: [[
                            {field: 'taskNo', title: '任务编号', width: 130},
                            {field: 'taskName', title: '任务名称', width: 220},
                            {field: 'workareaName', title: '作业区', width: 150, templet: function (d) {
                                return d.workareaName || ('#' + d.workareaId);
                            }},
                            {field: 'execTypeText', title: '方式', width: 110},
                            {field: 'priorityText', title: '优先级', width: 80},
                            {field: 'statusText', title: '状态', width: 100},
                            {field: 'pointDone', title: '点位进度', width: 110, templet: function (d) {
                                return (d.pointDone || 0) + ' / ' + (d.pointTotal || 0);
                            }},
                            {field: 'startTime', title: '计划开始', width: 170},
                            {field: 'endTime', title: '计划结束', width: 170},
                            {title: '操作', width: 200, fixed: 'right', toolbar: '#myBar'}
                        ]]
                    });
                }
            });
        }

        $('#btnRefresh').on('click', load);

        table.on('tool(myTaskTable)', function (obj) {
            var id = obj.data.id;
            if (obj.event === 'detail') {
                location.href = sz.ctx + '/wk/task/detailView?id=' + id;
                return;
            }
            if (obj.event === 'reject') {
                layer.confirm('确定拒收该任务？', function (index) {
                    sz.ajax({url: sz.ctx + '/wk/task/reject', data: {id: id},
                        success: function () { layer.msg('已拒收'); layer.close(index); load(); }});
                });
                return;
            }
            if (obj.event === 'submit') {
                layer.prompt({title: '如有异常情况请说明（可留空）', formType: 2}, function (value, index) {
                    sz.ajax({url: sz.ctx + '/wk/task/submit', data: {id: id, exceptionDesc: value},
                        success: function () { layer.msg('已提交验收'); layer.close(index); load(); }});
                });
                return;
            }
            var urls = {accept: '/wk/task/accept', start: '/wk/task/start'};
            if (urls[obj.event]) {
                sz.ajax({url: sz.ctx + urls[obj.event], data: {id: id},
                    success: function () { layer.msg('操作成功'); load(); }});
            }
        });

        load();
    });
</script>
<jsp:include page="../../common/footer.jsp"/>