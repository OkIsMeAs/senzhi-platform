(function (window, document) {
    'use strict';

    const sz = window.sz = window.sz || {};
    const enable = {ENABLED: '启用', DISABLED: '停用'};
    const workareaType = {RECT: '矩形', CIRCLE: '圆形', POLYGON: '多边形'};
    const definitions = {
        organization: {
            scope: 'org', name: '单位', names: ['orgName', 'orgNo'],
            types: ['orgType', '单位类型', {RESERVE: '保护区', PARK: '公园', UNIVERSITY: '院校', OTHER: '其他'}],
            status: enable, fields: [
                ['orgNo', '单位编号', 'text', true, 32], ['orgName', '单位名称', 'text', true, 100],
                ['parentId', '上级单位', 'org'], ['contactName', '联系人', 'text', false, 50],
                ['contactPhone', '联系电话', 'text', false, 20], ['address', '地址', 'text', false, 200],
                ['sortNo', '排序号', 'integer']
            ]
        },
        member: {
            scope: 'org', name: '单位成员', names: ['userId', 'orgId'],
            types: ['memberRole', '成员职责', {MANAGER: '单位管理者', STAFF: '作业人员', EXPERT: '专家', USER: '普通用户'}],
            status: {ACTIVE: '在册', REMOVED: '已移除'}, fields: [
                ['orgId', '所属单位', 'org', true], ['userId', '已有账号', 'account', true]
            ]
        },
        project: {
            scope: 'org', name: '项目', names: ['projectName', 'projectNo'],
            status: {DRAFT: '草稿', ACTIVE: '进行中', CLOSED: '已结束'}, fields: [
                ['projectNo', '项目编号', 'text', true, 32], ['projectName', '项目名称', 'text', true, 100],
                ['orgId', '所属单位', 'org', true], ['leaderId', '本单位负责人账号 ID', 'id'],
                ['startDate', '开始日期', 'date'], ['endDate', '结束日期', 'date'],
                ['intro', '项目简介', 'textarea', false, 500]
            ]
        },
        workarea: {
            scope: 'geo', name: '作业区', names: ['workareaName', 'workareaNo'],
            types: ['workareaType', '边界形状', workareaType],
            status: {DRAFT: '草稿', ACTIVE: '启用', DISABLED: '停用'}, fields: [
                ['workareaNo', '作业区编号', 'text', true, 32], ['workareaName', '作业区名称', 'text', true, 100],
                ['orgId', '所属单位', 'org', true], ['projectId', '项目 ID', 'id'],
                ['centerLongitude', '中心经度 longitude', 'coord', true, 180],
                ['centerLatitude', '中心纬度 latitude', 'coord', true, 90],
                ['changeReason', '边界变更说明', 'text', false, 255]
            ]
        },
        partition: {
            scope: 'geo', name: '分区', names: ['partitionName', 'workareaId'],
            status: enable, fields: [
                ['workareaId', '作业区 ID', 'id', true], ['parentPartitionId', '上级分区 ID（一级留空）', 'id'],
                ['partitionName', '分区名称', 'text', true, 100], ['sortNo', '排序号', 'integer']
            ]
        },
        site: {
            scope: 'geo', name: '样线样点', names: ['siteName', 'siteNo'],
            types: ['siteType', '点位类型', {POINT: '样点', LINE: '样线'}],
            status: enable, fields: [
                ['workareaId', '作业区 ID', 'id', true], ['partitionId', '分区 ID', 'id'],
                ['siteNo', '编号', 'text', true, 32], ['siteName', '名称', 'text', false, 100],
                ['longitude', '经度 longitude', 'coord', true, 180],
                ['latitude', '纬度 latitude', 'coord', true, 90], ['sortNo', '排序号', 'integer']
            ]
        }
    };

    function node(tag, content, attributes) {
        const element = document.createElement(tag);
        if (content !== null && content !== undefined) {
            element.textContent = String(content);
        }
        Object.entries(attributes || {}).forEach(([name, value]) => element.setAttribute(name, value));
        return element;
    }

    function button(text, listener, primary) {
        const item = node('button', text, {type: 'button', class: primary ? 'layui-btn' : 'layui-btn layui-btn-primary'});
        item.addEventListener('click', listener);
        return item;
    }

    function menu(values, name, allText) {
        const select = node('select', null, {name: name});
        if (allText) {
            select.append(node('option', allText, {value: ''}));
        }
        Object.entries(values).forEach(([value, label]) => select.append(node('option', label, {value: value})));
        return select;
    }

    let orgOptionsCache;

    function orgSelect(key, required, value, options) {
        const select = node('select', null, {name: key});
        select.append(node('option', key === 'parentId' ? '无（顶级单位）' : '请选择单位',
            {value: key === 'parentId' ? '0' : ''}));
        options.forEach((item) => select.append(node('option', item.orgName + '（' + item.orgNo + '）',
            {value: item.id})));
        const current = value === undefined || value === null ? '' : String(value);
        if (current !== '' && !Array.from(select.options).some((option) => option.value === current)) {
            select.append(node('option', '单位 #' + current, {value: current}));
        }
        select.value = current === '' ? (key === 'parentId' ? '0' : '') : current;
        select.required = Boolean(required);
        return select;
    }

    function orgLabel(value, options) {
        if (value === null || value === undefined || value === '' || Number(value) === 0) {
            return '无（顶级单位）';
        }
        const org = options.find((item) => String(item.id) === String(value));
        return org ? org.orgName + '（' + org.orgNo + '）' : '单位 #' + value;
    }

    function field(label, input) {
        const container = node('label', null, {class: 'sz-org-field'});
        container.append(node('span', label), input);
        return container;
    }

    function toastHost() {
        let host = document.getElementById('szToastHost');
        if (!host) {
            host = document.createElement('div');
            host.id = 'szToastHost';
            host.className = 'sz-toast-host';
            host.setAttribute('role', 'status');
            host.setAttribute('aria-live', 'polite');
            document.body.appendChild(host);
        }
        return host;
    }

    function notify(message, type, options) {
        const host = toastHost();
        const item = node('div', null, {class: 'sz-toast sz-toast-' + (type || 'info')});
        const icon = node('span', type === 'success' ? '✓' : type === 'error' ? '!' : type === 'warn' ? '!' : 'i',
            {class: 'sz-toast-icon', 'aria-hidden': 'true'});
        const body = node('div', null, {class: 'sz-toast-body'});
        body.append(node('p', message));
        const details = options && options.details;
        if (details && details.length) {
            const list = node('ul');
            details.slice(0, 4).forEach((detail) => list.append(node('li', detail)));
            if (details.length > 4) {
                list.append(node('li', '等 ' + details.length + ' 项'));
            }
            body.append(list);
        }
        const close = node('button', '×', {type: 'button', class: 'sz-toast-close', 'aria-label': '关闭通知'});
        let timer;
        function dismiss() {
            window.clearTimeout(timer);
            item.classList.remove('is-visible');
            item.classList.add('is-leaving');
            window.setTimeout(() => item.remove(), 260);
        }
        close.addEventListener('click', dismiss);
        item.append(icon, body, close);
        host.append(item);
        window.requestAnimationFrame(() => item.classList.add('is-visible'));
        const duration = options && options.duration ? options.duration : (type === 'error' ? 6000 : 3600);
        timer = window.setTimeout(dismiss, duration);
        item.addEventListener('mouseenter', () => window.clearTimeout(timer));
        item.addEventListener('mouseleave', () => { timer = window.setTimeout(dismiss, 1600); });
        return dismiss;
    }

    function dialog(message) {
        notify(message, 'warn');
    }

    function alertError(error) {
        if (!error || error.code !== 10002) {
            notify(error && error.message ? error.message : '请求失败，请刷新后重试', 'error');
        }
    }

    function confirmAction(message, title) {
        return new Promise((resolve) => {
            if (window.layui && layui.layer && typeof layui.layer.confirm === 'function') {
                layui.layer.confirm(message, {
                    title: title || '请确认',
                    btn: ['确定', '取消'],
                    skin: 'sz-confirm-dialog',
                    anim: 0
                }, function (index) {
                    layui.layer.close(index);
                    resolve(true);
                }, function (index) {
                    layui.layer.close(index);
                    resolve(false);
                });
            } else {
                resolve(window.confirm(message));
            }
        });
    }

    function loading(message) {
        const box = node('div', null, {class: 'sz-loading', role: 'status'});
        box.append(node('span', null, {class: 'sz-spinner', 'aria-hidden': 'true'}), node('span', message || '正在加载…'));
        return box;
    }

    function navigate(url) {
        window.setTimeout(() => {
            document.body.classList.add('sz-page-leaving');
            window.setTimeout(() => window.location.assign(url), 180);
        }, 900);
    }

    function begin(root) {
        const context = root.dataset.context || '';
        const params = new URLSearchParams(window.location.search);
        const mobile = root.dataset.mobile;
        const requested = params.get('resource');
        const validResource = Object.prototype.hasOwnProperty.call(definitions, requested);
        const resource = root.dataset.resource || (validResource && definitions[requested].scope === mobile ?
            requested : (mobile === 'org' ? 'organization' : 'workarea'));
        const config = definitions[resource];
        const view = root.dataset.view || (['form', 'detail'].includes(params.get('view')) ? params.get('view') : 'list');
        const id = params.get('id');
        const main = root.querySelector('[data-m8-content]');
        const baseWrite = root.dataset.write === 'true';
        const systemManager = root.dataset.system === 'true';
        const canWrite = baseWrite && (resource !== 'organization' || systemManager);
        const canCreate = root.dataset.create === 'true' && (resource !== 'organization' || systemManager);

        function pathFor(item) {
            return context + '/' + definitions[item].scope + '/' + item;
        }

        function orgOptions() {
            if (!orgOptionsCache) {
                orgOptionsCache = request('organization', 'list', {options: '1'}).catch((error) => {
                    orgOptionsCache = null;
                    throw error;
                });
            }
            return orgOptionsCache;
        }

        function link(item, mode, options) {
            const query = new URLSearchParams(options || {});
            if (mobile) {
                query.set('resource', item);
                if (mode !== 'list') {
                    query.set('view', mode);
                }
                return context + '/mobile/' + definitions[item].scope + (query.toString() ? '?' + query.toString() : '');
            }
            if (mode === 'form') {
                query.set('view', 'form');
            }
            if (mode === 'detail') {
                query.set('view', '1');
            }
            return pathFor(item) + (mode === 'detail' ? '/detail' : '/list') +
                (query.toString() ? '?' + query.toString() : '');
        }

        async function request(item, action, data, post) {
            const args = new URLSearchParams(data || {});
            if (post) {
                args.set('formToken', await request(item, 'list', {token: '1'}));
            }
            return new Promise((resolve, reject) => {
                if (typeof sz.ajax !== 'function') {
                    reject(new Error('公共请求组件尚未加载'));
                    return;
                }
                function accept(result) {
                    if (!result || !Object.prototype.hasOwnProperty.call(result, 'code')) {
                        resolve(result);
                    } else if (result.code === 0) {
                        resolve(result.data);
                    } else {
                        const error = new Error(result.msg || '请求失败');
                        error.code = result.code;
                        reject(error);
                    }
                }
                function rejectResponse(xhr) {
                    const response = xhr && (xhr.responseJSON || xhr);
                    const error = new Error(response && (response.msg || response.message) || '网络请求失败，请重试');
                    error.code = xhr && xhr.status === 401 ? 10002 : response && response.code;
                    reject(error);
                }
                const response = sz.ajax({
                    url: pathFor(item) + '/' + action,
                    type: post ? 'POST' : 'GET',
                    method: post ? 'POST' : 'GET',
                    data: args.toString(),
                    silent: true,
                    success: accept,
                    error: rejectResponse
                });
                if (response && typeof response.then === 'function') {
                    response.then(accept, rejectResponse);
                }
            });
        }

        function navigation() {
            const group = node('nav', null, {class: 'sz-org-nav', 'aria-label': '单位与空间模块'});
            Object.entries(definitions).forEach(([name, definition]) => {
                if (name === 'member' && !baseWrite) {
                    return;
                }
                const entry = node('a', definition.name, {href: link(name, 'list')});
                if (name === resource) {
                    entry.setAttribute('aria-current', 'page');
                }
                group.append(entry);
            });
            return group;
        }

        function list() {
            const filter = node('form', null, {class: 'sz-org-tools sz-org-filter'});
            const keyword = node('input', null, {name: 'keyword', placeholder: resource === 'member' ? '账号 ID' : '名称或编号'});
            filter.append(field('关键词', keyword), field('状态', menu(config.status, 'status', '全部')));
            if (config.types) {
                filter.append(field(config.types[1], menu(config.types[2], 'type', '全部')));
            }
            filter.append(field('创建日期', node('input', null, {name: 'createdOn', type: 'date'})));
            const orgId = node('input', null, {type: 'number', min: 1, name: 'orgId'});
            filter.append(field('单位 ID', orgId));
            if (['partition', 'site'].includes(resource)) {
                filter.append(field('作业区 ID', node('input', null, {type: 'number', min: 1, name: 'workareaId'})));
            }
            if (resource === 'workarea') {
                filter.append(field('项目 ID', node('input', null, {type: 'number', min: 1, name: 'projectId'})));
            }
            const search = node('button', '查询', {type: 'submit', class: 'layui-btn'});
            const filterActions = node('div', null, {class: 'sz-org-filter-actions'});
            filterActions.append(search, node('a', '重置', {href: link(resource, 'list')}));
            filter.append(filterActions);
            Array.from(filter.elements).forEach((input) => {
                if (input.name && params.has(input.name)) {
                    input.value = params.get(input.name);
                }
            });

            const toolbar = node('div', null, {class: 'sz-org-tools'});
            if (canCreate) {
                const preset = {};
                ['orgId', 'workareaId', 'projectId'].forEach((key) => {
                    if (params.get(key)) {
                        preset[key] = params.get(key);
                    }
                });
                toolbar.append(node('a', '新增' + config.name, {href: link(resource, 'form', preset), class: 'layui-btn'}));
            }
            const batch = button('批量移除', () => remove(Array.from(selected)), false);
            const selection = node('span', '已选 0 项', {'aria-live': 'polite'});
            toolbar.append(batch, selection);
            if (resource === 'workarea') {
                toolbar.append(node('a', params.get('mode') === 'map' ? '切换到名录' : '切换到地图', {
                    href: link(resource, 'list', Object.assign(Object.fromEntries(params),
                        {mode: params.get('mode') === 'map' ? 'table' : 'map'}))
                }));
            }
            const result = node('div', null, {'aria-live': 'polite'});
            const paging = node('div', null, {class: 'sz-org-tools', 'aria-label': '分页'});
            main.append(filter, toolbar, result, paging);
            const selected = new Set();
            let version = 0;
            let activePage = 1;
            let mapView;
            let toggleAll;
            let checkboxes = [];

            function updateSelection() {
                batch.disabled = !canWrite || selected.size === 0;
                batch.title = canWrite ? (selected.size ? '' : '请先选择本页记录') : '当前身份只有查看权限';
                selection.textContent = '已选 ' + selected.size + ' 项';
                if (toggleAll) {
                    toggleAll.checked = checkboxes.length > 0 && selected.size === checkboxes.length;
                    toggleAll.indeterminate = selected.size > 0 && selected.size !== checkboxes.length;
                }
            }

            function selectPage(checked) {
                checkboxes.forEach((item) => {
                    item.checked = checked;
                    if (checked) {
                        selected.add(item.value);
                    } else {
                        selected.delete(item.value);
                    }
                });
                updateSelection();
            }

            function actions(row) {
                const key = String(row.id);
                const controls = node('div', null, {class: 'sz-org-actions'});
                controls.append(node('a', '详情', {href: link(resource, 'detail', {id: key})}));
                if (canWrite) {
                    controls.append(node('a', '编辑', {href: link(resource, 'form', {id: key})}));
                }
                const single = button('移除', () => remove([key]), false);
                single.disabled = !canWrite;
                single.title = canWrite ? '' : '当前身份只有查看权限';
                controls.append(single);
                return controls;
            }

            function dataRow(row, index) {
                const title = row[config.names[0]] || row[config.names[1]] || row.id;
                const state = config.status[row.status] || row.status;
                const check = node('input', null, {type: 'checkbox', value: row.id, 'aria-label': '选择 ' + title});
                check.addEventListener('change', () => {
                    if (check.checked) {
                        selected.add(check.value);
                    } else {
                        selected.delete(check.value);
                    }
                    updateSelection();
                });
                checkboxes.push(check);
                if (mobile) {
                    const card = node('article', null, {class: 'sz-org-card'});
                    const info = node('div');
                    info.append(node('h2', title), node('p', state + '　' + (row.createTime || '')),
                        node('p', row[config.names[1]] || ''), actions(row));
                    card.append(check, info);
                    return card;
                }
                const line = node('tr');
                const checkCell = node('td');
                checkCell.append(check);
                const actionCell = node('td');
                actionCell.append(actions(row));
                line.append(checkCell, node('td', index), node('td', title), node('td', row[config.names[1]] || '—'),
                    node('td', state), node('td', row.createTime || '—'), actionCell);
                return line;
            }

            function render(page) {
                result.replaceChildren();
                paging.replaceChildren();
                if (mapView) {
                    mapView.destroy();
                    mapView = null;
                }
                toggleAll = node('input', null, {type: 'checkbox', 'aria-label': '全选本页或取消全选'});
                toggleAll.addEventListener('change', () => selectPage(toggleAll.checked));
                checkboxes = [];
                if (page.list.length === 0) {
                    const empty = node('div', null, {class: 'sz-org-empty'});
                    empty.append(node('i', null, {class: 'layui-icon layui-icon-search', 'aria-hidden': 'true'}),
                        node('p', '没有符合条件的' + config.name));
                    if (canCreate) {
                        empty.append(node('a', '新增' + config.name, {href: link(resource, 'form')}));
                    }
                    result.append(empty);
                } else {
                    renderRows(page);
                }
                if (resource === 'workarea' && params.get('mode') === 'map' && page.list.length) {
                    if (!window.L) {
                        result.prepend(node('p', 'Leaflet 地图组件尚未接入，可继续查看名录。', {role: 'status'}));
                    } else {
                        const mapElement = node('div', null, {class: 'sz-geo-map', 'aria-label': '作业区名录地图'});
                        result.prepend(mapElement);
                        mapView = sz.geoMap.create(mapElement, {
                            onTileFallback: () => notify('底图加载失败，已切换高德底图（仅作参考）', 'warn')
                        });
                        page.list.forEach((row) => {
                            mapView.showBoundary(JSON.parse(row.geometryJson), {color: '#2E7D32'}, row.workareaName)
                                .on('click', () => { window.location.href = link(resource, 'detail', {id: row.id}); });
                        });
                        mapView.fit();
                    }
                }
                const previous = button('上一页', () => load(page.pageNum - 1), false);
                const next = button('下一页', () => load(page.pageNum + 1), false);
                previous.disabled = page.pageNum <= 1;
                next.disabled = page.pageNum >= page.pages;
                const size = menu({10: '10 条', 20: '20 条', 50: '50 条'}, 'pageSize');
                size.value = page.pageSize;
                size.setAttribute('aria-label', '每页条数');
                size.addEventListener('change', () => {
                    params.set('pageSize', size.value);
                    load(1);
                });
                paging.append(node('span', '共 ' + page.total + ' 条，第 ' + page.pageNum + ' 页'), previous, next, size);
                updateSelection();
            }

            function renderRows(page) {
                if (mobile) {
                    result.append(field('全选本页 / 取消全选', toggleAll));
                    page.list.forEach((row, i) => result.append(dataRow(row, i + 1)));
                    return;
                }
                const table = node('table', null, {class: 'layui-table', 'aria-label': config.name + '列表'});
                const selectHeader = node('th');
                selectHeader.append(toggleAll);
                const head = node('thead');
                const headings = node('tr');
                headings.append(selectHeader, ...['序号', '名称 / 账号', '编号 / 归属', '状态', '创建时间', '操作']
                    .map((caption) => node('th', caption)));
                head.append(headings);
                const body = node('tbody');
                page.list.forEach((row, i) => body.append(dataRow(row, (page.pageNum - 1) * page.pageSize + i + 1)));
                table.append(head, body);
                result.append(table);
            }

            async function load(pageNum) {
                const revision = ++version;
                const hadSelection = selected.size > 0;
                selected.clear();
                checkboxes = [];
                toggleAll = null;
                if (mapView) {
                    mapView.destroy();
                    mapView = null;
                }
                result.replaceChildren(loading('正在查询…'));
                paging.replaceChildren();
                updateSelection();
                params.set('pageNum', String(pageNum));
                const query = new URLSearchParams(new FormData(filter));
                query.set('pageNum', String(pageNum));
                query.set('pageSize', params.get('pageSize') || '10');
                query.forEach((value, key) => {
                    if (value) {
                        params.set(key, value);
                    } else {
                        params.delete(key);
                    }
                });
                window.history.replaceState(null, '', link(resource, 'list', params));
                search.disabled = true;
                try {
                    const page = await request(resource, 'page', query);
                    if (version !== revision) {
                        return;
                    }
                    if (pageNum > Math.max(page.pages, 1)) {
                        await load(Math.max(page.pages, 1));
                        return;
                    }
                    activePage = pageNum;
                    render(page);
                    if (hadSelection) {
                        selection.textContent = '切换筛选或页码后，已清空选择';
                    }
                } catch (error) {
                    if (version === revision) {
                        result.replaceChildren(node('p', error.message, {role: 'alert'}));
                        alertError(error);
                    }
                } finally {
                    if (version === revision) {
                        search.disabled = false;
                    }
                }
            }

            async function remove(ids) {
                const message = resource === 'member' ? '将变更成员在册状态。' : '将从日常列表移出，仍保留历史。';
                if (!ids.length || !canWrite) {
                    return;
                }
                if (!(await confirmAction('移除 ' + ids.length + ' 项' + config.name + '？' + message, '确认移除'))) {
                    return;
                }
                batch.disabled = true;
                try {
                    if (ids.length === 1) {
                        await request(resource, 'remove', {id: ids[0]}, true);
                        notify('已移除 1 项' + config.name, 'success');
                    } else {
                        const data = new URLSearchParams();
                        ids.forEach((key) => data.append('ids', key));
                        const outcome = await request(resource, 'batchRemove', data, true);
                        const reasons = outcome.failList.map((failure) => '#' + failure.id + ' ' + failure.reason);
                        notify('批量移除完成：成功 ' + outcome.successCount + ' 项，失败 ' + outcome.failCount + ' 项',
                            outcome.failCount ? 'warn' : 'success', {details: reasons});
                    }
                    await load(activePage);
                } catch (error) {
                    alertError(error);
                    updateSelection();
                }
            }

            filter.addEventListener('submit', (event) => {
                event.preventDefault();
                load(1);
            });
            load(Math.max(1, Number(params.get('pageNum')) || 1));
        }

        async function detail() {
            const message = loading('正在读取详情…');
            main.append(message);
            const row = resource === 'workarea' ? await request(resource, 'geometry', {id: id}) :
                await request(resource, 'detail', {id: id});
            message.remove();
            const item = row.workarea || row;
            const organizations = config.fields.some(([, , type]) => type === 'org') ? await orgOptions() : [];
            const summary = node('dl', null, {class: 'sz-org-summary'});
            const fields = config.fields.slice();
            if (config.types) {
                fields.push(config.types);
            }
            fields.push(['status', '状态', config.status], ['createTime', '创建时间']);
            if (resource === 'workarea') {
                fields.push(['version', '边界版本'], ['areaSize', '面积（公顷）'], ['coordSystem', '坐标系']);
            }
            fields.forEach(([key, label, type]) => {
                if (item[key] !== null && item[key] !== undefined) {
                    const value = type === 'org' ? orgLabel(item[key], organizations) :
                        type === 'coord' ? Number(item[key]).toFixed(6) :
                        (typeof type === 'object' ? type[item[key]] || item[key] : item[key]);
                    summary.append(node('dt', label), node('dd', value));
                }
            });
            main.append(summary);
            const toolbar = node('div', null, {class: 'sz-org-tools'});
            toolbar.append(node('a', '返回列表', {href: link(resource, 'list')}));
            if (canWrite) {
                toolbar.append(node('a', '编辑', {href: link(resource, 'form', {id: id})}));
            }
            main.append(toolbar);
            if (resource === 'workarea') {
                workareaDetails(row);
            }
        }

        function workareaDetails(data) {
            const toolbar = node('div', null, {class: 'sz-org-tools'});
            const workarea = data.workarea;
            toolbar.append(node('a', '查看分区（' + data.partitions.length + '）',
                {href: link('partition', 'list', {workareaId: id})}));
            toolbar.append(node('a', '查看样线样点（' + data.sites.length + '）',
                {href: link('site', 'list', {workareaId: id})}));
            if (data.taskCount !== null && data.taskCount !== undefined) {
                toolbar.append(node('a', '区内任务（' + data.taskCount + '）',
                    {href: context + '/wk/task/list?workareaId=' + encodeURIComponent(id)}));
            } else {
                toolbar.append(node('span', '任务服务待接入'));
            }
            const area = node('div', null, {class: 'sz-geo-map', 'aria-label': '作业区详情地图'});
            const hint = node('p', '', {role: 'status'});
            const history = node('select', null, {'aria-label': '选择历史边界'});
            let map;
            let historyItems;
            const current = JSON.parse(workarea.geometryJson);
            function draw(shape, full) {
                if (!map) {
                    area.textContent = JSON.stringify(shape);
                    return;
                }
                map.clearLayers();
                map.showBoundary(shape, {color: '#2E7D32'}, workarea.workareaName);
                if (full) {
                    data.partitions.forEach((item) => map.showBoundary(JSON.parse(item.geometryJson),
                        {color: '#2E7D32', dashArray: '6 4', fillOpacity: 0.09}, item.partitionName));
                    data.sites.forEach((item) => {
                        if (item.siteType === 'LINE') {
                            map.showBoundary(JSON.parse(item.geometryJson), {color: '#B56221'}, item.siteName || item.siteNo);
                        } else {
                            map.showPoint([item.longitude, item.latitude], item.siteName || item.siteNo);
                        }
                    });
                }
                map.fit();
            }
            main.append(toolbar, area, hint);
            if (window.L) {
                map = sz.geoMap.create(area, {
                    onTileFallback: () => notify('底图加载失败，已切换高德底图（仅作参考）', 'warn')
                });
            } else {
                area.className = 'sz-org-summary';
                hint.textContent = 'Leaflet 地图组件尚未接入，已显示边界坐标。';
            }
            draw(current, true);
            toolbar.append(button('边界历史', async () => {
                try {
                    historyItems = await request('workarea', 'geometry', {id: id, history: 'true'});
                    history.replaceChildren(node('option', '当前边界', {value: ''}));
                    historyItems.forEach((item) => history.append(node('option',
                        '版本 ' + item.version + '　' + item.createTime + (item.changeReason ? '　' + item.changeReason : ''),
                        {value: item.version})));
                    toolbar.append(history);
                } catch (error) {
                    alertError(error);
                }
            }, false));
            history.addEventListener('change', () => {
                const item = historyItems.find((candidate) => String(candidate.version) === history.value);
                draw(item ? JSON.parse(item.geometryJson) : current, !item);
                hint.textContent = item ? '版本 ' + item.version + '，变更人 #' + item.changedBy : '当前边界';
            });

            const lon = node('input', null, {type: 'number', step: '0.000001', 'aria-label': '经度 longitude'});
            const lat = node('input', null, {type: 'number', step: '0.000001', 'aria-label': '纬度 latitude'});
            let source = '手工输入';
            const location = node('div', null, {class: 'sz-org-tools'});
            location.append(field('经度 longitude', lon), field('纬度 latitude', lat),
                button('确认所在范围', async () => {
                    try {
                        const point = sz.geoMap.coordinate(lon.value, lat.value);
                        const inside = await request('workarea', 'geometry', {id: id, longitude: point[0], latitude: point[1]});
                        if (map) map.setPoint(point, true, false);
                        hint.textContent = '当前边界判定：' + (inside ? '在区内' : '在区外') + '　来源 ' + source + '　WGS84';
                        notify(inside ? '该点位于作业区内' : '该点位于作业区外', inside ? 'success' : 'warn');
                    } catch (error) {
                        alertError(error);
                    }
                }, true));
            if (mobile) {
                const gps = button('GPS 定位', async () => {
                    gps.disabled = true;
                    try {
                        const position = await getGps();
                        lon.value = position.longitude;
                        lat.value = position.latitude;
                        source = 'GPS ' + accuracy(position);
                        if (map) map.setPoint([position.longitude, position.latitude], true, false);
                        hint.textContent = source + '，请确认所在范围';
                        notify('已获取当前位置，' + accuracy(position), 'success');
                    } catch (error) {
                        alertError(error);
                    } finally {
                        gps.disabled = false;
                    }
                }, false);
                location.append(gps);
            }
            [lon, lat].forEach((input) => input.addEventListener('input', () => { source = '手工输入'; }));
            main.append(location);
        }

        function getGps() {
            return sz.geoLocation.locate({provider: sz.containerGeolocation, timeout: 12000});
        }

        function accuracy(position) {
            return position.accuracy === null ? '精度未知' : '精度约 ' + Math.round(position.accuracy) + ' 米';
        }

        async function form() {
            if (!(id ? canWrite : canCreate)) {
                throw new Error('当前身份无权编辑此页面');
            }
            const original = id ? await request(resource, 'detail', {id: id}) : {};
            const organizations = config.fields.some(([, , type]) => type === 'org') ? await orgOptions() : [];
            const editor = node('form', null, {class: 'sz-org-form'});
            const fields = {};
            main.append(editor);
            config.fields.forEach(([key, label, type, required, limit]) => {
                if (type === 'account') {
                    return;
                }
                if (type === 'org') {
                    const value = original[key] === undefined || original[key] === null ? params.get(key) : original[key];
                    const choices = key === 'parentId' && id
                        ? organizations.filter((item) => String(item.id) !== String(id)) : organizations;
                    const select = orgSelect(key, required, value, choices);
                    fields[key] = select;
                    if (id && ['orgId', 'workareaId'].includes(key)) {
                        const hidden = node('input', null, {type: 'hidden', name: key, value: select.value});
                        select.disabled = true;
                        editor.append(field(label, select), hidden);
                        return;
                    }
                    editor.append(field(label, select));
                    return;
                }
                const attributes = {name: key};
                const input = type === 'textarea' ? node('textarea', null, attributes) : node('input', null, attributes);
                if (['id', 'integer', 'coord'].includes(type)) {
                    input.type = 'number';
                    input.step = type === 'coord' ? '0.000001' : '1';
                    if (type === 'coord') {
                        input.min = -limit;
                        input.max = limit;
                    } else if (type === 'id') {
                        input.min = key.indexOf('parent') === 0 ? 0 : 1;
                    }
                } else if (type !== 'textarea') {
                    input.type = type;
                }
                if (limit && type !== 'coord') {
                    input.maxLength = limit;
                }
                input.required = Boolean(required);
                const value = original[key] === undefined || original[key] === null ? params.get(key) || '' : original[key];
                input.value = type === 'date' ? String(value).slice(0, 10) : value;
                input.readOnly = Boolean(id && ['orgId', 'workareaId'].includes(key));
                fields[key] = input;
                editor.append(field(label, input));
            });
            if (config.types) {
                const [key, label, values] = config.types;
                fields[key] = menu(values, key);
                if (original[key]) {
                    fields[key].value = original[key];
                }
                editor.append(field(label, fields[key]));
            }
            if (resource === 'member') {
                accountOptions(editor, fields, original);
            } else {
                fields.status = menu(config.status, 'status');
                if (original.status) {
                    fields.status.value = original.status;
                }
                editor.append(field('状态', fields.status));
            }
            if (config.scope === 'geo') {
                geometryEditor(editor, fields, original);
            }
            const toolbar = node('div', null, {class: 'sz-org-tools'});
            const save = node('button', '保存', {type: 'submit', class: 'layui-btn'});
            toolbar.append(save, node('a', '取消', {href: link(resource, 'list')}));
            editor.append(toolbar);

            editor.addEventListener('submit', async (event) => {
                event.preventDefault();
                save.disabled = true;
                save.textContent = '正在保存…';
                const payload = new URLSearchParams(new FormData(editor));
                payload.delete('accountKeyword');
                if (id) {
                    payload.set('id', id);
                }
                if (resource === 'workarea') {
                    payload.set('coordSystem', 'WGS84');
                    if (original.version) {
                        payload.set('version', original.version);
                    }
                }
                try {
                    let saved;
                    try {
                        saved = await request(resource, 'save', payload, true);
                    } catch (error) {
                        if (error.code !== 90013 || !(await confirmAction(error.message, '边界重叠'))) {
                            throw error;
                        }
                        payload.set('confirmOverlap', 'true');
                        saved = await request(resource, 'save', payload, true);
                    }
                    notify('保存成功', 'success');
                    navigate(link(resource, 'detail', {id: saved}));
                } catch (error) {
                    alertError(error);
                    save.disabled = false;
                    save.textContent = '保存';
                }
            });
        }

        function accountOptions(editor, fields, original) {
            const accounts = menu({}, 'userId', '请选择已有账号');
            accounts.required = true;
            if (original.userId) {
                accounts.replaceChildren(node('option', '账号 #' + original.userId, {value: original.userId}));
                editor.append(field('已有账号', accounts));
                return;
            }
            const keyword = node('input', null, {name: 'accountKeyword', minlength: 2, maxlength: 50,
                placeholder: '输入登录名、学号或姓名'});
            const search = button('搜索已有账号', async () => {
                if (!fields.orgId.reportValidity()) {
                    return;
                }
                if (keyword.value.trim().length < 2) {
                    dialog('请输入至少两个字符');
                    return;
                }
                search.disabled = true;
                try {
                    const data = await request('member', 'list', {options: '1', orgId: fields.orgId.value, keyword: keyword.value});
                    accounts.replaceChildren(node('option', data.length ? '请选择已有账号' : '无匹配账号', {value: ''}));
                    data.forEach((option) => accounts.append(node('option',
                        [option.realName, option.username, '#' + option.userId].filter(Boolean).join(' · '), {value: option.userId})));
                    notify(data.length ? '找到 ' + data.length + ' 个可加入账号' : '未找到匹配账号',
                        data.length ? 'success' : 'info');
                } catch (error) {
                    alertError(error);
                } finally {
                    search.disabled = false;
                }
            }, false);
            ['input', 'change'].forEach((event) => fields.orgId.addEventListener(event, () => {
                accounts.replaceChildren(node('option', '请重新搜索已有账号', {value: ''}));
            }));
            editor.append(field('账号搜索', keyword), search, field('选择已有账号', accounts));
        }

        function geometryEditor(editor, fields, original) {
            const area = node('div', null, {class: 'sz-geo-map', 'aria-label': '边界绘制地图'});
            const heading = node('h2', resource === 'site' ? '样线样点坐标' : 'WGS84 边界');
            const help = node('p', '手工输入或地图选点。矩形取两个对角，圆形取圆心与边缘，多边形依次取顶点。');
            const text = node('textarea', null, {name: 'geometryJson', rows: 4, maxlength: 65000,
                spellcheck: 'false', placeholder: '坐标顺序为 [longitude, latitude]'});
            text.value = original.geometryJson || '';
            const source = node('input', null, {type: 'hidden', name: 'createdFrom', value: original.createdFrom || 'HAND'});
            const shape = resource === 'partition' ? menu(workareaType, 'drawingType') : fields.workareaType;
            const toolbar = node('div', null, {class: 'sz-org-tools'});
            const coordinates = field('边界或样线 JSON', text);
            const pointLongitude = fields.centerLongitude || fields.longitude;
            const pointLatitude = fields.centerLatitude || fields.latitude;
            if (!window.L) {
                help.textContent = 'Leaflet 地图组件尚未接入，可手填坐标和边界。';
                source.value = 'HAND';
                editor.append(heading, help, coordinates, source);
                const sync = () => {
                    const requiresGeometry = resource !== 'site' || fields.siteType.value === 'LINE';
                    coordinates.hidden = !requiresGeometry;
                    text.disabled = !requiresGeometry;
                    text.required = requiresGeometry;
                };
                if (fields.siteType) fields.siteType.addEventListener('change', sync);
                sync();
                return;
            }
            editor.append(heading, help, toolbar, area, coordinates, source);
            const map = sz.geoMap.create(area, {
                onTileFallback: () => notify('底图加载失败，已切换高德底图（仅作参考）', 'warn'),
                onPoint: (point) => {
                    setPointFields(point);
                    source.value = 'MAP';
                },
                onGeometry: (boundary) => {
                    text.value = boundary ? JSON.stringify(boundary) : '';
                    source.value = 'MAP';
                    if (boundary && pointLongitude && !pointLongitude.value && !pointLatitude.value) {
                        const point = boundary.center || boundary.coordinates[0];
                        setPointFields(point);
                        map.setPoint(point, false, true);
                    }
                }
            });
            if (resource === 'partition') {
                toolbar.append(field('绘制形状', shape));
                text.required = true;
            } else if (resource === 'workarea') {
                text.required = true;
            }

            function setPointFields(point) {
                if (pointLongitude && pointLatitude) {
                    pointLongitude.value = point[0].toFixed(6);
                    pointLatitude.value = point[1].toFixed(6);
                }
            }

            function redraw() {
                if (text.value.trim()) {
                    const geometry = JSON.parse(text.value);
                    if (resource === 'partition') {
                        shape.value = geometry.type;
                    }
                    map.edit(geometry);
                    map.fit();
                }
                if (pointLongitude && pointLongitude.value && pointLatitude.value) {
                    map.setPoint(sz.geoMap.coordinate(pointLongitude.value, pointLatitude.value), !text.value, true);
                }
            }

            if (pointLongitude) {
                toolbar.append(button('地图选点', () => map.setMode('POINT'), false));
                [pointLongitude, pointLatitude].forEach((input) => input.addEventListener('change', () => {
                    try {
                        map.setPoint(sz.geoMap.coordinate(pointLongitude.value, pointLatitude.value), true, true);
                        source.value = 'HAND';
                    } catch (error) {
                        alertError(error);
                    }
                }));
                if (mobile) {
                    const gps = button('GPS 定位', async () => {
                        gps.disabled = true;
                        try {
                            const position = await getGps();
                            const point = [position.longitude, position.latitude];
                            setPointFields(point);
                            map.setPoint(point, true, true);
                            source.value = 'HAND';
                            help.textContent = 'GPS 已回填坐标，' + accuracy(position);
                        } catch (error) {
                            alertError(error);
                        } finally {
                            gps.disabled = false;
                        }
                    }, false);
                    toolbar.append(gps);
                }
            }

            if (fields.workareaId) {
                toolbar.append(button('显示父区', async () => {
                    try {
                        const partitionId = fields.parentPartitionId || fields.partitionId;
                        const boundary = partitionId && partitionId.value > 0 ?
                            await request('partition', 'detail', {id: partitionId.value}) :
                            await request('workarea', 'detail', {id: fields.workareaId.value});
                        map.clearLayers();
                        map.showBoundary(JSON.parse(boundary.geometryJson), {dashArray: '4 4'}, '父区边界');
                        map.fit();
                    } catch (error) {
                        alertError(error);
                    }
                }, false));
            }
            const draw = button('开始绘制', async () => {
                if (text.value && !(await confirmAction('重新绘制将替换当前未保存的边界。继续？', '重新绘制'))) {
                    return;
                }
                map.clearDrawing();
                map.setMode(resource === 'site' ? 'LINE' : shape.value);
            }, false);
            const finish = button('确认绘制', () => {
                try {
                    map.finish();
                    map.setMode('VIEW');
                } catch (error) {
                    alertError(error);
                }
            }, true);
            toolbar.append(draw, finish, button('在地图预览输入', () => {
                try {
                    redraw();
                    source.value = 'HAND';
                } catch (error) {
                    alertError(error);
                }
            }, false), button('重置坐标与边界', () => {
                text.value = original.geometryJson || '';
                map.clearLayers();
                map.clearDrawing();
                map.clearPoint();
                text.value = original.geometryJson || '';
                source.value = original.createdFrom || 'HAND';
                if (pointLongitude) {
                    const longitudeKey = resource === 'workarea' ? 'centerLongitude' : 'longitude';
                    const latitudeKey = resource === 'workarea' ? 'centerLatitude' : 'latitude';
                    pointLongitude.value = original[longitudeKey] ?? '';
                    pointLatitude.value = original[latitudeKey] ?? '';
                }
                redraw();
            }, false));
            text.addEventListener('input', () => { source.value = 'HAND'; });
            if (fields.siteType) {
                const toggleType = () => {
                    const isLine = fields.siteType.value === 'LINE';
                    [coordinates, draw, finish].forEach((element) => { element.hidden = !isLine; });
                    text.required = isLine;
                    text.disabled = !isLine;
                    map.setMode('VIEW');
                };
                fields.siteType.addEventListener('change', toggleType);
                toggleType();
            }
            redraw();
        }

        main.append(navigation());
        if (view === 'form') {
            form().catch((error) => {
                alertError(error);
                main.append(node('p', error.message, {role: 'alert'}));
            });
        } else if (view === 'detail') {
            detail().catch((error) => {
                alertError(error);
                main.append(node('p', error.message, {role: 'alert'}));
            });
        } else {
            list();
        }
    }

    layui.use(["layer"], function () {
        document.querySelectorAll('[data-m8-root]').forEach(begin);
    });
}(window, document));
