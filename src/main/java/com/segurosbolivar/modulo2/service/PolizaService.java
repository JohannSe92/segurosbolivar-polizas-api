package com.segurosbolivar.modulo2.service;

import com.segurosbolivar.modulo2.dto.PolizaResponse;
import com.segurosbolivar.modulo2.dto.RiesgoResponse;
import com.segurosbolivar.modulo2.entity.EstadoPoliza;
import com.segurosbolivar.modulo2.entity.EstadoRiesgo;
import com.segurosbolivar.modulo2.entity.HistorialRenovacion;
import com.segurosbolivar.modulo2.entity.Poliza;
import com.segurosbolivar.modulo2.entity.Riesgo;
import com.segurosbolivar.modulo2.entity.TipoPoliza;
import com.segurosbolivar.modulo2.exception.BusinessRuleException;
import com.segurosbolivar.modulo2.exception.ResourceNotFoundException;
import com.segurosbolivar.modulo2.mapper.PolizaMapper;
import com.segurosbolivar.modulo2.mapper.RiesgoMapper;
import com.segurosbolivar.modulo2.repository.HistorialRenovacionRepository;
import com.segurosbolivar.modulo2.repository.PolizaRepository;
import com.segurosbolivar.modulo2.repository.RiesgoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PolizaService {

    private final PolizaRepository polizaRepository;
    private final RiesgoRepository riesgoRepository;
    private final HistorialRenovacionRepository historialRenovacionRepository;
    private final CoreMockService coreMockService;

    public PolizaService(PolizaRepository polizaRepository,
                          RiesgoRepository riesgoRepository,
                          HistorialRenovacionRepository historialRenovacionRepository,
                          CoreMockService coreMockService) {
        this.polizaRepository = polizaRepository;
        this.riesgoRepository = riesgoRepository;
        this.historialRenovacionRepository = historialRenovacionRepository;
        this.coreMockService = coreMockService;
    }

    public List<PolizaResponse> listar(String tipoParam, String estadoParam) {
        TipoPoliza tipo = parseTipo(tipoParam);
        EstadoPoliza estado = parseEstado(estadoParam);

        List<Poliza> polizas;
        if (tipo != null && estado != null) {
            polizas = polizaRepository.findByTipoAndEstado(tipo, estado);
        } else if (tipo != null) {
            polizas = polizaRepository.findByTipo(tipo);
        } else if (estado != null) {
            polizas = polizaRepository.findByEstado(estado);
        } else {
            polizas = polizaRepository.findAll();
        }

        return polizas.stream().map(PolizaMapper::toResponse).collect(Collectors.toList());
    }

    public List<RiesgoResponse> obtenerRiesgos(Integer polizaId) {
        Poliza poliza = obtenerPolizaOrThrow(polizaId);
        return riesgoRepository.findByPolizaId(poliza.getId()).stream()
                .map(RiesgoMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public PolizaResponse renovar(Integer id, BigDecimal ipc) {
        Poliza poliza = obtenerPolizaOrThrow(id);

        if (poliza.getEstado() == EstadoPoliza.CANCELADA) {
            throw new BusinessRuleException("No se puede renovar una poliza cancelada");
        }

        BigDecimal canonAnterior = poliza.getValorCanonMensual();
        BigDecimal primaAnterior = poliza.getValorPrima();

        BigDecimal factor = BigDecimal.ONE.add(ipc.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP));
        BigDecimal canonNuevo = canonAnterior.multiply(factor).setScale(2, RoundingMode.HALF_UP);
        BigDecimal primaNueva = primaAnterior.multiply(factor).setScale(2, RoundingMode.HALF_UP);

        poliza.setValorCanonMensual(canonNuevo);
        poliza.setValorPrima(primaNueva);
        poliza.setEstado(EstadoPoliza.RENOVADA);
        polizaRepository.save(poliza);

        HistorialRenovacion historial = new HistorialRenovacion();
        historial.setPolizaId(poliza.getId());
        historial.setCanonAnterior(canonAnterior);
        historial.setCanonNuevo(canonNuevo);
        historial.setIpcAplicado(ipc);
        historial.setFechaRenovacion(LocalDateTime.now());
        historialRenovacionRepository.save(historial);

        coreMockService.registrarEvento("RENOVACION_POLIZA", poliza.getId());

        return PolizaMapper.toResponse(poliza);
    }

    @Transactional
    public PolizaResponse cancelar(Integer id) {
        Poliza poliza = obtenerPolizaOrThrow(id);

        if (poliza.getEstado() == EstadoPoliza.CANCELADA) {
            throw new BusinessRuleException("La poliza ya se encuentra cancelada");
        }

        poliza.setEstado(EstadoPoliza.CANCELADA);
        polizaRepository.save(poliza);

        List<Riesgo> riesgosActivos = riesgoRepository.findByPolizaIdAndEstado(id, EstadoRiesgo.ACTIVO);
        LocalDateTime ahora = LocalDateTime.now();
        riesgosActivos.forEach(riesgo -> {
            riesgo.setEstado(EstadoRiesgo.CANCELADO);
            riesgo.setFechaCancelacion(ahora);
        });
        riesgoRepository.saveAll(riesgosActivos);

        coreMockService.registrarEvento("CANCELACION_POLIZA", poliza.getId());

        return PolizaMapper.toResponse(poliza);
    }

    @Transactional
    public RiesgoResponse agregarRiesgo(Integer polizaId, String tipoRiesgo) {
        Poliza poliza = obtenerPolizaOrThrow(polizaId);

        if (poliza.getTipo() != TipoPoliza.COLECTIVA) {
            throw new BusinessRuleException("Solo se pueden agregar riesgos a polizas de tipo COLECTIVA");
        }

        Riesgo riesgo = new Riesgo();
        riesgo.setPolizaId(poliza.getId());
        riesgo.setTipoRiesgo(tipoRiesgo);
        riesgo.setEstado(EstadoRiesgo.ACTIVO);
        riesgo.setFechaAlta(LocalDateTime.now());
        riesgoRepository.save(riesgo);

        coreMockService.registrarEvento("ALTA_RIESGO", poliza.getId());

        return RiesgoMapper.toResponse(riesgo);
    }

    private Poliza obtenerPolizaOrThrow(Integer id) {
        return polizaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poliza no encontrada con id: " + id));
    }

    private TipoPoliza parseTipo(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return TipoPoliza.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Tipo de poliza invalido: " + value + ". Valores permitidos: INDIVIDUAL, COLECTIVA");
        }
    }

    private EstadoPoliza parseEstado(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return EstadoPoliza.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Estado de poliza invalido: " + value + ". Valores permitidos: ACTIVA, RENOVADA, CANCELADA");
        }
    }
}
