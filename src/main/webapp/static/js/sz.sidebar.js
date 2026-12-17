(function () {
    const side = document.getElementById('sideNav');
    const menu = side.querySelector('.sz-menu');
    const toggle = document.querySelector('.nav-toggle');
    const narrow = window.matchMedia('(max-width: 880px)');
    const currentPath = location.pathname.replace(/;jsessionid=[^/]+/i, '');
    let active;
    let bestLength = 0;

    // 详情页沿用列表入口，公开问答等嵌套路由优先匹配更具体的路径。
    side.querySelectorAll('.sz-menu a, .side-foot a').forEach(function (link) {
        let route = link.pathname.replace(/\/(list|page)$/, '');
        if (route.endsWith('/wk/task/mineView') && !menu.querySelector('a[href$="/wk/task"]')) {
            route = route.replace('/mineView', '');
        }
        if ((currentPath === route || currentPath.startsWith(route + '/')) && route.length > bestLength) {
            active = link;
            bestLength = route.length;
        }
    });

    function reveal(item) {
        const viewport = menu.getBoundingClientRect();
        const box = item.getBoundingClientRect();
        if (box.top < viewport.top || box.height > viewport.height) {
            menu.scrollTop += box.top - viewport.top;
        } else if (box.bottom > viewport.bottom) {
            menu.scrollTop += box.bottom - viewport.bottom;
        }
    }

    if (active) {
        active.setAttribute('aria-current', 'page');
        const group = active.closest('details');
        if (group) group.open = true;
        if (menu.contains(active)) reveal(active);
    }

    // 分组切换时内容高度持续变化，在布局完成后让新展开的子菜单进入视口。
    const resize = new ResizeObserver(function () {
        const expanded = menu.querySelector('details[open]');
        if (expanded && expanded.offsetHeight <= menu.clientHeight) reveal(expanded);
    });
    menu.querySelectorAll('details').forEach(function (group) {
        resize.observe(group);
        group.addEventListener('toggle', function () {
            if (group.open) reveal(group);
        });
    });

    function setMenu(open) {
        document.body.classList.toggle('nav-open', open);
        toggle.setAttribute('aria-expanded', String(open));
        document.querySelector('.sz-main').inert = open;
        if (open) {
            (active || side.querySelector('.nav-close')).focus({preventScroll: true});
        } else if (narrow.matches) {
            toggle.focus({preventScroll: true});
        }
    }
    toggle.onclick = function () { setMenu(true); };
    side.querySelector('.nav-close').onclick = function () { setMenu(false); };
    document.querySelector('.nav-shade').onclick = function () { setMenu(false); };
    document.addEventListener('keydown', function (event) {
        if (event.key === 'Escape' && document.body.classList.contains('nav-open')) setMenu(false);
    });
    narrow.addEventListener('change', function () {
        if (!narrow.matches) setMenu(false);
    });
})();
