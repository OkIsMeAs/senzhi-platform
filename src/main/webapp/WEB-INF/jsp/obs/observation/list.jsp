<%@ page pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="观察记录"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="野外作业 / 观察记录"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <input type="text" id="kw" placeholder="编号、物种或备注" class="layui-input sz-input">
        <select id="statusSel" class="sz-input">
            <option value="">全部状态</option>
            <option value="DRAFT">草稿</option>
            <option value="SUBMITTED">已提交</option>
            <option value="NEED_FIX">需补正</option>
            <option value="APPROVED">已通过</option>
        </select>
        <select id="sourceSel" class="sz-input">
            <option value="">全部来源</option>
            <option value="FIELD">现场采集</option>
            <option value="IDENTIFY">识图转存</option>
            <option value="AUDIO">声音转存</option>
        </select>
        <select id="identifySel" class="sz-input">
            <option value="">全部鉴定状态</option>
            <option value="PENDING">待鉴定</option>
            <option value="IDENTIFIED">已鉴定</option>
        </select>
        <input type="text" id="taskId" placeholder="任务主键" class="layui-input sz-input">
        <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        <button class="layui-btn layui-btn-normal" id="btnAdd">新增记录</button>
        <button class="layui-btn layui-btn-danger" id="btnBatch">批量删除</button>
        <button class="layui-btn layui-btn-primary" id="btnExport">导出 CSV</button>
        <a class="sz-link" href="${pageContext.request.contextPath}/obs/jdbcDemo">JDBC 练习页</a>
    </div>
    <table id="obsTable" lay-filter="obsTable"></table>
</div>

<script type="text/html" id="obsBar">
    <a class="layui-btn layui-btn-xs" lay-event="detail">详情</a>
    <a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="edit">编辑</a>
    <a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="submit">提交</a>
    <a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>
</script>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;

        function argOf(name) {
            var match = new RegExp('[?&]' + name + '=([^&]*)').exec(location.search);
            return match ? decodeURIComponent(match[1]) : '';
        }

        $('#taskId').val(argOf('taskId'));

        function where() {
            return {
                keyword: $('#kw').val(), status: $('#statusSel').val(), sourceType: $('#sourceSel').val(),
                identifyStatus: $('#identifySel').val(), taskId: $('#taskId').val(), pageNum: 1
            };
        }

        table.render({
            elem: '#obsTable', url: sz.ctx + '/obs/observation/page', page: true, limit: 10,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            text: {none: '暂无观察记录'},
            parseData: sz.tableData,
            cols: [[
                {type: 'checkbox', fixed: 'left'},
                {field: 'obsNo', title: '观察编号', width: 120},
                {field: 'speciesName', title: '物种', width: 150, templet: function (d) {
                    return d.speciesCnName || d.speciesName || '待鉴定';
                }},
                {field: 'observeTime', title: '观察时间', width: 170},
                {field: 'longitude', title: '经度', width: 120},
                {field: 'latitude', title: '纬度', width: 110},
                {field: 'quantity', title: '数量', width: 70},
                {field: 'sourceTypeText', title: '来源', width: 100},
                {field: 'identifyStatus', title: '鉴定', width: 100},
                {field: 'statusText', title: '状态', width: 100},
                {field: 'observerName', title: '记录人', width: 100},
                {field: 'taskNo', title: '任务', width: 140},
                {title: '操作', width: 260, fixed: 'right', toolbar: '#obsBar'}
            ]]
        });

        function reload() {
            table.reload('obsTable', {where: where()});
        }

        $('#btnSearch').on('click', reload);
        $('#btnAdd').on('click', function () {
            location.href = sz.ctx + '/obs/observation/form';
        });
        $('#btnExport').on('click', function () {
            location.href = sz.ctx + '/obs/observation/export?' + $.param(where());
        });

        $('#btnBatch').on('click', function () {
            var checked = table.checkStatus('obsTable');
            if (!checked.data.length) {
                layer.msg('请先勾选要删除的记录');
                return;
            }
            var ids = checked.data.map(function (row) { return row.id; });
            layer.confirm('确定删除选中的 ' + ids.length + ' 项记录？', function (index) {
                sz.ajax({
                    url: sz.ctx + '/obs/observation/batchRemove', data: {ids: ids},
                    success: function (res) {
                        layer.msg('成功 ' + res.successCount + ' 项，失败 ' + res.failCount + ' 项');
                        layer.close(index);
                        reload();
                    }
                });
            });
        });

        table.on('tool(obsTable)', function (obj) {
            var id = obj.data.id;
            if (obj.event === 'detail') {
                location.href = sz.ctx + '/obs/observation/detailView?id=' + id;
            } else if (obj.event === 'edit') {
                location.href = sz.ctx + '/obs/observation/form?id=' + id;
            } else if (obj.event === 'submit') {
                sz.ajax({
                    url: sz.ctx + '/obs/observation/submit', data: {id: id},
                    success: function () { layer.msg('已提交'); reload(); }
                });
            } else if (obj.event === 'del') {
                layer.confirm('确定删除该记录？', function (index) {
                    sz.ajax({
                        url: sz.ctx + '/obs/observation/remove', data: {id: id},
                        success: function () { layer.msg('已删除'); layer.close(index); reload(); }
                    });
                });
            }
        });
    });
</script>
<jsp:include page="../../common/footer.jsp"/>
