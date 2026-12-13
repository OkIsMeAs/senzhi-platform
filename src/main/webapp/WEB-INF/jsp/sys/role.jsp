<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="角色管理"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="系统管理 / 角色管理"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <button class="layui-btn sz-btn-primary" id="btnAdd">新增角色</button>
        <span class="sz-tip">角色编码固定六项：ROLE_USER、ROLE_EXPERT、ROLE_WORKER、ROLE_ORG_MANAGER、ROLE_ADMIN、ROLE_SUPER_ADMIN</span>
    </div>
    <table id="roleTable" lay-filter="roleTable"></table>
</div>

<script>
    layui.use(['table', 'layer'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;

        function load() {
            $.ajax({
                url: sz.ctx + '/sys/role/list', dataType: 'json',
                headers: {'X-Requested-With': 'XMLHttpRequest'},
                success: function (res) {
                    if (res.code !== 0) { layer.msg(res.msg); return; }
                    table.render({
                        elem: '#roleTable', data: res.data, page: false, cols: [[
                            {type: 'checkbox', fixed: 'left'},
                            {field: 'roleName', title: '角色名称', width: 160},
                            {field: 'roleCode', title: '角色编码', width: 180},
                            {field: 'permCodes', title: '权限标识', width: 260},
                            {field: 'sortNo', title: '排序', width: 80},
                            {field: 'status', title: '状态', width: 90},
                            {title: '操作', width: 180, templet: function () {
                                return '<a class="layui-btn layui-btn-xs" lay-event="edit">编辑</a>'
                                    + '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>';
                            }}
                        ]] 
                    });
                    bindBatch();
                }
            });
        }
        load();

        <%-- 批量启停走公共组件 sz.batch；表格数据每次重载，组件只绑定一次 --%>
        var batchBound = false;
        function bindBatch() {
            if (batchBound) { return; }
            batchBound = true;
            sz.batch.bind({
                tableId: 'roleTable', filter: 'roleTable',
                buttons: [
                    {label: '批量启用', url: '/sys/role/batchStatus', extra: {status: 'ENABLED'}},
                    {label: '批量停用', url: '/sys/role/batchStatus', extra: {status: 'DISABLED'}, danger: true,
                        confirm: '确定停用所选角色？超级管理员角色会被系统拒绝停用。'}
                ],
                onDone: load
            });
        }

        function openForm(row) {
            row = row || {};
            var html = '<form class="layui-form sz-dialog" id="roleForm">'
                + '<div class="layui-form-item"><label class="layui-form-label">角色名称</label>'
                + '<div class="layui-input-block"><input name="roleName" value="' + (row.roleName || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">角色编码</label>'
                + '<div class="layui-input-block"><input name="roleCode" value="' + (row.roleCode || '') + '" '
                + (row.id ? 'readonly' : '') + ' class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">权限标识</label>'
                + '<div class="layui-input-block"><input name="permCodes" placeholder="逗号分隔，如 sys:user:list" value="'
                + (row.permCodes || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">排序</label>'
                + '<div class="layui-input-block"><input name="sortNo" value="' + (row.sortNo || 0) + '" class="layui-input"></div></div>'
                + '</form>';
            layer.open({
                type: 1, title: row.id ? '编辑角色' : '新增角色', area: ['560px', '380px'], content: html,
                btn: ['保存', '取消'],
                yes: function (index, layero) {
                    var data = {};
                    layero.find('#roleForm').serializeArray().forEach(function (item) { data[item.name] = item.value; });
                    data.id = row.id;
                    sz.ajax({
                        url: sz.ctx + '/sys/role/save', data: data,
                        success: function () { layer.msg('保存成功'); layer.close(index); load(); }
                    });
                }
            });
        }

        $('#btnAdd').on('click', function () { openForm(null); });

        table.on('tool(roleTable)', function (obj) {
            if (obj.event === 'edit') { openForm(obj.data); }
            if (obj.event === 'del') {
                layer.confirm('确定删除该角色？', function (index) {
                    sz.ajax({
                        url: sz.ctx + '/sys/role/remove', data: {id: obj.data.id},
                        success: function () { layer.msg('已删除'); layer.close(index); load(); }
                    });
                });
            }
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
