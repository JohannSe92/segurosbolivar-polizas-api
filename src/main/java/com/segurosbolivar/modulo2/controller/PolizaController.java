package com.segurosbolivar.modulo2.controller;

import com.segurosbolivar.modulo2.dto.PolizaResponse;
import com.segurosbolivar.modulo2.dto.RenovarRequest;
import com.segurosbolivar.modulo2.dto.RiesgoRequest;
import com.segurosbolivar.modulo2.dto.RiesgoResponse;
import com.segurosbolivar.modulo2.service.PolizaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/polizas")
public class PolizaController {

    private final PolizaService polizaService;

    public PolizaController(PolizaService polizaService) {
        this.polizaService = polizaService;
    }

    @GetMapping
    public List<PolizaResponse> listar(@RequestParam(required = false) String tipo,
                                        @RequestParam(required = false) String estado) {
        return polizaService.listar(tipo, estado);
    }

    @GetMapping("/{id}/riesgos")
    public List<RiesgoResponse> riesgosDePoliza(@PathVariable Integer id) {
        return polizaService.obtenerRiesgos(id);
    }

    @PostMapping("/{id}/renovar")
    public PolizaResponse renovar(@PathVariable Integer id, @Valid @RequestBody RenovarRequest request) {
        return polizaService.renovar(id, request.ipc());
    }

    @PostMapping("/{id}/cancelar")
    public PolizaResponse cancelar(@PathVariable Integer id) {
        return polizaService.cancelar(id);
    }

    @PostMapping("/{id}/riesgos")
    @ResponseStatus(HttpStatus.CREATED)
    public RiesgoResponse agregarRiesgo(@PathVariable Integer id, @Valid @RequestBody RiesgoRequest request) {
        return polizaService.agregarRiesgo(id, request.tipoRiesgo());
    }
}
