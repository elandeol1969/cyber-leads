const hero = document.getElementById("hero");
const voltarTopo = document.getElementById("voltar-topo");

if (hero && voltarTopo) {
    function atualizarBotaoTopo() {
        voltarTopo.hidden = hero.nextElementSibling.getBoundingClientRect().top > 0;
    }

    window.addEventListener("scroll", atualizarBotaoTopo, { passive: true });
    window.addEventListener("resize", atualizarBotaoTopo);
    window.addEventListener("pageshow", atualizarBotaoTopo);
    voltarTopo.addEventListener("click", () => window.scrollTo({ top: 0, behavior: "auto" }));
    atualizarBotaoTopo();
}

const form = document.getElementById("booking-form");

if (form) {
    const button = form.querySelector('button[type="submit"]');
    const status = form.querySelector(".form-status");
    const telefone = document.getElementById("telefone");
    const mensagem = document.getElementById("mensagem");

    for (const id of ["assunto", "mensagem"]) {
        const campo = document.getElementById(id);
        const aviso = document.getElementById(`${id}-limite`);
        if (campo && aviso) {
            const atualizarAviso = () => {
                aviso.textContent = campo.value.length >= campo.maxLength
                    ? `Limite de ${campo.maxLength} caracteres atingido.`
                    : "";
            };
            campo.addEventListener("input", atualizarAviso);
            window.addEventListener("pageshow", atualizarAviso);
            atualizarAviso();
        }
    }

    if (mensagem) {
        function ajustarAlturaMensagem() {
            mensagem.style.height = "auto";
            const bordas = mensagem.offsetHeight - mensagem.clientHeight;
            mensagem.style.height = `${mensagem.scrollHeight + bordas}px`;
        }

        mensagem.style.overflowY = "hidden";
        mensagem.addEventListener("input", ajustarAlturaMensagem);
        window.addEventListener("resize", ajustarAlturaMensagem);
        window.addEventListener("pageshow", ajustarAlturaMensagem);
        ajustarAlturaMensagem();
    }

    function formatarTelefone(posicaoDigitos) {
        const digitos = telefone.value.replace(/\D/g, "").slice(0, 11);
        let formatado = digitos ? `(${digitos.slice(0, 2)}` : "";
        if (digitos.length > 2) formatado += `) ${digitos.slice(2, 3)}`;
        if (digitos.length > 3) formatado += ` ${digitos.slice(3, 7)}`;
        if (digitos.length > 7) formatado += `-${digitos.slice(7)}`;
        telefone.value = formatado;

        if (posicaoDigitos !== undefined) {
            let posicao = 0;
            let contagem = 0;
            while (posicao < formatado.length && contagem < posicaoDigitos) {
                if (/\d/.test(formatado[posicao])) contagem++;
                posicao++;
            }
            telefone.setSelectionRange(posicao, posicao);
        }
    }

    telefone.addEventListener("input", () => {
        const posicaoDigitos = telefone.value.slice(0, telefone.selectionStart).replace(/\D/g, "").length;
        formatarTelefone(posicaoDigitos);
    });

    telefone.addEventListener("beforeinput", (event) => {
        const inicio = telefone.selectionStart;
        if (inicio !== telefone.selectionEnd) return;

        const paraTras = event.inputType === "deleteContentBackward";
        const paraFrente = event.inputType === "deleteContentForward";
        if (!paraTras && !paraFrente) return;

        let indice = paraTras ? inicio - 1 : inicio;
        if (indice < 0 || indice >= telefone.value.length || /\d/.test(telefone.value[indice])) return;

        while (indice >= 0 && indice < telefone.value.length && /\D/.test(telefone.value[indice])) {
            indice += paraTras ? -1 : 1;
        }
        if (indice < 0 || indice >= telefone.value.length) return;

        event.preventDefault();
        const antes = telefone.value.slice(0, indice);
        telefone.value = antes + telefone.value.slice(indice + 1);
        formatarTelefone(antes.replace(/\D/g, "").length);
    });

    formatarTelefone();

    form.addEventListener("submit", () => {
        button.disabled = true;
        status.textContent = "Enviando solicitação...";
    });

    window.addEventListener("pageshow", () => {
        button.disabled = false;
        status.textContent = "";
    });

    const error = document.getElementById("form-error");
    if (error) {
        error.focus();
    }
}