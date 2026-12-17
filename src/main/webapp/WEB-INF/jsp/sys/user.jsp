<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="账号管理"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="系统管理 / 账号管理"/></jsp:include>

<div class="sz-panel">
    <div class="sz-toolbar">
        <input type="text" id="kw" placeholder="登录名/姓名/学号" class="layui-input sz-input">
        <select id="statusSel" class="sz-input">
            <option value="">全部状态</option>
            <option value="ENABLED">启用</option>
            <option value="DISABLED">禁用</option>
        </select>
        <button class="layui-btn sz-btn-primary" id="btnSearch">查询</button>
        <button class="layui-btn layui-btn-normal" id="btnAdd">新增账号</button>
        <a class="layui-btn layui-btn-primary" href="${pageContext.request.contextPath}/sys/user/export">导出 CSV</a>
    </div>
    <table id="userTable" lay-filter="userTable"></table>
</div>

<script>
    layui.use(['table', 'layer', 'form'], function () {
        var table = layui.table, layer = layui.layer, $ = layui.jquery;
        var roleOptions = [];

        $.get(sz.ctx + '/sys/role/list', function (res) {
            if (res.code === 0 && res.data) {
                roleOptions = res.data;
            }
        });

        table.render({
            elem: '#userTable', url: sz.ctx + '/sys/user/page', page: true, limit: 10,
            headers: {'X-Requested-With': 'XMLHttpRequest'},
            parseData: function (res) {
                return {
                    code: res.code, msg: res.msg,
                    count: res.data ? res.data.total : 0,
                    data: res.data ? res.data.list : []
                };
            },
            cols: [[
                {type: 'checkbox', fixed: 'left'},
                {field: 'userNo', title: '学号工号', width: 130},
                {field: 'username', title: '登录名', width: 130},
                {field: 'realName', title: '姓名', width: 110},
                {field: 'roleNames', title: '角色', width: 160},
                {field: 'email', title: '邮箱', width: 170},
                {field: 'status', title: '状态', width: 90, templet: function (d) {
                    return d.status === 'ENABLED' ? '<span style="color:var(--mint)">启用</span>'
                        : '<span style="color:var(--danger)">禁用</span>';
                }},
                {field: 'createTime', title: '创建时间', width: 170},
                {title: '操作', width: 190, templet: function () {
                    return '<a class="layui-btn layui-btn-xs" lay-event="edit">编辑</a>'
                        + '<a class="layui-btn layui-btn-xs layui-btn-danger" lay-event="del">删除</a>';
                }}
            ]]
        });

        <%-- 批量操作走公共组件 sz.batch，复选框与“已选 N 项”由组件统一维护 --%>
        var batch = sz.batch.bind({
            tableId: 'userTable', filter: 'userTable',
            getId: function (d) { return d.id; },
            buttons: [
                {label: '批量启用', url: '/sys/user/batchStatus', extra: {status: 'ENABLED'}},
                {label: '批量禁用', url: '/sys/user/batchStatus', extra: {status: 'DISABLED'}, danger: true,
                    confirm: '确定禁用所选账号？禁用后其已登录会话将在下一次请求时失效。'}
            ]
        });

        function reload() {
            batch.reset();
            table.reload('userTable', {where: {
                keyword: $('#kw').val(), status: $('#statusSel').val(), pageNum: 1
            }});
        }
        $('#btnSearch').on('click', reload);

        function roleChecks(checked) {
            var html = '';
            for (var i = 0; i < roleOptions.length; i++) {
                var r = roleOptions[i];
                var isChecked = checked && checked.indexOf(r.id) >= 0 ? 'checked' : '';
                html += '<label style="margin-right:12px"><input type="checkbox" name="roleIds" value="'
                    + r.id + '" ' + isChecked + '> ' + r.roleName + '</label>';
            }
            return html || '暂无可分配角色';
        }

        function openForm(row) {
            row = row || {};
            var html = '<form class="layui-form sz-dialog" id="userForm">'
                + '<div class="layui-form-item"><label class="layui-form-label">学号工号</label>'
                + '<div class="layui-input-block"><input name="userNo" value="' + (row.userNo || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">登录名</label>'
                + '<div class="layui-input-block"><input name="username" value="' + (row.username || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">姓名</label>'
                + '<div class="layui-input-block"><input name="realName" value="' + (row.realName || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">邮箱</label>'
                + '<div class="layui-input-block"><input name="email" value="' + (row.email || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">手机号</label>'
                + '<div class="layui-input-block"><input name="phone" value="' + (row.phone || '') + '" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">状态</label>'
                + '<div class="layui-input-block"><select name="status">'
                + '<option value="ENABLED"' + (row.status === 'DISABLED' ? '' : ' selected') + '>启用</option>'
                + '<option value="DISABLED"' + (row.status === 'DISABLED' ? ' selected' : '') + '>禁用</option>'
                + '</select></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">密码</label>'
                + '<div class="layui-input-block"><input name="rawPassword" placeholder="不修改请留空" class="layui-input"></div></div>'
                + '<div class="layui-form-item"><label class="layui-form-label">角色</label>'
                + '<div class="layui-input-block">' + roleChecks(row.roleIds) + '</div></div>'
                + '</form>';
            layer.open({
                type: 1, title: row.id ? '编辑账号' : '新增账号', area: ['620px', '560px'],
                content: html,
                btn: ['保存', '取消'],
                success: function (layero) {
                    layui.form.render('select', 'userForm');
                },
                yes: function (index, layero) {
                    var data = {};
                    layero.find('#userForm').serializeArray().forEach(function (item) {
                        if (item.name === 'roleIds') {
                            data.roleIds = data.roleIds || [];
                            data.roleIds.push(item.value);
                        } else {
                            data[item.name] = item.value;
                        }
                    });
                    data.id = row.id;
                    sz.ajax({
                        url: sz.ctx + '/sys/user/save', data: data,
                        success: function () { layer.msg('保存成功'); layer.close(index); reload(); }
                    });
                }
            });
        }

        $('#btnAdd').on('click', function () { openForm(null); });

        table.on('tool(userTable)', function (obj) {
            if (obj.event === 'edit') {
                sz.ajax({
                    url: sz.ctx + '/sys/user/detail', type: 'get', data: {id: obj.data.id},
                    success: function (detail) { openForm(detail); }
                });
            }
            if (obj.event === 'del') {
                layer.confirm('确定删除该账号？', function (index) {
                    sz.ajax({
                        url: sz.ctx + '/sys/user/remove', data: {id: obj.data.id},
                        success: function () { layer.msg('已删除'); layer.close(index); reload(); }
                    });
                });
            }
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>
