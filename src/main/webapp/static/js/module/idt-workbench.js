/**
 * 识图工作台：任务类型切换、图片选择与预览、提交识别、轮询并展示结果。
 * 模块：idt　作者：M3　日期：2026-12-08
 */
layui.use(['layer'], function () {
    'use strict';

    var $ = layui.jquery;
    var layer = layui.layer;
    var idt = sz.idt;
    var TYPES = ['ANIMAL_IMAGE', 'PLANT_IMAGE', 'INDIVIDUAL_MATCH', 'UAV_COUNT'];

    var state = {type: 'ANIMAL_IMAGE', file: null, objectUrl: null, task: null, boxes: [], poller: null, busy: false};
    var img = document.getElementById('idtImg');
    var canvas = document.getElementById('idtCanvas');

    function setBusy(busy) {
        state.busy = busy;
        $('#idtTypes .sz-idt-type, #idtPick, #idtFile').prop('disabled', busy);
        $('#idtStart').prop('disabled', busy).toggleClass('layui-btn-disabled', busy)
            .text(busy ? '识别中…' : '开始识别');
    }

    function showResult(task) {
        state.task = task;
        state.boxes = task && task.status === 'SUCCESS' && task.boxes ? task.boxes : [];
        $('#idtResult').html(idt.resultHtml(task, {showView: true}));
        idt.drawBoxes(img, canvas, state.boxes);
    }

    function selectType(type) {
        state.type = TYPES.indexOf(type) < 0 ? 'ANIMAL_IMAGE' : type;
        $('#idtTypes .sz-idt-type').each(function () {
            var selected = $(this).attr('data-type') === state.type;
            $(this).toggleClass('sz-idt-type-on', selected).attr('aria-pressed', String(selected));
        });
        $('#idtHint').text(idt.typeHint(state.type));
        $('#idtResult').attr('data-type', state.type);
    }

    function fileInfo(text, isError) {
        $('#idtFileInfo').text(text).toggleClass('sz-idt-fileinfo-err', !!isError);
    }

    function clearFile() {
        if (state.objectUrl) {
            window.URL.revokeObjectURL(state.objectUrl);
        }
        state.file = null;
        state.objectUrl = null;
        $('#idtFile').val('');
        $('#idtStage').hide();
        $('#idtDropEmpty').show();
        $('#idtDrop').removeClass('sz-idt-drop-has');
        $('#idtPick').text('选择图片');
        img.removeAttribute('src');
    }

    function acceptFile(file) {
        if (state.busy || !file) {
            return;
        }
        var problem = idt.checkImage(file);
        if (problem) {
            clearFile();
            showResult(null);
            fileInfo(problem, true);
            return;
        }
        if (state.objectUrl) {
            window.URL.revokeObjectURL(state.objectUrl);
        }
        state.file = file;
        state.objectUrl = window.URL.createObjectURL(file);
        showResult(null);
        img.src = state.objectUrl;
        $('#idtDropEmpty').hide();
        $('#idtStage').show();
        $('#idtDrop').addClass('sz-idt-drop-has');
        $('#idtPick').text('重新上传');
        fileInfo(file.name + '（' + idt.sizeText(file.size) + '）', false);
    }

    function watch(task) {
        if (state.poller) {
            state.poller.stop();
        }
        setBusy(true);
        showResult(task);
        state.poller = idt.poll(task.id, {
            update: function (latest) {
                if (latest.status !== state.task.status) {
                    showResult(latest);
                }
            },
            done: function (latest) {
                setBusy(false);
                showResult(latest);
            },
            giveUp: function () {
                setBusy(false);
                $('#idtResult').html(idt.pendingTooLongHtml(state.task));
            }
        });
    }

    function start() {
        if (state.busy) {
            return;
        }
        var problem = idt.checkImage(state.file);
        if (problem) {
            layer.msg(problem);
            fileInfo(problem, true);
            return;
        }
        setBusy(true);
        idt.upload({
            file: state.file,
            taskType: state.type,
            success: watch,
            error: function () {
                setBusy(false);
            }
        });
    }

    $('#idtTypes').on('click', '.sz-idt-type', function () {
        if (state.busy) {
            return;
        }
        var type = $(this).attr('data-type');
        if (type !== state.type) {
            selectType(type);
            showResult(null);
        }
    });

    $('#idtPick, #idtDropEmpty').on('click', function () {
        if (!state.busy) {
            $('#idtFile').trigger('click');
        }
    });

    $('#idtFile').on('change', function () {
        if (this.files && this.files.length) {
            acceptFile(this.files[0]);
        }
    });

    $('#idtDrop').on('dragenter dragover', function (event) {
        event.preventDefault();
        if (!state.busy) {
            $(this).addClass('sz-idt-drop-over');
        }
    }).on('dragleave drop', function (event) {
        event.preventDefault();
        $(this).removeClass('sz-idt-drop-over');
        var transfer = event.originalEvent.dataTransfer;
        if (event.type === 'drop' && transfer && transfer.files && transfer.files.length) {
            acceptFile(transfer.files[0]);
        }
    });

    $('#idtStart').on('click', start);

    $('#idtResult').on('click', '[data-idt-act="retry"]', function () {
        if (state.busy) {
            return;
        }
        setBusy(true);
        idt.retry($(this).attr('data-id'), watch, function () {
            setBusy(false);
        });
    });

    $(img).on('load', function () {
        idt.drawBoxes(img, canvas, state.boxes);
    });
    $(window).on('resize', function () {
        idt.drawBoxes(img, canvas, state.boxes);
    });

    // 高光只跟随鼠标，触屏操作和减少动态效果模式不触发布局测量。
    var shineEnabled = window.matchMedia('(hover: hover) and (prefers-reduced-motion: no-preference)');
    var shineFrame;
    document.querySelectorAll('.sz-idt-work > .sz-panel').forEach(function (panel) {
        panel.addEventListener('pointermove', function (event) {
            if (!shineEnabled.matches || event.pointerType !== 'mouse') return;
            cancelAnimationFrame(shineFrame);
            shineFrame = requestAnimationFrame(function () {
                var rect = panel.getBoundingClientRect();
                panel.style.setProperty('--shine-x', (event.clientX - rect.left) + 'px');
                panel.style.setProperty('--shine-y', (event.clientY - rect.top) + 'px');
            });
        });
    });

    selectType(idt.parseQuery().type);
    showResult(null);
});
