<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="物种档案"/></jsp:include>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/module/kn.css">
<script src="${pageContext.request.contextPath}/static/js/module/kn.js"></script>
<c:choose>
    <c:when test="${empty sessionScope.LOGIN_USER}">
        <div style="padding:16px">
            <div class="sz-topbar">
                <a href="${pageContext.request.contextPath}/home/index">平台首页</a>
                <a href="${pageContext.request.contextPath}/sys/auth/login">登录</a>
            </div>
    </c:when>
    <c:otherwise>
        <jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="物种图鉴 / 物种档案"/></jsp:include>
    </c:otherwise>
</c:choose>
<c:set var="knRoles" value="${sessionScope.LOGIN_USER.roleCodes}"/>
<c:set var="knCanManage"
       value="${not knPublic and not empty knRoles and (knRoles.contains('ROLE_ADMIN') || knRoles.contains('ROLE_SUPER_ADMIN') || knRoles.contains('ROLE_EXPERT'))}"/>

<div class="sz-kn-layout">
    <div class="sz-kn-tree" id="taxonTree"></div>

    <div class="sz-kn-main">
        <div class="sz-panel">
            <div class="sz-toolbar">
                <button class="layui-btn layui-btn-primary sz-kn-tree-btn" id="btnTree">分类树</button>
                <input type="text" id="kw" placeholder="中文名 / 学名 / 编号" class="layui-input sz-input">
                <select id="categorySel" class="sz-input">
                    <option value="">全部类别</option>
                    <option value="ANIMAL">动物</option>
                    <option value="PLANT">植物</option>
                </select>
                <input type="text" id="habitatKw" placeholder="生境" class="layui-input sz-input">
                <select id="statusSel" class="sz-input">
                    <option value="">全部状态</option>
                    <option value="DRAFT">草稿</option>
                    <option value="PENDING">待审</option>
                    <option value="PUBLISHED">已发布</option>
                    <option value="REJECTED">已驳回</option>
                </select>
                <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
                <button class="layui-btn layui-btn-primary" id="btnReset">重置</button>
            </div>
            <div class="sz-toolbar">
                <button class="layui-btn layui-btn-normal" id="btnAdd">新增物种</button>
                <button class="layui-btn layui-btn-danger layui-btn-disabled" id="btnBatchDel"
                        title="请先勾选记录">批量删除</button>
                <span class="sz-kn-selected" id="selectedCount">已选 0 条</span>
                <span class="sz-tip" id="permTip"></span>
                <c:if test="${knCanManage}">
                    <span class="sz-tip">分类树统计已发布物种，档案列表按状态筛选</span>
                </c:if>
                <c:if test="${not empty sessionScope.LOGIN_USER}">
                    <a class="layui-btn layui-btn-primary" href="${pageContext.request.contextPath}/kn/favorite">我的收藏</a>
                </c:if>
            </div>
            <div class="sz-kn-path" id="taxonPath"></div>
            <table id="speciesTable" lay-filter="speciesTable"></table>
        </div>
    </div>
</div>

<script>
    layui.use(['table', 'layer', 'form'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;
        // knPublic 由入口决定。公开图鉴始终只读，后台页面再按账号角色开放维护操作。
        var readBase = sz.ctx + '${knPublic ? "/home" : "/kn"}';
        // 从地址栏还原筛选条件，刷新页面或复制链接后仍保持原来的列表状态
        var init = kn.params();
        var pageSizes = [10, 20, 50];
        var initialPageSize = Number(init.limit);
        if (pageSizes.indexOf(initialPageSize) < 0) {
            initialPageSize = 10;
        }
        var lastPage = null;
        var lastPageSize = null;
        var canManage = ${knCanManage};
        if (!canManage) { $('#statusSel').hide(); }
        // 审核状态码到中文的映射，表格状态列用它回显
        var statusText = {DRAFT: '草稿', PENDING: '待审', PUBLISHED: '已发布', REJECTED: '已驳回'};

        if (!canManage) {
            $('#permTip').text('当前账号为浏览权限：可查看与勾选，新增、编辑、删除需管理员或专家角色');
            $('#btnAdd').addClass('layui-btn-disabled').attr('title', '需要管理员或专家角色');
        }

        $('#kw').val(init.keyword || '');
        $('#habitatKw').val(init.habitat || '');
        $('#categorySel').val(init.category || '');
        $('#statusSel').val(init.auditStatus || '');

        /** 汇总工具栏筛选条件，table.render 首次加载与 table.reload 翻页共用这一份参数。 */
        function where() {
            return {
                keyword: $('#kw').val(), category: $('#categorySel').val(),
                habitat: $('#habitatKw').val(), auditStatus: $('#statusSel').val(),
                taxonId: init.taxonId || '',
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
            elem: '#speciesTable', url: readBase + '/species/page',
            request: {pageName: 'pageNum', limitName: 'pageSize'},
            limit: initialPageSize,
            page: {limits: pageSizes, curr: Math.max(1, Number(init.pageNum) || 1)},
            where: where(),
            autoSort: false,
            initSort: init.sortField ? {field: init.sortField, type: init.sortDir || 'desc'} : undefined,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            text: {none: '暂无物种档案，可点击「新增物种」添加'},
            parseData: function (res) {
                return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : [], pageNum: res.data ? res.data.pageNum : null,
                    pageSize: res.data ? res.data.pageSize : null};
            },
            done: function (res, curr) {
                if (res.code === 0 && res.pageNum && res.pageNum !== curr) {
                    // 服务端已回退到最后一个有效页
                    reload(res.pageNum);
                    return;
                }
                refreshSelected();
                if (res.code !== 0) {
                    return;
                }
                if (lastPage !== null && (lastPage !== curr || lastPageSize !== res.pageSize)) {
                    layer.msg('已切换分页，已清空勾选');
                }
                lastPage = curr;
                lastPageSize = res.pageSize;
                init.pageNum = curr;
                kn.syncParams({pageNum: curr > 1 ? curr : '', limit: res.pageSize === 10 ? '' : res.pageSize});
            },
            cols: [[
                {type: 'checkbox', width: 50},
                {type: 'numbers', title: '序号', width: 60},
                {field: 'speciesNo', title: '编号', width: 110, sort: true},
                {field: 'cnName', title: '中文名', width: 150, sort: true, templet: function (d) {
                    return '<a href="' + readBase + '/species/detailView?id=' + d.id + '">'
                        + kn.esc(d.cnName) + '</a>';
                }},
                {field: 'latinName', title: '学名', width: 190},
                {field: 'category', title: '类别', width: 70, templet: function (d) {
                    return d.category === 'ANIMAL' ? '动物' : '植物';
                }},
                {field: 'taxonName', title: '分类', width: 120},
                {field: 'habitat', title: '生境', minWidth: 160},
                {field: 'auditStatus', title: '状态', width: 90, templet: function (d) {
                    return statusText[d.auditStatus] || d.auditStatus;
                }},
                {field: 'isRecommend', title: '推荐', width: 70, templet: function (d) {
                    return d.isRecommend === 1 ? '是' : '否';
                }},
                {field: 'updateTime', title: '更新时间', width: 160, sort: true, templet: function (d) {
                    return kn.time(d.updateTime);
                }},
                {title: '操作', width: 300, fixed: 'right', templet: function (d) {
                    var html = writeBtn('edit', '编辑')
                        + '<a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="detail">详情</a>';
                    if (d.auditStatus !== 'PUBLISHED') {
                        html += writeBtn('publish', '发布', ' layui-btn-warm');
                    }
                    html += writeBtn('recommend', '推荐')
                        + writeBtn('del', '删除', ' layui-btn-danger');
                    return html;
                }}
            ]]
        });

        // 左侧分类树：按父节点懒加载；点击节点后交给 onSelect 决定是过滤还是跳详情
        var treeApi = kn.tree({
            el: '#taxonTree', selectedId: init.taxonId, readBase: readBase,
            onSelect: function (taxonId, rank) {
                if (rank !== 'SPECIES') {
                    filterByTaxon(taxonId);
                    return;
                }
                // 种级节点与物种档案使用不同主键，只有匹配到唯一一条档案时才能直接跳转详情。
                sz.ajax({
                    url: readBase + '/species/page', type: 'get', data: {taxonId: taxonId, pageSize: 2},
                    success: function (page) {
                        if (page.total === 1) {
                            kn.syncParams({taxonId: taxonId, pageNum: ''});
                            location.href = readBase + '/species/detailView?id=' + page.list[0].id;
                        } else {
                            filterByTaxon(taxonId);
                        }
                    }
                });
            }
        });

        /** 选中分类后的统一入口：写回地址栏、刷新路径栏、回到第一页。 */
        function filterByTaxon(taxonId) {
            init.taxonId = taxonId;
            kn.syncParams({taxonId: taxonId, pageNum: ''});
            showPath(taxonId);
            reload(1);
        }

        /** 路径导航：选中分类后展示自界到种的完整中文名路径。 */
        function showPath(taxonId) {
            if (!taxonId) {
                $('#taxonPath').empty();
                return;
            }
            sz.ajax({
                url: readBase + '/taxon/ancestors', type: 'get', data: {id: taxonId},
                success: function (list) {
                    if (!list || !list.length) {
                        $('#taxonPath').empty();
                        return;
                    }
                    var html = '分类路径：';
                    list.forEach(function (node, i) {
                        html += (i > 0 ? '<span>/</span>' : '') + kn.esc(node.taxonName);
                    });
                    $('#taxonPath').html(html);
                }
            });
        }

        if (init.taxonId) {
            showPath(init.taxonId);
        }

        $('#btnTree').on('click', function () {
            $('#taxonTree').toggleClass('open');
        });

        /** 同步“已选 N 条”文案与批量删除按钮的可用状态。 */
        function refreshSelected() {
            var rows = table.checkStatus('speciesTable').data || [];
            $('#selectedCount').text('已选 ' + rows.length + ' 条');
            $('#btnBatchDel').toggleClass('layui-btn-disabled', !rows.length || !canManage)
                .attr('title', !canManage ? '需要管理员或专家角色' : (rows.length ? '' : '请先勾选记录'));
        }

        /** 按当前筛选条件重载表格，同时把条件写回地址栏便于刷新还原。 */
        function reload(pageNum) {
            var condition = where();
            var targetPage = pageNum || 1;
            kn.syncParams({
                keyword: condition.keyword, category: condition.category, habitat: condition.habitat,
                auditStatus: condition.auditStatus, taxonId: init.taxonId || '',
                sortField: init.sortField || '', sortDir: init.sortDir || '',
                pageNum: targetPage > 1 ? targetPage : ''
            });
            table.reload('speciesTable', {where: condition, page: {curr: targetPage}});
        }

        /** 列表与分类树一起刷新：物种增删改后树上的物种数会变化，必须同步。 */
        function reloadSpeciesAndTree() {
            reload(init.pageNum || 1);
            treeApi.refresh();
        }

        // 查询回到第一页；重置同时清空地址栏里的分类与筛选条件
        $('#btnSearch').on('click', function () { reload(1); });
        $('#btnReset').on('click', function () {
            $('#kw').val('');
            $('#habitatKw').val('');
            $('#categorySel').val('');
            $('#statusSel').val('');
            init.taxonId = '';
            kn.syncParams({keyword: '', category: '', habitat: '', auditStatus: '', taxonId: '', pageNum: ''});
            reload(1);
        });

        table.on('checkbox(speciesTable)', refreshSelected);

        /** 服务端排序：只把白名单字段名传给后端，列由后端映射成 SQL。 */
        table.on('sort(speciesTable)', function (obj) {
            init.sortField = obj.field;
            init.sortDir = obj.type || '';
            reload(1);
        });

        /** 保存时只能挂靠启用的种级节点，等选项就绪后再打开弹窗。 */
        function openForm(row) {
            sz.ajax({
                url: readBase + '/taxon/list', type: 'get',
                data: {rank: 'SPECIES', status: 'ENABLED'},
                success: function (list) { showForm(row || {}, list || []); }
            });
        }

        function taxonOptions(taxonList, selected) {
            var hint = taxonList.length ? '请选择或搜索种级分类' : '暂无可用分类，请先在分类体系中添加或启用种级节点';
            var html = '<option value="">' + hint + '</option>';
            taxonList.forEach(function (t) {
                html += '<option value="' + t.id + '"' + (String(selected) === String(t.id) ? ' selected' : '') + '>'
                    + kn.esc(t.taxonName) + '</option>';
            });
            return html;
        }

        /**
         * 新增时传入空对象，编辑时用档案主键和现有字段回填表单。
         * 保存成功后同时刷新列表与分类树，保证树上的物种数同步。
         */
        function showForm(row, taxonList) {
            var html = '<form class="layui-form sz-dialog" id="speciesForm" lay-filter="speciesForm" style="padding:16px 20px">'
                + '<div class="layui-form-item"><label class="layui-form-label">中文名</label>'
                + '<div class="layui-input-block"><input name="cnName" value="' + kn.esc(row.cnName) + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">学名</label>'
                + '<div class="layui-input-block"><input name="latinName" value="' + kn.esc(row.latinName) + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">类别</label>'
                + '<div class="layui-input-block"><select name="category">'
                + '<option value="ANIMAL"' + (row.category === 'ANIMAL' ? ' selected' : '') + '>动物</option>'
                + '<option value="PLANT"' + (row.category === 'PLANT' ? ' selected' : '') + '>植物</option>'
                + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">所属分类</label>'
                + '<div class="layui-input-block"><select name="taxonId" lay-search>' + taxonOptions(taxonList, row.taxonId) + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">生境</label>'
                + '<div class="layui-input-block"><input name="habitat" placeholder="请输入生境，如森林、湿地或草原" value="' + kn.esc(row.habitat) + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">保护等级</label>'
                + '<div class="layui-input-block"><input name="protectionLevel" value="' + kn.esc(row.protectionLevel) + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">资料来源</label>'
                + '<div class="layui-input-block"><input name="source" value="' + kn.esc(row.source) + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">形态特征</label>'
                + '<div class="layui-input-block"><textarea name="morphology" class="layui-textarea">' + kn.esc(row.morphology) + '</textarea></div></div>'
                + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">物种简介</label>'
                + '<div class="layui-input-block"><textarea name="intro" class="layui-textarea">' + kn.esc(row.intro) + '</textarea></div></div>'
                + '</form>';
            layer.open({
                type: 1, title: row.id ? '编辑物种' : '新增物种', area: ['720px', '640px'], content: html,
                btn: ['保存', '取消'],
                success: function () {
                    // 弹窗插入页面后再渲染下拉框，限定当前表单以免重绘页面上的其他选择框。
                    layui.form.render('select', 'speciesForm');
                },
                yes: function (index, layero) {
                    var $btn = layero.find('.layui-layer-btn0');
                    if ($btn.hasClass('layui-btn-disabled')) { return; }
                    $btn.addClass('layui-btn-disabled').text('保存中…');
                    var data = {};
                    layero.find('#speciesForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                    data.id = row.id;
                    sz.ajax({url: sz.ctx + '/kn/species/save', data: data,
                        success: function () {
                            layer.msg('保存成功');
                            layer.close(index);
                            reloadSpeciesAndTree();
                        },
                        error: function (res) {
                            $btn.removeClass('layui-btn-disabled').text('保存');
                            layer.alert((res && res.msg) || '保存失败，请检查表单后重试', {title: '保存失败'});
                        }});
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

        /** 操作列事件：详情跳转、编辑、发布、推荐开关、单条删除。 */
        table.on('tool(speciesTable)', function (obj) {
            var d = obj.data;
            if (obj.event === 'detail') {
                location.href = readBase + '/species/detailView?id=' + d.id;
                return;
            }
            if (!canManage) {
                layer.msg('当前账号没有维护权限');
                return;
            }
            if (obj.event === 'edit') { openForm(d); }
            if (obj.event === 'publish') {
                sz.ajax({url: sz.ctx + '/kn/species/updateStatus', data: {id: d.id, auditStatus: 'PUBLISHED'},
                    success: function () { layer.msg('已发布'); reloadSpeciesAndTree(); }});
            }
            if (obj.event === 'recommend') {
                sz.ajax({url: sz.ctx + '/kn/species/changeRecommend',
                    data: {id: d.id, isRecommend: d.isRecommend === 1 ? 0 : 1, recommendSort: d.recommendSort || 0},
                    success: function () { layer.msg('推荐设置已更新'); reload(init.pageNum || 1); }});
            }
            if (obj.event === 'del') {
                layer.confirm('确定删除物种「' + kn.esc(d.cnName) + '」？删除为逻辑删除，物种将从图鉴与首页推荐中移除，'
                    + '已有的收藏与知识关系记录保留。', function (index) {
                    sz.ajax({url: sz.ctx + '/kn/species/remove', data: {id: d.id},
                        success: function () {
                            layer.msg('已删除 1 条');
                            layer.close(index);
                            reloadSpeciesAndTree();
                        }});
                });
            }
        });

        /** 批量删除：服务端逐条校验，结果用 kn.batchHtml 展示成功数与失败原因。 */
        $('#btnBatchDel').on('click', function () {
            var rows = table.checkStatus('speciesTable').data || [];
            if (!canManage) {
                layer.msg('当前账号没有维护权限');
                return;
            }
            if (!rows.length) {
                layer.msg('请先勾选要删除的物种');
                return;
            }
            var ids = rows.map(function (r) { return r.id; });
            layer.confirm('确定批量删除选中的 ' + ids.length + ' 条物种档案？<br>删除为逻辑删除，'
                + '物种将从图鉴与首页推荐中移除，已有的收藏与知识关系记录保留。', function (index) {
                sz.ajax({url: sz.ctx + '/kn/species/batchRemove', data: {ids: ids.join(',')},
                    success: function (result) {
                        layer.close(index);
                        reloadSpeciesAndTree();
                        layer.alert(kn.batchHtml(result), {title: '批量删除结果'});
                    }});
            });
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
