<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="我的通知"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="消息中心 / 我的通知"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <select id="readSel" class="sz-input">
            <option value="">全部通知</option>
            <option value="0">未读</option>
            <option value="1">已读</option>
        </select>
        <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        <button class="layui-btn layui-btn-normal" id="btnReadAll">全部标记已读</button>
        <button class="layui-btn layui-btn-danger" id="btnBatchDel">批量删除</button>
        <span id="unreadTip" style="color:var(--danger);margin-left:12px"></span>
    </div>
    <table id="noticeTable" lay-filter="noticeTable"></table>
</div>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;

        var render = function () {
            table.render({
                elem: '#noticeTable', url: sz.ctx + '/msg/notice/page', page: true, limit: 10,
                headers: {'X-Requested-With': 'XMLHttpRequest'},
                parseData: function (res) {
                    return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                        data: res.data ? res.data.list : []};
                },
                cols: [[
                    {type: 'checkbox', width: 50},
                    {field: 'title', title: '标题', width: 240, templet: function (d) {
                        return (d.isRead === 1 ? '' : '<span style="color:var(--danger)">[未读] </span>') + d.title;
                    }},
                    {field: 'content', title: '内容'},
                    {field: 'bizType', title: '类型', width: 160},
                    {field: 'createTime', title: '时间', width: 170},
                    {title: '操作', width: 190, templet: function (d) {
                        var html = '';
                        if (d.isRead === 0) { html += '<a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="read">标记已读</a>'; }
                        html += '<a class="layui-btn layui-btn-xs" lay-event="view">查看</a>'
                            + '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>';
                        return html;
                    }}
                ]]
            });
        };
        render();

        function refreshUnread() {
            sz.ajax({url: sz.ctx + '/msg/notice/unread', type: 'get', success: function (count) {
                $('#unreadTip').text(count > 0 ? '未读 ' + count + ' 条' : '');
            }});
        }
        refreshUnread();

        $('#btnSearch').on('click', function () {
            table.reload('noticeTable', {where: {isRead: $('#readSel').val(), pageNum: 1}});
            refreshUnread();
        });

        $('#btnReadAll').on('click', function () {
            sz.ajax({url: sz.ctx + '/msg/notice/readAll', success: function () {
                layer.msg('已全部标记为已读');
                table.reload('noticeTable');
                refreshUnread();
            }});
        });

        $('#btnBatchDel').on('click', function () {
            var rows = table.checkStatus('noticeTable').data;
            if (!rows.length) { layer.msg('请先勾选通知'); return; }
            var ids = rows.map(function (r) { return r.id; }).join(',');
            layer.confirm('确定删除选中的 ' + rows.length + ' 条通知？', function (index) {
                sz.ajax({url: sz.ctx + '/msg/notice/batchRemove', data: {ids: ids},
                    success: function () { layer.msg('已删除'); layer.close(index); table.reload('noticeTable'); refreshUnread(); }});
            });
        });

        table.on('tool(noticeTable)', function (obj) {
            var d = obj.data;
            if (obj.event === 'read') {
                sz.ajax({url: sz.ctx + '/msg/notice/read', data: {id: d.id},
                    success: function () { table.reload('noticeTable'); refreshUnread(); }});
            }
            if (obj.event === 'view') {
                if (d.isRead === 0) {
                    sz.ajax({url: sz.ctx + '/msg/notice/read', data: {id: d.id}, success: refreshUnread});
                }
                layer.alert(d.content, {title: d.title, area: ['620px', '400px']});
            }
            if (obj.event === 'del') {
                layer.confirm('确定删除该通知？', function (index) {
                    sz.ajax({url: sz.ctx + '/msg/notice/remove', data: {id: d.id},
                        success: function () { layer.msg('已删除'); layer.close(index); table.reload('noticeTable'); refreshUnread(); }});
                });
            }
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
