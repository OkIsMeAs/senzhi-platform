<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="/WEB-INF/jsp/common/head.jsp"><jsp:param name="title" value="单位"/></jsp:include>
<jsp:include page="/WEB-INF/jsp/common/sidebar.jsp"><jsp:param name="crumb" value="管理工作台 / 单位"/></jsp:include>
<%@ include file="/WEB-INF/jsp/org/shared/head.jspf" %>
    <main class="sz-org-m8" data-m8-root data-context="<c:out value='${pageContext.request.contextPath}'/>"
          data-role="<c:out value='${sessionScope.LOGIN_ACTIVE_ROLE}'/>" data-resource="organization" data-view="detail" data-write="<c:out value='${orgOrganizationWrite}'/>"
          data-system="<c:out value='${orgOrganizationSystem}'/>" data-create="<c:out value='${orgOrganizationCreate}'/>">
        <nav aria-label="面包屑">管理工作台 / <a href="<c:url value='/org/organization/list'/>">单位</a></nav>
        <h1>单位详情</h1>
        <div data-m8-content></div>
    </main>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
