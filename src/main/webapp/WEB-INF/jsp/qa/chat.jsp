<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="智能问答"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="智能问答 / 我的咨询"/></jsp:include>

<div class="sz-panel">
    <div class="sz-chat">
        <div class="sz-chat-left">
            <button class="layui-btn layui-btn-fluid sz-btn-primary" id="btnNew" style="margin-bottom:10px">新建咨询</button>
            <div id="sessionList" class="sz-session-list"></div>
        </div>
        <div class="sz-chat-right">
            <div id="chatHead" class="sz-chat-head">请选择左侧会话，或新建一个咨询</div>
            <div id="chatBody" class="sz-chat-body"></div>
            <div class="sz-chat-foot">
                <textarea id="askText" class="layui-textarea" placeholder="描述你的问题，例如：这片林子里的鸟是什么？（Ctrl+Enter 发送）"></textarea>
                <div style="text-align:right;margin-top:8px">
                    <button class="layui-btn layui-btn-primary" id="btnClose">结束会话</button>
                    <button class="layui-btn sz-btn-primary" id="btnSend">发送</button>
                </div>
            </div>
        </div>
    </div>
</div>

<script>
    layui.use(['layer'], function () {
        var layer = layui.layer, $ = layui.jquery;
        var currentId = null;

        function esc(text) {
            return (text || '').replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
        }

        function loadSessions() {
            sz.ajax({url: sz.ctx + '/qa/session/page', type: 'get', data: {pageNum: 1, pageSize: 50},
                success: function (page) {
                    var list = (page && page.list) || [];
                    if (!list.length) {
                        $('#sessionList').html('<div style="color:var(--muted);padding:12px 0">还没有咨询记录</div>');
                        return;
                    }
                    var html = '';
                    list.forEach(function (s) {
                        html += '<div class="sz-session-item" data-id="' + s.id + '">'
                            + '<div class="t">' + esc(s.title) + '</div>'
                            + '<div class="m">' + (s.messageCount || 0) + ' 条 · '
                            + (s.status === 'CLOSED' ? '已结束' : '进行中') + '</div></div>';
                    });
                    $('#sessionList').html(html);
                    $('.sz-session-item').on('click', function () {
                        $('.sz-session-item').removeClass('active');
                        $(this).addClass('active');
                        openSession($(this).data('id'));
                    });
                }});
        }

        function openSession(id) {
            currentId = id;
            sz.ajax({url: sz.ctx + '/qa/session/detail', type: 'get', data: {id: id},
                success: function (s) {
                    $('#chatHead').text(s.title + '（' + (s.status === 'CLOSED' ? '已结束' : '进行中') + '）');
                }});
            sz.ajax({url: sz.ctx + '/qa/session/messages', type: 'get', data: {id: id},
                success: function (list) {
                    var html = '';
                    (list || []).forEach(function (m) {
                        var mine = m.msgType === 'USER';
                        html += '<div class="sz-msg ' + (mine ? 'mine' : 'ai') + '">'
                            + '<div class="bubble">' + esc(m.content).replace(/\n/g, '<br>')
                            + (mine ? '' : '<div class="tag">' + (m.answerMode === 'RULE' ? '规则匹配' : '模型生成')
                                + (m.modelName ? ' · ' + m.modelName : '') + '</div>')
                            + '</div></div>';
                        (m.references || []).forEach(function (r) {
                            html += '<div class="sz-ref">引用：' + esc(r.refName) + '（' + r.refType + '）</div>';
                        });
                    });
                    if (!html) { html = '<div style="color:var(--muted)">还没有消息，发出第一条提问吧</div>'; }
                    $('#chatBody').html(html);
                    $('#chatBody').scrollTop($('#chatBody')[0].scrollHeight);
                }});
        }

        $('#btnNew').on('click', function () {
            sz.ajax({url: sz.ctx + '/qa/session/save', success: function (id) {
                layer.msg('已新建咨询');
                loadSessions();
                openSession(id);
            }});
        });

        function send() {
            if (!currentId) { layer.msg('请先选择或新建会话'); return; }
            var text = $('#askText').val().trim();
            if (!text) { layer.msg('请输入提问内容'); return; }
            sz.ajax({url: sz.ctx + '/qa/session/submit', data: {id: currentId, content: text},
                success: function () {
                    $('#askText').val('');
                    openSession(currentId);
                    loadSessions();
                }});
        }

        $('#btnSend').on('click', send);
        $('#askText').on('keydown', function (e) {
            if (e.ctrlKey && e.keyCode === 13) { send(); }
        });

        $('#btnClose').on('click', function () {
            if (!currentId) { return; }
            layer.confirm('结束后不能再提问，确定？', function (index) {
                sz.ajax({url: sz.ctx + '/qa/session/close', data: {id: currentId},
                    success: function () { layer.msg('会话已结束'); layer.close(index); loadSessions(); }});
            });
        });

        loadSessions();
    });
</script>
<jsp:include page="../common/footer.jsp"/>
