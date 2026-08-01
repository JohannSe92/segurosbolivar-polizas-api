package com.segurosbolivar.modulo2.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CoreEventoRequest(
        @NotBlank(message = "El campo evento es obligatorio")
        String evento,

        @NotNull(message = "El campo polizaId es obligatorio")
        Integer polizaId
) {
}
