<%@ page pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="问题详情"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="专家体系 / 问题详情"/></jsp:include>

<div class="sz-panel" id="detailPanel">
    <div class="sz-toolbar">
        <button class="layui-btn layui-btn-sm layui-btn-primary" id="btnBack">返回列表</button>
        <span id="statusBadge"></span>
        <span id="actionBar" style="margin-left:auto"></span>
    </div>

    <h3 id="qTitle" style="margin:8px 0"></h3>
    <p class="sz-meta" id="qMeta"></p>
    <div id="qContent" style="white-space:pre-wrap;line-height:1.8;padding:12px 0;
         border-top:1px dashed var(--line);border-bottom:1px dashed var(--line)"></div>

    <h4 style="margin:18px 0 8px">答复时间线</h4>
    <div id="replyList"></div>
</div>

<script src="${pageContext.request.contextPath}/static/js/module/ex/ex.dict.js"></script>
<script>
    layui.use(['layer', 'form'], function () {
        var layer = layui.layer, $ = layui.jquery;

        var id = '${param.id}';
        var myId = '${sessionScope.LOGIN_USER.id}';
        var current = null;          // 当前详情数据，供各按钮回调复用
        var isAdmin = false;

        if (!id) {
            layer.msg('缺少问题编号');
            return;
        }

        /** 把「时间 + 谁」拼成一行灰色小字。 */
        function metaOf(q) {
            return '编号 ' + (q.questionNo || '-')
                + '　|　来源 ' + szEx.sourceText(q.sourceType)
                + '　|　物种 ' + (q.speciesName || '-')
                + '　|　提问人 ' + (q.askerName || '-')
                + '　|　受理专家 ' + (q.expertName || '未分派')
                + '　|　提交 ' + szEx.time(q.createTime);
        }

        /** 渲染动作按钮：后端 actions 数组是唯一依据，前端不再自己推断状态。 */
        function renderActions(data) {
            var actions = data.actions || [];
            var bar = $('#actionBar').empty();
            function add(text, cls, handler) {
                var btn = $('<button class="layui-btn layui-btn-sm ' + cls + '">' + text + '</button>');
                btn.on('click', handler);
                bar.append(btn).append('&nbsp;');
            }
            if (actions.indexOf('assign') >= 0) {
                add('分派专家', 'layui-btn-normal', assign);
            }
            if (actions.indexOf('accept') >= 0) {
                add('接单', 'layui-btn-normal', function () { accept(true); });
            }
            if (actions.indexOf('reject') >= 0) {
                add('拒绝接收', 'layui-btn-warm', function () { accept(false); });
            }
            if (actions.indexOf('reply') >= 0) {
                add('提交答复', '', function () { openReply('ANSWER'); });
            }
            if (actions.indexOf('requestSupplement') >= 0) {
                add('要求补充', 'layui-btn-warm', function () { openReply('SUPPLEMENT_REQUEST'); });
            }
            if (actions.indexOf('supplement') >= 0) {
                add('补充材料', 'layui-btn-normal', supplement);
            }
            if (actions.indexOf('close') >= 0) {
                add('关闭问题', 'layui-btn-danger', closeQuestion);
            }
        }

        /** 渲染时间线。正式答复用绿色左边框，要求补充用橙色，视觉上区分两类事件。 */
        function renderReplies(replies) {
            var box = $('#replyList').empty();
            if (!replies || !replies.length) {
                box.append('<p style="color:var(--muted)">还没有答复。</p>');
                return;
            }
            replies.forEach(function (r) {
                var isSupplement = r.replyType === 'SUPPLEMENT_REQUEST';
                var item = $('<div></div>').css({
                    borderLeft: '3px solid ' + (isSupplement ? 'var(--warning)' : 'var(--mint)'),
                    padding: '10px 14px', margin: '10px 0', background: 'var(--raised)'
                });
                item.append($('<div style="font-size:12px;color:var(--muted)"></div>')
                    .text((r.expertName || '专家') + '　'
                        + szEx.replyTypeText(r.replyType) + '　' + szEx.time(r.createTime)
                        + (r.isFinal === 1 ? '　[最终答复]' : '')));
                // .text() 而不是 .html()：答复内容是用户输入，必须当纯文本渲染
                item.append($('<div style="margin-top:6px;white-space:pre-wrap;line-height:1.8"></div>')
                    .text(r.content));
                if (r.speciesName) {
                    item.append($('<div style="font-size:12px;color:var(--mint)"></div>')
                        .text('结论物种：' + r.speciesName));
                }
                box.append(item);
            });
        }

        function load() {
            sz.ajax({
                url: sz.ctx + '/ex/question/data', type: 'get', data: {id: id},
                success: function (data) {
                    current = data;
                    var q = data.question;
                    $('#statusBadge')
                        .html(szEx.badge(szEx.statusText(q.status), szEx.statusColor(q.status)));
                    $('#qTitle').text(q.title);
                    $('#qMeta').text(metaOf(q));
                    $('#qContent').text(q.content || '');
                    renderReplies(data.replies);
                    renderActions(data);
                }
            });
        }

        // ---------- 各动作的对话框 ----------

        function assign() {
            sz.ajax({
                url: sz.ctx + '/ex/profile/page', type: 'get',
                data: {status: 'APPROVED', pageNum: 1, pageSize: 100},
                success: function (page) {
                    var options = '';
                    (page.list || []).forEach(function (p) {
                        options += '<option value="' + p.userId + '">' + p.realName
                            + '（' + (p.expertise || '未填擅长领域') + '）</option>';
                    });
                    if (!options) {
                        layer.msg('还没有审核通过的专家');
                        return;
                    }
                    layer.open({
                        type: 1, title: '分派专家', area: ['560px', '260px'],
                        content: '<div style="padding:20px"><select id="expertSel" class="layui-input">'
                            + options + '</select></div>',
                        btn: ['确认分派', '取消'],
                        yes: function (index) {
                            sz.ajax({
                                url: sz.ctx + '/ex/question/assign',
                                data: {id: id, expertId: $('#expertSel').val()},
                                success: function () {
                                    layer.msg('已分派');
                                    layer.close(index);
                                    load();
                                }
                            });
                        }
                    });
                }
            });
        }

        function accept(agree) {
            if (agree) {
                sz.ajax({
                    url: sz.ctx + '/ex/question/updateAcceptStatus', data: {id: id, accept: true},
                    success: function () { layer.msg('已接单'); load(); }
                });
                return;
            }
            // 拒绝必须填理由，所以用输入框而不是 confirm
            layer.prompt({title: '请填写拒绝理由（会记入处理记录）', formType: 2, area: ['480px', '120px']},
                function (value, index) {
                    sz.ajax({
                        url: sz.ctx + '/ex/question/updateAcceptStatus',
                        data: {id: id, accept: false, reason: value},
                        success: function () {
                            layer.msg('已拒绝，问题回到待分配池');
                            layer.close(index);
                            load();
                        }
                    });
                });
        }

        function openReply(type) {
            var isSupplement = type === 'SUPPLEMENT_REQUEST';
            layer.open({
                type: 1, title: isSupplement ? '要求补充材料' : '提交答复',
                area: ['620px', '400px'],
                content: '<div style="padding:16px"><textarea id="replyContent" class="layui-textarea" '
                    + 'style="height:260px" placeholder="'
                    + (isSupplement ? '写清希望提问人补充的角度或拍摄部位' : '给出结论与依据')
                    + '"></textarea></div>',
                btn: [isSupplement ? '发送要求' : '提交答复', '取消'],
                yes: function (index) {
                    sz.ajax({
                        url: sz.ctx + '/ex/reply/add',
                        data: {questionId: id, replyType: type, content: $('#replyContent').val()},
                        success: function () {
                            layer.msg(isSupplement ? '已通知补充' : '答复已提交');
                            layer.close(index);
                            load();
                        }
                    });
                }
            });
        }

        function supplement() {
            layer.prompt({title: '补充材料（会追加到问题描述末尾）', formType: 2, area: ['540px', '160px']},
                function (value, index) {
                    sz.ajax({
                        url: sz.ctx + '/ex/question/supplement', data: {id: id, content: value},
                        success: function () {
                            layer.msg('已提交补充材料');
                            layer.close(index);
                            load();
                        }
                    });
                });
        }

        function closeQuestion() {
            layer.confirm('关闭后不能再答复，确认关闭？', function (index) {
                sz.ajax({
                    url: sz.ctx + '/ex/question/updateStatus', data: {id: id, status: 'CLOSED'},
                    success: function () {
                        layer.msg('已关闭');
                        layer.close(index);
                        load();
                    }
                });
            });
        }

        $('#btnBack').on('click', function () {
            location.href = sz.ctx + '/ex/question';
        });

        load();
    });
</script>
<jsp:include page="../../common/footer.jsp"/>
