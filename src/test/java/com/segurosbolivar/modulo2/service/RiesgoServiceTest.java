package com.segurosbolivar.modulo2.service;

import com.segurosbolivar.modulo2.dto.RiesgoResponse;
import com.segurosbolivar.modulo2.entity.EstadoRiesgo;
import com.segurosbolivar.modulo2.entity.Riesgo;
import com.segurosbolivar.modulo2.exception.BusinessRuleException;
import com.segurosbolivar.modulo2.exception.ResourceNotFoundException;
import com.segurosbolivar.modulo2.repository.RiesgoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RiesgoServiceTest {

    @Mock
    private RiesgoRepository riesgoRepository;

    @Mock
    private CoreMockService coreMockService;

    @InjectMocks
    private RiesgoService riesgoService;

    private Riesgo riesgoActivo;

    @BeforeEach
    void setUp() {
        riesgoActivo = new Riesgo();
        riesgoActivo.setId(10);
        riesgoActivo.setPolizaId(2);
        riesgoActivo.setTipoRiesgo("Incendio");
        riesgoActivo.setEstado(EstadoRiesgo.ACTIVO);
        riesgoActivo.setFechaAlta(LocalDateTime.now());
    }

    @Test
    void cancelar_riesgoActivo_loCancelaYRegistraFecha() {
        when(riesgoRepository.findById(10)).thenReturn(Optional.of(riesgoActivo));

        RiesgoResponse response = riesgoService.cancelar(10);

        assertThat(response.estado()).isEqualTo("CANCELADO");
        assertThat(riesgoActivo.getFechaCancelacion()).isNotNull();
        verify(riesgoRepository).save(riesgoActivo);
        verify(coreMockService).registrarEvento("CANCELACION_RIESGO", 2);
    }

    @Test
    void cancelar_riesgoYaCancelado_lanzaBusinessRuleException() {
        riesgoActivo.setEstado(EstadoRiesgo.CANCELADO);
        when(riesgoRepository.findById(10)).thenReturn(Optional.of(riesgoActivo));

        assertThatThrownBy(() -> riesgoService.cancelar(10))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("ya se encuentra cancelado");
    }

    @Test
    void cancelar_riesgoInexistente_lanzaResourceNotFoundException() {
        when(riesgoRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> riesgoService.cancelar(99))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
