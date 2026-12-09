<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 侧边栏由 M1 统一维护：新增菜单只在此登记，各模块不得私改本文件 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="roles" value="${sessionScope.LOGIN_USER.roleCodes}"/>
<c:set var="isAdmin" value="${roles.contains('ROLE_ADMIN') || roles.contains('ROLE_SUPER_ADMIN')}"/>
<c:set var="isExpert" value="${roles.contains('ROLE_EXPERT') || isAdmin}"/>
<c:set var="isExpertRole" value="${roles.contains('ROLE_EXPERT')}"/>
<c:set var="isWorker" value="${roles.contains('ROLE_WORKER') || isExpert}"/>
<div class="sz-side">
    <div class="sz-logo">森知<span>平台</span></div>
    <ul class="sz-menu">
        <li><a href="${ctx}/home/index"><i class="layui-icon layui-icon-home"></i> 平台首页</a></li>

        <li class="sz-menu-title">物种图鉴</li>
        <li><a href="${ctx}/kn/species"><i class="layui-icon layui-icon-tree"></i> 物种档案</a></li>
        <li><a href="${ctx}/kn/taxon"><i class="layui-icon layui-icon-list"></i> 分类体系</a></li>
        <li><a href="${ctx}/kn/knowledge"><i class="layui-icon layui-icon-read"></i> 知识库</a></li>
        <li><a href="${ctx}/kn/suggest"><i class="layui-icon layui-icon-edit"></i> 物种建议</a></li>

        <li class="sz-menu-title">智能问答</li>
        <li><a href="${ctx}/qa/session"><i class="layui-icon layui-icon-dialogue"></i> 我的咨询</a></li>
        <c:if test="${isAdmin}">
            <li><a href="${ctx}/qa/faq"><i class="layui-icon layui-icon-tabs"></i> 问答样例</a></li>
        </c:if>
        <li><a href="${ctx}/msg/notice"><i class="layui-icon layui-icon-notice"></i> 我的通知
            <span id="szUnread" class="sz-badge" style="display:none"></span></a></li>

        <li class="sz-menu-title">社区交流</li>
        <li><a href="${ctx}/cm/post"><i class="layui-icon layui-icon-reply-fill"></i> 社区帖子</a></li>
        <c:if test="${isAdmin}">
            <li><a href="${ctx}/cm/review"><i class="layui-icon layui-icon-survey"></i> 内容审核</a></li>
            <li><a href="${ctx}/cm/report"><i class="layui-icon layui-icon-tips"></i> 举报处理</a></li>
        </c:if>

        <%-- 专家体系：按 V1.3「专家申请、管理员审核」+「专家权限只能由审核通过或管理员授权获得」分包 --%>
        <c:if test="${not isExpertRole and not isAdmin}">
            <li class="sz-menu-title">专家体系</li>
            <li><a href="${ctx}/ex/profile"><i class="layui-icon layui-icon-vercode"></i> 申请成为专家</a></li>
        </c:if>
        <c:if test="${isExpertRole}">
            <li class="sz-menu-title">专家体系</li>
            <li><a href="${ctx}/ex/profile"><i class="layui-icon layui-icon-vercode"></i> 专家资料</a></li>
            <li><a href="${ctx}/ex/question"><i class="layui-icon layui-icon-dialogue"></i> 专家问题</a></li>
            <li><a href="${ctx}/ex/verify"><i class="layui-icon layui-icon-survey"></i> 专家复核</a></li>
        </c:if>
        <c:if test="${isAdmin}">
            <li class="sz-menu-title">专家体系</li>
            <li><a href="${ctx}/ex/profile"><i class="layui-icon layui-icon-vercode"></i> 专家申请审核</a></li>
            <li><a href="${ctx}/ex/question"><i class="layui-icon layui-icon-dialogue"></i> 专家问题</a></li>
            <li><a href="${ctx}/ex/verify"><i class="layui-icon layui-icon-survey"></i> 专家复核</a></li>
        </c:if>

        <c:if test="${isWorker}">
            <li class="sz-menu-title">野外作业</li>
            <li><a href="${ctx}/wk/task"><i class="layui-icon layui-icon-list"></i> 我的任务</a></li>
            <li><a href="${ctx}/wk/accept"><i class="layui-icon layui-icon-ok-circle"></i> 任务受理</a></li>
            <li><a href="${ctx}/wk/sortie"><i class="layui-icon layui-icon-location"></i> 样线记录</a></li>
        </c:if>

        <c:if test="${isAdmin}">
            <li class="sz-menu-title">单位与空间</li>
            <li><a href="${ctx}/org/organization/list"><i class="layui-icon layui-icon-home"></i> 单位管理</a></li>
            <li><a href="${ctx}/org/member/list"><i class="layui-icon layui-icon-friends"></i> 单位成员</a></li>
            <li><a href="${ctx}/org/project/list"><i class="layui-icon layui-icon-form"></i> 项目管理</a></li>
            <li><a href="${ctx}/geo/workarea/list"><i class="layui-icon layui-icon-location"></i> 作业区</a></li>
            <li><a href="${ctx}/geo/partition/list"><i class="layui-icon layui-icon-template-1"></i> 作业区分区</a></li>
            <li><a href="${ctx}/geo/site/list"><i class="layui-icon layui-icon-flag"></i> 样线样点</a></li>
        </c:if>

        <c:if test="${isAdmin}">
            <li class="sz-menu-title">系统管理</li>
            <li><a href="${ctx}/stat/overview"><i class="layui-icon layui-icon-chart-screen"></i> 超管概览</a></li>
            <li><a href="${ctx}/sys/user"><i class="layui-icon layui-icon-username"></i> 账号管理</a></li>
            <li><a href="${ctx}/sys/role"><i class="layui-icon layui-icon-group"></i> 角色管理</a></li>
            <li><a href="${ctx}/sys/notice"><i class="layui-icon layui-icon-notice"></i> 公告管理</a></li>
            <li><a href="${ctx}/sys/log"><i class="layui-icon layui-icon-log"></i> 操作日志</a></li>
            <li><a href="${ctx}/sys/config"><i class="layui-icon layui-icon-set"></i> 接口配置</a></li>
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
<script>
    layui.use(['jquery'], function () {
        var $ = layui.jquery;
        $.ajax({url: '${ctx}/msg/notice/unread', dataType: 'json',
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            success: function (res) {
                if (res && res.code === 0 && res.data > 0) {
                    $('#szUnread').text(res.data > 99 ? '99+' : res.data).show();
                }
            }});
    });
</script>