<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 识图模块内导航与模块资源。模块：idt　作者：M3　日期：2026-12-08。参数 on：form / history / manage --%>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/module/idt.css?v=night2">
<script src="${pageContext.request.contextPath}/static/js/module/idt-common.js"></script>
<c:set var="idtRoles" value="${sessionScope.LOGIN_USER.roleCodes}"/>
<div class="sz-idt-nav">
    <a href="${pageContext.request.contextPath}/idt/task" class="${param.on eq 'form' ? 'sz-idt-nav-on' : ''}">识图工作台</a>
    <a href="${pageContext.request.contextPath}/idt/task/history" class="${param.on eq 'history' ? 'sz-idt-nav-on' : ''}">识别历史</a>
    <c:if test="${not empty idtRoles and (idtRoles.contains('ROLE_ADMIN') or idtRoles.contains('ROLE_SUPER_ADMIN'))}">
        <a href="${pageContext.request.contextPath}/idt/task/manage" class="${param.on eq 'manage' ? 'sz-idt-nav-on' : ''}">任务管理</a>
    </c:if>
</div>
