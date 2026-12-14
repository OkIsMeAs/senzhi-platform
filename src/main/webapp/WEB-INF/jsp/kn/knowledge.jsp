<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="知识库"/></jsp:include>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/module/kn.css">
<script src="${pageContext.request.contextPath}/static/js/module/kn.js"></script>
<script src="${pageContext.request.contextPath}/static/lib/echarts/echarts.min.js"></script>
<c:choose>
    <c:when test="${empty sessionScope.LOGIN_USER}">
        <div style="padding:16px">
            <div class="sz-topbar">
                <a href="${pageContext.request.contextPath}/home/species">物种图鉴</a>
                <a href="${pageContext.request.contextPath}/sys/auth/login">登录</a>
            </div>
    </c:when>
    <c:otherwise>
        <jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="物种图鉴 / 知识库"/></jsp:include>
    </c:otherwise>
</c:choose>
<c:set var="knRoles" value="${sessionScope.LOGIN_USER.roleCodes}"/>
<c:set var="knCanManage"
       value="${not empty knRoles and (knRoles.contains('ROLE_ADMIN') || knRoles.contains('ROLE_SUPER_ADMIN') || knRoles.contains('ROLE_EXPERT'))}"/>

<div class="sz-panel">
    <div class="layui-tab layui-tab-brief" lay-filter="kbTab">
        <ul class="layui-tab-title">
            <c:if test="${not knPublicGraph}">
                <li class="layui-this">知识实体</li>
                <li>知识关系</li>
            </c:if>
            <li class="${knPublicGraph ? 'layui-this' : ''}">关系图谱
                <c:if test="${not empty graphSpecies}"> / <c:out value="${graphSpecies.cnName}"/></c:if>
            </li>
        </ul>
        <div class="layui-tab-content">
            <c:if test="${not knPublicGraph}">
            <div class="layui-tab-item layui-show">
                <div class="sz-toolbar">
                    <input type="text" id="entityKw" placeholder="实体名称" class="layui-input sz-input">
                    <select id="entityTypeSel" class="sz-input">
                        <option value="">全部类型</option>
                    </select>
                    <button class="layui-btn sz-btn-primary" id="btnEntitySearch">查询</button>
                    <button class="layui-btn layui-btn-primary" id="btnEntityReset">重置</button>
                    <button class="layui-btn layui-btn-normal" id="btnEntityAdd">新增实体</button>
                    <button class="layui-btn layui-btn-danger layui-btn-disabled" id="btnEntityBatch"
                            title="请先勾选记录">批量删除</button>
                    <span class="sz-kn-selected" id="entitySelected">已选 0 条</span>
                    <span class="sz-tip" id="entityPermTip"></span>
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
                    <select id="relTypeSel" class="sz-input">
                        <option value="">全部关系</option>
                        <option value="FOOD">食物</option><option value="HABITAT">生境</option>
                        <option value="CLASSIFY">分类</option><option value="ECOLOGY">生态</option>
                    </select>
                    <button class="layui-btn sz-btn-primary" id="btnRelSearch">查询</button>
                    <button class="layui-btn layui-btn-primary" id="btnRelReset">重置</button>
                    <button class="layui-btn layui-btn-normal" id="btnRelAdd">新增关系</button>
                    <button class="layui-btn layui-btn-danger layui-btn-disabled" id="btnRelBatch"
                            title="请先勾选记录">批量删除</button>
                    <span class="sz-kn-selected" id="relSelected">已选 0 条</span>
                    <span class="sz-tip" id="relPermTip"></span>
                </div>
                <table id="relationTable" lay-filter="relationTable"></table>
            </div>
            </c:if>
            <div class="layui-tab-item ${knPublicGraph ? 'layui-show' : ''}">
                <div class="sz-toolbar">
                    <select id="graphTypeSel" class="sz-input">
                        <option value="">全部关系</option>
                        <option value="FOOD">食物</option><option value="HABITAT">生境</option>
                        <option value="CLASSIFY">分类</option><option value="ECOLOGY">生态</option>
                    </select>
                    <button class="layui-btn layui-btn-primary layui-btn-sm" id="btnGraphReload">刷新图谱</button>
                    <span class="sz-tip" id="graphTip" aria-live="polite">仅展示已发布的知识关系，可拖拽与缩放；点击节点查看关联关系</span>
                </div>
                <div class="sz-kn-graph-wrap">
                    <div id="graphBox" class="sz-kn-graph"></div>
                    <div id="graphPanel" class="sz-kn-graph-panel"></div>
                </div>
                <nav id="graphPager" aria-label="关系图谱分页"></nav>
            </div>
        </div>
    </div>
</div>

<script>
    layui.use(['table', 'layer', 'element', 'form', 'laypage'], function () {
        var table = layui.table, layer = layui.layer, form = layui.form, $ = layui.jquery;
        layui.element.init();

        var canManage = ${knCanManage};
        var publicGraph = ${not empty knPublicGraph and knPublicGraph};
        var speciesId = '${graphSpecies.id}';
        var speciesDetail = sz.ctx + (publicGraph ? '/home/species/detailView?id=' : '/kn/species/detailView?id=');
        var graphChart = null;
        var graphRequest = 0;
        var graphPageNum = 1;
        var graphPageSize = 10;
        var graphFitTimer;
        var graphRelations = [];
        var lastEntityPage = null;
        var lastRelPage = null;
        var relationText = {FOOD: '食物', HABITAT: '生境', CLASSIFY: '分类', ECOLOGY: '生态'};
        var typeText = {SPECIES: '物种', TAXON: '分类', ENTITY: '知识实体'};
        var categoryColor = {SPECIES: '#2E7D32', TAXON: '#1565C0', ENTITY: '#EF6C00'};

        if (!canManage) {
            var tip = '当前账号为浏览权限：可查看与勾选，新增、编辑、删除需管理员或专家角色';
            $('#entityPermTip').text(tip);
            $('#relPermTip').text(tip);
            $('#btnEntityAdd').addClass('layui-btn-disabled').attr('title', '需要管理员或专家角色');
            $('#btnRelAdd').addClass('layui-btn-disabled').attr('title', '需要管理员或专家角色');
        }

        function writeBtn(event, text, cls) {
            if (!canManage) {
                return '<a class="layui-btn layui-btn-xs layui-btn-disabled" title="需要管理员或专家角色">'
                    + text + '</a>';
            }
            return '<a class="layui-btn layui-btn-xs' + (cls || '') + '" lay-event="' + event + '">' + text + '</a>';
        }

        /* ================= 关系图谱 ================= */

        function disposeGraph() {
            clearTimeout(graphFitTimer);
            if (graphChart) {
                graphChart.dispose();
                graphChart = null;
            }
            graphRelations = [];
            $('#graphBox').empty();
        }

        function loadGraph() {
            // 快速切换筛选条件时请求可能乱序返回，只有最后一次请求可以更新图谱或显示错误。
            var request = ++graphRequest;
            $('#graphPanel').empty();
            $('#graphTip').text('正在加载关系…');
            var params = {
                relationType: $('#graphTypeSel').val(),
                pageNum: graphPageNum,
                pageSize: graphPageSize
            };
            if (speciesId) {
                params.nodeType = 'SPECIES';
                params.nodeId = speciesId;
            }
            sz.ajax({
                url: sz.ctx + (publicGraph ? '/home/knowledge/graph/page' : '/kn/relation/graph'), type: 'get',
                data: params,
                error: function () {
                    if (request !== graphRequest) { return; }
                    disposeGraph();
                    $('#graphTip').empty();
                    $('#graphPager').empty();
                    $('#graphBox').html(kn.empty('图谱加载失败，请检查网络后重试',
                        '<div style="margin-top:10px"><button type="button" id="btnGraphRetry">重新加载</button></div>'));
                    $('#btnGraphRetry').on('click', loadGraph);
                },
                success: function (page) {
                    if (request !== graphRequest) { return; }
                    // 删除最后一页的关系后，服务端可能返回上一个有效页。
                    graphPageNum = page.pageNum;
                    graphPageSize = page.pageSize;
                    $('#graphTip').text('点击节点查看本页关系和来源');
                    renderGraphPager(page.total);
                    renderGraph(page.list, request);
                }
            });
        }

        function renderGraphPager(total) {
            layui.laypage.render({
                elem: 'graphPager',
                count: total,
                curr: graphPageNum,
                limit: graphPageSize,
                limits: [10, 20, 50, 100],
                layout: total ? ['count', 'prev', 'page', 'next', 'limit', 'skip'] : ['count', 'limit'],
                jump: function (page, first) {
                    if (first) { return; }
                    graphPageNum = page.limit === graphPageSize ? page.curr : 1;
                    graphPageSize = page.limit;
                    loadGraph();
                }
            });
        }

        // 不同类型的节点可能共用数字编号，例如物种 7 和分类 7 需要两个独立的图谱节点。
        function nodeKey(type, id) {
            return type + ':' + id;
        }

        /** 力导布局会把节点推到画布外，布局稳定后按节点包围盒缩放居中。 */
        function fitGraph() {
            if (!graphChart) {
                return;
            }
            graphChart.resize();
            var data = graphChart.getModel().getSeriesByIndex(0).getData();
            var minX = Infinity, maxX = -Infinity, minY = Infinity, maxY = -Infinity;
            for (var i = 0; i < data.count(); i++) {
                var p = data.getItemLayout(i);
                if (!p) {
                    continue;
                }
                minX = Math.min(minX, p[0]);
                maxX = Math.max(maxX, p[0]);
                minY = Math.min(minY, p[1]);
                maxY = Math.max(maxY, p[1]);
            }
            if (!isFinite(minX)) {
                return;
            }
            var zoom = Math.min(graphChart.getWidth() / (maxX - minX + 160),
                (graphChart.getHeight() - 40) / (maxY - minY + 160), 1.2);
            graphChart.setOption({
                series: [{zoom: zoom, center: [(minX + maxX) / 2, (minY + maxY) / 2]}]
            });
        }

        function renderGraph(rows, request, retry) {
            if (request !== graphRequest) { return; }
            disposeGraph();
            if (!rows.length) {
                $('#graphBox').html(kn.empty('该关系类型下暂无已发布关系'));
                return;
            }
            // 切换页签时容器可能还没有高度，等布局完成后再初始化 ECharts。
            if (!document.getElementById('graphBox').clientHeight) {
                if ((retry || 0) < 20) {
                    setTimeout(function () {
                        renderGraph(rows, request, (retry || 0) + 1);
                    }, 120);
                }
                return;
            }
            graphRelations = rows;
            // 同一节点可以参与多条关系。节点按类型和编号去重，每条关系各自保留一条有向边。
            var nodes = [], links = [], seen = {};
            rows.forEach(function (r) {
                [[r.subjectType, r.subjectId, r.subjectName], [r.objectType, r.objectId, r.objectName]]
                    .forEach(function (item) {
                        var key = nodeKey(item[0], item[1]);
                        if (seen[key]) {
                            return;
                        }
                        seen[key] = true;

                        nodes.push({
                            id: key, name: item[2] || (typeText[item[0]] + ' ' + item[1]),
                            nodeType: item[0], rawId: item[1],
                            intro: item[0] === 'ENTITY' ? r.objectIntro : '',
                            source: item[0] === 'ENTITY' ? r.objectSource : '',
                            symbolSize: item[0] === 'SPECIES' ? 34 : 26,
                            category: typeText[item[0]] || item[0],
                            itemStyle: {color: categoryColor[item[0]] || '#616161'}
                        });
                    });
                links.push({
                    source: nodeKey(r.subjectType, r.subjectId), target: nodeKey(r.objectType, r.objectId),
                    relationType: r.relationType, description: r.description || '', source2: r.source || '',
                    label: {show: true, formatter: relationText[r.relationType] || r.relationType}
                });
            });

            graphChart = echarts.init(document.getElementById('graphBox'));
            graphChart.setOption({
                tooltip: {
                    trigger: 'item',
                    formatter: function (params) {
                        if (params.dataType === 'edge') {
                            var d = params.data;
                            return '关系：' + (relationText[d.relationType] || d.relationType)
                                + '<br>说明：' + kn.esc(d.description || '—')
                                + '<br>来源：' + kn.esc(d.source2 || '—');
                        }
                        var n = params.data;
                        var html = kn.esc(n.name) + '（' + (typeText[n.nodeType] || n.nodeType) + '）';
                        if (n.intro) {
                            html += '<br>' + kn.esc(n.intro);
                        }
                        if (n.source) {
                            html += '<br>来源：' + kn.esc(n.source);
                        }
                        return html;
                    }
                },
                legend: {data: ['物种', '分类', '知识实体'], top: 0, left: 0},
                series: [{
                    type: 'graph', layout: 'force', roam: true, draggable: true,
                    categories: [
                        {name: '物种', itemStyle: {color: categoryColor.SPECIES}},
                        {name: '分类', itemStyle: {color: categoryColor.TAXON}},
                        {name: '知识实体', itemStyle: {color: categoryColor.ENTITY}}
                    ],
                    data: nodes, links: links,
                    label: {show: true, position: 'right', fontSize: 12},
                    edgeSymbol: ['none', 'arrow'], edgeSymbolSize: 8,
                    edgeLabel: {show: true, fontSize: 11, color: '#616161'},
                    force: {repulsion: 320, edgeLength: 130, gravity: 0.08},
                    lineStyle: {color: '#9ccc65', width: 1.4, curveness: 0.12}
                }]
            });
            graphChart.off('click');
            graphChart.on('click', function (params) {
                if (params.dataType === 'node') {
                    showNodePanel(params.data);
                }
            });
            graphFitTimer = setTimeout(fitGraph, 1500);
        }

        /** 点击节点后列出本页的相关关系，物种节点可跳转到详情。 */
        function showNodePanel(node) {
            var related = graphRelations.filter(function (r) {
                return (r.subjectType === node.nodeType && String(r.subjectId) === String(node.rawId))
                    || (r.objectType === node.nodeType && String(r.objectId) === String(node.rawId));
            });
            var html = '<h4>' + kn.esc(node.name) + '（' + (typeText[node.nodeType] || node.nodeType) + '）</h4>';
            if (node.intro) {
                html += '<div class="sz-kn-text">' + kn.esc(node.intro) + '</div>';
            }
            if (node.source) {
                html += '<div class="sz-tip">来源：' + kn.esc(node.source) + '</div>';
            }
            if (node.nodeType === 'SPECIES') {
                html += '<div style="margin:8px 0"><a class="layui-btn layui-btn-xs layui-btn-normal" href="'
                    + speciesDetail + node.rawId + '">查看物种详情</a></div>';
            }
            html += '<div class="sz-kn-section"><h4>关联关系（' + related.length + '）</h4>';
            if (!related.length) {
                html += '<div class="sz-tip">暂无关联关系</div>';
            }
            related.forEach(function (r) {
                html += '<div class="sz-kn-rel">'
                    + nodeLink(r.subjectType, r.subjectId, r.subjectName)
                    + ' <em>' + (relationText[r.relationType] || r.relationType) + '</em> '
                    + nodeLink(r.objectType, r.objectId, r.objectName)
                    + (r.description ? '<div class="sz-tip">' + kn.esc(r.description) + '</div>' : '')
                    + (r.source ? '<div class="sz-tip">来源：' + kn.esc(r.source) + '</div>' : '')
                    + '</div>';
            });
            html += '</div>';
            $('#graphPanel').html(html);
        }

        /** 为关系中的物种名称提供详情链接。 */
        function nodeLink(type, id, name) {
            var text = kn.esc(name || (typeText[type] + ' ' + id));
            if (type === 'SPECIES') {
                return '<a href="' + speciesDetail + id + '">' + text + '</a>';
            }
            return text;
        }

        layui.element.on('tab(kbTab)', function (data) {
            if (data.index === 2) {
                loadGraph();
            }
        });
        $('#btnGraphReload').on('click', loadGraph);
        $('#graphTypeSel').on('change', function () {
            graphPageNum = 1;
            loadGraph();
        });
        $(window).on('resize', function () {
            if (graphChart) {
                graphChart.resize();
            }
        });

        // 公开页面只绘制图谱，到这里结束，避免继续初始化后台表格并请求管理接口。
        if (publicGraph) {
            loadGraph();
            return;
        }

        /* ================= 知识实体 ================= */

        // 筛选、列表和弹窗共用中文名称，提交时仍使用后端的类型编码。
        var entityTypes = {SPECIES: '物种', TAXON: '分类', HABITAT: '生境', OTHER: '其他'};
        var entityOptions = Object.keys(entityTypes).map(function (type) {
            return '<option value="' + type + '">' + entityTypes[type] + '</option>';
        }).join('');
        $('#entityTypeSel').append(entityOptions);

        function entityWhere() {
            return {
                keyword: $('#entityKw').val(), entityType: $('#entityTypeSel').val(),
                sortField: 'id', sortDir: 'asc'
            };
        }

        table.render({
            elem: '#entityTable', url: sz.ctx + '/kn/knowledge/entity/page',
            request: {pageName: 'pageNum', limitName: 'pageSize'},
            limit: 10,
            page: {limits: [10, 20, 50]},
            where: entityWhere(),
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            text: {none: '暂无知识实体'},
            parseData: function (res) {
                return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : [], pageNum: res.data ? res.data.pageNum : null};
            },
            done: function (res, curr) {
                if (res.code !== 0) {
                    return;
                }
                if (res.pageNum && res.pageNum !== curr) {
                    reloadEntity(res.pageNum);
                    return;
                }
                if (lastEntityPage !== null && lastEntityPage !== curr) {
                    layer.msg('已切换到第 ' + curr + ' 页，已清空勾选');
                }
                lastEntityPage = curr;
                refreshEntitySelected();
            },
            cols: [[
                {type: 'checkbox', width: 50},
                {field: 'id', title: 'ID', width: 70},
                {field: 'entityName', title: '实体名称', width: 180, templet: function (d) {
                    return kn.esc(d.entityName);
                }},
                {field: 'entityType', title: '类型', width: 90, templet: function (d) {
                    return entityTypes[d.entityType] || kn.esc(d.entityType);
                }},
                {field: 'intro', title: '简介', minWidth: 200, templet: function (d) {
                    return kn.esc(d.intro);
                }},
                {field: 'source', title: '来源', width: 150, templet: function (d) {
                    return kn.esc(d.source);
                }},
                {title: '操作', width: 160, fixed: 'right', templet: function () {
                    return writeBtn('edit', '编辑') + writeBtn('del', '删除', ' layui-btn-danger');
                }}
            ]]
        });

        function relationWhere() {
            return {
                auditStatus: $('#relStatusSel').val(), relationType: $('#relTypeSel').val(),
                sortField: 'id', sortDir: 'asc'
            };
        }

        table.render({
            elem: '#relationTable', url: sz.ctx + '/kn/knowledge/relation/page',
            request: {pageName: 'pageNum', limitName: 'pageSize'},
            limit: 10,
            page: {limits: [10, 20, 50]},
            where: relationWhere(),
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            text: {none: '暂无知识关系'},
            parseData: function (res) {
                return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : [], pageNum: res.data ? res.data.pageNum : null};
            },
            done: function (res, curr) {
                if (res.code !== 0) {
                    return;
                }
                if (res.pageNum && res.pageNum !== curr) {
                    reloadRelation(res.pageNum);
                    return;
                }
                if (lastRelPage !== null && lastRelPage !== curr) {
                    layer.msg('已切换到第 ' + curr + ' 页，已清空勾选');
                }
                lastRelPage = curr;
                refreshRelSelected();
            },
            cols: [[
                {type: 'checkbox', width: 50},
                {field: 'id', title: 'ID', width: 70},
                {field: 'subjectName', title: '主体', width: 150, templet: function (d) {
                    return kn.esc(d.subjectName);
                }},
                {field: 'relationType', title: '关系', width: 90, templet: function (d) {
                    return relationText[d.relationType] || kn.esc(d.relationType);
                }},
                {field: 'objectName', title: '客体', width: 150, templet: function (d) {
                    return kn.esc(d.objectName);
                }},
                {field: 'description', title: '说明', minWidth: 180, templet: function (d) {
                    return kn.esc(d.description);
                }},
                {field: 'source', title: '来源', width: 150, templet: function (d) {
                    return kn.esc(d.source);
                }},
                {field: 'auditStatus', title: '状态', width: 90},
                {title: '操作', width: 190, fixed: 'right', templet: function (d) {
                    var html = '';
                    if (d.auditStatus === 'PENDING') {
                        html += writeBtn('pass', '通过', ' layui-btn-normal')
                            + writeBtn('reject', '驳回', ' layui-btn-warm');
                    }
                    return html + writeBtn('del', '删除', ' layui-btn-danger');
                }}
            ]]
        });

        function refreshEntitySelected() {
            var rows = table.checkStatus('entityTable').data || [];
            $('#entitySelected').text('已选 ' + rows.length + ' 条');
            $('#btnEntityBatch').toggleClass('layui-btn-disabled', !rows.length || !canManage)
                .attr('title', !canManage ? '需要管理员或专家角色' : (rows.length ? '' : '请先勾选记录'));
        }

        function refreshRelSelected() {
            var rows = table.checkStatus('relationTable').data || [];
            $('#relSelected').text('已选 ' + rows.length + ' 条');
            $('#btnRelBatch').toggleClass('layui-btn-disabled', !rows.length || !canManage)
                .attr('title', !canManage ? '需要管理员或专家角色' : (rows.length ? '' : '请先勾选记录'));
        }

        function reloadEntity(pageNum) {
            table.reload('entityTable', {where: entityWhere(), page: {curr: pageNum || 1}});
        }

        function reloadRelation(pageNum) {
            table.reload('relationTable', {where: relationWhere(), page: {curr: pageNum || 1}});
        }

        $('#btnEntitySearch').on('click', function () { reloadEntity(1); });
        $('#btnEntityReset').on('click', function () {
            $('#entityKw').val('');
            $('#entityTypeSel').val('');
            reloadEntity(1);
        });
        $('#btnRelSearch').on('click', function () { reloadRelation(1); });
        $('#btnRelReset').on('click', function () {
            $('#relStatusSel').val('');
            $('#relTypeSel').val('');
            reloadRelation(1);
        });

        table.on('checkbox(entityTable)', refreshEntitySelected);
        table.on('checkbox(relationTable)', refreshRelSelected);

        function openEntity(row) {
            row = row || {};
            var html = '<form class="layui-form sz-dialog" id="entityForm" lay-filter="entityForm" style="padding:16px 20px">'
                + '<div class="layui-form-item"><label class="layui-form-label">名称</label>'
                + '<div class="layui-input-block"><input name="entityName" value="' + kn.esc(row.entityName) + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">类型</label>'
                + '<div class="layui-input-block"><select name="entityType">' + entityOptions + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">来源</label>'
                + '<div class="layui-input-block"><input name="source" value="' + kn.esc(row.source) + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">简介</label>'
                + '<div class="layui-input-block"><textarea name="intro" class="layui-textarea">' + kn.esc(row.intro) + '</textarea></div></div>'
                + '</form>';
            layer.open({
                type: 1, title: row.id ? '编辑实体' : '新增实体', area: ['600px', '480px'], content: html,
                btn: ['保存', '取消'],
                success: function (layero) {
                    layero.find('select[name="entityType"]').val(row.entityType || 'SPECIES');
                    form.render('select', 'entityForm');
                },
                yes: function (index, layero) {
                    var $btn = layero.find('.layui-layer-btn0');
                    if ($btn.hasClass('layui-btn-disabled')) { return; }
                    $btn.addClass('layui-btn-disabled').text('保存中…');
                    var data = {};
                    layero.find('#entityForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                    data.id = row.id || '';
                    sz.ajax({url: sz.ctx + '/kn/knowledge/entity/save', data: data,
                        success: function () { layer.msg('保存成功'); layer.close(index); reloadEntity(1); },
                        error: function (res) {
                            $btn.removeClass('layui-btn-disabled').text('保存');
                            layer.alert((res && res.msg) || '保存失败', {title: '保存失败'});
                        }});
                }
            });
        }

        /** 新增关系：主体取物种，客体可在知识实体与分类节点之间切换。 */
        function openRelation() {
            sz.ajax({
                url: sz.ctx + '/kn/species/page', type: 'get', data: {pageNum: 1, pageSize: 100},
                success: function (page) {
                    var speciesOpts = '<option value="">请选择物种</option>';
                    ((page && page.list) || []).forEach(function (s) {
                        speciesOpts += '<option value="' + s.id + '">' + kn.esc(s.cnName) + '（' + s.id + '）</option>';
                    });
                    var entityOpts = '<option value="">请选择实体</option>';
                    sz.ajax({
                        url: sz.ctx + '/kn/knowledge/entity/list', type: 'get',
                        success: function (list) {
                            (list || []).forEach(function (e) {
                                entityOpts += '<option value="' + e.id + '">' + kn.esc(e.entityName) + '</option>';
                            });
                            var taxonOpts = '<option value="">请选择分类</option>';
                            sz.ajax({
                                url: sz.ctx + '/kn/taxon/list', type: 'get',
                                success: function (taxa) {
                                    (taxa || []).forEach(function (t) {
                                        taxonOpts += '<option value="' + t.id + '">'
                                            + new Array(t.levelNo || 1).join('　') + kn.esc(t.taxonName) + '</option>';
                                    });
                                    showRelationForm(speciesOpts, entityOpts, taxonOpts);
                                }
                            });
                        }
                    });
                }
            });
        }

        // Layui 渲染后的下拉选择通过 form 事件通知，页面只需注册一次。
        form.on('select(relObjectType)', function (data) {
            var $form = $(data.elem).closest('form');
            var isTaxon = data.value === 'TAXON';
            $form.find('#relEntityBox').toggle(!isTaxon);
            $form.find('#relTaxonBox').toggle(isTaxon);
        });

        function showRelationForm(speciesOpts, entityOpts, taxonOpts) {
            var html = '<form class="layui-form sz-dialog" id="relForm" lay-filter="relForm" style="padding:16px 20px">'
                + '<div class="layui-form-item"><label class="layui-form-label">主体物种</label>'
                + '<div class="layui-input-block"><select name="subjectId" lay-search>' + speciesOpts + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">关系</label>'
                + '<div class="layui-input-block"><select name="relationType">'
                + '<option value="FOOD">食物</option><option value="HABITAT">生境</option>'
                + '<option value="CLASSIFY">分类</option><option value="ECOLOGY">生态</option>'
                + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">客体类型</label>'
                + '<div class="layui-input-block"><select name="objectType" lay-filter="relObjectType">'
                + '<option value="ENTITY">知识实体</option><option value="TAXON">分类节点</option>'
                + '</select></div></div>'
                + '<div class="layui-form-item" id="relEntityBox"><label class="layui-form-label">客体实体</label>'
                + '<div class="layui-input-block"><select name="objectEntityId" lay-search>' + entityOpts + '</select></div></div>'
                + '<div class="layui-form-item" id="relTaxonBox" style="display:none"><label class="layui-form-label">客体分类</label>'
                + '<div class="layui-input-block"><select name="objectTaxonId" lay-search>' + taxonOpts + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">来源</label>'
                + '<div class="layui-input-block"><input name="source" class="layui-input" placeholder="关系依据，如《中国动物志》"></div></div>'
                + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">说明</label>'
                + '<div class="layui-input-block"><textarea name="description" class="layui-textarea"></textarea></div></div>'
                + '</form>';
            layer.open({
                type: 1, title: '新增知识关系', area: ['620px', '560px'], content: html,
                btn: ['提交', '取消'],
                success: function () {
                    form.render('select', 'relForm');
                },
                yes: function (index, layero) {
                    var $btn = layero.find('.layui-layer-btn0');
                    if ($btn.hasClass('layui-btn-disabled')) { return; }
                    $btn.addClass('layui-btn-disabled').text('提交中…');
                    var data = {subjectType: 'SPECIES'};
                    layero.find('#relForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                    // 隐藏的下拉框也会被序列化，只取当前客体类型对应的编号提交。
                    data.objectId = data.objectType === 'TAXON' ? data.objectTaxonId : data.objectEntityId;
                    delete data.objectEntityId;
                    delete data.objectTaxonId;
                    sz.ajax({url: sz.ctx + '/kn/knowledge/relation/save', data: data,
                        success: function () { layer.msg('已提交，待审核'); layer.close(index); reloadRelation(1); },
                        error: function (res) {
                            $btn.removeClass('layui-btn-disabled').text('提交');
                            layer.alert((res && res.msg) || '提交失败', {title: '提交失败'});
                        }});
                }
            });
        }

        $('#btnEntityAdd').on('click', function () {
            if (!canManage) {
                layer.msg('当前账号没有维护权限');
                return;
            }
            openEntity(null);
        });
        $('#btnRelAdd').on('click', function () {
            if (!canManage) {
                layer.msg('当前账号没有维护权限');
                return;
            }
            openRelation();
        });

        table.on('tool(entityTable)', function (obj) {
            var d = obj.data;
            if (!canManage) {
                layer.msg('当前账号没有维护权限');
                return;
            }
            if (obj.event === 'edit') { openEntity(d); }
            if (obj.event === 'del') {
                layer.confirm('确定删除实体「' + kn.esc(d.entityName) + '」？被知识关系引用的实体会被拒绝删除。',
                    function (index) {
                        sz.ajax({url: sz.ctx + '/kn/knowledge/entity/remove', data: {id: d.id},
                            success: function () { layer.msg('已删除'); layer.close(index); reloadEntity(1); },
                            error: function (res) {
                                layer.close(index);
                                layer.alert((res && res.msg) || '删除失败', {title: '无法删除'});
                            }});
                    });
            }
        });

        table.on('tool(relationTable)', function (obj) {
            var d = obj.data;
            if (!canManage) {
                layer.msg('当前账号没有维护权限');
                return;
            }
            if (obj.event === 'pass' || obj.event === 'reject') {
                sz.ajax({url: sz.ctx + '/kn/knowledge/relation/audit',
                    data: {id: d.id, auditStatus: obj.event === 'pass' ? 'PUBLISHED' : 'REJECTED'},
                    success: function () { layer.msg('审核完成'); reloadRelation(lastRelPage || 1); }});
            }
            if (obj.event === 'del') {
                layer.confirm('确定删除该关系？删除为逻辑删除。', function (index) {
                    sz.ajax({url: sz.ctx + '/kn/knowledge/relation/remove', data: {id: d.id},
                        success: function () { layer.msg('已删除'); layer.close(index); reloadRelation(lastRelPage || 1); }});
                });
            }
        });

        $('#btnEntityBatch').on('click', function () {
            var rows = table.checkStatus('entityTable').data || [];
            if (!canManage) {
                layer.msg('当前账号没有维护权限');
                return;
            }
            if (!rows.length) {
                layer.msg('请先勾选要删除的实体');
                return;
            }
            var ids = rows.map(function (r) { return r.id; });
            layer.confirm('确定批量删除选中的 ' + ids.length + ' 个知识实体？<br>删除为逻辑删除，'
                + '已被知识关系引用的实体会被逐条拒绝。', function (index) {
                sz.ajax({url: sz.ctx + '/kn/knowledge/entity/batchRemove', data: {ids: ids.join(',')},
                    success: function (result) {
                        layer.close(index);
                        layer.alert(kn.batchHtml(result), {title: '批量删除结果'}, function () {
                            table.checkStatus('entityTable').data = [];
                            refreshEntitySelected();
                            reloadEntity(1);
                        });
                    }});
            });
        });

        $('#btnRelBatch').on('click', function () {
            var rows = table.checkStatus('relationTable').data || [];
            if (!canManage) {
                layer.msg('当前账号没有维护权限');
                return;
            }
            if (!rows.length) {
                layer.msg('请先勾选要删除的关系');
                return;
            }
            var ids = rows.map(function (r) { return r.id; });
            layer.confirm('确定批量删除选中的 ' + ids.length + ' 条知识关系？<br>删除为逻辑删除，'
                + '关系会从图谱与物种详情中移除。', function (index) {
                sz.ajax({url: sz.ctx + '/kn/knowledge/relation/batchRemove', data: {ids: ids.join(',')},
                    success: function (result) {
                        layer.close(index);
                        layer.alert(kn.batchHtml(result), {title: '批量删除结果'}, function () {
                            table.checkStatus('relationTable').data = [];
                            refreshRelSelected();
                            reloadRelation(lastRelPage || 1);
                        });
                    }});
            });
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
