package com.segurosbolivar.modulo2.service;

import com.segurosbolivar.modulo2.dto.RiesgoResponse;
import com.segurosbolivar.modulo2.entity.EstadoRiesgo;
import com.segurosbolivar.modulo2.entity.Riesgo;
import com.segurosbolivar.modulo2.exception.BusinessRuleException;
import com.segurosbolivar.modulo2.exception.ResourceNotFoundException;
import com.segurosbolivar.modulo2.mapper.RiesgoMapper;
import com.segurosbolivar.modulo2.repository.RiesgoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class RiesgoService {

    private final RiesgoRepository riesgoRepository;
    private final CoreMockService coreMockService;

    public RiesgoService(RiesgoRepository riesgoRepository, CoreMockService coreMockService) {
        this.riesgoRepository = riesgoRepository;
        this.coreMockService = coreMockService;
    }

    @Transactional
    public RiesgoResponse cancelar(Integer id) {
        Riesgo riesgo = riesgoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Riesgo no encontrado con id: " + id));

        if (riesgo.getEstado() == EstadoRiesgo.CANCELADO) {
            throw new BusinessRuleException("El riesgo ya se encuentra cancelado");
        }

        riesgo.setEstado(EstadoRiesgo.CANCELADO);
        riesgo.setFechaCancelacion(LocalDateTime.now());
        riesgoRepository.save(riesgo);

        coreMockService.registrarEvento("CANCELACION_RIESGO", riesgo.getPolizaId());

        return RiesgoMapper.toResponse(riesgo);
    }
}
