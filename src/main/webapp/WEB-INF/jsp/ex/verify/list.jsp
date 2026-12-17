<%@ page pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="专家复核"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="专家体系 / 专家复核"/></jsp:include>

<c:set var="isExpert" value="false"/>
<c:set var="isAdmin" value="false"/>
<c:forEach var="role" items="${sessionScope.LOGIN_USER.roleCodes}">
    <c:if test="${role eq 'ROLE_EXPERT'}"><c:set var="isExpert" value="true"/></c:if>
    <c:if test="${role eq 'ROLE_ADMIN' or role eq 'ROLE_SUPER_ADMIN'}">
        <c:set var="isAdmin" value="true"/>
    </c:if>
</c:forEach>

<c:choose>
    <c:when test="${isExpert or isAdmin}">

        <div class="sz-panel">
            <div class="sz-toolbar"><strong>提交复核结论</strong></div>
            <form class="layui-form" id="verifyForm" style="max-width:760px">
                <div class="layui-form-item">
                    <label class="layui-form-label">对象类型</label>
                    <div class="layui-input-block">
                        <select name="targetType" id="targetType">
                            <option value="OBSERVATION">观察记录（M9）</option>
                            <option value="IDENTIFY">识图结果（M3）</option>
                        </select>
                    </div>
                </div>
                <div class="layui-form-item">
                    <label class="layui-form-label">对象ID</label>
                    <div class="layui-input-block">
                        <input name="targetId" class="layui-input" placeholder="被复核记录的主键">
                    </div>
                </div>
                <div class="layui-form-item">
                    <label class="layui-form-label">复核前状态</label>
                    <div class="layui-input-block">
                        <input name="beforeStatus" class="layui-input"
                               placeholder="从被复核模块带过来，如 PENDING_VERIFY">
                    </div>
                </div>
                <div class="layui-form-item">
                    <label class="layui-form-label">复核结论</label>
                    <div class="layui-input-block">
                        <select name="verifyResult" id="verifyResult">
                            <option value="CONFIRM">确认原结论</option>
                            <option value="CORRECT">更正为其他物种</option>
                            <option value="UNCERTAIN">存疑，无法判定</option>
                        </select>
                    </div>
                </div>
                <div class="layui-form-item" id="speciesItem">
                    <label class="layui-form-label">更正后物种ID</label>
                    <div class="layui-input-block">
                        <input name="verifySpeciesId" class="layui-input"
                               placeholder="仅「更正」时必填；物种清单由 M2 提供">
                    </div>
                </div>
                <div class="layui-form-item">
                    <label class="layui-form-label">原始结果快照</label>
                    <div class="layui-input-block">
                        <textarea name="originSnapshot" class="layui-textarea" style="height:90px"
                                  placeholder="可选。把被复核记录的原始 JSON 原样粘贴进来存证，留空则由后端生成最小快照"></textarea>
                    </div>
                </div>
                <div class="layui-form-item layui-form-text">
                    <label class="layui-form-label">复核意见</label>
                    <div class="layui-input-block">
                        <textarea name="verifyOpinion" class="layui-textarea" style="height:110px"
                                  placeholder="说明判断依据：鉴定特征、参照标本、与原始结论的差异"></textarea>
                    </div>
                </div>
                <div class="layui-form-item">
                    <div class="layui-input-block">
                        <button type="button" class="layui-btn sz-btn-primary" id="btnSubmit">提交复核</button>
                    </div>
                </div>
            </form>
        </div>

        <div class="sz-panel">
            <div class="sz-toolbar">
                <strong>复核记录</strong>
                <select id="typeSel" class="sz-input" style="margin-left:12px">
                    <option value="">全部类型</option>
                    <option value="IDENTIFY">识图结果</option>
                    <option value="OBSERVATION">观察记录</option>
                </select>
                <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
            </div>
            <table id="verifyTable" lay-filter="verifyTable"></table>
        </div>

        <script src="${pageContext.request.contextPath}/static/js/module/ex/ex.dict.js"></script>
        <script>
            layui.use(['table', 'layer', 'form'], function () {
                var table = layui.table, layer = layui.layer, $ = layui.jquery;

                // 「更正」才需要物种，其余两项把输入框藏起来，减少误填
                $('#verifyResult').on('change', function () {
                    $('#speciesItem').toggle($(this).val() === 'CORRECT');
                }).trigger('change');

                $('#btnSubmit').on('click', function () {
                    var data = {};
                    $('#verifyForm').serializeArray().forEach(function (it) {
                        data[it.name] = it.value;
                    });
                    sz.ajax({
                        url: sz.ctx + '/ex/verify/save', data: data,
                        success: function () {
                            layer.msg('复核结论已记录');
                            table.reload('verifyTable', {where: {pageNum: 1}});
                        }
                    });
                });

                table.render({
                    elem: '#verifyTable',
                    url: sz.ctx + '/ex/verify/page',
                    method: 'get',
                    page: true,
                    limit: 10,
                    limits: [10, 20, 50],
            // layui 传 page/limit，后端认 pageNum/pageSize，必须映射
            request: {pageName: 'pageNum', limitName: 'pageSize'},
                    headers: {'X-Requested-With': 'XMLHttpRequest'},
                    where: {},
                    text: {none: '还没有复核记录'},
                    parseData: function (res) {
                        return {
                            code: res.code, msg: res.msg,
                            count: res.data ? res.data.total : 0,
                            data: res.data ? res.data.list : []
                        };
                    },
                    cols: [[
                        {field: 'id', title: '流水号', width: 90},
                        {field: 'targetType', title: '对象类型', width: 110, templet: function (d) {
                            return szEx.targetTypeText(d.targetType);
                        }},
                        {field: 'targetId', title: '对象ID', width: 90},
                        {field: 'beforeStatus', title: '复核前', width: 130},
                        {field: 'afterStatus', title: '复核后', width: 130},
                        {field: 'verifyResult', title: '结论', width: 90, templet: function (d) {
                            return szEx.verifyResultText(d.verifyResult);
                        }},
                        {field: 'verifyOpinion', title: '复核意见', minWidth: 240},
                        {field: 'verifyTime', title: '复核时间', width: 150, templet: function (d) {
                            return szEx.time(d.verifyTime);
                        }}
                    ]]
                });

                $('#btnSearch').on('click', function () {
                    table.reload('verifyTable', {where: {targetType: $('#typeSel').val(), pageNum: 1}});
                });
            });
        </script>

    </c:when>
    <c:otherwise>
        <div class="sz-panel">
            <p style="padding:20px;color:var(--muted)">专家复核仅对认证专家与管理员开放。</p>
        </div>
    </c:otherwise>
</c:choose>

<jsp:include page="../../common/footer.jsp"/>
