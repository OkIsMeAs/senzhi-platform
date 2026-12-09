<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="公开观察"/></jsp:include>
<div style="max-width:960px;margin:24px auto;padding:0 16px">
    <div class="sz-topbar">
        <a href="${pageContext.request.contextPath}/home/species">物种图鉴</a>
    </div>
    <main class="sz-panel">
        <h1>公开观察</h1>
        <c:choose>
            <c:when test="${not observationAvailable}">
                <p>观察模块暂不可用。</p>
            </c:when>
            <c:when test="${empty observations}">
                <p>没有符合条件的已审核公开观察记录。</p>
            </c:when>
            <c:otherwise>
                <ul class="layui-timeline" style="margin-top:16px">
                    <c:forEach items="${observations}" var="record">
                        <li class="layui-timeline-item">
                            <i class="layui-icon layui-timeline-axis" aria-hidden="true">&#xe63f;</i>
                            <div class="layui-timeline-content layui-text">
                                <h3 class="layui-timeline-title"><c:out value="${record.obsNo}" default="观察记录"/></h3>
                                <p><c:out value="${empty record.speciesCnName ? record.speciesName : record.speciesCnName}"/>
                                    <fmt:formatDate value="${record.observeTime}" pattern="yyyy-MM-dd HH:mm"/></p>
                                <c:if test="${not empty record.habitat}"><p>生境：<c:out value="${record.habitat}"/></p></c:if>
                            </div>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </main>
<jsp:include page="../common/footer.jsp"/>
