package com.segurosbolivar.modulo2.service;

import com.segurosbolivar.modulo2.dto.PolizaResponse;
import com.segurosbolivar.modulo2.dto.RiesgoResponse;
import com.segurosbolivar.modulo2.entity.EstadoPoliza;
import com.segurosbolivar.modulo2.entity.EstadoRiesgo;
import com.segurosbolivar.modulo2.entity.Poliza;
import com.segurosbolivar.modulo2.entity.Riesgo;
import com.segurosbolivar.modulo2.entity.TipoPoliza;
import com.segurosbolivar.modulo2.exception.BusinessRuleException;
import com.segurosbolivar.modulo2.exception.ResourceNotFoundException;
import com.segurosbolivar.modulo2.repository.HistorialRenovacionRepository;
import com.segurosbolivar.modulo2.repository.PolizaRepository;
import com.segurosbolivar.modulo2.repository.RiesgoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PolizaServiceTest {

    @Mock
    private PolizaRepository polizaRepository;

    @Mock
    private RiesgoRepository riesgoRepository;

    @Mock
    private HistorialRenovacionRepository historialRenovacionRepository;

    @Mock
    private CoreMockService coreMockService;

    @InjectMocks
    private PolizaService polizaService;

    private Poliza polizaIndividualActiva;
    private Poliza polizaColectivaActiva;

    @BeforeEach
    void setUp() {
        polizaIndividualActiva = new Poliza();
        polizaIndividualActiva.setId(1);
        polizaIndividualActiva.setTipo(TipoPoliza.INDIVIDUAL);
        polizaIndividualActiva.setTomador("Juan Perez");
        polizaIndividualActiva.setAsegurado("Juan Perez");
        polizaIndividualActiva.setBeneficiario("Maria Perez");
        polizaIndividualActiva.setFechaInicioVigencia(LocalDate.of(2026, 1, 1));
        polizaIndividualActiva.setFechaFinVigencia(LocalDate.of(2026, 12, 31));
        polizaIndividualActiva.setValorCanonMensual(new BigDecimal("350000.00"));
        polizaIndividualActiva.setValorPrima(new BigDecimal("4200000.00"));
        polizaIndividualActiva.setEstado(EstadoPoliza.ACTIVA);

        polizaColectivaActiva = new Poliza();
        polizaColectivaActiva.setId(2);
        polizaColectivaActiva.setTipo(TipoPoliza.COLECTIVA);
        polizaColectivaActiva.setTomador("Empresa ABC");
        polizaColectivaActiva.setAsegurado("Empleados ABC");
        polizaColectivaActiva.setBeneficiario("Empresa ABC");
        polizaColectivaActiva.setFechaInicioVigencia(LocalDate.of(2026, 1, 1));
        polizaColectivaActiva.setFechaFinVigencia(LocalDate.of(2026, 12, 31));
        polizaColectivaActiva.setValorCanonMensual(new BigDecimal("1500000.00"));
        polizaColectivaActiva.setValorPrima(new BigDecimal("18000000.00"));
        polizaColectivaActiva.setEstado(EstadoPoliza.ACTIVA);
    }

    @Test
    void renovar_incrementaCanonYPrimaSegunIpc_yCambiaEstadoARenovada() {
        when(polizaRepository.findById(1)).thenReturn(Optional.of(polizaIndividualActiva));

        PolizaResponse response = polizaService.renovar(1, new BigDecimal("10"));

        assertThat(response.estado()).isEqualTo("RENOVADA");
        assertThat(response.valorCanonMensual()).isEqualByComparingTo("385000.00");
        assertThat(response.valorPrima()).isEqualByComparingTo("4620000.00");
        verify(historialRenovacionRepository).save(any());
        verify(coreMockService).registrarEvento("RENOVACION_POLIZA", 1);
    }

    @Test
    void renovar_polizaCancelada_lanzaBusinessRuleException() {
        polizaIndividualActiva.setEstado(EstadoPoliza.CANCELADA);
        when(polizaRepository.findById(1)).thenReturn(Optional.of(polizaIndividualActiva));

        assertThatThrownBy(() -> polizaService.renovar(1, new BigDecimal("6.5")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("cancelada");
    }

    @Test
    void renovar_polizaInexistente_lanzaResourceNotFoundException() {
        when(polizaRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> polizaService.renovar(99, new BigDecimal("6.5")))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void cancelar_cancelaPolizaYTodosSusRiesgosActivos() {
        when(polizaRepository.findById(2)).thenReturn(Optional.of(polizaColectivaActiva));

        Riesgo riesgo1 = riesgoActivo(10, 2);
        Riesgo riesgo2 = riesgoActivo(11, 2);
        when(riesgoRepository.findByPolizaIdAndEstado(2, EstadoRiesgo.ACTIVO))
                .thenReturn(List.of(riesgo1, riesgo2));

        PolizaResponse response = polizaService.cancelar(2);

        assertThat(response.estado()).isEqualTo("CANCELADA");
        assertThat(riesgo1.getEstado()).isEqualTo(EstadoRiesgo.CANCELADO);
        assertThat(riesgo2.getEstado()).isEqualTo(EstadoRiesgo.CANCELADO);
        assertThat(riesgo1.getFechaCancelacion()).isNotNull();
        verify(riesgoRepository).saveAll(List.of(riesgo1, riesgo2));
        verify(coreMockService).registrarEvento("CANCELACION_POLIZA", 2);
    }

    @Test
    void cancelar_polizaYaCancelada_lanzaBusinessRuleException() {
        polizaIndividualActiva.setEstado(EstadoPoliza.CANCELADA);
        when(polizaRepository.findById(1)).thenReturn(Optional.of(polizaIndividualActiva));

        assertThatThrownBy(() -> polizaService.cancelar(1))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("ya se encuentra cancelada");
    }

    @Test
    void agregarRiesgo_polizaColectiva_permiteAgregar() {
        when(polizaRepository.findById(2)).thenReturn(Optional.of(polizaColectivaActiva));

        RiesgoResponse response = polizaService.agregarRiesgo(2, "Inundacion");

        assertThat(response.tipoRiesgo()).isEqualTo("Inundacion");
        assertThat(response.estado()).isEqualTo("ACTIVO");
        verify(riesgoRepository).save(any(Riesgo.class));
        verify(coreMockService).registrarEvento("ALTA_RIESGO", 2);
    }

    @Test
    void agregarRiesgo_polizaIndividual_lanzaBusinessRuleException() {
        when(polizaRepository.findById(1)).thenReturn(Optional.of(polizaIndividualActiva));

        assertThatThrownBy(() -> polizaService.agregarRiesgo(1, "Robo"))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("COLECTIVA");
    }

    @Test
    void listar_conFiltrosInvalidos_lanzaIllegalArgumentException() {
        assertThatThrownBy(() -> polizaService.listar("INVALIDO", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private Riesgo riesgoActivo(Integer id, Integer polizaId) {
        Riesgo riesgo = new Riesgo();
        riesgo.setId(id);
        riesgo.setPolizaId(polizaId);
        riesgo.setTipoRiesgo("Incendio");
        riesgo.setEstado(EstadoRiesgo.ACTIVO);
        riesgo.setFechaAlta(java.time.LocalDateTime.now());
        return riesgo;
    }
}
