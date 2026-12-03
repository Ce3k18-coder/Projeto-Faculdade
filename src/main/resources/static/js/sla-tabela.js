document.addEventListener("DOMContentLoaded", function () {

    const cronometros = document.querySelectorAll(".sla-tabela");

    if (cronometros.length === 0) {
        return;
    }

    const inicioCronometro = performance.now();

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

    function atualizarCronometros() {

        cronometros.forEach(function (elemento) {

            const limite = Number(elemento.dataset.limite);
            const consumidoInicial =
                Number(elemento.dataset.consumido);

            const status = elemento.dataset.status;

            const horarioInicial = Date.parse(
                elemento.dataset.horario.split(".")[0] + "-03:00"
            );

            if (!elemento.dataset.consumido ||
                !Number.isFinite(horarioInicial) ||
                !Number.isFinite(limite) ||
                !Number.isFinite(consumidoInicial) ||
                limite <= 0) {

                elemento.textContent = "—";
                return;
            }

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

            elemento.textContent =
                (restante < 0 ? "-" : "") +
                formatarTempo(restante);

            elemento.classList.remove(
                "sla-normal",
                "sla-alerta",
                "sla-atrasado",
                "sla-pausado"
            );

            if (restante < 0) {

                elemento.classList.add("sla-atrasado");
                elemento.title = "SLA ultrapassado";

            } else if (status === "EM_ESPERA") {

                elemento.classList.add("sla-pausado");
                elemento.title = "SLA pausado";

            } else if (restante <= 1800) {

                elemento.classList.add("sla-alerta");
                elemento.title = "Prazo próximo do vencimento";

            } else {

                elemento.classList.add("sla-normal");
                elemento.title = "Dentro do prazo";
            }

            if (status === "EM_ESPERA" && restante < 0) {
                elemento.title = "SLA ultrapassado - Em espera";
            }
        });
    }

    atualizarCronometros();

    setInterval(atualizarCronometros, 1000);
});