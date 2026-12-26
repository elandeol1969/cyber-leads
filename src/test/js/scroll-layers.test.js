const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");

const script = fs.readFileSync(
    path.join(__dirname, "../../main/resources/static/js/scroll-layers.js"), "utf8"
);

test("ajusta a posição das seções à altura da tela e às mudanças de conteúdo", () => {
    const eventos = {};
    let atualizarObservador;
    const observados = [];
    const criarCamada = (altura) => ({
        offsetHeight: altura,
        classList: { add(nome) { assert.equal(nome, "scroll-layer"); } },
        style: { setProperty(nome, valor) { this[nome] = valor; } }
    });
    const curta = criarCamada(400);
    const longa = criarCamada(900);
    const document = {
        documentElement: { clientHeight: 600 },
        querySelectorAll: () => [curta, longa]
    };
    const window = {
        ResizeObserver: true,
        addEventListener(tipo, callback) { eventos[tipo] = callback; }
    };
    class ResizeObserver {
        constructor(callback) { atualizarObservador = callback; }
        observe(layer) { observados.push(layer); }
    }

    vm.runInNewContext(script, { document, window, ResizeObserver });
    assert.equal(curta.style["--layer-top"], "0px");
    assert.equal(longa.style["--layer-top"], "-300px");
    assert.equal(observados.length, 2);

    document.documentElement.clientHeight = 500;
    eventos.resize();
    assert.equal(longa.style["--layer-top"], "-400px");
    longa.offsetHeight = 450;
    atualizarObservador();
    assert.equal(longa.style["--layer-top"], "0px");
});
