package com.segurosbolivar.modulo2.dto;

import java.time.LocalDateTime;

public record CoreEventoResponse(
        String mensaje,
        String evento,
        Integer polizaId,
        LocalDateTime timestamp
) {
}
