<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <title>登录 - 森知平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/lib/layui/css/layui.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/senzhi.css">
    <script>window.SZ_CTX = '${pageContext.request.contextPath}';</script>
</head>
<body class="sz-login-body">
<script src="${pageContext.request.contextPath}/static/lib/layui/layui.js"></script>
<script src="${pageContext.request.contextPath}/static/js/sz.core.js"></script>

<div class="sz-login-box">
    <div class="sz-login-brand">
        <h1>森知</h1>
        <p>野生动植物识别与知识服务平台</p>
    </div>
    <form class="layui-form" id="loginForm" lay-filter="loginForm">
        <div class="layui-form-item">
            <label class="layui-form-label">账号</label>
            <div class="layui-input-block">
                <input type="text" name="username" required lay-verify="required" placeholder="登录名" class="layui-input">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">密码</label>
            <div class="layui-input-block">
                <input type="password" name="password" required lay-verify="required" placeholder="密码" class="layui-input">
            </div>
        </div>
        <div class="layui-form-item">
            <div class="layui-input-block">
                <button class="layui-btn sz-btn-primary" lay-submit lay-filter="doLogin">登 录</button>
                <a href="${pageContext.request.contextPath}/sys/auth/register" class="sz-link">注册账号</a>
            </div>
        </div>
    </form>
</div>

<script>
    layui.use(['form', 'layer'], function () {
        var form = layui.form, layer = layui.layer, $ = layui.jquery;
        form.on('submit(doLogin)', function (data) {
            sz.ajax({
                url: sz.ctx + '/sys/auth/login',
                data: data.field,
                success: function (user) {
                    layer.msg('登录成功');
                    var roles = user.roleCodes || [];
                    if (roles.indexOf('ROLE_SUPER_ADMIN') >= 0 || roles.indexOf('ROLE_ADMIN') >= 0) {
                        location.href = sz.ctx + '/stat/overview';
                    } else {
                        layer.msg('登录成功，当前角色暂无后台菜单');
                    }
                }
            });
            return false;
        });
    });
</script>
</body>
</html>
