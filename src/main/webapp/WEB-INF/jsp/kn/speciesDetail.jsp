<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="物种详情"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="物种图鉴 / 物种详情"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <a class="layui-btn layui-btn-primary" href="javascript:history.back();">返回</a>
        <button class="layui-btn sz-btn-primary" id="btnFavorite">收藏</button>
    </div>
    <div id="detailBox" style="padding:8px 4px"></div>
</div>

<div class="sz-panel">
    <div class="sz-toolbar"><span style="font-weight:600;color:#1b5e20">关联知识</span></div>
    <table id="relationTable" lay-filter="relationTable"></table>
</div>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;
        var id = new URLSearchParams(location.search).get('id');
        var favorited = false;

        sz.ajax({
            url: sz.ctx + '/kn/species/detail', type: 'get', data: {id: id},
            success: function (s) {
                var rows = [
                    ['编号', s.speciesNo], ['中文名', s.cnName], ['学名', s.latinName],
                    ['类别', s.category === 'ANIMAL' ? '动物' : '植物'], ['所属分类', s.taxonName || ''],
                    ['生境', s.habitat || ''], ['保护等级', s.protectionLevel || ''],
                    ['资料来源', s.source || ''], ['状态', s.auditStatus]
                ];
                var html = '<table class="layui-table" lay-even><tbody>';
                rows.forEach(function (r) {
                    html += '<tr><td style="width:140px;background:#fafafa">' + r[0] + '</td><td>' + (r[1] || '') + '</td></tr>';
                });
                html += '</tbody></table>';
                html += '<div style="margin-top:16px"><h4 style="color:#1b5e20;margin-bottom:8px">形态特征</h4>'
                    + '<div style="line-height:1.9;color:#424242">' + (s.morphology || '暂无') + '</div></div>';
                html += '<div style="margin-top:16px"><h4 style="color:#1b5e20;margin-bottom:8px">物种简介</h4>'
                    + '<div style="line-height:1.9;color:#424242">' + (s.intro || '暂无') + '</div></div>';
                $('#detailBox').html(html);
            }
        });

        table.render({
            elem: '#relationTable', url: sz.ctx + '/kn/knowledge/relation/page', page: true, limit: 10,
            where: {subjectType: 'SPECIES', subjectId: id},
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            parseData: function (res) {
                return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : []};
            },
            cols: [[
                {field: 'relationType', title: '关系', width: 120},
                {field: 'objectName', title: '客体', width: 220},
                {field: 'description', title: '说明'},
                {field: 'auditStatus', title: '状态', width: 100}
            ]]
        });

        $('#btnFavorite').on('click', function () {
            sz.ajax({url: sz.ctx + '/kn/favorite/change', data: {speciesId: id},
                success: function (flag) {
                    favorited = flag;
                    layer.msg(flag ? '已加入收藏' : '已取消收藏');
                    $('#btnFavorite').text(flag ? '取消收藏' : '收藏');
                }});
        });

        sz.ajax({url: sz.ctx + '/kn/favorite/list', type: 'get',
            success: function (list) {
                (list || []).forEach(function (f) {
                    if (String(f.speciesId) === String(id)) {
                        favorited = true;
                        $('#btnFavorite').text('取消收藏');
                    }
                });
            }});
    });
</script>
<jsp:include page="../common/footer.jsp"/>
