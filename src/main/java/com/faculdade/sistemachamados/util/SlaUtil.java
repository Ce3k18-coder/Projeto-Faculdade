package com.faculdade.sistemachamados.util;

import com.faculdade.sistemachamados.model.Chamado;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public final class SlaUtil {

    private static final LocalTime INICIO_EXPEDIENTE =
            LocalTime.of(8, 0);

    private static final LocalTime FIM_EXPEDIENTE =
            LocalTime.of(17, 0);

    private SlaUtil() {
    }

    public static long obterLimiteSegundos(String prioridade) {

        return switch (prioridade) {
            case "ALTA" -> 14400L;
            case "MEDIA" -> 21600L;
            case "BAIXA" -> 28800L;

            default -> throw new IllegalArgumentException(
                    "Prioridade inválida."
            );
        };
    }

    public static long calcularSegundosUteis(
            LocalDateTime inicio,
            LocalDateTime fim) {

        if (inicio == null || fim == null
                || !fim.isAfter(inicio)) {
            return 0L;
        }

        long totalSegundos = 0L;

        LocalDate dia = inicio.toLocalDate();

        while (!dia.isAfter(fim.toLocalDate())) {

            LocalDateTime inicioDia =
                    dia.atTime(INICIO_EXPEDIENTE);

            LocalDateTime fimDia =
                    dia.atTime(FIM_EXPEDIENTE);

            LocalDateTime inicioContagem =
                    inicio.isAfter(inicioDia)
                            ? inicio : inicioDia;

            LocalDateTime fimContagem =
                    fim.isBefore(fimDia)
                            ? fim : fimDia;

            if (fimContagem.isAfter(inicioContagem)) {

                totalSegundos += Duration.between(
                        inicioContagem,
                        fimContagem
                ).getSeconds();
            }

            dia = dia.plusDays(1);
        }

        return totalSegundos;
    }

    public static boolean possuiSla(Chamado chamado) {

        return chamado.getPrioridade() != null
                && chamado.getSlaLimiteSegundos() != null
                && chamado.getSlaTempoConsumidoSegundos() != null;
    }

    public static long calcularTempoConsumido(
            Chamado chamado,
            LocalDateTime agora) {

        if (!possuiSla(chamado)) {
            return 0L;
        }

        long tempoConsumido =
                chamado.getSlaTempoConsumidoSegundos();

        if ("EM_ANDAMENTO".equals(chamado.getStatus())
                && chamado.getSlaInicioTrecho() != null) {

            tempoConsumido += calcularSegundosUteis(
                    chamado.getSlaInicioTrecho(),
                    agora
            );
        }

        return tempoConsumido;
    }

    public static Long calcularTempoRestante(
            Chamado chamado,
            LocalDateTime agora) {

        if (!possuiSla(chamado)) {
            return null;
        }

        return chamado.getSlaLimiteSegundos()
                - calcularTempoConsumido(chamado, agora);
    }

    public static boolean slaUltrapassado(
            Chamado chamado,
            LocalDateTime agora) {

        Long tempoRestante =
                calcularTempoRestante(chamado, agora);

        return tempoRestante != null
                && tempoRestante < 0;
    }
}