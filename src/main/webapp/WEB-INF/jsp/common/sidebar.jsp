<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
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
<%-- 当前请求路径（去掉上下文前缀）：Spring 转发到 /WEB-INF/jsp 后 requestURI 已变，故优先取 forward 原始 URI --%>
<c:set var="origUri" value="${empty requestScope['javax.servlet.forward.request_uri'] ? pageContext.request.requestURI : requestScope['javax.servlet.forward.request_uri']}"/>
<c:set var="curPath" value="${fn:replace(origUri, ctx, '')}"/>
<div class="sz-side">
    <div class="sz-logo">森知<span>平台</span></div>
    <ul class="sz-menu">
        <li><a href="${ctx}/home/index" class="${fn:startsWith(curPath, '/home/index') ? 'active' : ''}"><i class="layui-icon layui-icon-home"></i> 平台首页</a></li>

        <li class="sz-menu-title">物种图鉴</li>
        <li><a href="${ctx}/kn/species" class="${fn:startsWith(curPath, '/kn/species') ? 'active' : ''}"><i class="layui-icon layui-icon-tree"></i> 物种档案</a></li>
        <li><a href="${ctx}/kn/taxon" class="${fn:startsWith(curPath, '/kn/taxon') ? 'active' : ''}"><i class="layui-icon layui-icon-list"></i> 分类体系</a></li>
        <li><a href="${ctx}/kn/knowledge" class="${fn:startsWith(curPath, '/kn/knowledge') ? 'active' : ''}"><i class="layui-icon layui-icon-read"></i> 知识库</a></li>
        <li><a href="${ctx}/kn/suggest" class="${fn:startsWith(curPath, '/kn/suggest') ? 'active' : ''}"><i class="layui-icon layui-icon-edit"></i> 物种建议</a></li>

        <%-- 智能识别：M3 识图工作台与 M4 知音（声音识别）。两者均无角色限制，ROLE_USER 的 perm_codes 已含 idt:use，故全员可见 --%>
        <li class="sz-menu-title">智能识别</li>
        <li><a href="${ctx}/idt/task" class="${fn:startsWith(curPath, '/idt/task') ? 'active' : ''}"><i class="layui-icon layui-icon-camera"></i> 识图</a></li>
        <li><a href="${ctx}/sm/audio" class="${fn:startsWith(curPath, '/sm/audio') ? 'active' : ''}"><i class="layui-icon layui-icon-headset"></i> 知音</a></li>
        <li><a href="${ctx}/sm/sample" class="${fn:startsWith(curPath, '/sm/sample') ? 'active' : ''}"><i class="layui-icon layui-icon-template-1"></i> 样本中心</a></li>

        <li class="sz-menu-title">智能问答</li>
        <%-- 公开问答：游客与登录用户都可读，只展示 is_public=1 且已答复的问题 --%>
        <li><a href="${ctx}/ex/question/public/page" class="${fn:startsWith(curPath, '/ex/question/public') ? 'active' : ''}"><i class="layui-icon layui-icon-read"></i> 公开问答</a></li>
        <c:if test="${not isGuest}">
            <li><a href="${ctx}/qa/session" class="${fn:startsWith(curPath, '/qa/session') ? 'active' : ''}"><i class="layui-icon layui-icon-dialogue"></i> 我的咨询</a></li>
        </c:if>
        <c:if test="${isAdmin}">
            <li><a href="${ctx}/qa/faq" class="${fn:startsWith(curPath, '/qa/faq') ? 'active' : ''}"><i class="layui-icon layui-icon-tabs"></i> 问答样例</a></li>
        </c:if>
        <li><a href="${ctx}/msg/notice" class="${fn:startsWith(curPath, '/msg/notice') ? 'active' : ''}"><i class="layui-icon layui-icon-notice"></i> 我的通知
            <span id="szUnread" class="sz-badge" style="display:none"></span></a></li>

        <li class="sz-menu-title">社区交流</li>
        <li><a href="${ctx}/cm/post" class="${fn:startsWith(curPath, '/cm/post') ? 'active' : ''}"><i class="layui-icon layui-icon-reply-fill"></i> 社区帖子</a></li>
        <c:if test="${isAdmin}">
            <li><a href="${ctx}/cm/review" class="${fn:startsWith(curPath, '/cm/review') ? 'active' : ''}"><i class="layui-icon layui-icon-survey"></i> 内容审核</a></li>
            <li><a href="${ctx}/cm/report" class="${fn:startsWith(curPath, '/cm/report') ? 'active' : ''}"><i class="layui-icon layui-icon-tips"></i> 举报处理</a></li>
        </c:if>

        <%-- 专家体系：按 V1.3「专家申请、管理员审核」+「专家权限只能由审核通过或管理员授权获得」分包 --%>
        <c:if test="${not isExpertRole and not isAdmin}">
            <li class="sz-menu-title">专家体系</li>
            <li><a href="${ctx}/ex/profile" class="${fn:startsWith(curPath, '/ex/profile') ? 'active' : ''}"><i class="layui-icon layui-icon-vercode"></i> 申请成为专家</a></li>
        </c:if>
        <c:if test="${isExpertRole}">
            <li class="sz-menu-title">专家体系</li>
            <li><a href="${ctx}/ex/profile" class="${fn:startsWith(curPath, '/ex/profile') ? 'active' : ''}"><i class="layui-icon layui-icon-vercode"></i> 专家资料</a></li>
            <li><a href="${ctx}/ex/question" class="${fn:startsWith(curPath, '/ex/question') ? 'active' : ''}"><i class="layui-icon layui-icon-dialogue"></i> 专家问题</a></li>
            <li><a href="${ctx}/ex/verify" class="${fn:startsWith(curPath, '/ex/verify') ? 'active' : ''}"><i class="layui-icon layui-icon-survey"></i> 专家复核</a></li>
        </c:if>
        <c:if test="${isAdmin}">
            <li class="sz-menu-title">专家体系</li>
            <li><a href="${ctx}/ex/profile" class="${fn:startsWith(curPath, '/ex/profile') ? 'active' : ''}"><i class="layui-icon layui-icon-vercode"></i> 专家申请审核</a></li>
            <li><a href="${ctx}/ex/question" class="${fn:startsWith(curPath, '/ex/question') ? 'active' : ''}"><i class="layui-icon layui-icon-dialogue"></i> 专家问题</a></li>
            <li><a href="${ctx}/ex/verify" class="${fn:startsWith(curPath, '/ex/verify') ? 'active' : ''}"><i class="layui-icon layui-icon-survey"></i> 专家复核</a></li>
        </c:if>

        <c:if test="${isWorker}">
            <li class="sz-menu-title">野外作业</li>
            <c:if test="${isWorkerRole}">
                <li><a href="${ctx}/wk/task/mineView" class="${fn:startsWith(curPath, '/wk/task/mineView') ? 'active' : ''}"><i class="layui-icon layui-icon-list"></i> 我的任务</a></li>
            </c:if>
            <c:if test="${isWkManager}">
                <li><a href="${ctx}/wk/task" class="${fn:startsWith(curPath, '/wk/task') && !fn:startsWith(curPath, '/wk/task/mineView') ? 'active' : ''}"><i class="layui-icon layui-icon-list"></i> 任务管理</a></li>
                <li><a href="${ctx}/wk/accept" class="${fn:startsWith(curPath, '/wk/accept') ? 'active' : ''}"><i class="layui-icon layui-icon-ok-circle"></i> 任务受理</a></li>
            </c:if>
            <li><a href="${ctx}/wk/sortie" class="${fn:startsWith(curPath, '/wk/sortie') ? 'active' : ''}"><i class="layui-icon layui-icon-location"></i> 样线记录</a></li>
        </c:if>

        <c:if test="${isAdmin || isOrgManager}">
            <li class="sz-menu-title">单位与空间</li>
            <li><a href="${ctx}/org/organization/list" class="${fn:startsWith(curPath, '/org/organization/list') ? 'active' : ''}"><i class="layui-icon layui-icon-home"></i> 单位管理</a></li>
            <li><a href="${ctx}/org/member/list" class="${fn:startsWith(curPath, '/org/member/list') ? 'active' : ''}"><i class="layui-icon layui-icon-friends"></i> 单位成员</a></li>
            <li><a href="${ctx}/org/project/list" class="${fn:startsWith(curPath, '/org/project/list') ? 'active' : ''}"><i class="layui-icon layui-icon-form"></i> 项目管理</a></li>
            <li><a href="${ctx}/geo/workarea/list" class="${fn:startsWith(curPath, '/geo/workarea/list') ? 'active' : ''}"><i class="layui-icon layui-icon-location"></i> 作业区</a></li>
            <li><a href="${ctx}/geo/partition/list" class="${fn:startsWith(curPath, '/geo/partition/list') ? 'active' : ''}"><i class="layui-icon layui-icon-template-1"></i> 作业区分区</a></li>
            <li><a href="${ctx}/geo/site/list" class="${fn:startsWith(curPath, '/geo/site/list') ? 'active' : ''}"><i class="layui-icon layui-icon-flag"></i> 样线样点</a></li>
        </c:if>

        <c:if test="${isAdmin}">
            <li class="sz-menu-title">系统管理</li>
            <li><a href="${ctx}/stat/overview" class="${fn:startsWith(curPath, '/stat/overview') ? 'active' : ''}"><i class="layui-icon layui-icon-chart-screen"></i> 超管概览</a></li>
            <li><a href="${ctx}/sys/user" class="${fn:startsWith(curPath, '/sys/user') ? 'active' : ''}"><i class="layui-icon layui-icon-username"></i> 账号管理</a></li>
            <li><a href="${ctx}/sys/role" class="${fn:startsWith(curPath, '/sys/role') ? 'active' : ''}"><i class="layui-icon layui-icon-group"></i> 角色管理</a></li>
            <li><a href="${ctx}/sys/notice" class="${fn:startsWith(curPath, '/sys/notice') ? 'active' : ''}"><i class="layui-icon layui-icon-notice"></i> 公告管理</a></li>
            <li><a href="${ctx}/sys/log" class="${fn:startsWith(curPath, '/sys/log') ? 'active' : ''}"><i class="layui-icon layui-icon-log"></i> 操作日志</a></li>
            <%-- 接口配置属于超管专属：后端 ConfigController 已限定 ROLE_SUPER_ADMIN，菜单同步隐藏 --%>
            <c:if test="${isSuper}">
                <li><a href="${ctx}/sys/config" class="${fn:startsWith(curPath, '/sys/config') ? 'active' : ''}"><i class="layui-icon layui-icon-set"></i> 接口配置</a></li>
            </c:if>
        </c:if>
    </ul>
</div>
<div class="sz-main">
    <div class="sz-topbar">
        <span class="sz-crumb">${param.crumb}</span>
        <c:choose>
            <c:when test="${isGuest}">
                <span class="sz-user"><a href="${ctx}/sys/auth/login" style="color:inherit"><i class="layui-icon layui-icon-login-qq"></i> 未登录 · 点此登录</a></span>
            </c:when>
            <c:otherwise>
                <span class="sz-user"><a href="${ctx}/sys/profile" title="个人资料" style="color:inherit;margin-right:6px"><i class="layui-icon layui-icon-username"></i> ${sessionScope.LOGIN_USER.displayName}</a>
                    <a href="javascript:void(0);" id="szLogout">退出</a>
                </span>
            </c:otherwise>
        </c:choose>
    </div>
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

    /* 侧边栏滚动位置记忆：整页刷新后回到原位置，避免每次点击都跳回顶部
       注意：新文档加载初期浏览器会把滚动容器归零（约 50~100ms），单次赋值无效，
       因此按时间点重复还原；还原期间不写 sessionStorage，防止被归零值污染。 */
    (function () {
        var side = document.querySelector('.sz-side');
        if (!side) { return; }
        var KEY = 'sz.side.scroll';
        var restoring = true;
        var timers = [];
        var saveTimer = null;

        function save() {
            if (restoring) { return; }
            try { sessionStorage.setItem(KEY, String(side.scrollTop)); } catch (e) { }
        }
        function storedValue() {
            try {
                var v = sessionStorage.getItem(KEY);
                return v === null ? null : (parseInt(v, 10) || 0);
            } catch (e) { return null; }
        }
        function stopRestore() {
            restoring = false;
            for (var i = 0; i < timers.length; i++) { clearTimeout(timers[i]); }
            timers = [];
        }

        var target = storedValue();
        if (target !== null) {
            function apply() {
                if (Math.abs(side.scrollTop - target) > 1) { side.scrollTop = target; }
            }
            apply();
            /* 覆盖浏览器归零时刻：逐点重试，直到 load 之后仍稳 */
            [50, 120, 240, 400, 650, 1000].forEach(function (ms) {
                timers.push(setTimeout(function () { apply(); if (ms >= 1000) { restoring = false; } }, ms));
            });
            /* 用户自己滚动/滚轮时立即停止还原，不与用户抢 */
            ['wheel', 'touchstart', 'keydown'].forEach(function (t) {
                side.addEventListener(t, stopRestore, {passive: true});
            });
        } else {
            restoring = false;
            /* 首次进入：把高亮项滚到可视区域中部 */
            var act = side.querySelector('a.active');
            if (act && act.offsetTop > side.clientHeight / 2) {
                side.scrollTop = act.offsetTop - side.clientHeight / 2;
            }
        }

        side.addEventListener('scroll', function () {
            if (restoring) { return; }
            if (saveTimer) { clearTimeout(saveTimer); }
            saveTimer = setTimeout(save, 150);
        });
        /* 点击菜单立即存：点图标时 target 是 <i>，用 closest 兜住 */
        side.addEventListener('click', function (ev) {
            var t = ev.target;
            var a = t && t.closest ? t.closest('a') : null;
            if (a) { stopRestore(); save(); }
        });
        window.addEventListener('beforeunload', function () {
            restoring = false;
            save();
        });
    })();
</script>
