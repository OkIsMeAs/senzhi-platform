/**
 * 识别任务详情：加载任务、展示原图与标注框、结果卡片、同文件历史记录；进行中的任务自动轮询。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
layui.use(['layer'], function () {
    'use strict';

    var $ = layui.jquery;
    var layer = layui.layer;
    var idt = sz.idt;
    var taskId = idt.parseQuery().id;
    var img = document.getElementById('idtImg');
    var canvas = document.getElementById('idtCanvas');
    var state = {task: null, boxes: [], poller: null, imageFileId: null};

    function historyHtml(list) {
        if (!list || !list.length) {
            return '<p class="sz-tip">这张图片只识别过这一次。点击“重新识别”会新建一条记录，本次结果保持不变。</p>';
        }
        var html = '<table class="layui-table" lay-size="sm"><thead><tr><th>任务编号</th><th>任务类型</th>'
            + '<th>状态</th><th>识别结果</th><th>置信度</th><th>结果来源</th><th>提交时间</th></tr></thead><tbody>';
        for (var i = 0; i < list.length; i++) {
            var row = list[i];
            var success = row.status === 'SUCCESS';
            html += '<tr><td><a class="sz-idt-link" href="' + idt.viewUrl(row.id) + '">' + idt.esc(row.taskNo)
                + '</a></td><td>' + idt.esc(row.taskTypeName || idt.typeLabel(row.taskType))
                + '</td><td>' + idt.statusBadge(row.status)
                + '</td><td>' + (success ? (idt.esc(row.topSpeciesName) || '—') : (idt.esc(row.errorMsg) || '—'))
                + '</td><td>' + (success ? (idt.percent(row.topScore) || '—') : '—')
                + '</td><td>' + (success && row.simulated ? idt.mockBadge(row)
                    : (idt.esc(success ? idt.sourceLabel(row.source) : idt.modeLabel(row.callMode)) || '—'))
                + '</td><td>' + idt.esc(row.createTime) + '</td></tr>';
        }
        return html + '</tbody></table>';
    }

    function showImage(task) {
        if (state.imageFileId === task.fileId) {
            return;
        }
        state.imageFileId = task.fileId;
        $('#idtImgMissing').hide();
        $('#idtStage').show();
        img.src = idt.previewUrl(task.fileId);
    }

    function render(task) {
        state.task = task;
        state.boxes = task.status === 'SUCCESS' && task.boxes ? task.boxes : [];
        $('#idtResult').html(idt.resultHtml(task, {showView: false}));
        $('#idtHistory').html(historyHtml(task.history));
        showImage(task);
        idt.drawBoxes(img, canvas, state.boxes);
    }

    function watch(task) {
        if (state.poller) {
            state.poller.stop();
        }
        state.poller = idt.poll(task.id, {
            update: function (latest) {
                if (latest.status !== state.task.status) {
                    render(latest);
                }
            },
            done: render,
            giveUp: function () {
                $('#idtResult').html(idt.pendingTooLongHtml(state.task));
            }
        });
    }

    function load() {
        if (!taskId || !/^\d+$/.test(taskId)) {
            $('#idtResult').html('<div class="sz-idt-empty">缺少任务编号，请从识别历史进入</div>');
            $('#idtHistory').html('');
            $('#idtStage').hide();
            return;
        }
        sz.ajax({
            url: sz.ctx + '/idt/task/detail',
            type: 'get',
            data: {id: taskId},
            success: function (task) {
                render(task);
                if (task.status === 'PENDING' || task.status === 'PROCESSING') {
                    watch(task);
                }
            },
            error: function (res) {
                $('#idtResult').html('<div class="sz-idt-empty">' + (idt.esc(res && res.msg) || '任务加载失败') + '</div>');
                $('#idtHistory').html('');
                $('#idtStage').hide();
            }
        });
    }

    $('#idtResult').on('click', '[data-idt-act="retry"]', function () {
        var button = $(this);
        button.prop('disabled', true);
        idt.retry(button.attr('data-id'), function (task) {
            layer.msg('已重新提交识别');
            window.location.href = idt.viewUrl(task.id);
        }, function () {
            button.prop('disabled', false);
        });
    });

    $('#idtBack').on('click', function () {
        if (document.referrer && document.referrer.indexOf(window.location.host) >= 0 && window.history.length > 1) {
            window.history.back();
        } else {
            window.location.href = sz.ctx + '/idt/task/history';
        }
    });

    $(img).on('load', function () {
        idt.drawBoxes(img, canvas, state.boxes);
    }).on('error', function () {
        $('#idtStage').hide();
        $('#idtImgMissing').show();
    });
    $(window).on('resize', function () {
        idt.drawBoxes(img, canvas, state.boxes);
    });

    load();
});
