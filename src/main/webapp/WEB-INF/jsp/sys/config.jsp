<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="接口配置"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="系统管理 / 接口配置"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <button class="layui-btn sz-btn-primary" id="btnAdd">新增配置</button>
        <span class="sz-tip">密钥只写不读，页面统一显示 ****</span>
    </div>
    <table id="configTable" lay-filter="configTable"></table>
</div>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;

        function load() {
            $.ajax({
                url: sz.ctx + '/sys/config/list', dataType: 'json',
                headers: {'X-Requested-With': 'XMLHttpRequest'},
                success: function (res) {
                    if (res.code !== 0) { layer.msg(res.msg); return; }
                    table.render({
                        elem: '#configTable', data: res.data, page: false, cols: [[
                            {field: 'configName', title: '配置名称', width: 180},
                            {field: 'configType', title: '类型', width: 100},
                            {field: 'endpoint', title: '接口地址', width: 300},
                            {field: 'timeoutMs', title: '超时(ms)', width: 110},
                            {field: 'retryTimes', title: '重试', width: 80},
                            {field: 'apiKey', title: '密钥', width: 100},
                            {field: 'status', title: '状态', width: 90},
                            {title: '操作', width: 180, templet: function () {
                                return '<a class="layui-btn layui-btn-xs" lay-event="edit">编辑</a>'
                                    + '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>';
                            }}
                        ]]
                    });
                }
            });
        }
        load();

        function openForm(row) {
            row = row || {};
            var html = '<form class="layui-form sz-dialog" id="configForm">'
                + '<div class="layui-form-item"><label class="layui-form-label">配置名称</label>'
                + '<div class="layui-input-block"><input name="configName" value="' + (row.configName || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">类型</label>'
                + '<div class="layui-input-block"><select name="configType">'
                + '<option value="MODEL">模型</option><option value="GEO">地理</option><option value="OTHER">其他</option>'
                + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">接口地址</label>'
                + '<div class="layui-input-block"><input name="endpoint" value="' + (row.endpoint || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">超时(ms)</label>'
                + '<div class="layui-input-block"><input name="timeoutMs" value="' + (row.timeoutMs || 8000) + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">重试次数</label>'
                + '<div class="layui-input-block"><input name="retryTimes" value="' + (row.retryTimes || 1) + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">密钥</label>'
                + '<div class="layui-input-block"><input name="apiKey" placeholder="不修改请留空" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">状态</label>'
                + '<div class="layui-input-block"><select name="status">'
                + '<option value="ENABLED">启用</option><option value="DISABLED">停用</option></select></div></div>'
                + '</form>';
            layer.open({
                type: 1, title: row.id ? '编辑配置' : '新增配置', area: ['600px', '580px'], content: html,
                btn: ['保存', '取消'],
                yes: function (index, layero) {
                    var data = {};
                    layero.find('#configForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                    data.id = row.id;
                    sz.ajax({
                        url: sz.ctx + '/sys/config/save', data: data,
                        success: function () { layer.msg('保存成功'); layer.close(index); load(); }
                    });
                }
            });
        }

        $('#btnAdd').on('click', function () { openForm(null); });

        table.on('tool(configTable)', function (obj) {
            if (obj.event === 'edit') { openForm(obj.data); }
            if (obj.event === 'del') {
                layer.confirm('确定删除该配置？', function (index) {
                    sz.ajax({url: sz.ctx + '/sys/config/remove', data: {id: obj.data.id},
                        success: function () { layer.msg('已删除'); layer.close(index); load(); }});
                });
            }
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
