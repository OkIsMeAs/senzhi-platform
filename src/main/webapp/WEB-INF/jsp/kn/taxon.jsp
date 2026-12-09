<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="分类体系"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="物种图鉴 / 分类体系"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <input type="text" id="kw" placeholder="分类名称 / 拉丁名" class="layui-input sz-input">
        <select id="rankSel" class="sz-input">
            <option value="">全部层级</option>
            <option value="KINGDOM">界</option><option value="PHYLUM">门</option>
            <option value="CLASS">纲</option><option value="ORDER">目</option>
            <option value="FAMILY">科</option><option value="GENUS">属</option>
            <option value="SPECIES">种</option>
        </select>
        <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        <button class="layui-btn layui-btn-normal" id="btnAdd">新增分类</button>
    </div>
    <table id="taxonTable" lay-filter="taxonTable"></table>
</div>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;
        var rankText = {KINGDOM: '界', PHYLUM: '门', CLASS: '纲', ORDER: '目', FAMILY: '科', GENUS: '属', SPECIES: '种'};
        var allNodes = [];

        layui.jquery.ajax({
            url: sz.ctx + '/kn/taxon/list', dataType: 'json', headers: {'X-Requested-With': 'XMLHttpRequest'},
            success: function (res) {
                if (res.code === 0) { allNodes = res.data || []; }
                renderTable();
            }
        });

        function nameOf(id) {
            var hit = allNodes.filter(function (n) { return n.id === id; })[0];
            return hit ? hit.taxonName : '—';
        }

        function renderTable() {
            var data = allNodes.filter(function (n) {
                var kw = $('#kw').val() || '';
                var okKw = !kw || (n.taxonName && n.taxonName.indexOf(kw) >= 0)
                    || (n.latinName && n.latinName.indexOf(kw) >= 0);
                var okRank = !$('#rankSel').val() || n.rank === $('#rankSel').val();
                return okKw && okRank;
            });
            table.render({
                elem: '#taxonTable', data: data, page: false,
                cols: [[
                    {field: 'taxonName', title: '分类名称', width: 200, templet: function (d) {
                        return new Array(d.levelNo || 1).join('　') + d.taxonName;
                    }},
                    {field: 'latinName', title: '拉丁名', width: 220},
                    {field: 'rank', title: '层级', width: 90, templet: function (d) { return rankText[d.rank] || d.rank; }},
                    {field: 'parentId', title: '上级', width: 180, templet: function (d) {
                        return d.parentId === 0 ? '—' : nameOf(d.parentId);
                    }},
                    {field: 'path', title: '路径', width: 200},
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
        }

        $('#btnSearch').on('click', renderTable);

        function openForm(row) {
            row = row || {};
            var opts = '<option value="0">无（作为根节点）</option>';
            allNodes.forEach(function (n) {
                if (row.id && n.id === row.id) { return; }
                opts += '<option value="' + n.id + '"' + (row.parentId === n.id ? ' selected' : '') + '>'
                    + new Array(n.levelNo || 1).join('　') + n.taxonName + '</option>';
            });
            var ranks = '';
            Object.keys(rankText).forEach(function (k) {
                ranks += '<option value="' + k + '"' + (row.rank === k ? ' selected' : '') + '>' + rankText[k] + '</option>';
            });
            var html = '<form class="layui-form sz-dialog" id="taxonForm" style="padding:16px 20px">'
                + '<div class="layui-form-item"><label class="layui-form-label">名称</label>'
                + '<div class="layui-input-block"><input name="taxonName" value="' + (row.taxonName || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">拉丁名</label>'
                + '<div class="layui-input-block"><input name="latinName" value="' + (row.latinName || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">层级</label>'
                + '<div class="layui-input-block"><select name="rank">' + ranks + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">上级</label>'
                + '<div class="layui-input-block"><select name="parentId">' + opts + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">排序</label>'
                + '<div class="layui-input-block"><input name="sortNo" value="' + (row.sortNo || 0) + '" class="layui-input"></div></div>'
                + '</form>';
            layer.open({
                type: 1, title: row.id ? '编辑分类' : '新增分类', area: ['600px', '420px'], content: html,
                btn: ['保存', '取消'],
                yes: function (index, layero) {
                    var data = {};
                    layero.find('#taxonForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                    if (!row.id) { data.id = ''; } else { data.id = row.id; }
                    sz.ajax({url: sz.ctx + '/kn/taxon/save', data: data,
                        success: function () { layer.msg('保存成功'); layer.close(index); location.reload(); }});
                }
            });
        }

        $('#btnAdd').on('click', function () { openForm(null); });

        table.on('tool(taxonTable)', function (obj) {
            var d = obj.data;
            if (obj.event === 'edit') { openForm(d); }
            if (obj.event === 'toggle') {
                sz.ajax({url: sz.ctx + '/kn/taxon/updateStatus',
                    data: {id: d.id, status: d.status === 'ENABLED' ? 'DISABLED' : 'ENABLED'},
                    success: function () { layer.msg('状态已更新'); location.reload(); }});
            }
            if (obj.event === 'del') {
                layer.confirm('确定删除分类「' + d.taxonName + '」？', function (index) {
                    sz.ajax({url: sz.ctx + '/kn/taxon/remove', data: {id: d.id},
                        success: function () { layer.msg('已删除'); layer.close(index); location.reload(); }});
                });
            }
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
