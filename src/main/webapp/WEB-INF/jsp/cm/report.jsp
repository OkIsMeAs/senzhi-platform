<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="举报处理"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="社区交流 / 举报处理"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <select id="typeSel" class="sz-input">
            <option value="">全部对象</option><option value="POST">帖子</option><option value="COMMENT">评论</option>
        </select>
        <select id="statusSel" class="sz-input">
            <option value="">全部状态</option><option value="PENDING">待处理</option>
            <option value="HANDLED">已处理</option><option value="REJECTED">不予受理</option>
        </select>
        <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        <span id="pendingTip" style="color:var(--danger);margin-left:12px"></span>
    </div>
    <table id="reportTable" lay-filter="reportTable"></table>
</div>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;

        table.render({
            elem: '#reportTable', url: sz.ctx + '/cm/report/page', page: true, limit: 10,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            parseData: function (res) {
                return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : []};
            },
            cols: [[
                {field: 'id', title: 'ID', width: 70},
                {field: 'targetType', title: '对象', width: 90, templet: function (d) {
                    return d.targetType === 'POST' ? '帖子' : '评论';
                }},
                {field: 'targetId', title: '对象ID', width: 90},
                {field: 'reason', title: '原因', width: 120},
                {field: 'content', title: '补充说明'},
                {field: 'reporterName', title: '举报人', width: 110},
                {field: 'status', title: '状态', width: 100},
                {field: 'handleOpinion', title: '处理意见', width: 180},
                {title: '操作', width: 220, templet: function (d) {
                    if (d.status !== 'PENDING') { return '<span style="color:var(--muted)">已处理</span>'; }
                    return '<a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="handle">违规成立</a>'
                        + '<a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="reject">不予受理</a>';
                }}
            ]]
        });

        sz.ajax({url: sz.ctx + '/cm/report/pendingCount', type: 'get', success: function (c) {
            $('#pendingTip').text(c > 0 ? '待处理 ' + c + ' 条' : '');
        }});

        $('#btnSearch').on('click', function () {
            table.reload('reportTable', {where: {targetType: $('#typeSel').val(), status: $('#statusSel').val(), pageNum: 1}});
        });

        table.on('tool(reportTable)', function (obj) {
            var d = obj.data;
            if (obj.event !== 'handle' && obj.event !== 'reject') { return; }
            var status = obj.event === 'handle' ? 'HANDLED' : 'REJECTED';
            layer.prompt({title: '处理意见', formType: 2}, function (value, index) {
                sz.ajax({url: sz.ctx + '/cm/report/audit',
                    data: {id: d.id, status: status, opinion: value},
                    success: function () {
                        layer.msg('处理完成'); layer.close(index); table.reload('reportTable');
                        if (status === 'HANDLED' && d.targetType === 'POST') {
                            sz.ajax({url: sz.ctx + '/cm/review/audit',
                                data: {id: d.targetId, result: 'OFFLINE', opinion: '因违规举报成立，帖子下架'}});
                        }
                    }});
            });
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
