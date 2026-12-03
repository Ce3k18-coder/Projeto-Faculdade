document.addEventListener("DOMContentLoaded", function () {

    const painel = document.getElementById("controle-sla");

    if (!painel) {
        return;
    }

    const limite = Number(painel.dataset.limite);
    const consumidoInicial = Number(painel.dataset.consumido);
    const status = painel.dataset.status;

    // Horário de São Paulo recebido do servidor.
    const horarioInicial = Date.parse(
        painel.dataset.horario.split(".")[0] + "-03:00"
    );

    const inicioCronometro = performance.now();

    const elementoLimite = document.getElementById("sla-limite");
    const elementoConsumido = document.getElementById("sla-consumido");
    const elementoRestante = document.getElementById("sla-restante");
    const tituloRestante = document.getElementById("sla-titulo-restante");
    const barra = document.getElementById("sla-barra-preenchimento");
    const percentual = document.getElementById("sla-percentual");
    const situacao = document.getElementById("sla-situacao");

    function formatarTempo(segundos) {

        segundos = Math.floor(Math.abs(segundos));

        const horas = Math.floor(segundos / 3600);
        const minutos = Math.floor((segundos % 3600) / 60);
        const segundosRestantes = segundos % 60;

        return String(horas).padStart(2, "0") + ":" +
            String(minutos).padStart(2, "0") + ":" +
            String(segundosRestantes).padStart(2, "0");
    }

    function calcularSegundosUteis(inicio, fim) {

        if (fim <= inicio) {
            return 0;
        }

        let total = 0;

        // Converte os horários para a referência de São Paulo.
        const deslocamento = 3 * 60 * 60 * 1000;

        const inicioLocal = inicio - deslocamento;
        const fimLocal = fim - deslocamento;

        const dia = new Date(inicioLocal);

        dia.setUTCHours(0, 0, 0, 0);

        while (dia.getTime() <= fimLocal) {

            const inicioExpediente =
                dia.getTime() + 8 * 60 * 60 * 1000;

            const fimExpediente =
                dia.getTime() + 17 * 60 * 60 * 1000;

            const inicioContagem =
                Math.max(inicioLocal, inicioExpediente);

            const fimContagem =
                Math.min(fimLocal, fimExpediente);

            if (fimContagem > inicioContagem) {

                total += (fimContagem - inicioContagem) / 1000;
            }

            dia.setUTCDate(dia.getUTCDate() + 1);
        }

        return Math.floor(total);
    }

    function dentroDoExpediente(horario) {

        const horarioLocal = new Date(
            horario - 3 * 60 * 60 * 1000
        );

        const hora = horarioLocal.getUTCHours();

        return hora >= 8 && hora < 17;
    }

    function atualizarSla() {

        const agora = horarioInicial +
            (performance.now() - inicioCronometro);

        let consumido = consumidoInicial;

        if (status === "EM_ANDAMENTO") {

            consumido += calcularSegundosUteis(
                horarioInicial,
                agora
            );
        }

        const restante = limite - consumido;

        const porcentagem = (consumido / limite) * 100;

        elementoLimite.textContent = formatarTempo(limite);
        elementoConsumido.textContent = formatarTempo(consumido);
        elementoRestante.textContent = formatarTempo(restante);

        barra.style.width =
            Math.min(100, Math.max(0, porcentagem)) + "%";

        percentual.textContent =
            porcentagem.toFixed(1).replace(".", ",") +
            "% do prazo utilizado";

        tituloRestante.textContent =
            restante < 0 ? "Tempo excedido" : "Tempo restante";

        let cor = "#16a34a";
        let mensagem = "Dentro do prazo";

        if (restante < 0) {

            cor = "#dc2626";
            mensagem = "SLA ultrapassado";

        } else if (restante <= 1800) {

            cor = "#d97706";
            mensagem = "Prazo próximo do vencimento";
        }

        if (status === "FINALIZADO") {

            mensagem = restante < 0
                ? "Finalizado fora do SLA"
                : "Finalizado dentro do SLA";

            cor = restante < 0 ? "#dc2626" : "#16a34a";

        } else if (status === "EM_ESPERA") {

            mensagem = restante < 0
                ? "SLA ultrapassado - Em espera"
                : "SLA pausado - Em espera";

            cor = restante < 0 ? "#dc2626" : "#ea580c";

        } else if (status === "EM_ANDAMENTO"
            && !dentroDoExpediente(agora)) {

            mensagem = restante < 0
                ? "SLA ultrapassado - Fora do expediente"
                : "Contagem suspensa - Fora do expediente";

            cor = restante < 0 ? "#dc2626" : "#64748b";
        }

        elementoRestante.style.color = cor;
        situacao.style.color = cor;
        situacao.textContent = mensagem;
        barra.style.backgroundColor = cor;
    }

    atualizarSla();

    if (status === "EM_ANDAMENTO") {

        setInterval(atualizarSla, 1000);
    }
});