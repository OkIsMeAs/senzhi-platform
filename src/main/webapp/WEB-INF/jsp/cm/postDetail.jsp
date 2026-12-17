<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="帖子详情"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="社区交流 / 帖子详情"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <a class="layui-btn layui-btn-primary" href="javascript:history.back();">返回</a>
        <button class="layui-btn sz-btn-primary" id="btnLike">点赞</button>
        <button class="layui-btn layui-btn-danger" id="btnReport">举报</button>
    </div>
    <div id="postBox" style="padding:8px 4px"></div>
</div>

<div class="sz-panel">
    <div class="sz-toolbar"><span style="font-weight:600;color:var(--pine)">评论</span></div>
    <div id="commentList" style="padding:0 4px"></div>
    <div style="padding:12px 4px">
        <textarea id="commentText" class="layui-textarea" placeholder="写下你的看法"></textarea>
        <div style="text-align:right;margin-top:8px">
            <button class="layui-btn sz-btn-primary" id="btnComment">发表评论</button>
        </div>
    </div>
</div>

<script>
    layui.use(['layer'], function () {
        var layer = layui.layer, $ = layui.jquery;
        var id = new URLSearchParams(location.search).get('id');

        function esc(t) {
            return (t || '').replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
        }

        sz.ajax({url: sz.ctx + '/cm/post/detail', type: 'get', data: {id: id}, success: function (p) {
            var html = '<h2 style="color:var(--pine);margin-bottom:10px">' + esc(p.title) + '</h2>'
                + '<div style="color:var(--muted);font-size:13px;margin-bottom:16px">作者：' + esc(p.authorName)
                + '　浏览 ' + p.viewCount + '　赞 ' + p.likeCount + '　评论 ' + p.commentCount
                + (p.publishTime ? '　发布于 ' + p.publishTime : '') + '</div>'
                + '<div style="line-height:1.9;color:var(--copy);white-space:pre-wrap">' + esc(p.content) + '</div>';
            $('#postBox').html(html);
            $('#btnLike').text(p.liked === 1 ? '取消点赞' : '点赞');
        }});

        $('#btnLike').on('click', function () {
            sz.ajax({url: sz.ctx + '/cm/post/changeLike', data: {id: id}, success: function (flag) {
                layer.msg(flag ? '已点赞' : '已取消点赞');
                $('#btnLike').text(flag ? '取消点赞' : '点赞');
            }});
        });

        function loadComments() {
            sz.ajax({url: sz.ctx + '/cm/comment/list', type: 'get', data: {postId: id}, success: function (list) {
                var html = '';
                (list || []).forEach(function (c) {
                    html += '<div style="padding:10px 0;border-bottom:1px dashed var(--line)">'
                        + '<div style="color:var(--mint);font-size:13px">' + esc(c.userName)
                        + (c.parentId > 0 ? '　回复 #' + c.parentId : '')
                        + '　<span style="color:var(--muted)">' + (c.createTime || '') + '</span></div>'
                        + '<div style="margin-top:4px;color:var(--copy)">' + esc(c.content) + '</div></div>';
                });
                $('#commentList').html(html || '<div style="color:var(--muted)">还没有评论</div>');
            }});
        }
        loadComments();

        $('#btnComment').on('click', function () {
            var text = $('#commentText').val().trim();
            if (!text) { layer.msg('请输入评论内容'); return; }
            sz.ajax({url: sz.ctx + '/cm/comment/save', data: {postId: id, content: text}, success: function () {
                layer.msg('评论成功');
                $('#commentText').val('');
                loadComments();
            }});
        });

        $('#btnReport').on('click', function () {
            var html = '<form class="layui-form sz-dialog" id="reportForm" style="padding:16px 20px">'
                + '<div class="layui-form-item"><label class="layui-form-label">原因</label>'
                + '<div class="layui-input-block"><select name="reason">'
                + '<option>违规内容</option><option>攻击谩骂</option><option>广告垃圾</option><option>其他</option>'
                + '</select></div></div>'
                + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">补充说明</label>'
                + '<div class="layui-input-block"><textarea name="content" class="layui-textarea"></textarea></div></div>'
                + '</form>';
            layer.open({
                type: 1, title: '举报该帖子', area: ['560px', '360px'], content: html, btn: ['提交', '取消'],
                yes: function (index, layero) {
                    var data = {targetType: 'POST', targetId: id};
                    layero.find('#reportForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                    sz.ajax({url: sz.ctx + '/cm/report/submit', data: data, success: function () {
                        layer.msg('举报已提交，等待管理员处理'); layer.close(index);
                    }});
                }
            });
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
