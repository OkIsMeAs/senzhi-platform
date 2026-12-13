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
                <a href="${pageContext.request.contextPath}/sys/auth/forgot" class="sz-link" style="margin-left:14px">忘记密码</a>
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
</body>
</html>
