(function () {
    var ACTIVE_CLASS = "scrollbars-active";
    var TARGET_CLASS = "scrollbar-target";
    var HIDE_DELAY_MS = 900;
    var EDGE_GUTTER_PX = 18;
    var LOCAL_SCROLL_SELECTOR = ".table-responsive, .thread-body, [data-scrollbar-auto]";
    var SCROLL_KEYS = ["ArrowDown", "ArrowUp", "ArrowLeft", "ArrowRight", "PageDown", "PageUp", "Home", "End", " ", "Spacebar"];
    var root = document.documentElement;
    var rootTimer = null;
    var elementTimers = new WeakMap();

    function collectTargets() {
        document.querySelectorAll(LOCAL_SCROLL_SELECTOR).forEach(function (element) {
            element.classList.add(TARGET_CLASS);
        });
    }

    function isRootScrollable() {
        return root.scrollHeight > window.innerHeight + 1 || root.scrollWidth > window.innerWidth + 1;
    }

    function isElementScrollable(element) {
        return !!element && (element.scrollHeight > element.clientHeight + 1 || element.scrollWidth > element.clientWidth + 1);
    }

    function hasScrollableOverflow(element) {
        if (!element || element === document.body) {
            return false;
        }
        var style = window.getComputedStyle(element);
        return ["auto", "scroll", "overlay"].indexOf(style.overflowY) >= 0 ||
            ["auto", "scroll", "overlay"].indexOf(style.overflowX) >= 0;
    }

    function getScrollableTarget(start) {
        if (!start || typeof start.closest !== "function") {
            return null;
        }
        var taggedTarget = start.closest("." + TARGET_CLASS);
        if (taggedTarget) {
            return taggedTarget;
        }
        var current = start;
        while (current && current !== document.body && current !== document.documentElement) {
            if (hasScrollableOverflow(current) && isElementScrollable(current)) {
                current.classList.add(TARGET_CLASS);
                return current;
            }
            current = current.parentElement;
        }
        return null;
    }

    function activateRoot(duration) {
        if (!isRootScrollable()) {
            return;
        }
        root.classList.add(ACTIVE_CLASS);
        if (rootTimer) {
            window.clearTimeout(rootTimer);
        }
        rootTimer = window.setTimeout(function () {
            root.classList.remove(ACTIVE_CLASS);
        }, duration || HIDE_DELAY_MS);
    }

    function activateElement(element, duration) {
        if (!isElementScrollable(element)) {
            return;
        }
        element.classList.add(TARGET_CLASS);
        element.classList.add(ACTIVE_CLASS);
        if (elementTimers.has(element)) {
            window.clearTimeout(elementTimers.get(element));
        }
        var timer = window.setTimeout(function () {
            element.classList.remove(ACTIVE_CLASS);
            elementTimers.delete(element);
        }, duration || HIDE_DELAY_MS);
        elementTimers.set(element, timer);
    }

    function isNearElementScrollbar(event, element) {
        if (!isElementScrollable(element)) {
            return false;
        }
        var rect = element.getBoundingClientRect();
        var withinVertical = element.scrollHeight > element.clientHeight + 1 &&
            event.clientX >= rect.right - EDGE_GUTTER_PX &&
            event.clientX <= rect.right &&
            event.clientY >= rect.top &&
            event.clientY <= rect.bottom;
        var withinHorizontal = element.scrollWidth > element.clientWidth + 1 &&
            event.clientY >= rect.bottom - EDGE_GUTTER_PX &&
            event.clientY <= rect.bottom &&
            event.clientX >= rect.left &&
            event.clientX <= rect.right;
        return withinVertical || withinHorizontal;
    }

    function isNearRootScrollbar(event) {
        if (!isRootScrollable()) {
            return false;
        }
        var nearVertical = root.scrollHeight > window.innerHeight + 1 && event.clientX >= window.innerWidth - EDGE_GUTTER_PX;
        var nearHorizontal = root.scrollWidth > window.innerWidth + 1 && event.clientY >= window.innerHeight - EDGE_GUTTER_PX;
        return nearVertical || nearHorizontal;
    }

    window.addEventListener("wheel", function (event) {
        activateRoot();
        var localScrollable = getScrollableTarget(event.target);
        if (localScrollable) {
            activateElement(localScrollable);
        }
    }, { passive: true });

    window.addEventListener("scroll", function () {
        activateRoot();
    }, { passive: true });

    document.addEventListener("scroll", function (event) {
        var target = event.target;
        if (target && target !== document && target !== document.documentElement && target !== document.body) {
            var localScrollable = getScrollableTarget(target);
            if (localScrollable) {
                activateElement(localScrollable);
            }
        }
    }, { passive: true, capture: true });

    document.addEventListener("mousemove", function (event) {
        if (event.buttons !== 0) {
            return;
        }
        var localScrollable = getScrollableTarget(event.target);
        if (localScrollable && isNearElementScrollbar(event, localScrollable)) {
            activateElement(localScrollable, 1200);
            return;
        }
        if (isNearRootScrollbar(event)) {
            activateRoot(1200);
        }
    }, { passive: true });

    document.addEventListener("mousedown", function (event) {
        var localScrollable = getScrollableTarget(event.target);
        if (localScrollable && isNearElementScrollbar(event, localScrollable)) {
            activateElement(localScrollable, 1600);
            return;
        }
        if (isNearRootScrollbar(event)) {
            activateRoot(1600);
        }
    });

    document.addEventListener("keydown", function (event) {
        if (SCROLL_KEYS.indexOf(event.key) < 0) {
            return;
        }
        var localScrollable = getScrollableTarget(event.target);
        if (localScrollable) {
            activateElement(localScrollable, 1200);
            return;
        }
        activateRoot(1200);
    });

    collectTargets();
})();
