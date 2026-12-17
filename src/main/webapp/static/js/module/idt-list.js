/** M3 个人图库和管理台共用查询、分页、选择与任务操作。 */
layui.use(['layer', 'laydate', 'laypage'], function () {
    'use strict';
    var $ = layui.jquery;
    var layer = layui.layer;
    var idt = sz.idt;
    var esc = idt.esc;
    var base = sz.ctx + '/idt/task';
    var manage = $('#idtConsole').length > 0;
    var root = manage ? $('#idtConsole') : $('#idtLibrary');
    var initial = idt.parseQuery();
    var sizes = manage ? [10, 20, 50] : [12, 24, 48];
    var limit = sizes.indexOf(Number(initial.pageSize)) >= 0 ? Number(initial.pageSize) : sizes[0];
    var page = 1;
    var rows = [];
    var applied = {};
    var generation = 0;
    var busy = false;
    var reasons = {
        '40001': '任务类型不支持', '40002': '缺少图片', '40003': '文件类型不符', '40004': '图片过大',
        '40006': '图片无法读取', '40007': '图片尺寸超限', '40011': '模型超时', '40012': '模型调用失败',
        '40013': '模型响应异常', '40014': '模型配置缺失', '40015': '未找到可信匹配',
        '40016': '识别队列已满', '40017': '服务中断'
    };

    function finished(row) {
        return row.status === 'SUCCESS' || row.status === 'FAILED';
    }

    function resultName(row) {
        if (row.status !== 'SUCCESS') {
            return idt.statusLabel(row.status);
        }
        if (row.taskType === 'UAV_COUNT' && row.targetCount != null) {
            return row.targetCount + ' 个目标';
        }
        if (row.topIndividualNo) {
            return (row.topSpeciesName || '个体') + ' · ' + row.topIndividualNo;
        }
        return row.topSpeciesName || '未给出物种';
    }

    function checkbox(row, index) {
        return '<input type="checkbox" class="sz-idt-check" data-index="' + index + '" aria-label="选择 '
            + esc(row.taskNo) + '"' + (finished(row) ? '' : ' disabled') + '>';
    }

    function actions(row, index) {
        return '<div class="sz-idt-row-actions"><a href="' + idt.viewUrl(row.id) + '">详情</a>'
            + (finished(row) ? '<button type="button" class="sz-idt-plain" data-retry="' + index + '">重新识别</button>'
                + '<button type="button" class="sz-idt-plain sz-idt-danger" data-delete="' + index
                + '" aria-label="删除 ' + esc(row.taskNo) + '" title="删除"><i class="layui-icon layui-icon-delete"></i></button>' : '')
            + '</div>';
    }

    function card(row, index) {
        var name = resultName(row);
        var score = row.status === 'SUCCESS' && row.taskType !== 'UAV_COUNT' ? idt.percent(row.topScore) : '';
        var photo = row.mediaType !== 'AUDIO' && row.fileId && row.fileName;
        var subtitle = row.status === 'FAILED' ? row.errorMsg : row.topScientificName || row.fileName;
        return '<article class="sz-idt-photo">'
            + '<a class="sz-idt-cover" href="' + idt.viewUrl(row.id) + '" aria-label="查看' + esc(name) + '详情">'
            + '<span class="sz-idt-fallback" aria-hidden="true">' + (row.mediaType === 'AUDIO' ? '声音记录' : '暂无预览') + '</span>'
            + (photo ? '<img loading="lazy" decoding="async" alt="" src="' + idt.previewUrl(row.fileId) + '">' : '')
            + '<span class="sz-idt-kind">' + esc(row.taskTypeName || idt.typeLabel(row.taskType)) + '</span>'
            + '</a>' + checkbox(row, index)
            + '<div class="sz-idt-caption"><div class="sz-idt-titles"><div><h3 title="' + esc(name) + '">'
            + '<a href="' + idt.viewUrl(row.id) + '">' + esc(name) + '</a></h3>'
            + '<small title="' + esc(subtitle) + '">' + esc(subtitle || row.taskNo) + '</small></div>'
            + (score ? '<div class="sz-idt-reading"><b>' + score + '</b>' + idt.confidenceLabel() + '</div>' : '')
            + '</div><div class="sz-idt-photo-foot"><time title="' + esc(row.taskNo) + '">'
            + esc(String(row.createTime || '').slice(0, 16)) + '</time>' + actions(row, index) + '</div></div></article>';
    }

    function tableRow(row, index) {
        var name = row.status === 'FAILED' ? row.errorMsg : (row.status === 'SUCCESS' ? resultName(row) : '—');
        var score = row.status === 'SUCCESS' && row.taskType !== 'UAV_COUNT' ? idt.percent(row.topScore) : '';
        return '<tr><td>' + checkbox(row, index) + '</td>'
            + '<td><a href="' + idt.viewUrl(row.id) + '">' + esc(row.taskNo) + '</a><small>' + esc(row.createTime) + '</small></td>'
            + '<td title="' + esc(row.submitterName) + '">' + esc(row.submitterName || '#' + row.submitterId) + '</td>'
            + '<td>' + esc(row.taskTypeName || idt.typeLabel(row.taskType)) + '<small title="' + esc(row.fileName) + '">'
            + esc(row.fileName || '文件不可用') + '</small></td><td title="' + esc(name) + '">' + esc(name || '—')
            + '<small>' + esc(idt.sourceLabel(row.source) || idt.modeLabel(row.callMode)) + '</small></td>'
            + '<td>' + (score || '—') + '</td><td>' + idt.statusBadge(row.status) + '</td>'
            + '<td>' + esc(idt.costText(row.costMs) || '—') + '</td><td>' + actions(row, index) + '</td></tr>';
    }

    function showStats(groups) {
        var total = 0, success = 0, failed = 0, duration = 0, timed = 0;
        var parts = [];
        groups.forEach(function (group) {
            var n = Number(group.quantity);
            total += n;
            if (group.status === 'SUCCESS') { success += n; }
            if (group.status === 'FAILED') {
                failed += n;
                var reason = reasons[group.errorCode] || (group.errorCode ? '错误 ' + group.errorCode : '原因未记录');
                parts.push('<span>' + esc(reason) + ' <b>' + n + '</b></span>');
            }
            if (finished(group)) {
                timed += Number(group.timed);
                duration += Number(group.duration);
            }
        });
        var done = success + failed;
        $('#idtTotal').text(total);
        $('#idtActive').text('进行中 ' + (total - done) + ' 条');
        $('#idtRate').text(done ? idt.percent(success / done) : '—');
        $('#idtSucceeded').text('成功 ' + success + ' / 已结束 ' + done);
        $('#idtAverage').text(timed ? idt.costText(Math.round(duration / timed)) : '—');
        $('#idtFailed').text(failed);
        $('#idtFailures').text(applied.status === 'FAILED' ? '清除状态筛选 →' : '查看失败任务 →');
        $('#idtReasons').prop('hidden', !failed).html('<b>失败原因</b>' + parts.join(''));
    }

    function selected() {
        return root.find('.sz-idt-check:checked').map(function () { return rows[this.dataset.index]; }).get();
    }

    function updateSelection() {
        var checked = selected();
        var available = root.find('.sz-idt-check:enabled').length;
        $('#idtSelected').text(checked.length);
        $('#idtAll').prop('disabled', !available).prop('checked', available > 0 && available === checked.length)
            .prop('indeterminate', checked.length > 0 && checked.length < available);
        $('#idtBatchRemove').prop('disabled', busy || !checked.length);
        $('#idtBatchRetry').prop('disabled', busy || !checked.some(function (r) { return r.status === 'FAILED'; }));
        root.find('[data-retry],[data-delete]').prop('disabled', busy);
    }

    function render(data) {
        rows = data.list;
        page = data.pageNum;
        var params = $.extend({}, applied, {scope: '', pageNum: page > 1 ? page : '', pageSize: limit === sizes[0] ? '' : limit});
        var query = idt.toQuery(params);
        window.history.replaceState(null, '', location.pathname + (query ? '?' + query : ''));
        if (manage) {
            $('#idtTable tbody').html(rows.map(tableRow).join(''));
            $('#idtExport').attr('href', base + '/export?' + idt.toQuery(applied));
        } else {
            $('#idtTotal').text(data.total + ' 条');
            $('#idtGallery').html(rows.map(card).join(''));
        }
        var filtered = idt.toQuery($.extend({}, applied, {scope: ''}));
        $('#idtEmpty').prop('hidden', !!rows.length).html(filtered ? '没有符合条件的记录，请调整筛选条件。'
            : manage ? '暂无识别任务' : '暂无识别记录，<a class="sz-idt-link" href="' + base + '">去识图工作台</a>');
        updateSelection();
        $('#idtPager').empty();
        if (data.total > sizes[0]) {
            layui.laypage.render({
                elem: 'idtPager', count: data.total, curr: page, limit: limit, limits: sizes, theme: '#18563f',
                layout: ['prev', 'page', 'next', 'limit'], groups: window.innerWidth < 600 ? 2 : 5,
                jump: function (obj, first) {
                    if (first) { return; }
                    limit = obj.limit;
                    load(obj.curr);
                    root[0].scrollIntoView({block: 'start'});
                }
            });
        }
    }

    function listError() {
        root.attr('aria-busy', 'false');
        rows = [];
        $('#idtTable tbody,#idtGallery,#idtPager,#idtTotal').empty();
        $('#idtExport').removeAttr('href');
        $('#idtEmpty').prop('hidden', false).text('加载失败，请重新查询');
        updateSelection();
    }

    function load(number) {
        var token = ++generation;
        root.attr('aria-busy', 'true');
        sz.ajax({
            url: base + '/page', type: 'get', data: $.extend({}, applied, {pageNum: number, pageSize: limit}),
            success: function (data) {
                if (token !== generation) { return; }
                if (!data.list.length && number > 1) {
                    load(Math.max(1, data.pages));
                    return;
                }
                root.attr('aria-busy', 'false');
                render(data);
            },
            error: function () {
                if (token === generation) { listError(); }
            }
        });
        if (manage) {
            $('.sz-idt-metrics strong').text('—');
            $('#idtActive,#idtSucceeded').text('汇总中…');
            $('#idtReasons').prop('hidden', true);
            sz.ajax({
                url: base + '/statistics', type: 'get', data: applied,
                success: function (data) { if (token === generation) { showStats(data); } },
                error: function () { if (token === generation) { $('#idtActive,#idtSucceeded').text('统计暂不可用'); } }
            });
        }
    }

    function search(number) {
        var values = manage ? {scope: 'all'} : {};
        $('#idtFilters').serializeArray().forEach(function (entry) {
            if ($.trim(entry.value)) { values[entry.name] = $.trim(entry.value); }
        });
        if (values.dateFrom && values.dateTo && values.dateFrom > values.dateTo) {
            layer.msg('开始日期不能晚于结束日期');
            return;
        }
        applied = values;
        load(number || 1);
    }

    function setBusy(value) {
        busy = value;
        updateSelection();
    }

    function batch(items, retry) {
        if (!items.length || busy) { return; }
        var message = retry ? '将重新提交 ' + items.length + ' 条失败任务。原记录会保留，图片将再次发送至远程模型，可能产生费用。'
            : '将删除' + (items.length === 1 ? '任务 ' + esc(items[0].taskNo) : '所选 ' + items.length + ' 条任务')
                + '及其候选记录。上传的图片文件会保留。此操作不可撤销。';
        layer.confirm(message, {title: retry ? '重试失败任务' : '删除识别任务', btn: [retry ? '确认重试' : '确认删除', '取消']}, function (index) {
            layer.close(index);
            if (busy) { return; }
            setBusy(true);
            sz.ajax({
                url: base + (retry ? '/batchRetry' : '/batchRemove'),
                data: {ids: items.map(function (row) { return row.id; }).join(',')},
                success: function (result) {
                    setBusy(false);
                    var msg = (retry ? '已重新提交 ' : '已删除 ') + result.successCount + ' 条';
                    if (result.failCount) {
                        var details = result.failList.map(function (item) {
                            var row = items.find(function (entry) { return entry.id === item.id; });
                            return '<li>' + esc(row ? row.taskNo : item.id) + '：' + esc(item.reason) + '</li>';
                        });
                        layer.alert(msg + '，未完成 ' + result.failCount + ' 条<ul class="sz-idt-faillist">' + details.join('') + '</ul>');
                    } else { layer.msg(msg); }
                    load(retry ? 1 : page);
                },
                error: function () { setBusy(false); }
            });
        });
    }

    $('#idtAll').on('change', function () {
        root.find('.sz-idt-check:enabled').prop('checked', this.checked);
        updateSelection();
    });
    root.on('change', '.sz-idt-check', updateSelection);
    $('#idtPick').on('click', function () {
        var picking = root.toggleClass('sz-idt-picking').hasClass('sz-idt-picking');
        $('#idtBatch').prop('hidden', !picking);
        $(this).attr('aria-pressed', String(picking)).text(picking ? '完成' : '批量管理');
        root.find('.sz-idt-check').prop('checked', false);
        updateSelection();
    });
    root.on('click', '[data-delete]', function () { batch([rows[this.dataset.delete]], false); });
    root.on('click', '[data-retry]', function () {
        if (busy) { return; }
        setBusy(true);
        idt.retry(rows[this.dataset.retry].id, function (task) {
            location.href = idt.viewUrl(task.id);
        }, function () { setBusy(false); });
    });
    $('#idtBatchRemove').on('click', function () { batch(selected(), false); });
    $('#idtBatchRetry').on('click', function () {
        batch(selected().filter(function (row) { return row.status === 'FAILED'; }), true);
    });
    $('#idtFailures').on('click', function () {
        $('#idtStatus').val(applied.status === 'FAILED' ? '' : 'FAILED');
        search();
    });
    $('#idtRefresh').on('click', function () { load(page); });
    $('#idtFilters').on('submit', function (e) { e.preventDefault(); search(); })
        .on('reset', function () { setTimeout(search, 0); });
    $('#idtFilters [name]').each(function () {
        if (initial[this.name]) { $(this).val(initial[this.name]); }
    });
    layui.laydate.render({elem: '#idtDateFrom'});
    layui.laydate.render({elem: '#idtDateTo'});
    $('#idtScoreHeading').html(idt.confidenceLabel());
    root[0].addEventListener('error', function (event) {
        if (event.target.tagName === 'IMG') { event.target.hidden = true; }
    }, true);
    // 公共 sz.ajax 在网络错误时仅显示提示，单独恢复本页的交互状态。
    $(document).on('ajaxError', function (_, xhr, options) {
        var path = options.url.split('?')[0];
        if (path === base + '/page') { listError(); }
        if (path === base + '/statistics') { $('#idtActive,#idtSucceeded').text('统计暂不可用'); }
        if ([base + '/retry', base + '/batchRetry', base + '/batchRemove'].indexOf(path) >= 0) { setBusy(false); }
    });
    search(Math.max(1, parseInt(initial.pageNum, 10) || 1));
});
