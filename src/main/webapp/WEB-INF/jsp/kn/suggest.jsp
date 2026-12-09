<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="物种建议"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="物种图鉴 / 物种建议"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <select id="statusSel" class="sz-input">
            <option value="">全部状态</option>
            <option value="PENDING">待审</option>
            <option value="APPROVED">已通过</option>
            <option value="REJECTED">已驳回</option>
        </select>
        <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        <button class="layui-btn layui-btn-normal" id="btnAdd">提交建议</button>
    </div>
    <table id="suggestTable" lay-filter="suggestTable"></table>
</div>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;

        table.render({
            elem: '#suggestTable', url: sz.ctx + '/kn/suggest/page', page: true, limit: 10,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            parseData: function (res) {
                return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : []};
            },
            cols: [[
                {field: 'id', title: 'ID', width: 70},
                {field: 'speciesName', title: '物种', width: 160},
                {field: 'suggestContent', title: '建议内容'},
                {field: 'submitterName', title: '提交人', width: 120},
                {field: 'auditStatus', title: '状态', width: 100},
                {field: 'auditOpinion', title: '审核意见', width: 180},
                {title: '操作', width: 190, templet: function (d) {
                    var html = '';
                    if (d.auditStatus === 'PENDING') {
                        html += '<a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="pass">通过</a>'
                            + '<a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="reject">驳回</a>';
                    }
                    html += '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>';
                    return html;
                }}
            ]]
        });

        $('#btnSearch').on('click', function () {
            table.reload('suggestTable', {where: {auditStatus: $('#statusSel').val(), pageNum: 1}});
        });

        $('#btnAdd').on('click', function () {
            var html = '<form class="layui-form sz-dialog" id="suggestForm" style="padding:16px 20px">'
                + '<div class="layui-form-item"><label class="layui-form-label">物种 ID</label>'
                + '<div class="layui-input-block"><input name="speciesId" class="layui-input" placeholder="被建议物种的主键"></div></div>'
                + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">建议内容</label>'
                + '<div class="layui-input-block"><textarea name="suggestContent" class="layui-textarea" style="height:180px"'
                + ' placeholder="写明修改点与依据，不少于 10 字"></textarea></div></div>'
                + '</form>';
            layer.open({
                type: 1, title: '提交物种建议', area: ['600px', '380px'], content: html,
                btn: ['提交', '取消'],
                yes: function (index, layero) {
                    var data = {};
                    layero.find('#suggestForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                    sz.ajax({url: sz.ctx + '/kn/suggest/submit', data: data,
                        success: function () { layer.msg('已提交'); layer.close(index); table.reload('suggestTable'); }});
                }
            });
        });

        table.on('tool(suggestTable)', function (obj) {
            var d = obj.data;
            if (obj.event === 'pass' || obj.event === 'reject') {
                layer.prompt({title: '审核意见', formType: 2}, function (value, index) {
                    sz.ajax({url: sz.ctx + '/kn/suggest/audit',
                        data: {id: d.id, auditStatus: obj.event === 'pass' ? 'APPROVED' : 'REJECTED', auditOpinion: value},
                        success: function () { layer.msg('审核完成'); layer.close(index); table.reload('suggestTable'); }});
                });
            }
            if (obj.event === 'del') {
                layer.confirm('确定删除该建议？', function (index) {
                    sz.ajax({url: sz.ctx + '/kn/suggest/remove', data: {id: d.id},
                        success: function () { layer.msg('已删除'); layer.close(index); table.reload('suggestTable'); }});
                });
            }
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
