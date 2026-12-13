/**
 * 森知 kn 模块脚本：分类树懒加载与搜索定位、筛选参数同步、空态渲染。
 * 模块：kn　作者：M2　日期：2026-12-09
 * 依赖 M1 的 sz.ajax（static/js/sz.core.js），请求一律走 sz.ajax。
 */
var kn = (function () {

    /** 统一使用 layui 内置的 jQuery，页面无需额外引入 jQuery。 */
    function jq(selector) {
        return layui.jquery(selector);
    }

    /** 分类层级枚举值到中文名的映射，树节点层级标签与表格层级列都靠它显示。 */
    var rankText = {KINGDOM: '界', PHYLUM: '门', CLASS: '纲', ORDER: '目', FAMILY: '科', GENUS: '属', SPECIES: '种'};

    /** 转义后拼进 HTML，避免物种名、简介里的尖括号破坏结构。 */
    function esc(value) {
        return String(value === null || value === undefined ? '' : value).replace(/[&<>"']/g, function (c) {
            return {'&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'}[c];
        });
    }

    /** 空数据：图标 + 说明文案 + 可选入口。 */
    function empty(text, linkHtml) {
        return '<div class="sz-kn-empty"><i class="layui-icon layui-icon-face-cry"></i>'
            + esc(text) + (linkHtml || '') + '</div>';
    }

    /** 读取地址栏参数。 */
    function params() {
        var result = {};
        new URLSearchParams(location.search).forEach(function (value, key) {
            result[key] = value;
        });
        return result;
    }

    /** 把筛选条件写回地址栏，刷新后保留；空值表示删除该条件。 */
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

    /**
     * 分类树：按父节点懒加载，支持中文名与拉丁名搜索定位并展开祖先。
     * opts: {el, selectedId, onSelect(nodeId)}
     */
    function tree(opts) {
        var $box = jq(opts.el);
        var readBase = opts.readBase || sz.ctx + '/kn';
        $box.off('.knTree');
        var $kw, $hits, $root;

        $box.html('<div class="sz-kn-tree-head">'
            + '<input type="text" class="layui-input" placeholder="中文名 / 拉丁名">'
            + '<button type="button" class="layui-btn layui-btn-primary layui-btn-sm">定位</button>'
            + '</div><ul class="sz-kn-hits"></ul><ul class="sz-kn-ul sz-kn-root"></ul>');
        $kw = $box.find('.sz-kn-tree-head input');
        $hits = $box.find('.sz-kn-hits');
        $root = $box.find('.sz-kn-root');

        function nodeHtml(node) {
            var leaf = !(node.childCount > 0);
            return '<li data-id="' + node.id + '" data-rank="' + esc(node.rank) + '">'
                + '<div class="sz-kn-node' + (String(node.id) === String(opts.selectedId || '') ? ' active' : '') + '">'
                + '<span class="sz-kn-caret layui-icon layui-icon-triangle-r' + (leaf ? ' leaf' : '') + '"></span>'
                + '<span class="sz-kn-name" title="' + esc(node.taxonName) + '">' + esc(node.taxonName) + '</span>'
                + '<span class="sz-kn-rank">' + (rankText[node.rank] || '') + '</span>'
                + '<span class="sz-kn-count" title="该分类及其下级物种数">' + (node.speciesCount || 0) + '</span>'
                + '</div><ul class="sz-kn-ul"></ul></li>';
        }
        /**
         * 懒加载一层子节点：只请求当前节点的直接子节点，parentId=0 表示根层。
         * 成功后把 HTML 写入 $ul 并标记 loaded，再次展开时不再发请求。
         */
        function load(parentId, $ul, callback) {
            sz.ajax({
                url: readBase + '/taxon/children', type: 'get', data: {parentId: parentId},
                success: function (list) {
                    var html = '';
                    (list || []).forEach(function (node) {
                        html += nodeHtml(node);
                    });
                    $ul.html(html);
                    $ul.data('loaded', true);
                    if (callback) {
                        callback();
                    }
                }
            });
        }

        /** 展开子节点容器：只切换显示状态，首次展开的数据由调用方决定是否 load。 */
        function open($li) {
            var $ul = $li.children('ul');
            $li.children('.sz-kn-node').find('.sz-kn-caret').addClass('open');
            $ul.show();
            return $ul;
        }

        /** 收起子节点：保留已加载的 DOM，再次展开不会重复请求。 */
        function close($li) {
            $li.children('.sz-kn-node').find('.sz-kn-caret').removeClass('open');
            $li.children('ul').hide();
        }

        /** 选中节点：切换高亮；notify=true 时回调 onSelect，让页面按该节点过滤列表。 */
        function select($li, notify) {
            $box.find('.sz-kn-node').removeClass('active');
            $li.children('.sz-kn-node').addClass('active');
            opts.selectedId = $li.data('id');
            if (notify && opts.onSelect) {
                opts.onSelect($li.data('id'), $li.data('rank'));
            }
        }

        /** 逐级展开到目标节点：path 形如 /1/7/12/，末位即自身。 */
        function reveal(node, done, notify) {
            var ids = String(node.path || '').split('/').filter(function (x) {
                return x;
            });
            var index = 0;

            // 按 path 里的 id 逐层下钻：该层已加载就直接复用，未加载先 load 再继续
            function step($ul) {
                if (index >= ids.length) {
                    if (done) {
                        done();
                    }
                    return;
                }
                var id = ids[index++];
                var $li = $ul.children('li[data-id="' + id + '"]');
                if (!$li.length) {
                    if (done) {
                        done();
                    }
                    return;
                }
                if (index === ids.length) {
                    select($li, notify);
                    if (done) {
                        done();
                    }
                    return;
                }
                var $child = open($li);
                if ($child.data('loaded')) {
                    step($child);
                } else {
                    load(id, $child, function () {
                        step($child);
                    });
                }
            }

            step($root);
        }

        /** 定位到指定节点：先取节点拿到 path，再展开祖先。 */
        function locate(nodeId, done, notify) {
            sz.ajax({
                url: readBase + '/taxon/detail', type: 'get', data: {id: nodeId},
                success: function (node) {
                    reveal(node, done, notify);
                }
            });
        }

        $box.on('click.knTree', '.sz-kn-caret', function (event) {
            event.stopPropagation();
            var $li = jq(this).closest('li');
            if (jq(this).hasClass('open')) {
                close($li);
                return;
            }
            var $ul = open($li);
            if (!$ul.data('loaded')) {
                load($li.data('id'), $ul);
            }
        });

        $box.on('click.knTree', '.sz-kn-node', function () {
            select(jq(this).closest('li'), true);
        });

        /** 名称模糊搜索：取前 10 条命中展示在树顶部，点击命中项再定位并展开祖先。 */
        function search() {
            var keyword = String($kw.val() || '').trim();
            if (!keyword) {
                $hits.empty();
                return;
            }
            sz.ajax({
                url: readBase + '/taxon/list', type: 'get', data: {keyword: keyword},
                success: function (list) {
                    if (!list || !list.length) {
                        $hits.html('<li>未找到匹配的分类节点</li>');
                        return;
                    }
                    var html = '';
                    list.slice(0, 10).forEach(function (node) {
                        html += '<li data-id="' + node.id + '">' + esc(node.taxonName)
                            + ' <span style="color:#9e9e9e">' + (rankText[node.rank] || '') + '</span></li>';
                    });
                    $hits.html(html);
                }
            });
        }

        $box.on('click.knTree', '.sz-kn-tree-head button', search);
        $kw.on('keydown', function (event) {
            if (event.keyCode === 13) {
                search();
            }
        });
        $hits.on('click', 'li[data-id]', function () {
            $hits.empty();
            locate(jq(this).data('id'), null, true);
        });

        load(0, $root, function () {
            if (opts.selectedId) { locate(opts.selectedId); }
        });

        /** 重新拉取根节点并展开到当前选中节点，用于新增、删除、启停之后刷新树。 */
        function refresh() {
            $root.empty().removeData('loaded');
            $hits.empty();
            load(0, $root, function () {
                if (opts.selectedId) {
                    locate(opts.selectedId);
                }
            });
        }

        return {locate: locate, select: select, refresh: refresh};
    }

    /** /home/role 为已登录用户返回已部署的接口标记，移动首页据此加载社区和问答内容。 */
    function loadHomeContent(show) {
        sz.ajax({url: sz.ctx + '/home/role', type: 'get', success: function (role) {
            if (role.featured) {
                sz.ajax({url: sz.ctx + '/cm/post/featuredList', type: 'get', data: {limit: 6},
                    success: function (rows) { show('featured', rows); }});
            }
            if (role.posts) {
                sz.ajax({url: sz.ctx + '/cm/post/page', type: 'get', data: {onlyPublished: true, pageSize: 5},
                    success: function (page) { show('posts', page.list); }});
            }
            if (role.questions) {
                sz.ajax({url: sz.ctx + '/ex/question/public', type: 'get', data: {limit: 5},
                    success: function (rows) { show('qa', rows); }});
            }
        }});
    }

    /** 按接口可用性分别加载样本统计和公开观察，具体数据权限由各模块校验。 */
    function loadSpeciesExtras(role, id, showSamples, showObservations) {
        if (role.samples) {
            sz.ajax({url: sz.ctx + '/sm/sample/statistics', type: 'get', data: {speciesId: id},
                success: function (data) {
                    var counts = {IMAGE: 0, AUDIO: 0};
                    (data.rows || []).forEach(function (row) {
                        if (row.mediaType === 'IMAGE' || row.mediaType === 'AUDIO') {
                            counts[row.mediaType] += Number(row.total) || 0;
                        }
                    });
                    showSamples(counts);
                }});
        }
        if (role.observations) {
            sz.ajax({url: sz.ctx + '/obs/observation/page', type: 'get',
                data: {speciesId: id, status: 'APPROVED', isPublic: 1, pageSize: 5},
                success: function (page) { showObservations(page.list || []); }});
        }
    }

    /** 时间字段：后端已是字符串，原样回显；缺失时显示 —。 */
    function time(value) {
        return value ? String(value) : '—';
    }

    /** 批量结果：成功条数 + 逐条失败原因，服务端逐项校验后回显。 */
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

    return {
        rankText: rankText,
        esc: esc,
        empty: empty,
        params: params,
        syncParams: syncParams,
        tree: tree,
        time: time,
        batchHtml: batchHtml,
        loadHomeContent: loadHomeContent,
        loadSpeciesExtras: loadSpeciesExtras
    };
})();
