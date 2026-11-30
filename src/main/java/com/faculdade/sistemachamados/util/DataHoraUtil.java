package com.faculdade.sistemachamados.util;

import java.time.LocalDateTime;
import java.time.ZoneId;

public final class DataHoraUtil {

    private static final ZoneId FUSO_HORARIO =
            ZoneId.of("America/Sao_Paulo");

    private DataHoraUtil() {
    }

    public static LocalDateTime agora() {
        return LocalDateTime.now(FUSO_HORARIO);
    }
}