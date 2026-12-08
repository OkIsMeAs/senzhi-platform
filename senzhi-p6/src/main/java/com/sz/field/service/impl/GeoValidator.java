package com.sz.field.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sz.common.BusinessException;
import com.sz.common.ErrorCode;

/**
 * 边界几何校验（P6 模块内部工具，坐标口径与《建表分工方案》一致）：
 * 矩形/多边形存闭合顶点 [{"lng":..,"lat":..},…]，圆形存 {"type":"circle","radius":米}。
 * 坐标 WGS84：经度 -180~180、纬度 -90~90。
 * 说明：通用坐标校验能力若沉淀为 com.sz.common.util 由 P1 统一维护，本类可整体移交。
 * 模块：field　作者：P6　日期：2026-12-08
 */
public final class GeoValidator {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** 顶点 */
    public static class Vertex {
        double lng;
        double lat;

        Vertex(double lng, double lat) {
            this.lng = lng;
            this.lat = lat;
        }
    }

    /** 解析后的形状 */
    public static class Shape {
        String type;
        List<Vertex> vertices = new ArrayList<Vertex>();
        double centerLng;
        double centerLat;
        double radiusM;
        double areaKm2;
    }

    private GeoValidator() {
    }

    /** 按 areaType 解析并校验边界 JSON，自动计算中心与面积 */
    public static Shape parse(String areaType, String boundaryJson) {
        if (boundaryJson == null || boundaryJson.trim().length() == 0) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "边界不能为空");
        }
        if ("CIRCLE".equals(areaType)) {
            return parseCircle(boundaryJson);
        }
        if (!"RECTANGLE".equals(areaType) && !"POLYGON".equals(areaType)) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "边界形状不合法");
        }
        return parsePolygon(areaType, boundaryJson);
    }

    /** 解析圆形（顶点数组模式返回 null 中心，由调用方补充中心列） */
    private static Shape parseCircle(String boundaryJson) {
        try {
            JsonNode node = MAPPER.readTree(boundaryJson);
            if (node == null || !"circle".equals(node.path("type").asText())) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "圆形边界格式应为 {\"type\":\"circle\",\"radius\":米}");
            }
            double radius = node.path("radius").asDouble(-1);
            if (radius <= 0) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "圆形半径必须大于 0");
            }
            Shape shape = new Shape();
            shape.type = "CIRCLE";
            shape.radiusM = radius;
            shape.areaKm2 = round(Math.PI * radius * radius / 1000000.0D, 2);
            return shape;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "边界 JSON 不合法");
        }
    }

    private static Shape parsePolygon(String areaType, String boundaryJson) {
        try {
            JsonNode root = MAPPER.readTree(boundaryJson);
            if (root == null || !root.isArray() || root.size() < 2) {
                throw new BusinessException(ErrorCode.PARAM_ERROR, "边界顶点数组不合法");
            }
            List<Vertex> vertices = new ArrayList<Vertex>();
            for (JsonNode item : root) {
                double lng = item.path("lng").asDouble(Double.NaN);
                double lat = item.path("lat").asDouble(Double.NaN);
                checkCoord(lng, lat);
                vertices.add(new Vertex(lng, lat));
            }
            if ("RECTANGLE".equals(areaType)) {
                if (vertices.size() != 2) {
                    throw new BusinessException(ErrorCode.PARAM_ERROR, "矩形边界须为对角两个顶点");
                }
                double minLng = Math.min(vertices.get(0).lng, vertices.get(1).lng);
                double maxLng = Math.max(vertices.get(0).lng, vertices.get(1).lng);
                double minLat = Math.min(vertices.get(0).lat, vertices.get(1).lat);
                double maxLat = Math.max(vertices.get(0).lat, vertices.get(1).lat);
                vertices.clear();
                vertices.add(new Vertex(minLng, minLat));
                vertices.add(new Vertex(maxLng, minLat));
                vertices.add(new Vertex(maxLng, maxLat));
                vertices.add(new Vertex(minLng, maxLat));
            } else {
                if (vertices.size() < 3) {
                    throw new BusinessException(ErrorCode.PARAM_ERROR, "多边形至少需要 3 个顶点");
                }
                if (selfIntersect(vertices)) {
                    throw new BusinessException(ErrorCode.PARAM_ERROR, "多边形边界存在自交");
                }
            }
            Shape shape = new Shape();
            shape.type = areaType;
            shape.vertices = vertices;
            double[] center = centroid(vertices);
            shape.centerLng = round(center[0], 6);
            shape.centerLat = round(center[1], 6);
            shape.areaKm2 = round(polygonAreaKm2(vertices), 2);
            return shape;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "边界 JSON 不合法");
        }
    }

    /** 子分区全部顶点是否位于父区内（父区圆形时按球面距离判断） */
    public static boolean contains(Shape parent, List<Vertex> childVertices) {
        if ("CIRCLE".equals(parent.type)) {
            for (Vertex v : childVertices) {
                if (distanceM(parent.centerLng, parent.centerLat, v.lng, v.lat) > parent.radiusM) {
                    return false;
                }
            }
            return true;
        }
        for (Vertex v : childVertices) {
            if (!pointInPolygon(v, parent.vertices)) {
                return false;
            }
        }
        return true;
    }

    /** 子分区圆（圆心+半径）是否完全位于父区内 */
    public static boolean contains(Shape parent, double centerLng, double centerLat, double radiusM) {
        if ("CIRCLE".equals(parent.type)) {
            return distanceM(parent.centerLng, parent.centerLat, centerLng, centerLat) + radiusM <= parent.radiusM;
        }
        if (!pointInPolygon(new Vertex(centerLng, centerLat), parent.vertices)) {
            return false;
        }
        for (Vertex v : parent.vertices) {
            if (distanceM(centerLng, centerLat, v.lng, v.lat) < radiusM) {
                return false;
            }
        }
        return true;
    }

    public static void checkCoord(double lng, double lat) {
        if (Double.isNaN(lng) || lng < -180 || lng > 180) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "经度必须在 -180~180 之间");
        }
        if (Double.isNaN(lat) || lat < -90 || lat > 90) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "纬度必须在 -90~90 之间");
        }
    }

    public static BigDecimal decimal(double value) {
        return BigDecimal.valueOf(value).setScale(6, BigDecimal.ROUND_HALF_UP);
    }

    private static boolean pointInPolygon(Vertex point, List<Vertex> polygon) {
        boolean inside = false;
        int n = polygon.size();
        for (int i = 0, j = n - 1; i < n; j = i++) {
            Vertex a = polygon.get(i);
            Vertex b = polygon.get(j);
            boolean crosses = (a.lat > point.lat) != (b.lat > point.lat)
                    && point.lng < (b.lng - a.lng) * (point.lat - a.lat) / (b.lat - a.lat) + a.lng;
            if (crosses) {
                inside = !inside;
            }
        }
        return inside;
    }

    private static boolean selfIntersect(List<Vertex> vertices) {
        int n = vertices.size();
        for (int i = 0; i < n; i++) {
            Vertex a1 = vertices.get(i);
            Vertex a2 = vertices.get((i + 1) % n);
            for (int j = i + 1; j < n; j++) {
                if (j == i || (j + 1) % n == i) {
                    continue;
                }
                Vertex b1 = vertices.get(j);
                Vertex b2 = vertices.get((j + 1) % n);
                if (segmentsCross(a1, a2, b1, b2)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean segmentsCross(Vertex p1, Vertex p2, Vertex p3, Vertex p4) {
        double d1 = direction(p3, p4, p1);
        double d2 = direction(p3, p4, p2);
        double d3 = direction(p1, p2, p3);
        double d4 = direction(p1, p2, p4);
        if (((d1 > 0 && d2 < 0) || (d1 < 0 && d2 > 0)) && ((d3 > 0 && d4 < 0) || (d3 < 0 && d4 > 0))) {
            return true;
        }
        return false;
    }

    private static double direction(Vertex a, Vertex b, Vertex c) {
        return (c.lng - a.lng) * (b.lat - a.lat) - (b.lng - a.lng) * (c.lat - a.lat);
    }

    private static double[] centroid(List<Vertex> vertices) {
        double lng = 0;
        double lat = 0;
        for (Vertex v : vertices) {
            lng += v.lng;
            lat += v.lat;
        }
        return new double[]{lng / vertices.size(), lat / vertices.size()};
    }

    /** 等距圆柱近似面积（平方公里） */
    private static double polygonAreaKm2(List<Vertex> vertices) {
        double lat0 = Math.toRadians(centroid(vertices)[1]);
        double metersPerLng = 111320.0D * Math.cos(lat0);
        double sum = 0;
        int n = vertices.size();
        for (int i = 0; i < n; i++) {
            Vertex a = vertices.get(i);
            Vertex b = vertices.get((i + 1) % n);
            sum += (a.lng * metersPerLng) * (b.lat * 110540.0D) - (b.lng * metersPerLng) * (a.lat * 110540.0D);
        }
        return Math.abs(sum) / 2.0D / 1000000.0D;
    }

    /** 球面距离（米，haversine 近似） */
    public static double distanceM(double lng1, double lat1, double lng2, double lat2) {
        double r = 6371000.0D;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * r * Math.asin(Math.sqrt(a));
    }

    private static double round(double value, int scale) {
        return BigDecimal.valueOf(value).setScale(scale, BigDecimal.ROUND_HALF_UP).doubleValue();
    }
}
