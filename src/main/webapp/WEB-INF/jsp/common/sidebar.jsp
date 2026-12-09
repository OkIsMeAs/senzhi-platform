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
        <li class="sz-menu-title">单位与空间</li>
        <li><a href="${pageContext.request.contextPath}/org/organization/list"><i class="layui-icon layui-icon-home"></i> 单位管理</a></li>
        <li><a href="${pageContext.request.contextPath}/org/member/list"><i class="layui-icon layui-icon-friends"></i> 单位成员</a></li>
        <li><a href="${pageContext.request.contextPath}/org/project/list"><i class="layui-icon layui-icon-form"></i> 项目管理</a></li>
        <li><a href="${pageContext.request.contextPath}/geo/workarea/list"><i class="layui-icon layui-icon-location"></i> 作业区</a></li>
        <li><a href="${pageContext.request.contextPath}/geo/partition/list"><i class="layui-icon layui-icon-template-1"></i> 作业区分区</a></li>
        <li><a href="${pageContext.request.contextPath}/geo/site/list"><i class="layui-icon layui-icon-flag"></i> 样线样点</a></li>
    </ul>
</div>
<div class="sz-main">
    <div class="sz-topbar">
        <span class="sz-crumb">${param.crumb}</span>
        <span class="sz-user">${sessionScope.LOGIN_USER.displayName}
            <a href="javascript:void(0);" id="szLogout">退出</a>
        </span>
    </div>
