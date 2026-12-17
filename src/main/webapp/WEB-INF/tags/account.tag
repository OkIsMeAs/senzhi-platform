<%@ tag pageEncoding="UTF-8" body-content="scriptless" %>
<%@ attribute name="title" required="true" %>
<%@ attribute name="pageClass" required="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${title} - 森知平台</title>
    <link rel="stylesheet" href="${ctx}/static/lib/layui/css/layui.css">
    <link rel="stylesheet" href="${ctx}/static/css/senzhi.css">
    <link rel="stylesheet" href="${ctx}/static/css/home.css?v=20261216-11">
    <link rel="stylesheet" href="${ctx}/static/css/login.css?v=20261216-3">
    <script>window.SZ_CTX = '${ctx}';</script>
</head>
<body class="wild-home login-page ${pageClass}">
<header class="login-header">
    <jsp:include page="/WEB-INF/jsp/common/brand.jsp"/>
    <a href="${ctx}/home/index" class="login-guest" aria-label="以游客身份浏览首页">
        浏览首页
        <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 19 19 5M6 5h13v13"/></svg>
    </a>
</header>
<script src="${ctx}/static/lib/layui/layui.js"></script>
<script src="${ctx}/static/js/sz.core.js"></script>
<main class="login-layout">
    <figure class="login-art">
        <div class="login-scene">
            <div class="wordmark" aria-hidden="true">SENZHI</div>
            <div class="fox-layer">
                <img src="${ctx}/static/images/home/leaping-fox.webp" alt="向右跃起的赤狐" width="1536" height="1024" fetchpriority="high">
            </div>
        </div>
        <figcaption>看见万物，听见自然。</figcaption>
    </figure>
    <jsp:doBody/>
</main>
<script>
    const scene = document.querySelector('.login-scene');
    const motion = matchMedia('(hover: hover) and (pointer: fine) and (prefers-reduced-motion: no-preference)');
    document.addEventListener('pointermove', function (event) {
        if (!motion.matches || event.pointerType !== 'mouse') return;
        scene.style.setProperty('--x', event.clientX / innerWidth - .5);
        scene.style.setProperty('--y', event.clientY / innerHeight - .5);
    });
    document.documentElement.addEventListener('pointerleave', function () {
        scene.style.removeProperty('--x');
        scene.style.removeProperty('--y');
    });

    document.getElementById('showPassword').onclick = function () {
        const input = document.getElementById(this.getAttribute('aria-controls'));
        const show = input.type === 'password';
        input.type = show ? 'text' : 'password';
        this.className = 'layui-icon ' + (show ? 'layui-icon-eye' : 'layui-icon-eye-invisible');
        this.setAttribute('aria-label', show ? '隐藏密码' : '显示密码');
    };
</script>
</body>
</html>
