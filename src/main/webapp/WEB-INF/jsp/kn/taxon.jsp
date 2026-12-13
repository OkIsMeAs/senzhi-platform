<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="分类体系"/></jsp:include>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/module/kn.css">
<script src="${pageContext.request.contextPath}/static/js/module/kn.js"></script>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="物种图鉴 / 分类体系"/></jsp:include>
<c:set var="knRoles" value="${sessionScope.LOGIN_USER.roleCodes}"/>
<c:set var="knCanManage"
       value="${knRoles.contains('ROLE_ADMIN') || knRoles.contains('ROLE_SUPER_ADMIN') || knRoles.contains('ROLE_EXPERT')}"/>

<div class="sz-kn-layout">
    <div class="sz-kn-tree" id="taxonTree"></div>

    <div class="sz-kn-main">
        <div class="sz-panel">
            <div class="sz-toolbar">
                <button class="layui-btn layui-btn-primary sz-kn-tree-btn" id="btnTree">分类树</button>
                <input type="text" id="kw" placeholder="分类名称 / 拉丁名" class="layui-input sz-input">
                <select id="rankSel" class="sz-input">
                    <option value="">全部层级</option>
                    <option value="KINGDOM">界</option><option value="PHYLUM">门</option>
                    <option value="CLASS">纲</option><option value="ORDER">目</option>
                    <option value="FAMILY">科</option><option value="GENUS">属</option>
                    <option value="SPECIES">种</option>
                </select>
                <select id="statusSel" class="sz-input">
                    <option value="">全部状态</option>
                    <option value="ENABLED">启用</option>
                    <option value="DISABLED">停用</option>
                </select>
                <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
                <button class="layui-btn layui-btn-primary" id="btnReset">重置</button>
            </div>
            <div class="sz-toolbar">
                <button class="layui-btn layui-btn-normal" id="btnAdd">新增分类</button>
                <button class="layui-btn layui-btn-danger layui-btn-disabled" id="btnBatchDel"
                        title="请先勾选记录">批量删除</button>
                <span class="sz-kn-selected" id="selectedCount">已选 0 条</span>
                <span class="sz-tip" id="permTip"></span>
            </div>
            <div class="sz-kn-path" id="scopePath"></div>
            <table id="taxonTable" lay-filter="taxonTable"></table>
        </div>
    </div>
</div>

<script>
    layui.use(['table', 'layer', 'form'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;
        var init = kn.params();
        var canManage = ${knCanManage};
        // 全量节点缓存：只用于“上级名称”回显和上级下拉，不参与列表分页
        var allNodes = [];
        // 列表当前挂靠的父节点，0 表示根层；点分类树或查询时会被改写
        var currentParent = init.parentId || 0;
        var pageSizes = [10, 20, 50];
        var initialPageSize = Number(init.limit);
        var lastPage = null;

        $('#kw').val(init.keyword || '');
        $('#rankSel').val(init.rank || '');
        $('#statusSel').val(init.status || '');

        if (!canManage) {
            $('#statusSel').hide();
            $('#permTip').text('当前账号为浏览权限：可查看与勾选，新增、编辑、删除需管理员或专家角色');
            $('#btnAdd').addClass('layui-btn-disabled').attr('title', '需要管理员或专家角色');
        }

        /** 按 id 在缓存里查分类名称，用于表格“上级”列显示上级节点的中文名。 */
        function nameOf(id) {
            var hit = allNodes.filter(function (n) { return String(n.id) === String(id); })[0];
            return hit ? hit.taxonName : '—';
        }

        /**
         * 汇总工具栏筛选条件。
         * 有关键词或层级条件时按 parentId 为空做全局检索，否则只看当前节点的下一级。
         */
        function where() {
            var keyword = $('#kw').val() || '';
            var rank = $('#rankSel').val();
            return {
                keyword: keyword, rank: rank, status: $('#statusSel').val(),
                // 有关键词或层级条件时全局检索，否则只看当前节点的下级
                parentId: (keyword || rank) ? '' : currentParent,
                sortField: init.sortField || '', sortDir: init.sortDir || ''
            };
        }

        /** 操作列按钮：无维护权限时直接渲染禁用态，避免用户点了才提示。 */
        function writeBtn(event, text, cls) {
            if (!canManage) {
                return '<a class="layui-btn layui-btn-xs layui-btn-disabled" title="需要管理员或专家角色">'
                    + text + '</a>';
            }
            return '<a class="layui-btn layui-btn-xs' + (cls || '') + '" lay-event="' + event + '">' + text + '</a>';
        }

        // layui 表格根据 url 自己发 GET 请求：首次渲染、翻页、查询、排序都走这里
        // parseData 把统一响应 {code,msg,data} 转成 layui 需要的 {code,msg,count,data}
        table.render({
            elem: '#taxonTable', url: sz.ctx + '/kn/taxon/page',
            request: {pageName: 'pageNum', limitName: 'pageSize'},
            limit: pageSizes.indexOf(initialPageSize) >= 0 ? initialPageSize : 10,
            page: {limits: pageSizes, curr: Math.max(1, parseInt(init.pageNum, 10) || 1)},
            where: where(),
            autoSort: false,
            initSort: init.sortField ? {field: init.sortField, type: init.sortDir || 'desc'} : undefined,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            text: {none: '该节点下暂无分类，可点击「新增分类」添加'},
            parseData: function (res) {
                return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : [], pageNum: res.data ? res.data.pageNum : null,
                    pageSize: res.data ? res.data.pageSize : null};
            },
            done: function (res, curr) {
                if (res.code !== 0) {
                    return;
                }
                if (res.pageNum && res.pageNum !== curr) {
                    reload(res.pageNum);
                    return;
                }
                if (lastPage !== null && lastPage !== curr) {
                    layer.msg('已切换到第 ' + curr + ' 页，已清空勾选');
                }
                lastPage = curr;
                init.pageNum = curr;
                kn.syncParams({pageNum: curr > 1 ? curr : '', limit: res.pageSize === 10 ? '' : res.pageSize});
                refreshSelected();
            },
            cols: [[
                {type: 'checkbox', width: 50},
                {type: 'numbers', title: '序号', width: 60},
                {field: 'taxonName', title: '分类名称', width: 180, sort: true, templet: function (d) {
                    return new Array(d.levelNo || 1).join('　') + kn.esc(d.taxonName);
                }},
                {field: 'latinName', title: '拉丁名', width: 200},
                {field: 'rank', title: '层级', width: 70, templet: function (d) {
                    return kn.rankText[d.rank] || d.rank;
                }},
                {field: 'parentId', title: '上级', width: 140, templet: function (d) {
                    return d.parentId === 0 ? '—' : kn.esc(nameOf(d.parentId));
                }},
                {field: 'speciesCount', title: '下级物种', width: 90, templet: function (d) {
                    return d.speciesCount || 0;
                }},
                {field: 'status', title: '状态', width: 70, templet: function (d) {
                    return d.status === 'ENABLED' ? '启用' : '停用';
                }},
                {field: 'updateTime', title: '更新时间', width: 160, sort: true, templet: function (d) {
                    return kn.time(d.updateTime);
                }},
                {title: '操作', width: 200, fixed: 'right', templet: function () {
                    return writeBtn('edit', '编辑')
                        + writeBtn('toggle', '启停', ' layui-btn-warm')
                        + writeBtn('del', '删除', ' layui-btn-danger');
                }}
            ]]
        });

        /** 全量节点只用于上级名称回显与上级下拉，不参与列表分页。 */
        sz.ajax({
            url: sz.ctx + '/kn/taxon/list', type: 'get',
            success: function (list) { allNodes = list || []; }
        });

        // 左侧分类树：点击节点即把列表切换为查看该节点的下一级
        var treeApi = kn.tree({
            el: '#taxonTree', selectedId: init.parentId,
            onSelect: function (taxonId) {
                currentParent = taxonId;
                $('#kw').val('');
                $('#rankSel').val('');
                kn.syncParams({parentId: taxonId, keyword: '', rank: '', pageNum: ''});
                showScope();
                reload(1);
            }
        });

        /** 路径导航：展示当前节点的完整分类路径。 */
        function showScope() {
            if (!currentParent || String(currentParent) === '0') {
                $('#scopePath').text('当前显示：根节点');
                return;
            }
            sz.ajax({
                url: sz.ctx + '/kn/taxon/ancestors', type: 'get', data: {id: currentParent},
                success: function (list) {
                    if (!list || !list.length) {
                        $('#scopePath').text('当前显示：根节点');
                        return;
                    }
                    var html = '当前显示：';
                    list.forEach(function (node, i) {
                        html += (i > 0 ? '<span>/</span>' : '') + kn.esc(node.taxonName);
                    });
                    $('#scopePath').html(html);
                }
            });
        }

        showScope();

        $('#btnTree').on('click', function () {
            $('#taxonTree').toggleClass('open');
        });

        /** 同步“已选 N 条”文案与批量删除按钮的可用状态。 */
        function refreshSelected() {
            var rows = table.checkStatus('taxonTable').data || [];
            $('#selectedCount').text('已选 ' + rows.length + ' 条');
            $('#btnBatchDel').toggleClass('layui-btn-disabled', !rows.length || !canManage)
                .attr('title', !canManage ? '需要管理员或专家角色' : (rows.length ? '' : '请先勾选记录'));
        }

        /** 按当前条件重载表格，同时把查询条件与当前父节点写回地址栏。 */
        function reload(pageNum) {
            var condition = where();
            var targetPage = pageNum || 1;
            kn.syncParams({
                keyword: condition.keyword, rank: condition.rank, status: condition.status,
                parentId: String(currentParent) === '0' ? '' : currentParent,
                sortField: init.sortField || '', sortDir: init.sortDir || '',
                pageNum: targetPage > 1 ? targetPage : ''
            });
            table.reload('taxonTable', {where: condition, page: {curr: targetPage}});
        }

        $('#btnSearch').on('click', function () { reload(1); });

        $('#btnReset').on('click', function () {
            $('#kw').val('');
            $('#rankSel').val('');
            $('#statusSel').val('');
            currentParent = 0;
            init.sortField = '';
            init.sortDir = '';
            kn.syncParams({keyword: '', rank: '', status: '', parentId: '', sortField: '', sortDir: '', pageNum: ''});
            showScope();
            reload(1);
        });

        table.on('checkbox(taxonTable)', refreshSelected);

        table.on('sort(taxonTable)', function (obj) {
            init.sortField = obj.field;
            init.sortDir = obj.type || '';
            reload(1);
        });

        /**
         * 新增/编辑弹窗：row 为空表示新增。
         * 上级在编辑态禁用并回填原值，因为迁移节点会破坏 path 与层级，需新建节点。
         */
        function openForm(row) {
            row = row || {};
            var opts = '<option value="0">无（作为根节点）</option>';
            allNodes.forEach(function (n) {
                if (row.id && String(n.id) === String(row.id)) { return; }
                opts += '<option value="' + n.id + '"' + (String(row.parentId) === String(n.id) ? ' selected' : '') + '>'
                    + new Array(n.levelNo || 1).join('　') + kn.esc(n.taxonName) + '</option>';
            });
            var ranks = '';
            Object.keys(kn.rankText).forEach(function (k) {
                ranks += '<option value="' + k + '"' + (row.rank === k ? ' selected' : '') + '>' + kn.rankText[k] + '</option>';
            });
            var editing = !!row.id;
            var html = '<form class="layui-form sz-dialog" id="taxonForm" lay-filter="taxonForm" style="padding:16px 20px">'
                + '<div class="layui-form-item"><label class="layui-form-label">名称</label>'
                + '<div class="layui-input-block"><input name="taxonName" value="' + kn.esc(row.taxonName) + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">拉丁名</label>'
                + '<div class="layui-input-block"><input name="latinName" value="' + kn.esc(row.latinName) + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">层级</label>'
                + '<div class="layui-input-block"><select name="rank">' + ranks + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">上级</label>'
                + '<div class="layui-input-block"><select name="parentId" lay-search' + (editing ? ' disabled' : '') + '>' + opts + '</select>'
                + (editing ? '<div class="sz-tip">上级不支持调整，如需迁移请新建节点</div>' : '') + '</div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">排序</label>'
                + '<div class="layui-input-block"><input name="sortNo" value="' + (row.sortNo || 0) + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">来源</label>'
                + '<div class="layui-input-block"><input name="source" value="' + kn.esc(row.source) + '" class="layui-input"></div></div>'
                + '</form>';
            layer.open({
                type: 1, title: editing ? '编辑分类' : '新增分类', area: ['600px', '480px'], content: html,
                btn: ['保存', '取消'],
                success: function () {
                    layui.form.render('select', 'taxonForm');
                },
                yes: function (index, layero) {
                    var $btn = layero.find('.layui-layer-btn0');
                    if ($btn.hasClass('layui-btn-disabled')) { return; }
                    $btn.addClass('layui-btn-disabled').text('保存中…');
                    var data = {};
                    layero.find('#taxonForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                    // 编辑时上级下拉框被禁用，serializeArray 会跳过它，因此从原记录补回 parentId。
                    if (editing) { data.parentId = row.parentId; }
                    data.id = editing ? row.id : '';
                    sz.ajax({
                        url: sz.ctx + '/kn/taxon/save', data: data,
                        success: function () {
                            layer.msg('保存成功');
                            layer.close(index);
                            treeApi.refresh();
                            reload(init.pageNum || 1);
                        },
                        error: function (res) {
                            $btn.removeClass('layui-btn-disabled').text('保存');
                            layer.alert((res && res.msg) || '保存失败', {title: '保存失败'});
                        }
                    });
                }
            });
        }

        $('#btnAdd').on('click', function () {
            if (!canManage) {
                layer.msg('当前账号没有维护权限');
                return;
            }
            openForm(null);
        });

        /** 操作列事件：编辑、启停切换、删除；写操作成功后都要刷新树。 */
        table.on('tool(taxonTable)', function (obj) {
            var d = obj.data;
            if (!canManage) {
                layer.msg('当前账号没有维护权限');
                return;
            }
            if (obj.event === 'edit') { openForm(d); }
            if (obj.event === 'toggle') {
                sz.ajax({url: sz.ctx + '/kn/taxon/updateStatus',
                    data: {id: d.id, status: d.status === 'ENABLED' ? 'DISABLED' : 'ENABLED'},
                    success: function () {
                        layer.msg('状态已更新');
                        treeApi.refresh();
                        reload(init.pageNum || 1);
                    }});
            }
            if (obj.event === 'del') {
                layer.confirm('确定删除分类「' + kn.esc(d.taxonName) + '」？存在子节点或已挂载物种时删除会被拒绝。',
                    function (index) {
                        sz.ajax({
                            url: sz.ctx + '/kn/taxon/remove', data: {id: d.id},
                            success: function () {
                                layer.msg('已删除');
                                layer.close(index);
                                treeApi.refresh();
                                reload(init.pageNum || 1);
                            },
                            error: function (res) {
                                layer.close(index);
                                layer.alert(((res && res.msg) || '删除失败') + '。请先移除子节点或迁移该节点下的物种。',
                                    {title: '无法删除'});
                            }
                        });
                    });
            }
        });

        /** 批量删除：服务端逐条校验，含子节点或挂靠物种的节点会被逐条拒绝。 */
        $('#btnBatchDel').on('click', function () {
            var rows = table.checkStatus('taxonTable').data || [];
            if (!canManage) {
                layer.msg('当前账号没有维护权限');
                return;
            }
            if (!rows.length) {
                layer.msg('请先勾选要删除的分类');
                return;
            }
            var ids = rows.map(function (r) { return r.id; });
            layer.confirm('确定批量删除选中的 ' + ids.length + ' 个分类节点？<br>删除为逻辑删除，'
                + '存在子节点或已挂靠物种的节点会被逐条拒绝，其余节点照常删除。', function (index) {
                sz.ajax({url: sz.ctx + '/kn/taxon/batchRemove', data: {ids: ids.join(',')},
                    success: function (result) {
                        layer.close(index);
                        layer.alert(kn.batchHtml(result), {title: '批量删除结果'}, function () {
                            table.checkStatus('taxonTable').data = [];
                            refreshSelected();
                            treeApi.refresh();
                            reload(init.pageNum || 1);
                        });
                    }});
            });
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
