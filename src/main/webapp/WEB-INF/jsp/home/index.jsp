<%@ include file="../common/taglib.jsp" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>森知 · 野生动植物识别与知识服务平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/lib/layui/css/layui.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/senzhi.css">
    <style>
        .sz-home-hero { padding: 64px 24px 48px; background: linear-gradient(135deg, #1b5e20 0%, #2e7d32 55%, #66bb6a 100%); color: #fff; }
        .sz-home-hero h1 { font-size: 40px; letter-spacing: 4px; margin-bottom: 12px; }
        .sz-home-hero p { font-size: 16px; opacity: .92; max-width: 720px; line-height: 1.9; }
        .sz-home-wrap { max-width: 1180px; margin: 0 auto; padding: 32px 24px 56px; }
        .sz-home-title { font-size: 20px; font-weight: 600; color: #1b5e20; margin: 28px 0 16px; padding-left: 12px; border-left: 4px solid #2e7d32; }
        .sz-card-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 16px; }
        .sz-card { background: #fff; border-radius: 10px; padding: 18px; box-shadow: 0 2px 12px rgba(0,0,0,.06); }
        .sz-card h3 { font-size: 17px; color: #1b5e20; margin-bottom: 6px; }
        .sz-card .latin { color: #8d8d8d; font-style: italic; font-size: 13px; }
        .sz-card .tag { display: inline-block; margin-top: 10px; padding: 1px 8px; border-radius: 10px; background: #e8f5e9; color: #2e7d32; font-size: 12px; }
        .sz-list-item { padding: 10px 0; border-bottom: 1px dashed #eee; }
        .sz-list-item a { color: #2e7d32; }
        .sz-home-foot { text-align: center; color: #9e9e9e; font-size: 13px; padding: 24px 0 40px; }
    </style>
</head>
<body class="sz-body">
<script src="${pageContext.request.contextPath}/static/lib/layui/layui.js"></script>
<script>window.SZ_CTX = '${pageContext.request.contextPath}';</script>

<div class="sz-home-hero">
    <h1>森知</h1>
    <p>野生动植物识别与知识服务平台：拍一张照片识别物种，查一份档案了解习性，问一句得到答复，记一次观察留下轨迹。</p>
    <div style="margin-top:24px">
        <a href="${pageContext.request.contextPath}/sys/auth/login" class="layui-btn layui-btn-normal">登录平台</a>
        <a href="${pageContext.request.contextPath}/sys/auth/register" class="layui-btn layui-btn-primary">注册账号</a>
    </div>
</div>

<div class="sz-home-wrap">
    <div class="sz-home-title">推荐物种</div>
    <div class="sz-card-grid" id="recommend"></div>

    <div class="sz-home-title">最新收录</div>
    <div class="sz-card-grid" id="latest"></div>

    <div class="sz-home-title">平台公告</div>
    <div id="notices"></div>
</div>

<div class="sz-home-foot">森知平台 · 计科 24-1-3 课程设计</div>

<script>
    layui.use(['jquery'], function () {
        var $ = layui.jquery;
        $.ajax({
            url: '${pageContext.request.contextPath}/home/data', dataType: 'json',
            success: function (res) {
                if (!res || res.code !== 0) { return; }
                var d = res.data || {};
                renderSpecies('#recommend', d.recommend);
                renderSpecies('#latest', d.latest);
                var html = '';
                (d.notices || []).forEach(function (n) {
                    html += '<div class="sz-list-item"><a href="javascript:void(0);" data-title="' + n.title
                        + '" data-content="' + (n.content || '') + '" class="sz-notice">' + n.title + '</a>'
                        + '<span style="color:#9e9e9e;font-size:12px;margin-left:12px">' + (n.publishTime || '') + '</span></div>';
                });
                if (!html) { html = '<div style="color:#9e9e9e">暂无公告</div>'; }
                $('#notices').html(html);
                $('.sz-notice').on('click', function () {
                    layui.layer.alert($(this).data('content'), {title: $(this).data('title'), area: ['620px', '420px']});
                });
            }
        });

        function renderSpecies(sel, list) {
            var html = '';
            (list || []).forEach(function (s) {
                html += '<div class="sz-card"><h3>' + s.cnName + '</h3>'
                    + '<div class="latin">' + (s.latinName || '') + '</div>'
                    + '<div class="tag">' + (s.category === 'ANIMAL' ? '动物' : '植物') + '</div>'
                    + '<div style="margin-top:8px;color:#616161;font-size:13px;height:40px;overflow:hidden">'
                    + (s.habitat || '') + '</div></div>';
            });
            if (!html) { html = '<div style="color:#9e9e9e">暂无数据</div>'; }
            $(sel).html(html);
        }
    });
</script>
</body>
</html>
