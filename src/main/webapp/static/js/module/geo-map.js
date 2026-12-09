(function (window) {
    'use strict';

    const sz = window.sz = window.sz || {};
    const defaults = Object.freeze({
        center: [116.333, 40.005], zoom: 11, coordinateSystem: 'WGS84',
        tiles: 'https://{s}.tile.openstreetmap.fr/hot/{z}/{x}/{y}.png',
        attribution: '© <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors · HOT'
    });
    const rounded = (value) => Number(Number(value).toFixed(6));
    const coordinate = (lon, lat) => {
        const longitude = Number(lon);
        const latitude = Number(lat);
        if (lon == null || lat == null || String(lon).trim() === '' || String(lat).trim() === '' ||
            !Number.isFinite(longitude) || !Number.isFinite(latitude) ||
            Math.abs(longitude) > 180 || Math.abs(latitude) > 90) {
            throw new Error('请输入有效的 WGS84 经纬度');
        }
        return [rounded(longitude), rounded(latitude)];
    };
    const latLng = (point) => [point[1], point[0]];
    const fromMap = (value) => coordinate(value.lng, value.lat);
    const closed = (points) => points.concat([points[0]]);

    /** 初始化 Leaflet 地图。onPoint 接收坐标对，onGeometry 接收边界或样线对象。 */
    function create(element, options) {
        const L = window.L;
        if (!L) {
            throw new Error('Leaflet 1.9.4 尚未加载');
        }
        const settings = options || {};
        const map = L.map(element, {worldCopyJump: true});
        map.setView(latLng(settings.center || defaults.center), settings.zoom || defaults.zoom);
        if (settings.tiles !== false) {
            const tileLayer = L.tileLayer(settings.tiles || defaults.tiles, {
                maxZoom: 19, subdomains: 'abc', attribution: settings.attribution || defaults.attribution
            }).addTo(map);
            let tileErrors = 0;
            let fallback = false;
            tileLayer.on('tileerror', () => {
                tileErrors++;
                if (!fallback && tileErrors >= 3) {
                    fallback = true;
                    map.removeLayer(tileLayer);
                    L.tileLayer('https://webrd0{s}.is.autonavi.com/appmaptile?lang=zh_cn&size=1&scale=1&style=8&x={x}&y={y}&z={z}', {
                        subdomains: '1234', maxZoom: 19, attribution: '© 高德地图'
                    }).addTo(map);
                    if (settings.onTileFallback) {
                        settings.onTileFallback();
                    }
                }
            });
        }
        const overlays = L.featureGroup().addTo(map);
        const drawing = L.layerGroup().addTo(map);
        const handles = L.layerGroup().addTo(map);
        let marker;
        let mode = 'VIEW';
        let shape = null;
        let points = [];

        function label(layer, name) {
            if (name) {
                const span = document.createElement('span');
                span.textContent = name;
                layer.bindTooltip(span);
            }
            return layer;
        }

        function layerFor(geometry, style) {
            if (geometry.type === 'CIRCLE') {
                return L.circle(latLng(geometry.center), Object.assign({radius: geometry.radius}, style));
            }
            if (geometry.type === 'LINE') {
                return L.polyline(geometry.coordinates.map(latLng), style);
            }
            return L.polygon(geometry.coordinates.map(latLng), style);
        }

        function setPoint(point, pan, editable) {
            const value = coordinate(point[0], point[1]);
            if (marker) {
                map.removeLayer(marker);
            }
            marker = L.marker(latLng(value), {draggable: Boolean(editable)}).addTo(map);
            marker.on('dragend', () => {
                if (settings.onPoint) {
                    settings.onPoint(fromMap(marker.getLatLng()));
                }
            });
            if (pan) {
                map.panTo(latLng(value));
            }
            return value;
        }

        function rectangle(a, b) {
            return {type: 'RECT', coordinates: closed([a, [b[0], a[1]], b, [a[0], b[1]]])};
        }

        function render() {
            drawing.clearLayers();
            if (shape) {
                layerFor(shape, {color: '#2E7D32', weight: 3}).addTo(drawing);
            } else {
                points.forEach((point) => L.circleMarker(latLng(point), {radius: 4}).addTo(drawing));
                if (points.length > 1) {
                    L.polyline(points.map(latLng), {dashArray: '4 4'}).addTo(drawing);
                }
            }
        }

        function draggable(point, change) {
            const icon = L.divIcon({className: 'sz-geo-vertex', iconSize: [14, 14]});
            const handle = L.marker(latLng(point), {icon: icon, draggable: true, autoPan: true}).addTo(handles);
            handle.on('dragend', () => {
                change(fromMap(handle.getLatLng()));
                render();
                addHandles();
                emit();
            });
        }

        function addHandles() {
            handles.clearLayers();
            if (!shape) {
                return;
            }
            if (shape.type === 'CIRCLE') {
                draggable(shape.center, (point) => { shape.center = point; });
                const offset = Math.max(0.01, Math.cos(shape.center[1] * Math.PI / 180));
                const edge = Math.min(180, shape.center[0] + shape.radius / (111195 * offset));
                draggable([edge, shape.center[1]], (point) => {
                    shape.radius = Math.max(1, Math.round(map.distance(latLng(shape.center), latLng(point))));
                });
                return;
            }
            const vertices = shape.type === 'LINE' ? shape.coordinates : shape.coordinates.slice(0, -1);
            vertices.forEach((vertex, index) => draggable(vertex, (point) => {
                if (shape.type === 'RECT') {
                    shape = rectangle(point, vertices[(index + 2) % 4]);
                } else {
                    vertices[index] = point;
                    shape.coordinates = shape.type === 'LINE' ? vertices : closed(vertices);
                }
            }));
        }

        function emit() {
            if (settings.onGeometry) {
                settings.onGeometry(shape ? JSON.parse(JSON.stringify(shape)) : null);
            }
        }

        function finish() {
            if (shape) {
                return shape;
            }
            if (mode === 'POLYGON' && points.length >= 3) {
                shape = {type: mode, coordinates: closed(points)};
            } else if (mode === 'LINE' && points.length >= 2) {
                shape = {type: mode, coordinates: points.slice()};
            } else {
                throw new Error('边界或样线的点位数量不足');
            }
            render();
            addHandles();
            emit();
            return shape;
        }

        map.on('click', (event) => {
            const point = fromMap(event.latlng.wrap());
            if (mode === 'POINT') {
                setPoint(point, false, true);
                if (settings.onPoint) {
                    settings.onPoint(point);
                }
            } else if (!shape && ['POLYGON', 'RECT', 'CIRCLE', 'LINE'].includes(mode)) {
                points.push(point);
                if (mode === 'RECT' && points.length === 2) {
                    shape = rectangle(points[0], points[1]);
                } else if (mode === 'CIRCLE' && points.length === 2) {
                    shape = {type: 'CIRCLE', center: points[0],
                        radius: Math.max(1, Math.round(map.distance(latLng(points[0]), latLng(points[1]))))};
                }
                render();
                if (shape) {
                    addHandles();
                    emit();
                }
            }
        });

        return {
            setMode: (value) => { mode = value; },
            setPoint: setPoint,
            clearPoint: () => {
                if (marker) {
                    map.removeLayer(marker);
                    marker = null;
                }
            },
            clearDrawing: () => {
                shape = null;
                points = [];
                render();
                addHandles();
                emit();
            },
            finish: finish,
            edit: (geometry) => {
                shape = JSON.parse(JSON.stringify(geometry));
                points = [];
                render();
                addHandles();
            },
            showBoundary: (geometry, style, title) => label(layerFor(geometry, style || {}), title).addTo(overlays),
            showPoint: (point, title) => label(L.circleMarker(latLng(point), {radius: 6}), title).addTo(overlays),
            clearLayers: () => overlays.clearLayers(),
            fit: () => {
                const bounds = overlays.getBounds();
                drawing.eachLayer((layer) => bounds.extend(layer.getBounds ? layer.getBounds() : layer.getLatLng()));
                if (bounds.isValid()) {
                    map.fitBounds(bounds.pad(0.08), {maxZoom: 16});
                }
            },
            destroy: () => map.remove()
        };
    }

    sz.geoMap = {create: create, coordinate: coordinate, defaults: defaults};
}(window));
