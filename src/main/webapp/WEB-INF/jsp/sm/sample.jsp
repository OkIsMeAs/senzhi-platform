<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="样本中心"/></jsp:include>
<link rel="stylesheet" href="<c:url value='/static/css/module/sm.css'/>">
<c:set var="smSection" value="sample"/>
<c:set var="mobileQuery" value="${param.mobile eq '1' ? '?mobile=1' : ''}"/>
<%-- 接入 M1 公共布局：未登录给简单头部，已登录显示侧边栏与顶栏（内容仍用本模块 sm.css 样式） --%>
<c:choose>
    <c:when test="${empty sessionScope.LOGIN_USER}">
        <div style="padding:16px">
            <div class="sz-topbar">
                <a href="${pageContext.request.contextPath}/home/index">平台首页</a>
                <a href="${pageContext.request.contextPath}/sys/auth/login">登录</a>
            </div>
    </c:when>
    <c:otherwise>
        <jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="知音 / 样本中心"/></jsp:include>
    </c:otherwise>
</c:choose>
<%@ include file="navigation.jspf" %>
<main class="sm-main" id="sm-samples" data-admin="${administrator}" data-user-id="${viewerId}">
    <div class="sm-title">
        <h1>样本中心</h1>
        <p>管理图片和音频样本，查看关联物种和审核状态。</p>
    </div>

    <c:if test="${not empty uploadError}">
        <p class="sm-feedback sm-feedback-error" role="alert"><c:out value="${uploadError}"/></p>
    </c:if>

    <details class="sm-panel sm-upload-panel">
        <summary>
            <i class="layui-icon layui-icon-upload" aria-hidden="true"></i>
            <strong>上传样本</strong>
            <span class="sm-subtle">图片或音频</span>
        </summary>
        <form class="sm-filter sm-upload-fields" action="<c:url value='/sm/sample/form'/>" method="post" enctype="multipart/form-data">
            <input type="hidden" name="token" value="${token}">
            <c:if test="${param.mobile eq '1'}"><input type="hidden" name="mobile" value="1"></c:if>
            <label>介质 <select name="mediaType"><option value="IMAGE">图片</option><option value="AUDIO">音频</option></select></label>
            <label>样本文件 <input type="file" name="file" accept=".jpg,.jpeg,.png,.wav,.mp3" required></label>
            <label>单位 ID <input type="number" name="orgId" min="1" placeholder="选填"></label>
            <label>作业区 ID <input type="number" name="workareaId" min="1" placeholder="选填"></label>
            <label>观察记录 ID <input type="number" name="observationId" min="1" placeholder="选填，使用该记录已有的附件"></label>
            <button class="layui-btn sm-button sm-primary" type="submit">上传为样本</button>
        </form>
    </details>

    <section class="sm-panel sm-list-panel" aria-labelledby="sm-list-heading">
        <h2 id="sm-list-heading">样本列表</h2>
        <form id="sm-filter" class="sm-filter">
            <label>样本编号 <input name="keyword" maxlength="32" placeholder="输入编号"></label>
            <label>物种 ID <input name="speciesId" type="number" min="0" placeholder="0 表示待鉴定"></label>
            <label>单位 ID <input name="orgId" type="number" min="1" placeholder="不限单位"></label>
            <label>介质
                <select name="mediaType"><option value="">全部</option><option value="IMAGE">图片</option><option value="AUDIO">音频</option></select>
            </label>
            <label>每页 <select name="pageSize"><option>10</option><option>20</option><option>50</option></select></label>
            <button class="layui-btn sm-button sm-primary" type="submit"><i class="layui-icon layui-icon-search" aria-hidden="true"></i>查询</button>
        </form>
        <div class="sm-batch-bar">
            <label><input id="sm-all" type="checkbox"> 全选本页</label>
            <span id="sm-selected" class="sm-subtle" role="status">已选 0 条</span>
            <button class="layui-btn layui-btn-primary sm-button sm-danger" id="sm-delete" type="button" disabled>批量删除</button>
        </div>
        <p id="sm-message" class="sm-feedback" role="status"></p>
        <div class="sm-table-wrap">
            <table class="sm-table" aria-label="样本列表">
                <thead>
                    <tr>
                        <th class="sm-selection-col" scope="col"><span class="sm-visually-hidden">选择</span></th>
                        <th scope="col">样本</th>
                        <th scope="col">介质</th>
                        <th scope="col">物种</th>
                        <th scope="col">审核状态</th>
                        <th scope="col">操作</th>
                    </tr>
                </thead>
                <tbody id="sm-rows"></tbody>
            </table>
            <div id="sm-list-empty" class="sm-empty" role="status">正在加载样本…</div>
        </div>
        <div class="sm-pagination">
            <span id="sm-page" class="sm-subtle" role="status"></span>
            <div class="sm-actions">
                <button class="layui-btn layui-btn-primary sm-button" id="sm-prev" type="button" disabled>上一页</button>
                <button class="layui-btn layui-btn-primary sm-button" id="sm-next" type="button" disabled>下一页</button>
            </div>
        </div>
    </section>

    <section class="sm-panel" aria-labelledby="sm-stat-heading">
        <h2 id="sm-stat-heading">样本统计</h2>
        <form id="sm-stat-filter" class="sm-filter sm-date-filter">
            <label>开始日期 <input name="start" type="date"></label>
            <label>截止日期（含） <input name="end" type="date"></label>
            <button class="layui-btn layui-btn-primary sm-button" type="submit">查看统计</button>
        </form>
        <p id="sm-stat-time" class="sm-subtle sm-stat-time" role="status"></p>
        <div id="sm-stat-empty" class="sm-empty" hidden>暂无通过审核的样本。</div>
        <div id="sm-stats" aria-label="图片和音频样本数量统计" hidden></div>
        <ul id="sm-stat-values" class="sm-stat-values"></ul>
    </section>
</main>
<jsp:include page="../common/footer.jsp"/>
<script src="<c:url value='/static/lib/echarts/echarts.min.js'/>"></script>
<script src="<c:url value='/static/js/module/sm-sample.js'/>"></script>
</body>
</html>
