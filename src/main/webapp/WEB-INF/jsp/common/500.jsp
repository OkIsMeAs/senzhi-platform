<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <title>系统繁忙 - 森知</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/lib/layui/css/layui.css">
</head>
<body>
<div style="text-align:center;padding:120px 20px;">
    <h1 style="font-size:28px;color:#2E7D32;">500　系统开小差了</h1>
    <p style="color:#666;margin:16px 0;">请求处理失败，请稍后重试；多次失败请联系管理员。</p>
    <a href="${pageContext.request.contextPath}/home/index" class="layui-btn" style="background:#2E7D32;">返回首页</a>
</div>
</body>
</html>