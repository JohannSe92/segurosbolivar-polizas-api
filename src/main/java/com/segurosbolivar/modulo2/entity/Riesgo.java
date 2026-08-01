package com.segurosbolivar.modulo2.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Mapea la tabla dbo.Riesgo. La llave foranea PolizaId se mantiene como un
 * campo plano (sin relacion @ManyToOne) porque ningun endpoint del Modulo 2
 * necesita navegar el grafo de objetos Poliza->Riesgo; simplifica el mapeo
 * y evita cargas perezosas innecesarias.
 */
@Entity
@Table(name = "Riesgo")
public class Riesgo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // SQL Server IDENTITY -> en Oracle seria SEQUENCE
    @Column(name = "Id")
    private Integer id;

    @Column(name = "PolizaId", nullable = false)
    private Integer polizaId;

    @Column(name = "TipoRiesgo", nullable = false, length = 150)
    private String tipoRiesgo;

    @Enumerated(EnumType.STRING)
    @Column(name = "Estado", nullable = false, length = 20)
    private EstadoRiesgo estado;

    @Column(name = "FechaAlta", nullable = false)
    private LocalDateTime fechaAlta;

    @Column(name = "FechaCancelacion")
    private LocalDateTime fechaCancelacion;

    public Riesgo() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPolizaId() {
        return polizaId;
    }

    public void setPolizaId(Integer polizaId) {
        this.polizaId = polizaId;
    }

    public String getTipoRiesgo() {
        return tipoRiesgo;
    }

    public void setTipoRiesgo(String tipoRiesgo) {
        this.tipoRiesgo = tipoRiesgo;
    }

    public EstadoRiesgo getEstado() {
        return estado;
    }

    public void setEstado(EstadoRiesgo estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(LocalDateTime fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public LocalDateTime getFechaCancelacion() {
        return fechaCancelacion;
    }

    public void setFechaCancelacion(LocalDateTime fechaCancelacion) {
        this.fechaCancelacion = fechaCancelacion;
    }
}
