<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="超管概览"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="概览 / 超管概览"/></jsp:include>

<div class="sz-panel overview-filter">
    <div class="sz-toolbar">
        <label class="sz-tip">日期</label>
        <input type="text" id="dateFrom" class="layui-input sz-input sz-input-sm" placeholder="开始日期" readonly>
        <span class="sz-tip">至</span>
        <input type="text" id="dateTo" class="layui-input sz-input sz-input-sm" placeholder="结束日期" readonly>
        <select id="orgSel" class="sz-input"><option value="">全部单位</option></select>
        <select id="workareaSel" class="sz-input"><option value="">全部作业区</option></select>
        <select id="categorySel" class="sz-input">
            <option value="">全部物种类别</option>
            <option value="ANIMAL">动物</option>
            <option value="PLANT">植物</option>
        </select>
        <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        <button class="layui-btn layui-btn-primary" id="btnReset">重置</button>
        <span class="sz-tip" id="genTip"></span>
    </div>
</div>

<div class="sz-cards" id="cards"></div>

<div class="sz-charts">
    <div class="sz-chart">
        <h3>观测点分布<small>点击点位查看明细</small></h3>
        <div id="chartMap" style="height:340px;"></div>
    </div>
    <div class="sz-chart">
        <h3>任务进度<small>点击柱条进入任务列表</small></h3>
        <div id="chartTask" style="height:340px;"></div>
    </div>
</div>

<div class="sz-charts">
    <div class="sz-chart">
        <h3>物种类别<small>点击扇区筛选</small></h3>
        <div id="chartSpecies" style="height:280px;"></div>
    </div>
    <div class="sz-chart">
        <h3>样本统计（媒体类型 / 审核状态）</h3>
        <div id="chartSample" style="height:280px;"></div>
    </div>
</div>

<div class="sz-chart" style="margin-bottom:20px;">
    <h3>注册用户按月分布</h3>
    <div id="chartUser" style="height:230px;"></div>
</div>

<div class="sz-panel">
    <h3>观测明细（最多 300 条，点击行进入详情）</h3>
    <table id="detailTable" lay-filter="detailTable"></table>
</div>

<script src="${pageContext.request.contextPath}/static/lib/echarts/echarts.min.js"></script>
<script>
    layui.use(['table', 'layer', 'laydate'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery, laydate = layui.laydate;

        laydate.render({elem: '#dateFrom', type: 'date'});
        laydate.render({elem: '#dateTo', type: 'date'});

        var charts = {};
        var optionsFilled = false;

        function showEmpty(id, message) {
            const element = document.getElementById(id);
            if (charts[id]) {
                charts[id].dispose();
                delete charts[id];
            }
            element.classList.add('chart-empty');
            element.textContent = message;
        }

        function chart(id) {
            const element = document.getElementById(id);
            if (element.classList.contains('chart-empty')) {
                element.classList.remove('chart-empty');
                element.textContent = '';
            }
            if (!charts[id]) {
                charts[id] = echarts.init(document.getElementById(id), sz.chartTheme);
            }
            return charts[id];
        }

        function filterParams() {
            return {
                dateFrom: $('#dateFrom').val(),
                dateTo: $('#dateTo').val(),
                orgId: $('#orgSel').val(),
                workareaId: $('#workareaSel').val(),
                speciesCategory: $('#categorySel').val()
            };
        }

        function fillOptions(filters) {
            if (optionsFilled || !filters) {
                return;
            }
            optionsFilled = true;
            var orgHtml = '<option value="">全部单位</option>';
            (filters.orgs || []).forEach(function (o) {
                orgHtml += '<option value="' + o.id + '">' + o.name + '</option>';
            });
            $('#orgSel').html(orgHtml);

            var waHtml = '<option value="">全部作业区</option>';
            (filters.workareas || []).forEach(function (o) {
                waHtml += '<option value="' + o.id + '">' + o.name + '</option>';
            });
            $('#workareaSel').html(waHtml);
        }

        function renderCards(cards) {
            var items = [
                ['注册用户', cards.userCount], ['物种档案', cards.speciesCount],
                ['识图任务', cards.identifyCount], ['观察记录', cards.observationCount],
                ['野外任务', cards.taskCount], ['社区帖子', cards.postCount],
                ['样本总数', cards.sampleCount]
            ];
            var html = '';
            items.forEach(function (it) {
                var val = (it[1] === null || it[1] === undefined) ? 0 : it[1];
                html += '<div class="sz-card"><div class="sz-card-num">' + val + '</div>'
                    + '<div class="sz-card-label">' + it[0] + '</div></div>';
            });
            $('#cards').html(html);
        }

        function renderMap(points) {
            if (!points || !points.length) {
                showEmpty('chartMap', '当前条件下暂无观测记录');
                return;
            }
            var c = chart('chartMap');
            c.clear();
            var data = (points || []).map(function (p) {
                return {value: [Number(p.longitude), Number(p.latitude)], name: p.obsNo, raw: p};
            });
            var lngs = data.map(function (d) { return d.value[0]; });
            var lats = data.map(function (d) { return d.value[1]; });
            var padLng = Math.max((Math.max.apply(null, lngs) - Math.min.apply(null, lngs)) * 0.15, 0.01);
            var padLat = Math.max((Math.max.apply(null, lats) - Math.min.apply(null, lats)) * 0.15, 0.01);
            c.setOption({
                grid: {left: 60, right: 30, top: 40, bottom: 45},
                tooltip: {
                    trigger: 'item',
                    formatter: function (p) {
                        var r = p.data.raw || {};
                        return '<b>' + (r.speciesName || '未鉴定') + '</b><br/>编号：' + (r.obsNo || '-')
                            + '<br/>作业区：' + (r.workareaName || '-')
                            + '<br/>时间：' + (r.observeTime || '-')
                            + '<br/>经度：' + r.longitude + '<br/>纬度：' + r.latitude;
                    }
                },
                xAxis: {
                    type: 'value', name: '经度',
                    min: Math.min.apply(null, lngs) - padLng,
                    max: Math.max.apply(null, lngs) + padLng,
                    scale: true, nameLocation: 'middle', nameGap: 26,
                    axisLabel: {formatter: function (v) { return Number(v).toFixed(3); }}
                },
                yAxis: {
                    type: 'value', name: '纬度',
                    min: Math.min.apply(null, lats) - padLat,
                    max: Math.max.apply(null, lats) + padLat,
                    scale: true,
                    axisLabel: {formatter: function (v) { return Number(v).toFixed(3); }}
                },
                series: [{
                    type: 'scatter', symbolSize: 11,
                    itemStyle: {color: '#80dcb7', opacity: 0.85},
                    emphasis: {itemStyle: {color: '#efb27c'}},
                    data: data
                }]
            }, true);
            c.off('click');
            c.on('click', function (params) {
                var raw = params.data && params.data.raw;
                if (raw && raw.id) {
                    location.href = sz.ctx + '/obs/observation/detailView?id=' + raw.id;
                }
            });
        }

        function renderTask(rows) {
            if (!rows || !rows.length) {
                showEmpty('chartTask', '暂无任务数据');
                return;
            }
            var c = chart('chartTask');
            c.clear();
            var labels = [], values = [];
            rows.forEach(function (r) { labels.push(r.label || r.status); values.push(r.cnt); });
            c.setOption({
                grid: {left: 90, right: 40, top: 30, bottom: 30},
                tooltip: {trigger: 'axis', axisPointer: {type: 'shadow'}},
                xAxis: {type: 'value'},
                yAxis: {type: 'category', data: labels, inverse: true},
                series: [{
                    type: 'bar', data: values, barMaxWidth: 22,
                    itemStyle: {color: '#68c6a4', borderRadius: [0, 6, 6, 0]},
                    label: {show: true, position: 'right', color: '#d1ded8'}
                }]
            }, true);
            c.off('click');
            c.on('click', function () { location.href = sz.ctx + '/wk/task/list'; });
        }

        function renderSpecies(rows) {
            if (!rows || !rows.length) {
                showEmpty('chartSpecies', '暂无物种数据');
                return;
            }
            var c = chart('chartSpecies');
            c.clear();
            var pie = (rows || []).map(function (r) { return {name: r.label || r.name, value: r.cnt, raw: r.name}; });
            c.setOption({
                tooltip: {trigger: 'item', formatter: '{b}: {c} ({d}%)'},
                legend: {bottom: 0},
                series: [{
                    type: 'pie', radius: ['42%', '66%'], center: ['50%', '45%'],
                    data: pie, label: {color: '#d1ded8', formatter: '{b}: {c}'},
                    itemStyle: {borderColor: '#111b19', borderWidth: 2}
                }]
            }, true);
            c.off('click');
            c.on('click', function (p) {
                var raw = p.data && p.data.raw;
                if (raw) {
                    $('#categorySel').val(raw);
                    load();
                }
            });
        }

        function renderSample(media, audit) {
            if ((!media || !media.length) && (!audit || !audit.length)) {
                showEmpty('chartSample', '暂无样本数据');
                return;
            }
            var c = chart('chartSample');
            c.clear();
            c.setOption({
                tooltip: {trigger: 'item', formatter: '{b}: {c} ({d}%)'},
                legend: {bottom: 0},
                title: [
                    {text: '媒体类型', left: '24%', top: 6, textAlign: 'center',
                        textStyle: {fontSize: 12, color: '#b3c6be'}},
                    {text: '审核状态', left: '74%', top: 6, textAlign: 'center',
                        textStyle: {fontSize: 12, color: '#b3c6be'}}
                ],
                series: [
                    {
                        type: 'pie', radius: ['34%', '56%'], center: ['25%', '52%'],
                        data: (media || []).map(function (r) { return {name: r.label || r.name, value: r.cnt}; }),
                        label: {color: '#d1ded8', formatter: '{b}\n{c}'}
                    },
                    {
                        type: 'pie', radius: ['34%', '56%'], center: ['75%', '52%'],
                        data: (audit || []).map(function (r) { return {name: r.label || r.name, value: r.cnt}; }),
                        label: {color: '#d1ded8', formatter: '{b}\n{c}'}
                    }
                ]
            }, true);
        }

        function renderUser(rows) {
            var c = chart('chartUser');
            c.clear();
            var months = [], counts = [];
            (rows || []).forEach(function (r) { months.push(r.ym); counts.push(r.cnt); });
            c.setOption({
                tooltip: {trigger: 'axis'},
                grid: {left: 50, right: 30, top: 30, bottom: 40},
                xAxis: {type: 'category', data: months},
                yAxis: {type: 'value'},
                series: [{
                    type: 'line', smooth: true, data: counts, areaStyle: {opacity: 0.18},
                    itemStyle: {color: '#80dcb7'}
                }]
            }, true);
        }

        function renderTable(points) {
            table.render({
                elem: '#detailTable',
                data: points || [],
                page: true,
                limit: 10,
                limits: [10, 20, 50, 100],
                cols: [[
                    {field: 'obsNo', title: '观察编号', width: 130},
                    {field: 'speciesName', title: '物种', width: 150},
                    {field: 'workareaName', title: '作业区', width: 160},
                    {field: 'observeTime', title: '观察时间', width: 180},
                    {field: 'longitude', title: '经度', width: 120},
                    {field: 'latitude', title: '纬度', width: 120},
                    {field: 'speciesCategory', title: '类别', width: 90,
                        templet: function (d) {
                            return d.speciesCategory === 'ANIMAL' ? '动物'
                                : (d.speciesCategory === 'PLANT' ? '植物' : '-');
                        }}
                ]]
            });
        }

        function load() {
            sz.ajax({
                url: sz.ctx + '/stat/overview/data',
                type: 'get',
                data: filterParams(),
                success: function (data) {
                    fillOptions(data.filters);
                    renderCards(data.cards || {});
                    renderMap(data.points);
                    renderTask(data.taskProgress);
                    renderSpecies(data.speciesCategory);
                    renderSample(data.sampleMedia, data.sampleAudit);
                    renderUser(data.userMonth);
                    renderTable(data.points);
                    $('#genTip').text('统计时间 ' + (data.generatedAt || ''));
                }
            });
        }

        $('#btnSearch').on('click', function () { load(); });
        $('#btnReset').on('click', function () {
            $('#dateFrom').val('');
            $('#dateTo').val('');
            $('#orgSel').val('');
            $('#workareaSel').val('');
            $('#categorySel').val('');
            load();
        });

        table.on('row(detailTable)', function (obj) {
            if (obj.data && obj.data.id) {
                location.href = sz.ctx + '/obs/observation/detailView?id=' + obj.data.id;
            }
        });

        window.addEventListener('resize', function () {
            for (var k in charts) {
                if (charts.hasOwnProperty(k)) {
                    charts[k].resize();
                }
            }
        });

        load();
    });
</script>
<jsp:include page="../common/footer.jsp"/>