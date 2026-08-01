package com.segurosbolivar.modulo2.mapper;

import com.segurosbolivar.modulo2.dto.PolizaResponse;
import com.segurosbolivar.modulo2.entity.Poliza;

public final class PolizaMapper {

    private PolizaMapper() {
    }

    public static PolizaResponse toResponse(Poliza poliza) {
        return new PolizaResponse(
                poliza.getId(),
                poliza.getTipo().name(),
                poliza.getTomador(),
                poliza.getAsegurado(),
                poliza.getBeneficiario(),
                poliza.getFechaInicioVigencia(),
                poliza.getFechaFinVigencia(),
                poliza.getValorCanonMensual(),
                poliza.getValorPrima(),
                poliza.getEstado().name()
        );
    }
}
