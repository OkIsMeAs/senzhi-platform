<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 先按会话角色算出两个开关，再决定渲染哪些菜单：
     管理员看到系统管理全部；专家看到专家体系的全部；普通用户只看到提问与认证申请。 --%>
<c:set var="isExpertMenu" value="false"/>
<c:set var="isAdminMenu" value="false"/>
<c:forEach var="r" items="${sessionScope.LOGIN_USER.roleCodes}">
    <c:if test="${r eq 'ROLE_EXPERT'}"><c:set var="isExpertMenu" value="true"/></c:if>
    <c:if test="${r eq 'ROLE_ADMIN' or r eq 'ROLE_SUPER_ADMIN'}">
        <c:set var="isAdminMenu" value="true"/>
    </c:if>
</c:forEach>
<div class="sz-side">
    <div class="sz-logo">森知<span>平台</span></div>
    <ul class="sz-menu">
        <c:if test="${isAdminMenu}">
            <li><a href="${pageContext.request.contextPath}/stat/overview"><i class="layui-icon layui-icon-chart-screen"></i> 超管概览</a></li>
            <li class="sz-menu-title">系统管理</li>
            <li><a href="${pageContext.request.contextPath}/sys/user"><i class="layui-icon layui-icon-username"></i> 账号管理</a></li>
            <li><a href="${pageContext.request.contextPath}/sys/role"><i class="layui-icon layui-icon-group"></i> 角色管理</a></li>
            <li><a href="${pageContext.request.contextPath}/sys/notice"><i class="layui-icon layui-icon-notice"></i> 公告管理</a></li>
            <li><a href="${pageContext.request.contextPath}/sys/log"><i class="layui-icon layui-icon-log"></i> 操作日志</a></li>
            <li><a href="${pageContext.request.contextPath}/sys/config"><i class="layui-icon layui-icon-set"></i> 接口配置</a></li>
        </c:if>

        <%-- ===== M7 专家体系菜单（本模块新增，按会话角色下发，无权限不渲染） ===== --%>
        <li class="sz-menu-title">专家体系</li>
        <li><a href="${pageContext.request.contextPath}/ex/question"><i class="layui-icon layui-icon-dialogue"></i> 专家问题</a></li>
        <li><a href="${pageContext.request.contextPath}/ex/profile"><i class="layui-icon layui-icon-vercode"></i> 专家认证</a></li>
        <c:if test="${isExpertMenu or isAdminMenu}">
            <li><a href="${pageContext.request.contextPath}/ex/verify"><i class="layui-icon layui-icon-survey"></i> 专家复核</a></li>
        </c:if>
    </ul>
</div>
<div class="sz-main">
    <div class="sz-topbar">
        <span class="sz-crumb">${param.crumb}</span>
        <span class="sz-user">${sessionScope.LOGIN_USER.displayName}
            <a href="javascript:void(0);" id="szLogout">退出</a>
        </span>
    </div>
