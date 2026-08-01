package com.segurosbolivar.modulo2.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * ipc: porcentaje de IPC a aplicar sobre canon y prima, ej. 6.5 para 6.5%.
 */
public record RenovarRequest(
        @NotNull(message = "El campo ipc es obligatorio")
        @DecimalMin(value = "0.0", inclusive = true, message = "El ipc no puede ser negativo")
        BigDecimal ipc
) {
}
