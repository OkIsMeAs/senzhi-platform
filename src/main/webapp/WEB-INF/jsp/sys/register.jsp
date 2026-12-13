<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <title>注册 - 森知平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/lib/layui/css/layui.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/senzhi.css">
    <script>window.SZ_CTX = '${pageContext.request.contextPath}';</script>
</head>
<body class="sz-login-body">
<script src="${pageContext.request.contextPath}/static/lib/layui/layui.js"></script>
<script src="${pageContext.request.contextPath}/static/js/sz.core.js"></script>

<div class="sz-login-box sz-register-box">
    <div class="sz-login-brand"><h1>注册</h1><p>注册后默认获得普通用户身份</p>
        <p style="font-size:12px;color:#8C8C8C">如需专家身份，登录后在「专家体系 → 申请成为专家」提交资料，由管理员审核授予</p></div>
    <form class="layui-form" id="regForm">
        <div class="layui-form-item"><label class="layui-form-label">学号工号</label>
            <div class="layui-input-block"><input type="text" name="userNo" lay-verify="required" class="layui-input"></div></div>
        <div class="layui-form-item"><label class="layui-form-label">登录名</label>
            <div class="layui-input-block"><input type="text" name="username" lay-verify="required" class="layui-input"></div></div>
        <div class="layui-form-item"><label class="layui-form-label">姓名</label>
            <div class="layui-input-block"><input type="text" name="realName" class="layui-input"></div></div>
        <div class="layui-form-item"><label class="layui-form-label">密码</label>
            <div class="layui-input-block"><input type="password" name="rawPassword" lay-verify="required" class="layui-input"></div></div>
        <div class="layui-form-item"><label class="layui-form-label">邮箱</label>
            <div class="layui-input-block"><input type="text" name="email" class="layui-input"></div></div>
        <div class="layui-form-item"><label class="layui-form-label">密保问题</label>
            <div class="layui-input-block"><input type="text" name="secretQuestion" placeholder="用于找回密码" class="layui-input"></div></div>
        <div class="layui-form-item"><label class="layui-form-label">密保答案</label>
            <div class="layui-input-block"><input type="text" name="secretAnswer" class="layui-input"></div></div>
        <div class="layui-form-item"><div class="layui-input-block">
            <button class="layui-btn sz-btn-primary" lay-submit lay-filter="doRegister">注册</button>
            <a href="${pageContext.request.contextPath}/sys/auth/login" class="sz-link">返回登录</a>
        </div></div>
    </form>
</div>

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
</body>
</html>
