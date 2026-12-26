const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");

const script = fs.readFileSync(
    path.join(__dirname, "../../main/resources/static/js/script.js"), "utf8"
);

test("mostra a seta após a hero e retorna ao topo", () => {
    let destino;
    const eventosJanela = {};
    const eventosBotao = {};
    const hero = {
        nextElementSibling: { getBoundingClientRect: () => ({ top: 100 - window.scrollY }) }
    };
    const botao = {
        hidden: true,
        addEventListener(tipo, callback) { eventosBotao[tipo] = callback; }
    };
    const document = {
        getElementById(id) {
            if (id === "hero") return hero;
            if (id === "voltar-topo") return botao;
            return null;
        }
    };
    const window = {
        scrollY: 0,
        addEventListener(tipo, callback) { eventosJanela[tipo] = callback; },
        scrollTo(opcoes) { destino = opcoes; }
    };
    vm.runInNewContext(script, { document, window });

    assert.equal(botao.hidden, true);
    window.scrollY = 100;
    eventosJanela.scroll();
    assert.equal(botao.hidden, false);
    eventosBotao.click();
    assert.equal(destino.top, 0);
    window.scrollY = 0;
    eventosJanela.scroll();
    assert.equal(botao.hidden, true);
});
