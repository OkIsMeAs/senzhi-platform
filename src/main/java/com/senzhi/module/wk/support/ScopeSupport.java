package com.senzhi.module.wk.support;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

import com.senzhi.common.BusinessException;
import com.senzhi.common.JsonUtil;
import com.senzhi.module.wk.util.WkConstants;
import com.senzhi.module.wk.util.WkErrorCode;
import com.senzhi.module.wk.vo.TaskScope;

/**
 * 范围快照读写：把 wk_task.scope_json 与 TaskScope 互相转换，并做基本合法性校验。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public final class ScopeSupport {

    private static final Logger LOG = Logger.getLogger(ScopeSupport.class);

    private ScopeSupport() {
    }

    /** 解析范围快照，解析失败返回 null。 */
    public static TaskScope parse(String scopeJson) {
        if (scopeJson == null || scopeJson.trim().length() == 0) {
            return null;
        }
        try {
            return JsonUtil.mapper().readValue(scopeJson, TaskScope.class);
        } catch (Exception e) {
            LOG.warn("范围快照解析失败：" + e.getMessage());
            return null;
        }
    }

    /** 序列化为 JSON，失败时抛业务异常。 */
    public static String toJson(TaskScope scope) {
        if (scope == null) {
            throw new BusinessException(WkErrorCode.SCOPE_INVALID, "缺少任务范围");
        }
        try {
            return JsonUtil.mapper().writeValueAsString(scope);
        } catch (Exception e) {
            throw new BusinessException(WkErrorCode.SCOPE_INVALID, "任务范围序列化失败");
        }
    }

    /**
     * 发布前校验范围快照是否自洽。
     *
     * @param scope 范围快照
     */
    public static void validate(TaskScope scope) {
        if (scope == null || scope.getScopeType() == null) {
            throw new BusinessException(WkErrorCode.SCOPE_INVALID, "请先确定任务范围");
        }
        String type = scope.getScopeType();
        if (WkConstants.SCOPE_WORKAREA.equals(type)) {
            if (scope.getWorkareaId() == null) {
                throw new BusinessException(WkErrorCode.SCOPE_INVALID, "引用作业区时必须选择作业区");
            }
            return;
        }
        if (WkConstants.SCOPE_PARTITION.equals(type)) {
            if (scope.getWorkareaId() == null || scope.getPartitionId() == null) {
                throw new BusinessException(WkErrorCode.SCOPE_INVALID, "引用分区时必须选择作业区与分区");
            }
            return;
        }
        if (WkConstants.SCOPE_POLYGON.equals(type)) {
            if (scope.getVertices() == null || scope.getVertices().size() < 3) {
                throw new BusinessException(WkErrorCode.SCOPE_INVALID, "自定义多边形至少需要 3 个顶点");
            }
            return;
        }
        if (WkConstants.SCOPE_CIRCLE.equals(type)) {
            if (scope.getCenterLongitude() == null || scope.getCenterLatitude() == null
                    || scope.getRadiusM() == null || scope.getRadiusM().doubleValue() <= 0) {
                throw new BusinessException(WkErrorCode.SCOPE_INVALID, "自定义圆需要圆心与半径");
            }
            return;
        }
        throw new BusinessException(WkErrorCode.SCOPE_INVALID, "任务范围类型不合法");
    }

    /**
     * 判断坐标是否落在快照范围内。引用作业区或分区的快照本模块没有几何数据，返回 null 交给 M8 判定。
     *
     * @param scope     范围快照
     * @param longitude 经度
     * @param latitude  纬度
     * @return true 在内、false 在外、null 无法判定
     */
    public static Boolean contains(TaskScope scope, Double longitude, Double latitude) {
        if (scope == null || longitude == null || latitude == null) {
            return null;
        }
        if (WkConstants.SCOPE_POLYGON.equals(scope.getScopeType())) {
            List<double[]> polygon = new ArrayList<double[]>();
            for (TaskScope.Vertex vertex : scope.getVertices()) {
                if (vertex.getLongitude() == null || vertex.getLatitude() == null) {
                    continue;
                }
                polygon.add(new double[]{vertex.getLongitude().doubleValue(),
                        vertex.getLatitude().doubleValue()});
            }
            if (polygon.size() < 3) {
                return null;
            }
            return Boolean.valueOf(com.senzhi.module.wk.util.GeoMath.pointInPolygon(
                    longitude.doubleValue(), latitude.doubleValue(), polygon));
        }
        if (WkConstants.SCOPE_CIRCLE.equals(scope.getScopeType())) {
            return Boolean.valueOf(com.senzhi.module.wk.util.GeoMath.pointInCircle(
                    longitude.doubleValue(), latitude.doubleValue(),
                    scope.getCenterLongitude().doubleValue(), scope.getCenterLatitude().doubleValue(),
                    scope.getRadiusM()));
        }
        return null;
    }
}
