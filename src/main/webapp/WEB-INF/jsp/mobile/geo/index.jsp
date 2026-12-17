<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>作业区与地图 - 森知平台</title>
    <link rel="stylesheet" href="<c:url value='/static/lib/layui/css/layui.css'/>">
    <link rel="stylesheet" href="<c:url value='/static/css/senzhi.css'/>">
    <script>window.SZ_CTX = '<c:url value="/"/>'; window.SZ_CTX = window.SZ_CTX.slice(0, -1);</script>
    <script defer src="<c:url value='/static/lib/layui/layui.js'/>"></script>
    <script defer src="<c:url value='/static/js/sz.core.js'/>"></script>
    <%@ include file="/WEB-INF/jsp/org/shared/head.jspf" %>
    <link rel="stylesheet" href="<c:url value='/static/css/workbench.css?v=night2'/>">
</head>
<body>
    <main class="sz-org-m8 sz-org-mobile" data-m8-root data-context="<c:out value='${pageContext.request.contextPath}'/>"
          data-mobile="geo" data-write="<c:out value='${m8Write}'/>" data-system="<c:out value='${m8System}'/>" data-create="<c:out value='${m8Create}'/>">
        <nav class="sz-org-nav" aria-label="管理工作台">
            <a href="<c:url value='/mobile/org'/>">单位与项目</a>
            <a href="<c:url value='/mobile/geo'/>">作业区与地图</a>
        </nav>
        <h1>作业区与地图</h1>
        <div data-m8-content></div>
    </main>
</body>
</html>
