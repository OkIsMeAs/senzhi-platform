<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%-- ★ 验证专用登录桩页（模拟 P1 登录，不随模块合并） --%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <title>登录（验证桩） - 森知</title>
    <style>
        body { font: 14px/1.6 -apple-system, "PingFang SC", "Microsoft YaHei", sans-serif;
               background: #F5F7F5; display: flex; justify-content: center; align-items: center; height: 100vh; margin: 0; }
        .box { background: #fff; border-radius: 8px; padding: 32px; width: 320px; box-shadow: 0 2px 12px rgba(0,0,0,.08); }
        h1 { font-size: 18px; color: #2E7D32; margin: 0 0 16px; }
        select, button { width: 100%; padding: 10px; margin-top: 12px; font-size: 14px;
                         border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box; }
        button { background: #2E7D32; color: #fff; border: none; cursor: pointer; }
        p { color: #999; font-size: 12px; }
    </style>
</head>
<body>
<div class="box">
    <h1>森知平台 · 验证登录</h1>
    <p>P6 页面验证用登录桩，选择演示身份直接进入。</p>
    <form method="post" action="${pageContext.request.contextPath}/login">
        <select name="userId">
            <option value="1">admin（管理员）</option>
            <option value="4" selected>worker（野外队员 · 单位1）</option>
            <option value="5">user（普通用户 · 单位2）</option>
        </select>
        <button type="submit">进入系统</button>
    </form>
</div>
</body>
</html>
