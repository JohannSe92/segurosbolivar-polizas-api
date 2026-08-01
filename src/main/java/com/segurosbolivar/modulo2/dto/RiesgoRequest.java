package com.segurosbolivar.modulo2.dto;

import jakarta.validation.constraints.NotBlank;

public record RiesgoRequest(
        @NotBlank(message = "El campo tipoRiesgo es obligatorio")
        String tipoRiesgo
) {
}
