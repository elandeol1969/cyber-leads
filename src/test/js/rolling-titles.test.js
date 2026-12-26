const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");

const script = fs.readFileSync(
    path.join(__dirname, "../../main/resources/static/js/rolling-titles.js"), "utf8"
);

test("anima os títulos ao entrar na tela e atualiza a profundidade quando mudam de tamanho", () => {
    let updateSize;
    let updateVisibility;
    const classes = new Set();
    const title = {
        offsetHeight: 80,
        style: { setProperty(name, value) { this[name] = value; } },
        classList: {
            add(name) { classes.add(name); },
            toggle(name, visible) { if (visible) classes.add(name); else classes.delete(name); }
        }
    };
    const document = { querySelectorAll: () => [title] };
    const window = {
        ResizeObserver: true,
        IntersectionObserver: true,
        addEventListener() {}
    };
    class ResizeObserver {
        constructor(callback) { updateSize = callback; }
        observe() {}
    }
    class IntersectionObserver {
        constructor(callback) { updateVisibility = callback; }
        observe() {}
    }

    vm.runInNewContext(script, { document, window, ResizeObserver, IntersectionObserver });
    assert.equal(title.style["--rolling-depth"], "40px");
    assert.equal(classes.has("is-ready"), true);
    updateVisibility([{ target: title, isIntersecting: true }]);
    assert.equal(classes.has("is-visible"), true);
    updateVisibility([{ target: title, isIntersecting: false }]);
    assert.equal(classes.has("is-visible"), false);
    title.offsetHeight = 120;
    updateSize();
    assert.equal(title.style["--rolling-depth"], "60px");
});

test("mantém o efeito disponível quando IntersectionObserver não existe", () => {
    const classes = new Set();
    const title = {
        offsetHeight: 40,
        style: { setProperty() {} },
        classList: { add(name) { classes.add(name); } }
    };
    vm.runInNewContext(script, {
        document: { querySelectorAll: () => [title] },
        window: { addEventListener() {} }
    });
    assert.equal(classes.has("is-visible"), true);
});
