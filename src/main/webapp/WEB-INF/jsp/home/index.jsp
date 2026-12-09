<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>森知 · 野生动植物识别与知识服务平台</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/lib/layui/css/layui.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/senzhi.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/module/kn.css">
    <style>
        .sz-home-hero { padding: 64px 24px 48px; background: linear-gradient(135deg, #1b5e20 0%, #2e7d32 55%, #66bb6a 100%); color: #fff; }
        .sz-home-hero h1 { font-size: 40px; letter-spacing: 4px; margin-bottom: 12px; }
        .sz-home-hero p { font-size: 16px; opacity: .92; max-width: 720px; line-height: 1.9; }
        .sz-home-wrap { max-width: 1180px; margin: 0 auto; padding: 32px 24px 56px; }
        .sz-home-title { font-size: 20px; font-weight: 600; color: #1b5e20; margin: 28px 0 16px; padding-left: 12px; border-left: 4px solid #2e7d32; }
        .sz-card-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 16px; }
        .sz-card { background: #fff; border-radius: 10px; padding: 18px; box-shadow: 0 2px 12px rgba(0,0,0,.06); display: block; text-decoration: none; }
        .sz-card h3 { font-size: 17px; color: #1b5e20; margin-bottom: 6px; }
        .sz-card .latin { color: #8d8d8d; font-style: italic; font-size: 13px; }
        .sz-card .tag { display: inline-block; margin-top: 10px; padding: 1px 8px; border-radius: 10px; background: #e8f5e9; color: #2e7d32; font-size: 12px; }
        .sz-entry-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 16px; }
        .sz-entry { display: flex; align-items: center; gap: 14px; background: #fff; border-radius: 10px; padding: 18px 20px;
            box-shadow: 0 2px 12px rgba(0,0,0,.06); text-decoration: none; border-left: 4px solid #2e7d32; }
        .sz-entry i { font-size: 30px; color: #2e7d32; }
        .sz-entry b { display: block; font-size: 17px; color: #1b5e20; }
        .sz-entry span { font-size: 13px; color: #757575; }
        .sz-list-item { padding: 10px 0; border-bottom: 1px dashed #eee; }
        .sz-list-item a { color: #2e7d32; }
        .sz-home-foot { text-align: center; color: #9e9e9e; font-size: 13px; padding: 24px 0 40px; }
        .sz-home-cols { display: grid; grid-template-columns: repeat(auto-fit, minmax(320px, 1fr)); gap: 24px; }
    </style>
</head>
<body class="sz-body">
<script src="${pageContext.request.contextPath}/static/lib/layui/layui.js"></script>
<script>window.SZ_CTX = '${pageContext.request.contextPath}';</script>
<script src="${pageContext.request.contextPath}/static/js/sz.core.js"></script>
<script src="${pageContext.request.contextPath}/static/js/module/kn.js"></script>

<div class="sz-home-hero">
    <h1>森知</h1>
    <p>野生动植物识别与知识服务平台：拍一张照片识别物种，查一份档案了解习性，问一句得到答复，记一次观察留下轨迹。</p>
    <div style="margin-top:24px">
        <a href="${pageContext.request.contextPath}/sys/auth/login" class="layui-btn layui-btn-normal">登录平台</a>
        <a href="${pageContext.request.contextPath}/sys/auth/register" class="layui-btn layui-btn-primary">注册账号</a>
    </div>
</div>

<div class="sz-home-wrap">
    <div class="sz-home-title">核心入口</div>
    <div class="sz-entry-grid">
        <a class="sz-entry" href="${pageContext.request.contextPath}/idt/task">
            <i class="layui-icon layui-icon-camera"></i>
            <div><b>识图</b><span>上传照片识别动物与植物</span></div>
        </a>
        <a class="sz-entry" href="${pageContext.request.contextPath}/sm/audio">
            <i class="layui-icon layui-icon-music"></i>
            <div><b>知音</b><span>上传声音辨识物种</span></div>
        </a>
        <a class="sz-entry" href="${pageContext.request.contextPath}${empty sessionScope.LOGIN_USER ? '/home/species' : '/kn/species'}">
            <i class="layui-icon layui-icon-tree"></i>
            <div><b>图鉴</b><span>查物种档案与分类体系</span></div>
        </a>
        <a class="sz-entry" href="${pageContext.request.contextPath}/qa/session">
            <i class="layui-icon layui-icon-dialogue"></i>
            <div><b>问答</b><span>提问并溯源到物种条目</span></div>
        </a>
    </div>

    <div class="sz-home-title">推荐物种</div>
    <div class="sz-card-grid" id="recommend"></div>

    <div class="sz-home-title">最新收录</div>
    <div class="sz-card-grid" id="latest"></div>

    <div class="sz-home-cols">
        <div>
            <div class="sz-home-title">科普精选</div>
            <div id="featured"></div>
        </div>
        <div>
            <div class="sz-home-title">社区动态</div>
            <div id="posts"></div>
        </div>
        <div>
            <div class="sz-home-title">公开问答</div>
            <div id="qa"></div>
        </div>
    </div>

    <div class="sz-home-title">平台公告</div>
    <div id="notices"></div>
</div>

<div class="sz-home-foot">森知平台 · 计科 24-1-3 课程设计</div>

<script>
    layui.use(['jquery', 'layer'], function () {
        var $ = layui.jquery, layer = layui.layer;

        sz.ajax({
            url: sz.ctx + '/home/data', type: 'get',
            success: function (d) {
                renderSpecies('#recommend', d.recommend);
                renderSpecies('#latest', d.latest);
                renderNotices(d.notices);
            }
        });

        renderTextList('#featured', [], 'title', '暂无精选内容');
        renderTextList('#posts', [], 'title', '暂无社区动态');
        renderTextList('#qa', [], 'title', '暂无公开问答');
        kn.loadHomeContent(function (key, rows) {
            var emptyText = {featured: '暂无精选内容', posts: '暂无社区动态', qa: '暂无公开问答'};
            renderTextList('#' + key, rows, 'title', emptyText[key]);
        });

        function renderSpecies(selector, list) {
            var html = '';
            (list || []).forEach(function (s) {
                html += '<a class="sz-card" href="' + sz.ctx + '${empty sessionScope.LOGIN_USER ? "/home/species" : "/kn/species"}/detailView?id=' + s.id + '">'
                    + '<h3>' + kn.esc(s.cnName) + '</h3>'
                    + '<div class="latin">' + kn.esc(s.latinName) + '</div>'
                    + '<div class="tag">' + (s.category === 'ANIMAL' ? '动物' : '植物') + '</div>'
                    + '<div style="margin-top:8px;color:#616161;font-size:13px;height:40px;overflow:hidden">'
                    + kn.esc(s.habitat) + '</div></a>';
            });
            if (!html) { html = kn.empty('暂无物种数据'); }
            $(selector).html(html);
        }

        function renderTextList(selector, list, titleField, emptyText) {
            var html = '';
            (list || []).forEach(function (item) {
                var title = item[titleField] || item.title || item.cnName || '';
                html += '<div class="sz-list-item"><a href="javascript:void(0);" data-title="' + kn.esc(title)
                    + '" data-content="' + kn.esc(item.summary || item.content || '') + '" class="sz-more">'
                    + kn.esc(title) + '</a>'
                    + '<span style="color:#9e9e9e;font-size:12px;margin-left:12px">'
                    + kn.esc(item.publishTime || item.createTime || '') + '</span></div>';
            });
            if (!html) { html = kn.empty(emptyText); }
            $(selector).html(html);
        }

        function renderNotices(list) {
            var html = '';
            (list || []).forEach(function (n) {
                html += '<div class="sz-list-item"><a href="javascript:void(0);" data-title="' + kn.esc(n.title)
                    + '" data-content="' + kn.esc(n.content) + '" class="sz-notice">' + kn.esc(n.title) + '</a>'
                    + '<span style="color:#9e9e9e;font-size:12px;margin-left:12px">'
                    + kn.esc(n.publishTime || '') + '</span></div>';
            });
            if (!html) { html = kn.empty('暂无公告'); }
            $('#notices').html(html);
        }

        $('#notices').on('click', '.sz-notice', function () {
            layer.alert(kn.esc($(this).attr('data-content')), {title: kn.esc($(this).attr('data-title')), area: ['620px', '420px']});
        });

        $('.sz-home-cols').on('click', '.sz-more', function () {
            var content = $(this).attr('data-content');
            if (!content) { return; }
            layer.alert(kn.esc(content), {title: kn.esc($(this).attr('data-title')), area: ['620px', '420px']});
        });
    });
</script>
</body>
</html>
