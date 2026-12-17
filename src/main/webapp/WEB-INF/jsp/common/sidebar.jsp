<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- 侧边栏由 M1 统一维护：新增菜单只在此登记，各模块不得私改本文件 --%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%-- 游客态：未登录时角色为空集合，只渲染公开可见的菜单，其余点击后跳登录 --%>
<c:set var="isGuest" value="${empty sessionScope.LOGIN_USER}"/>
<c:set var="roles" value="${isGuest ? null : sessionScope.LOGIN_USER.roleCodes}"/>
<c:set var="isAdmin" value="${not isGuest and (roles.contains('ROLE_ADMIN') || roles.contains('ROLE_SUPER_ADMIN'))}"/>
<c:set var="isSuper" value="${not isGuest and roles.contains('ROLE_SUPER_ADMIN')}"/>
<c:set var="isExpert" value="${not isGuest and (roles.contains('ROLE_EXPERT') || isAdmin)}"/>
<c:set var="isExpertRole" value="${not isGuest and roles.contains('ROLE_EXPERT')}"/>
<c:set var="isWorkerRole" value="${not isGuest and roles.contains('ROLE_WORKER')}"/>
<%-- 野外作业分组只对三类人开放：野外队员、单位管理员、管理员。专家不属于野外执行角色，后端 /wk/** 也已拒绝其访问 --%>
<c:set var="isOrgManager" value="${not isGuest and roles.contains('ROLE_ORG_MANAGER')}"/>
<c:set var="isWkManager" value="${isOrgManager || isAdmin}"/>
<c:set var="isWorker" value="${isWorkerRole || isWkManager}"/>
<link rel="stylesheet" href="${ctx}/static/css/workbench.css?v=night2">
<canvas id="szParticles" aria-hidden="true"></canvas>
<script defer src="${ctx}/static/js/sz.particles.js?v=night1"></script>
<button type="button" class="nav-shade" aria-label="关闭菜单" tabindex="-1"></button>
<nav class="sz-side" id="sideNav" aria-label="平台导航">
    <div class="side-head">
        <jsp:include page="brand.jsp"/>
        <button type="button" class="nav-close layui-icon layui-icon-close" aria-label="关闭导航"></button>
    </div>
    <div class="sz-menu">
        <a href="${ctx}/home/index"><i class="layui-icon layui-icon-home"></i>平台首页</a>
        <c:if test="${isAdmin}">
            <a href="${ctx}/stat/overview"><i class="layui-icon layui-icon-chart-screen"></i>超管概览</a>
        </c:if>

        <div class="sz-menu-title">探索与交流</div>
        <details name="modules">
            <summary><i class="layui-icon layui-icon-camera"></i>智能识别</summary>
            <a href="${ctx}/idt/task">识图工作台</a>
            <a href="${ctx}/sm/audio">知音</a>
            <a href="${ctx}/sm/sample">样本中心</a>
        </details>
        <details name="modules">
            <summary><i class="layui-icon layui-icon-read"></i>物种图鉴</summary>
            <a href="${ctx}${isGuest ? '/home/species' : '/kn/species'}">物种档案</a>
            <a href="${ctx}/kn/taxon">分类体系</a>
            <a href="${ctx}/kn/knowledge">知识库</a>
            <a href="${ctx}/kn/suggest">物种建议</a>
            <c:if test="${not isGuest}">
                <a href="${ctx}/kn/favorite">我的收藏</a>
            </c:if>
        </details>
        <details name="modules">
            <summary><i class="layui-icon layui-icon-dialogue"></i>问答咨询</summary>
            <a href="${ctx}/ex/question/public/page">公开问答</a>
            <c:if test="${not isGuest}">
                <a href="${ctx}/qa/session">我的咨询</a>
                <c:if test="${not isExpert}">
                    <a href="${ctx}/ex/question">我的提问</a>
                </c:if>
            </c:if>
            <c:if test="${isAdmin}">
                <a href="${ctx}/qa/faq">问答样例</a>
            </c:if>
        </details>
        <c:choose>
            <c:when test="${isAdmin}">
                <details name="modules">
                    <summary><i class="layui-icon layui-icon-group"></i>社区交流</summary>
                    <a href="${ctx}/cm/post">社区帖子</a>
                    <a href="${ctx}/cm/review">内容审核</a>
                    <a href="${ctx}/cm/report">举报处理</a>
                </details>
            </c:when>
            <c:otherwise>
                <a href="${ctx}/cm/post"><i class="layui-icon layui-icon-group"></i>社区帖子</a>
            </c:otherwise>
        </c:choose>
        <c:if test="${not isExpert and not isGuest}">
            <a href="${ctx}/ex/profile"><i class="layui-icon layui-icon-vercode"></i>申请成为专家</a>
        </c:if>

        <c:if test="${isExpert or isWorker}">
            <div class="sz-menu-title">工作与管理</div>
        </c:if>
        <c:if test="${isExpert}">
            <details name="modules">
                <summary><i class="layui-icon layui-icon-vercode"></i>专家服务</summary>
                <a href="${ctx}/ex/profile">${isAdmin ? '专家申请审核' : '专家资料'}</a>
                <a href="${ctx}/ex/question">专家问题</a>
                <a href="${ctx}/ex/verify">专家复核</a>
            </details>
        </c:if>
        <c:if test="${isWorker}">
            <details name="modules">
                <summary><i class="layui-icon layui-icon-location"></i>野外作业</summary>
                <c:if test="${isWorkerRole}">
                    <a href="${ctx}/wk/task/mineView">我的任务</a>
                </c:if>
                <c:if test="${isWkManager}">
                    <a href="${ctx}/wk/task">任务管理</a>
                    <a href="${ctx}/wk/accept">任务受理</a>
                </c:if>
                <a href="${ctx}/wk/sortie">样线记录</a>
                <a href="${ctx}/obs/observation">观察记录</a>
            </details>
        </c:if>
        <c:if test="${isWkManager}">
            <details name="modules">
                <summary><i class="layui-icon layui-icon-friends"></i>单位与空间</summary>
                <a href="${ctx}/org/organization/list">单位管理</a>
                <a href="${ctx}/org/member/list">单位成员</a>
                <a href="${ctx}/org/project/list">项目管理</a>
                <a href="${ctx}/geo/workarea/list">作业区</a>
                <a href="${ctx}/geo/partition/list">作业区分区</a>
                <a href="${ctx}/geo/site/list">样线样点</a>
            </details>
        </c:if>
        <c:if test="${isAdmin}">
            <details name="modules">
                <summary><i class="layui-icon layui-icon-set"></i>系统管理</summary>
                <a href="${ctx}/sys/user">账号管理</a>
                <a href="${ctx}/sys/role">角色管理</a>
                <a href="${ctx}/sys/notice">公告管理</a>
                <a href="${ctx}/sys/log">操作日志</a>
                <c:if test="${isSuper}">
                    <a href="${ctx}/sys/config">接口配置</a>
                </c:if>
            </details>
        </c:if>
    </div>
    <div class="side-foot">
        <c:choose>
            <c:when test="${isGuest}">
                <a href="${ctx}/sys/auth/login"><i class="layui-icon layui-icon-username"></i>登录平台</a>
            </c:when>
            <c:otherwise>
                <a href="${ctx}/msg/notice"><i class="layui-icon layui-icon-notice"></i>我的通知
                    <span id="szUnread" class="sz-badge" style="display:none"></span>
                </a>
                <a href="${ctx}/sys/profile"><i class="layui-icon layui-icon-username"></i>个人资料</a>
            </c:otherwise>
        </c:choose>
    </div>
</nav>
<div class="sz-main">
    <div class="sz-topbar">
        <button class="nav-toggle layui-icon layui-icon-spread-left" type="button" aria-label="切换导航菜单" aria-controls="sideNav" aria-expanded="false"></button>
        <span class="sz-crumb">${param.crumb}</span>
        <c:choose>
            <c:when test="${isGuest}">
                <span class="sz-user"><a href="${ctx}/sys/auth/login" style="color:inherit"><i class="layui-icon layui-icon-username"></i> 登录</a></span>
            </c:when>
            <c:otherwise>
                <span class="sz-user"><a href="${ctx}/sys/profile" title="个人资料" style="color:inherit;margin-right:6px"><i class="layui-icon layui-icon-username"></i> ${sessionScope.LOGIN_USER.displayName}</a>
                    <a href="javascript:void(0);" id="szLogout">退出</a>
                </span>
            </c:otherwise>
        </c:choose>
    </div>
<script src="${ctx}/static/js/sz.sidebar.js"></script>
<script>
    <c:if test="${not isGuest}">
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
    </c:if>
</script>
