<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>找回密码 - 森知平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/lib/layui/css/layui.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/senzhi.css">
    <script>window.SZ_CTX = '${pageContext.request.contextPath}';</script>
</head>
<body class="sz-login-body auth-page">
<jsp:include page="../common/authScene.jsp"/>
<script src="${pageContext.request.contextPath}/static/lib/layui/layui.js"></script>
<script src="${pageContext.request.contextPath}/static/js/sz.core.js"></script>

<%-- 找回密码：只用注册时设置的密保问题，答案与摘要比对在服务端完成，不暴露账号是否存在以外的信息 --%>
<div class="sz-login-box">
    <div class="sz-login-brand">
        <h1>找回密码</h1>
        <p>通过注册时设置的密保问题重置</p>
    </div>

    <form class="layui-form" id="step1">
        <div class="layui-form-item">
            <label class="layui-form-label">登录名</label>
            <div class="layui-input-block">
                <input type="text" id="fpUsername" class="layui-input" placeholder="注册时使用的登录名">
            </div>
        </div>
        <div class="layui-form-item">
            <div class="layui-input-block">
                <button type="button" class="layui-btn sz-btn-primary" id="btnNext">下一步</button>
                <a href="${pageContext.request.contextPath}/sys/auth/login" class="sz-link">返回登录</a>
            </div>
        </div>
    </form>

    <form class="layui-form" id="step2" style="display:none">
        <div class="layui-form-item">
            <label class="layui-form-label">密保问题</label>
            <div class="layui-input-block">
                <input type="text" id="fpQuestion" class="layui-input" readonly>
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">密保答案</label>
            <div class="layui-input-block">
                <input type="text" id="fpAnswer" class="layui-input" placeholder="注册时填写的答案">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">新密码</label>
            <div class="layui-input-block">
                <input type="password" id="fpNew" class="layui-input" placeholder="至少 6 位">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">确认密码</label>
            <div class="layui-input-block">
                <input type="password" id="fpConfirm" class="layui-input" placeholder="再次输入新密码">
            </div>
        </div>
        <div class="layui-form-item">
            <div class="layui-input-block">
                <button type="button" class="layui-btn sz-btn-primary" id="btnReset">重置密码</button>
                <a href="javascript:void(0);" id="btnBack" class="sz-link">换个账号</a>
            </div>
        </div>
    </form>
</div>

<script>
    layui.use(['layer'], function () {
        var layer = layui.layer, $ = layui.jquery;
        var username = '';

        $('#btnNext').on('click', function () {
            var name = $.trim($('#fpUsername').val());
            if (!name) {
                layer.msg('请输入登录名');
                return;
            }
            sz.ajax({
                url: sz.ctx + '/sys/auth/secretQuestion', type: 'get', data: {username: name},
                success: function (question) {
                    if (!question) {
                        layer.msg('该账号未设置密保问题，请联系管理员重置');
                        return;
                    }
                    username = name;
                    $('#fpQuestion').val(question);
                    $('#step1').hide();
                    $('#step2').show();
                }
            });
        });

        $('#btnBack').on('click', function () {
            $('#fpAnswer').val('');
            $('#fpNew').val('');
            $('#fpConfirm').val('');
            $('#step2').hide();
            $('#step1').show();
        });

        $('#btnReset').on('click', function () {
            var answer = $.trim($('#fpAnswer').val());
            var newPwd = $('#fpNew').val();
            var confirmPwd = $('#fpConfirm').val();
            if (!answer) {
                layer.msg('请填写密保答案');
                return;
            }
            if (!newPwd || newPwd.length < 6) {
                layer.msg('新密码至少 6 位');
                return;
            }
            if (newPwd !== confirmPwd) {
                layer.msg('两次输入的新密码不一致');
                return;
            }
            sz.ajax({
                url: sz.ctx + '/sys/auth/resetPassword',
                data: {username: username, secretAnswer: answer, newPassword: newPwd},
                success: function () {
                    layer.msg('密码已重置，即将跳转登录');
                    setTimeout(function () { location.href = sz.ctx + '/sys/auth/login'; }, 1000);
                }
            });
        });
    });
</script>
</body>
</html>