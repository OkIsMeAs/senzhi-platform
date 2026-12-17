<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="社区交流"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="社区交流 / 帖子列表"/></jsp:include>

<div class="sz-panel">
    <div class="layui-tab layui-tab-brief" lay-filter="postTab">
        <ul class="layui-tab-title">
            <li class="layui-this">全部帖子</li>
            <li>我的帖子</li>
        </ul>
        <div class="layui-tab-content">
            <div class="layui-tab-item layui-show">
                <div class="sz-toolbar">
                    <input type="text" id="kw" placeholder="标题或正文" class="layui-input sz-input">
                    <select id="catSel" class="sz-input">
                        <option value="">全部分类</option>
                        <option value="SCIENCE">科普分享</option><option value="OBSERVE">观察分享</option>
                        <option value="IDENTIFY">识别交流</option><option value="OTHER">其他</option>
                    </select>
                    <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
                    <button class="layui-btn layui-btn-normal" id="btnAdd">我要发帖</button>
                </div>
                <table id="postTable" lay-filter="postTable"></table>
            </div>
            <div class="layui-tab-item">
                <div class="sz-toolbar">
                    <span style="color:var(--muted)">我的草稿、待审与已发布帖子，草稿与退回状态可编辑后重新提交。</span>
                </div>
                <table id="myTable" lay-filter="myTable"></table>
            </div>
        </div>
    </div>
</div>

<script>
    layui.use(['table', 'layer', 'element'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;
        layui.element.init();
        var catText = {SCIENCE: '科普分享', OBSERVE: '观察分享', IDENTIFY: '识别交流', OTHER: '其他'};
        var statusText = {DRAFT: '草稿', PENDING: '待审核', PUBLISHED: '已发布', RETURNED: '退回修改', OFFLINE: '已下架'};

        function parse(res) {
            return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                data: res.data ? res.data.list : []};
        }

        table.render({
            elem: '#postTable', url: sz.ctx + '/cm/post/page', page: true, limit: 10,
            headers: {'X-Requested-With': 'XMLHttpRequest'}, parseData: parse,
            cols: [[
                {field: 'title', title: '标题', width: 280},
                {field: 'category', title: '分类', width: 110, templet: function (d) { return catText[d.category] || d.category; }},
                {field: 'authorName', title: '作者', width: 110},
                {field: 'likeCount', title: '赞', width: 80},
                {field: 'commentCount', title: '评论', width: 80},
                {field: 'viewCount', title: '浏览', width: 80},
                {field: 'publishTime', title: '发布时间', width: 170},
                {title: '操作', width: 150, templet: function (d) {
                    return '<a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="detail">查看</a>';
                }}
            ]]
        });

        table.render({
            elem: '#myTable', url: sz.ctx + '/cm/post/mine', page: true, limit: 10,
            headers: {'X-Requested-With': 'XMLHttpRequest'}, parseData: parse,
            cols: [[
                {field: 'title', title: '标题', width: 260},
                {field: 'category', title: '分类', width: 110, templet: function (d) { return catText[d.category] || d.category; }},
                {field: 'status', title: '状态', width: 110, templet: function (d) { return statusText[d.status] || d.status; }},
                {field: 'auditOpinion', title: '审核意见', width: 200},
                {field: 'updateTime', title: '更新时间', width: 170},
                {title: '操作', width: 260, templet: function (d) {
                    var html = '<a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="detail">查看</a>';
                    if (d.status === 'DRAFT' || d.status === 'RETURNED') {
                        html += '<a class="layui-btn layui-btn-xs" lay-event="edit">编辑</a>'
                            + '<a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="submit">提交审核</a>';
                    }
                    html += '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>';
                    return html;
                }}
            ]]
        });

        $('#btnSearch').on('click', function () {
            table.reload('postTable', {where: {keyword: $('#kw').val(), category: $('#catSel').val(), pageNum: 1}});
        });

        function openForm(row) {
            row = row || {};
            var cats = '';
            Object.keys(catText).forEach(function (k) {
                cats += '<option value="' + k + '"' + (row.category === k ? ' selected' : '') + '>' + catText[k] + '</option>';
            });
            var html = '<form class="layui-form sz-dialog" id="postForm" style="padding:16px 20px">'
                + '<div class="layui-form-item"><label class="layui-form-label">标题</label>'
                + '<div class="layui-input-block"><input name="title" value="' + (row.title || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">分类</label>'
                + '<div class="layui-input-block"><select name="category">' + cats + '</select></div></div>'
                + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">正文</label>'
                + '<div class="layui-input-block"><textarea name="content" class="layui-textarea" style="height:220px">'
                + (row.content || '') + '</textarea></div></div>'
                + '</form>';
            layer.open({
                type: 1, title: row.id ? '编辑帖子' : '发布帖子', area: ['720px', '560px'], content: html,
                btn: ['保存草稿', '取消'],
                yes: function (index, layero) {
                    var data = {};
                    layero.find('#postForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                    data.id = row.id || '';
                    sz.ajax({url: sz.ctx + '/cm/post/save', data: data, success: function () {
                        layer.msg('已保存为草稿'); layer.close(index);
                        table.reload('postTable'); table.reload('myTable');
                    }});
                }
            });
        }

        $('#btnAdd').on('click', function () { openForm(null); });

        function detail(id) { location.href = sz.ctx + '/cm/post/detailView?id=' + id; }

        table.on('tool(postTable)', function (obj) {
            if (obj.event === 'detail') { detail(obj.data.id); }
        });

        table.on('tool(myTable)', function (obj) {
            var d = obj.data;
            if (obj.event === 'detail') { detail(d.id); }
            if (obj.event === 'edit') { openForm(d); }
            if (obj.event === 'submit') {
                sz.ajax({url: sz.ctx + '/cm/post/submit', data: {id: d.id}, success: function () {
                    layer.msg('已提交审核'); table.reload('myTable');
                }});
            }
            if (obj.event === 'del') {
                layer.confirm('确定删除该帖子？', function (index) {
                    sz.ajax({url: sz.ctx + '/cm/post/remove', data: {id: d.id}, success: function () {
                        layer.msg('已删除'); layer.close(index); table.reload('myTable');
                    }});
                });
            }
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
