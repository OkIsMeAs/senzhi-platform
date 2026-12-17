(function () {
    'use strict';
    var root = document.getElementById('sm-samples');
    var filter = document.getElementById('sm-filter');
    var entries = document.getElementById('sm-rows');
    var listEmpty = document.getElementById('sm-list-empty');
    var message = document.getElementById('sm-message');
    var all = document.getElementById('sm-all');
    var batch = document.getElementById('sm-delete');
    var previous = document.getElementById('sm-prev');
    var next = document.getElementById('sm-next');
    var admin = root.dataset.admin === 'true';
    var currentPage = 1;
    var requestNumber = 0;
    var statisticsRequest = 0;
    var api = sz.ctx + '/sm/sample/';
    var chart;
    var auditNames = {PENDING: '待审核', APPROVED: '已通过', REJECTED: '已驳回'};

    function fields(form) {
        var data = {};
        new FormData(form).forEach(function (value, key) {
            if (value !== '') data[key] = value;
        });
        return data;
    }

    function button(label, action) {
        var element = document.createElement('button');
        element.type = 'button';
        element.textContent = label;
        element.addEventListener('click', action);
        return element;
    }

    function render(item) {
        var writable = admin || root.dataset.userId === String(item.collectorId);
        var row = document.createElement('tr');
        row.className = 'sm-row';
        var selectionCell = row.insertCell();
        var check = document.createElement('input');
        check.type = 'checkbox';
        check.value = item.id;
        check.setAttribute('aria-label', '选择样本 ' + item.sampleNo);
        check.addEventListener('change', selection);
        selectionCell.appendChild(check);

        var sampleCell = row.insertCell();
        var description = document.createElement('div');
        description.className = 'sm-sample-media';
        sampleCell.appendChild(description);
        var thumbnail = document.createElement('span');
        thumbnail.className = 'sm-sample-thumb';
        thumbnail.setAttribute('aria-hidden', 'true');
        var icon = document.createElement('i');
        icon.className = 'layui-icon ' + (item.mediaType === 'AUDIO' ? 'layui-icon-headset' : 'layui-icon-picture');
        thumbnail.appendChild(icon);
        var previewUrl = api + 'preview?id=' + encodeURIComponent(item.id);
        if (item.mediaType === 'IMAGE') {
            var picture = document.createElement('img');
            picture.alt = '';
            picture.loading = 'lazy';
            picture.src = previewUrl;
            picture.addEventListener('error', function () { picture.remove(); });
            thumbnail.appendChild(picture);
        }
        description.appendChild(thumbnail);
        var identity = document.createElement('div');
        description.appendChild(identity);
        appendText(identity, 'sm-sample-name', item.fileName || '附件不可用');
        appendText(identity, 'sm-sample-number', item.sampleNo);
        var mediaCell = row.insertCell();
        appendText(mediaCell, 'sm-cell-label', '介质');
        appendText(mediaCell, '', item.mediaType === 'AUDIO' ? '音频' : '图片');
        var speciesCell = row.insertCell();
        appendText(speciesCell, 'sm-cell-label', '物种');
        appendText(speciesCell, '', item.speciesId == null ? '待鉴定' : String(item.speciesId));
        var auditCell = row.insertCell();
        appendText(auditCell, 'sm-cell-label', '审核');
        var tone = {PENDING: 'pending', APPROVED: 'approved', REJECTED: 'rejected'}[item.auditStatus];
        appendText(auditCell, 'sm-audit sm-audit-' + (tone || 'pending'), auditNames[item.auditStatus] || item.auditStatus);
        var actions = document.createElement('div');
        actions.className = 'sm-row-actions';
        row.insertCell().appendChild(actions);
        var preview = document.createElement('a');
        preview.href = previewUrl;
        preview.target = '_blank';
        preview.rel = 'noopener';
        preview.textContent = item.mediaType === 'AUDIO' ? '试听' : '预览';
        actions.appendChild(preview);
        var relate = button('关联物种', function () {
            var species = prompt('输入物种 ID，留空解除关联', item.speciesId || '');
            if (species === null) return;
            species = species.trim();
            if (species && !/^[1-9][0-9]*$/.test(species)) {
                message.textContent = '请输入有效的物种 ID。';
                return;
            }
            sz.ajax({url: api + 'relate', data: {id: item.id, speciesId: species}, success: function () {
                message.textContent = '物种关联已更新。';
                load(currentPage);
                statistics();
            }});
        });
        var remove = button('删除', function () {
            if (!confirm('删除这条样本？已有观察关联的样本将保留。')) return;
            sz.ajax({url: api + 'remove', data: {id: item.id}, success: function () {
                message.textContent = '样本已删除。';
                load(currentPage);
                statistics();
            }});
        });
        remove.classList.add('sm-danger');
        [relate, remove].forEach(function (operation) {
            operation.disabled = !writable;
            if (!writable) operation.title = '当前身份仅可查看该样本';
            actions.appendChild(operation);
        });
        if (admin && item.auditStatus === 'PENDING') {
            actions.appendChild(button('通过', function () { audit(item.id, 'APPROVED'); }));
            var reject = button('驳回', function () { audit(item.id, 'REJECTED'); });
            reject.classList.add('sm-danger');
            actions.appendChild(reject);
        }
        entries.appendChild(row);
    }

    function appendText(parent, className, text) {
        var node = document.createElement('span');
        node.className = className;
        node.textContent = text;
        parent.appendChild(node);
    }

    function audit(id, outcome) {
        sz.ajax({url: api + 'audit', data: {id: id, status: outcome}, success: function () {
            message.textContent = '审核已保存。';
            load(currentPage);
            statistics();
        }});
    }

    function boxes() {
        return Array.prototype.slice.call(entries.querySelectorAll('input[type=checkbox]'));
    }

    function selection() {
        var count = boxes().filter(function (box) { return box.checked; }).length;
        document.getElementById('sm-selected').textContent = '已选 ' + count + ' 条';
        batch.disabled = count === 0;
        all.checked = count > 0 && count === boxes().length;
        all.indeterminate = count > 0 && count < boxes().length;
    }

    function load(page) {
        var params = fields(filter);
        var version = ++requestNumber;
        params.pageNum = page;
        sz.ajax({url: api + 'page', type: 'get', data: params, success: function (data) {
            if (requestNumber !== version) return;
            currentPage = data.pageNum;
            entries.textContent = '';
            data.list.forEach(render);
            listEmpty.hidden = data.list.length > 0;
            if (!listEmpty.hidden) listEmpty.textContent = '暂无符合条件的样本。';
            previous.disabled = currentPage <= 1;
            next.disabled = currentPage >= data.pages;
            all.disabled = !data.list.length;
            document.getElementById('sm-page').textContent = '共 ' + data.total + ' 条 · 第 '
                + currentPage + '/' + Math.max(data.pages, 1) + ' 页';
            selection();
        }});
    }

    function statistics() {
        var version = ++statisticsRequest;
        var params = Object.assign(fields(filter), fields(document.getElementById('sm-stat-filter')));
        if (params.end) {
            var day = new Date(params.end + 'T00:00:00Z');
            day.setUTCDate(day.getUTCDate() + 1);
            params.end = day.toISOString().slice(0, 10);
        }
        sz.ajax({url: api + 'statistics', type: 'get', data: params, success: function (data) {
            if (version !== statisticsRequest) return;
            var groups = {};
            if (params.speciesId) {
                groups[params.speciesId === '0' ? '待鉴定' : '物种 ' + params.speciesId] = {IMAGE: 0, AUDIO: 0};
            }
            data.rows.forEach(function (row) {
                var label = row.speciesId == null ? '待鉴定' : '物种 ' + row.speciesId;
                if (!groups[label]) groups[label] = {IMAGE: 0, AUDIO: 0};
                groups[label][row.mediaType] = row.total;
            });
            var labels = Object.keys(groups);
            var list = document.getElementById('sm-stat-values');
            list.textContent = '';
            labels.forEach(function (label) {
                var line = document.createElement('li');
                line.textContent = label + ' · 图片 ' + groups[label].IMAGE + ' · 音频 ' + groups[label].AUDIO;
                list.appendChild(line);
            });
            document.getElementById('sm-stat-time').textContent = '统计时间 '
                + new Date(data.generatedAt).toLocaleString();
            document.getElementById('sm-stat-empty').hidden = labels.length > 0;
            var graph = document.getElementById('sm-stats');
            graph.hidden = !labels.length || !window.echarts;
            if (!graph.hidden) {
                if (!chart) {
                    chart = echarts.init(graph, sz.chartTheme);
                    window.addEventListener('resize', function () { if (!graph.hidden) chart.resize(); });
                }
                chart.resize();
                chart.setOption({
                    color: ['#b2e599', '#6ac9c0'],
                    grid: {left: 10, right: 14, top: 42, bottom: 8, containLabel: true},
                    tooltip: {trigger: 'axis'},
                    legend: {data: ['图片', '音频']},
                    xAxis: {type: 'category', data: labels},
                    yAxis: {type: 'value', minInterval: 1},
                    series: ['IMAGE', 'AUDIO'].map(function (kind, index) {
                        return {name: index ? '音频' : '图片', type: 'bar', barMaxWidth: 40,
                            data: labels.map(function (label) { return groups[label][kind]; })};
                    })
                });
            }
        }});
    }

    layui.use(['layer'], function () {
        filter.addEventListener('submit', function (event) { event.preventDefault(); load(1); statistics(); });
        document.getElementById('sm-stat-filter').addEventListener('submit', function (event) { event.preventDefault(); statistics(); });
        previous.addEventListener('click', function () { load(currentPage - 1); });
        next.addEventListener('click', function () { load(currentPage + 1); });
        all.addEventListener('change', function () {
            boxes().forEach(function (box) { box.checked = all.checked; });
            selection();
        });
        batch.addEventListener('click', function () {
            var ids = boxes().filter(function (box) { return box.checked; }).map(function (box) { return box.value; });
            if (!ids.length || !confirm('删除本页选中的 ' + ids.length + ' 条样本？已有观察关联的样本将保留。')) return;
            sz.ajax({url: api + 'batchRemove', data: {ids: ids.join(',')}, success: function (report) {
                message.textContent = '删除成功 ' + report.successCount + ' 条，失败 ' + report.failCount + ' 条。'
                    + report.failItems.map(function (item) { return item.id + '：' + item.reason; }).join('；');
                load(currentPage);
                statistics();
            }});
        });
        load(1);
        statistics();
    });
}());
