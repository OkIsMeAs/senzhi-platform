<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%@ taglib prefix="sz" tagdir="/WEB-INF/tags" %>
<sz:account title="登录" pageClass="sign-in">
    <section class="login-panel" aria-labelledby="login-title">
        <h1 id="login-title">欢迎回来<span>。</span></h1>
        <p>登录森知，继续你的自然探索</p>
        <form class="layui-form" id="loginForm" lay-filter="loginForm" method="post">
            <label for="loginName">账号</label>
            <div class="login-field">
                <svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="8" r="4.5"/><path d="M4 21a8 8 0 0 1 16 0"/></svg>
                <input id="loginName" type="text" name="username" autocomplete="username" required lay-verify="required" placeholder="请输入登录名" class="layui-input">
            </div>
            <div class="password-label">
                <label for="loginPassword">密码</label>
                <a href="${ctx}/sys/auth/forgot">忘记密码？</a>
            </div>
            <div class="login-field">
                <svg viewBox="0 0 24 24" aria-hidden="true"><rect x="4" y="10" width="16" height="11" rx="3"/><path d="M7 10V7a5 5 0 0 1 10 0v3m-5 4v3"/></svg>
                <input id="loginPassword" type="password" name="password" autocomplete="current-password" required lay-verify="required" placeholder="请输入密码" class="layui-input">
                <button type="button" aria-label="显示密码" aria-controls="loginPassword" id="showPassword" class="layui-icon layui-icon-eye-invisible"></button>
            </div>
            <button type="submit" class="pill primary" lay-submit lay-filter="doLogin">
                登录 <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 12h18m-7-7 7 7-7 7"/></svg>
            </button>
        </form>
        <p class="login-join">还没有账号？ <a href="${ctx}/sys/auth/register">注册账号</a></p>
    </section>
<script>
    layui.use(['form', 'layer'], function () {
        var form = layui.form, layer = layui.layer, $ = layui.jquery;
        form.on('submit(doLogin)', function (data) {
            sz.ajax({
                url: sz.ctx + '/sys/auth/login',
                data: data.field,
                success: function (user) {
                    // 首页工作台入口只接受这两个固定目标，普通登录沿用角色分流。
                    var workbench = new URLSearchParams(location.search).get('workbench');
                    if (workbench === 'identify' || workbench === 'audio') {
                        location.href = sz.ctx + (workbench === 'identify' ? '/idt/task' : '/sm/audio');
                        return;
                    }
                    var roles = user.roleCodes || [];
                    if (roles.indexOf('ROLE_SUPER_ADMIN') >= 0 || roles.indexOf('ROLE_ADMIN') >= 0) {
                        layer.msg('登录成功');
                        location.href = sz.ctx + '/stat/overview';
                    } else {
                        // 专家看专家工作台、普通用户看我的提问，都在同一页按角色分流。
                        // 原来这里只提示「暂无后台菜单」并停在登录页，非管理员等于进不了系统。
                        layer.msg('登录成功');
                        location.href = sz.ctx + '/ex/question';
                    }
                }
            });
            return false;
        });
    });
</script>
</sz:account>
