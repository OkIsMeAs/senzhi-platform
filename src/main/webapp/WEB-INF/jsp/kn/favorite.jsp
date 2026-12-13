<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="我的收藏"/></jsp:include>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/module/kn.css">
<script src="${pageContext.request.contextPath}/static/js/module/kn.js"></script>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="物种图鉴 / 我的收藏"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <a class="layui-btn layui-btn-primary" href="${pageContext.request.contextPath}/kn/species">返回物种档案</a>
        <button class="layui-btn layui-btn-danger layui-btn-disabled" id="btnBatchCancel"
                title="请先勾选记录">批量取消收藏</button>
        <span class="sz-kn-selected" id="selectedCount">已选 0 条</span>
        <span class="sz-tip" id="totalTip"></span>
    </div>
    <div id="favoriteBox"></div>
    <table id="favoriteTable" lay-filter="favoriteTable"></table>
</div>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;
        var init = kn.params();
        var pageSizes = [10, 20, 50];
        var initialPageSize = Number(init.limit);
        var lastPage = null;

        table.render({
            elem: '#favoriteTable', url: sz.ctx + '/kn/favorite/page',
            request: {pageName: 'pageNum', limitName: 'pageSize'},
            limit: pageSizes.indexOf(initialPageSize) >= 0 ? initialPageSize : 10,
            page: {limits: pageSizes, curr: Math.max(1, parseInt(init.pageNum, 10) || 1)},
            where: {sortField: init.sortField || '', sortDir: init.sortDir || ''},
            autoSort: false,
            initSort: init.sortField ? {field: init.sortField, type: init.sortDir || 'desc'} : undefined,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            text: {none: '还没有收藏任何物种'},
            parseData: function (res) {
                return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : [], pageNum: res.data ? res.data.pageNum : null,
                    pageSize: res.data ? res.data.pageSize : null};
            },
            done: function (res, curr) {
                if (res.code !== 0) {
                    return;
                }
                $('#totalTip').text('共收藏 ' + (res.count || 0) + ' 个物种');
                if (!res.count) {
                    $('#favoriteBox').html(kn.empty('还没有收藏任何物种',
                        '<div style="margin-top:10px"><a href="' + sz.ctx + '/kn/species">去物种档案挑选</a></div>'));
                } else {
                    $('#favoriteBox').empty();
                }
                // 取消末页最后一条收藏后，按服务端返回的有效页码同步分页栏。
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
                {field: 'cnName', title: '中文名', width: 180, sort: true, templet: function (d) {
                    return kn.esc(d.cnName);
                }},
                {field: 'latinName', title: '学名', width: 220, templet: function (d) {
                    return kn.esc(d.latinName);
                }},
                {field: 'category', title: '类别', width: 90, templet: function (d) {
                    return d.category === 'ANIMAL' ? '动物' : '植物';
                }},
                {field: 'createTime', title: '收藏时间', width: 170, sort: true, templet: function (d) {
                    return kn.time(d.createTime);
                }},
                {title: '操作', width: 200, templet: function () {
                    return '<a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="detail">查看详情</a>'
                        + '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="cancel">取消收藏</a>';
                }}
            ]]
        });

        function refreshSelected() {
            var rows = table.checkStatus('favoriteTable').data || [];
            $('#selectedCount').text('已选 ' + rows.length + ' 条');
            $('#btnBatchCancel').toggleClass('layui-btn-disabled', !rows.length)
                .attr('title', rows.length ? '' : '请先勾选记录');
        }

        function reload(pageNum) {
            var targetPage = pageNum || 1;
            var condition = {
                sortField: init.sortField || '', sortDir: init.sortDir || ''
            };
            kn.syncParams({
                sortField: init.sortField || '', sortDir: init.sortDir || '',
                pageNum: targetPage > 1 ? targetPage : ''
            });
            table.reload('favoriteTable', {where: condition, page: {curr: targetPage}});
        }

        table.on('checkbox(favoriteTable)', refreshSelected);

        table.on('sort(favoriteTable)', function (obj) {
            init.sortField = obj.field;
            init.sortDir = obj.type || '';
            reload(1);
        });

        table.on('tool(favoriteTable)', function (obj) {
            var d = obj.data;
            if (obj.event === 'detail') {
                location.href = sz.ctx + '/kn/species/detailView?id=' + d.speciesId;
            }
            if (obj.event === 'cancel') {
                layer.confirm('确定取消收藏「' + kn.esc(d.cnName) + '」？', function (index) {
                    sz.ajax({
                        url: sz.ctx + '/kn/favorite/remove', data: {speciesId: d.speciesId},
                        success: function () {
                            layer.msg('已取消收藏');
                            layer.close(index);
                            reload(init.pageNum || 1);
                        }
                    });
                });
            }
        });

        $('#btnBatchCancel').on('click', function () {
            var rows = table.checkStatus('favoriteTable').data || [];
            if (!rows.length) {
                layer.msg('请先勾选要取消收藏的物种');
                return;
            }
            // 接口按当前账号和物种编号取消收藏，不能传收藏记录自身的主键。
            var ids = rows.map(function (r) { return r.speciesId; });
            layer.confirm('确定取消选中的 ' + ids.length + ' 个物种收藏？<br>取消后收藏记录将被移除，可重新收藏。',
                function (index) {
                    sz.ajax({url: sz.ctx + '/kn/favorite/batchCancel', data: {speciesIds: ids.join(',')},
                        success: function (result) {
                            layer.close(index);
                            layer.alert(kn.batchHtml(result), {title: '批量取消结果'}, function () {
                                table.checkStatus('favoriteTable').data = [];
                                refreshSelected();
                                reload(init.pageNum || 1);
                            });
                        }});
                });
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
