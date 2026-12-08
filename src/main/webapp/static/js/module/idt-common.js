/**
 * 识图模块公共脚本：字典、转义、上传、轮询、结果卡片与标注框绘制。
 * 模块：idt　作者：M3　日期：2026-12-08
 * 命名空间 window.sz.idt。动态文本一律先经 esc 转义再拼入 HTML。
 */
(function (window) {
    'use strict';

    var sz = window.sz;
    var IMAGE_EXTS = ['jpg', 'jpeg', 'png'];
    var IMAGE_MAX_MB = 5;
    var POLL_INTERVAL_MS = 1000;
    var POLL_MAX_TIMES = 60;
    var POLL_WATCHDOG_MS = 6000;

    var TYPES = {
        ANIMAL_IMAGE: {label: '动物识别', hint: '上传野生动物照片，识别物种并给出候选结果。'},
        PLANT_IMAGE: {label: '植物识别', hint: '上传植物的花、叶或整株照片，识别物种并给出候选结果。'},
        INDIVIDUAL_MATCH: {label: '个体比对', hint: '上传带有斑纹等体表特征的照片，比对出疑似个体编号。'},
        UAV_COUNT: {label: '无人机计数', hint: '上传航拍照片，统计画面中的目标数量并标出位置。'},
        AUDIO: {label: '声音识别', hint: ''}
    };
    var STATUS = {
        PENDING: {label: '排队中', cls: 'pending'},
        PROCESSING: {label: '识别中', cls: 'processing'},
        SUCCESS: {label: '识别成功', cls: 'success'},
        FAILED: {label: '识别失败', cls: 'failed'}
    };
    var SOURCES = {SIMULATED: '模拟接口', REMOTE: '远程模型', MANUAL: '人工录入'};
    var MODES = {MOCK: '模拟（MOCK）', REMOTE: '远程（REMOTE）'};

    /** HTML 转义，null 与 undefined 输出空串。 */
    function esc(text) {
        if (text === null || text === undefined) {
            return '';
        }
        return String(text).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
    }

    function typeLabel(code) {
        return TYPES[code] ? TYPES[code].label : (code || '');
    }

    function typeHint(code) {
        return TYPES[code] ? TYPES[code].hint : '';
    }

    function statusLabel(status) {
        return STATUS[status] ? STATUS[status].label : (status || '');
    }

    function statusBadge(status) {
        var item = STATUS[status];
        if (!item) {
            return esc(status);
        }
        return '<span class="sz-idt-badge sz-idt-badge-' + item.cls + '">' + item.label + '</span>';
    }

    function mockBadge(task) {
        var simulated = task && (task.simulated || task.callMode === 'MOCK' || task.source === 'SIMULATED');
        return simulated ? '<span class="sz-idt-badge sz-idt-badge-mock">模拟结果</span>' : '';
    }

    function sourceLabel(source) {
        return SOURCES[source] || source || '';
    }

    function modeLabel(mode) {
        return MODES[mode] || mode || '';
    }

    /** 置信度 0—1 转百分比文本，保留一位小数。 */
    function percent(score) {
        var num = Number(score);
        if (score === null || score === undefined || isNaN(num)) {
            return '';
        }
        return (Math.round(num * 1000) / 10).toFixed(1) + '%';
    }

    function percentWidth(score) {
        var num = Number(score);
        if (score === null || score === undefined || isNaN(num)) {
            return 0;
        }
        return Math.max(0, Math.min(100, Math.round(num * 100)));
    }

    function costText(costMs) {
        if (costMs === null || costMs === undefined) {
            return '';
        }
        return costMs >= 1000 ? (Math.round(costMs / 100) / 10) + ' 秒' : costMs + ' 毫秒';
    }

    function sizeText(bytes) {
        if (bytes >= 1024 * 1024) {
            return (Math.round(bytes / 1024 / 1024 * 100) / 100) + ' MB';
        }
        return Math.max(1, Math.round(bytes / 1024)) + ' KB';
    }

    function previewUrl(fileId) {
        return sz.ctx + '/file/preview?id=' + encodeURIComponent(fileId);
    }

    function viewUrl(taskId) {
        return sz.ctx + '/idt/task/view?id=' + encodeURIComponent(taskId);
    }

    /** 物种档案地址。地址由 M2 提供，联调时只改这一处。 */
    function speciesUrl(speciesId) {
        return sz.ctx + '/kn/species/detail?id=' + encodeURIComponent(speciesId);
    }

    /** 提交前校验图片，返回错误提示；通过时返回空串。服务端仍会再校验一遍。 */
    function checkImage(file) {
        if (!file) {
            return '请先选择要识别的图片';
        }
        var name = file.name || '';
        var dot = name.lastIndexOf('.');
        var ext = dot < 0 ? '' : name.substring(dot + 1).toLowerCase();
        if (IMAGE_EXTS.indexOf(ext) < 0) {
            return '仅支持 JPG、PNG 图片，请更换文件后重试';
        }
        if (file.size === 0) {
            return '文件内容为空，请更换图片后重试';
        }
        if (file.size > IMAGE_MAX_MB * 1024 * 1024) {
            return '图片超过 ' + IMAGE_MAX_MB + 'MB（当前 ' + sizeText(file.size) + '），请压缩后重试';
        }
        return '';
    }

    /**
     * 上传图片并创建识别任务。sz.ajax 目前不能发送 FormData，这里按它的约定单独处理：
     * 同样带 X-Requested-With，同样按 code 判断成败、401 跳登录。
     * options: {file, taskType, success(task), error(res)}
     */
    function upload(options) {
        var form = new window.FormData();
        form.append('file', options.file);
        form.append('taskType', options.taskType);
        form.append('clientType', 'WEB');
        layui.jquery.ajax({
            url: sz.ctx + '/idt/task/create',
            type: 'post',
            data: form,
            processData: false,
            contentType: false,
            dataType: 'json',
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            success: function (res) {
                if (res && res.code === 0) {
                    options.success(res.data, res);
                    return;
                }
                layui.layer.msg((res && res.msg) || '提交失败');
                if (options.error) {
                    options.error(res);
                }
            },
            error: function (xhr) {
                if (xhr.status === 401) {
                    layui.layer.msg('登录已失效，请重新登录');
                    window.setTimeout(function () {
                        window.location.href = sz.ctx + '/sys/auth/login';
                    }, 800);
                    return;
                }
                layui.layer.msg(xhr.status === 413 ? '图片过大，服务器拒绝接收' : '上传失败：' + (xhr.status || '网络错误'));
                if (options.error) {
                    options.error(null);
                }
            }
        });
    }

    /**
     * 轮询任务直到结束。handlers: {update(task), done(task), giveUp()}，返回 {stop()}。
     * 单次请求没有回应时由看门狗接着轮询，累计到上限后放弃并交给 giveUp。
     */
    function poll(taskId, handlers) {
        var times = 0;
        var stopped = false;
        var timer = null;

        function schedule() {
            if (!stopped) {
                timer = window.setTimeout(tick, POLL_INTERVAL_MS);
            }
        }

        function tick() {
            if (stopped) {
                return;
            }
            times++;
            if (times > POLL_MAX_TIMES) {
                stopped = true;
                if (handlers.giveUp) {
                    handlers.giveUp();
                }
                return;
            }
            var settled = false;
            var watchdog = window.setTimeout(function () {
                if (!settled) {
                    settled = true;
                    schedule();
                }
            }, POLL_WATCHDOG_MS);
            sz.ajax({
                url: sz.ctx + '/idt/task/detail',
                type: 'get',
                data: {id: taskId},
                success: function (task) {
                    if (settled || stopped) {
                        return;
                    }
                    settled = true;
                    window.clearTimeout(watchdog);
                    if (task.status === 'SUCCESS' || task.status === 'FAILED') {
                        stopped = true;
                        handlers.done(task);
                        return;
                    }
                    if (handlers.update) {
                        handlers.update(task);
                    }
                    schedule();
                },
                error: function () {
                    if (settled || stopped) {
                        return;
                    }
                    settled = true;
                    stopped = true;
                    window.clearTimeout(watchdog);
                    if (handlers.giveUp) {
                        handlers.giveUp();
                    }
                }
            });
        }

        tick();
        return {
            stop: function () {
                stopped = true;
                if (timer) {
                    window.clearTimeout(timer);
                }
            }
        };
    }

    /** 重新识别：用原文件新建任务，成功后回调新任务。 */
    function retry(taskId, success, error) {
        sz.ajax({
            url: sz.ctx + '/idt/task/retry',
            data: {id: taskId, clientType: 'WEB'},
            success: success,
            error: error
        });
    }

    function topCandidate(task) {
        var list = task.candidates || [];
        for (var i = 0; i < list.length; i++) {
            if (list[i].isTop === 1) {
                return list[i];
            }
        }
        return list.length ? list[0] : null;
    }

    function scoreHtml(score) {
        if (score === null || score === undefined) {
            return '';
        }
        return '<div class="sz-idt-score"><div class="sz-idt-score-bar"><i style="width:' + percentWidth(score)
            + '%"></i></div><span class="sz-idt-score-num">' + percent(score) + '</span></div>';
    }

    function metaHtml(task) {
        var rows = [
            ['任务编号', esc(task.taskNo)],
            ['任务类型', esc(task.taskTypeName || typeLabel(task.taskType))],
            ['任务状态', statusBadge(task.status)],
            ['结果来源', esc(sourceLabel(task.source)) || '—'],
            ['调用模式', esc(modeLabel(task.callMode))],
            ['识别耗时', esc(costText(task.costMs)) || '—'],
            ['提交时间', esc(task.createTime)],
            ['原始文件', esc(task.fileName) || '—']
        ];
        var html = '<dl class="sz-idt-meta">';
        for (var i = 0; i < rows.length; i++) {
            html += '<dt>' + rows[i][0] + '</dt><dd>' + rows[i][1] + '</dd>';
        }
        return html + '</dl>';
    }

    function headHtml(task, title) {
        return '<div class="sz-idt-result-head"><span class="sz-idt-result-title">' + title + '</span>'
            + mockBadge(task) + statusBadge(task.status) + '</div>';
    }

    function emptyHtml() {
        return '<div class="sz-idt-empty"><i class="layui-icon layui-icon-camera"></i>'
            + '选择任务类型并上传图片后，点击“开始识别”<br>识别结果会显示在这里</div>';
    }

    function runningHtml(task) {
        var processing = task.status === 'PROCESSING';
        return headHtml(task, '识别结果')
            + '<div class="sz-idt-running">'
            + '<i class="layui-icon layui-icon-loading layui-anim layui-anim-rotate layui-anim-loop"></i>'
            + '<div class="sz-idt-steps"><span class="sz-idt-step-done">已提交</span>'
            + '<span class="' + (processing ? 'sz-idt-step-done' : 'sz-idt-step-on') + '">排队中</span>'
            + '<span class="' + (processing ? 'sz-idt-step-on' : '') + '">识别中</span><span>完成</span></div>'
            + '<div>' + (processing ? '正在识别，请稍候…' : '任务已提交，正在排队…') + '</div>'
            + '<small>任务编号 ' + esc(task.taskNo) + '，离开本页不影响识别，可稍后到“识别历史”查看</small></div>';
    }

    function actionsHtml(task, options) {
        var html = '<div class="sz-idt-actions">';
        if (options.showView) {
            html += '<a class="layui-btn layui-btn-sm sz-btn-primary" href="' + viewUrl(task.id) + '">查看详情</a>';
        }
        if (task.status === 'SUCCESS' && task.topSpeciesId) {
            html += '<a class="layui-btn layui-btn-sm layui-btn-primary" target="_blank" href="'
                + speciesUrl(task.topSpeciesId) + '">物种档案</a>';
        }
        html += '<button type="button" class="layui-btn layui-btn-sm layui-btn-primary" data-idt-act="retry" data-id="'
            + esc(task.id) + '">重新识别</button>';
        if (task.status === 'SUCCESS') {
            html += '<button type="button" class="layui-btn layui-btn-sm layui-btn-disabled" disabled '
                + 'title="保存为观察记录由野外任务模块提供，接口联调后开放">保存为观察</button>'
                + '<button type="button" class="layui-btn layui-btn-sm layui-btn-disabled" disabled '
                + 'title="专家求证由专家模块提供，接口联调后开放">请专家确认</button>';
        }
        return html + '</div>';
    }

    function failedHtml(task, options) {
        return headHtml(task, '识别结果')
            + '<div class="sz-idt-fail"><div class="sz-idt-fail-title">识别失败</div>'
            + '<div class="sz-idt-fail-msg">' + (esc(task.errorMsg) || '识别未能完成，请重新识别') + '</div>'
            + (task.errorCode ? '<div class="sz-idt-fail-code">错误码 ' + esc(task.errorCode) + '</div>' : '')
            + '</div>' + metaHtml(task) + actionsHtml(task, options);
    }

    function candidatesHtml(task) {
        var list = task.candidates || [];
        var html = '<div class="sz-idt-sub-title">候选结果</div><ol class="sz-idt-cands">';
        for (var i = 0; i < list.length; i++) {
            var item = list[i];
            html += '<li' + (item.isTop === 1 ? ' class="sz-idt-cand-top"' : '') + '>'
                + '<span class="sz-idt-cand-rank">' + esc(item.rank) + '</span>'
                + '<span class="sz-idt-cand-name">' + (esc(item.name) || '未给出物种')
                + (item.individualNo ? '<small>个体 ' + esc(item.individualNo) + '</small>' : '')
                + (item.scientificName ? '<em>' + esc(item.scientificName) + '</em>' : '') + '</span>'
                + scoreHtml(item.score) + '</li>';
        }
        return html + '</ol>';
    }

    function successHtml(task, options) {
        var top = topCandidate(task) || {};
        var extra = '';
        if (task.taskType === 'UAV_COUNT' && task.targetCount !== null && task.targetCount !== undefined) {
            extra += '<div class="sz-idt-top-extra"><b>' + esc(task.targetCount) + '</b>个目标，位置已在图上标出</div>';
        }
        if (top.individualNo) {
            extra += '<div class="sz-idt-top-extra">疑似个体编号：' + esc(top.individualNo) + '</div>';
        }
        var html = headHtml(task, '识别结果')
            + '<div class="sz-idt-top"><div class="sz-idt-top-name">' + (esc(top.name) || '未给出物种') + '</div>'
            + '<div class="sz-idt-top-latin">' + esc(top.scientificName) + '</div>'
            + scoreHtml(top.score) + extra + '</div>'
            + candidatesHtml(task) + metaHtml(task) + actionsHtml(task, options);
        if (task.simulated) {
            html += '<p class="sz-idt-note">当前为模拟接口返回的结果，仅用于演示识别流程，不代表真实鉴定结论。</p>';
        }
        return html;
    }

    /**
     * 生成结果卡片 HTML。task 为空时输出空状态。
     * options: {showView: 是否显示“查看详情”}
     */
    function resultHtml(task, options) {
        var opts = options || {};
        if (!task) {
            return emptyHtml();
        }
        if (task.status === 'PENDING' || task.status === 'PROCESSING') {
            return runningHtml(task);
        }
        if (task.status === 'FAILED') {
            return failedHtml(task, opts);
        }
        return successHtml(task, opts);
    }

    /** 轮询超时仍未结束时的提示卡片。 */
    function pendingTooLongHtml(task) {
        return headHtml(task, '识别结果')
            + '<div class="sz-idt-running"><div>识别仍在进行，耗时比预期长。</div>'
            + '<small>任务编号 ' + esc(task.taskNo) + '，可稍后到“识别历史”查看结果</small></div>'
            + '<div class="sz-idt-actions"><a class="layui-btn layui-btn-sm sz-btn-primary" href="'
            + viewUrl(task.id) + '">查看详情</a></div>';
    }

    /**
     * 按图片当前显示尺寸把标注框画到覆盖其上的画布。坐标以原图像素为准，按显示比例缩放。
     * 图片尚未加载完成时不绘制。
     */
    function drawBoxes(img, canvas, boxes) {
        if (!img || !canvas) {
            return;
        }
        var width = img.clientWidth;
        var height = img.clientHeight;
        canvas.width = width;
        canvas.height = height;
        canvas.style.width = width + 'px';
        canvas.style.height = height + 'px';
        var ctx = canvas.getContext('2d');
        ctx.clearRect(0, 0, width, height);
        if (!boxes || !boxes.length || !img.naturalWidth || !width) {
            return;
        }
        var scale = width / img.naturalWidth;
        ctx.lineWidth = 2;
        ctx.font = '12px Arial';
        ctx.textBaseline = 'top';
        for (var i = 0; i < boxes.length; i++) {
            var box = boxes[i];
            var x = box.x * scale;
            var y = box.y * scale;
            ctx.strokeStyle = '#ffeb3b';
            ctx.strokeRect(x, y, box.w * scale, box.h * scale);
            var tag = String(i + 1);
            var tagWidth = ctx.measureText(tag).width + 8;
            ctx.fillStyle = '#2E7D32';
            ctx.fillRect(x, y, tagWidth, 16);
            ctx.fillStyle = '#fff';
            ctx.fillText(tag, x + 4, y + 2);
        }
    }

    /** 解析地址栏查询串为对象。 */
    function parseQuery() {
        var result = {};
        var text = window.location.search.replace(/^\?/, '');
        if (!text) {
            return result;
        }
        var parts = text.split('&');
        for (var i = 0; i < parts.length; i++) {
            var pos = parts[i].indexOf('=');
            var key = pos < 0 ? parts[i] : parts[i].substring(0, pos);
            var value = pos < 0 ? '' : parts[i].substring(pos + 1);
            try {
                result[decodeURIComponent(key)] = decodeURIComponent(value.replace(/\+/g, ' '));
            } catch (e) {
                result[key] = value;
            }
        }
        return result;
    }

    /** 对象转查询串，跳过空值。 */
    function toQuery(params) {
        var parts = [];
        for (var key in params) {
            if (params.hasOwnProperty(key) && params[key] !== '' && params[key] !== null
                && params[key] !== undefined) {
                parts.push(encodeURIComponent(key) + '=' + encodeURIComponent(params[key]));
            }
        }
        return parts.join('&');
    }

    sz.idt = {
        esc: esc,
        typeLabel: typeLabel,
        typeHint: typeHint,
        statusLabel: statusLabel,
        statusBadge: statusBadge,
        mockBadge: mockBadge,
        sourceLabel: sourceLabel,
        modeLabel: modeLabel,
        percent: percent,
        costText: costText,
        sizeText: sizeText,
        previewUrl: previewUrl,
        viewUrl: viewUrl,
        speciesUrl: speciesUrl,
        checkImage: checkImage,
        upload: upload,
        poll: poll,
        retry: retry,
        resultHtml: resultHtml,
        pendingTooLongHtml: pendingTooLongHtml,
        drawBoxes: drawBoxes,
        parseQuery: parseQuery,
        toQuery: toQuery
    };
})(window);
