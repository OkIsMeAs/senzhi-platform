<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="超管概览"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="概览 / 超管概览"/></jsp:include>

<div class="sz-cards" id="cards"></div>

<div class="sz-charts">
    <div class="sz-chart"><h3>注册用户按月分布</h3><div id="chartUser" style="height:280px;"></div></div>
    <div class="sz-chart"><h3>物种按类别分布</h3><div id="chartSpecies" style="height:280px;"></div></div>
</div>

<div class="sz-panel">
    <h3>最新公告</h3>
    <table id="noticeTable" lay-filter="noticeTable"></table>
</div>

<script src="${pageContext.request.contextPath}/static/lib/echarts/echarts.min.js"></script>
<script>
    layui.use(['table', 'layer'], function () {
        var layer = layui.layer, table = layui.table;

        sz.ajax({
            url: sz.ctx + '/stat/overview/data', type: 'get',
            success: function (data) {
                var cards = data.cards || {};
                var items = [
                    ['注册用户', cards.userCount], ['物种档案', cards.speciesCount],
                    ['识图任务', cards.identifyCount], ['观察记录', cards.observationCount],
                    ['野外任务', cards.taskCount], ['社区帖子', cards.postCount]
                ];
                var html = '';
                items.forEach(function (it) {
                    html += '<div class="sz-card"><div class="sz-card-num">' + (it[1] === null ? 0 : it[1])
                        + '</div><div class="sz-card-label">' + it[0] + '</div></div>';
                });
                layui.jquery('#cards').html(html);

                table.render({
                    elem: '#noticeTable', data: data.recentNotice || [], page: false,
                    cols: [[{field: 'title', title: '标题', width: 420},
                        {field: 'publishTime', title: '发布时间', width: 200}]]
                });
                drawCharts(data);
            }
        });

        function drawCharts(data) {
            if (typeof echarts === 'undefined') {
                layui.jquery('#chartUser').html('未加载 ECharts，请把 echarts.min.js 放入 /static/lib/echarts/');
                return;
            }
            var userChart = echarts.init(document.getElementById('chartUser'));
            var months = [], counts = [];
            (data.userMonth || []).forEach(function (row) {
                months.push(row.ym); counts.push(row.cnt);
            });
            userChart.setOption({
                tooltip: {}, grid: {left: 40, right: 20, top: 30, bottom: 40},
                xAxis: {type: 'category', data: months},
                yAxis: {type: 'value'},
                series: [{type: 'line', smooth: true, data: counts, areaStyle: {},
                    itemStyle: {color: '#2E7D32'}}]
            });

            var speciesChart = echarts.init(document.getElementById('chartSpecies'));
            var pie = (data.speciesCategory || []).map(function (row) {
                return {name: row.name, value: row.cnt};
            });
            speciesChart.setOption({
                tooltip: {trigger: 'item'},
                series: [{type: 'pie', radius: ['40%', '65%'], data: pie,
                    label: {formatter: '{b}: {c}'}}]
            });
        }
    });
</script>
<jsp:include page="../common/footer.jsp"/>
