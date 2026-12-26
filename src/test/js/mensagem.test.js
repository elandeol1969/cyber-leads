const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");

const script = fs.readFileSync(
    path.join(__dirname, "../../main/resources/static/js/script.js"), "utf8"
);

test("ajusta a altura inicial, ao editar e ao redimensionar a tela", () => {
    const eventosCampo = {};
    const eventosJanela = {};
    const mensagem = {
        style: {},
        offsetHeight: 45,
        clientHeight: 43,
        scrollHeight: 80,
        addEventListener(tipo, callback) { eventosCampo[tipo] = callback; }
    };
    const telefone = { value: "", addEventListener() {} };
    const form = {
        querySelector(seletor) {
            return seletor === ".form-status" ? { textContent: "" } : { disabled: false };
        },
        addEventListener() {}
    };
    const document = {
        getElementById(id) {
            if (id === "booking-form") return form;
            if (id === "telefone") return telefone;
            if (id === "mensagem") return mensagem;
            return null;
        }
    };
    const window = {
        addEventListener(tipo, callback) {
            (eventosJanela[tipo] ??= []).push(callback);
        }
    };

    vm.runInNewContext(script, { document, window });
    assert.equal(mensagem.style.height, "82px");
    assert.equal(mensagem.style.overflowY, "hidden");

    mensagem.scrollHeight = 43;
    eventosCampo.input();
    assert.equal(mensagem.style.height, "45px");

    mensagem.scrollHeight = 100;
    eventosJanela.resize[0]();
    assert.equal(mensagem.style.height, "102px");
    mensagem.scrollHeight = 60;
    eventosJanela.pageshow[0]();
    assert.equal(mensagem.style.height, "62px");
});
