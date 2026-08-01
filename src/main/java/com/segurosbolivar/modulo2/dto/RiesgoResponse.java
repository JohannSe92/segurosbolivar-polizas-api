package com.segurosbolivar.modulo2.dto;

import java.time.LocalDateTime;

public record RiesgoResponse(
        Integer id,
        Integer polizaId,
        String tipoRiesgo,
        String estado,
        LocalDateTime fechaAlta,
        LocalDateTime fechaCancelacion
) {
}
