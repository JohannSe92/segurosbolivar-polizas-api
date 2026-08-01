package com.segurosbolivar.modulo2.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolizaResponse(
        Integer id,
        String tipo,
        String tomador,
        String asegurado,
        String beneficiario,
        LocalDate fechaInicioVigencia,
        LocalDate fechaFinVigencia,
        BigDecimal valorCanonMensual,
        BigDecimal valorPrima,
        String estado
) {
}
