<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="公告管理"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="系统管理 / 公告管理"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <input type="text" id="kw" placeholder="公告标题" class="layui-input sz-input">
        <select id="statusSel" class="sz-input">
            <option value="">全部状态</option>
            <option value="DRAFT">草稿</option>
            <option value="PUBLISHED">已发布</option>
            <option value="OFFLINE">已下线</option>
        </select>
        <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        <button class="layui-btn layui-btn-normal" id="btnAdd">新增公告</button>
    </div>
    <table id="noticeTable" lay-filter="noticeTable"></table>
</div>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;

        table.render({
            elem: '#noticeTable', url: sz.ctx + '/sys/notice/page', page: true, limit: 10,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            parseData: function (res) {
                return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : []};
            },
            cols: [[
                {field: 'title', title: '标题', width: 260},
                {field: 'scope', title: '范围', width: 90},
                {field: 'status', title: '状态', width: 100},
                {field: 'isTop', title: '置顶', width: 80},
                {field: 'publishTime', title: '发布时间', width: 170},
                {title: '操作', width: 240, templet: function () {
                    return '<a class="layui-btn layui-btn-xs" lay-event="edit">编辑</a>'
                        + '<a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="publish">发布</a>'
                        + '<a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="offline">下线</a>'
                        + '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>';
                }}
            ]]
        });

        function reload() {
            table.reload('noticeTable', {where: {
                keyword: $('#kw').val(), status: $('#statusSel').val(), pageNum: 1
            }});
        }
        $('#btnSearch').on('click', reload);

        function openForm(row) {
            row = row || {};
            var html = '<form class="layui-form sz-dialog" id="noticeForm">'
                + '<div class="layui-form-item"><label class="layui-form-label">标题</label>'
                + '<div class="layui-input-block"><input name="title" value="' + (row.title || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">范围</label>'
                + '<div class="layui-input-block"><select name="scope">'
                + '<option value="ALL">全站</option><option value="ORG">指定单位</option><option value="ROLE">指定角色</option>'
                + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">置顶</label>'
                + '<div class="layui-input-block"><select name="isTop">'
                + '<option value="0">否</option><option value="1">是</option></select></div></div>'
                + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">正文</label>'
                + '<div class="layui-input-block"><textarea name="content" class="layui-textarea" style="height:180px">'
                + (row.content || '') + '</textarea></div></div>'
                + '</form>';
            layer.open({
                type: 1, title: row.id ? '编辑公告' : '新增公告', area: ['640px', '520px'], content: html,
                btn: ['保存', '取消'],
                yes: function (index, layero) {
                    var data = {};
                    layero.find('#noticeForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                    data.id = row.id;
                    sz.ajax({
                        url: sz.ctx + '/sys/notice/save', data: data,
                        success: function () { layer.msg('保存成功'); layer.close(index); reload(); }
                    });
                }
            });
        }

        $('#btnAdd').on('click', function () { openForm(null); });

        table.on('tool(noticeTable)', function (obj) {
            var id = obj.data.id;
            if (obj.event === 'edit') {
                sz.ajax({
                    url: sz.ctx + '/sys/notice/detail', type: 'get', data: {id: id},
                    success: function (detail) { openForm(detail); }
                });
            }
            if (obj.event === 'publish') {
                sz.ajax({url: sz.ctx + '/sys/notice/updateStatus', data: {id: id, status: 'PUBLISHED'},
                    success: function () { layer.msg('已发布'); reload(); }});
            }
            if (obj.event === 'offline') {
                sz.ajax({url: sz.ctx + '/sys/notice/updateStatus', data: {id: id, status: 'OFFLINE'},
                    success: function () { layer.msg('已下线'); reload(); }});
            }
            if (obj.event === 'del') {
                layer.confirm('确定删除该公告？', function (index) {
                    sz.ajax({url: sz.ctx + '/sys/notice/remove', data: {id: id},
                        success: function () { layer.msg('已删除'); layer.close(index); reload(); }});
                });
            }
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
