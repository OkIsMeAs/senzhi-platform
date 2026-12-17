// 后台共用的粒子背景。波形决定原位，鼠标只改变相对位移。
(function () {
    'use strict';

    const canvas = document.getElementById('szParticles');
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)');
    const pointer = {x: -1000, y: -1000};
    const radius = 112;
    let width, height, rows, colors;
    let frame, previous = 0, time = 0, activeUntil = 0;

    function resize() {
        const ratio = Math.min(window.devicePixelRatio || 1, 2);
        width = canvas.clientWidth;
        height = canvas.clientHeight;
        canvas.width = Math.round(width * ratio);
        canvas.height = Math.round(height * ratio);
        ctx.setTransform(ratio, 0, 0, ratio, 0, 0);
        colors = ctx.createLinearGradient(0, 0, width, 0);
        colors.addColorStop(0, '#368c79');
        colors.addColorStop(.36, '#60b7a3');
        colors.addColorStop(.55, '#a9d5a0');
        colors.addColorStop(.78, '#4db5a1');
        colors.addColorStop(1, '#367c73');

        const columns = Math.min(220, Math.ceil(width / 8));
        const count = width < 700 ? 10 : 17;
        rows = [];
        for (const bottom of [false, true]) {
            for (let i = 0; i < count; i++) {
                const depth = i / (count - 1);
                const points = [];
                for (let j = -1; j <= columns + 1; j++) {
                    points.push({u: (j + depth * 2) / columns, dx: 0, dy: 0});
                }
                rows.push({bottom, depth, points});
            }
        }
        render(1);
    }

    function render(ease) {
        ctx.clearRect(0, 0, width, height);
        ctx.fillStyle = colors;
        const amplitude = Math.min(1, height / 800, width / 920);
        for (const row of rows) {
            const depth = row.depth;
            const phase = (row.bottom ? 1.7 : 0) + time * .28 + depth * 1.5;
            const weight = Math.sin(depth * Math.PI);
            ctx.globalAlpha = .13 + weight * .44;
            ctx.beginPath();
            for (const point of row.points) {
                const u = point.u;
                const wave = Math.sin(u * 8 + phase);
                const fold = Math.sin(u * 13 - time * .17 - depth * 2.1);
                const offset = amplitude * (36 * wave + 28 * fold + (depth - .5) * 96);
                const x = width * u;
                const y = row.bottom ? height - 56 + offset : 77 + offset + (1 - u) * 75;
                const dx = x - pointer.x;
                const dy = y - pointer.y;
                const distance = Math.sqrt(dx * dx + dy * dy);
                // 避让半径边缘的推力平滑降到零，粒子退出影响范围后缓慢回弹。
                const force = distance < radius ? 84 * (1 - distance / radius) ** 2 / Math.max(distance, .1) : 0;
                point.dx += (dx * force - point.dx) * ease;
                point.dy += (dy * force - point.dy) * ease;
                const size = (.68 + weight * .64 + wave * .23) * (width < 700 ? .79 : 1);
                const px = x + point.dx;
                const py = y + point.dy;
                ctx.moveTo(px + size, py);
                ctx.arc(px, py, size, 0, Math.PI * 2);
            }
            ctx.fill();
        }
    }

    function tick(now) {
        frame = requestAnimationFrame(tick);
        const elapsed = now - previous;
        if (elapsed < (now < activeUntil ? 15 : 40)) return;
        previous = now;
        const dt = Math.min(elapsed, 65) / 1000;
        time += dt;
        render(1 - Math.exp(-dt * 14));
    }

    function resetPointer() {
        pointer.x = pointer.y = -1000;
        activeUntil = performance.now() + 500;
    }

    function updatePlayback() {
        cancelAnimationFrame(frame);
        resetPointer();
        if (document.hidden) return;
        if (reducedMotion.matches) {
            render(1);
        } else {
            previous = performance.now();
            frame = requestAnimationFrame(tick);
        }
    }

    window.addEventListener('pointermove', function (event) {
        if (event.pointerType === 'touch' || reducedMotion.matches) return;
        pointer.x = event.clientX;
        pointer.y = event.clientY;
        activeUntil = performance.now() + 500;
    }, {passive: true});
    document.documentElement.addEventListener('pointerleave', resetPointer);
    window.addEventListener('blur', resetPointer);
    window.addEventListener('resize', resize);
    document.addEventListener('visibilitychange', updatePlayback);
    reducedMotion.addEventListener('change', updatePlayback);
    resize();
    updatePlayback();
})();
