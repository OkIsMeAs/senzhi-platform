<%@ page pageEncoding="UTF-8" %>
<%@ include file="../../common/taglib.jsp" %>
<jsp:include page="../../common/head.jsp"><jsp:param name="title" value="观察记录详情"/></jsp:include>
<jsp:include page="../../common/sidebar.jsp"><jsp:param name="crumb" value="野外作业 / 观察记录 / 详情"/></jsp:include>

<div class="sz-panel">
    <h3 id="title">观察记录详情</h3>
    <div id="info" class="sz-tip"></div>
    <div class="sz-toolbar" style="margin-top:12px" id="actions"></div>
</div>

<script>
    layui.use(['layer'], function () {
        var layer = layui.layer, $ = layui.jquery;

        function argOf(name) {
            var match = new RegExp('[?&]' + name + '=([^&]*)').exec(location.search);
            return match ? decodeURIComponent(match[1]) : '';
        }

        var id = argOf('id');
        if (!id) {
            layer.msg('缺少记录主键');
            return;
        }

        function load() {
            sz.ajax({
                url: sz.ctx + '/obs/observation/detail', type: 'get', data: {id: id},
                success: function (d) {
                    $('#title').text(d.obsNo + '　' + (d.speciesCnName || d.speciesName || '待鉴定'));
                    $('#info').html('观察时间：' + d.observeTime + '　坐标：' + d.longitude + ', ' + d.latitude
                        + '　数量：' + d.quantity + '　生境：' + (d.habitat || '-')
                        + '　行为：' + (d.behavior || '-') + '　来源：' + d.sourceTypeText
                        + '　鉴定：' + d.identifyStatus + '　状态：' + d.statusText
                        + '　记录人：' + (d.observerName || d.observerId)
                        + '　单位：' + (d.orgName || '-') + '　任务：' + (d.taskNo || '-')
                        + '　作业区：' + (d.workareaName || '-') + '　附件数：' + (d.mediaCount || 0)
                        + '　公开：' + (d.isPublic === 1 ? '是' : '否')
                        + '　备注：' + (d.remark || '-'));

                    var box = $('#actions').empty();
                    box.append($('<button class="layui-btn layui-btn-primary">返回列表</button>').on('click', function () {
                        location.href = sz.ctx + '/obs/observation';
                    }));
                    if (d.status === 'DRAFT' || d.status === 'NEED_FIX') {
                        box.append($('<button class="layui-btn layui-btn-normal">编辑</button>').on('click', function () {
                            location.href = sz.ctx + '/obs/observation/form?id=' + id;
                        }));
                        box.append($('<button class="layui-btn sz-btn-primary">提交</button>').on('click', function () {
                            sz.ajax({
                                url: sz.ctx + '/obs/observation/submit', data: {id: id},
                                success: function () { layer.msg('已提交'); load(); }
                            });
                        }));
                    }
                    if (d.status === 'SUBMITTED') {
                        box.append($('<button class="layui-btn sz-btn-primary">审核通过</button>').on('click', function () {
                            sz.ajax({
                                url: sz.ctx + '/obs/observation/updateStatus',
                                data: {id: id, status: 'APPROVED'},
                                success: function () { layer.msg('已通过'); load(); }
                            });
                        }));
                        box.append($('<button class="layui-btn layui-btn-warm">退回补正</button>').on('click', function () {
                            sz.ajax({
                                url: sz.ctx + '/obs/observation/updateStatus',
                                data: {id: id, status: 'NEED_FIX'},
                                success: function () { layer.msg('已退回'); load(); }
                            });
                        }));
                    }
                }
            });
        }

        load();
    });
</script>
<jsp:include page="../../common/footer.jsp"/>
