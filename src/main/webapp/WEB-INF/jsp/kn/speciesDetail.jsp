<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="物种详情"/></jsp:include>
<link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/module/kn.css">
<script src="${pageContext.request.contextPath}/static/js/module/kn.js"></script>
<c:choose>
    <c:when test="${empty sessionScope.LOGIN_USER}">
        <div style="padding:16px">
            <div class="sz-topbar">
                <a href="${pageContext.request.contextPath}/home/index">平台首页</a>
                <a href="${pageContext.request.contextPath}/sys/auth/login">登录</a>
            </div>
    </c:when>
    <c:otherwise>
        <jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="物种图鉴 / 物种详情"/></jsp:include>
    </c:otherwise>
</c:choose>

<div class="sz-kn-layout">
    <div class="sz-kn-tree" id="taxonTree"></div>

    <div class="sz-kn-main">
        <div class="sz-panel">
            <div class="sz-toolbar">
                <button class="layui-btn layui-btn-primary sz-kn-tree-btn" id="btnTree">分类树</button>
                <a class="layui-btn layui-btn-primary" href="javascript:history.back();">返回</a>
                <button class="layui-btn sz-btn-primary" id="btnFavorite">收藏</button>
                <button class="layui-btn layui-btn-normal" id="btnSuggest" style="display:none">提交修改建议</button>
                <a class="layui-btn layui-btn-primary" id="linkGraph">关系图谱</a>
                <a class="layui-btn layui-btn-warm" id="linkIdentify">拍照识别</a>
                <a class="layui-btn layui-btn-normal" id="linkQa">智能问答</a>
                <a class="layui-btn layui-btn-normal" id="linkExpert">专家求证</a>
            </div>
            <div id="detailBox"></div>
        </div>

        <div class="sz-panel" style="margin-top:14px">
            <div class="sz-toolbar"><span style="font-weight:600;color:#1b5e20">关联知识</span></div>
            <table id="relationTable" lay-filter="relationTable"></table>
        </div>
    </div>
</div>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;
        // 公开入口只返回已发布的物种。通过 /kn 查看草稿还需要管理员或专家权限。
        var readBase = sz.ctx + '${knPublic ? "/home" : "/kn"}';
        // 物种主键来自地址栏，非正整数视为非法访问，直接给空态不再发请求
        var id = new URLSearchParams(location.search).get('id');
        // 审核状态、关系类型的枚举值到中文映射，用于详情表与关联知识表回显
        var statusText = {DRAFT: '草稿', PENDING: '待审', PUBLISHED: '已发布', REJECTED: '已驳回'};
        var relationText = {FOOD: '食物', HABITAT: '生境', CLASSIFY: '分类', ECOLOGY: '生态'};
        var loggedIn = ${not empty sessionScope.LOGIN_USER};
        if (!loggedIn) { $('#btnFavorite').text('登录后收藏'); }

        if (!/^[1-9][0-9]*$/.test(id || '')) {
            $('#detailBox').html(kn.empty('缺少物种编号，请从物种档案进入'));
            return;
        }

        // 识别、问答、专家求证入口带上物种主键，便于对应模块定位上下文
        $('#linkGraph').attr('href', sz.ctx + '/home/knowledge/graph?speciesId=' + id);
        $('#linkIdentify').attr('href', sz.ctx + '/idt/task?speciesId=' + id);
        $('#linkQa').attr('href', sz.ctx + '/qa/session?speciesId=' + id);
        $('#linkExpert').attr('href', sz.ctx + '/ex/question?speciesId=' + id);

        loadDetail();

        /** 拉取物种详情并按字段渲染：基础信息表 + 形态/简介 + 样板块，再补路径与关联知识。 */
        function loadDetail() {
            sz.ajax({
                url: readBase + '/species/detail', type: 'get', data: {id: id},
                success: function (s) {
                    var rows = [
                        ['编号', s.speciesNo], ['中文名', s.cnName], ['学名', s.latinName],
                        ['类别', s.category === 'ANIMAL' ? '动物' : '植物'],
                        ['所属分类', s.taxonName || '—'], ['生境', s.habitat || '—'],
                        ['保护等级', s.protectionLevel || '—'], ['资料来源', s.source || '—'],
                        ['状态', statusText[s.auditStatus] || s.auditStatus],
                        ['更新时间', kn.time(s.updateTime)]
                    ];
                    var html = '<div class="sz-kn-path" id="taxonPath">分类路径：加载中…</div>'
                        + '<div class="sz-kn-title">' + kn.esc(s.cnName) + '<em>' + kn.esc(s.latinName) + '</em></div>'
                        + '<table class="layui-table" lay-even style="margin-top:12px"><tbody>';
                    rows.forEach(function (r) {
                        html += '<tr><td style="width:140px;background:#fafafa">' + r[0] + '</td>'
                            + '<td>' + kn.esc(r[1]) + '</td></tr>';
                    });
                    html += '</tbody></table>'
                        + '<div class="sz-kn-section"><h4>形态特征</h4>'
                        + '<div class="sz-kn-text">' + kn.esc(s.morphology || '暂无') + '</div></div>'
                        + '<div class="sz-kn-section"><h4>物种简介</h4>'
                        + '<div class="sz-kn-text">' + kn.esc(s.intro || '暂无') + '</div></div>'
                        + '<div class="sz-kn-section"><h4>样本与观察</h4><div class="sz-cards">'
                        + '<div class="sz-card" id="imageSamples">图像样本 · 暂不可用</div>'
                        + '<div class="sz-card" id="audioSamples">音频样本 · 暂不可用</div>'
                        + '</div><div id="sampleList" aria-live="polite"></div>'
                        + '<div id="publicObservations" class="sz-tip">公开观察暂不可用</div></div>';
                    $('#detailBox').html(html);
                    kn.tree({el: '#taxonTree', selectedId: s.taxonId, readBase: readBase});
                    sz.ajax({url: sz.ctx + '/home/role', type: 'get', success: function (role) {
                        $('#btnSuggest').toggle(role.canManage && s.auditStatus === 'PUBLISHED');
                    }});
                    // 样本数和观察记录来自公开接口，查看草稿时跳过请求，保留“暂不可用”提示。
                    if (s.auditStatus === 'PUBLISHED') {
                        sz.ajax({url: sz.ctx + '/home/species/extras', type: 'get', data: {id: id},
                            success: function (extras) {
                                if (extras.sampleCounts) {
                                    $('#imageSamples').html(sampleLink('IMAGE', '图像样本', extras.sampleCounts.IMAGE));
                                    $('#audioSamples').html(sampleLink('AUDIO', '音频样本', extras.sampleCounts.AUDIO));
                                }
                                if (extras.observations) {
                                    renderObservations(extras.observations);
                                }
                            }
                        });
                    }

                    sz.ajax({
                        url: readBase + '/taxon/ancestors', type: 'get', data: {id: s.taxonId},
                        success: function (nodes) {
                            var path = nodes.map(function (node) { return node.taxonName; }).join(' / ');
                            $('#taxonPath').text('分类路径：' + path);
                        },
                        error: function () { $('#taxonPath').text('分类路径暂不可用'); }
                    });
                },
                error: function () {
                    $('#detailBox').html(kn.empty('该物种不存在或尚未发布'));
                }
            });
        }

        /** 渲染公开观察列表：每条记录跳观察详情，末尾再给一个按物种过滤的列表入口。 */
        function renderObservations(rows) {
            var box = $('#publicObservations').empty().append($('<h4>').text('公开观察'));
            if (!rows.length) {
                box.append($('<p>').text('暂无已审核的公开观察'));
                return;
            }
            rows.forEach(function (record) {
                $('<a>', {href: sz.ctx + '/home/observations/view?id=' + record.id})
                    .text(record.obsNo || '观察记录 ' + record.id)
                    .appendTo($('<p>').appendTo(box));
            });
            $('<a>', {href: sz.ctx + '/home/observations/view?speciesId=' + id})
                .text('查看公开观察列表').appendTo(box);
        }

        /** 样本卡片：未登录或无样本时只显示文字，有数据才渲染成可点击的按钮。 */
        function sampleLink(type, label, count) {
            var text = label + '（' + count + '）';
            if (!loggedIn || !count) {
                return text;
            }
            return '<button type="button" class="layui-btn layui-btn-primary kn-view-samples" data-type="'
                + type + '">' + text + '</button>';
        }

        $('#detailBox').on('click', '.kn-view-samples', function () {
            var type = $(this).attr('data-type');
            var title = type === 'IMAGE' ? '图像样本' : '音频样本';
            sz.ajax({
                url: sz.ctx + '/sm/sample/page', type: 'get',
                data: {speciesId: id, mediaType: type, pageSize: 100},
                success: function (page) {
                    var list = $('<ul>').css('padding', '8px 0');
                    page.list.forEach(function (sample) {
                        if (sample.auditStatus === 'APPROVED') {
                            $('<a>', {
                                href: sz.ctx + '/sm/sample/preview?id=' + encodeURIComponent(sample.id),
                                target: '_blank', rel: 'noopener'
                            }).text(sample.sampleNo || '查看样本').appendTo($('<li>').appendTo(list));
                        }
                    });
                    if (!list.children().length) {
                        list.append($('<li>').text('当前账号暂无可查看的已审核样本'));
                    }
                    if (page.pages > 1) {
                        $('<a>', {href: sz.ctx + '/sm/sample'}).text('前往样本中心')
                            .appendTo($('<li>').appendTo(list));
                    }
                    $('#sampleList').empty().append($('<h4>').text(title), list);
                }
            });
        });

        // 关联知识表：主体锁定当前物种，只展示已审核通过的关系
        table.render({
            elem: '#relationTable', url: readBase + '/knowledge/relation/page', page: true, limit: 10,
            request: {pageName: 'pageNum', limitName: 'pageSize'},
            where: {subjectType: 'SPECIES', subjectId: id, auditStatus: 'PUBLISHED'},
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            text: {none: '暂无关联知识'},
            parseData: function (res) {
                return {code: res.code, msg: res.msg, count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : []};
            },
            cols: [[
                {type: 'numbers', title: '序号', width: 60},
                {field: 'relationType', title: '关系', width: 100, templet: function (d) {
                    return relationText[d.relationType] || kn.esc(d.relationType);
                }},
                {field: 'objectName', title: '客体', width: 200, templet: function (d) {
                    return kn.esc(d.objectName);
                }},
                {field: 'description', title: '说明', minWidth: 200, templet: function (d) {
                    return kn.esc(d.description);
                }},
                {field: 'source', title: '来源', width: 160, templet: function (d) {
                    return kn.esc(d.source);
                }}
            ]]
        });

        $('#btnTree').on('click', function () {
            $('#taxonTree').toggleClass('open');
        });

        /** 收藏开关：未登录先跳登录页，请求期间禁用按钮防止重复提交。 */
        $('#btnFavorite').on('click', function () {
            if (!loggedIn) {
                location.href = sz.ctx + '/sys/auth/login';
                return;
            }
            var $btn = $(this);
            if ($btn.hasClass('layui-btn-disabled')) { return; }
            $btn.addClass('layui-btn-disabled');
            sz.ajax({
                url: sz.ctx + '/kn/favorite/change', data: {speciesId: id},
                success: function (favorited) {
                    $btn.removeClass('layui-btn-disabled');
                    $btn.text(favorited ? '取消收藏' : '收藏');
                    layer.msg(favorited ? '已加入收藏' : '已取消收藏');
                },
                error: function () { $btn.removeClass('layui-btn-disabled'); }
            });
        });

        // 已登录时回填收藏状态：当前物种在收藏列表里则按钮显示“取消收藏”
        if (loggedIn) {
            sz.ajax({
                url: sz.ctx + '/kn/favorite/list', type: 'get',
                success: function (list) {
                    if ((list || []).some(function (f) { return String(f.speciesId) === id; })) {
                        $('#btnFavorite').text('取消收藏');
                    }
                }
            });
        }

        // 修改建议入口：仅维护角色且物种已发布时可见，提交前校验字数不少于 10 字
        $('#btnSuggest').on('click', function () {
            var html = '<form class="layui-form sz-dialog" id="suggestForm" style="padding:16px 20px">'
                + '<div class="layui-form-item layui-form-text"><label class="layui-form-label">建议内容</label>'
                + '<div class="layui-input-block"><textarea name="suggestContent" class="layui-textarea"'
                + ' style="height:180px" placeholder="写明修改点与依据，不少于 10 字"></textarea></div></div>'
                + '</form>';
            layer.open({
                type: 1, title: '提交物种修改建议', area: ['600px', '380px'], content: html,
                btn: ['提交', '取消'],
                yes: function (index, layero) {
                    var data = {speciesId: id};
                    layero.find('#suggestForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                    if (!data.suggestContent || data.suggestContent.length < 10) {
                        layer.msg('建议内容不少于 10 字');
                        return;
                    }
                    sz.ajax({url: sz.ctx + '/kn/suggest/submit', data: data,
                        success: function () { layer.msg('建议已提交，等待审核'); layer.close(index); }});
                }
            });
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
