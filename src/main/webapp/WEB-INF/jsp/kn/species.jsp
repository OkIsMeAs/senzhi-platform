<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="物种档案"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="物种图鉴 / 物种档案"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <input type="text" id="kw" placeholder="中文名 / 学名 / 编号" class="layui-input sz-input">
        <select id="categorySel" class="sz-input">
            <option value="">全部类别</option>
            <option value="ANIMAL">动物</option>
            <option value="PLANT">植物</option>
        </select>
        <select id="statusSel" class="sz-input">
            <option value="">全部状态</option>
            <option value="DRAFT">草稿</option>
            <option value="PENDING">待审</option>
            <option value="PUBLISHED">已发布</option>
            <option value="REJECTED">已驳回</option>
        </select>
        <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        <button class="layui-btn layui-btn-normal" id="btnAdd">新增物种</button>
        <button class="layui-btn layui-btn-danger" id="btnBatchDel">批量删除</button>
    </div>
    <table id="speciesTable" lay-filter="speciesTable"></table>
</div>

<script>
    layui.use(['table', 'layer', 'form'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;

        table.render({
            elem: '#speciesTable', url: sz.ctx + '/kn/species/page', page: true, limit: 10,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            parseData: function (res) {
                return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : []};
            },
            cols: [[
                {type: 'checkbox', width: 50},
                {field: 'speciesNo', title: '编号', width: 110},
                {field: 'cnName', title: '中文名', width: 160},
                {field: 'latinName', title: '学名', width: 200},
                {field: 'category', title: '类别', width: 80, templet: function (d) {
                    return d.category === 'ANIMAL' ? '动物' : '植物';
                }},
                {field: 'taxonName', title: '分类', width: 130},
                {field: 'auditStatus', title: '状态', width: 90, templet: function (d) {
                    var map = {DRAFT: '草稿', PENDING: '待审', PUBLISHED: '已发布', REJECTED: '已驳回'};
                    return map[d.auditStatus] || d.auditStatus;
                }},
                {field: 'isRecommend', title: '推荐', width: 70, templet: function (d) {
                    return d.isRecommend === 1 ? '是' : '否';
                }},
                {title: '操作', width: 300, templet: function (d) {
                    var html = '<a class="layui-btn layui-btn-xs" lay-event="edit">编辑</a>'
                        + '<a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="detail">详情</a>';
                    if (d.auditStatus !== 'PUBLISHED') {
                        html += '<a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="publish">发布</a>';
                    }
                    html += '<a class="layui-btn layui-btn-xs" lay-event="recommend">推荐</a>'
                        + '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>';
                    return html;
                }}
            ]]
        });

        var taxonList = [];
        layui.jquery.ajax({
            url: sz.ctx + '/kn/taxon/list', dataType: 'json', headers: {'X-Requested-With': 'XMLHttpRequest'},
            success: function (res) { if (res.code === 0) { taxonList = res.data || []; } }
        });

        function reload() {
            table.reload('speciesTable', {where: {
                keyword: $('#kw').val(), category: $('#categorySel').val(),
                auditStatus: $('#statusSel').val(), pageNum: 1
            }});
        }
        $('#btnSearch').on('click', reload);

        function taxonOptions(selected) {
            var html = '<option value="">请选择</option>';
            taxonList.forEach(function (t) {
                html += '<option value="' + t.id + '"' + (selected === t.id ? ' selected' : '') + '>'
                    + new Array(t.levelNo).join('　') + t.taxonName + '</option>';
            });
            return html;
        }

        function openForm(row) {
            row = row || {};
            var html = '<form class="layui-form sz-dialog" id="speciesForm" style="padding:16px 20px">'
                + '<div class="layui-form-item"><label class="layui-form-label">中文名</label>'
                + '<div class="layui-input-block"><input name="cnName" value="' + (row.cnName || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">学名</label>'
                + '<div class="layui-input-block"><input name="latinName" value="' + (row.latinName || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">类别</label>'
                + '<div class="layui-input-block"><select name="category">'
                + '<option value="ANIMAL"' + (row.category === 'ANIMAL' ? ' selected' : '') + '>动物</option>'
                + '<option value="PLANT"' + (row.category === 'PLANT' ? ' selected' : '') + '>植物</option>'
                + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">所属分类</label>'
                + '<div class="layui-input-block"><select name="taxonId">' + taxonOptions(row.taxonId) + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">生境</label>'
                + '<div class="layui-input-block"><input name="habitat" value="' + (row.habitat || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">保护等级</label>'
                + '<div class="layui-input-block"><input name="protectionLevel" value="' + (row.protectionLevel || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">资料来源</label>'
                + '<div class="layui-input-block"><input name="source" value="' + (row.source || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">形态特征</label>'
                + '<div class="layui-input-block"><textarea name="morphology" class="layui-textarea">' + (row.morphology || '') + '</textarea></div></div>'
                + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">物种简介</label>'
                + '<div class="layui-input-block"><textarea name="intro" class="layui-textarea">' + (row.intro || '') + '</textarea></div></div>'
                + '</form>';
            layer.open({
                type: 1, title: row.id ? '编辑物种' : '新增物种', area: ['720px', '640px'], content: html,
                btn: ['保存', '取消'],
                yes: function (index, layero) {
                    var data = {};
                    layero.find('#speciesForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                    data.id = row.id;
                    sz.ajax({url: sz.ctx + '/kn/species/save', data: data,
                        success: function () { layer.msg('保存成功'); layer.close(index); reload(); }});
                }
            });
        }

        $('#btnAdd').on('click', function () { openForm(null); });

        table.on('tool(speciesTable)', function (obj) {
            var d = obj.data;
            if (obj.event === 'edit') { openForm(d); }
            if (obj.event === 'detail') {
                location.href = sz.ctx + '/kn/species/detailView?id=' + d.id;
            }
            if (obj.event === 'publish') {
                sz.ajax({url: sz.ctx + '/kn/species/updateStatus', data: {id: d.id, auditStatus: 'PUBLISHED'},
                    success: function () { layer.msg('已发布'); reload(); }});
            }
            if (obj.event === 'recommend') {
                sz.ajax({url: sz.ctx + '/kn/species/changeRecommend',
                    data: {id: d.id, isRecommend: d.isRecommend === 1 ? 0 : 1, recommendSort: d.recommendSort || 0},
                    success: function () { layer.msg('推荐设置已更新'); reload(); }});
            }
            if (obj.event === 'del') {
                layer.confirm('确定删除「' + d.cnName + '」？', function (index) {
                    sz.ajax({url: sz.ctx + '/kn/species/remove', data: {id: d.id},
                        success: function () { layer.msg('已删除'); layer.close(index); reload(); }});
                });
            }
        });

        $('#btnBatchDel').on('click', function () {
            var rows = table.checkStatus('speciesTable').data;
            if (!rows.length) { layer.msg('请先勾选记录'); return; }
            var ids = rows.map(function (r) { return r.id; });
            layer.confirm('确定删除选中的 ' + ids.length + ' 条记录？', function (index) {
                sz.ajax({url: sz.ctx + '/kn/species/batchRemove', data: {ids: ids.join(',')},
                    success: function () { layer.msg('批量删除完成'); layer.close(index); reload(); }});
            });
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
