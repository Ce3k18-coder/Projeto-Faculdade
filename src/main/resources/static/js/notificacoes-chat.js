document.addEventListener("DOMContentLoaded", function () {

    const indicadores = document.querySelectorAll(
        ".notificacao-chat"
    );

    if (indicadores.length === 0) return;

    let consultando = false;
    let sessaoExpirada = false;
    let ultimaAtividade = Date.now();

    const limiteInatividade = 15 * 60 * 1000;

    // Monitora a atividade do usuário.

    ["pointerdown", "keydown", "touchstart"].forEach(evento => {

        document.addEventListener(evento, () => {

            ultimaAtividade = Date.now();

        });
    });

    // Consulta as mensagens não lidas.

    async function atualizarNotificacoes() {

        if (consultando || sessaoExpirada) return;

        if (document.hidden) return;

        if (Date.now() - ultimaAtividade >= limiteInatividade) {
            return;
        }

        consultando = true;

        try {

            const resposta = await fetch(
                "/chat/notificacoes",
                {
                    cache: "no-store"
                }
            );

            if (resposta.status === 401) {

                sessaoExpirada = true;
                window.location.href = "/";
                return;

            }

            if (!resposta.ok) return;

            const notificacoes = await resposta.json();

            indicadores.forEach(indicador => {

                const chamadoId = indicador.dataset.chamadoId;

                const quantidade =
                    notificacoes[chamadoId] || 0;

                const contador = indicador.querySelector(
                    ".notificacao-chat-contador"
                );

                contador.textContent =
                    quantidade > 99 ? "99+" : quantidade;

                indicador.hidden = quantidade === 0;

                indicador.title = quantidade === 1
                    ? "1 mensagem não lida"
                    : quantidade + " mensagens não lidas";

                indicador.setAttribute(
                    "aria-label",
                    indicador.title
                );

            });

        } catch (erro) {

            console.error(
                "Erro ao consultar notificações do chat:",
                erro
            );

        } finally {

            consultando = false;

        }
    }

    // Consulta inicial.

    atualizarNotificacoes();

    // Atualização automática a cada 5 segundos.

    setInterval(atualizarNotificacoes, 5000);

    // Atualiza ao retornar para a janela.

    document.addEventListener("visibilitychange", function () {

        if (!document.hidden) {

            atualizarNotificacoes();

        }
    });
});