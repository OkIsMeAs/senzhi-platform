/**
 * 森知 地图公共组件（P6 field.map 交付，全组复用；底图源、坐标口径只在本文件定义）
 * 依赖：Leaflet 1.9.4。命名空间：window.sz.field.geoMap
 * 边界格式与《建表分工方案》一致：
 *   RECTANGLE → 对角两顶点 [{"lng":..,"lat":..},{"lng":..,"lat":..}]
 *   POLYGON   → 闭合顶点数组 [{"lng":..,"lat":..},…]（按顺序首尾相连，不重复首点）
 *   CIRCLE    → {"type":"circle","radius":米}（圆心取作业区 center_lng/center_lat）
 * 坐标系：WGS84 十进制度（Leaflet 默认 EPSG:4326）
 */
window.sz = window.sz || {};
window.sz.field = window.sz.field || {};

sz.field.geoMap = (function () {

    var BASE = {
        center: [40.3625, 116.048],           // 默认视图中心（北京延庆）
        zoom: 11,
        tileUrl: 'https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',
        attribution: '&copy; OpenStreetMap contributors'
    };

    function metersToLat(m) { return m / 111320.0; }

    function metersToLng(m, lat) { return m / (111320.0 * Math.cos(lat * Math.PI / 180)); }

    function haversineKm(p1, p2) {
        var r = 6371.0;
        var dLat = (p2.lat - p1.lat) * Math.PI / 180;
        var dLng = (p2.lng - p1.lng) * Math.PI / 180;
        var a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
            + Math.cos(p1.lat * Math.PI / 180) * Math.cos(p2.lat * Math.PI / 180)
            * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * r * Math.asin(Math.sqrt(a));
    }

    /**
     * 初始化地图。
     * @param containerId 容器元素 id
     * @param options {center:[lat,lng], zoom, readonly:boolean}
     * @returns 组件 API
     */
    function init(containerId, options) {
        options = options || {};
        var map = L.map(containerId, {
            center: options.center || BASE.center,
            zoom: options.zoom || BASE.zoom,
            zoomControl: !options.readonly
        });
        L.tileLayer(BASE.tileUrl, {attribution: BASE.attribution}).addTo(map);

        var state = {
            mode: 'view',
            points: [],            // 顶点 [{lng,lat}]
            circle: null,          // {center:{lng,lat}, radiusM}
            drawLayer: null,       // 绘制中的折线
            shapeLayer: null,      // 已完成的形状
            vertexMarkers: [],     // 可拖拽顶点
            tempMarker: null,
            cornerA: null,         // 矩形第一角（屏幕坐标）
            onDone: null,
            onChange: null
        };

        var api = {};

        function clearVertexMarkers() {
            state.vertexMarkers.forEach(function (m) { map.removeLayer(m); });
            state.vertexMarkers = [];
        }

        function clearShape() {
            if (state.shapeLayer) { map.removeLayer(state.shapeLayer); state.shapeLayer = null; }
            if (state.drawLayer) { map.removeLayer(state.drawLayer); state.drawLayer = null; }
            if (state.tempMarker) { map.removeLayer(state.tempMarker); state.tempMarker = null; }
            clearVertexMarkers();
        }

        function fireChange() {
            if (state.onChange) { state.onChange(); }
        }

        /** 顶点拖拽标记（多边形/矩形编辑用） */
        function attachVertexMarkers(latlngs) {
            clearVertexMarkers();
            latlngs.forEach(function (latlng, idx) {
                var marker = L.circleMarker(latlng, {
                    radius: 7, color: '#2E7D32', weight: 2,
                    fillColor: '#ffffff', fillOpacity: 0.9, draggable: !options.readonly
                });
                marker.on('drag', function () {
                    var pos = marker.getLatLng();
                    var moved = state.points[idx];
                    moved.lng = +pos.lng.toFixed(6);
                    moved.lat = +pos.lat.toFixed(6);
                    redrawShape();
                });
                marker.on('contextmenu', function (e) {
                    L.DomEvent.stop(e);
                    removeVertex(idx);
                });
                marker.addTo(map);
                state.vertexMarkers.push(marker);
            });
        }

        function removeVertex(idx) {
            if (state.points.length <= 3 && state.mode === 'polygon') { return; }
            state.points.splice(idx, 1);
            redrawShape();
        }

        function redrawShape() {
            clearShape();
            var latlngs = state.points.map(function (p) { return [p.lat, p.lng]; });
            state.shapeLayer = L.polygon(latlngs, {
                color: '#2E7D32', weight: 2, fillColor: '#2E7D32', fillOpacity: 0.12
            }).addTo(map);
            attachVertexMarkers(latlngs);
            fireChange();
        }

        function redrawCircle() {
            clearShape();
            if (!state.circle) { return; }
            state.shapeLayer = L.circle([state.circle.center.lat, state.circle.center.lng], {
                radius: state.circle.radiusM,
                color: '#2E7D32', weight: 2, fillColor: '#2E7D32', fillOpacity: 0.12
            }).addTo(map);
            var marker = L.circleMarker([state.circle.center.lat, state.circle.center.lng], {
                radius: 7, color: '#2E7D32', weight: 2,
                fillColor: '#ffffff', fillOpacity: 0.9, draggable: !options.readonly
            });
            marker.on('drag', function () {
                var pos = marker.getLatLng();
                state.circle.center.lng = +pos.lng.toFixed(6);
                state.circle.center.lat = +pos.lat.toFixed(6);
                redrawCircle();
            });
            marker.addTo(map);
            state.vertexMarkers.push(marker);
            fireChange();
        }

        function finishDraw() {
            if (state.onDone) { state.onDone(); }
        }

        function onMapClick(e) {
            var lng = +e.latlng.lng.toFixed(6);
            var lat = +e.latlng.lat.toFixed(6);
            if (state.mode === 'point') {
                api.clearDraw();
                state.tempMarker = L.circleMarker([lat, lng], {
                    radius: 8, color: '#C62828', weight: 2, fillColor: '#C62828', fillOpacity: 0.4
                }).addTo(map);
                state.points = [{lng: lng, lat: lat}];
                if (state.onDone) { state.onDone({lng: lng, lat: lat}); }
                return;
            }
            if (state.mode === 'rect') {
                if (!state.cornerA) {
                    state.cornerA = {lng: lng, lat: lat};
                    state.tempMarker = L.circleMarker([lat, lng], {
                        radius: 6, color: '#2E7D32', weight: 2, fillColor: '#2E7D32', fillOpacity: 0.5
                    }).addTo(map);
                    return;
                }
                var a = state.cornerA;
                state.cornerA = null;
                if (state.tempMarker) { map.removeLayer(state.tempMarker); state.tempMarker = null; }
                state.points = [{lng: a.lng, lat: a.lat}, {lng: lng, lat: lat}];
                redrawShape();
                finishDraw();
                return;
            }
            if (state.mode === 'circle') {
                if (!state.circle) {
                    state.circle = {center: {lng: lng, lat: lat}, radiusM: 0};
                    state.tempMarker = L.circleMarker([lat, lng], {
                        radius: 6, color: '#2E7D32', weight: 2, fillColor: '#2E7D32', fillOpacity: 0.5
                    }).addTo(map);
                    return;
                }
                if (state.circle.radiusM < 10) {
                    // 尚未拖动出半径，忽略空点击
                    return;
                }
                if (state.tempMarker) { map.removeLayer(state.tempMarker); state.tempMarker = null; }
                redrawCircle();
                finishDraw();
                return;
            }
            if (state.mode === 'polygon') {
                state.points.push({lng: lng, lat: lat});
                if (state.drawLayer) { map.removeLayer(state.drawLayer); }
                var latlngs = state.points.map(function (p) { return [p.lat, p.lng]; });
                state.drawLayer = L.polyline(latlngs, {color: '#2E7D32', weight: 2}).addTo(map);
            }
        }

        function onMapMove(e) {
            if (state.mode === 'circle' && state.circle) {
                var c = state.circle.center;
                state.circle.radiusM = Math.round(haversineKm(c, {lng: e.latlng.lng, lat: e.latlng.lat}) * 1000);
                if (state.shapeLayer) { map.removeLayer(state.shapeLayer); state.shapeLayer = null; }
                state.shapeLayer = L.circle([c.lat, c.lng], {
                    radius: state.circle.radiusM, color: '#2E7D32', weight: 2,
                    fillColor: '#2E7D32', fillOpacity: 0.12
                }).addTo(map);
            }
        }

        map.on('click', onMapClick);
        map.on('mousemove', onMapMove);
        map.on('dblclick', function () {
            if (state.mode === 'polygon' && state.points.length >= 3) {
                api.finishPolygon();
            }
        });

        /** 完成多边形（去除冗余的结束点击） */
        api.finishPolygon = function () {
            if (state.points.length < 3) { return; }
            redrawShape();
            finishDraw();
        };

        /** 切换交互模式：view 浏览 / rect 矩形 / circle 圆形 / polygon 多边形 / point 取点 */
        api.setMode = function (mode) {
            state.mode = mode;
            state.cornerA = null;
            state.circle = null;
            if (state.drawLayer) { map.removeLayer(state.drawLayer); state.drawLayer = null; }
            if (state.tempMarker) { map.removeLayer(state.tempMarker); state.tempMarker = null; }
            if (mode === 'view') {
                map.dragging.enable();
            } else {
                map.dragging.disable();
            }
            return api;
        };

        /** 取点模式完成回调（point 模式点击后触发） */
        api.onDone = function (cb) {
            state.onDone = cb;
            return api;
        };

        /** 形状变化回调（顶点拖拽/绘制完成） */
        api.onChange = function (cb) {
            state.onChange = cb;
            return api;
        };

        /** 撤销多边形最后一个顶点 */
        api.removeLastVertex = function () {
            if (state.mode === 'polygon' && state.points.length > 0) {
                state.points.pop();
                if (state.drawLayer) { map.removeLayer(state.drawLayer); state.drawLayer = null; }
                if (state.points.length > 1) {
                    var latlngs = state.points.map(function (p) { return [p.lat, p.lng]; });
                    state.drawLayer = L.polyline(latlngs, {color: '#2E7D32', weight: 2}).addTo(map);
                }
            }
        };

        /** 清空绘制内容 */
        api.clearDraw = function () {
            state.points = [];
            state.circle = null;
            state.cornerA = null;
            clearShape();
        };

        /** 回显已有边界（编辑模式；圆形需 options.centerOverride:[lat,lng]） */
        api.loadBoundary = function (boundaryJson, areaType) {
            api.clearDraw();
            var data = typeof boundaryJson === 'string' ? JSON.parse(boundaryJson) : boundaryJson;
            if (areaType === 'CIRCLE') {
                var center = options.centerOverride || BASE.center;
                state.circle = {center: {lng: center[1], lat: center[0]}, radiusM: data.radius};
                redrawCircle();
            } else {
                state.points = data.map(function (p) {
                    return {lng: +(+p.lng).toFixed(6), lat: +(+p.lat).toFixed(6)};
                });
                redrawShape();
            }
            return api;
        };

        /** 序列化当前边界（与建表格式一致，返回 JSON 字符串） */
        api.getBoundary = function (areaType) {
            if (areaType === 'CIRCLE') {
                var radius = state.circle ? Math.round(state.circle.radiusM) : 0;
                return JSON.stringify({type: 'circle', radius: radius});
            }
            var pts = state.points.map(function (p) {
                return {lng: +p.lng.toFixed(6), lat: +p.lat.toFixed(6)};
            });
            if (areaType === 'RECTANGLE' && pts.length >= 4) {
                var lngs = pts.map(function (p) { return p.lng; });
                var lats = pts.map(function (p) { return p.lat; });
                var minLng = Math.min.apply(null, lngs), maxLng = Math.max.apply(null, lngs);
                var minLat = Math.min.apply(null, lats), maxLat = Math.max.apply(null, lats);
                pts = [{lng: +minLng.toFixed(6), lat: +minLat.toFixed(6)},
                       {lng: +maxLng.toFixed(6), lat: +maxLat.toFixed(6)}];
            }
            return JSON.stringify(pts);
        };

        /** 中心点 [lng, lat]（矩形/多边形取顶点均值，圆形取圆心） */
        api.getCenter = function () {
            if (state.circle) {
                return [state.circle.center.lng, state.circle.center.lat];
            }
            if (!state.points.length) { return null; }
            var lng = 0, lat = 0;
            state.points.forEach(function (p) { lng += p.lng; lat += p.lat; });
            return [+(lng / state.points.length).toFixed(6), +(lat / state.points.length).toFixed(6)];
        };

        /** 近似面积（平方公里），供页面展示 */
        api.getAreaKm2 = function () {
            if (state.circle) {
                var r = state.circle.radiusM;
                return +(Math.PI * r * r / 1000000).toFixed(2);
            }
            if (state.points.length < 3) { return 0; }
            var lat0 = api.getCenter()[1] * Math.PI / 180;
            var mLng = 111.32 * Math.cos(lat0);
            var sum = 0;
            for (var i = 0; i < state.points.length; i++) {
                var a = state.points[i];
                var b = state.points[(i + 1) % state.points.length];
                sum += (a.lng * mLng) * (b.lat * 110.54) - (b.lng * mLng) * (a.lat * 110.54);
            }
            return +(Math.abs(sum) / 2 / 1000000).toFixed(2);
        };

        /** 视角适配边界 */
        api.fitBoundary = function (boundaryJson, areaType) {
            try {
                var data = typeof boundaryJson === 'string' ? JSON.parse(boundaryJson) : boundaryJson;
                var latlngs;
                if (areaType === 'CIRCLE') {
                    latlngs = [[options.centerOverride ? options.centerOverride[0] : BASE.center[0],
                                options.centerOverride ? options.centerOverride[1] : BASE.center[1]]];
                    map.fitBounds(L.latLngBounds(latlngs).pad(0.5));
                    return api;
                }
                latlngs = data.map(function (p) { return [p.lat, p.lng]; });
                map.fitBounds(L.latLngBounds(latlngs).pad(0.2));
            } catch (e) { /* 忽略错误边界 */ }
            return api;
        };

        /** 点位标注（点位编辑/任务执行视图用） */
        api.addSiteMarker = function (lng, lat, label, color) {
            var marker = L.circleMarker([lat, lng], {
                radius: 8, color: color || '#C62828', weight: 2, fillColor: color || '#C62828', fillOpacity: 0.35
            }).addTo(map);
            if (label) { marker.bindTooltip(String(label), {permanent: false}); }
            return marker;
        };

        api.map = map;
        return api;
    }

    return {
        init: init,
        base: BASE
    };
})();
