package com.segurosbolivar.modulo2.controller;

import com.segurosbolivar.modulo2.dto.CoreEventoRequest;
import com.segurosbolivar.modulo2.dto.CoreEventoResponse;
import com.segurosbolivar.modulo2.service.CoreMockService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/core-mock")
public class CoreMockController {

    private final CoreMockService coreMockService;

    public CoreMockController(CoreMockService coreMockService) {
        this.coreMockService = coreMockService;
    }

    @PostMapping("/evento")
    public CoreEventoResponse recibirEvento(@Valid @RequestBody CoreEventoRequest request) {
        return coreMockService.registrarEvento(request.evento(), request.polizaId());
    }
}
