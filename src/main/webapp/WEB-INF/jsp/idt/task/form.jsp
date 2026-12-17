<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<%-- 识图工作台：选任务类型、上传图片、提交识别、查看结果。模块：idt　作者：M3　日期：2026-12-08 --%>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="识图"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="识图 / 识图工作台"/></jsp:include>
<jsp:include page="nav.jsp"><jsp:param name="on" value="form"/></jsp:include>

<div class="sz-idt-work">
    <div class="sz-panel sz-idt-left">
        <h3>选择识别方式</h3>
        <div class="sz-idt-types" id="idtTypes">
            <button type="button" class="sz-idt-type" data-type="ANIMAL_IMAGE">动物识别</button>
            <button type="button" class="sz-idt-type" data-type="PLANT_IMAGE">植物识别</button>
            <button type="button" class="sz-idt-type" data-type="INDIVIDUAL_MATCH">个体比对</button>
            <button type="button" class="sz-idt-type" data-type="UAV_COUNT">无人机计数</button>
        </div>
        <p class="sz-idt-hint" id="idtHint"></p>

        <div class="sz-idt-drop" id="idtDrop">
            <div class="sz-idt-drop-empty" id="idtDropEmpty">
                <i class="layui-icon layui-icon-upload-drag"></i>
                把图片拖到这里，或 <b>点击选择图片</b><br>
                <span class="sz-tip">支持 JPG、PNG，单张不超过 5MB</span>
            </div>
            <div class="sz-idt-stage" id="idtStage" style="display:none">
                <img id="idtImg" alt="待识别图片预览">
                <canvas id="idtCanvas"></canvas>
            </div>
        </div>
        <input type="file" class="sz-idt-file" id="idtFile" accept=".jpg,.jpeg,.png,image/jpeg,image/png">
        <p class="sz-idt-fileinfo" id="idtFileInfo"></p>

        <div class="sz-idt-ops">
            <button type="button" class="layui-btn layui-btn-primary" id="idtPick">选择图片</button>
            <button type="button" class="layui-btn sz-btn-primary" id="idtStart">开始识别</button>
            <span class="sz-tip">提交后将图片发送至 DeepSeek 识别</span>
        </div>
    </div>

    <div class="sz-panel sz-idt-right" id="idtResult" aria-live="polite"></div>
</div>

<script src="${pageContext.request.contextPath}/static/js/module/idt-workbench.js"></script>
<jsp:include page="../../common/footer.jsp"/>
