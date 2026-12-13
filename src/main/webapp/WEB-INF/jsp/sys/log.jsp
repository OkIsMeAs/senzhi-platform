<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="操作日志"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="系统管理 / 操作日志"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <input type="text" id="moduleCode" placeholder="模块，如 sys" class="layui-input sz-input">
        <input type="text" id="operatorName" placeholder="操作人" class="layui-input sz-input">
        <select id="resultSel" class="sz-input">
            <option value="">全部结果</option>
            <option value="SUCCESS">成功</option>
            <option value="FAIL">失败</option>
        </select>
        <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        <span class="sz-tip">日志只读，不提供删除入口</span>
    </div>
    <table id="logTable" lay-filter="logTable"></table>
</div>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;

        table.render({
            elem: '#logTable', url: sz.ctx + '/sys/log/page', page: true, limit: 15,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            parseData: function (res) {
                return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : []};
            },
            cols: [[
                {type: 'checkbox', fixed: 'left'},
                {field: 'moduleCode', title: '模块', width: 80},
                {field: 'action', title: '动作', width: 140},
                {field: 'operatorName', title: '操作人', width: 110},
                {field: 'roleCode', title: '执行身份', width: 140},
                {field: 'requestUri', title: '请求地址', width: 240},
                {field: 'result', title: '结果', width: 90},
                {field: 'costMs', title: '耗时(ms)', width: 90},
                {field: 'ip', title: 'IP', width: 130},
                {field: 'createTime', title: '时间', width: 170}
            ]]
        });

        <%-- 日志只读：批量动作只提供“导出所选”，不提供删除或改状态 --%>
        sz.batch.bind({
            tableId: 'logTable', filter: 'logTable',
            buttons: [
                {label: '导出所选', download: '/sys/log/export'}
            ]
        });

        $('#btnSearch').on('click', function () {
            table.reload('logTable', {where: {
                moduleCode: $('#moduleCode').val(), operatorName: $('#operatorName').val(),
                result: $('#resultSel').val(), pageNum: 1
            }});
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
