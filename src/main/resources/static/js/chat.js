document.addEventListener("DOMContentLoaded", function () {

    const chat = document.getElementById("chat-chamado");

    if (!chat) return;

    const url = chat.dataset.url;
    const csrfToken = chat.dataset.csrfToken;
    const csrfHeader = chat.dataset.csrfHeader;

    const mensagens = document.getElementById("chat-mensagens");
    const formulario = document.getElementById("chat-formulario");
    const campoTexto = document.getElementById("chat-texto");
    const botaoEnviar = document.getElementById("chat-enviar");
    const avisoErro = document.getElementById("chat-erro");
    const indicador = document.getElementById("chat-nao-lidas");

    let ultimaConversa = null;
    let carregando = false;
    let sessaoExpirada = false;
    let ultimaAtividade = Date.now();

    const limiteInatividade = 15 * 60 * 1000;

    // Controla a atividade do usuário.

    ["pointerdown", "keydown", "touchstart"].forEach(evento => {
        document.addEventListener(evento, () => {
            ultimaAtividade = Date.now();
        });
    });

    // Exibe mensagens de erro.

    function exibirErro(texto) {
        avisoErro.textContent = texto;
        avisoErro.hidden = false;
    }

    function limparErro() {
        avisoErro.textContent = "";
        avisoErro.hidden = true;
    }

    // Verifica a resposta do servidor.

    function verificarResposta(resposta) {

        if (resposta.status === 401) {
            sessaoExpirada = true;
            window.location.href = "/";
            throw new Error("Sessão expirada.");
        }

        if (resposta.status === 403) {
            throw new Error("Acesso não autorizado.");
        }

        if (!resposta.ok) {
            throw new Error(
                "Não foi possível realizar a operação."
            );
        }

        return resposta;
    }

    // Monta as mensagens na interface.

    function renderizarMensagens(lista) {

        const conversaAtual = JSON.stringify(lista);

        if (conversaAtual === ultimaConversa) return;

        const deveRolar =
            ultimaConversa === null ||
            mensagens.scrollHeight -
            mensagens.scrollTop -
            mensagens.clientHeight < 100;

        ultimaConversa = conversaAtual;

        mensagens.replaceChildren();

        if (lista.length === 0) {

            const vazio = document.createElement("div");

            vazio.className = "chat-vazio";
            vazio.textContent =
                "Nenhuma mensagem até o momento.";

            mensagens.appendChild(vazio);

            return;
        }

        lista.forEach(item => {

            const linha = document.createElement("div");

            linha.className = item.propria
                ? "chat-linha chat-propria"
                : "chat-linha chat-recebida";

            const balao = document.createElement("div");
            balao.className = "chat-balao";

            const remetente = document.createElement("div");
            remetente.className = "chat-remetente";

            const perfil = item.perfil === "TECNICO"
                ? "Técnico"
                : "Aluno";

            remetente.textContent = item.propria
                ? "Você · " + perfil
                : item.remetente + " · " + perfil;

            const texto = document.createElement("div");
            texto.className = "chat-texto-mensagem";
            texto.textContent = item.mensagem;

            const rodape = document.createElement("div");
            rodape.className = "chat-rodape-mensagem";

            const horario = document.createElement("span");
            horario.textContent = item.dataEnvio;

            rodape.appendChild(horario);

            if (item.propria) {

                const leitura = document.createElement("span");

                leitura.className = item.lida
                    ? "chat-confirmacao chat-lida"
                    : "chat-confirmacao";

                leitura.textContent = item.lida
                    ? "✓✓"
                    : "✓";

                leitura.title = item.lida
                    ? "Mensagem lida"
                    : "Mensagem enviada";

                rodape.appendChild(leitura);
            }

            balao.appendChild(remetente);
            balao.appendChild(texto);
            balao.appendChild(rodape);

            linha.appendChild(balao);
            mensagens.appendChild(linha);
        });

        if (deveRolar) {
            mensagens.scrollTop = mensagens.scrollHeight;
        }
    }

    // Marca mensagens recebidas como lidas.

    async function marcarComoLidas() {

        const resposta = await fetch(url + "/ler", {
            method: "POST",
            headers: {
                [csrfHeader]: csrfToken
            }
        });

        verificarResposta(resposta);
    }

    // Consulta as mensagens no servidor.

    async function carregarMensagens() {

        if (carregando || sessaoExpirada) return;

        if (document.hidden) return;

        if (Date.now() - ultimaAtividade >= limiteInatividade) {
            return;
        }

        carregando = true;

        try {

            const resposta = await fetch(url + "/mensagens", {
                cache: "no-store"
            });

            verificarResposta(resposta);

            const lista = await resposta.json();

            renderizarMensagens(lista);

            const naoLidas = lista.filter(item =>
                !item.propria && !item.lida
            ).length;

            indicador.textContent = naoLidas;
            indicador.hidden = naoLidas === 0;

            const posicao = chat.getBoundingClientRect();

            const chatVisivel =
                posicao.top < window.innerHeight &&
                posicao.bottom > 0;

            if (naoLidas > 0 && chatVisivel) {

                await marcarComoLidas();

                indicador.hidden = true;
            }

            limparErro();

        } catch (erro) {

            exibirErro(erro.message);

        } finally {

            carregando = false;
        }
    }

    // Envia uma nova mensagem.

    if (formulario) {

        formulario.addEventListener("submit", async function (evento) {

            evento.preventDefault();

            const texto = campoTexto.value.trim();

            if (!texto || texto.length > 2000) return;

            botaoEnviar.disabled = true;
            campoTexto.disabled = true;

            limparErro();

            try {

                const dados = new URLSearchParams();

                dados.append("mensagem", texto);

                const resposta = await fetch(url + "/enviar", {

                    method: "POST",

                    headers: {
                        "Content-Type":
                            "application/x-www-form-urlencoded",
                        [csrfHeader]: csrfToken
                    },

                    body: dados.toString()
                });

                verificarResposta(resposta);

                campoTexto.value = "";

                await carregarMensagens();

                mensagens.scrollTop = mensagens.scrollHeight;

            } catch (erro) {

                exibirErro(
                    "Não foi possível enviar a mensagem. " +
                    "Verifique se o chamado continua ativo."
                );

            } finally {

                botaoEnviar.disabled = false;
                campoTexto.disabled = false;
                campoTexto.focus();
            }
        });

        // Enter envia e Shift + Enter quebra a linha.

        campoTexto.addEventListener("keydown", function (evento) {

            if (evento.key === "Enter" && !evento.shiftKey) {

                evento.preventDefault();

                if (!botaoEnviar.disabled) {
                    formulario.requestSubmit();
                }
            }
        });
    }

    // Carregamento inicial.

    carregarMensagens();

    // Atualiza a conversa a cada 5 segundos.

    setInterval(carregarMensagens, 5000);

    document.addEventListener("visibilitychange", function () {

        if (!document.hidden) {
            carregarMensagens();
        }
    });
});