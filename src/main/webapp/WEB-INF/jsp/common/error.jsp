<%@ page pageEncoding="UTF-8" %>
<%@ include file="taglib.jsp" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <title>操作失败 - 森知平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/senzhi.css">
</head>
<body class="sz-login-body">
<div class="sz-login-box">
    <h2>操作未完成</h2>
    <p class="sz-error-msg"><c:out value="${message}"/></p>
    <p><a href="javascript:history.back();" class="sz-link">返回上一页</a></p>
</div>
</body>
</html>
