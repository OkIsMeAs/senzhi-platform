<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<%-- 识别历史（本人）与任务管理（管理员看全部）共用列表页。模块：idt　作者：M3　日期：2026-12-08 --%>
<c:set var="idtManage" value="${requestScope.idtManageMode eq true}"/>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="${idtManage ? '识别任务管理' : '识别历史'}"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="${idtManage ? '识图 / 任务管理' : '识图 / 识别历史'}"/></jsp:include>
<jsp:include page="nav.jsp"><jsp:param name="on" value="${idtManage ? 'manage' : 'history'}"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <input type="text" id="idtKeyword" maxlength="50" placeholder="任务编号或物种名称" class="layui-input sz-input">
        <select id="idtTaskType" class="sz-input">
            <option value="">全部类型</option>
            <option value="ANIMAL_IMAGE">动物识别</option>
            <option value="PLANT_IMAGE">植物识别</option>
            <option value="INDIVIDUAL_MATCH">个体比对</option>
            <option value="UAV_COUNT">无人机计数</option>
        </select>
        <select id="idtStatus" class="sz-input">
            <option value="">全部状态</option>
            <option value="PENDING">排队中</option>
            <option value="PROCESSING">识别中</option>
            <option value="SUCCESS">识别成功</option>
            <option value="FAILED">识别失败</option>
        </select>
        <select id="idtCallMode" class="sz-input">
            <option value="">全部调用模式</option>
            <option value="MOCK">模拟（MOCK）</option>
            <option value="REMOTE">远程（REMOTE）</option>
        </select>
        <input type="text" id="idtDateFrom" placeholder="提交日期起" class="layui-input sz-idt-date" autocomplete="off">
        <input type="text" id="idtDateTo" placeholder="提交日期止" class="layui-input sz-idt-date" autocomplete="off">
        <button type="button" class="layui-btn sz-btn-primary" id="idtSearch">查询</button>
        <button type="button" class="layui-btn layui-btn-primary" id="idtReset">重置</button>
    </div>

    <div class="sz-idt-bar">
        <button type="button" class="layui-btn layui-btn-sm layui-btn-danger layui-btn-disabled" id="idtBatchRemove" disabled>批量删除</button>
        <span>已选 <b id="idtSelected">0</b> 条</span>
        <span class="sz-tip">勾选只对当前页有效，翻页或重新查询后会清空；进行中的任务不能删除</span>
    </div>

    <table id="idtTable" lay-filter="idtTable"></table>
</div>

<script>window.SZ_IDT_MANAGE = ${idtManage ? 'true' : 'false'};</script>
<script src="${pageContext.request.contextPath}/static/js/module/idt-list.js"></script>
<jsp:include page="../../common/footer.jsp"/>
