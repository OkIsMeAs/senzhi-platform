<%@ page pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="专家问题"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="专家体系 / 专家问题"/></jsp:include>

<c:set var="isAdmin" value="false"/>
<c:set var="isExpert" value="false"/>
<c:forEach var="role" items="${sessionScope.LOGIN_USER.roleCodes}">
    <c:if test="${role eq 'ROLE_ADMIN' or role eq 'ROLE_SUPER_ADMIN'}">
        <c:set var="isAdmin" value="true"/>
    </c:if>
    <c:if test="${role eq 'ROLE_EXPERT'}">
        <c:set var="isExpert" value="true"/>
    </c:if>
</c:forEach>

<div class="sz-panel">
    <div class="sz-toolbar">
        <button class="layui-btn layui-btn-sm sz-scope sz-btn-primary" data-scope="mine">我的提问</button>
        <c:if test="${isExpert}">
            <button class="layui-btn layui-btn-sm layui-btn-primary sz-scope" data-scope="expert">专家工作台</button>
        </c:if>
        <c:if test="${isAdmin}">
            <button class="layui-btn layui-btn-sm layui-btn-primary sz-scope" data-scope="pool">待分配池</button>
            <button class="layui-btn layui-btn-sm layui-btn-primary sz-scope" data-scope="all">全部问题</button>
        </c:if>
    </div>

    <div class="sz-toolbar">
        <input type="text" id="kw" placeholder="问题标题或编号" class="layui-input sz-input">
        <select id="statusSel" class="sz-input">
            <option value="">全部状态</option>
            <option value="WAIT_ASSIGN">待分配</option>
            <option value="WAIT_ACCEPT">待接收</option>
            <option value="PROCESSING">处理中</option>
            <option value="WAIT_SUPPLEMENT">待补充</option>
            <option value="ANSWERED">已答复</option>
            <option value="CLOSED">已关闭</option>
        </select>
        <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        <button class="layui-btn layui-btn-normal" id="btnAsk">我要提问</button>
    </div>

    <table id="questionTable" lay-filter="questionTable"></table>
</div>

<script src="${pageContext.request.contextPath}/static/js/module/ex/ex.dict.js"></script>
<script>
    layui.use(['table', 'layer', 'form', 'upload'], function () {
        var table = layui.table, layer = layui.layer, form = layui.form;
        var upload = layui.upload, $ = layui.jquery;

        // 默认范围：专家进来先看自己的任务，其他人看自己的提问
        var scope = '${isExpert ? "expert" : "mine"}';
        var isAdmin = ${isAdmin ? 'true' : 'false'};
        var myId = '${sessionScope.LOGIN_USER.id}';

        // 默认范围按钮要与 scope 变量一致，否则会「高亮我的提问、却显示专家工作台」
        $('.sz-scope').removeClass('sz-btn-primary').addClass('layui-btn-primary');
        $('.sz-scope[data-scope="' + scope + '"]').removeClass('layui-btn-primary')
            .addClass('sz-btn-primary');

        // ---------- 范围切换：只改样式与 scope 变量，再重载表格 ----------
        $('.sz-scope').on('click', function () {
            $('.sz-scope').removeClass('sz-btn-primary').addClass('layui-btn-primary');
            $(this).removeClass('layui-btn-primary').addClass('sz-btn-primary');
            scope = $(this).data('scope');
            reload();
        });

        table.render({
            elem: '#questionTable',
            url: sz.ctx + '/ex/question/page',
            method: 'get',
            page: true,
            limit: 10,
            limits: [10, 20, 50],   // 7.3 节要求支持切换每页条数
            // layui 默认传 page/limit，后端 PageQuery 认的是 pageNum/pageSize，
            // 不映射就会出现「点第 2 页还是第 1 页数据」的假分页
            request: {pageName: 'pageNum', limitName: 'pageSize'},
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            where: {scope: scope},
            text: {none: '暂无问题。点右上角「我要提问」发起第一个问题'},
            parseData: function (res) {
                // 后端统一返回 {code,msg,data:{pageNum,pageSize,total,pages,list}}
                return {
                    code: res.code, msg: res.msg,
                    count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : []
                };
            },
            cols: [[
                {type: 'checkbox', width: 45},
                {field: 'questionNo', title: '编号', width: 150},
                {field: 'title', title: '问题标题', minWidth: 220},
                {field: 'sourceType', title: '来源', width: 100, templet: function (d) {
                    return szEx.sourceText(d.sourceType);
                }},
                {field: 'status', title: '状态', width: 110, templet: function (d) {
                    return szEx.badge(szEx.statusText(d.status), szEx.statusColor(d.status));
                }},
                {field: 'askerName', title: '提问人', width: 110},
                {field: 'expertName', title: '受理专家', width: 110, templet: function (d) {
                    return d.expertName || '未分派';
                }},
                {field: 'speciesName', title: '涉及物种', width: 130},
                {field: 'replyCount', title: '答复', width: 70},
                {field: 'createTime', title: '提交时间', width: 150, templet: function (d) {
                    return szEx.time(d.createTime);
                }},
                {title: '操作', width: 210, fixed: 'right', templet: function (d) {
                    var html = '<a class="layui-btn layui-btn-xs" lay-event="detail">详情</a>';
                    if (isAdmin && d.status === 'WAIT_ASSIGN') {
                        html += '<a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="assign">分派</a>';
                    }
                    if (d.canHandle && d.status === 'WAIT_ACCEPT') {
                        html += '<a class="layui-btn layui-btn-xs layui-btn-normal" lay-event="accept">接单</a>';
                    }
                    if (d.canHandle && d.status === 'PROCESSING') {
                        html += '<a class="layui-btn layui-btn-xs layui-btn-warm" lay-event="reply">答复</a>';
                    }
                    // 关闭只允许提问人或管理员，其他人的行不显示这个按钮（服务端仍会兜底校验）
                    if (d.status !== 'CLOSED' && (isAdmin || String(d.askerId) === myId)) {
                        html += '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="close">关闭</a>';
                    }
                    return html;
                }}
            ]]
        });

        function reload() {
            table.reload('questionTable', {
                where: {
                    scope: scope,
                    keyword: $('#kw').val(),
                    status: $('#statusSel').val(),
                    pageNum: 1
                }
            });
        }

        $('#btnSearch').on('click', reload);

        // ---------- 我要提问 ----------
        $('#btnAsk').on('click', function () {
            var html = '<form class="layui-form sz-dialog" id="askForm">'
                + '<div class="layui-form-item"><label class="layui-form-label">标题</label>'
                + '<div class="layui-input-block"><input name="title" class="layui-input" '
                + 'placeholder="一句话说明要问什么，最多 200 字"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">涉及物种ID</label>'
                + '<div class="layui-input-block"><input name="speciesId" class="layui-input" '
                + 'placeholder="可留空；由 M2 物种模块提供编号"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">是否公开</label>'
                + '<div class="layui-input-block"><select name="isPublic">'
                + '<option value="0">不公开（仅我与专家可见）</option>'
                + '<option value="1">公开（答复后进入公开问答）</option>'
                + '</select></div></div>'
                + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">问题描述</label>'
                + '<div class="layui-input-block"><textarea name="content" class="layui-textarea" '
                + 'style="height:130px" placeholder="描述观察到的现象、时间地点与你已排除了哪些可能"></textarea>'
                + '</div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">附件</label>'
                + '<div class="layui-input-block">'
                + '<button type="button" class="layui-btn layui-btn-primary layui-btn-sm" id="askPickFile">'
                + '<i class="layui-icon layui-icon-upload"></i> 选择文件</button>'
                + '<input type="hidden" name="fileIds" id="askFileIds">'
                + '<div id="askFileList" style="margin-top:6px;font-size:12px;line-height:1.9;"></div>'
                + '</div></div></form>';
            layer.open({
                type: 1, title: '我要提问', area: ['640px', '580px'], content: html,
                btn: ['提交', '取消'],
                success: function (layero) {
                    // 原生 select 被 layui 隐藏，必须 render 才画得出下拉框
                    form.render('select');
                    // 附件走全系统唯一上传入口 /file/upload（M1 提供）
                    upload.render({
                        elem: layero.find('#askPickFile'),
                        url: sz.ctx + '/file/upload',
                        field: 'file',
                        multiple: true,
                        accept: 'file',
                        done: function (res) {
                            if (!res || res.code !== 0 || !res.data) {
                                layer.msg((res && res.msg) ? res.msg : '上传失败', {icon: 2});
                                return;
                            }
                            var fid = res.data.id;
                            var name = res.data.originName || ('文件' + fid);
                            var $ids = layero.find('#askFileIds');
                            var cur = $ids.val();
                            $ids.val(cur ? cur + ',' + fid : String(fid));
                            layero.find('#askFileList').append(
                                '<div class="sz-file-tag" data-id="' + fid + '">· ' + name
                                + ' <a href="javascript:void(0);" class="sz-file-del">移除</a></div>');
                        },
                        error: function () {
                            layer.msg('上传失败，请重试', {icon: 2});
                        }
                    });
                    layero.on('click', '.sz-file-del', function () {
                        var fid = String($(this).closest('.sz-file-tag').data('id'));
                        $(this).closest('.sz-file-tag').remove();
                        var $ids = layero.find('#askFileIds');
                        var arr = ($ids.val() || '').split(',').filter(function (x) {
                            return x !== '' && x !== fid;
                        });
                        $ids.val(arr.join(','));
                    });
                },
                yes: function (index, layero) {
                    var data = {sourceType: 'COMMON'};
                    layero.find('#askForm').serializeArray().forEach(function (it) {
                        data[it.name] = it.value;
                    });
                    sz.ajax({
                        url: sz.ctx + '/ex/question/save', data: data,
                        success: function () {
                            layer.msg('已提交，等待管理员分派专家');
                            layer.close(index);
                            reload();
                        }
                    });
                }
            });
        });

        // ---------- 分派：专家下拉从「已通过的专家资料」里取 ----------
        function openAssign(row) {
            sz.ajax({
                url: sz.ctx + '/ex/profile/page', type: 'get',
                data: {status: 'APPROVED', pageNum: 1, pageSize: 100},
                success: function (page) {
                    var options = '';
                    (page.list || []).forEach(function (p) {
                        options += '<option value="' + p.userId + '">'
                            + p.realName + '（' + (p.expertise || '未填擅长领域') + '）</option>';
                    });
                    if (!options) {
                        layer.msg('还没有审核通过的专家，请先在「专家认证」里通过申请');
                        return;
                    }
                    var html = '<form class="layui-form sz-dialog" id="assignForm">'
                        + '<div class="layui-form-item"><label class="layui-form-label">问题</label>'
                        + '<div class="layui-input-block"><input class="layui-input" value="'
                        + row.title + '" readonly></div></div>'
                        + '<div class="layui-form-item"><label class="layui-form-label">受理专家</label>'
                        + '<div class="layui-input-block"><select name="expertId">'
                        + options + '</select></div></div></form>';
                    layer.open({
                        type: 1, title: '分派专家', area: ['560px', '300px'], content: html,
                        btn: ['确认分派', '取消'],
                        success: function () {
                            // 原生 select 被 layui 样式隐藏，不 render 就是一片空白
                            form.render('select');
                        },
                        yes: function (index, layero) {
                            sz.ajax({
                                url: sz.ctx + '/ex/question/assign',
                                data: {id: row.id, expertId: layero.find('select[name=expertId]').val()},
                                success: function () {
                                    layer.msg('已分派');
                                    layer.close(index);
                                    reload();
                                }
                            });
                        }
                    });
                }
            });
        }

        // ---------- 答复对话框：正式答复 / 要求补充 共用 ----------
        function openReply(row, type) {
            var isSupplement = type === 'SUPPLEMENT_REQUEST';
            var html = '<form class="layui-form sz-dialog" id="replyForm">'
                + '<div class="layui-form-item"><label class="layui-form-label">问题</label>'
                + '<div class="layui-input-block"><input class="layui-input" value="' + row.title
                + '" readonly></div></div>'
                + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">'
                + (isSupplement ? '需要补充什么' : '答复内容') + '</label>'
                + '<div class="layui-input-block"><textarea name="content" class="layui-textarea" '
                + 'style="height:170px" placeholder="'
                + (isSupplement ? '写清希望提问人补充的角度、拍摄部位或时间' : '给出结论与依据，必要时注明鉴定特征')
                + '"></textarea></div></div></form>';
            layer.open({
                type: 1, title: isSupplement ? '要求补充材料' : '提交答复',
                area: ['620px', '440px'], content: html,
                btn: [isSupplement ? '发送要求' : '提交答复', '取消'],
                yes: function (index, layero) {
                    sz.ajax({
                        url: sz.ctx + '/ex/reply/add',
                        data: {
                            questionId: row.id,
                            replyType: type,
                            content: layero.find('textarea[name=content]').val()
                        },
                        success: function () {
                            layer.msg(isSupplement ? '已通知提问人补充' : '答复已提交');
                            layer.close(index);
                            reload();
                        }
                    });
                }
            });
        }

        // ---------- 行内动作 ----------
        table.on('tool(questionTable)', function (obj) {
            var row = obj.data;
            if (obj.event === 'detail') {
                // 详情页用整页跳转而不是弹窗：答复时间线可能很长，弹窗装不下
                location.href = sz.ctx + '/ex/question/detail?id=' + row.id;
                return;
            }
            if (obj.event === 'assign') {
                openAssign(row);
                return;
            }
            if (obj.event === 'accept') {
                layer.confirm('确认接收该问题？接收后需尽快答复', function (index) {
                    sz.ajax({
                        url: sz.ctx + '/ex/question/updateAcceptStatus',
                        data: {id: row.id, accept: true},
                        success: function () {
                            layer.msg('已接单');
                            layer.close(index);
                            reload();
                        }
                    });
                });
                return;
            }
            if (obj.event === 'reply') {
                openReply(row, 'ANSWER');
                return;
            }
            if (obj.event === 'close') {
                layer.confirm('关闭后不能再答复，确认关闭？', function (index) {
                    sz.ajax({
                        url: sz.ctx + '/ex/question/updateStatus',
                        data: {id: row.id, status: 'CLOSED'},
                        success: function () {
                            layer.msg('已关闭');
                            layer.close(index);
                            reload();
                        }
                    });
                });
            }
        });
    });
</script>
<jsp:include page="../../common/footer.jsp"/>
