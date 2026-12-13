package com.senzhi.module.geo.service;

import java.awt.geom.Area;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.apache.log4j.Logger;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.senzhi.common.BusinessException;

/**
 * geo 模块，WGS84 边界解析、空间关系和面积计算。
 * @author M8
 * @since 2026-12-08
 */
public final class Geometry {
    private static final Logger LOG = Logger.getLogger(Geometry.class);
    private static final ObjectMapper JSON = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
    private static final double EARTH_METRES = 6371008.8;
    private static final double EPSILON = 1e-10;
    private final List<Point> vertices;
    private final Point center;
    private final double radius;
    private final String type;

    private Geometry(String type, List<Point> vertices, Point center, double radius) {
        this.type = type;
        this.vertices = vertices;
        this.center = center;
        this.radius = radius;
    }

    /**
     * 解析并校验坐标、闭合、矩形角点、自交和有效面积。
     * @param json WGS84 边界 JSON
     * @param expectedType 指定类型，可为空
     * @return 有效边界
     * @throws BusinessException 坐标或边界无效
     */
    public static Geometry parse(String json, String expectedType) {
        JsonNode root = read(json);
        String type = root.path("type").asText();
        if (expectedType != null && !expectedType.equals(type)) {
            throw invalid("边界类型与表单选择不一致");
        }
        if ("CIRCLE".equals(type)) {
            Point center = point(root.path("center"));
            JsonNode value = root.path("radius");
            double radius = value.asDouble(Double.NaN);
            if (!value.isNumber() || !(radius > 0 && radius < Math.PI * EARTH_METRES)) {
                throw invalid("圆半径必须为有效的正数，单位为米");
            }
            return new Geometry(type, Collections.emptyList(), center, radius);
        }
        if (!"RECT".equals(type) && !"POLYGON".equals(type)) {
            throw invalid("请选择矩形、圆形或多边形");
        }
        List<Point> points = points(root.path("coordinates"));
        validatePolygon(points);
        if ("RECT".equals(type)) {
            validateRectangle(points);
        }
        return new Geometry(type, points, null, 0);
    }

    /**
     * 校验坐标范围和小数位，返回用于数据库写入的十进制度值。
     * @param value 坐标值
     * @param longitude 是否为经度
     * @return 六位小数坐标
     * @throws BusinessException 坐标为空或超出约束
     */
    public static BigDecimal coordinate(BigDecimal value, boolean longitude) {
        int limit = longitude ? 180 : 90;
        if (value == null || value.abs().compareTo(BigDecimal.valueOf(limit)) > 0
                || value.stripTrailingZeros().scale() > 6) {
            throw new BusinessException(90010, (longitude ? "经度" : "纬度")
                    + "必须在 ±" + limit + " 度以内，最多六位小数");
        }
        return value.setScale(6);
    }

    /**
     * 判断 WGS84 点是否在本范围内，边界计入范围。
     * @param longitude 经度
     * @param latitude 纬度
     * @return 是否包含
     */
    public boolean contains(BigDecimal longitude, BigDecimal latitude) {
        return contains(new Point(coordinate(longitude, true), coordinate(latitude, false)));
    }

    /**
     * 判断完整子边界是否位于父区内。
     * @param child 待检查边界
     * @return 是否包含
     */
    public boolean contains(Geometry child) {
        if (center != null && child.center != null) {
            return distance(center, child.center) + child.radius <= radius + 0.001;
        }
        List<Point> outline = child.outline();
        if (child.center != null && !contains(child.center)) {
            return false;
        }
        return containsPath(outline);
    }

    /**
     * 判断两范围是否有正面积交集，共边不视为重叠。
     * @param other 待检查边界
     * @return 是否重叠
     */
    public boolean overlaps(Geometry other) {
        if (center != null && other.center != null) {
            return distance(center, other.center) < radius + other.radius;
        }
        Area intersection = new Area(path(outline()));
        intersection.intersect(new Area(path(other.outline())));
        return !intersection.isEmpty();
    }

    /**
     * 校验样线全部线段均属于当前边界。
     * @param json 样线坐标 JSON
     * @return 是否包含
     */
    public boolean containsLine(String json) {
        JsonNode root = read(json);
        if (!"LINE".equals(root.path("type").asText())) {
            throw invalid("样线必须使用 LINE 类型");
        }
        List<Point> line = points(root.path("coordinates"));
        if (line.size() < 2 || new HashSet<>(line).size() < 2) {
            throw invalid("样线至少需要两个不同点位");
        }
        return containsPath(line);
    }

    /**
     * 将校验后的值序列化，便于比较边界版本。
     * @return 规范化 JSON
     */
    public String toJson() {
        if (center != null) {
            return "{\"type\":\"CIRCLE\",\"center\":" + center.json()
                    + ",\"radius\":" + BigDecimal.valueOf(radius).stripTrailingZeros().toPlainString() + "}";
        }
        List<String> coordinates = new ArrayList<>();
        for (Point point : vertices) {
            coordinates.add(point.json());
        }
        return "{\"type\":\"" + type + "\",\"coordinates\":[" + String.join(",", coordinates) + "]}";
    }

    /** @return 顶点数，多边形不计重复闭合点，圆形为 0 */
    public int getVertexCount() {
        return center == null ? vertices.size() - 1 : 0;
    }

    /** @return 球面面积，单位公顷，保留两位小数 */
    public BigDecimal getAreaSize() {
        double squareMetres;
        if (center != null) {
            double sine = Math.sin(radius / (2 * EARTH_METRES));
            squareMetres = 4 * Math.PI * EARTH_METRES * EARTH_METRES * sine * sine;
        } else {
            double integral = 0;
            for (int i = 1; i < vertices.size(); i++) {
                Point a = vertices.get(i - 1);
                Point b = vertices.get(i);
                double x = Math.toRadians(b.x - a.x);
                double y1 = Math.toRadians(a.y);
                double y2 = Math.toRadians(b.y);
                double averageSine = y1 == y2 ? Math.sin(y1) : (Math.cos(y1) - Math.cos(y2)) / (y2 - y1);
                integral += x * averageSine;
            }
            squareMetres = Math.abs(integral) * EARTH_METRES * EARTH_METRES;
        }
        return BigDecimal.valueOf(squareMetres / 10000).setScale(2, RoundingMode.HALF_UP);
    }

    private boolean containsPath(List<Point> points) {
        for (int i = 0; i < points.size(); i++) {
            Point current = points.get(i);
            if (!contains(current) || (i > 0 && !containsSegment(points.get(i - 1), current))) {
                return false;
            }
        }
        return true;
    }

    private boolean containsSegment(Point a, Point b) {
        if (center != null) {
            double length = distance(a, b);
            int checks = Math.max(2, Math.min(720, (int) Math.ceil(length / 20)));
            for (int i = 1; i < checks; i++) {
                if (!contains(a.interpolate(b, (double) i / checks))) {
                    return false;
                }
            }
            return true;
        }
        List<Double> stops = new ArrayList<>();
        stops.add(0.0);
        stops.add(1.0);
        for (int i = 1; i < vertices.size(); i++) {
            Point c = vertices.get(i - 1);
            Point d = vertices.get(i);
            if (onSegment(a, b, c)) {
                stops.add(fraction(a, b, c));
            }
            if (onSegment(a, b, d)) {
                stops.add(fraction(a, b, d));
            }
            double cross = cross(b.x - a.x, b.y - a.y, d.x - c.x, d.y - c.y);
            if (cross != 0 && intersects(a, b, c, d)) {
                double t = cross(c.x - a.x, c.y - a.y, d.x - c.x, d.y - c.y) / cross;
                stops.add(Math.max(0, Math.min(1, t)));
            }
        }
        Collections.sort(stops);
        for (int i = 1; i < stops.size(); i++) {
            if (!contains(a.interpolate(b, (stops.get(i - 1) + stops.get(i)) / 2))) {
                return false;
            }
        }
        return true;
    }

    private boolean contains(Point point) {
        if (center != null) {
            return distance(center, point) <= radius + 0.001;
        }
        boolean inside = false;
        for (int i = 1; i < vertices.size(); i++) {
            Point a = vertices.get(i - 1);
            Point b = vertices.get(i);
            if (onSegment(a, b, point)) {
                return true;
            }
            if ((a.y > point.y) != (b.y > point.y)
                    && point.x < a.x + (b.x - a.x) * (point.y - a.y) / (b.y - a.y)) {
                inside = !inside;
            }
        }
        return inside;
    }

    private List<Point> outline() {
        if (center == null) {
            return vertices;
        }
        List<Point> points = new ArrayList<>();
        double angle = radius / EARTH_METRES;
        double latitude = Math.toRadians(center.y);
        for (int i = 0; i < 720; i++) {
            double direction = i * Math.PI / 360;
            double targetLat = Math.asin(Math.sin(latitude) * Math.cos(angle)
                    + Math.cos(latitude) * Math.sin(angle) * Math.cos(direction));
            double delta = Math.atan2(Math.sin(direction) * Math.sin(angle) * Math.cos(latitude),
                    Math.cos(angle) - Math.sin(latitude) * Math.sin(targetLat));
            points.add(new Point(center.x + Math.toDegrees(delta), Math.toDegrees(targetLat)));
        }
        points.add(points.get(0));
        return points;
    }

    private static JsonNode read(String json) {
        if (json == null || json.trim().isEmpty() || json.length() > 65000) {
            throw invalid("边界不能为空，长度须小于 65 KB");
        }
        try {
            return JSON.readTree(json);
        } catch (IOException exception) {
            LOG.debug("作业区坐标 JSON 无法解析");
            throw invalid("边界 JSON 格式错误");
        }
    }

    private static List<Point> points(JsonNode array) {
        if (!array.isArray()) {
            throw invalid("请提供坐标序列");
        }
        List<Point> result = new ArrayList<>();
        for (JsonNode value : array) {
            result.add(point(value));
        }
        return result;
    }

    private static Point point(JsonNode node) {
        if (!node.isArray() || node.size() != 2 || !node.path(0).isNumber() || !node.path(1).isNumber()) {
            throw invalid("点位必须为 [longitude, latitude] 数值对");
        }
        return new Point(coordinate(node.path(0).decimalValue(), true),
                coordinate(node.path(1).decimalValue(), false));
    }

    private static void validatePolygon(List<Point> points) {
        int edges = points.size() - 1;
        if (edges < 3 || !points.get(0).equals(points.get(edges))
                || new HashSet<>(points.subList(0, edges)).size() != edges) {
            throw invalid("边界须闭合且包含至少三个不同顶点");
        }
        for (int i = 0; i < edges; i++) {
            Point a = points.get(i);
            Point b = points.get(i + 1);
            Point next = points.get((i + 2) % edges);
            if (onSegment(a, b, next) || onSegment(b, next, a)) {
                throw invalid("边界相邻线段发生重叠");
            }
            for (int j = i + 2; j < edges; j++) {
                if (!(i == 0 && j == edges - 1) && intersects(a, b, points.get(j), points.get(j + 1))) {
                    throw invalid("边界存在自相交或边线重叠");
                }
            }
        }
        if (new Area(path(points)).isEmpty()) {
            throw invalid("边界面积必须大于零");
        }
    }

    private static void validateRectangle(List<Point> points) {
        Set<Double> longitudes = new HashSet<>();
        Set<Double> latitudes = new HashSet<>();
        if (points.size() != 5) {
            throw invalid("矩形必须有四个角点");
        }
        for (Point point : points) {
            longitudes.add(point.x);
            latitudes.add(point.y);
        }
        if (longitudes.size() != 2 || latitudes.size() != 2) {
            throw invalid("矩形边须与经线、纬线平行");
        }
    }

    private static Path2D path(List<Point> points) {
        Path2D path = new Path2D.Double();
        path.moveTo(points.get(0).x, points.get(0).y);
        for (int i = 1; i < points.size(); i++) {
            path.lineTo(points.get(i).x, points.get(i).y);
        }
        path.closePath();
        return path;
    }

    private static double fraction(Point a, Point b, Point point) {
        if (a.equals(b)) {
            return 0;
        }
        return Math.abs(b.x - a.x) >= Math.abs(b.y - a.y)
                ? (point.x - a.x) / (b.x - a.x) : (point.y - a.y) / (b.y - a.y);
    }

    private static boolean intersects(Point a, Point b, Point c, Point d) {
        return Line2D.linesIntersect(a.x, a.y, b.x, b.y, c.x, c.y, d.x, d.y);
    }

    private static boolean onSegment(Point a, Point b, Point point) {
        return Line2D.ptSegDist(a.x, a.y, b.x, b.y, point.x, point.y) <= EPSILON;
    }

    private static double cross(double ax, double ay, double bx, double by) {
        return ax * by - ay * bx;
    }

    private static double distance(Point a, Point b) {
        double lat = Math.sin(Math.toRadians(b.y - a.y) / 2);
        double lon = Math.sin(Math.toRadians(b.x - a.x) / 2);
        double hav = lat * lat + Math.cos(Math.toRadians(a.y)) * Math.cos(Math.toRadians(b.y)) * lon * lon;
        return 2 * EARTH_METRES * Math.asin(Math.sqrt(Math.max(0, Math.min(1, hav))));
    }

    private static BusinessException invalid(String message) {
        return new BusinessException(90011, message);
    }

    /** 经纬度数值对，仅在空间算法内部使用。 */
    private static final class Point {
        private final double x;
        private final double y;

        private Point(BigDecimal longitude, BigDecimal latitude) {
            this(longitude.doubleValue(), latitude.doubleValue());
        }

        private Point(double longitude, double latitude) {
            this.x = longitude == 0 ? 0 : longitude;
            this.y = latitude == 0 ? 0 : latitude;
        }

        private Point interpolate(Point other, double t) {
            return new Point(x + (other.x - x) * t, y + (other.y - y) * t);
        }

        private String json() {
            return "[" + BigDecimal.valueOf(x).setScale(6) + "," + BigDecimal.valueOf(y).setScale(6) + "]";
        }

        /** @return 是否为相同坐标 */
        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Point)) {
                return false;
            }
            Point point = (Point) other;
            return x == point.x && y == point.y;
        }

        /** @return 坐标散列值 */
        @Override
        public int hashCode() {
            return 31 * Double.hashCode(x) + Double.hashCode(y);
        }
    }
}
