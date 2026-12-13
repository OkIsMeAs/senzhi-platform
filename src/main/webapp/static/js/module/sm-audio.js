(function () {
    'use strict';
    var file = document.getElementById('sm-file');
    var local = document.getElementById('sm-local-player');
    var zone = document.getElementById('sm-upload-zone');
    var fileLabel = document.getElementById('sm-file-label');
    var fileError = document.getElementById('sm-file-error');
    var uploadButton = document.getElementById('sm-upload-button');
    var record = document.getElementById('sm-record');
    var previewUrl;
    var uploaded = document.getElementById('sm-uploaded');
    var audioContext = window.AudioContext || window.webkitAudioContext;
    var api = sz.ctx + '/sm/audio/';

    function preview() {
        if (previewUrl) {
            URL.revokeObjectURL(previewUrl);
            previewUrl = null;
        }
        var selected = file.files[0];
        var error = '';
        if (selected && !/\.(wav|mp3)$/i.test(selected.name)) {
            error = '请选择 WAV 或 MP3 音频。';
        } else if (selected && selected.size > 20 * 1024 * 1024) {
            error = '音频不能超过 20 MB。';
        }
        file.setCustomValidity(error);
        fileLabel.textContent = selected ? selected.name : '选择音频';
        fileError.textContent = error;
        fileError.hidden = !error;
        uploadButton.disabled = !selected || !!error;
        local.hidden = uploadButton.disabled;
        if (!local.hidden) {
            previewUrl = URL.createObjectURL(selected);
            local.src = previewUrl;
        } else {
            local.removeAttribute('src');
            local.load();
        }
    }

    file.addEventListener('change', preview);
    zone.addEventListener('dragover', function (event) {
        event.preventDefault();
        zone.classList.add('is-dragging');
    });
    zone.addEventListener('dragleave', function (event) {
        if (!zone.contains(event.relatedTarget)) zone.classList.remove('is-dragging');
    });
    zone.addEventListener('drop', function (event) {
        event.preventDefault();
        zone.classList.remove('is-dragging');
        if (event.dataTransfer.files.length !== 1) {
            fileError.textContent = '请一次拖入一个音频文件。';
            fileError.hidden = false;
            return;
        }
        file.files = event.dataTransfer.files;
        preview();
    });
    if (record) {
        var recorder;
        var status = document.getElementById('sm-record-message');
        record.addEventListener('click', function () {
            if (recorder) {
                recorder();
                return;
            }
            if (!audioContext || !navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
                status.textContent = '此环境无法打开麦克风，可以选择已有的 WAV 或 MP3。';
                return;
            }
            record.disabled = true;
            navigator.mediaDevices.getUserMedia({audio: true}).then(function (stream) {
                var context = new audioContext();
                var source = context.createMediaStreamSource(stream);
                var processor = context.createScriptProcessor(4096, 1, 1);
                var frames = [];
                var timer = setTimeout(function () { if (recorder) recorder(); }, 45000);
                processor.onaudioprocess = function (event) {
                    frames.push(new Float32Array(event.inputBuffer.getChannelData(0)));
                };
                source.connect(processor);
                processor.connect(context.destination);
                context.resume();
                record.textContent = '停止录音';
                status.textContent = '录音中，最多 45 秒。';
                recorder = function () {
                    clearTimeout(timer);
                    recorder = null;
                    source.disconnect();
                    processor.disconnect();
                    stream.getTracks().forEach(function (track) { track.stop(); });
                    context.close();
                    record.textContent = '开始录音';
                    try {
                        if (!frames.length) throw new Error('empty');
                        var transfer = new DataTransfer();
                        transfer.items.add(makeWav(frames, context.sampleRate));
                        file.files = transfer.files;
                        preview();
                        status.textContent = '录音已就绪，试听后可以上传。';
                    } catch (error) {
                        status.textContent = '这段录音未能保存，请重新录制或选择本机文件。';
                    }
                };
            }).catch(function () {
                status.textContent = '麦克风未授权或不可用，可以选择已有音频。';
            }).then(function () {
                record.disabled = false;
            });
        });
    }

    function makeWav(frames, rate) {
        var length = frames.reduce(function (sum, frame) { return sum + frame.length; }, 0);
        var data = new DataView(new ArrayBuffer(44 + length * 2));
        function stringAt(index, value) {
            for (var i = 0; i < value.length; i++) data.setUint8(index + i, value.charCodeAt(i));
        }
        stringAt(0, 'RIFF'); data.setUint32(4, 36 + length * 2, true); stringAt(8, 'WAVE');
        stringAt(12, 'fmt '); data.setUint32(16, 16, true); data.setUint16(20, 1, true);
        data.setUint16(22, 1, true); data.setUint32(24, rate, true); data.setUint32(28, rate * 2, true);
        data.setUint16(32, 2, true); data.setUint16(34, 16, true); stringAt(36, 'data');
        data.setUint32(40, length * 2, true);
        var position = 44;
        frames.forEach(function (frame) {
            for (var i = 0; i < frame.length; i++) {
                data.setInt16(position, Math.round(Math.max(-1, Math.min(1, frame[i])) * 32767), true);
                position += 2;
            }
        });
        return new File([data.buffer], '声音观察.wav', {type: 'audio/wav'});
    }

    if (!uploaded) return;
    var fileId = uploaded.dataset.fileId;
    var player = document.getElementById('sm-player');
    var output = document.getElementById('sm-audio-result');
    var recognize = document.getElementById('sm-recognize');
    var saveSample = document.getElementById('sm-save-audio');
    var actions = document.getElementById('sm-result-actions');
    var taskId;
    var savedObservationId;
    var resumeQuery = false;
    function showDuration() {
        if (Number.isFinite(player.duration)) {
            document.getElementById('sm-duration').textContent = player.duration.toFixed(2) + ' 秒';
        }
    }
    player.addEventListener('loadedmetadata', showDuration);
    if (player.readyState >= 1) showDuration();
    player.addEventListener('play', drawSpectrum, {once: true});
    recognize.addEventListener('click', function () {
        recognize.disabled = true;
        actions.hidden = true;
        if (resumeQuery) {
            showResult('正在查询辨识结果…');
            poll(0);
            return;
        }
        showResult('正在提交辨识任务…');
        sz.ajax({url: api + 'recognize', timeout: 10000, data: {fileId: fileId, mobile: !!record}, success: function (task) {
            taskId = task;
            poll(0);
        }, error: recognitionFailed});
    });
    saveSample.addEventListener('click', function () {
        var data = {fileId: fileId, source: record ? 'MOBILE' : 'WEB'};
        if (savedObservationId) {
            data.observationId = savedObservationId;
        }
        sz.ajax({url: sz.ctx + '/sm/sample/save', data: data, success: function (sample) {
            showResult('已保存样本 ' + sample.sampleNo);
        }});
    });

    function showResult(text, failed) {
        output.textContent = text;
        output.classList.toggle('sm-feedback-error', !!failed);
    }

    function finishQuery(canResume) {
        resumeQuery = canResume;
        recognize.textContent = canResume ? '继续查询' : '开始辨识';
        recognize.disabled = false;
    }

    function recognitionFailed(response, canResume) {
        var data = response && (response.responseJSON || response);
        var message = data && data.msg ? data.msg : '请求失败，请重试';
        finishQuery(!!canResume);
        showResult(message, true);
    }

    function poll(attempt) {
        sz.ajax({url: api + 'status', type: 'get', timeout: 10000, data: {taskId: taskId}, success: function (data) {
            var labels = {PENDING: '待处理', PROCESSING: '处理中', SUCCESS: '成功', FAILED: '失败'};
            var candidates = data.candidates || [];
            var lines = candidates.map(function (item) {
                return (item.speciesName || '待鉴定') + (item.score == null ? '' : ' ' + (Number(item.score) * 100).toFixed(1) + '%');
            });
            showResult((labels[data.status] || '等待状态') + '。' + lines.join('、') + ' '
                + (data.source || '') + ' ' + (data.description || data.errorMsg || ''), data.status === 'FAILED');
            if (data.status === 'SUCCESS' || data.status === 'FAILED') {
                actions.hidden = data.status !== 'SUCCESS';
                finishQuery(false);
                return;
            }
            if (attempt >= 30) {
                showResult('辨识任务仍在后台处理。稍后点「继续查询」查看这次结果。');
                finishQuery(true);
                return;
            }
            setTimeout(function () { poll(attempt + 1); }, 800);
        }, error: function (response) {
            recognitionFailed(response, !response || typeof response.code === 'undefined');
        }});
    }

    ['observe', 'ask'].forEach(function (action) {
        var form = document.getElementById('sm-' + action);
        form.addEventListener('submit', function (event) {
            event.preventDefault();
            var data = {taskId: taskId};
            new FormData(form).forEach(function (value, key) { data[key] = value; });
            sz.ajax({url: api + action, data: data, success: function (id) {
                if (action === 'observe') {
                    savedObservationId = id;
                    saveSample.textContent = '保存样本并关联观察';
                }
                showResult('已提交，编号 ' + id);
                form.reset();
            }});
        });
    });

    function drawSpectrum() {
        if (!audioContext) return;
        var context = new audioContext();
        document.getElementById('sm-spectrum-source').textContent = '声谱来源：浏览器分析当前音频。';
        try {
            var source = context.createMediaElementSource(player);
            var analyser = context.createAnalyser();
            source.connect(analyser);
            analyser.connect(context.destination);
            context.resume();
            analyser.fftSize = 512;
            var bins = new Uint8Array(analyser.frequencyBinCount);
            var canvas = document.getElementById('sm-spectrum');
            var pen = canvas.getContext('2d');
            function draw() {
                if (!player.paused) {
                    analyser.getByteFrequencyData(bins);
                    pen.drawImage(canvas, -1, 0);
                    for (var y = 0; y < canvas.height; y++) {
                        var value = bins[Math.floor(y * bins.length / canvas.height)];
                        pen.fillStyle = 'hsl(149, 43%, ' + Math.round(14 + value * 61 / 255) + '%)';
                        pen.fillRect(canvas.width - 1, canvas.height - y - 1, 1, 1);
                    }
                }
                if (!player.ended && !player.paused) requestAnimationFrame(draw);
            }
            player.addEventListener('play', draw);
            draw();
        } catch (error) {
            document.getElementById('sm-spectrum-source').textContent = '当前浏览器无法绘制声谱。';
        }
    }
}());
