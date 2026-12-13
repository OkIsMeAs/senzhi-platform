/**
 * 森知移动端 kn 模块脚本：顶栏、底部导航、卡片渲染、分类树（目录页与抽屉共用）、加载更多。
 * 模块：kn　作者：M2　日期：2026-12-09
 * 依赖 M1 的 sz.ajax（static/js/sz.core.js）与 layui，请求一律走 sz.ajax。
 */
var km = (function () {

    var rankText = {KINGDOM: '界', PHYLUM: '门', CLASS: '纲', ORDER: '目', FAMILY: '科', GENUS: '属', SPECIES: '种'};
    var categoryText = {ANIMAL: '动物', PLANT: '植物'};
    var relationText = {FOOD: '食物', HABITAT: '生境', CLASSIFY: '分类', ECOLOGY: '生态'};
    var nodeTypeText = {SPECIES: '物种', TAXON: '分类', ENTITY: '知识实体', OBSERVATION: '观察记录'};
    var nodeColor = {SPECIES: '#2E7D32', TAXON: '#8bc34a', ENTITY: '#00838f', OBSERVATION: '#ef6c00'};

    var NAV = [
        {key: 'home', text: '首页', icon: 'layui-icon-home', url: '/mobile/kn/index.html'},
        {key: 'idt', text: '识别', icon: 'layui-icon-camera', url: '/mobile/idt/index.html'},
        {key: 'cm', text: '社区', icon: 'layui-icon-group', url: '/mobile/cm/index.html'},
        {key: 'mine', text: '收藏', icon: 'layui-icon-star', url: '/mobile/kn/favorite.html'}
    ];

    /** 转义后拼进 HTML，避免物种名、简介里的尖括号破坏结构。 */
    function esc(value) {
        return String(value === null || value === undefined ? '' : value).replace(/[&<>"']/g, function (c) {
            return {'&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'}[c];
        });
    }

    function box(target) {
        return typeof target === 'string' ? document.querySelector(target) : target;
    }

    function params() {
        var result = {};
        new URLSearchParams(location.search).forEach(function (value, key) {
            result[key] = value;
        });
        return result;
    }

    function param(key) {
        return params()[key] || '';
    }

    /** 把筛选条件写回地址栏，返回后仍可还原；空值表示删除该条件。 */
    function syncParams(values) {
        var query = new URLSearchParams(location.search);
        Object.keys(values).forEach(function (key) {
            var value = values[key];
            if (value === '' || value === null || value === undefined) {
                query.delete(key);
            } else {
                query.set(key, value);
            }
        });
        var search = query.toString();
        history.replaceState(null, '', location.pathname + (search ? '?' + search : ''));
    }

    function time(value) {
        return value ? String(value) : '—';
    }

    /** 移动端只展示到分钟，秒数无信息量。 */
    function shortTime(value) {
        return value ? String(value).slice(0, 16) : '—';
    }

    function empty(text, linkHtml) {
        return '<div class="km-empty"><i class="layui-icon layui-icon-face-cry"></i>'
            + esc(text) + (linkHtml || '') + '</div>';
    }

    /** 未登录或无权限时给出登录入口，其余失败只提示原因。 */
    function failState(res) {
        if (res && (res.code === 10002 || res.code === 10003)) {
            return '<div class="km-empty"><i class="layui-icon layui-icon-password"></i>'
                + esc(res.msg || '请先登录后查看') + '<br>'
                + '<a class="km-btn" href="' + sz.ctx + '/sys/auth/login">去登录</a></div>';
        }
        return empty((res && res.msg) || '加载失败，请稍后重试');
    }

    /**
     * 当前登录态与维护权限：移动端是静态页，没有会话变量，只能问服务端的 /home/role。
     * 该接口对游客开放且不抛异常，游客拿到 {login: false, canManage: false}，据此禁用写操作入口。
     */
    var roleCache;
    function role(done) {
        if (roleCache) {
            done(roleCache);
            return;
        }
        sz.ajax({
            url: sz.ctx + '/home/role', type: 'get',
            success: function (data) {
                roleCache = data || {login: false, canManage: false};
                done(roleCache);
            },
            error: function () {
                roleCache = {login: false, canManage: false};
                done(roleCache);
            }
        });
    }

    function topbar(title, backUrl, actionHtml) {
        document.body.insertAdjacentHTML('afterbegin',
            '<header class="km-topbar">'
            + (backUrl ? '<a class="km-back layui-icon layui-icon-left" href="' + backUrl + '"></a>' : '')
            + '<div class="km-title">' + esc(title) + '</div>'
            + (actionHtml || '') + '</header>');
    }

    function nav(active) {
        var html = '<nav class="km-nav">';
        NAV.forEach(function (item) {
            html += '<a class="' + (item.key === active ? 'active' : '') + '" href="' + sz.ctx + item.url + '">'
                + '<i class="layui-icon ' + item.icon + '"></i>' + item.text + '</a>';
        });
        document.body.insertAdjacentHTML('beforeend', html + '</nav>');
    }

    function speciesCard(s) {
        var tags = '';
        if (s.category) {
            tags += '<span class="km-tag">' + esc(categoryText[s.category] || s.category) + '</span>';
        }
        if (s.taxonName) {
            tags += '<span class="km-tag km-tag-gray">' + esc(s.taxonName) + '</span>';
        }
        if (s.protectionLevel) {
            tags += '<span class="km-tag km-tag-gray">' + esc(s.protectionLevel) + '</span>';
        }
        return '<a class="km-card" href="' + sz.ctx + '/mobile/kn/speciesDetail.html?id=' + s.id + '">'
            + '<div class="km-card-title">' + esc(s.cnName || '未命名物种') + '</div>'
            + '<div class="km-card-sub">' + esc(s.latinName || '—') + '</div>'
            + (tags ? '<div class="km-tags">' + tags + '</div>' : '') + '</a>';
    }

    function favoriteCard(f) {
        return '<div class="km-card">'
            + '<a href="' + sz.ctx + '/mobile/kn/speciesDetail.html?id=' + f.speciesId + '"'
            + ' style="display:block;text-decoration:none;color:inherit">'
            + '<div class="km-card-title">' + esc(f.cnName || '未命名物种') + '</div>'
            + '<div class="km-card-sub">' + esc(f.latinName || '—') + '</div></a>'
            + '<div class="km-tags"><span class="km-tag">'
            + esc(categoryText[f.category] || f.category || '—') + '</span>'
            + '<span class="km-tag km-tag-gray">收藏于 ' + esc(shortTime(f.createTime)) + '</span></div>'
            + '<button type="button" class="km-btn km-btn-plain km-unfav" data-id="' + f.speciesId + '"'
            + ' style="width:100%;margin-top:10px">取消收藏</button></div>';
    }

    /**
     * 分类树：按父节点懒加载，支持中文名与拉丁名搜索定位并展开祖先。
     * opts: {selectedId, onSelect(nodeId)}
     */
    function tree(target, opts) {
        opts = opts || {};
        var el = box(target);
        el.innerHTML = '<div class="km-search"><input type="text" class="km-input" placeholder="中文名 / 拉丁名">'
            + '<button type="button" class="km-btn km-btn-plain">定位</button></div>'
            + '<ul class="km-hits"></ul><ul class="km-ul km-root"></ul>';
        var kw = el.querySelector('.km-input');
        var hits = el.querySelector('.km-hits');
        var root = el.querySelector('.km-root');

        function nodeHtml(node) {
            var leaf = !(node.childCount > 0);
            return '<li data-id="' + node.id + '" data-rank="' + esc(node.rank) + '"><div class="km-node'
                + (String(node.id) === String(opts.selectedId || '') ? ' active' : '') + '">'
                + '<span class="km-caret layui-icon layui-icon-triangle-r' + (leaf ? ' leaf' : '') + '"></span>'
                + '<span class="km-name">' + esc(node.taxonName) + '</span>'
                + '<span class="km-rank">' + esc(rankText[node.rank] || '') + '</span></div>'
                + '<ul class="km-ul"></ul></li>';
        }

        function load(parentId, ul, callback) {
            sz.ajax({
                url: sz.ctx + '/home/taxon/children', type: 'get', data: {parentId: parentId},
                success: function (list) {
                    ul.innerHTML = (list || []).map(nodeHtml).join('');
                    ul.setAttribute('data-loaded', '1');
                    if (callback) {
                        callback();
                    }
                },
                error: function (res) {
                    ul.innerHTML = '<li><div class="km-node">' + esc((res && res.msg) || '加载失败') + '</div></li>';
                    if (callback) {
                        callback();
                    }
                }
            });
        }

        function childUl(li) {
            return li.children[1];
        }

        function caretOf(li) {
            return li.children[0].querySelector('.km-caret');
        }

        function open(li) {
            caretOf(li).classList.add('open');
            var ul = childUl(li);
            ul.style.display = 'block';
            return ul;
        }

        function close(li) {
            caretOf(li).classList.remove('open');
            childUl(li).style.display = 'none';
        }

        function select(li, notify) {
            el.querySelectorAll('.km-node.active').forEach(function (node) {
                node.classList.remove('active');
            });
            li.children[0].classList.add('active');
            if (notify && opts.onSelect) {
                opts.onSelect(li.getAttribute('data-id'), li.getAttribute('data-rank'));
            }
        }

        /** 逐级展开到目标节点：path 形如 /1/7/12/，末位即自身。 */
        function reveal(node, done, notify) {
            var ids = String(node.path || '').split('/').filter(function (x) {
                return x;
            });
            var index = 0;

            function step(ul) {
                if (index >= ids.length) {
                    if (done) {
                        done();
                    }
                    return;
                }
                var id = ids[index++];
                var li = ul.querySelector(':scope > li[data-id="' + id + '"]');
                if (!li) {
                    if (done) {
                        done();
                    }
                    return;
                }
                if (index === ids.length) {
                    select(li, notify);
                    if (done) {
                        done();
                    }
                    return;
                }
                var child = open(li);
                if (child.getAttribute('data-loaded')) {
                    step(child);
                } else {
                    load(id, child, function () {
                        step(child);
                    });
                }
            }

            step(root);
        }

        function locate(nodeId, done, notify) {
            sz.ajax({
                url: sz.ctx + '/home/taxon/detail', type: 'get', data: {id: nodeId},
                success: function (node) {
                    reveal(node, done, notify);
                }
            });
        }

        function search() {
            var keyword = kw.value.replace(/^\s+|\s+$/g, '');
            if (!keyword) {
                hits.innerHTML = '';
                return;
            }
            sz.ajax({
                url: sz.ctx + '/home/taxon/list', type: 'get', data: {keyword: keyword},
                success: function (list) {
                    if (!list || !list.length) {
                        hits.innerHTML = '<li>未找到匹配的分类节点</li>';
                        return;
                    }
                    hits.innerHTML = list.slice(0, 10).map(function (node) {
                        return '<li data-id="' + node.id + '">' + esc(node.taxonName)
                            + '<span class="km-rank">' + esc(rankText[node.rank] || '') + '</span></li>';
                    }).join('');
                }
            });
        }

        el.addEventListener('click', function (event) {
            var caret = event.target.closest('.km-caret');
            if (caret) {
                var li = caret.closest('li');
                if (caret.classList.contains('open')) {
                    close(li);
                    return;
                }
                var ul = open(li);
                // 折叠时保留已加载的子节点，再次展开直接复用，避免重复请求同一层。
                if (!ul.getAttribute('data-loaded')) {
                    load(li.getAttribute('data-id'), ul);
                }
                return;
            }
            var node = event.target.closest('.km-node');
            if (node) {
                select(node.parentNode, true);
            }
        });

        el.querySelector('.km-search button').addEventListener('click', search);
        kw.addEventListener('keydown', function (event) {
            if (event.keyCode === 13) {
                search();
            }
        });
        hits.addEventListener('click', function (event) {
            var li = event.target.closest('li[data-id]');
            if (!li) {
                return;
            }
            hits.innerHTML = '';
            locate(li.getAttribute('data-id'), null, true);
        });

        load(0, root, function () {
            if (opts.selectedId) { locate(opts.selectedId); }
        });

        return {locate: locate, select: select, search: search};
    }

    /**
     * 分页列表：卡片渲染 + 「加载更多」，移动端不铺页码。
     * opts: {url, data, box, render(item), size, emptyText, emptyLink,
     *        selectable, idOf(item), onSelectChange(ids)}
     */
    function pager(opts) {
        var listBox = box(opts.box);
        var size = opts.size || 10;
        var page = 1;
        var total = 0;
        var loading = false;
        var selected = {};
        var more = document.createElement('div');
        more.className = 'km-loadmore';
        listBox.parentNode.appendChild(more);

        function selectedIds() {
            return Object.keys(selected);
        }

        function notify() {
            if (opts.onSelectChange) {
                opts.onSelectChange(selectedIds());
            }
        }

        function clearSelected() {
            selected = {};
            listBox.querySelectorAll('input[type="checkbox"][data-id]').forEach(function (input) {
                input.checked = false;
            });
            notify();
        }

        function cardHtml(item) {
            var html = opts.render(item);
            if (!opts.selectable) {
                return html;
            }
            var id = opts.idOf(item);
            return '<div class="km-check-row">'
                + '<label class="km-check"><input type="checkbox" data-id="' + esc(id) + '"><span></span></label>'
                + '<div class="km-check-body">' + html + '</div></div>';
        }

        function showMore() {
            if (!total) {
                more.className = 'km-loadmore';
                more.textContent = '';
                return;
            }
            if (page * size >= total) {
                more.className = 'km-loadmore km-loadmore-end';
                more.textContent = '已加载全部 ' + total + ' 条';
                return;
            }
            more.className = 'km-loadmore';
            more.textContent = '加载更多';
        }

        // 重新筛选时回到第一页并清空勾选。“加载更多”则追加卡片并保留前面各页的选择。
        function load(reset) {
            if (loading) {
                return;
            }
            if (reset) {
                page = 1;
                listBox.innerHTML = '';
                if (opts.selectable) {
                    selected = {};
                    notify();
                }
            }
            loading = true;
            more.className = 'km-loadmore';
            more.textContent = '加载中…';
            var data = {pageNum: page, pageSize: size};
            Object.keys(opts.data || {}).forEach(function (key) {
                data[key] = opts.data[key];
            });
            sz.ajax({
                url: opts.url, type: 'get', data: data,
                success: function (result) {
                    loading = false;
                    total = (result && result.total) || 0;
                    var list = (result && result.list) || [];
                    if (reset && !list.length) {
                        listBox.innerHTML = empty(opts.emptyText || '暂无数据', opts.emptyLink);
                    } else {
                        listBox.insertAdjacentHTML('beforeend', list.map(cardHtml).join(''));
                    }
                    showMore();
                    if (opts.selectable) {
                        notify();
                    }
                },
                error: function (res) {
                    loading = false;
                    more.textContent = '';
                    if (reset) {
                        listBox.innerHTML = failState(res);
                    }
                }
            });
        }

        more.addEventListener('click', function () {
            if (loading || page * size >= total) {
                return;
            }
            page++;
            load(false);
        });

        if (opts.selectable) {
            // 监听列表容器，后续追加的卡片也能同步勾选状态。
            listBox.addEventListener('change', function (event) {
                var input = event.target;
                if (!input || input.type !== 'checkbox' || !input.getAttribute('data-id')) {
                    return;
                }
                var id = input.getAttribute('data-id');
                if (input.checked) {
                    selected[id] = true;
                } else {
                    delete selected[id];
                }
                notify();
            });
        }

        load(true);

        return {
            reload: function (data) {
                if (data) {
                    opts.data = data;
                }
                load(true);
            },
            selectedIds: selectedIds,
            clearSelected: clearSelected,
            loadedCount: function () {
                return listBox.querySelectorAll('.km-check-row').length;
            },
            // 全选范围限于已加载的卡片，未请求的后续页不会加入批量操作。
            checkAll: function (checked) {
                listBox.querySelectorAll('input[type="checkbox"][data-id]').forEach(function (input) {
                    input.checked = checked;
                    var id = input.getAttribute('data-id');
                    if (checked) {
                        selected[id] = true;
                    } else {
                        delete selected[id];
                    }
                });
                notify();
            }
        };
    }

    /** 批量结果：成功条数 + 逐条失败原因。 */
    function batchHtml(result) {
        if (!result) {
            return '操作完成';
        }
        var failures = result.failures || [];
        var html = '共 ' + (result.total || 0) + ' 条，成功 ' + (result.successCount || 0) + ' 条';
        if (failures.length) {
            html += '，失败 ' + failures.length + ' 条：<br>';
            failures.forEach(function (item) {
                html += '· ID ' + esc(item.id) + '：' + esc(item.reason) + '<br>';
            });
        }
        return html;
    }

    /**
     * 批量操作条：全选已加载项、已选数量、未选择时禁用并说明原因。
     * opts: {el, pager, url, paramName, objectName, impact, canBatch, denyReason, buttonText, onDone}
     */
    function batchBar(opts) {
        var el = box(opts.el);
        var layer = layui.layer;
        el.innerHTML = '<div class="km-batch">'
            + '<label class="km-check km-check-all"><input type="checkbox" id="kmCheckAll"><span>全选已加载</span></label>'
            + '<span class="km-batch-count" id="kmBatchCount">已选 0 条</span>'
            + '<button type="button" class="km-btn km-btn-danger" id="kmBatchBtn" disabled>'
            + esc(opts.buttonText || '批量删除') + '</button>'
            + '</div><div class="km-tip" id="kmBatchTip"></div>';
        var all = el.querySelector('#kmCheckAll');
        var count = el.querySelector('#kmBatchCount');
        var btn = el.querySelector('#kmBatchBtn');
        var tip = el.querySelector('#kmBatchTip');

        function refresh(ids) {
            count.textContent = '已选 ' + ids.length + ' 条';
            var allowed = opts.canBatch !== false;
            var loaded = opts.pager.loadedCount();
            if (!ids.length) {
                all.checked = false;
            }
            btn.disabled = !ids.length || !allowed;
            tip.textContent = !allowed ? (opts.denyReason || '当前账号没有该操作权限')
                : (ids.length ? '' : (loaded ? '请先勾选记录' : '暂无可操作的记录'));
        }

        all.addEventListener('change', function () {
            opts.pager.checkAll(all.checked);
        });

        btn.addEventListener('click', function () {
            var ids = opts.pager.selectedIds();
            if (!ids.length) {
                return;
            }
            layer.confirm('确定' + (opts.buttonText || '批量删除') + '选中的 ' + ids.length + ' 条'
                + opts.objectName + '？<br>' + opts.impact, function (index) {
                    var data = {};
                    // 删除物种使用 ids，取消收藏使用 speciesIds，具体字段名由调用页面指定。
                    data[opts.paramName] = ids.join(',');
                    btn.disabled = true;
                    sz.ajax({
                        url: opts.url, data: data,
                        success: function (result) {
                            layer.close(index);
                            layer.alert(batchHtml(result), {title: '批量操作结果'}, function () {
                                if (opts.onDone) {
                                    opts.onDone();
                                }
                            });
                        },
                        error: function () {
                            btn.disabled = false;
                        }
                    });
                });
        });

        return {refresh: refresh};
    }

    return {
        rankText: rankText,
        categoryText: categoryText,
        relationText: relationText,
        nodeTypeText: nodeTypeText,
        nodeColor: nodeColor,
        esc: esc,
        box: box,
        params: params,
        param: param,
        syncParams: syncParams,
        time: time,
        shortTime: shortTime,
        empty: empty,
        failState: failState,
        role: role,
        topbar: topbar,        nav: nav,
        speciesCard: speciesCard,
        favoriteCard: favoriteCard,
        tree: tree,
        pager: pager,
        batchHtml: batchHtml,
        batchBar: batchBar
    };
})();
