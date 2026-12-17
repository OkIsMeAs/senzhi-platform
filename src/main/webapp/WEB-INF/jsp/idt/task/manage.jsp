<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="识别任务管理"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="识图 / 任务管理"/></jsp:include>
<jsp:include page="nav.jsp"><jsp:param name="on" value="manage"/></jsp:include>

<section class="sz-idt-console" id="idtConsole">
    <div class="sz-idt-metrics" aria-live="polite">
        <div><i class="layui-icon layui-icon-form"></i>任务总量<strong id="idtTotal">—</strong><small id="idtActive">统计当前筛选范围</small></div>
        <div title="成功返回结果的任务数 ÷ 已结束任务数，不代表物种识别准确率"><i class="layui-icon layui-icon-ok-circle"></i>任务成功率<strong id="idtRate">—</strong><small id="idtSucceeded">按已结束任务计算</small></div>
        <div><i class="layui-icon layui-icon-time"></i>平均耗时<strong id="idtAverage">—</strong><small>已结束且有耗时记录</small></div>
        <div><i class="layui-icon layui-icon-about"></i>失败任务<strong id="idtFailed">—</strong>
            <button class="sz-idt-plain" type="button" id="idtFailures">查看失败任务 →</button>
        </div>
    </div>
    <div id="idtReasons" class="sz-idt-reasons" hidden></div>
    <div class="sz-panel sz-idt-ledger">
        <div class="sz-idt-tools">
            <h2>全站识别任务 <small>按提交时间倒序</small></h2>
            <button type="button" id="idtRefresh" class="sz-idt-plain"><i class="layui-icon layui-icon-refresh"></i> 刷新</button>
            <a id="idtExport" class="layui-btn sz-btn-primary" title="导出当前筛选范围内的全部任务" download><i class="layui-icon layui-icon-download-circle"></i> 导出 CSV</a>
        </div>
        <jsp:include page="filters.jsp"><jsp:param name="manage" value="true"/></jsp:include>
        <div class="sz-idt-batch">
            <span>本页已选 <b id="idtSelected">0</b> 条</span>
            <button type="button" class="sz-idt-plain" id="idtBatchRetry" disabled>批量重试失败任务</button>
            <button type="button" class="sz-idt-plain sz-idt-danger" id="idtBatchRemove" disabled>批量删除</button>
        </div>
        <div class="sz-idt-scroll">
            <table id="idtTable" aria-label="全站识别任务">
                <thead><tr>
                    <th><input id="idtAll" type="checkbox" aria-label="本页全选"></th>
                    <th>任务编号 / 提交时间</th><th>提交人</th><th>任务类型 / 文件</th>
                    <th>识别结果</th><th id="idtScoreHeading">模型置信度</th>
                    <th>状态</th><th>耗时</th><th>操作</th>
                </tr></thead>
                <tbody></tbody>
            </table>
        </div>
        <div id="idtEmpty" class="sz-idt-placeholder" role="status">正在加载识别任务…</div>
        <div id="idtPager" class="sz-idt-pager"></div>
    </div>
</section>
<script src="${pageContext.request.contextPath}/static/js/module/idt-list.js"></script>
<jsp:include page="../../common/footer.jsp"/>
