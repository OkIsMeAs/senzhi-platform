<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="内容审核"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="社区交流 / 内容审核"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <input type="text" id="kw" placeholder="标题关键词" class="layui-input sz-input">
        <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        <span style="color:var(--muted);margin-left:8px">审核结果写入 cm_review 留痕，通过后自动发布时间并通知作者。</span>
    </div>
    <table id="reviewTable" lay-filter="reviewTable"></table>
</div>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;
        var catText = {SCIENCE: '科普分享', OBSERVE: '观察分享', IDENTIFY: '识别交流', OTHER: '其他'};

        var render = function () {
            table.render({
                elem: '#reviewTable', url: sz.ctx + '/cm/review/page', page: true, limit: 10,
                headers: {'X-Requested-With': 'XMLHttpRequest'},
                parseData: function (res) {
                    return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                        data: res.data ? res.data.list : []};
                },
                cols: [[
                    {field: 'id', title: 'ID', width: 70},
                    {field: 'title', title: '标题', width: 260},
                    {field: 'category', title: '分类', width: 110, templet: function (d) { return catText[d.category] || d.category; }},
                    {field: 'authorName', title: '作者', width: 110},
                    {field: 'updateTime', title: '提交时间', width: 170},
                    {title: '操作', width: 260, templet: function () {
                        return '<a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="view">查看</a>'
                            + '<a class="layui-btn layui-btn-xs" lay-event="pass">通过</a>'
                            + '<a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="return">退回</a>';
                    }}
                ]]
            });
        };
        render();

        $('#btnSearch').on('click', function () {
            table.reload('reviewTable', {where: {keyword: $('#kw').val(), pageNum: 1}});
        });

        function audit(id, result, title) {
            layer.prompt({title: title, formType: 2}, function (value, index) {
                sz.ajax({url: sz.ctx + '/cm/review/audit', data: {id: id, result: result, opinion: value},
                    success: function () {
                        layer.msg('审核完成'); layer.close(index); table.reload('reviewTable');
                    }});
            });
        }

        table.on('tool(reviewTable)', function (obj) {
            var d = obj.data;
            if (obj.event === 'view') {
                location.href = sz.ctx + '/cm/post/detailView?id=' + d.id;
            }
            if (obj.event === 'pass') { audit(d.id, 'PASS', '审核意见（通过）'); }
            if (obj.event === 'return') { audit(d.id, 'RETURN', '退回原因'); }
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
