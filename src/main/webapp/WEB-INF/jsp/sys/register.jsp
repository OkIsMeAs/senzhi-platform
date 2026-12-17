<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%@ taglib prefix="sz" tagdir="/WEB-INF/tags" %>
<sz:account title="注册" pageClass="sign-up">
    <section class="login-panel" aria-labelledby="register-title">
        <h1 id="register-title">加入森知<span>。</span></h1>
        <p>新账号默认为普通用户。登录后可在「申请成为专家」提交资料，由管理员审核。</p>
        <form class="layui-form" id="regForm" method="post">
            <label for="userNo">学号或工号</label>
            <div class="login-field">
                <svg viewBox="0 0 24 24" aria-hidden="true"><rect x="2" y="4" width="20" height="16" rx="3"/><circle cx="8.5" cy="10" r="2"/><path d="M5 16a3.5 3.5 0 0 1 7 0m2-6h5m-5 4h3"/></svg>
                <input id="userNo" name="userNo" type="text" required lay-verify="required" class="layui-input" placeholder="请输入学号或工号">
            </div>
            <label for="registerName">登录名</label>
            <div class="login-field">
                <svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="8" r="4.5"/><path d="M4 21a8 8 0 0 1 16 0"/></svg>
                <input id="registerName" name="username" type="text" autocomplete="username" required lay-verify="required" class="layui-input" placeholder="设置登录名">
            </div>
            <label for="newPassword">密码</label>
            <div class="login-field">
                <svg viewBox="0 0 24 24" aria-hidden="true"><rect x="4" y="10" width="16" height="11" rx="3"/><path d="M7 10V7a5 5 0 0 1 10 0v3m-5 4v3"/></svg>
                <input id="newPassword" name="rawPassword" type="password" autocomplete="new-password" required lay-verify="required" class="layui-input" placeholder="至少 6 位">
                <button type="button" aria-label="显示密码" aria-controls="newPassword" id="showPassword" class="layui-icon layui-icon-eye-invisible"></button>
            </div>
            <details class="register-extra">
                <summary>个人资料与密保<span>选填</span></summary>
                <div class="extra-fields">
                    <label class="login-field">姓名
                        <input type="text" name="realName" autocomplete="name" placeholder="请输入姓名" class="layui-input">
                    </label>
                    <label class="login-field">邮箱
                        <input type="text" name="email" autocomplete="email" inputmode="email" placeholder="请输入邮箱" class="layui-input">
                    </label>
                    <label class="login-field">密保问题
                        <input type="text" name="secretQuestion" placeholder="用于找回密码" class="layui-input">
                    </label>
                    <label class="login-field">密保答案
                        <input type="text" name="secretAnswer" autocomplete="off" placeholder="请输入答案" class="layui-input">
                    </label>
                </div>
            </details>
            <button type="submit" class="pill primary" lay-submit lay-filter="doRegister">
                注册账号 <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 12h18m-7-7 7 7-7 7"/></svg>
            </button>
        </form>
        <p class="login-join">已有账号？ <a href="${ctx}/sys/auth/login">返回登录</a></p>
    </section>
<script>
    layui.use(['form', 'layer'], function () {
        var form = layui.form, layer = layui.layer;
        form.on('submit(doRegister)', function (data) {
            sz.ajax({
                url: sz.ctx + '/sys/auth/register',
                data: data.field,
                success: function () {
                    layer.msg('注册成功，即将跳转登录');
                    setTimeout(function () { location.href = sz.ctx + '/sys/auth/login'; }, 900);
                }
            });
            return false;
        });
    });
</script>
</sz:account>
