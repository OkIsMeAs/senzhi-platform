<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="识别历史"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="识图 / 识别历史"/></jsp:include>
<jsp:include page="nav.jsp"><jsp:param name="on" value="history"/></jsp:include>

<section class="sz-idt-library" id="idtLibrary">
    <jsp:include page="filters.jsp"/>
    <div class="sz-idt-tools">
        <h2>我的识别记录 <small id="idtTotal" aria-live="polite"></small></h2>
        <div class="sz-idt-batch" id="idtBatch" hidden>
            <label><input id="idtAll" type="checkbox"> 本页全选</label>
            <button type="button" class="sz-idt-plain sz-idt-danger" id="idtBatchRemove" disabled>删除已选（<span id="idtSelected">0</span>）</button>
        </div>
        <button type="button" class="sz-idt-plain sz-idt-switch" id="idtPick" aria-pressed="false">批量管理</button>
    </div>
    <div id="idtGallery" class="sz-idt-gallery" aria-label="我的识别图片"></div>
    <div id="idtEmpty" class="sz-idt-placeholder" role="status">正在加载识别记录…</div>
    <div id="idtPager" class="sz-idt-pager"></div>
</section>
<script src="${pageContext.request.contextPath}/static/js/module/idt-list.js"></script>
<jsp:include page="../../common/footer.jsp"/>
