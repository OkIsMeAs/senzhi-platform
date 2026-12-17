<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="atlas" value="${empty sessionScope.LOGIN_USER ? '/home/species' : '/kn/species'}"/>
<c:set var="img" value="${ctx}/static/images"/>
<c:set var="homeVersion" value="20261216-13"/>
<!DOCTYPE html>
<html lang="zh-CN" class="home-page">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>森知 · 野生动植物识别与知识服务平台</title>
    <link rel="preload" href="${img}/home/kingfisher.webp" as="image">
    <link rel="stylesheet" href="${ctx}/static/lib/layui/css/layui.css">
    <link rel="stylesheet" href="${ctx}/static/css/senzhi.css?v=${homeVersion}">
    <link rel="stylesheet" href="${ctx}/static/css/home.css?v=${homeVersion}">
</head>
<body class="wild-home" id="start">
<header class="canopy">
    <jsp:include page="../common/brand.jsp"/>
    <nav id="sections" aria-label="主导航">
        <a href="#start" aria-current="page">首页</a>
        <a href="${ctx}${empty sessionScope.LOGIN_USER ? '/sys/auth/login?workbench=identify' : '/idt/task'}">智能识图</a>
        <a href="${ctx}${empty sessionScope.LOGIN_USER ? '/sys/auth/login?workbench=audio' : '/sm/audio'}">自然知音</a>
        <a href="${ctx}${atlas}">物种图鉴</a>
        <a href="${ctx}/ex/question/public/page">公开问答</a>
        <a href="${ctx}/cm/post">社区交流</a>
    </nav>
    <div class="account">
        <button class="open-search" aria-label="搜索物种"><i class="layui-icon layui-icon-search"></i></button>
        <c:choose>
            <c:when test="${empty sessionScope.LOGIN_USER}">
                <a href="${ctx}/sys/auth/register">注册</a>
                <a class="account-cta" href="${ctx}/sys/auth/login">登录</a>
            </c:when>
            <c:otherwise>
                <a href="${ctx}/sys/profile">个人中心</a>
                <a class="account-cta" href="${ctx}/idt/task">工作台</a>
            </c:otherwise>
        </c:choose>
        <button class="mobile-menu" aria-label="导航菜单" aria-controls="sections" aria-expanded="false"><span></span><span></span></button>
    </div>
</header>
<main>
    <section class="flight" aria-labelledby="headline">
        <div class="flight-light"></div>
        <div class="flight-art">
            <div class="wordmark" aria-hidden="true">SENZHI</div>
            <div class="flight-subject"><img src="${img}/home/kingfisher.webp" width="1536" height="1024" alt="一只展开双翼、羽尖带着水珠的普通翠鸟" fetchpriority="high"></div>
        </div>
        <div class="flight-copy">
            <h1 id="headline">探索自然万物</h1>
            <p>野生动植物识别与知识服务平台</p>
            <div class="hero-actions">
                <a href="#experience" class="pill primary">互动体验 <i class="layui-icon layui-icon-down"></i></a>
            </div>
        </div>
        <div class="flight-foot">
            <button type="button" class="listen" data-listen aria-label="播放普通翠鸟鸣声" aria-pressed="false">
                <span class="equalizer" aria-hidden="true"><i></i><i></i><i></i><i></i><i></i></span>
                <span>普通翠鸟<em>Alcedo atthis</em></span>
            </button>
            <a href="#discover" class="down">向下探索 <span>↓</span></a>
        </div>
    </section>

    <section id="discover" class="discover" aria-label="自然特写" aria-roledescription="轮播图">
        <div class="wrap collection">
            <div class="collection-info">
                <div class="collection-title">
                    <h2>自然特写</h2>
                    <span aria-hidden="true"><b id="card-index">01</b> / 05</span>
                </div>
                <div class="observations" aria-live="off" aria-atomic="true">
                    <article><h3>梅花鹿</h3><em>Cervus nippon</em><p>从分叉的鹿角，看到背上一排排细小的白斑。</p></article>
                    <article hidden><h3>普通翠鸟</h3><em>Alcedo atthis</em><p>沿着细长的喙看过去，蓝色羽毛和橙色前胸在颈部交汇。</p></article>
                    <article hidden><h3>银杏</h3><em>Ginkgo biloba</em><p>顺着叶柄往上看，细密的叶脉在金色的扇面上展开。</p></article>
                    <article hidden><h3>小熊猫</h3><em>Ailurus fulgens</em><p>看它眼睛上方的两点白色，再看耳朵边缘的一圈白毛。</p></article>
                    <article hidden><h3>金凤蝶</h3><em>Papilio machaon</em><p>目光移向后翅，找一找形似燕尾的细长突起。</p></article>
                </div>
                <button class="inspect pill secondary" aria-pressed="false">观察细节 ＋</button>
                <div class="gallery-controls">
                    <div class="rounds">
                        <button data-step="-1" aria-label="上一张"><i class="layui-icon layui-icon-left"></i></button>
                        <button data-step="1" aria-label="下一张"><i class="layui-icon layui-icon-right"></i></button>
                    </div>
                    <div id="steps"></div>
                    <button id="pause" aria-label="暂停轮播"><i class="layui-icon layui-icon-pause"></i></button>
                </div>
            </div>
            <div class="card-orbit" aria-hidden="true">
                <div class="orbit-track"></div>
                <div class="card-prism">
                    <div class="species-card" style="--focus:82%;--detail:35% 32%"><img src="${img}/deer.webp" alt="林间的梅花鹿" draggable="false"></div>
                    <div class="species-card" style="--focus:73.5%;--detail:44% 22%"><img src="${img}/bird.webp" alt="枝头的普通翠鸟" draggable="false"></div>
                    <div class="species-card" style="--focus:72%"><img src="${img}/ginkgo.webp" alt="阳光下的银杏叶" draggable="false"></div>
                    <div class="species-card" style="--focus:74%;--detail:50% 30%"><img src="${img}/red-panda.webp" alt="树上的小熊猫" draggable="false"></div>
                    <div class="species-card" style="--focus:81.5%;--detail:50% 65%"><img src="${img}/swallowtail.webp" alt="金凤蝶的翅膀" draggable="false"></div>
                </div>
            </div>
        </div>
    </section>

    <section id="experience" class="wrap experience">
        <div class="section-head reveal">
            <h2>一张照片，<br>能看出什么<span>？</span></h2>
            <p>切换识别方式，试着先自己找答案。<br>下方是实拍照片与人工标注示例。</p>
        </div>
        <div class="modes reveal" role="group" aria-label="切换识图示例">
            <button data-mode="ANIMAL_IMAGE" aria-pressed="true">动物识别</button>
            <button data-mode="PLANT_IMAGE" aria-pressed="false">植物识别</button>
            <button data-mode="INDIVIDUAL_MATCH" aria-pressed="false">个体比对</button>
            <button data-mode="UAV_COUNT" aria-pressed="false">无人机计数</button>
        </div>
        <div class="laboratory reveal">
            <div class="sample" id="sample">
                <div class="sample-image"><img id="photo" src="${img}/home/A02.jpg" width="960" height="637" alt="雪地里休息的动物" loading="lazy"><div id="marks" aria-hidden="true"></div></div>
                <div class="compare-image"><img src="${img}/home/MACHALI.jpg" alt="参考照中的老虎" loading="lazy"><span>参考照 · MACHALI</span></div>
            </div>
            <div class="lab-copy">
                <div id="lab-story" aria-live="polite">
                    <h3 id="challenge">雪地里藏着谁？</h3>
                    <p id="clue">看一看它的尖耳、细长的吻部，还有雪地上格外显眼的红棕色毛发。</p>
                    <div id="answer" hidden><strong></strong><em></em><p></p></div>
                </div>
                <button class="pill primary" id="reveal-answer" aria-expanded="false" aria-controls="answer" hidden>揭晓物种</button>
                <a class="more" id="try-own" href="${ctx}/idt/task">用自己的照片试试 <i class="layui-icon layui-icon-right"></i></a>
            </div>
        </div>
    </section>

    <section class="nature-audio" id="voice">
        <div class="wrap reveal">
            <h2>听，翠鸟飞过<span>。</span></h2>
            <p>这是普通翠鸟掠过湖面时的鸣声。拖动波形，听听它从哪里开始变得清晰。</p>
            <audio id="audio" preload="none" src="${ctx}/static/audio/kingfisher.mp3"></audio>
            <div class="player">
                <button type="button" data-listen aria-label="播放普通翠鸟鸣声" aria-pressed="false"><i class="layui-icon layui-icon-play"></i></button>
                <div class="wave"><div id="bars" aria-hidden="true"></div><input id="seek" type="range" min="0" max="17.928" step="0.05" value="0" aria-label="录音播放进度"></div>
                <time id="elapsed">0:00 / 0:18</time>
            </div>
            <a class="more" href="${ctx}/sm/audio">在知音中记录自己的声音观察 <i class="layui-icon layui-icon-right"></i></a>
        </div>
    </section>

    <div class="daylight">
        <section class="wrap field">
            <div class="section-head reveal">
                <h2>带着好奇，<br>继续探索<span>。</span></h2>
                <button class="open-search pill"><i class="layui-icon layui-icon-search"></i> 搜索物种</button>
            </div>
            <div class="field-guide">
                <div class="chapters reveal">
                    <details open>
                        <summary>物种图鉴</summary>
                        <p>知道名字，或只记得它生活的环境？按中文名、学名或生境查找档案，再沿着分类树认识它的近亲。</p>
                        <a class="more" href="${ctx}${atlas}">查阅图鉴 <i class="layui-icon layui-icon-right"></i></a>
                    </details>
                    <details>
                        <summary>问答咨询</summary>
                        <p>照片里的是哪种鸟？留下拍摄地点、时间和观察到的特征，向专家提问，也可以先看看其他人的公开问答。</p>
                        <a class="more" href="${ctx}/ex/question/public/page">浏览公开问答 <i class="layui-icon layui-icon-right"></i></a>
                        <a class="more" href="${ctx}/qa/session">发起咨询 <i class="layui-icon layui-icon-right"></i></a>
                    </details>
                    <details>
                        <summary>社区交流</summary>
                        <p>从林间的一次偶遇，到一棵树的四季变化。分享你的发现，看看其他观察者记录了什么。</p>
                        <a class="more" href="${ctx}/cm/post">进入社区 <i class="layui-icon layui-icon-right"></i></a>
                    </details>
                </div>
                <div class="field-visual reveal" aria-hidden="true">
                    <img class="active" src="${img}/ginkgo.webp" alt="" loading="lazy">
                    <img src="${img}/bird.webp" alt="" loading="lazy">
                    <img src="${img}/red-panda.webp" alt="" loading="lazy">
                </div>
            </div>
        </section>
        <div class="wrap updates">
            <section hidden><h2>推荐物种</h2><div class="records" id="recommend"></div></section>
            <section hidden><h2>最新收录</h2><div class="records" id="latest"></div></section>
            <div id="bulletins">
                <section hidden><h2>科普精选</h2><div id="featured"></div></section>
                <section hidden><h2>社区动态</h2><div id="posts"></div></section>
                <section hidden><h2>公开问答</h2><div id="qa"></div></section>
                <section><h2>平台公告</h2><div id="notices"></div></section>
            </div>
        </div>
        <footer class="wrap">
            <jsp:include page="../common/brand.jsp"/>
            <details><summary>影像与声音来源</summary>
                <p>首屏翠鸟为 AI 生成的展示图。互动体验使用以下 Wikimedia Commons 实拍照片和录音，文件仅重命名。</p>
                <p><a href="https://commons.wikimedia.org/wiki/File:Vulpes_vulpes_laying_in_snow.jpg">赤狐 · Shiretoko-Shari Tourist Association（署名授权）</a></p>
                <p><a href="https://commons.wikimedia.org/wiki/File:Close-up_of_a_Common_Sunflower.jpg">向日葵 · Rifat R</a> · <a href="https://creativecommons.org/licenses/by/4.0/">CC BY 4.0</a></p>
                <p><a href="https://commons.wikimedia.org/wiki/File:Machali.jpg">虎</a>与<a href="https://commons.wikimedia.org/wiki/File:Machali,_The_Legendary_Queen.jpg">参考照 · Sundeep Kheria</a> · <a href="https://creativecommons.org/licenses/by-sa/4.0/">CC BY-SA 4.0</a></p>
                <p><a href="https://commons.wikimedia.org/wiki/File:Aerial_view_of_arctic_wolf_pack_in_snow_canis_lupus.jpg">狼群 · U.S. Fish and Wildlife Service（公有领域）</a></p>
                <p><a href="https://commons.wikimedia.org/wiki/File:Alcedo_atthis_-_Common_Kingfisher_XC476785.mp3">普通翠鸟录音 XC476785 · Marie-Lan Taÿ Pamart</a> · <a href="https://creativecommons.org/licenses/by-sa/4.0/">CC BY-SA 4.0</a></p>
            </details>
            <a href="#start">回到顶部 ↑</a>
        </footer>
    </div>
</main>
<dialog class="search-panel" aria-label="搜索物种">
    <form action="${ctx}${atlas}" role="search">
        <input name="keyword" type="search" aria-label="搜索物种" autofocus placeholder="搜索物种中文名、学名或编号">
        <button type="submit" class="pill primary">搜索</button>
    </form>
    <button class="close-search" aria-label="关闭搜索">×</button>
</dialog>
<script src="${ctx}/static/lib/layui/layui.js"></script>
<script>window.SZ_CTX = '${ctx}';</script>
<script src="${ctx}/static/js/sz.core.js"></script>
<script src="${ctx}/static/js/module/kn.js"></script>
<script src="${ctx}/static/js/home.js?v=${homeVersion}"></script>
</body>
</html>
