<%@ page pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="观察记录编辑"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="野外作业 / 观察记录 / 编辑"/></jsp:include>

<div class="sz-panel">
    <h3 id="formTitle">新增观察记录</h3>
    <form class="layui-form" id="obsForm" onsubmit="return false;">
        <input type="hidden" id="id">
        <div class="layui-form-item">
            <label class="layui-form-label">观察编号</label>
            <div class="layui-input-block">
                <input id="obsNo" class="layui-input" style="width:240px" placeholder="留空由服务端生成 OB-0001">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">观察时间</label>
            <div class="layui-input-block"><input id="observeTime" class="layui-input" style="width:240px"
                                                 placeholder="2026-12-10 09:30"></div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">坐标</label>
            <div class="layui-input-block">
                <input id="longitude" class="layui-input" style="width:200px;display:inline-block" placeholder="经度">
                <input id="latitude" class="layui-input" style="width:200px;display:inline-block" placeholder="纬度">
                <span class="sz-tip">WGS84，保留六位小数</span>
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">物种</label>
            <div class="layui-input-block">
                <input id="speciesId" class="layui-input" style="width:160px;display:inline-block" placeholder="物种主键">
                <input id="speciesName" class="layui-input" style="width:240px;display:inline-block" placeholder="暂定名">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">数量</label>
            <div class="layui-input-block"><input id="quantity" class="layui-input" style="width:160px" value="1"></div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">生境</label>
            <div class="layui-input-block"><input id="habitat" class="layui-input" maxlength="200"></div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">行为</label>
            <div class="layui-input-block"><input id="behavior" class="layui-input" maxlength="100"></div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">关联任务</label>
            <div class="layui-input-block">
                <input id="taskId" class="layui-input" style="width:160px;display:inline-block" placeholder="任务主键">
                <input id="pointId" class="layui-input" style="width:160px;display:inline-block" placeholder="计划点主键">
                <input id="workareaId" class="layui-input" style="width:160px;display:inline-block" placeholder="作业区主键">
            </div>
        </div>
        <div class="layui-form-item">
            <label class="layui-form-label">是否公开</label>
            <div class="layui-input-block">
                <select id="isPublic" lay-ignore class="layui-input" style="width:160px">
                    <option value="0">否</option>
                    <option value="1">是</option>
                </select>
            </div>
        </div>
        <div class="layui-form-item layui-form-text">
            <label class="layui-form-label">备注</label>
            <div class="layui-input-block"><textarea id="remark" class="layui-textarea" style="height:100px"
                                                     maxlength="500"></textarea></div>
        </div>
        <div class="layui-form-item">
            <button class="layui-btn sz-btn-primary" id="btnSave">保存</button>
            <button class="layui-btn layui-btn-normal" id="btnSaveSubmit">保存并提交</button>
            <button class="layui-btn layui-btn-primary" id="btnBack">返回列表</button>
        </div>
    </form>
</div>

<div class="sz-panel" style="margin-top:16px" id="mediaBox">
    <h3>媒体附件</h3>
    <div class="sz-toolbar">
        <input type="file" id="file" class="layui-input" style="width:300px">
        <button class="layui-btn layui-btn-normal" id="btnUpload">上传附件</button>
        <span class="sz-tip">上传走 M1 文件服务，关联类型固定 OBSERVATION_MEDIA。</span>
    </div>
    <div id="mediaTip" class="sz-tip"></div>
</div>

<script>
    layui.use(['layer'], function () {
        var layer = layui.layer, $ = layui.jquery;

        function argOf(name) {
            var match = new RegExp('[?&]' + name + '=([^&]*)').exec(location.search);
            return match ? decodeURIComponent(match[1]) : '';
        }

        var id = argOf('id');
        if (id) {
            $('#formTitle').text('编辑观察记录');
            sz.ajax({
                url: sz.ctx + '/obs/observation/detail', type: 'get', data: {id: id},
                success: function (d) {
                    $('#id').val(d.id);
                    $('#obsNo').val(d.obsNo);
                    $('#observeTime').val(d.observeTime);
                    $('#longitude').val(d.longitude);
                    $('#latitude').val(d.latitude);
                    $('#speciesId').val(d.speciesId || '');
                    $('#speciesName').val(d.speciesName || '');
                    $('#quantity').val(d.quantity);
                    $('#habitat').val(d.habitat || '');
                    $('#behavior').val(d.behavior || '');
                    $('#taskId').val(d.taskId || '');
                    $('#pointId').val(d.pointId || '');
                    $('#workareaId').val(d.workareaId || '');
                    $('#isPublic').val(d.isPublic);
                    $('#remark').val(d.remark || '');
                    $('#mediaTip').text('已上传附件数：' + (d.mediaCount || 0));
                }
            });
        }

        function collect() {
            return {
                id: $('#id').val() || undefined,
                obsNo: $('#obsNo').val(), observeTime: $('#observeTime').val(),
                longitude: $('#longitude').val(), latitude: $('#latitude').val(),
                speciesId: $('#speciesId').val(), speciesName: $('#speciesName').val(),
                quantity: $('#quantity').val(), habitat: $('#habitat').val(), behavior: $('#behavior').val(),
                taskId: $('#taskId').val(), pointId: $('#pointId').val(), workareaId: $('#workareaId').val(),
                isPublic: $('#isPublic').val(), remark: $('#remark').val()
            };
        }

        function save(thenSubmit) {
            sz.ajax({
                url: sz.ctx + '/obs/observation/save', data: collect(),
                success: function (newId) {
                    id = newId;
                    $('#id').val(newId);
                    layer.msg('保存成功');
                    if (thenSubmit) {
                        sz.ajax({
                            url: sz.ctx + '/obs/observation/submit', data: {id: newId},
                            success: function () { layer.msg('已提交'); }
                        });
                    }
                }
            });
        }

        $('#btnSave').on('click', function () { save(false); });
        $('#btnSaveSubmit').on('click', function () { save(true); });
        $('#btnBack').on('click', function () { location.href = sz.ctx + '/obs/observation'; });

        $('#btnUpload').on('click', function () {
            if (!id) {
                layer.msg('请先保存记录');
                return;
            }
            var file = $('#file')[0].files[0];
            if (!file) {
                layer.msg('请选择文件');
                return;
            }
            var form = new FormData();
            form.append('id', id);
            form.append('file', file);
            $.ajax({
                url: sz.ctx + '/obs/observation/uploadMedia', type: 'post', data: form,
                processData: false, contentType: false, dataType: 'json',
                headers: {'X-Requested-With': 'XMLHttpRequest'}
            }).done(function (res) {
                if (res && res.code === 0) {
                    layer.msg('上传成功');
                    $('#mediaTip').text('最近上传：' + res.data.originName);
                } else {
                    layer.msg((res && res.msg) || '上传失败');
                }
            }).fail(function () {
                layer.msg('上传失败，请检查文件服务是否可用');
            });
        });
    });
</script>
<jsp:include page="../../common/footer.jsp"/>
