<%@ page pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="公开问答"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="智能问答 / 公开问答"/></jsp:include>

<%-- 公开问答：游客可读。数据只来自已公开(is_public=1)且已答复/已关闭的问题，页面不提供任何写操作 --%>
<div class="sz-panel">
    <div class="sz-toolbar">
        <span style="line-height:38px;color:var(--muted);font-size:13px">已公开的专家问答，无需登录即可阅读；提问与追问需先登录。</span>
        <button class="layui-btn layui-btn-normal" id="btnAsk" style="float:right">我要提问</button>
    </div>
    <div id="qaList" style="padding:8px 2px 4px"></div>
</div>

<script>
    layui.use(['layer'], function () {
        var layer = layui.layer, $ = layui.jquery;
        var loggedIn = ${not empty sessionScope.LOGIN_USER};

        function fmt(t) {
            if (!t) { return ''; }
            if (typeof t === 'number') { return new Date(t).toLocaleString(); }
            return String(t).replace('T', ' ').substring(0, 19);
        }
        function esc(s) {
            return $('<div>').text(s == null ? '' : s).html();
        }

        function render(list) {
            if (!list || !list.length) {
                $('#qaList').html('<div style="padding:48px;text-align:center;color:var(--muted)">暂无公开问答</div>');
                return;
            }
            var html = '<div style="display:grid;grid-template-columns:repeat(auto-fill,minmax(330px,1fr));gap:14px">';
            for (var i = 0; i < list.length; i++) {
                var q = list[i];
                html += '<div class="qa-card" data-id="' + q.id + '" style="background:var(--raised);border:1px solid var(--line);border-radius:8px;padding:14px 16px;cursor:pointer">'
                    + '<div style="font-weight:600;color:var(--pine);margin-bottom:6px">' + esc(q.title || '（无标题）') + '</div>'
                    + '<div style="color:var(--muted);font-size:13px;line-height:1.7;height:44px;overflow:hidden">' + esc(q.content || '点击查看全文与专家答复') + '</div>'
                    + '<div style="margin-top:10px;color:var(--muted);font-size:12px">' + esc(q.askerName || '匿名') + ' → '
                    + esc(q.expertName || '待指派') + '　' + fmt(q.createTime) + '　答复 ' + (q.replyCount || 0) + '</div>'
                    + '</div>';
            }
            html += '</div>';
            $('#qaList').html(html);
        }

        function openDetail(id) {
            sz.ajax({url: sz.ctx + '/ex/question/public/detail', type: 'get', data: {id: id}, success: function (d) {
                var q = d.question || {};
                var h = '<div style="padding:18px 22px;line-height:1.8">';
                h += '<h2 style="font-size:18px;color:var(--pine);margin-bottom:8px">' + esc(q.title || '') + '</h2>';
                h += '<div style="color:var(--muted);font-size:12px;margin-bottom:12px">提问人：' + esc(q.askerName || '匿名')
                    + '　专家：' + esc(q.expertName || '') + '　' + fmt(q.createTime) + '</div>';
                h += '<div style="background:var(--raised);border-left:3px solid var(--mint);padding:10px 12px;white-space:pre-wrap">'
                    + esc(q.content || '') + '</div>';
                var rs = d.replies || [];
                if (!rs.length) {
                    h += '<p style="color:var(--muted);margin-top:14px">暂无答复</p>';
                }
                for (var i = 0; i < rs.length; i++) {
                    var r = rs[i];
                    h += '<div style="margin-top:14px;border-top:1px dashed var(--line);padding-top:10px">'
                        + '<div style="color:var(--mint);font-weight:600;margin-bottom:4px">' + esc(r.expertName || '专家')
                        + '<span style="color:var(--muted);font-weight:400;font-size:12px;margin-left:8px">' + fmt(r.createTime) + '</span></div>'
                        + '<div style="white-space:pre-wrap">' + esc(r.content || '') + '</div></div>';
                }
                h += '</div>';
                layer.open({type: 1, title: '公开问答详情', area: ['720px', '70%'], content: h});
            }});
        }

        $('#qaList').on('click', '.qa-card', function () {
            openDetail($(this).data('id'));
        });

        $('#btnAsk').on('click', function () {
            location.href = sz.ctx + (loggedIn ? '/ex/question' : '/sys/auth/login');
        });

        sz.ajax({url: sz.ctx + '/ex/question/public', type: 'get', data: {limit: 50}, silent: true,
            success: render, error: function () { render([]); }});
    });
</script>
<jsp:include page="../../common/footer.jsp"/>