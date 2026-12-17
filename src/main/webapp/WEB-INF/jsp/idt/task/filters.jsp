<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<form class="sz-idt-filters" id="idtFilters" role="search">
    <label class="sz-idt-search"><i class="layui-icon layui-icon-search" aria-hidden="true"></i>
        <input type="search" id="idtKeyword" name="keyword" maxlength="50" placeholder="任务编号或物种名称" aria-label="任务编号或物种名称">
    </label>
    <c:if test="${param.manage eq 'true'}">
        <select name="submitterId" id="idtSubmitter" aria-label="提交人">
            <option value="">全部提交人</option>
            <c:forEach items="${idtSubmitters}" var="u">
                <option value="${u.submitterId}"><c:out value="${empty u.submitterName ? '未知用户' : u.submitterName}"/> · #${u.submitterId}</option>
            </c:forEach>
        </select>
    </c:if>
    <select name="taskType" id="idtTaskType" aria-label="识别类型">
        <option value="">全部类型</option>
        <option value="ANIMAL_IMAGE">动物识别</option>
        <option value="PLANT_IMAGE">植物识别</option>
        <option value="INDIVIDUAL_MATCH">个体比对</option>
        <option value="UAV_COUNT">无人机计数</option>
        <option value="AUDIO">声音识别</option>
    </select>
    <select name="status" id="idtStatus" aria-label="任务状态">
        <option value="">全部状态</option>
        <option value="PENDING">排队中</option>
        <option value="PROCESSING">识别中</option>
        <option value="SUCCESS">识别成功</option>
        <option value="FAILED">识别失败</option>
    </select>
    <div class="sz-idt-dates">
        <input id="idtDateFrom" name="dateFrom" placeholder="开始日期" aria-label="开始日期" autocomplete="off" readonly>
        <span>至</span>
        <input id="idtDateTo" name="dateTo" placeholder="结束日期" aria-label="结束日期" autocomplete="off" readonly>
    </div>
    <div class="sz-idt-search-actions">
        <button type="submit" class="layui-btn sz-btn-primary" id="idtSearch">查询</button>
        <button type="reset" class="sz-idt-plain" id="idtReset">重置</button>
    </div>
</form>
