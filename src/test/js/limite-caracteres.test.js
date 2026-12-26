const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const path = require("node:path");
const vm = require("node:vm");

const script = fs.readFileSync(
    path.join(__dirname, "../../main/resources/static/js/script.js"), "utf8"
);

test("exibe e remove os avisos conforme os limites de cada campo", () => {
    function campo(maxLength) {
        return {
            value: "", maxLength, style: {}, offsetHeight: 45, clientHeight: 43, scrollHeight: 43,
            listeners: {},
            addEventListener(tipo, callback) {
                (this.listeners[tipo] ??= []).push(callback);
            },
            digitar(valor) {
                this.value = valor;
                for (const callback of this.listeners.input) callback();
            }
        };
    }

    const assunto = campo(48);
    const mensagem = campo(256);
    const avisoAssunto = { textContent: "" };
    const avisoMensagem = { textContent: "" };
    const telefone = { value: "", addEventListener() {} };
    const form = {
        querySelector(seletor) {
            return seletor === ".form-status" ? { textContent: "" } : { disabled: false };
        },
        addEventListener() {}
    };
    const elementos = {
        "booking-form": form, telefone, assunto, mensagem,
        "assunto-limite": avisoAssunto, "mensagem-limite": avisoMensagem
    };
    const eventosJanela = {};
    const document = { getElementById(id) { return elementos[id] || null; } };
    const window = {
        addEventListener(tipo, callback) {
            (eventosJanela[tipo] ??= []).push(callback);
        }
    };

    vm.runInNewContext(script, { document, window });
    assunto.digitar("a".repeat(47));
    mensagem.digitar("b".repeat(255));
    assert.equal(avisoAssunto.textContent, "");
    assert.equal(avisoMensagem.textContent, "");

    assunto.digitar("a".repeat(48));
    mensagem.digitar("b".repeat(256));
    assert.equal(avisoAssunto.textContent, "Limite de 48 caracteres atingido.");
    assert.equal(avisoMensagem.textContent, "Limite de 256 caracteres atingido.");

    assunto.digitar("a".repeat(47));
    mensagem.digitar("b".repeat(255));
    assert.equal(avisoAssunto.textContent, "");
    assert.equal(avisoMensagem.textContent, "");

    assunto.value = "a".repeat(48);
    mensagem.value = "b".repeat(256);
    for (const callback of eventosJanela.pageshow) callback();
    assert.equal(avisoAssunto.textContent, "Limite de 48 caracteres atingido.");
    assert.equal(avisoMensagem.textContent, "Limite de 256 caracteres atingido.");
});
