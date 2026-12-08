package com.senzhi.module.wk.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 坐标计算：WGS84 球面距离、点是否在多边形内、点是否在圆内。
 * 只服务本模块的到达核验与范围快照判定，坐标口径与 M8 的 geo-map.js 保持一致（WGS84，六位小数）。
 * 模块：wk　作者：M9　日期：2026-12-08
 */
public final class GeoMath {

    /** 地球平均半径（米） */
    private static final double EARTH_RADIUS_M = 6371008.8D;

    private GeoMath() {
    }

    /**
     * 计算两点间球面距离（米），结果保留两位小数。
     *
     * @param lon1 起点经度
     * @param lat1 起点纬度
     * @param lon2 终点经度
     * @param lat2 终点纬度
     * @return 距离（米），入参为空时返回 null
     */
    public static BigDecimal distanceM(Double lon1, Double lat1, Double lon2, Double lat2) {
        if (lon1 == null || lat1 == null || lon2 == null || lat2 == null) {
            return null;
        }
        double radLat1 = Math.toRadians(lat1.doubleValue());
        double radLat2 = Math.toRadians(lat2.doubleValue());
        double deltaLat = radLat2 - radLat1;
        double deltaLon = Math.toRadians(lon2.doubleValue() - lon1.doubleValue());
        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2)
                + Math.cos(radLat1) * Math.cos(radLat2) * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return BigDecimal.valueOf(EARTH_RADIUS_M * c).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 判断点是否在闭合多边形内（射线法）。顶点按经度、纬度成对给出。
     *
     * @param lon     待判点经度
     * @param lat     待判点纬度
     * @param polygon 顶点列表，元素为 double[]{经度, 纬度}
     * @return 顶点数不足 3 时返回 false
     */
    public static boolean pointInPolygon(double lon, double lat, List<double[]> polygon) {
        if (polygon == null || polygon.size() < 3) {
            return false;
        }
        boolean inside = false;
        int size = polygon.size();
        for (int i = 0, j = size - 1; i < size; j = i++) {
            double xi = polygon.get(i)[0];
            double yi = polygon.get(i)[1];
            double xj = polygon.get(j)[0];
            double yj = polygon.get(j)[1];
            boolean intersect = ((yi > lat) != (yj > lat))
                    && (lon < (xj - xi) * (lat - yi) / (yj - yi) + xi);
            if (intersect) {
                inside = !inside;
            }
        }
        return inside;
    }

    /**
     * 判断点是否在圆内。
     *
     * @param lon       待判点经度
     * @param lat       待判点纬度
     * @param centerLon 圆心经度
     * @param centerLat 圆心纬度
     * @param radiusM   半径（米）
     * @return 半径为空或非正时返回 false
     */
    public static boolean pointInCircle(double lon, double lat, double centerLon, double centerLat, Double radiusM) {
        if (radiusM == null || radiusM.doubleValue() <= 0) {
            return false;
        }
        BigDecimal distance = distanceM(Double.valueOf(centerLon), Double.valueOf(centerLat),
                Double.valueOf(lon), Double.valueOf(lat));
        return distance != null && distance.doubleValue() <= radiusM.doubleValue();
    }

    /**
     * 坐标合法性校验：经度 −180—180，纬度 −90—90，小数位不超过六位。
     *
     * @param longitude 经度
     * @param latitude  纬度
     * @return 合法返回 true
     */
    public static boolean coordValid(Double longitude, Double latitude) {
        if (longitude == null || latitude == null) {
            return false;
        }
        if (longitude.doubleValue() < -180D || longitude.doubleValue() > 180D) {
            return false;
        }
        if (latitude.doubleValue() < -90D || latitude.doubleValue() > 90D) {
            return false;
        }
        return scaleOk(longitude) && scaleOk(latitude);
    }

    private static boolean scaleOk(Double value) {
        BigDecimal decimal = BigDecimal.valueOf(value.doubleValue());
        return decimal.stripTrailingZeros().scale() <= 6;
    }

    /** 坐标统一保留六位小数，避免前端与库内精度不一致。 */
    public static BigDecimal round6(Double value) {
        if (value == null) {
            return null;
        }
        return BigDecimal.valueOf(value.doubleValue()).setScale(6, RoundingMode.HALF_UP);
    }
}
