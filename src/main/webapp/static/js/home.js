/* 森知首页。展示样例均为本地素材，不发起识别请求。 */
(function () {
    'use strict';
    const one = selector => document.querySelector(selector);
    const all = selector => Array.from(document.querySelectorAll(selector));
    const reduced = matchMedia('(prefers-reduced-motion: reduce)');
    const nav = one('.canopy');
    const menu = one('.mobile-menu');
    const search = one('.search-panel');

    function toggleMenu(open) {
        menu.setAttribute('aria-expanded', String(open));
        nav.classList.toggle('expanded', open);
    }
    menu.onclick = () => toggleMenu(!nav.classList.contains('expanded'));
    document.addEventListener('click', event => {
        if (!menu.contains(event.target)) toggleMenu(false);
    });
    document.addEventListener('keydown', event => {
        if (event.key === 'Escape' && nav.classList.contains('expanded')) {
            toggleMenu(false);
            menu.focus();
        }
    });
    all('.open-search').forEach(button => button.onclick = () => search.showModal());
    one('.close-search').onclick = () => search.close();
    search.addEventListener('click', event => {
        if (event.target === search) search.close();
    });

    // 使用原生滚动，只在视口内更新不同景深的图层。
    const hero = one('.flight');
    const subject = one('.flight-subject');
    const word = one('.wordmark');
    const voice = one('#voice');
    const heroText = one('.flight-copy');
    const collection = one('.collection');
    const info = one('.collection-info');
    const orbit = one('.card-orbit');
    const prism = one('.card-prism');
    const stacked = matchMedia('(max-width: 760px)');
    let frame;

    const art = one('.flight-art');
    function centerFlight() {
        art.style.removeProperty('--mouse-x');
        art.style.removeProperty('--mouse-y');
    }
    hero.addEventListener('pointermove', event => {
        if (event.pointerType !== 'mouse' || reduced.matches) return;
        art.style.setProperty('--mouse-x', event.clientX / innerWidth - .5);
        art.style.setProperty('--mouse-y', event.clientY / innerHeight - .5);
    });
    hero.addEventListener('pointerleave', centerFlight);
    hero.addEventListener('pointercancel', centerFlight);
    window.addEventListener('blur', centerFlight);
    onMotionChange(centerFlight);

    // 保留居中的阅读区。上、下边缘共用同一条平滑曲线，反向滚动时沿原路返回。
    function scrollPhase(top, height, travel = .68) {
        const viewport = innerHeight - 64;
        const span = Math.min(height, viewport);
        if (reduced.matches || span <= 0) return 0;
        const offset = top - 64 + (height - viewport) / 2;
        const rest = Math.abs(height - viewport) / 2 + span * .05;
        const t = Math.min(1, Math.max(0, (Math.abs(offset) - rest) / (span * travel)));
        return Math.sign(offset) * t * t * (3 - 2 * t);
    }

    // 散开跟随滚动。收拢从当前半径继续，停滚后仍会减速到位。
    let expansion = 0, targetExpansion = 0, gatherFrame;
    function renderExpansion(value) {
        expansion = value;
        prism.style.setProperty('--radius-factor', 1 + value);
    }
    function setExpansion(target) {
        if (target === targetExpansion && !(reduced.matches && gatherFrame)) return;
        targetExpansion = target;
        cancelAnimationFrame(gatherFrame);
        gatherFrame = 0;
        if (reduced.matches || target >= expansion) {
            renderExpansion(target);
            return;
        }
        const start = performance.now();
        const distance = expansion - target;
        // 只在完全聚拢时轻弹一次，向内的额外位移不超过原半径的 2.6%。
        const rebound = target === 0 ? Math.min(distance * .14, .026) : 0;
        function gather(now) {
            // 同步加快收拢和回弹，保留原有曲线与幅度。
            const elapsed = Math.max(0, now - start) * 1.2;
            const remaining = distance * Math.max(0, 1 - elapsed / 720) ** 2;
            const pulse = rebound && elapsed > 400 && elapsed < 880
                ? rebound * Math.sin(Math.PI * (elapsed - 400) / 480) ** 2 : 0;
            renderExpansion(target + remaining - pulse);
            gatherFrame = elapsed < (rebound ? 880 : 720) ? requestAnimationFrame(gather) : 0;
        }
        gatherFrame = requestAnimationFrame(gather);
    }

    function composeCollection() {
        // 测量静止的布局容器，避免悬浮和文字位移反过来影响滚动进度。
        const bounds = orbit.getBoundingClientRect();
        const spread = Math.abs(scrollPhase(bounds.top, bounds.height, .58));
        const textPhase = stacked.matches
            ? scrollPhase(collection.getBoundingClientRect().bottom - info.offsetHeight, info.offsetHeight)
            : scrollPhase(bounds.top, bounds.height);
        setExpansion(spread * (stacked.matches ? .28 : .4));
        // 在透视容器外层统一淡出，保留棱柱内部的 3D 遮挡关系。
        orbit.style.opacity = Math.max(.2, 1 - spread * .8);
        info.style.setProperty('--copy-opacity', 1 - Math.abs(textPhase));
        info.style.setProperty('--copy-shift', (textPhase * 32) + 'px');
        info.style.pointerEvents = Math.abs(textPhase) === 1 ? 'none' : '';
    }

    // 正负表示从下方或上方进入，零表示完全显现。只让浮现滞后，离场时跟随滚动。
    function createReveal(paint, duration) {
        let value, target, pending;
        return function reveal(next) {
            if (next === target && !(reduced.matches && pending)) return;
            target = next;
            cancelAnimationFrame(pending);
            pending = 0;
            if (value === undefined || reduced.matches || value * next < 0 || Math.abs(next) >= Math.abs(value)) {
                value = next;
                paint(value);
                return;
            }

            // 目标变化时从当前画面续接，停滚后沿减速曲线完成剩余位移和淡入。
            const start = performance.now();
            const delta = value - next;
            function settle(now) {
                const t = Math.min(1, Math.max(0, (now - start) / duration));
                value = next + delta * (1 - t) ** 2;
                paint(value);
                pending = t < 1 ? requestAnimationFrame(settle) : 0;
            }
            pending = requestAnimationFrame(settle);
        };
    }

    const revealBackground = createReveal(fade => {
        voice.style.setProperty('--voice-opacity', 1 - .8 * fade);
    }, 520);
    const scenes = all('.experience, .nature-audio, .field').map(section => ({
        section,
        layers: Array.from(section.querySelectorAll('.reveal'), layer => ({
            layer,
            reveal: createReveal(phase => {
                layer.style.setProperty('--fade', Math.abs(phase));
                layer.style.setProperty('--drift', phase);
            }, 460)
        }))
    }));

    // 用布局坐标计算可见深度，避免浮动位移反过来影响下一帧的位置。
    function composeScenes(voiceRect) {
        const viewport = innerHeight - 64;
        const changes = [];
        for (const {section, layers} of scenes) {
            const rect = section === voice ? voiceRect : section.getBoundingClientRect();
            for (const {layer, reveal} of layers) {
                const top = rect.top + layer.offsetTop;
                const height = layer.offsetHeight;
                const bottom = top + height;
                const travel = Math.min(viewport * .4, Math.max(100, height * .65));
                const depth = Math.min(innerHeight - top, bottom - 64);
                const t = reduced.matches || travel <= 0 ? 0 : Math.min(1, Math.max(0, 1 - depth / travel));
                const fade = t * t * (3 - 2 * t);
                const drift = innerHeight - top < bottom - 64 ? fade : -fade;
                changes.push({reveal, drift});
            }
        }
        for (const {reveal, drift} of changes) reveal(drift);
        revealBackground(Math.abs(scrollPhase(voiceRect.top, voiceRect.height, .85)));
    }

    function compose() {
        frame = 0;
        const y = Math.max(0, window.scrollY);
        nav.classList.toggle('compact', y > 45);
        const ratio = Math.min(1, y / hero.offsetHeight);
        const rect = voice.getBoundingClientRect();
        const distance = (innerHeight - rect.top) / (innerHeight + rect.height);
        composeScenes(rect);
        composeCollection();
        if (reduced.matches) {
            [word, subject, heroText].forEach(el => el.style.removeProperty('transform'));
            voice.style.removeProperty('--zoom');
            return;
        }
        if (ratio < 1) {
            subject.style.transform = 'translate3d(' + ratio*33 + '%,' + (-ratio*16) + '%,0) scale(' + (1+ratio*.23) + ')';
            word.style.transform = 'translateY(' + ratio*34 + '%) scale(' + (1-ratio*.17) + ')';
            heroText.style.transform = 'translateY(' + ratio*24 + 'px)';
        }
        if (distance > 0 && distance < 1) voice.style.setProperty('--zoom', 1.12 - distance*.12);
    }
    function onScroll() {
        if (!frame) frame = requestAnimationFrame(compose);
    }
    window.addEventListener('scroll', onScroll, {passive: true});
    window.addEventListener('resize', onScroll);
    function onMotionChange(callback) {
        if (reduced.addEventListener) reduced.addEventListener('change', callback);
        else reduced.addListener(callback);
    }
    onMotionChange(onScroll);
    window.addEventListener('pageshow', onScroll);
    compose();
    // 揭晓答案或展开图鉴后，重新计算受高度变化影响的板块。
    if (window.ResizeObserver) {
        const observer = new ResizeObserver(onScroll);
        scenes.forEach(({section}) => observer.observe(section));
    }

    // 一个单位对应一张卡。角度跨越首尾时保持连续，从上方看，下一张沿顺时针方向进入前景。
    const cards = all('.species-card');
    const faceAngle = 2 * Math.PI / cards.length;
    const notes = all('.observations article');
    const pause = one('#pause');
    const inspect = one('.inspect');
    const interval = 2500;
    let current = 0, visible = false, paused = reduced.matches, timer, progress;
    let position = 0, destination = 0, orbitFrame;

    function drawOrbit() {
        // 朝向和位置由同一根竖轴决定。俯视角固定，所有侧面一起转动、回摆。
        prism.style.transform = 'rotateX(-23deg) rotateY(' + (-position * faceAngle) + 'rad)';
        cards.forEach((card, i) => {
            const angle = (i - position) * faceAngle;
            card.style.setProperty('--shade', (1 - Math.cos(angle)) * .34);
            card.style.setProperty('--shine', (85 - 68 * Math.sin(angle)) + '%');
        });
    }
    function sizeOrbit() {
        // 卡片占正多边形每条边的 88%，由边长计算中心到各面的垂直距离。
        const sideLength = cards[0].offsetWidth / .88;
        const apothem = sideLength / (2 * Math.tan(faceAngle / 2));
        orbit.style.perspective = (orbit.clientWidth * 8) + 'px';
        cards.forEach((card, i) => {
            card.style.transform = 'translate(-50%,-50%) rotateY(' + i * faceAngle +
                'rad) translateZ(calc(' + apothem + 'px * var(--radius-factor, 1)))';
        });
        drawOrbit();
        onScroll();
    }
    function settleOrbit() {
        cancelAnimationFrame(orbitFrame);
        position = destination;
        drawOrbit();
    }
    function rotateOrbit() {
        if (reduced.matches) return settleOrbit();
        cancelAnimationFrame(orbitFrame);
        const start = performance.now();
        const distance = destination - position;
        function turn(now) {
            const t = Math.max(0, now - start) / 1000;
            if (t >= 1.55) return settleOrbit();
            // 欠阻尼弹簧让整组越过目标角度后逐渐回正。
            const u = t * 5.8;
            position = destination - distance * Math.exp(-.84 * u) *
                (Math.cos(u) + .84 * Math.sin(u));
            drawOrbit();
            orbitFrame = requestAnimationFrame(turn);
        }
        orbitFrame = requestAnimationFrame(turn);
    }
    const dots = cards.map((card, i) => {
        const dot = document.createElement('button');
        dot.setAttribute('aria-label', '切换到' + notes[i].querySelector('h3').textContent);
        dot.onclick = () => go(i);
        one('#steps').append(dot);
        card.onclick = () => {
            if (i === current) inspect.click();
            else go(i);
        };
        return dot;
    });
    function setZoom(open) {
        cards[current].classList.toggle('zoomed', open);
        inspect.textContent = open ? '还原全景 －' : '观察细节 ＋';
        inspect.setAttribute('aria-pressed', String(open));
    }
    function schedule() {
        clearTimeout(timer);
        if (progress) progress.cancel();
        const stopped = paused || cards[current].classList.contains('zoomed');
        pause.setAttribute('aria-label', stopped ? '继续轮播' : '暂停轮播');
        pause.firstElementChild.className = 'layui-icon layui-icon-' + (stopped ? 'play' : 'pause');
        one('.observations').setAttribute('aria-live', stopped ? 'polite' : 'off');
        dots.forEach((dot,i) => dot.setAttribute('aria-pressed', String(current === i)));
        if (stopped || !visible || document.hidden) return;
        timer = setTimeout(() => go(current + 1), interval);
        if (!reduced.matches && dots[current].animate && window.CSS && CSS.registerProperty) {
            progress = dots[current].animate([{'--progress':'0%'},{'--progress':'100%'}], interval);
        }
    }
    function go(target) {
        const count = cards.length;
        const next = (target + count) % count;
        if (next !== current) {
            setZoom(false);
            notes[current].hidden = true;
            let step = next - current;
            if (Math.abs(step) > count / 2) step -= Math.sign(step) * count;
            destination += step;
            current = next;
            notes[current].hidden = false;
            one('#card-index').textContent = String(current + 1).padStart(2,'0');
            rotateOrbit();
        }
        schedule();
    }
    all('[data-step]').forEach(button => button.onclick = () => go(current + Number(button.dataset.step)));
    inspect.onclick = () => {
        setZoom(!cards[current].classList.contains('zoomed'));
        schedule();
    };
    pause.onclick = () => {
        if (cards[current].classList.contains('zoomed')) {
            setZoom(false);
            paused = false;
        } else paused = !paused;
        schedule();
    };
    one('#discover').addEventListener('keydown', e => {
        if (e.key === 'ArrowLeft' || e.key === 'ArrowRight') {
            e.preventDefault();
            go(current + (e.key === 'ArrowLeft' ? -1 : 1));
            dots[current].focus({preventScroll:true});
        }
    });
    let swipeStart;
    orbit.addEventListener('touchstart', e => {
        swipeStart = e.touches.length === 1 ? e.touches[0] : null;
    }, {passive:true});
    orbit.addEventListener('touchend', e => {
        if (!swipeStart) return;
        const dx = e.changedTouches[0].clientX - swipeStart.clientX;
        const dy = e.changedTouches[0].clientY - swipeStart.clientY;
        if (Math.abs(dx) > Math.max(32, Math.abs(dy))) {
            if (e.cancelable) e.preventDefault();
            go(current - Math.sign(dx));
        }
        swipeStart = null;
    }, {passive:false});
    sizeOrbit();
    if (window.ResizeObserver) new ResizeObserver(sizeOrbit).observe(orbit);
    else window.addEventListener('resize', sizeOrbit);
    onMotionChange(() => {
        paused = reduced.matches;
        if (paused) settleOrbit();
        schedule();
    });
    document.addEventListener('visibilitychange', schedule);
    if (window.IntersectionObserver) {
        new IntersectionObserver(entries => {
            visible = entries[0].isIntersecting;
            if (!visible) settleOrbit();
            schedule();
        }, {rootMargin:'-10% 0px'}).observe(orbit);
    } else visible = true;
    schedule();

    const examples = {
        ANIMAL_IMAGE: {
            file:'A02', width:960, height:637, question:one('#challenge').textContent, clue:one('#clue').textContent,
            action:one('#reveal-answer').textContent, name:'赤狐', latin:'Vulpes vulpes', text:'这张照片里，尖耳和吻部比蜷起的身体更容易辨认。上传照片后，识图工作台还会给出候选物种和模型置信度。',
            point:[41,52]
        },
        PLANT_IMAGE: {
            file:'P01', width:960, height:1102, question:'这一朵花，叫什么？', clue:'看看外围的金黄色花瓣，再看花盘中心细密的螺旋纹路。',
            action:'揭晓植物', name:'向日葵', latin:'Helianthus annuus', text:'花盘里密密麻麻的是许多小花。识别植物时，也可以拍下叶片和整株的样子，提供更多线索。',
            point:[49,45]
        },
        INDIVIDUAL_MATCH: {
            file:'I02', width:1280, height:853, question:'是同一只虎吗？', clue:'左边是待比对照片，右边是参考照。试着比较两张脸上额头和眼睛周围的斑纹。',
            action:'查看比对答案', name:'同一只虎', latin:'MACHALI', text:'两张照片都记录了 Machali。个体比对会对照已编号的参考照，寻找稳定的个体特征。仅凭物种相同，无法确认身份。'
        },
        UAV_COUNT: {
            file:'D02', width:960, height:625, question:'雪原上有几只狼？', clue:'沿着雪地上的足迹数一数。注意，动物右侧的长条是影子。',
            action:'显示计数标记', name:'共 5 只狼', latin:'Canis lupus', text:'右上方 3 只，左下方 2 只。工作台会给出目标总数并标注位置，方便逐个核对。',
            pack:[[56,36],[54.2,41.5],[53,46.6],[44.2,72.3],[41.4,81.1]]
        }
    };
    const modes = all('.modes button');
    const sample = one('#sample');
    const photo = one('#photo');
    const reveal = one('#reveal-answer');
    const answer = one('#answer');
    const own = one('#try-own');
    let example;
    function displayAnswer(show) {
        answer.hidden = !show;
        one('#challenge').hidden = one('#clue').hidden = show;
        reveal.setAttribute('aria-expanded',String(show));
        reveal.textContent = show ? '再看原图' : example.action;
        const marks = one('#marks');
        marks.replaceChildren();
        if (!show) return;
        const points = example.pack || (example.point ? [example.point] : []);
        points.forEach(([x,y],i) => {
            const mark = document.createElement('span');
            mark.style.left = x+'%';
            mark.style.top = y+'%';
            mark.style.animationDelay = i*.09+'s';
            if (example.pack) mark.textContent = i+1;
            else mark.className = 'target';
            marks.append(mark);
        });
    }
    function switchMode(mode) {
        example = examples[mode];
        modes.forEach(btn => btn.setAttribute('aria-pressed', String(btn.dataset.mode === mode)));
        sample.classList.toggle('compare', mode === 'INDIVIDUAL_MATCH');
        sample.classList.toggle('flower', mode === 'PLANT_IMAGE');
        photo.width = example.width;
        photo.height = example.height;
        photo.src = sz.ctx+'/static/images/home/'+example.file+'.jpg';
        photo.alt = example.question;
        one('#challenge').textContent = example.question;
        one('#clue').textContent = example.clue;
        one('#answer strong').textContent = example.name;
        one('#answer em').textContent = example.latin;
        one('#answer p').textContent = example.text;
        own.href = sz.ctx+'/idt/task?type='+mode;
        displayAnswer(false);
        if (!reduced.matches && sample.animate) sample.animate([{opacity:.42},{opacity:1}],{duration:420,easing:'ease-out'});
    }
    modes.forEach(btn => btn.onclick = () => switchMode(btn.dataset.mode));
    reveal.onclick = () => displayAnswer(answer.hidden);
    switchMode('ANIMAL_IMAGE');
    reveal.hidden = false;

    // 由本地录音按时间等分提取的峰值。主视觉与知音模块共用同一个播放器。
    const levels = [14, 18, 16, 38, 41, 29, 13, 14, 14, 15, 14, 14, 14, 16, 13, 14, 13, 13, 13, 14, 14, 14, 14, 16, 14, 13, 68, 53, 14, 14, 15, 13, 13, 16, 14, 99, 75, 16, 17, 14, 15, 13, 14, 16, 15, 26, 36, 32, 14, 16, 14, 15, 16, 15, 17, 19, 21, 17, 16, 30, 31, 24, 16, 15, 15, 15, 15, 17, 15, 16, 14, 15, 15, 33, 18, 15, 16, 15, 15, 13, 14, 13, 13, 14, 20, 22, 26, 25, 25, 14, 14, 13, 14, 14, 16, 20, 22, 21, 14, 15, 16, 14, 15, 20, 19, 17, 16, 14, 21, 21, 24, 15];
    const audio = one('#audio');
    const seek = one('#seek');
    const bars = levels.map(height => {
        const bar = document.createElement('i');
        bar.style.height = height + '%';
        one('#bars').append(bar);
        return bar;
    });
    function clock(seconds) { return '0:' + String(Math.round(seconds)).padStart(2,'0'); }
    function syncSound() {
        const playing = !audio.paused;
        all('[data-listen]').forEach(button => {
            button.setAttribute('aria-pressed', String(playing));
            button.setAttribute('aria-label', (playing?'暂停':'播放')+'普通翠鸟鸣声');
        });
        one('.player i').className = 'layui-icon layui-icon-' + (playing?'pause':'play');
    }
    all('[data-listen]').forEach(button => {
        button.onclick = () => {
            if (!audio.paused) audio.pause();
            else audio.play().catch(() => { syncSound(); layui.layer.msg('录音暂时无法播放'); });
        };
    });
    audio.addEventListener('play', syncSound);
    audio.addEventListener('pause', syncSound);
    audio.addEventListener('timeupdate', () => {
        seek.value = audio.currentTime;
        one('#elapsed').textContent = clock(audio.currentTime) + ' / ' + clock(seek.max);
        bars.forEach((bar,i) => bar.classList.toggle('past', i < bars.length * audio.currentTime/seek.max));
    });
    audio.addEventListener('loadedmetadata', () => { if (isFinite(audio.duration)) seek.max = audio.duration; });
    seek.oninput = () => { audio.currentTime = Number(seek.value); };
    document.addEventListener('visibilitychange', () => { if (document.hidden) audio.pause(); });
    const chapters = all('.chapters details');
    const visuals = all('.field-visual img');
    chapters.forEach((chapter,i) => {
        chapter.addEventListener('toggle', () => {
            if (!chapter.open) return;
            chapters.forEach((other,j) => {
                if (i !== j) other.open = false;
                visuals[j].classList.toggle('active',i===j);
            });
        });
    });
})();

layui.use(['jquery','layer'], function () {
    'use strict';
    const atlas = document.querySelector('.search-panel form').action;
    const esc = kn.esc;
    function species(key, rows) {
        const el = document.getElementById(key);
        el.innerHTML = (rows || []).map(s =>
            '<a href="' + atlas + '/detailView?id=' + encodeURIComponent(s.id) + '"><small>' +
            (s.category === 'ANIMAL' ? '动物' : '植物') + '</small><h3>' + esc(s.cnName) +
            '</h3><em>' + esc(s.latinName) + '</em><p>' + esc(s.habitat) + '</p></a>'
        ).join('');
        el.parentElement.hidden = !rows || !rows.length;
    }
    function feed(key, rows) {
        const el = document.getElementById(key);
        el.replaceChildren();
        (rows || []).forEach(item => {
            const title = item.title || item.cnName || '';
            const button = document.createElement('button');
            button.innerHTML = '<span>' + esc(title) + '</span><time>' + esc((item.publishTime || item.createTime || '').slice(0,10)) + '</time>';
            button.onclick = () => layui.layer.alert(esc(item.summary || item.content || title), {
                title: esc(title), area: [Math.min(620,innerWidth*.9)+'px','auto']
            });
            el.append(button);
        });
        el.parentElement.hidden = !rows || !rows.length;
    }
    sz.ajax({url:sz.ctx+'/home/data',type:'get',success: data => {
        species('recommend', data.recommend);
        species('latest', data.latest);
        feed('notices', data.notices);
    }});
    kn.loadHomeContent(feed);
});
