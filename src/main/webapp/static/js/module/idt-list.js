/**
 * 识别历史 / 任务管理列表：筛选、分页、勾选、单条与批量删除、重新识别。
 * 模块：idt　作者：M3　日期：2026-12-08
 * 筛选条件与页码写在地址栏里，刷新或从详情页返回后保持不变。
 */
layui.use(['table', 'layer', 'laydate'], function () {
    'use strict';

    var $ = layui.jquery;
    var table = layui.table;
    var layer = layui.layer;
    var laydate = layui.laydate;
    var idt = sz.idt;
    var manage = window.SZ_IDT_MANAGE === true;
    var TABLE_ID = 'idtTable';
    var LIMITS = [10, 20, 50];
    var FILTERS = {
        keyword: '#idtKeyword', taskType: '#idtTaskType', status: '#idtStatus',
        callMode: '#idtCallMode', dateFrom: '#idtDateFrom', dateTo: '#idtDateTo'
    };
    var initial = idt.parseQuery();
    var lastPage = 1;

    function filterValues() {
        var values = {};
        for (var key in FILTERS) {
            if (FILTERS.hasOwnProperty(key)) {
                values[key] = $.trim($(FILTERS[key]).val() || '');
            }
        }
        return values;
    }

    function buildWhere() {
        var where = filterValues();
        if (manage) {
            where.scope = 'all';
        }
        return where;
    }

    /** 把当前筛选与页码写回地址栏，不产生新的历史记录。 */
    function saveState(pageNum, pageSize) {
        var params = filterValues();
        params.pageNum = pageNum > 1 ? pageNum : '';
        params.pageSize = pageSize && pageSize !== LIMITS[0] ? pageSize : '';
        var query = idt.toQuery(params);
        if (window.history && window.history.replaceState) {
            window.history.replaceState(null, '', window.location.pathname + (query ? '?' + query : ''));
        }
    }

    function updateSelected() {
        var count = table.checkStatus(TABLE_ID).data.length;
        $('#idtSelected').text(count);
        $('#idtBatchRemove').prop('disabled', count === 0).toggleClass('layui-btn-disabled', count === 0);
    }

    function reload(pageNum) {
        table.reload(TABLE_ID, {where: buildWhere(), page: {curr: pageNum || 1}});
    }

    function currentPage() {
        return lastPage;
    }

    function isFinished(row) {
        return row.status === 'SUCCESS' || row.status === 'FAILED';
    }

    function resultCell(row) {
        if (row.status === 'SUCCESS') {
            if (row.taskType === 'UAV_COUNT' && row.targetCount !== null && row.targetCount !== undefined) {
                return idt.esc(row.topSpeciesName || '') + ' × ' + idt.esc(row.targetCount);
            }
            return idt.esc(row.topSpeciesName) || '—';
        }
        if (row.status === 'FAILED') {
            return '<span title="' + idt.esc(row.errorMsg) + '">' + (idt.esc(row.errorMsg) || '—') + '</span>';
        }
        return '—';
    }

    function sourceCell(row) {
        if (row.status !== 'SUCCESS') {
            return idt.esc(idt.modeLabel(row.callMode));
        }
        return row.simulated ? idt.mockBadge(row) : idt.esc(idt.sourceLabel(row.source));
    }

    function opCell(row) {
        var html = '<a class="layui-btn layui-btn-xs sz-btn-primary" href="' + idt.viewUrl(row.id) + '">详情</a>';
        if (isFinished(row)) {
            html += '<a class="layui-btn layui-btn-xs layui-btn-primary" lay-event="retry">重新识别</a>'
                + '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>';
        }
        return html;
    }

    function columns() {
        var cols = [
            {type: 'checkbox', fixed: 'left'},
            {type: 'numbers', title: '序号', width: 60},
            {field: 'taskNo', title: '任务编号', width: 150, templet: function (row) {
                return '<a class="sz-idt-link" href="' + idt.viewUrl(row.id) + '">' + idt.esc(row.taskNo) + '</a>';
            }},
            {field: 'taskTypeName', title: '任务类型', width: 100, templet: function (row) {
                return idt.esc(row.taskTypeName || idt.typeLabel(row.taskType));
            }},
            {field: 'fileName', title: '原始文件', minWidth: 150, templet: function (row) {
                return idt.esc(row.fileName) || '<span class="sz-tip">文件已不可用</span>';
            }},
            {field: 'topSpeciesName', title: '识别结果', minWidth: 150, templet: resultCell},
            {field: 'topScore', title: '置信度', width: 90, templet: function (row) {
                return row.status === 'SUCCESS' ? (idt.percent(row.topScore) || '—') : '—';
            }},
            {field: 'status', title: '状态', width: 100, templet: function (row) {
                return idt.statusBadge(row.status);
            }},
            {field: 'source', title: '结果来源', width: 110, templet: sourceCell}
        ];
        if (manage) {
            cols.push({field: 'submitterName', title: '提交人', width: 100, templet: function (row) {
                return idt.esc(row.submitterName) || '—';
            }});
        }
        cols.push({field: 'costMs', title: '耗时', width: 90, templet: function (row) {
            return idt.esc(idt.costText(row.costMs)) || '—';
        }});
        cols.push({field: 'createTime', title: '提交时间', width: 165, templet: function (row) {
            return idt.esc(row.createTime);
        }});
        cols.push({title: '操作', width: 200, fixed: 'right', templet: opCell});
        return [cols];
    }

    function emptyText() {
        var hasFilter = idt.toQuery(filterValues()) !== '';
        if (hasFilter) {
            return '没有符合条件的识别任务，请调整筛选条件后重试';
        }
        return manage ? '系统里还没有识别任务'
            : '还没有识别记录，<a class="sz-idt-link" href="' + sz.ctx + '/idt/task">去识图工作台上传第一张图片</a>';
    }

    /** 批量删除结果：全部成功给轻提示，有失败时列出每条原因。 */
    function showBatchResult(result, rowsById) {
        if (!result.failCount) {
            layer.msg('已删除 ' + result.successCount + ' 条');
            return;
        }
        var html = '<div class="sz-idt-confirm">成功删除 ' + idt.esc(result.successCount) + ' 条，<b>'
            + idt.esc(result.failCount) + ' 条未删除</b>：<ul class="sz-idt-faillist">';
        var list = result.failList || [];
        for (var i = 0; i < list.length; i++) {
            var row = rowsById[list[i].id];
            html += '<li>' + idt.esc(row ? row.taskNo : '任务 ' + list[i].id) + '：' + idt.esc(list[i].reason) + '</li>';
        }
        layer.alert(html + '</ul></div>', {title: '批量删除结果', area: ['460px', 'auto']});
    }

    function removeRows(rows) {
        var ids = [];
        var rowsById = {};
        var running = 0;
        for (var i = 0; i < rows.length; i++) {
            ids.push(rows[i].id);
            rowsById[rows[i].id] = rows[i];
            if (!isFinished(rows[i])) {
                running++;
            }
        }
        var html = '<div class="sz-idt-confirm">将删除选中的 <b>' + ids.length + '</b> 条识别任务'
            + (running ? '（其中 ' + running + ' 条仍在进行，会被跳过）' : '') + '。<br>'
            + '删除后任务及其候选结果不再显示，已上传的图片文件不受影响。<br>此操作不可撤销，确定删除吗？</div>';
        layer.confirm(html, {title: '删除识别任务', btn: ['确定删除', '取消']}, function (index) {
            layer.close(index);
            sz.ajax({
                url: sz.ctx + '/idt/task/batchRemove',
                data: {ids: ids.join(',')},
                success: function (result) {
                    showBatchResult(result, rowsById);
                    reload(currentPage());
                }
            });
        });
    }

    function removeOne(row) {
        var html = '<div class="sz-idt-confirm">将删除识别任务 <b>' + idt.esc(row.taskNo) + '</b>（'
            + idt.esc(row.taskTypeName || idt.typeLabel(row.taskType)) + '）。<br>'
            + '删除后任务及其候选结果不再显示，已上传的图片文件不受影响。<br>此操作不可撤销，确定删除吗？</div>';
        layer.confirm(html, {title: '删除识别任务', btn: ['确定删除', '取消']}, function (index) {
            layer.close(index);
            sz.ajax({
                url: sz.ctx + '/idt/task/remove',
                data: {id: row.id},
                success: function () {
                    layer.msg('已删除');
                    reload(currentPage());
                }
            });
        });
    }

    function initFilters() {
        for (var key in FILTERS) {
            if (FILTERS.hasOwnProperty(key) && initial[key]) {
                $(FILTERS[key]).val(initial[key]);
            }
        }
        laydate.render({elem: '#idtDateFrom'});
        laydate.render({elem: '#idtDateTo'});
    }

    function initTable() {
        var pageSize = Number(initial.pageSize);
        table.render({
            elem: '#idtTable',
            id: TABLE_ID,
            url: sz.ctx + '/idt/task/page',
            method: 'get',
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            request: {pageName: 'pageNum', limitName: 'pageSize'},
            where: buildWhere(),
            page: {
                curr: Number(initial.pageNum) > 0 ? Number(initial.pageNum) : 1,
                limit: LIMITS.indexOf(pageSize) < 0 ? LIMITS[0] : pageSize,
                limits: LIMITS,
                layout: ['count', 'prev', 'page', 'next', 'limit', 'skip']
            },
            parseData: sz.tableData,
            text: {none: emptyText()},
            cols: columns(),
            done: function (res, curr) {
                var rows = res && res.data ? res.data : [];
                if (!rows.length && curr > 1 && res.count > 0) {
                    reload(curr - 1);
                    return;
                }
                lastPage = curr;
                saveState(curr, this.limit);
                updateSelected();
            },
            error: function (xhr) {
                if (xhr && xhr.status === 401) {
                    window.location.href = sz.ctx + '/sys/auth/login';
                }
            }
        });
    }

    $('#idtSearch').on('click', function () {
        var values = filterValues();
        if (values.dateFrom && values.dateTo && values.dateFrom > values.dateTo) {
            layer.msg('开始日期不能晚于结束日期');
            return;
        }
        table.reload(TABLE_ID, {where: buildWhere(), page: {curr: 1}, text: {none: emptyText()}});
    });

    $('#idtKeyword').on('keydown', function (event) {
        if (event.keyCode === 13) {
            $('#idtSearch').trigger('click');
        }
    });

    $('#idtReset').on('click', function () {
        for (var key in FILTERS) {
            if (FILTERS.hasOwnProperty(key)) {
                $(FILTERS[key]).val('');
            }
        }
        $('#idtSearch').trigger('click');
    });

    $('#idtBatchRemove').on('click', function () {
        var rows = table.checkStatus(TABLE_ID).data;
        if (!rows.length) {
            layer.msg('请先勾选要删除的识别任务');
            return;
        }
        removeRows(rows);
    });

    table.on('checkbox(idtTable)', updateSelected);

    table.on('tool(idtTable)', function (obj) {
        if (obj.event === 'del') {
            removeOne(obj.data);
        }
        if (obj.event === 'retry') {
            idt.retry(obj.data.id, function (task) {
                window.location.href = idt.viewUrl(task.id);
            });
        }
    });

    initFilters();
    initTable();
});
