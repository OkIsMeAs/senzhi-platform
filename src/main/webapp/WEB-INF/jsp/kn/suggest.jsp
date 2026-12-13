<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="物种建议"/></jsp:include>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/module/kn.css">
<script src="${pageContext.request.contextPath}/static/js/module/kn.js"></script>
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
        <button class="layui-btn layui-btn-primary" id="btnReset">重置</button>
        <button class="layui-btn layui-btn-normal" id="btnAdd">提交建议</button>
        <button class="layui-btn layui-btn-danger layui-btn-disabled" id="btnBatchDel"
                title="请先勾选记录">批量删除</button>
        <span class="sz-kn-selected" id="selectedCount">已选 0 条</span>
        <span class="sz-tip">已审核的建议作为审核依据保留，不支持删除</span>
    </div>
    <table id="suggestTable" lay-filter="suggestTable"></table>
</div>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;
        var init = kn.params();
        var pageSizes = [10, 20, 50];
        var initialPageSize = Number(init.limit);
        var lastPage = null;
        var canReview = ${sessionScope.LOGIN_USER.roleCodes.contains('ROLE_ADMIN')
            || sessionScope.LOGIN_USER.roleCodes.contains('ROLE_SUPER_ADMIN')};
        var statusText = {PENDING: '待审', APPROVED: '已通过', REJECTED: '已驳回'};

        $('#statusSel').val(init.auditStatus || '');

        table.render({
            elem: '#suggestTable', url: sz.ctx + '/kn/suggest/page',
            request: {pageName: 'pageNum', limitName: 'pageSize'},
            limit: pageSizes.indexOf(initialPageSize) >= 0 ? initialPageSize : 10,
            page: {limits: pageSizes, curr: Math.max(1, parseInt(init.pageNum, 10) || 1)},
            where: {auditStatus: $('#statusSel').val(),
                sortField: init.sortField || '', sortDir: init.sortDir || ''},
            autoSort: false,
            initSort: init.sortField ? {field: init.sortField, type: init.sortDir || 'desc'} : undefined,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            text: {none: '暂无物种建议'},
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
                {field: 'id', title: 'ID', width: 70},
                {field: 'speciesName', title: '物种', width: 160, templet: function (d) {
                    return kn.esc(d.speciesName);
                }},
                {field: 'suggestContent', title: '建议内容', minWidth: 220, templet: function (d) {
                    return kn.esc(d.suggestContent);
                }},
                {field: 'submitterName', title: '提交人', width: 110, templet: function (d) {
                    return kn.esc(d.submitterName);
                }},
                {field: 'auditStatus', title: '状态', width: 100, sort: true, templet: function (d) {
                    return statusText[d.auditStatus] || kn.esc(d.auditStatus);
                }},
                {field: 'createTime', title: '提交时间', width: 160, sort: true, templet: function (d) {
                    return kn.time(d.createTime);
                }},
                {field: 'auditOpinion', title: '审核意见', width: 180, templet: function (d) {
                    return kn.esc(d.auditOpinion);
                }},
                {title: '操作', width: 190, fixed: 'right', templet: function (d) {
                    var html = '';
                    // 只有待审建议能删除，审核按钮还要求管理员权限。服务端会再次校验权限和状态。
                    if (d.auditStatus === 'PENDING') {
                        if (canReview) {
                            html += '<a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="pass">通过</a>'
                                + '<a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="reject">驳回</a>';
                        }
                        html += '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>';
                    } else {
                        html += '<a class="layui-btn layui-btn-xs layui-btn-disabled" '
                            + 'title="已审核的建议需保留审核依据">删除</a>';
                    }
                    return html;
                }}
            ]]
        });

        function refreshSelected() {
            var rows = table.checkStatus('suggestTable').data || [];
            $('#selectedCount').text('已选 ' + rows.length + ' 条');
            $('#btnBatchDel').toggleClass('layui-btn-disabled', !rows.length)
                .attr('title', rows.length ? '' : '请先勾选记录');
        }

        function reload(pageNum) {
            var targetPage = pageNum || 1;
            var condition = {
                auditStatus: $('#statusSel').val(),
                sortField: init.sortField || '', sortDir: init.sortDir || ''
            };
            kn.syncParams({
                auditStatus: condition.auditStatus,
                sortField: init.sortField || '', sortDir: init.sortDir || '',
                pageNum: targetPage > 1 ? targetPage : ''
            });
            table.reload('suggestTable', {where: condition, page: {curr: targetPage}});
        }

        $('#btnSearch').on('click', function () { reload(1); });

        $('#btnReset').on('click', function () {
            $('#statusSel').val('');
            init.sortField = '';
            init.sortDir = '';
            kn.syncParams({auditStatus: '', sortField: '', sortDir: '', pageNum: ''});
            reload(1);
        });

        table.on('checkbox(suggestTable)', refreshSelected);

        table.on('sort(suggestTable)', function (obj) {
            init.sortField = obj.field;
            init.sortDir = obj.type || '';
            reload(1);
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
                    var $btn = layero.find('.layui-layer-btn0');
                    if ($btn.hasClass('layui-btn-disabled')) { return; }
                    $btn.addClass('layui-btn-disabled').text('提交中…');
                    var data = {};
                    layero.find('#suggestForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                    sz.ajax({url: sz.ctx + '/kn/suggest/submit', data: data,
                        success: function () { layer.msg('已提交'); layer.close(index); reload(1); },
                        error: function (res) {
                            $btn.removeClass('layui-btn-disabled').text('提交');
                            layer.alert((res && res.msg) || '提交失败', {title: '提交失败'});
                        }});
                }
            });
        });

        table.on('tool(suggestTable)', function (obj) {
            var d = obj.data;
            // 通过和驳回共用审核接口，审核意见随结果一起保存，便于提交人查看。
            if (obj.event === 'pass' || obj.event === 'reject') {
                layer.prompt({title: '审核意见', formType: 2}, function (value, index) {
                    sz.ajax({url: sz.ctx + '/kn/suggest/audit',
                        data: {id: d.id, auditStatus: obj.event === 'pass' ? 'APPROVED' : 'REJECTED', auditOpinion: value},
                        success: function () { layer.msg('审核完成'); layer.close(index); reload(init.pageNum || 1); }});
                });
            }
            if (obj.event === 'del') {
                layer.confirm('确定删除该建议？删除为逻辑删除。', function (index) {
                    sz.ajax({url: sz.ctx + '/kn/suggest/remove', data: {id: d.id},
                        success: function () { layer.msg('已删除'); layer.close(index); reload(init.pageNum || 1); }});
                });
            }
        });

        $('#btnBatchDel').on('click', function () {
            var rows = table.checkStatus('suggestTable').data || [];
            if (!rows.length) {
                layer.msg('请先勾选要删除的建议');
                return;
            }
            var ids = rows.map(function (r) { return r.id; });
            layer.confirm('确定批量删除选中的 ' + ids.length + ' 条建议？<br>删除为逻辑删除，'
                + '已审核的建议会逐条拒绝并保留审核依据。', function (index) {
                sz.ajax({url: sz.ctx + '/kn/suggest/batchRemove', data: {ids: ids.join(',')},
                    success: function (result) {
                        layer.close(index);
                        layer.alert(kn.batchHtml(result), {title: '批量删除结果'}, function () {
                            table.checkStatus('suggestTable').data = [];
                            refreshSelected();
                            reload(init.pageNum || 1);
                        });
                    }});
            });
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
