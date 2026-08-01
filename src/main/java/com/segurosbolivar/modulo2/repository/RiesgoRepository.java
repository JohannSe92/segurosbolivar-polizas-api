package com.segurosbolivar.modulo2.repository;

import com.segurosbolivar.modulo2.entity.EstadoRiesgo;
import com.segurosbolivar.modulo2.entity.Riesgo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RiesgoRepository extends JpaRepository<Riesgo, Integer> {

    List<Riesgo> findByPolizaId(Integer polizaId);

    List<Riesgo> findByPolizaIdAndEstado(Integer polizaId, EstadoRiesgo estado);
}
