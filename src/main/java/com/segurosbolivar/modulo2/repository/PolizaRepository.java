package com.segurosbolivar.modulo2.repository;

import com.segurosbolivar.modulo2.entity.EstadoPoliza;
import com.segurosbolivar.modulo2.entity.Poliza;
import com.segurosbolivar.modulo2.entity.TipoPoliza;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PolizaRepository extends JpaRepository<Poliza, Integer> {

    List<Poliza> findByTipoAndEstado(TipoPoliza tipo, EstadoPoliza estado);

    List<Poliza> findByTipo(TipoPoliza tipo);

    List<Poliza> findByEstado(EstadoPoliza estado);
}
