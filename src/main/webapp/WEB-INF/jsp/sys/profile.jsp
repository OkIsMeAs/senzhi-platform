<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/taglib.jsp" %>
<jsp:include page="../common/head.jsp"><jsp:param name="title" value="个人资料"/></jsp:include>
<jsp:include page="../common/sidebar.jsp"><jsp:param name="crumb" value="系统管理 / 个人资料"/></jsp:include>

<%-- 个人中心：本人可维护姓名、邮箱、手机号与登录口令；角色、单位、状态为只读 --%>
<div class="sz-panel">
    <div class="layui-tab layui-tab-brief" lay-filter="profileTab">
        <ul class="layui-tab-title">
            <li class="layui-this">基本资料</li>
            <li>修改密码</li>
        </ul>
        <div class="layui-tab-content">
            <div class="layui-tab-item layui-show">
                <form class="layui-form" lay-filter="profileForm" style="max-width:560px;padding-top:12px">
                    <div class="layui-form-item">
                        <label class="layui-form-label">登录名</label>
                        <div class="layui-input-block"><input type="text" id="pUsername" class="layui-input" readonly></div>
                    </div>
                    <div class="layui-form-item">
                        <label class="layui-form-label">学号工号</label>
                        <div class="layui-input-block"><input type="text" id="pUserNo" class="layui-input" readonly></div>
                    </div>
                    <div class="layui-form-item">
                        <label class="layui-form-label">角色</label>
                        <div class="layui-input-block"><input type="text" id="pRoles" class="layui-input" readonly></div>
                    </div>
                    <div class="layui-form-item">
                        <label class="layui-form-label">真实姓名</label>
                        <div class="layui-input-block"><input type="text" name="realName" id="pRealName" class="layui-input" placeholder="用于显示与审核留痕"></div>
                    </div>
                    <div class="layui-form-item">
                        <label class="layui-form-label">邮箱</label>
                        <div class="layui-input-block"><input type="text" name="email" id="pEmail" class="layui-input" placeholder="可选"></div>
                    </div>
                    <div class="layui-form-item">
                        <label class="layui-form-label">手机号</label>
                        <div class="layui-input-block"><input type="text" name="phone" id="pPhone" class="layui-input" placeholder="可选，11 位手机号"></div>
                    </div>
                    <div class="layui-form-item">
                        <div class="layui-input-block">
                            <button type="button" class="layui-btn sz-btn-primary" id="btnSaveProfile">保存资料</button>
                        </div>
                    </div>
                </form>
            </div>
            <div class="layui-tab-item">
                <form class="layui-form" lay-filter="pwdForm" style="max-width:560px;padding-top:12px">
                    <div class="layui-form-item">
                        <label class="layui-form-label">原密码</label>
                        <div class="layui-input-block"><input type="password" name="oldPassword" class="layui-input" placeholder="请输入当前密码"></div>
                    </div>
                    <div class="layui-form-item">
                        <label class="layui-form-label">新密码</label>
                        <div class="layui-input-block"><input type="password" name="newPassword" class="layui-input" placeholder="至少 6 位"></div>
                    </div>
                    <div class="layui-form-item">
                        <label class="layui-form-label">确认新密码</label>
                        <div class="layui-input-block"><input type="password" name="confirmPassword" class="layui-input" placeholder="再次输入新密码"></div>
                    </div>
                    <div class="layui-form-item">
                        <div class="layui-input-block">
                            <button type="button" class="layui-btn sz-btn-primary" id="btnSavePwd">修改密码</button>
                        </div>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<script>
    layui.use(['form', 'layer'], function () {
        var layer = layui.layer, $ = layui.jquery;

        sz.ajax({url: sz.ctx + '/sys/profile/data', type: 'get', silent: true, success: function (d) {
            if (!d) { return; }
            $('#pUsername').val(d.username || '');
            $('#pUserNo').val(d.userNo || '');
            $('#pRoles').val(d.roleNames || '');
            $('#pRealName').val(d.realName || '');
            $('#pEmail').val(d.email || '');
            $('#pPhone').val(d.phone || '');
        }});

        $('#btnSaveProfile').on('click', function () {
            var realName = $.trim($('#pRealName').val());
            if (!realName) { layer.msg('真实姓名不能为空'); return; }
            sz.ajax({url: sz.ctx + '/sys/profile/save', data: {
                realName: realName,
                email: $.trim($('#pEmail').val()),
                phone: $.trim($('#pPhone').val())
            }, success: function () {
                layer.msg('资料已保存');
                setTimeout(function () { location.reload(); }, 700);
            }});
        });

        $('#btnSavePwd').on('click', function () {
            var oldPwd = $('input[name=oldPassword]').val();
            var newPwd = $('input[name=newPassword]').val();
            var confirmPwd = $('input[name=confirmPassword]').val();
            if (!oldPwd) { layer.msg('请输入原密码'); return; }
            if (!newPwd || newPwd.length < 6) { layer.msg('新密码至少 6 位'); return; }
            if (newPwd !== confirmPwd) { layer.msg('两次输入的新密码不一致'); return; }
            sz.ajax({url: sz.ctx + '/sys/auth/changePassword',
                data: {oldPassword: oldPwd, newPassword: newPwd}, success: function () {
                    layer.msg('密码已修改，请用新密码重新登录');
                    setTimeout(function () { location.href = sz.ctx + '/sys/auth/login'; }, 900);
                }});
        });
    });
</script>
<jsp:include page="../common/footer.jsp"/>