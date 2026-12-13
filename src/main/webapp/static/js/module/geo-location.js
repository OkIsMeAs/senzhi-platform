(function (window) {
    'use strict';

    const sz = window.sz = window.sz || {};
    const failure = (error) => ({
        1: '定位权限未开启，请开启权限或使用地图选点、手工输入',
        2: '设备暂时无法定位，请移动到开阔位置或手工输入',
        3: '定位超时，请重试或手工输入'
    }[error && error.code] || '无法取得定位，请检查设备设置');

    /**
     * 返回容器或浏览器的位置。provider 可传入兼容
     * navigator.geolocation.getCurrentPosition 的 App 定位对象。
     */
    function locate(options) {
        const settings = options || {};
        const provider = settings.provider || window.navigator.geolocation;
        const timeout = settings.timeout || 12000;
        return new Promise((resolve, reject) => {
            if (!provider || typeof provider.getCurrentPosition !== 'function') {
                reject(new Error('当前环境没有定位服务，请使用地图选点或手工输入'));
                return;
            }
            const timer = window.setTimeout(() => reject(new Error(failure({code: 3}))), timeout);
            provider.getCurrentPosition((position) => {
                window.clearTimeout(timer);
                const coords = position && position.coords;
                if (!coords || (coords.coordSystem && coords.coordSystem !== 'WGS84')) {
                    reject(new Error('定位返回了其他坐标系，请在容器转换为 WGS84 后重试'));
                    return;
                }
                const longitude = Number(coords.longitude);
                const latitude = Number(coords.latitude);
                if (coords.longitude == null || coords.latitude == null ||
                    !Number.isFinite(longitude) || !Number.isFinite(latitude) ||
                    Math.abs(longitude) > 180 || Math.abs(latitude) > 90) {
                    reject(new Error('设备返回的坐标超出 WGS84 范围'));
                    return;
                }
                const accuracy = typeof coords.accuracy === 'number' ? coords.accuracy : NaN;
                resolve({
                    longitude: Number(longitude.toFixed(6)),
                    latitude: Number(latitude.toFixed(6)),
                    accuracy: Number.isFinite(accuracy) && accuracy >= 0 ? accuracy : null,
                    coordSystem: 'WGS84',
                    source: settings.provider ? 'CONTAINER' : 'BROWSER'
                });
            }, (error) => {
                window.clearTimeout(timer);
                reject(new Error(failure(error)));
            }, {enableHighAccuracy: true, timeout: timeout, maximumAge: 0});
        });
    }

    sz.geoLocation = {locate: locate};
}(window));
