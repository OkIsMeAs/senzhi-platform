<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="知识库"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="物种图鉴 / 知识库"/></jsp:include>

<div class="sz-panel">
    <div class="layui-tab layui-tab-brief" lay-filter="kbTab">
        <ul class="layui-tab-title">
            <li class="layui-this">知识实体</li>
            <li>知识关系</li>
        </ul>
        <div class="layui-tab-content">
            <div class="layui-tab-item layui-show">
                <div class="sz-toolbar">
                    <input type="text" id="entityKw" placeholder="实体名称" class="layui-input sz-input">
                    <select id="entityTypeSel" class="sz-input">
                        <option value="">全部类型</option>
                        <option value="SPECIES">物种</option><option value="TAXON">分类</option>
                        <option value="HABITAT">生境</option><option value="OTHER">其他</option>
                    </select>
                    <button class="layui-btn sz-btn-primary" id="btnEntitySearch">查询</button>
                    <button class="layui-btn layui-btn-normal" id="btnEntityAdd">新增实体</button>
                </div>
                <table id="entityTable" lay-filter="entityTable"></table>
            </div>
            <div class="layui-tab-item">
                <div class="sz-toolbar">
                    <select id="relStatusSel" class="sz-input">
                        <option value="">全部状态</option>
                        <option value="PENDING">待审</option>
                        <option value="PUBLISHED">已发布</option>
                        <option value="REJECTED">已驳回</option>
                    </select>
                    <button class="layui-btn sz-btn-primary" id="btnRelSearch">查询</button>
                    <button class="layui-btn layui-btn-normal" id="btnRelAdd">新增关系</button>
                </div>
                <table id="relationTable" lay-filter="relationTable"></table>
            </div>
        </div>
    </div>
</div>

<script>
    layui.use(['table', 'layer', 'element'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;
        layui.element.init();

        table.render({
            elem: '#entityTable', url: sz.ctx + '/kn/knowledge/entity/page', page: true, limit: 10,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            parseData: function (res) {
                return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : []};
            },
            cols: [[
                {field: 'id', title: 'ID', width: 80},
                {field: 'entityName', title: '实体名称', width: 200},
                {field: 'entityType', title: '类型', width: 100},
                {field: 'intro', title: '简介'},
                {field: 'source', title: '来源', width: 160},
                {title: '操作', width: 160, templet: function () {
                    return '<a class="layui-btn layui-btn-xs" lay-event="edit">编辑</a>'
                        + '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>';
                }}
            ]]
        });

        table.render({
            elem: '#relationTable', url: sz.ctx + '/kn/knowledge/relation/page', page: true, limit: 10,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            parseData: function (res) {
                return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : []};
            },
            cols: [[
                {field: 'id', title: 'ID', width: 70},
                {field: 'subjectName', title: '主体', width: 160},
                {field: 'relationType', title: '关系', width: 100},
                {field: 'objectName', title: '客体', width: 160},
                {field: 'description', title: '说明'},
                {field: 'auditStatus', title: '状态', width: 100},
                {title: '操作', width: 200, templet: function (d) {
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

        $('#btnEntitySearch').on('click', function () {
            table.reload('entityTable', {where: {keyword: $('#entityKw').val(), entityType: $('#entityTypeSel').val(), pageNum: 1}});
        });
        $('#btnRelSearch').on('click', function () {
            table.reload('relationTable', {where: {auditStatus: $('#relStatusSel').val(), pageNum: 1}});
        });

        function openEntity(row) {
            row = row || {};
            var types = ['SPECIES', 'TAXON', 'HABITAT', 'OTHER'];
            var opts = '';
            types.forEach(function (t) {
                opts += '<option value="' + t + '"' + (row.entityType === t ? ' selected' : '') + '>' + t + '</option>';
            });
            var html = '<form class="layui-form sz-dialog" id="entityForm" style="padding:16px 20px">'
                + '<div class="layui-form-item"><label class="layui-form-label">名称</label>'
                + '<div class="layui-input-block"><input name="entityName" value="' + (row.entityName || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">类型</label>'
                + '<div class="layui-input-block"><select name="entityType">' + opts + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">来源</label>'
                + '<div class="layui-input-block"><input name="source" value="' + (row.source || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">简介</label>'
                + '<div class="layui-input-block"><textarea name="intro" class="layui-textarea">' + (row.intro || '') + '</textarea></div></div>'
                + '</form>';
            layer.open({
                type: 1, title: row.id ? '编辑实体' : '新增实体', area: ['600px', '480px'], content: html,
                btn: ['保存', '取消'],
                yes: function (index, layero) {
                    var data = {};
                    layero.find('#entityForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                    data.id = row.id || '';
                    sz.ajax({url: sz.ctx + '/kn/knowledge/entity/save', data: data,
                        success: function () { layer.msg('保存成功'); layer.close(index);
                            table.reload('entityTable'); }});
                }
            });
        }

        function openRelation() {
            var entityOpts = '';
            layui.jquery.ajax({
                url: sz.ctx + '/kn/knowledge/entity/list', dataType: 'json',
                headers: {'X-Requested-With': 'XMLHttpRequest'},
                success: function (res) {
                    (res.data || []).forEach(function (e) {
                        entityOpts += '<option value="' + e.id + '">' + e.entityName + '</option>';
                    });
                    var html = '<form class="layui-form sz-dialog" id="relForm" style="padding:16px 20px">'
                        + '<div class="layui-form-item"><label class="layui-form-label">物种 ID</label>'
                        + '<div class="layui-input-block"><input name="subjectId" class="layui-input" placeholder="主体物种主键"></div></div>'
                        + '<div class="layui-form-item"><label class="layui-form-label">关系</label>'
                        + '<div class="layui-input-block"><select name="relationType">'
                        + '<option value="FOOD">食物</option><option value="HABITAT">生境</option>'
                        + '<option value="CLASSIFY">分类</option><option value="ECOLOGY">生态</option>'
                        + '</select></div></div>'
                        + '<div class="layui-form-item"><label class="layui-form-label">客体实体</label>'
                        + '<div class="layui-input-block"><select name="objectId">' + entityOpts + '</select></div></div>'
                        + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">说明</label>'
                        + '<div class="layui-input-block"><textarea name="description" class="layui-textarea"></textarea></div></div>'
                        + '</form>';
                    layer.open({
                        type: 1, title: '新增知识关系', area: ['600px', '460px'], content: html,
                        btn: ['提交', '取消'],
                        yes: function (index, layero) {
                            var data = {subjectType: 'SPECIES', objectType: 'ENTITY'};
                            layero.find('#relForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                            sz.ajax({url: sz.ctx + '/kn/knowledge/relation/save', data: data,
                                success: function () { layer.msg('已提交，待审核'); layer.close(index);
                                    table.reload('relationTable'); }});
                        }
                    });
                }
            });
        }

        $('#btnEntityAdd').on('click', function () { openEntity(null); });
        $('#btnRelAdd').on('click', openRelation);

        table.on('tool(entityTable)', function (obj) {
            var d = obj.data;
            if (obj.event === 'edit') { openEntity(d); }
            if (obj.event === 'del') {
                layer.confirm('确定删除该实体？', function (index) {
                    sz.ajax({url: sz.ctx + '/kn/knowledge/entity/remove', data: {id: d.id},
                        success: function () { layer.msg('已删除'); layer.close(index); table.reload('entityTable'); }});
                });
            }
        });

        table.on('tool(relationTable)', function (obj) {
            var d = obj.data;
            if (obj.event === 'pass' || obj.event === 'reject') {
                sz.ajax({url: sz.ctx + '/kn/knowledge/relation/audit',
                    data: {id: d.id, auditStatus: obj.event === 'pass' ? 'PUBLISHED' : 'REJECTED'},
                    success: function () { layer.msg('审核完成'); table.reload('relationTable'); }});
            }
            if (obj.event === 'del') {
                layer.confirm('确定删除该关系？', function (index) {
                    sz.ajax({url: sz.ctx + '/kn/knowledge/relation/remove', data: {id: d.id},
                        success: function () { layer.msg('已删除'); layer.close(index); table.reload('relationTable'); }});
                });
            }
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
