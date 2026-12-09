<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="问答样例"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="智能问答 / 问答样例"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <input type="text" id="kw" placeholder="关键词或问题" class="layui-input sz-input">
        <select id="topicSel" class="sz-input">
            <option value="">全部主题</option>
            <option value="SPECIES">物种认识</option><option value="PHOTO">影像采集</option>
            <option value="OBSERVE">观察记录</option><option value="PLATFORM">平台操作</option>
        </select>
        <select id="statusSel" class="sz-input">
            <option value="">全部状态</option><option value="ENABLED">启用</option><option value="DISABLED">停用</option>
        </select>
        <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        <button class="layui-btn layui-btn-normal" id="btnAdd">新增样例</button>
    </div>
    <table id="faqTable" lay-filter="faqTable"></table>
</div>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;
        var topicText = {SPECIES: '物种认识', PHOTO: '影像采集', OBSERVE: '观察记录', PLATFORM: '平台操作'};

        table.render({
            elem: '#faqTable', url: sz.ctx + '/qa/faq/page', page: true, limit: 10,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            parseData: function (res) {
                return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : []};
            },
            cols: [[
                {field: 'id', title: 'ID', width: 70},
                {field: 'topic', title: '主题', width: 110, templet: function (d) { return topicText[d.topic] || d.topic; }},
                {field: 'keywords', title: '关键词', width: 200},
                {field: 'questionTpl', title: '问题模板'},
                {field: 'speciesName', title: '绑定物种', width: 130},
                {field: 'hitCount', title: '命中', width: 80},
                {field: 'status', title: '状态', width: 90, templet: function (d) {
                    return d.status === 'ENABLED' ? '启用' : '停用';
                }},
                {title: '操作', width: 230, templet: function () {
                    return '<a class="layui-btn layui-btn-xs" lay-event="edit">编辑</a>'
                        + '<a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="toggle">启停</a>'
                        + '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>';
                }}
            ]]
        });

        $('#btnSearch').on('click', function () {
            table.reload('faqTable', {where: {keyword: $('#kw').val(), topic: $('#topicSel').val(),
                status: $('#statusSel').val(), pageNum: 1}});
        });

        function openForm(row) {
            row = row || {};
            var topics = '', statuses = '';
            Object.keys(topicText).forEach(function (k) {
                topics += '<option value="' + k + '"' + (row.topic === k ? ' selected' : '') + '>' + topicText[k] + '</option>';
            });
            ['ENABLED', 'DISABLED'].forEach(function (s) {
                statuses += '<option value="' + s + '"' + (row.status === s ? ' selected' : '') + '>'
                    + (s === 'ENABLED' ? '启用' : '停用') + '</option>';
            });
            var html = '<form class="layui-form sz-dialog" id="faqForm" style="padding:16px 20px">'
                + '<div class="layui-form-item"><label class="layui-form-label">主题</label>'
                + '<div class="layui-input-block"><select name="topic">' + topics + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">关键词</label>'
                + '<div class="layui-input-block"><input name="keywords" value="' + (row.keywords || '')
                + '" class="layui-input" placeholder="英文逗号分隔，如：鸟,羽毛,鸣叫"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">问题模板</label>'
                + '<div class="layui-input-block"><input name="questionTpl" value="' + (row.questionTpl || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">答案模板</label>'
                + '<div class="layui-input-block"><textarea name="answerTpl" class="layui-textarea" style="height:140px">'
                + (row.answerTpl || '') + '</textarea></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">状态</label>'
                + '<div class="layui-input-block"><select name="status">' + statuses + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">排序</label>'
                + '<div class="layui-input-block"><input name="sortNo" value="' + (row.sortNo || 0) + '" class="layui-input"></div></div>'
                + '</form>';
            layer.open({
                type: 1, title: row.id ? '编辑样例' : '新增样例', area: ['660px', '560px'], content: html,
                btn: ['保存', '取消'],
                yes: function (index, layero) {
                    var data = {};
                    layero.find('#faqForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                    data.id = row.id || '';
                    sz.ajax({url: sz.ctx + '/qa/faq/save', data: data,
                        success: function () { layer.msg('保存成功'); layer.close(index); table.reload('faqTable'); }});
                }
            });
        }

        $('#btnAdd').on('click', function () { openForm(null); });

        table.on('tool(faqTable)', function (obj) {
            var d = obj.data;
            if (obj.event === 'edit') { openForm(d); }
            if (obj.event === 'toggle') {
                sz.ajax({url: sz.ctx + '/qa/faq/updateStatus',
                    data: {id: d.id, status: d.status === 'ENABLED' ? 'DISABLED' : 'ENABLED'},
                    success: function () { layer.msg('状态已更新'); table.reload('faqTable'); }});
            }
            if (obj.event === 'del') {
                layer.confirm('确定删除该样例？', function (index) {
                    sz.ajax({url: sz.ctx + '/qa/faq/remove', data: {id: d.id},
                        success: function () { layer.msg('已删除'); layer.close(index); table.reload('faqTable'); }});
                });
            }
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
