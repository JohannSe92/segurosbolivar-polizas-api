package com.segurosbolivar.modulo2.mapper;

import com.segurosbolivar.modulo2.dto.RiesgoResponse;
import com.segurosbolivar.modulo2.entity.Riesgo;

public final class RiesgoMapper {

    private RiesgoMapper() {
    }

    public static RiesgoResponse toResponse(Riesgo riesgo) {
        return new RiesgoResponse(
                riesgo.getId(),
                riesgo.getPolizaId(),
                riesgo.getTipoRiesgo(),
                riesgo.getEstado().name(),
                riesgo.getFechaAlta(),
                riesgo.getFechaCancelacion()
        );
    }
}
