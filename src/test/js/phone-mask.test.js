const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");

const script = fs.readFileSync(
    path.join(__dirname, "../../main/resources/static/js/script.js"), "utf8"
);

function criarCampo(valor = "") {
    const listeners = {};
    const telefone = {
        value: valor,
        selectionStart: 0,
        selectionEnd: 0,
        addEventListener(tipo, callback) { listeners[tipo] = callback; },
        setSelectionRange(inicio, fim) {
            this.selectionStart = inicio;
            this.selectionEnd = fim;
        }
    };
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
            return null;
        }
    };
    vm.runInNewContext(script, { document, window: { addEventListener() {} } });
    return { telefone, listeners };
}

test("formata progressivamente e ignora caracteres não numéricos", () => {
    const { telefone, listeners } = criarCampo();
    for (const caractere of "21a999999999") {
        telefone.value += caractere;
        telefone.selectionStart = telefone.value.length;
        listeners.input();
    }
    assert.equal(telefone.value, "(21) 9 9999-9999");
});

test("formata colagem e limita a 11 dígitos", () => {
    const { telefone, listeners } = criarCampo();
    telefone.value = "21abc999999999123";
    telefone.selectionStart = telefone.value.length;
    listeners.input();
    assert.equal(telefone.value, "(21) 9 9999-9999");
});

test("permite apagar um dígito junto à pontuação", () => {
    const { telefone, listeners } = criarCampo("21999999999");
    telefone.setSelectionRange(5, 5);
    let cancelado = false;
    listeners.beforeinput({
        inputType: "deleteContentBackward",
        preventDefault() { cancelado = true; }
    });
    assert.equal(cancelado, true);
    assert.equal(telefone.value, "(29) 9 9999-999");
    assert.equal(telefone.selectionStart, 2);
});
