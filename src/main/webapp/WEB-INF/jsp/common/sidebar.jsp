<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<div class="sz-side">
    <div class="sz-logo">森知<span>平台</span></div>
    <ul class="sz-menu">
        <li><a href="${pageContext.request.contextPath}/stat/overview"><i class="layui-icon layui-icon-chart-screen"></i> 超管概览</a></li>
        <li class="sz-menu-title">系统管理</li>
        <li><a href="${pageContext.request.contextPath}/sys/user"><i class="layui-icon layui-icon-username"></i> 账号管理</a></li>
        <li><a href="${pageContext.request.contextPath}/sys/role"><i class="layui-icon layui-icon-group"></i> 角色管理</a></li>
        <li><a href="${pageContext.request.contextPath}/sys/notice"><i class="layui-icon layui-icon-notice"></i> 公告管理</a></li>
        <li><a href="${pageContext.request.contextPath}/sys/log"><i class="layui-icon layui-icon-log"></i> 操作日志</a></li>
        <li><a href="${pageContext.request.contextPath}/sys/config"><i class="layui-icon layui-icon-set"></i> 接口配置</a></li>
    </ul>
</div>
<div class="sz-main">
    <div class="sz-topbar">
        <span class="sz-crumb">${param.crumb}</span>
        <span class="sz-user">${sessionScope.LOGIN_USER.displayName}
            <a href="javascript:void(0);" id="szLogout">退出</a>
        </span>
    </div>
