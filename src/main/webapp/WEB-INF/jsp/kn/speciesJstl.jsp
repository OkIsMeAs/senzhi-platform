<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="物种档案（JSTL 样例）"/></jsp:include>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/module/kn.css">
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="物种图鉴 / 物种档案（JSTL 服务端渲染样例）"/></jsp:include>

<%-- 课程知识点样例：JSP + JavaBean + JSTL 服务端渲染，数据由 Controller 放入 request，页面内不写脚本片段与异步请求 --%>
<div class="sz-panel">
    <form class="sz-toolbar" method="get" action="${pageContext.request.contextPath}/kn/species/jstl">
        <input type="text" name="keyword" value="<c:out value='${query.keyword}'/>"
               placeholder="中文名 / 学名 / 编号" class="layui-input sz-input">
        <select name="category" class="sz-input">
            <option value="">全部类别</option>
            <option value="ANIMAL" <c:if test="${query.category eq 'ANIMAL'}">selected</c:if>>动物</option>
            <option value="PLANT" <c:if test="${query.category eq 'PLANT'}">selected</c:if>>植物</option>
        </select>
        <select name="auditStatus" class="sz-input">
            <option value="">全部状态</option>
            <option value="DRAFT" <c:if test="${query.auditStatus eq 'DRAFT'}">selected</c:if>>草稿</option>
            <option value="PENDING" <c:if test="${query.auditStatus eq 'PENDING'}">selected</c:if>>待审</option>
            <option value="PUBLISHED" <c:if test="${query.auditStatus eq 'PUBLISHED'}">selected</c:if>>已发布</option>
            <option value="REJECTED" <c:if test="${query.auditStatus eq 'REJECTED'}">selected</c:if>>已驳回</option>
        </select>
        <button type="submit" class="layui-btn sz-btn-primary">查询</button>
        <a class="layui-btn layui-btn-primary" href="${pageContext.request.contextPath}/kn/species/jstl">重置</a>
        <a class="layui-btn layui-btn-normal" href="${pageContext.request.contextPath}/kn/species">切换到异步列表</a>
    </form>

    <table class="layui-table" lay-even>
        <thead>
        <tr>
            <th style="width:60px">序号</th>
            <th style="width:110px">编号</th>
            <th style="width:150px">中文名</th>
            <th style="width:190px">学名</th>
            <th style="width:70px">类别</th>
            <th style="width:120px">分类</th>
            <th>生境</th>
            <th style="width:90px">状态</th>
            <th style="width:150px">更新时间</th>
            <th style="width:90px">操作</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="s" items="${page.list}" varStatus="st">
            <tr>
                <td>${st.count}</td>
                <td><c:out value="${s.speciesNo}"/></td>
                <td><c:out value="${s.cnName}"/></td>
                <td><c:out value="${s.latinName}"/></td>
                <td>
                    <c:choose>
                        <c:when test="${s.category eq 'ANIMAL'}">动物</c:when>
                        <c:otherwise>植物</c:otherwise>
                    </c:choose>
                </td>
                <td><c:out value="${s.taxonName}" default="—"/></td>
                <td><c:out value="${s.habitat}" default="—"/></td>
                <td>
                    <c:choose>
                        <c:when test="${s.auditStatus eq 'DRAFT'}">草稿</c:when>
                        <c:when test="${s.auditStatus eq 'PENDING'}">待审</c:when>
                        <c:when test="${s.auditStatus eq 'PUBLISHED'}">已发布</c:when>
                        <c:when test="${s.auditStatus eq 'REJECTED'}">已驳回</c:when>
                        <c:otherwise><c:out value="${s.auditStatus}"/></c:otherwise>
                    </c:choose>
                </td>
                <td><fmt:formatDate value="${s.updateTime}" pattern="yyyy-MM-dd HH:mm"/></td>
                <td>
                    <a class="sz-link" style="margin-left:0"
                       href="${pageContext.request.contextPath}/kn/species/detailView?id=${s.id}">详情</a>
                </td>
            </tr>
        </c:forEach>
        <c:if test="${empty page.list}">
            <tr>
                <td colspan="10">
                    <div class="sz-kn-empty">
                        <i class="layui-icon layui-icon-face-cry"></i>
                        没有符合条件的物种档案
                        <div style="margin-top:10px">
                            <a href="${pageContext.request.contextPath}/kn/species">去物种档案新增</a>
                        </div>
                    </div>
                </td>
            </tr>
        </c:if>
        </tbody>
    </table>

    <div class="sz-toolbar" style="justify-content:flex-end">
        <span class="sz-tip">共 ${page.total} 条，第 ${page.pageNum} / ${page.pages} 页，每页 ${page.pageSize} 条</span>
        <c:if test="${page.pageNum > 1}">
            <c:url value="/kn/species/jstl" var="prevUrl">
                <c:param name="pageNum" value="${page.pageNum - 1}"/>
                <c:param name="keyword" value="${query.keyword}"/>
                <c:param name="category" value="${query.category}"/>
                <c:param name="auditStatus" value="${query.auditStatus}"/>
            </c:url>
            <a class="layui-btn layui-btn-primary layui-btn-sm" href="${prevUrl}">上一页</a>
        </c:if>
        <c:if test="${page.pageNum < page.pages}">
            <c:url value="/kn/species/jstl" var="nextUrl">
                <c:param name="pageNum" value="${page.pageNum + 1}"/>
                <c:param name="keyword" value="${query.keyword}"/>
                <c:param name="category" value="${query.category}"/>
                <c:param name="auditStatus" value="${query.auditStatus}"/>
            </c:url>
            <a class="layui-btn layui-btn-primary layui-btn-sm" href="${nextUrl}">下一页</a>
        </c:if>
    </div>
</div>
<jsp:include page="../common/footer.jsp"/>
