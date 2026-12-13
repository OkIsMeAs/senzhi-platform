<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="知音"/></jsp:include>
<link rel="stylesheet" href="<c:url value='/static/css/module/sm.css'/>">
<c:set var="smSection" value="audio"/>
<c:set var="mobileQuery" value="${param.mobile eq '1' ? '?mobile=1' : ''}"/>
<%-- 接入 M1 公共布局：未登录给简单头部，已登录显示侧边栏与顶栏（内容仍用本模块 sm.css 样式） --%>
<c:choose>
    <c:when test="${empty sessionScope.LOGIN_USER}">
        <div style="padding:16px">
            <div class="sz-topbar">
                <a href="${pageContext.request.contextPath}/home/index">平台首页</a>
                <a href="${pageContext.request.contextPath}/sys/auth/login">登录</a>
            </div>
    </c:when>
    <c:otherwise>
        <jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="知音 / 声音识别"/></jsp:include>
    </c:otherwise>
</c:choose>
<%@ include file="navigation.jspf" %>
<main class="sm-main" id="sm-audio">
    <div class="sm-title">
        <h1>知音</h1>
        <p>上传野外录音，试听、查看声谱，或保存为样本。</p>
    </div>
    <c:if test="${not empty uploadError}">
        <p class="sm-feedback sm-feedback-error" role="alert"><c:out value="${uploadError}"/></p>
    </c:if>
    <div class="sm-audio-layout">
        <section class="sm-panel" aria-labelledby="sm-upload-heading">
            <h2 id="sm-upload-heading">上传音频</h2>
            <form class="sm-upload-form" action="<c:url value='/sm/audio/form'/>" method="post" enctype="multipart/form-data">
                <input type="hidden" name="token" value="${token}">
                <c:if test="${param.mobile eq '1'}"><input type="hidden" name="mobile" value="1"></c:if>
                <div class="sm-upload-zone" id="sm-upload-zone">
                    <input class="sm-visually-hidden" type="file" id="sm-file" name="file" accept=".wav,.mp3,audio/wav,audio/mpeg" aria-describedby="sm-format sm-file-error" required>
                    <label for="sm-file">
                        <span class="sm-upload-icon"><i class="layui-icon layui-icon-upload" aria-hidden="true"></i></span>
                        <strong id="sm-file-label">选择音频</strong>
                        <span id="sm-format">点击选择或拖入 WAV、MP3，大小上限 20 MB</span>
                    </label>
                </div>
                <p id="sm-file-error" class="sm-feedback sm-feedback-error" role="alert" hidden></p>
                <audio id="sm-local-player" controls preload="metadata" aria-label="本地音频试听" hidden></audio>
                <div class="sm-actions">
                    <button class="layui-btn sm-button sm-primary" id="sm-upload-button" type="submit" disabled>上传音频</button>
                    <c:if test="${param.mobile eq '1'}">
                        <button id="sm-record" class="layui-btn layui-btn-primary sm-button" type="button">开始录音</button>
                    </c:if>
                </div>
                <c:if test="${param.mobile eq '1'}">
                    <p id="sm-record-message" class="sm-feedback" role="status"></p>
                </c:if>
            </form>
        </section>

        <c:choose>
            <c:when test="${not empty audioFile}">
                <section id="sm-uploaded" class="sm-panel" data-file-id="${audioFile.id}" aria-labelledby="sm-listen-heading">
                    <h2 id="sm-listen-heading">试听与辨识</h2>
                    <div class="sm-track">
                        <span class="sm-track-icon"><i class="layui-icon layui-icon-headset" aria-hidden="true"></i></span>
                        <div>
                            <p class="sm-track-name"><c:out value="${audioFile.name}"/></p>
                            <p class="sm-subtle"><c:out value="${audioFile.format}"/> · <fmt:formatNumber value="${audioFile.sizeBytes / 1024}" maxFractionDigits="1"/> KB · <span id="sm-duration">—</span></p>
                        </div>
                    </div>
                    <audio id="sm-player" controls preload="metadata" src="<c:url value='/sm/audio/play?id=${audioFile.id}'/>"></audio>
                    <figure class="sm-spectrum">
                        <canvas id="sm-spectrum" width="480" height="124" role="img" aria-label="上传音频的声谱示意"></canvas>
                        <figcaption id="sm-spectrum-source">播放时显示声谱，频率由下向上升高。</figcaption>
                    </figure>
                    <div class="sm-actions">
                        <button class="layui-btn sm-button sm-primary" id="sm-recognize" type="button">开始辨识</button>
                        <button class="layui-btn layui-btn-primary sm-button" id="sm-save-audio" type="button">保存为样本</button>
                    </div>
                    <p id="sm-audio-result" class="sm-feedback" role="status"></p>
                </section>
            </c:when>
            <c:otherwise>
                <section class="sm-panel sm-listen-empty" aria-labelledby="sm-listen-heading">
                    <h2 id="sm-listen-heading">试听与辨识</h2>
                    <div class="sm-empty">
                        <i class="layui-icon layui-icon-headset" aria-hidden="true"></i>
                        <p>上传音频后，可在这里播放并查看声谱。</p>
                    </div>
                </section>
            </c:otherwise>
        </c:choose>
    </div>
    <c:if test="${not empty audioFile}">
            <section id="sm-result-actions" class="sm-audio-layout" hidden>
                <form class="sm-panel sm-form-fields" id="sm-observe">
                    <h2>保存声音观察</h2>
                    <label>经度 <input type="number" name="longitude" min="-180" max="180" step="any" required></label>
                    <label>纬度 <input type="number" name="latitude" min="-90" max="90" step="any" required></label>
                    <label>生境 <input name="habitat" maxlength="200"></label>
                    <label>说明 <textarea name="notes" maxlength="500"></textarea></label>
                    <button class="layui-btn sm-button sm-primary" type="submit">提交观察</button>
                </form>
                <form class="sm-panel sm-form-fields" id="sm-ask">
                    <h2>请专家求证</h2>
                    <label>标题 <input name="title" maxlength="200" required></label>
                    <label>说明 <textarea name="content" maxlength="2000" required></textarea></label>
                    <button class="layui-btn sm-button sm-primary" type="submit">提交问题</button>
                </form>
            </section>
    </c:if>
</main>
<jsp:include page="../common/footer.jsp"/>
<script src="<c:url value='/static/js/module/sm-audio.js'/>"></script>
</body>
</html>
