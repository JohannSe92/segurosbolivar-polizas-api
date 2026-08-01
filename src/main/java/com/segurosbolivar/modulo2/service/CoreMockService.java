package com.segurosbolivar.modulo2.service;

import com.segurosbolivar.modulo2.dto.CoreEventoResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Mock del "servicio agnostico de edicion" (capa media WebLogic) que
 * mantiene sincronizado el CORE transaccional legado, segun lo descrito en
 * el diseno del Modulo 1. Unico proposito: dejar constancia en logs de que
 * la operacion se intento enviar al CORE. No implementa reintentos, colas
 * ni ninguna integracion real.
 *
 * Se invoca desde POST /core-mock/evento y tambien internamente desde
 * PolizaService/RiesgoService tras cada operacion que cambia el estado de
 * una poliza o de un riesgo.
 */
@Service
public class CoreMockService {

    private static final Logger log = LoggerFactory.getLogger(CoreMockService.class);

    public CoreEventoResponse registrarEvento(String evento, Integer polizaId) {
        log.info("[CORE-MOCK] Evento enviado al CORE -> evento={}, polizaId={}", evento, polizaId);
        return new CoreEventoResponse(
                "Evento registrado para envio al CORE",
                evento,
                polizaId,
                LocalDateTime.now()
        );
    }
}
