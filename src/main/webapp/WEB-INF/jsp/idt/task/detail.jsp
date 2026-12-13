<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<%-- 识别任务详情：原图与标注、结果卡片、同一文件的其他识别记录。模块：idt　作者：M3　日期：2026-12-08 --%>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="识别任务详情"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="识图 / 任务详情"/></jsp:include>
<jsp:include page="nav.jsp"><jsp:param name="on" value="detail"/></jsp:include>

<div class="sz-idt-back">
    <button type="button" class="layui-btn layui-btn-sm layui-btn-primary" id="idtBack">
        <i class="layui-icon layui-icon-left"></i> 返回
    </button>
</div>

<div class="sz-idt-detail">
    <div class="sz-panel sz-idt-detail-left">
        <h3>原始图片</h3>
        <div class="sz-idt-stage" id="idtStage">
            <img id="idtImg" alt="识别任务的原始图片">
            <canvas id="idtCanvas"></canvas>
        </div>
        <div class="sz-idt-stage-missing" id="idtImgMissing" style="display:none">原始图片已不可用，识别结果仍然保留。</div>
    </div>
    <div class="sz-panel sz-idt-detail-right" id="idtResult"></div>
</div>

<div class="sz-panel sz-idt-history">
    <h3>同一张图片的其他识别记录</h3>
    <div id="idtHistory"><p class="sz-tip">加载中…</p></div>
</div>

<script src="${pageContext.request.contextPath}/static/js/module/idt-detail.js"></script>
<jsp:include page="../../common/footer.jsp"/>
