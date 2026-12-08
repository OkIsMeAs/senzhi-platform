<%@ page contentType="text/html;charset=UTF-8" language="java" pageEncoding="UTF-8" %>
</div>
<script>
    layui.use(['layer'], function () {
        var layer = layui.layer;
        layui.jquery('#szLogout').on('click', function () {
            sz.ajax({
                url: sz.ctx + '/sys/auth/logout',
                success: function () {
                    location.href = sz.ctx + '/sys/auth/login';
                }
            });
        });
    });
</script>
</body>
</html>
