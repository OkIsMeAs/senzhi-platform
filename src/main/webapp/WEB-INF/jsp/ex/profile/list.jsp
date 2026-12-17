<%@ page pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="专家申请"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="专家体系 / 专家申请"/></jsp:include>

<c:set var="isAdmin" value="false"/>
<c:forEach var="role" items="${sessionScope.LOGIN_USER.roleCodes}">
    <c:if test="${role eq 'ROLE_ADMIN' or role eq 'ROLE_SUPER_ADMIN'}">
        <c:set var="isAdmin" value="true"/>
    </c:if>
</c:forEach>

<div class="sz-panel">
    <div class="sz-toolbar"><strong>我的专家资料</strong>
        <span id="myStatus" style="margin-left:12px"></span>
        <span style="margin-left:12px;color:var(--muted)">填写后提交，由管理员审核；通过后自动获得专家身份，可处理专家问题</span>
    </div>
    <form class="layui-form" id="myForm" style="max-width:720px">
        <input type="hidden" name="id" id="profileId">
        <div class="layui-form-item">
            <label class="layui-form-label">真实姓名</label>
            <div class="layui-input-block"><input name="realName" class="layui-input" placeholder="与证件一致"></div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">职称</label>
            <div class="layui-input-block"><input name="titleName" class="layui-input" placeholder="如：副教授 / 高级工程师"></div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">擅长领域</label>
            <div class="layui-input-block"><input name="expertise" class="layui-input"
                placeholder="如：鸟类辨识、兽类痕迹；分派问题时会参考这里"></div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">资质附件ID</label>
            <div class="layui-input-block"><input name="certFileId" class="layui-input"
                placeholder="先在「文件上传」里传资质扫描件，再把返回的编号填这里"></div>
        </div>
        <div class="layui-form-item layui-form-text">
            <label class="layui-form-label">个人简介</label>
            <div class="layui-input-block"><textarea name="intro" class="layui-textarea"
                style="height:120px" placeholder="研究经历、参与过的调查项目"></textarea></div>
        </div>
        <div class="layui-form-item">
            <div class="layui-input-block">
                <button type="button" class="layui-btn sz-btn-primary" id="btnSubmit">提交申请</button>
                <span id="auditOpinion" style="color:var(--danger);margin-left:10px"></span>
            </div>
        </div>
    </form>
</div>

<c:if test="${isAdmin}">
    <div class="sz-panel">
        <div class="sz-toolbar">
            <strong>专家申请审核</strong>
            <select id="statusSel" class="sz-input" style="margin-left:12px">
                <option value="PENDING">待审核</option>
                <option value="">全部</option>
                <option value="APPROVED">已通过</option>
                <option value="REJECTED">已驳回</option>
            </select>
            <input type="text" id="kw" placeholder="姓名或擅长领域" class="layui-input sz-input">
            <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        </div>
        <table id="profileTable" lay-filter="profileTable"></table>
    </div>
</c:if>

<script src="${pageContext.request.contextPath}/static/js/module/ex/ex.dict.js"></script>
<script>
    layui.use(['table', 'layer', 'form'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;
        var isAdmin = ${isAdmin ? 'true' : 'false'};

        /** 载入「我的资料」：没有资料时表单为空，状态显示「尚未提交」。 */
        sz.ajax({
            url: sz.ctx + '/ex/profile/mine', type: 'get',
            success: function (p) {
                if (!p) {
                    $('#myStatus').html(szEx.badge('尚未提交', '#43534e'));
                    return;
                }
                $('#profileId').val(p.id);
                $('input[name=realName]').val(p.realName || '');
                $('input[name=titleName]').val(p.titleName || '');
                $('input[name=expertise]').val(p.expertise || '');
                $('input[name=certFileId]').val(p.certFileId || '');
                $('textarea[name=intro]').val(p.intro || '');
                var color = p.status === 'APPROVED' ? '#246348'
                    : (p.status === 'REJECTED' ? '#963e38' : '#83501e');
                $('#myStatus').html(szEx.badge(szEx.profileStatusText(p.status), color));
                if (p.auditOpinion) {
                    $('#auditOpinion').text('审核意见：' + p.auditOpinion);
                }
                if (p.status === 'APPROVED') {
                    // 已通过的资料不允许再改，避免绕过审核改能力背书
                    $('#myForm').find('input,textarea').attr('readonly', true);
                    $('#btnSubmit').addClass('layui-btn-disabled').attr('disabled', true)
                        .text('已通过审核');
                }
            }
        });

        $('#btnSubmit').on('click', function () {
            var data = {};
            $('#myForm').serializeArray().forEach(function (it) { data[it.name] = it.value; });
            sz.ajax({
                url: sz.ctx + '/ex/profile/save', data: data,
                success: function () {
                    layer.msg('申请已提交，请等待审核');
                    setTimeout(function () { location.reload(); }, 800);
                }
            });
        });

        if (!isAdmin) {
            return;   // 普通用户到此为止，下面都是管理员的功能
        }

        table.render({
            elem: '#profileTable',
            url: sz.ctx + '/ex/profile/page',
            method: 'get',
            page: true,
            limit: 10,
            limits: [10, 20, 50],
            // layui 传 page/limit，后端认 pageNum/pageSize，必须映射
            request: {pageName: 'pageNum', limitName: 'pageSize'},
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            where: {status: 'PENDING'},
            text: {none: '没有待审核的申请'},
            parseData: function (res) {
                return {
                    code: res.code, msg: res.msg,
                    count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : []
                };
            },
            cols: [[
                {field: 'realName', title: '姓名', width: 100},
                {field: 'titleName', title: '职称', width: 120},
                {field: 'expertise', title: '擅长领域', minWidth: 200},
                {field: 'intro', title: '简介', minWidth: 220},
                {field: 'certFileId', title: '资质附件', width: 100, templet: function (d) {
                    return d.certFileId ? ('#' + d.certFileId) : '未上传';
                }},
                {field: 'status', title: '状态', width: 100, templet: function (d) {
                    var c = d.status === 'APPROVED' ? '#246348'
                        : (d.status === 'REJECTED' ? '#963e38' : '#83501e');
                    return szEx.badge(szEx.profileStatusText(d.status), c);
                }},
                {field: 'createTime', title: '提交时间', width: 150, templet: function (d) {
                    return szEx.time(d.createTime);
                }},
                {title: '操作', width: 170, templet: function (d) {
                    if (d.status !== 'PENDING') {
                        return '<span style="color:var(--muted)">已处理</span>';
                    }
                    return '<a class="layui-btn layui-btn-xs" lay-event="pass">通过</a>'
                        + '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="reject">驳回</a>';
                }}
            ]]
        });

        function reload() {
            table.reload('profileTable', {
                where: {status: $('#statusSel').val(), keyword: $('#kw').val(), pageNum: 1}
            });
        }
        $('#btnSearch').on('click', reload);

        function audit(id, status) {
            var doSend = function (opinion, index) {
                sz.ajax({
                    url: sz.ctx + '/ex/profile/audit',
                    data: {id: id, status: status, opinion: opinion},
                    success: function (data, res) {
                        layer.msg(res.msg || '已处理');
                        if (index) { layer.close(index); }
                        reload();
                    }
                });
            };
            if (status === 'APPROVED') {
                layer.confirm('通过后该账号立即获得专家角色，确认？', function (index) {
                    doSend('资料齐全，审核通过', index);
                });
            } else {
                // 驳回必须写理由，申请人要照着改
                layer.prompt({title: '驳回理由（申请人可见）', formType: 2, area: ['480px', '120px']},
                    function (value, index) {
                        doSend(value, index);
                    });
            }
        }

        table.on('tool(profileTable)', function (obj) {
            if (obj.event === 'pass') { audit(obj.data.id, 'APPROVED'); }
            if (obj.event === 'reject') { audit(obj.data.id, 'REJECTED'); }
        });
    });
</script>
<jsp:include page="../../common/footer.jsp"/>
